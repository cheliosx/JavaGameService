import { sys } from 'cc';
import { HttpClient, AuthCredentials } from './HttpClient';
import { PushSocket } from './PushSocket';
import {
    AnnouncementInfo,
    ChannelInfo,
    ClientConfigRequest,
    ClientConfigResponse,
    CreateRolePayload,
    LoginPasswordPayload,
    LoginResponse,
    MailInfo,
    MeResponse,
    PingResponse,
    PrivateChatPayload,
    PushMessage,
    RegisterPayload,
    RoleInfo,
    RoleLoginResponse,
    ServerInfo,
    ThirdLoginPayload,
    WorldChatPayload
} from './Types';

export const DEFAULT_BASE_URL = 'http://game.my-test.com';
export const DEFAULT_PUSH_URL = 'ws://game.my-test.com/ws';

interface StoredSession extends AuthCredentials {
    accountId: string;
    channel: string;
    nickname: string;
    avatar: string;
    expiresAt: number;
}

interface ActiveRole {
    roleId: number;
    serverId: number;
    pushToken: string;
    pushUrl: string;
    pushExpiresAt: number;
}

const SESSION_KEY = 'chelios.client.session';
const ACTIVE_ROLE_KEY = 'chelios.client.activeRole';

/**
 * 登录服 + 游戏服 + 推送服完整客户端。
 * 所有 HTTP 响应自动解包 ApiResult.data，业务错误抛 ApiError。
 */
export class GameClient {
    private readonly http: HttpClient;
    private pushBaseUrl: string;
    private pushSocket: PushSocket | null = null;
    private session: StoredSession | null = null;
    private activeRole: ActiveRole | null = null;

    constructor(baseUrl: string = DEFAULT_BASE_URL, pushUrl: string = DEFAULT_PUSH_URL) {
        this.pushBaseUrl = pushUrl;
        this.session = readJson<StoredSession>(SESSION_KEY);
        this.activeRole = readJson<ActiveRole>(ACTIVE_ROLE_KEY);
        this.http = new HttpClient(baseUrl, () => this.session, 15000);
    }

    // ---------------------------------------------------------------------
    // 登录服：客户端启动与元数据
    // ---------------------------------------------------------------------

    async getClientConfig(request: ClientConfigRequest): Promise<ClientConfigResponse> {
        return this.http.post<ClientConfigResponse>('/api/client/config', request);
    }

    async getChannels(): Promise<ChannelInfo[]> {
        return this.http.get<ChannelInfo[]>('/api/meta/channels');
    }

    async getLoginHealth(): Promise<Record<string, unknown>> {
        return this.http.get<Record<string, unknown>>('/api/meta/health');
    }

    async getServers(channel = 'password'): Promise<ServerInfo[]> {
        return this.http.get<ServerInfo[]>('/api/servers', { params: { channel } });
    }

    async getAnnouncements(channel = 'password', limit = 20): Promise<AnnouncementInfo[]> {
        return this.http.get<AnnouncementInfo[]>('/api/announcements', { params: { channel, limit } });
    }

    // ---------------------------------------------------------------------
    // 登录服：账号
    // ---------------------------------------------------------------------

    async register(payload: RegisterPayload): Promise<LoginResponse> {
        const response = await this.http.post<LoginResponse>('/api/auth/register', payload);
        this.applyLogin(response, true);
        return response;
    }

    async loginPassword(payload: LoginPasswordPayload): Promise<LoginResponse> {
        const response = await this.http.post<LoginResponse>('/api/auth/login/password', payload);
        this.applyLogin(response, true);
        return response;
    }

    async loginWechat(payload: ThirdLoginPayload): Promise<LoginResponse> {
        return this.loginThird('wechat_mini', payload);
    }

    async loginDouyin(payload: ThirdLoginPayload): Promise<LoginResponse> {
        return this.loginThird('douyin_mini', payload);
    }

    async loginGoogle(payload: ThirdLoginPayload): Promise<LoginResponse> {
        return this.loginThird('google', payload);
    }

    async loginIos(payload: ThirdLoginPayload): Promise<LoginResponse> {
        return this.loginThird('apple_ios', payload);
    }

    /** 通用第三方入口：wechat_mini / douyin_mini / google / apple_ios。 */
    async loginThird(channel: string, payload: ThirdLoginPayload): Promise<LoginResponse> {
        const response = await this.http.post<LoginResponse>(
            `/api/auth/login/third/${encodeURIComponent(channel)}`, payload);
        this.applyLogin(response, true);
        return response;
    }

    async me(): Promise<MeResponse> {
        return this.http.get<MeResponse>('/api/auth/me', { signed: true });
    }

    /** 刷新登录态；服务端会轮换 accessId/secret。 */
    async refresh(): Promise<LoginResponse> {
        const response = await this.http.post<LoginResponse>('/api/auth/refresh', undefined, { signed: true });
        this.applyLogin(response);
        return response;
    }

    async logout(): Promise<void> {
        try {
            if (this.hasSession()) {
                await this.http.post<void>('/api/auth/logout', undefined, { signed: true });
            }
        } finally {
            this.disconnectPush();
            this.clearSession();
        }
    }

    // ---------------------------------------------------------------------
    // 游戏服：连通性、角色
    // ---------------------------------------------------------------------

    async getGameHealth(): Promise<Record<string, unknown>> {
        return this.http.get<Record<string, unknown>>('/api/game/health');
    }

    async ping(): Promise<PingResponse> {
        return this.http.get<PingResponse>('/api/game/role/ping', { signed: true });
    }

    async createRole(payload: CreateRolePayload): Promise<RoleInfo> {
        return this.http.post<RoleInfo>('/api/game/role/create', payload, { signed: true });
    }

    async listRoles(serverId?: number): Promise<RoleInfo[]> {
        return this.http.get<RoleInfo[]>('/api/game/role/list', {
            signed: true,
            params: serverId === undefined ? undefined : { serverId }
        });
    }

    async roleDetail(roleId: number): Promise<RoleInfo> {
        return this.http.get<RoleInfo>(`/api/game/role/${roleId}`, { signed: true });
    }

    /** 角色进入游戏，返回 pushToken / pushUrl / 未读邮件数。 */
    async enterGame(roleId: number): Promise<RoleLoginResponse> {
        const response = await this.http.post<RoleLoginResponse>('/api/game/role/login', { roleId },
            { signed: true });
        this.activeRole = {
            roleId: response.role.id,
            serverId: response.role.serverId,
            pushToken: response.pushToken,
            pushUrl: response.pushUrl,
            pushExpiresAt: response.pushExpiresAt
        };
        writeJson(ACTIVE_ROLE_KEY, this.activeRole);
        return response;
    }

    async logoutRole(pushToken?: string): Promise<void> {
        const token = pushToken || this.activeRole?.pushToken;
        try {
            await this.http.post<void>('/api/game/role/logout',
                token ? { pushToken: token } : {}, { signed: true });
        } finally {
            if (!pushToken || token === this.activeRole?.pushToken) {
                this.disconnectPush();
                this.activeRole = null;
                sys.localStorage.removeItem(ACTIVE_ROLE_KEY);
            }
        }
    }

    async getUnreadMailCount(): Promise<number> {
        const data = await this.http.get<{ count: number }>('/api/game/role/unread-mail-count',
            { signed: true });
        return data.count;
    }

    // ---------------------------------------------------------------------
    // 游戏服：邮件、聊天
    // ---------------------------------------------------------------------

    async listMails(limit = 50): Promise<MailInfo[]> {
        return this.http.get<MailInfo[]>('/api/game/mail/list', {
            signed: true,
            params: { limit }
        });
    }

    async readMail(mailId: number): Promise<void> {
        await this.http.post<void>(`/api/game/mail/${mailId}/read`, undefined, { signed: true });
    }

    async sendWorldChat(roleId: number, content: string): Promise<void> {
        const payload: WorldChatPayload = { roleId, content };
        await this.http.post<void>('/api/game/push/world-chat', payload, { signed: true });
    }

    async sendPrivateChat(fromRoleId: number, targetRoleId: number, content: string): Promise<void> {
        const payload: PrivateChatPayload = { fromRoleId, targetRoleId, content };
        await this.http.post<void>('/api/game/push/private-chat', payload, { signed: true });
    }

    // ---------------------------------------------------------------------
    // 推送 WebSocket
    // ---------------------------------------------------------------------

    /**
     * 连接推送服。默认使用角色登录返回的 pushUrl；
     * 如果返回的是 127.0.0.1/localhost，则替换成客户端配置的 game.my-test.com 地址。
     */
    connectPush(overridePushUrl?: string): PushSocket {
        if (!this.activeRole) {
            throw new Error('请先调用 enterGame(roleId)');
        }
        const token = this.activeRole.pushToken;
        const returnedUrl = overridePushUrl || this.activeRole.pushUrl || this.pushBaseUrl;
        const url = this.normalizePushUrl(returnedUrl, token);
        this.disconnectPush();
        this.pushSocket = new PushSocket(url, token);
        this.pushSocket.connect();
        return this.pushSocket;
    }

    onPush(handler: (message: PushMessage) => void): this {
        if (!this.pushSocket) {
            throw new Error('请先 connectPush()');
        }
        this.pushSocket.onPush(handler);
        return this;
    }

    disconnectPush(): void {
        if (this.pushSocket) {
            this.pushSocket.close();
            this.pushSocket = null;
        }
    }

    getPushSocket(): PushSocket | null {
        return this.pushSocket;
    }

    // ---------------------------------------------------------------------
    // 登录态
    // ---------------------------------------------------------------------

    getSession(): StoredSession | null {
        return this.session;
    }

    getActiveRole(): ActiveRole | null {
        return this.activeRole;
    }

    hasSession(): boolean {
        return !!this.session
            && !!this.session.accessId
            && !!this.session.secret
            && (this.session.expiresAt <= 0 || this.session.expiresAt > Date.now());
    }

    getBaseUrl(): string {
        return this.http.getBaseUrl();
    }

    setBaseUrl(baseUrl: string): void {
        this.http.setBaseUrl(baseUrl);
    }

    setPushUrl(pushUrl: string): void {
        this.pushBaseUrl = pushUrl;
    }

    clearSession(): void {
        this.session = null;
        this.activeRole = null;
        sys.localStorage.removeItem(SESSION_KEY);
        sys.localStorage.removeItem(ACTIVE_ROLE_KEY);
    }

    private applyLogin(response: LoginResponse, resetRole = false): void {
        if (resetRole) {
            this.disconnectPush();
            this.activeRole = null;
            sys.localStorage.removeItem(ACTIVE_ROLE_KEY);
        }
        this.session = {
            accountId: response.accountId,
            accessId: response.accessId,
            secret: response.secret,
            channel: response.channel,
            nickname: response.nickname,
            avatar: response.avatar,
            expiresAt: response.expiresAt
        };
        writeJson(SESSION_KEY, this.session);
    }

    private normalizePushUrl(url: string, token: string): string {
        if (/[?&]token=/.test(url)) {
            return url;
        }
        if (!/127\.0\.0\.1|localhost/.test(url)) {
            return url;
        }
        const separator = this.pushBaseUrl.includes('?') ? '&' : '?';
        return `${this.pushBaseUrl}${separator}token=${encodeURIComponent(token)}`;
    }
}

function writeJson(key: string, value: unknown): void {
    try {
        sys.localStorage.setItem(key, JSON.stringify(value));
    } catch (e) {
        // 本地存储不可用时只保留内存态。
    }
}

function readJson<T>(key: string): T | null {
    try {
        const value = sys.localStorage.getItem(key);
        return value ? JSON.parse(value) as T : null;
    } catch (e) {
        return null;
    }
}

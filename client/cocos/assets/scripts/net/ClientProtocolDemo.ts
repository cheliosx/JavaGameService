import { _decorator, Component, log, warn } from 'cc';
import { GameClient, DEFAULT_BASE_URL, DEFAULT_PUSH_URL } from './GameClient';
import { ApiError } from './HttpClient';
import { PushMessage } from './Types';

const { ccclass, property } = _decorator;

/**
 * Cocos 客户端协议联调组件。
 * 默认只调用只读接口；登录、建角、聊天需要从编辑器或代码手动调用对应方法。
 */
@ccclass('ClientProtocolDemo')
export class ClientProtocolDemo extends Component {
    @property({ tooltip: '登录服/游戏服域名' })
    public baseUrl = DEFAULT_BASE_URL;

    @property({ tooltip: '推送 WebSocket 地址' })
    public pushUrl = DEFAULT_PUSH_URL;

    @property({ tooltip: '测试用户名' })
    public username = 'cocos_player';

    @property({ tooltip: '测试密码' })
    public password = 'test123456';

    @property({ tooltip: '登录渠道' })
    public channel = 'password';

    @property({ tooltip: '平台' })
    public platform = 'web';

    @property({ tooltip: '启动时只拉取客户端配置、健康状态、区服和公告' })
    public runReadOnlyOnStart = true;

    private client: GameClient = new GameClient();

    async start(): Promise<void> {
        this.client.setBaseUrl(this.baseUrl);
        this.client.setPushUrl(this.pushUrl);
        if (this.runReadOnlyOnStart) {
            await this.checkPublicProtocols();
        }
    }

    /** 不登录即可调用的协议。 */
    async checkPublicProtocols(): Promise<void> {
        try {
            const config = await this.client.getClientConfig({
                channel: this.channel,
                platform: this.platform,
                appVersion: '1.0.0',
                deviceId: 'cocos-editor'
            });
            log('[ClientConfig]', config);

            const health = await this.client.getLoginHealth();
            log('[LoginHealth]', health);

            const channels = await this.client.getChannels();
            log('[Channels]', channels);

            const servers = await this.client.getServers(this.channel);
            log('[Servers]', servers);

            const announcements = await this.client.getAnnouncements(this.channel, 20);
            log('[Announcements]', announcements);
        } catch (e) {
            this.printError('checkPublicProtocols', e);
        }
    }

    /** 注册并登录测试账号。 */
    async registerAndLogin(): Promise<void> {
        try {
            const response = await this.client.register({
                username: this.username,
                password: this.password,
                nickname: this.username
            });
            log('[Register]', response);
        } catch (e) {
            // 已存在账号时走登录
            warn('[Register] 失败，尝试密码登录');
        }
        try {
            const response = await this.client.loginPassword({
                username: this.username,
                password: this.password
            });
            log('[PasswordLogin]', response);
            const me = await this.client.me();
            log('[Me]', me);
        } catch (e) {
            this.printError('registerAndLogin', e);
        }
    }

    /** 进入第一个区服，没角色时创建。 */
    async enterFirstRole(): Promise<void> {
        try {
            const servers = await this.client.getServers(this.channel);
            if (servers.length === 0) {
                warn('没有可用区服');
                return;
            }
            const serverId = servers[0].id;
            let roles = await this.client.listRoles(serverId);
            if (roles.length === 0) {
                const role = await this.client.createRole({
                    serverId,
                    name: 'Cocos玩家',
                    avatar: ''
                });
                log('[CreateRole]', role);
                roles = await this.client.listRoles(serverId);
            }
            const role = roles[0];
            const login = await this.client.enterGame(role.id);
            log('[EnterGame]', login);

            const count = await this.client.getUnreadMailCount();
            log('[UnreadMailCount]', count);

            const mails = await this.client.listMails(20);
            log('[Mails]', mails);
            if (mails.length > 0) {
                await this.client.readMail(mails[0].id);
                log('[ReadMail]', mails[0].id);
            }

            const push = this.client.connectPush();
            push.onState((state) => log('[PushState]', state));
            push.onPush((message: PushMessage) => log('[PushMessage]', message));

            await this.client.sendWorldChat(role.id, 'Cocos 客户端世界频道测试');
            log('[WorldChat] 已发送');

            const ping = await this.client.ping();
            log('[GamePing]', ping);
        } catch (e) {
            this.printError('enterFirstRole', e);
        }
    }

    /** 刷新登录态。 */
    async refreshSession(): Promise<void> {
        try {
            const response = await this.client.refresh();
            log('[Refresh]', response);
        } catch (e) {
            this.printError('refreshSession', e);
        }
    }

    /** 角色注销并清理推送。 */
    async leaveGame(): Promise<void> {
        try {
            await this.client.logoutRole();
            log('[RoleLogout] ok');
        } catch (e) {
            this.printError('leaveGame', e);
        }
    }

    /** 完整登出并清理本地登录态。 */
    async shutdown(): Promise<void> {
        try {
            await this.client.logout();
        } catch (e) {
            this.printError('shutdown', e);
        }
    }

    private printError(scope: string, error: unknown): void {
        if (error instanceof ApiError) {
            warn(`[${scope}] API ${error.code}: ${error.message}`);
            return;
        }
        warn(`[${scope}]`, error);
    }

    onDestroy(): void {
        this.client.disconnectPush();
    }
}

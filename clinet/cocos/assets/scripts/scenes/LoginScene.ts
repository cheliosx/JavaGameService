import { _decorator, Component, director, Label, Node, UITransform, Color, VerticalTextAlignment } from 'cc';
import { GameClient, DEFAULT_BASE_URL, DEFAULT_PUSH_URL } from '../net/GameClient';
import { ApiError } from '../net/HttpClient';
import { createBackground, createButton, createLabel, createPanel, COLOR_MUTED } from '../ui/UiKit';

const { ccclass, property } = _decorator;

/** 登录测试场景：客户端配置、渠道、区服、公告、注册登录、角色创建/进入。 */
@ccclass('LoginScene')
export class LoginScene extends Component {
    @property({ tooltip: '服务器根地址' })
    public baseUrl = DEFAULT_BASE_URL;

    @property({ tooltip: '推送 WebSocket 地址' })
    public pushUrl = DEFAULT_PUSH_URL;

    @property({ tooltip: '测试用户名' })
    public username = 'cocos_player';

    @property({ tooltip: '测试密码' })
    public password = 'test123456';

    @property({ tooltip: '渠道，例如 password/wechat_mini/douyin_mini' })
    public channel = 'password';

    @property({ tooltip: '平台，例如 web/android/ios/wechat' })
    public platform = 'web';

    @property({ tooltip: '第三方登录测试 code' })
    public thirdCode = 'mock_code';

    @property({ tooltip: '角色名，不存在时自动创建' })
    public roleName = 'Cocos玩家';

    @property({ tooltip: '区服 ID，0 表示自动选择第一个开放区服' })
    public serverId = 0;

    private client: GameClient = new GameClient();
    private logLabel: Label | null = null;
    private busy = false;

    start(): void {
        this.client.setBaseUrl(this.baseUrl);
        this.client.setPushUrl(this.pushUrl);
        this.buildUi();
        this.log(`客户端地址: ${this.baseUrl}`);
        this.log(`测试账号: ${this.username} / ${this.password}`);
    }

    private buildUi(): void {
        const transform = this.node.getComponent(UITransform);
        const width = transform ? transform.width : 750;
        const height = transform ? transform.height : 1334;
        createBackground(this.node, width, height);

        const panelWidth = Math.min(width - 50, 690);
        const panelHeight = Math.min(height - 80, 1100);
        const panel = createPanel(this.node, 'LoginPanel', panelWidth, panelHeight);
        panel.setPosition(0, 0);

        const title = createLabel(panel, 'Cocos 登录测试', panelWidth - 40, 56, 30);
        title.node.setPosition(0, panelHeight / 2 - 60);

        const info = createLabel(panel,
            `渠道 ${this.channel}  ·  平台 ${this.platform}\n账号 ${this.username}`,
            panelWidth - 60, 56, 18, COLOR_MUTED);
        info.node.setPosition(0, panelHeight / 2 - 112);

        const buttonWidth = (panelWidth - 90) / 2;
        const buttonHeight = 56;
        const startY = panelHeight / 2 - 180;
        const rowGap = 64;
        const leftX = -(buttonWidth / 2 + 8);
        const rightX = buttonWidth / 2 + 8;

        this.addButton(panel, '只读接口', leftX, startY, buttonWidth, buttonHeight, () => this.loadPublic());
        this.addButton(panel, '注册并登录', rightX, startY, buttonWidth, buttonHeight, () => this.registerAndLogin());
        this.addButton(panel, '仅登录', leftX, startY - rowGap, buttonWidth, buttonHeight, () => this.login());
        this.addButton(panel, '进入游戏', rightX, startY - rowGap, buttonWidth, buttonHeight, () => this.enterGame());
        this.addButton(panel, '刷新登录', leftX, startY - rowGap * 2, buttonWidth, buttonHeight, () => this.refresh());
        this.addButton(panel, '退出登录', rightX, startY - rowGap * 2, buttonWidth, buttonHeight, () => this.logout());
        this.addButton(panel, '微信登录', leftX, startY - rowGap * 3, buttonWidth, buttonHeight, () => this.thirdLogin('wechat'));
        this.addButton(panel, '抖音登录', rightX, startY - rowGap * 3, buttonWidth, buttonHeight, () => this.thirdLogin('douyin'));
        this.addButton(panel, 'Google 登录', leftX, startY - rowGap * 4, buttonWidth, buttonHeight, () => this.thirdLogin('google'));
        this.addButton(panel, 'iOS 登录', rightX, startY - rowGap * 4, buttonWidth, buttonHeight, () => this.thirdLogin('ios'));

        const logPanelHeight = panelHeight - 520;
        const logPanel = createPanel(panel, 'LogPanel', panelWidth - 40, logPanelHeight,
            new Color(8, 13, 24, 255));
        logPanel.setPosition(0, -(panelHeight / 2) + logPanelHeight / 2 + 24);
        this.logLabel = createLabel(logPanel, '', panelWidth - 70, logPanelHeight - 24,
            16, new Color(190, 210, 240, 255));
        this.logLabel.horizontalAlign = 0;
        this.logLabel.verticalAlign = VerticalTextAlignment.TOP;
    }

    private addButton(parent: Node, text: string, x: number, y: number,
                      width: number, height: number, action: () => void): void {
        const button = createButton(parent, text, width, height, () => {
            if (this.busy) {
                return;
            }
            this.busy = true;
            void (async () => {
                try {
                    await Promise.resolve(action());
                } catch (e) {
                    this.showError(e);
                } finally {
                    this.busy = false;
                }
            })();
        });
        button.setPosition(x, y);
    }

    private async loadPublic(): Promise<void> {
        const config = await this.client.getClientConfig({
            channel: this.channel,
            platform: this.platform,
            appVersion: '1.0.0',
            deviceId: 'cocos-login-scene'
        });
        this.log(`clientConfig: ${JSON.stringify(config)}`);
        this.log(`loginHealth: ${JSON.stringify(await this.client.getLoginHealth())}`);
        this.log(`channels: ${JSON.stringify(await this.client.getChannels())}`);
        this.log(`servers: ${JSON.stringify(await this.client.getServers(this.channel))}`);
        this.log(`announcements: ${JSON.stringify(await this.client.getAnnouncements(this.channel, 10))}`);
        this.log(`gameHealth: ${JSON.stringify(await this.client.getGameHealth())}`);
    }

    private async registerAndLogin(): Promise<void> {
        try {
            this.log(`register: ${JSON.stringify(await this.client.register({
                username: this.username,
                password: this.password,
                nickname: this.username
            }))}`);
        } catch (e) {
            this.log(`注册失败（可能已存在）: ${errorText(e)}`);
        }
        await this.login();
    }

    private async login(): Promise<void> {
        const response = await this.client.loginPassword({
            username: this.username,
            password: this.password
        });
        this.log(`login ok accountId=${response.accountId} expiresAt=${response.expiresAt}`);
        this.log(`me: ${JSON.stringify(await this.client.me())}`);
    }

    private async enterGame(): Promise<void> {
        if (!this.client.hasSession()) {
            await this.login();
        }
        const servers = await this.client.getServers(this.channel);
        if (servers.length === 0) {
            this.log('没有可用区服');
            return;
        }
        const server = this.serverId > 0
            ? servers.find((item) => item.id === this.serverId) || servers[0]
            : servers[0];
        let roles = await this.client.listRoles(server.id);
        if (roles.length === 0) {
            this.log(`创建角色: ${this.roleName}`);
            await this.client.createRole({
                serverId: server.id,
                name: this.roleName,
                avatar: ''
            });
            roles = await this.client.listRoles(server.id);
        }
        const role = roles[0];
        const login = await this.client.enterGame(role.id);
        this.log(`进入游戏 roleId=${role.id} pushToken=${login.pushToken ? 'yes' : 'no'}`);
        this.log(`pushUrl: ${login.pushUrl}`);
        director.loadScene('Game');
    }

    private async refresh(): Promise<void> {
        const response = await this.client.refresh();
        this.log(`refresh ok accessId=${response.accessId}`);
    }

    private async thirdLogin(kind: string): Promise<void> {
        const payload = { code: this.thirdCode, nickname: this.username };
        let response;
        if (kind === 'wechat') {
            response = await this.client.loginWechat(payload);
        } else if (kind === 'douyin') {
            response = await this.client.loginDouyin(payload);
        } else if (kind === 'google') {
            response = await this.client.loginGoogle(payload);
        } else {
            response = await this.client.loginIos(payload);
        }
        this.log(`${kind} login ok accountId=${response.accountId}`);
    }

    private async logout(): Promise<void> {
        await this.client.logout();
        this.log('已退出登录');
    }

    private log(message: string): void {
        const time = new Date().toLocaleTimeString();
        const line = `[${time}] ${message}`;
        const current = this.logLabel ? this.logLabel.string : '';
        const next = `${line}\n${current}`;
        if (this.logLabel) {
            this.logLabel.string = next.length > 6000 ? next.substring(0, 6000) : next;
        }
    }

    private showError(error: unknown): void {
        this.log(`ERROR: ${errorText(error)}`);
    }
}

function errorText(error: unknown): string {
    if (error instanceof ApiError) {
        return `API ${error.code}: ${error.message}`;
    }
    if (error instanceof Error) {
        return error.message;
    }
    return String(error);
}

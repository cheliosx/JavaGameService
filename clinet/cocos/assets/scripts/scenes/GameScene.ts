import { _decorator, Component, director, Label, Node, UITransform, Color, VerticalTextAlignment } from 'cc';
import { GameClient, DEFAULT_PUSH_URL } from '../net/GameClient';
import { ApiError } from '../net/HttpClient';
import { PushMessage } from '../net/Types';
import { createBackground, createButton, createLabel, createPanel, COLOR_MUTED } from '../ui/UiKit';

const { ccclass, property } = _decorator;

/** 游戏主界面测试场景：角色、邮件、聊天、推送、刷新与退出。 */
@ccclass('GameScene')
export class GameScene extends Component {
    @property({ tooltip: '私聊目标角色 ID，0 表示使用当前角色' })
    public targetRoleId = 0;

    @property({ tooltip: '世界频道测试消息' })
    public worldMessage = 'Cocos 世界频道测试';

    private client: GameClient = new GameClient();
    private logLabel: Label | null = null;
    private roleInfoLabel: Label | null = null;
    private busy = false;

    start(): void {
        this.client.setPushUrl(DEFAULT_PUSH_URL);
        this.buildUi();
        const session = this.client.getSession();
        const role = this.client.getActiveRole();
        if (!session || !role) {
            this.log('没有登录态，请返回登录场景');
            return;
        }
        this.setRoleInfo(`account=${session.accountId} roleId=${role.roleId} serverId=${role.serverId}`);
        this.log(`角色已就绪 roleId=${role.roleId}`);
        this.connectPush();
    }

    private buildUi(): void {
        const transform = this.node.getComponent(UITransform);
        const width = transform ? transform.width : 750;
        const height = transform ? transform.height : 1334;
        createBackground(this.node, width, height);

        const panelWidth = Math.min(width - 50, 690);
        const panelHeight = Math.min(height - 80, 1100);
        const panel = createPanel(this.node, 'GamePanel', panelWidth, panelHeight);
        panel.setPosition(0, 0);

        const title = createLabel(panel, 'Cocos 游戏主界面', panelWidth - 40, 56, 30);
        title.node.setPosition(0, panelHeight / 2 - 60);

        this.roleInfoLabel = createLabel(panel, '', panelWidth - 60, 46, 16, COLOR_MUTED);
        this.roleInfoLabel.node.setPosition(0, panelHeight / 2 - 108);

        const buttonWidth = (panelWidth - 90) / 2;
        const buttonHeight = 56;
        const startY = panelHeight / 2 - 190;
        const rowGap = 68;
        const leftX = -(buttonWidth / 2 + 8);
        const rightX = buttonWidth / 2 + 8;

        this.addButton(panel, 'Ping', leftX, startY, buttonWidth, buttonHeight, () => this.ping());
        this.addButton(panel, '角色详情', rightX, startY, buttonWidth, buttonHeight, () => this.roleDetail());
        this.addButton(panel, '未读邮件', leftX, startY - rowGap, buttonWidth, buttonHeight, () => this.unread());
        this.addButton(panel, '邮件列表', rightX, startY - rowGap, buttonWidth, buttonHeight, () => this.mails());
        this.addButton(panel, '读第一封', leftX, startY - rowGap * 2, buttonWidth, buttonHeight, () => this.readFirstMail());
        this.addButton(panel, '世界聊天', rightX, startY - rowGap * 2, buttonWidth, buttonHeight, () => this.worldChat());
        this.addButton(panel, '私聊', leftX, startY - rowGap * 3, buttonWidth, buttonHeight, () => this.privateChat());
        this.addButton(panel, '连接推送', rightX, startY - rowGap * 3, buttonWidth, buttonHeight, () => this.connectPush());
        this.addButton(panel, '刷新登录', leftX, startY - rowGap * 4, buttonWidth, buttonHeight, () => this.refresh());
        this.addButton(panel, '角色注销', rightX, startY - rowGap * 4, buttonWidth, buttonHeight, () => this.logoutRole());
        this.addButton(panel, '退出登录', leftX, startY - rowGap * 5, buttonWidth, buttonHeight, () => this.logout());
        this.addButton(panel, '返回登录', rightX, startY - rowGap * 5, buttonWidth, buttonHeight, () => this.backToLogin());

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
                    this.log(`ERROR: ${errorText(e)}`);
                } finally {
                    this.busy = false;
                }
            })();
        });
        button.setPosition(x, y);
    }

    private async ping(): Promise<void> {
        this.log(`ping: ${JSON.stringify(await this.client.ping())}`);
    }

    private async roleDetail(): Promise<void> {
        const role = this.client.getActiveRole();
        if (!role) {
            this.log('没有角色');
            return;
        }
        this.log(`roleDetail: ${JSON.stringify(await this.client.roleDetail(role.roleId))}`);
    }

    private async unread(): Promise<void> {
        this.log(`unreadMailCount: ${await this.client.getUnreadMailCount()}`);
    }

    private async mails(): Promise<void> {
        this.log(`mails: ${JSON.stringify(await this.client.listMails(20))}`);
    }

    private async readFirstMail(): Promise<void> {
        const mails = await this.client.listMails(20);
        if (mails.length === 0) {
            this.log('没有邮件');
            return;
        }
        await this.client.readMail(mails[0].id);
        this.log(`readMail: ${mails[0].id}`);
    }

    private async worldChat(): Promise<void> {
        const role = this.client.getActiveRole();
        if (!role) {
            return;
        }
        await this.client.sendWorldChat(role.roleId, this.worldMessage);
        this.log(`worldChat 已发送: ${this.worldMessage}`);
    }

    private async privateChat(): Promise<void> {
        const role = this.client.getActiveRole();
        if (!role) {
            return;
        }
        const target = this.targetRoleId > 0 ? this.targetRoleId : role.roleId;
        await this.client.sendPrivateChat(role.roleId, target, 'Cocos 私聊测试');
        this.log(`privateChat 已发送 -> ${target}`);
    }

    private connectPush(): void {
        try {
            const push = this.client.connectPush();
            push.onState((state) => this.log(`pushState: ${state}`));
            push.onPush((message: PushMessage) => this.log(`push: ${JSON.stringify(message)}`));
            this.log('推送连接中');
        } catch (e) {
            this.log(`推送连接失败: ${errorText(e)}`);
        }
    }

    private async refresh(): Promise<void> {
        const response = await this.client.refresh();
        this.log(`refresh ok accessId=${response.accessId}`);
    }

    private async logoutRole(): Promise<void> {
        await this.client.logoutRole();
        this.log('角色已注销，推送已断开');
    }

    private async logout(): Promise<void> {
        await this.client.logout();
        this.log('已退出登录');
        director.loadScene('Login');
    }

    private backToLogin(): void {
        this.client.disconnectPush();
        director.loadScene('Login');
    }

    private setRoleInfo(value: string): void {
        if (this.roleInfoLabel) {
            this.roleInfoLabel.string = value;
        }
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

    onDestroy(): void {
        this.client.disconnectPush();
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

import { _decorator, Button, Color, Component, director, EditBox, Label } from 'cc';
import { GameClient, DEFAULT_BASE_URL, DEFAULT_PUSH_URL } from '../net/GameClient';
import {
    getEntryContext,
    getGameClient,
    loadAccountHistory,
    rememberAccount,
    setServers
} from '../net/ClientContext';
import { ApiError } from '../net/HttpClient';
import { LoginResponse } from '../net/Types';
import { AccountDropdown } from '../ui/AccountDropdown';
import { AnnouncementDialog } from '../ui/AnnouncementDialog';
import { RegisterDialog } from '../ui/RegisterDialog';
import { Toast } from '../ui/Toast';

const { ccclass, property } = _decorator;

const COLOR_OK = new Color(120, 220, 160, 255);
const COLOR_FAIL = new Color(235, 120, 120, 255);
const COLOR_WAIT = new Color(150, 166, 190, 255);

/**
 * 登录场景逻辑。界面节点全部在编辑器中搭建，
 * 这里只通过 @property 注入节点引用，按钮点击通过 Button clickEvents 绑定到本类的 public 方法。
 */
@ccclass('LoginScene')
export class LoginScene extends Component {
    @property({ tooltip: '服务器根地址' })
    public baseUrl = DEFAULT_BASE_URL;

    @property({ tooltip: '推送 WebSocket 地址' })
    public pushUrl = DEFAULT_PUSH_URL;

    @property({ tooltip: '渠道，例如 password/wechat_mini/douyin_mini' })
    public channel = 'password';

    @property({ tooltip: '平台，例如 web/android/ios/wechat' })
    public platform = 'web';

    @property({ tooltip: '默认测试账号，留空则不填充' })
    public defaultUsername = 'cocos_player';

    @property({ tooltip: '默认测试密码，留空则不填充' })
    public defaultPassword = 'test123456';

    @property({ type: EditBox, tooltip: '账号输入框' })
    public accountInput: EditBox | null = null;

    @property({ type: EditBox, tooltip: '密码输入框' })
    public passwordInput: EditBox | null = null;

    @property({ type: Button, tooltip: '登录按钮' })
    public loginButton: Button | null = null;

    @property({ type: Label, tooltip: '服务器检查结果' })
    public serverStatusLabel: Label | null = null;

    @property({ type: Toast, tooltip: '轻提示' })
    public toast: Toast | null = null;

    @property({ type: AnnouncementDialog, tooltip: '公告弹窗' })
    public announcementDialog: AnnouncementDialog | null = null;

    @property({ type: AccountDropdown, tooltip: '历史账号下拉框' })
    public accountDropdown: AccountDropdown | null = null;

    @property({ type: RegisterDialog, tooltip: '注册弹窗' })
    public registerDialog: RegisterDialog | null = null;

    private client: GameClient = null!;
    private busy = false;
    private historyList: string[] = [];

    onLoad(): void {
        this.client = getGameClient();
        this.client.setBaseUrl(this.baseUrl);
        this.client.setPushUrl(this.pushUrl);
        const context = getEntryContext();
        context.channel = this.channel;
        context.platform = this.platform;
    }

    start(): void {
        this.historyList = loadAccountHistory();
        const account = this.historyList.length > 0 ? this.historyList[0] : this.defaultUsername;
        if (this.accountInput) {
            this.accountInput.string = account;
        }
        if (this.passwordInput && account && account === this.defaultUsername && this.defaultPassword) {
            this.passwordInput.string = this.defaultPassword;
        }
        if (this.accountDropdown) {
            this.accountDropdown.onSelect = (username: string) => this.applyHistoryAccount(username);
        }
        if (this.registerDialog) {
            this.registerDialog.onSubmit = (username: string, password: string) => {
                void this.registerFlow(username, password);
            };
        }
        void this.checkServerOnce();
    }

    /** 服务器检查只在打开登录界面时执行一次，不做轮询。 */
    private async checkServerOnce(): Promise<void> {
        this.setServerStatus('正在检查服务器...', COLOR_WAIT);
        try {
            await this.client.getLoginHealth();
            const servers = await this.client.getServers(this.channel);
            setServers(servers);
            this.setServerStatus(`服务器正常 · 可用区服 ${servers.length} 个`, COLOR_OK);
        } catch (e) {
            this.setServerStatus(`服务器连接失败：${errorText(e)}`, COLOR_FAIL);
        }
    }

    /** Button clickEvents 入口：账号密码登录。 */
    onClickLogin(): void {
        if (this.busy) {
            return;
        }
        if (this.accountDropdown) {
            this.accountDropdown.close();
        }
        void this.loginFlow();
    }

    private async loginFlow(): Promise<void> {
        const username = (this.accountInput ? this.accountInput.string : '').trim();
        const password = this.passwordInput ? this.passwordInput.string : '';
        if (!username || !password) {
            this.showToast('请输入账号和密码');
            return;
        }

        this.busy = true;
        this.setLoginEnabled(false);
        this.showToast('登录中...', 1.2);
        try {
            const response = await this.client.loginPassword({ username, password });
            this.finishLogin(username, response, '登录成功');
        } catch (e) {
            this.showToast(errorText(e), 2.4);
            this.setLoginEnabled(true);
            this.busy = false;
        }
    }

    /** Button clickEvents 入口：打开注册弹窗。 */
    onClickRegister(): void {
        if (this.registerDialog) {
            this.registerDialog.open();
        }
    }

    private async registerFlow(username: string, password: string): Promise<void> {
        if (this.busy) {
            return;
        }
        this.busy = true;
        this.setLoginEnabled(false);
        this.showToast('注册中...', 1.2);
        try {
            const response = await this.client.register({
                username,
                password,
                nickname: username
            });
            this.finishLogin(username, response, '注册成功');
        } catch (e) {
            this.showToast(`注册失败：${errorText(e)}`, 2.4);
            this.setLoginEnabled(true);
            this.busy = false;
        }
    }

    /** Button clickEvents 入口：展开/收起历史账号下拉框。 */
    onClickHistory(): void {
        const dropdown = this.accountDropdown;
        if (!dropdown) {
            return;
        }
        if (dropdown.isOpen) {
            dropdown.close();
            return;
        }
        if (this.historyList.length === 0) {
            this.showToast('暂无历史账号，登录后自动记录');
            return;
        }
        dropdown.open(this.historyList);
    }

    /** 下拉框选中历史账号：只回填账号，密码需要重新输入。 */
    private applyHistoryAccount(username: string): void {
        if (this.accountInput) {
            this.accountInput.string = username;
        }
        if (this.passwordInput) {
            this.passwordInput.string = '';
        }
    }

    private finishLogin(username: string, response: LoginResponse, message: string): void {
        rememberAccount(username);
        this.historyList = loadAccountHistory();
        getEntryContext().nickname = response.nickname || username;
        this.showToast(message);
        this.scheduleOnce(() => {
            director.loadScene('Game', (err) => {
                if (err) {
                    this.showToast(`进入游戏场景失败：${err.message || err}`, 2.4);
                    this.setLoginEnabled(true);
                    this.busy = false;
                }
            });
        }, 0.9);
    }

    /** Button clickEvents 入口：公告。 */
    onClickAnnouncement(): void {
        void this.openAnnouncement();
    }

    private async openAnnouncement(): Promise<void> {
        const dialog = this.announcementDialog;
        if (!dialog) {
            return;
        }
        dialog.open('公告加载中...');
        try {
            const list = await this.client.getAnnouncements(this.channel, 10);
            if (list.length === 0) {
                dialog.open('暂无公告');
                return;
            }
            const text = list
                .map((item, index) => `${index + 1}. ${item.title}\n${item.content}`)
                .join('\n\n');
            dialog.open(text);
        } catch (e) {
            dialog.open(`公告加载失败\n${errorText(e)}`);
        }
    }

    /** Button clickEvents 入口：Google 登录（暂未接入）。 */
    onClickGoogle(): void {
        this.showToast('Google 登录暂未开放');
    }

    /** Button clickEvents 入口：iOS 登录（暂未接入）。 */
    onClickIos(): void {
        this.showToast('iOS 登录暂未开放');
    }

    /** Button clickEvents 入口：微信登录（暂未接入）。 */
    onClickWechat(): void {
        this.showToast('微信登录暂未开放');
    }

    /** Button clickEvents 入口：抖音登录（暂未接入）。 */
    onClickDouyin(): void {
        this.showToast('抖音登录暂未开放');
    }

    private showToast(message: string, duration = 1.8): void {
        if (this.toast) {
            this.toast.show(message, duration);
        }
    }

    private setLoginEnabled(enabled: boolean): void {
        if (this.loginButton) {
            this.loginButton.interactable = enabled;
        }
    }

    private setServerStatus(text: string, color: Color): void {
        if (!this.serverStatusLabel) {
            return;
        }
        this.serverStatusLabel.string = text;
        this.serverStatusLabel.color = color;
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

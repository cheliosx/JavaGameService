import { _decorator, Component, director, Label } from 'cc';
import { GameClient } from '../net/GameClient';
import { getEntryContext, getGameClient, pickServerId, setServers } from '../net/ClientContext';
import { ApiError } from '../net/HttpClient';
import { PushMessage, RoleInfo } from '../net/Types';
import { Marquee } from '../ui/Marquee';
import { Toast } from '../ui/Toast';

const { ccclass, property } = _decorator;

const PUSH_TYPE_LABELS: Record<string, string> = {
    WORLD_CHAT: '世界',
    PRIVATE_CHAT: '私聊',
    MAIL: '邮件',
    SYSTEM: '系统',
    ANNOUNCEMENT: '公告'
};

/**
 * 游戏场景逻辑。界面节点在编辑器中搭建，
 * 进入场景后先获取角色，没有角色时自动创建，然后进入游戏并连接推送。
 */
@ccclass('GameScene')
export class GameScene extends Component {
    @property({ type: Label, tooltip: '角色信息' })
    public roleLabel: Label | null = null;

    @property({ type: Label, tooltip: '状态提示' })
    public statusLabel: Label | null = null;

    @property({ type: Marquee, tooltip: '跑马灯' })
    public marquee: Marquee | null = null;

    @property({ type: Toast, tooltip: '轻提示' })
    public toast: Toast | null = null;

    @property({ tooltip: '没有角色时自动创建的角色名' })
    public roleName = 'Cocos玩家';

    @property({ tooltip: '渠道，用于拉取区服列表' })
    public channel = 'password';

    private client: GameClient = null!;

    onLoad(): void {
        this.client = getGameClient();
        getEntryContext().channel = this.channel;
    }

    start(): void {
        if (this.marquee) {
            this.marquee.setMessage('欢迎来到游戏世界，祝您游戏愉快！');
        }
        void this.enterGameFlow();
    }

    private async enterGameFlow(): Promise<void> {
        if (!this.client.hasSession()) {
            this.setStatus('登录已失效，请重新登录');
            this.showToast('登录已失效，请重新登录');
            this.scheduleOnce(() => director.loadScene('Login'), 0.9);
            return;
        }

        try {
            if (!this.client.getActiveRole()) {
                this.setStatus('正在获取角色...');
                let role = (await this.client.listRoles())[0];
                if (!role) {
                    const serverId = await this.resolveServerId();
                    if (!serverId) {
                        throw new Error('没有可用区服，无法创建角色');
                    }
                    this.setStatus('正在创建角色...');
                    role = await this.createRoleWithFallback(serverId);
                    this.showToast(`角色 ${role.name} 创建成功`);
                }
                this.setStatus('正在进入游戏...');
                await this.client.enterGame(role.id);
            }

            void this.refreshRoleInfo();
            this.setStatus('已进入游戏');
            this.connectPush();
        } catch (e) {
            this.setStatus(`进入游戏失败：${errorText(e)}`);
            this.showToast(errorText(e), 2.4);
        }
    }

    private async resolveServerId(): Promise<number> {
        const cached = pickServerId();
        if (cached > 0) {
            return cached;
        }
        const servers = await this.client.getServers(this.channel);
        setServers(servers);
        return pickServerId();
    }

    /** 角色名重复时（服务端 40005）追加账号尾号再试一次。 */
    private async createRoleWithFallback(serverId: number): Promise<RoleInfo> {
        const base = this.roleName || 'Cocos玩家';
        const session = this.client.getSession();
        const suffix = session ? session.accountId.slice(-4) : String(Date.now()).slice(-4);
        const names = [base, `${base}${suffix}`];
        let lastError: unknown = null;
        for (const name of names) {
            try {
                return await this.client.createRole({ serverId, name, avatar: '' });
            } catch (e) {
                lastError = e;
                const nameTaken = e instanceof ApiError && e.code === 40005;
                if (!nameTaken) {
                    throw e;
                }
            }
        }
        throw lastError;
    }

    private async refreshRoleInfo(): Promise<void> {
        const active = this.client.getActiveRole();
        if (!active) {
            return;
        }
        try {
            const role = await this.client.roleDetail(active.roleId);
            this.setRoleText(`${role.name}  Lv.${role.level}  ·  区服 ${role.serverName || active.serverId}`);
        } catch (e) {
            this.setRoleText(`角色 ID ${active.roleId}  ·  区服 ${active.serverId}`);
        }
    }

    private connectPush(): void {
        try {
            const push = this.client.connectPush();
            push.onState((state) => this.setStatus(`推送连接：${state}`));
            push.onPush((message: PushMessage) => this.onPushMessage(message));
        } catch (e) {
            this.setStatus(`推送连接失败：${errorText(e)}`);
        }
    }

    private onPushMessage(message: PushMessage): void {
        const label = PUSH_TYPE_LABELS[message.type] || '消息';
        const content = message.content || message.title;
        if (content && this.marquee) {
            this.marquee.push(`[${label}] ${content}`);
        }
    }

    /** Button clickEvents 入口：退出登录并返回登录界面。 */
    onClickLogout(): void {
        void this.logoutFlow();
    }

    private async logoutFlow(): Promise<void> {
        try {
            await this.client.logoutRole();
        } catch (e) {
            // 角色注销失败也要清理本地登录态。
        }
        try {
            await this.client.logout();
        } catch (e) {
            this.client.clearSession();
            this.client.disconnectPush();
        }
        director.loadScene('Login');
    }

    private setRoleText(text: string): void {
        if (this.roleLabel) {
            this.roleLabel.string = text;
        }
    }

    private setStatus(text: string): void {
        if (this.statusLabel) {
            this.statusLabel.string = text;
        }
    }

    private showToast(message: string, duration = 1.8): void {
        if (this.toast) {
            this.toast.show(message, duration);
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

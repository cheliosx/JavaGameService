import { sys } from 'cc';
import { GameClient } from './GameClient';
import { ServerInfo } from './Types';

/** 跨场景共享的登录入口上下文。 */
export interface EntryContext {
    channel: string;
    platform: string;
    nickname: string;
    roleName: string;
    servers: ServerInfo[];
}

const context: EntryContext = {
    channel: 'password',
    platform: 'web',
    nickname: '',
    roleName: 'Cocos玩家',
    servers: []
};

let sharedClient: GameClient | null = null;

/** 登录场景与游戏场景共用一个 GameClient，登录态、推送连接保持连续。 */
export function getGameClient(): GameClient {
    if (!sharedClient) {
        sharedClient = new GameClient();
    }
    return sharedClient;
}

export function getEntryContext(): EntryContext {
    return context;
}

export function setServers(servers: ServerInfo[]): void {
    context.servers = servers;
}

/** 优先推荐区服，其次第一个区服；没有区服返回 0。 */
export function pickServerId(): number {
    const list = context.servers;
    if (list.length === 0) {
        return 0;
    }
    const recommended = list.find((item) => item.recommended);
    return (recommended || list[0]).id;
}

const ACCOUNT_KEY = 'chelios.client.accounts';
const MAX_ACCOUNTS = 4;

/** 历史登录账号（只记录账号，不保存密码），最新的排在最前。 */
export function loadAccountHistory(): string[] {
    try {
        const raw = sys.localStorage.getItem(ACCOUNT_KEY);
        if (!raw) {
            return [];
        }
        const parsed = JSON.parse(raw) as unknown;
        if (!Array.isArray(parsed)) {
            return [];
        }
        return parsed
            .filter((item): item is string => typeof item === 'string' && item.length > 0)
            .slice(0, MAX_ACCOUNTS);
    } catch (e) {
        return [];
    }
}

/** 登录/注册成功后记录账号。 */
export function rememberAccount(username: string): void {
    if (!username) {
        return;
    }
    const list = loadAccountHistory().filter((item) => item !== username);
    list.unshift(username);
    try {
        sys.localStorage.setItem(ACCOUNT_KEY, JSON.stringify(list.slice(0, MAX_ACCOUNTS)));
    } catch (e) {
        // 本地存储不可用时只保留内存态。
    }
}

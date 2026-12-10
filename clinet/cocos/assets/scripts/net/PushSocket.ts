import { PushMessage } from './Types';

export type PushMessageHandler = (message: PushMessage) => void;
export type PushStateHandler = (state: 'connected' | 'disconnected' | 'error') => void;

interface PushFrame {
    cmd: 'connected' | 'push' | 'pong';
    data?: PushMessage | Record<string, unknown>;
    timestamp?: number;
}

/**
 * 推送服 WebSocket 客户端。
 * 地址示例：ws://game.my-test.com/ws?token=角色登录 pushToken
 */
export class PushSocket {
    private readonly baseUrl: string;
    private token: string;
    private ws: WebSocket | null = null;
    private heartbeatTimer: ReturnType<typeof setInterval> | null = null;
    private reconnectTimer: ReturnType<typeof setTimeout> | null = null;
    private reconnectAttempts = 0;
    private manuallyClosed = false;
    private pushHandler: PushMessageHandler | null = null;
    private stateHandler: PushStateHandler | null = null;

    constructor(baseUrl: string, token: string) {
        this.baseUrl = baseUrl;
        this.token = token;
    }

    onPush(handler: PushMessageHandler): this {
        this.pushHandler = handler;
        return this;
    }

    onState(handler: PushStateHandler): this {
        this.stateHandler = handler;
        return this;
    }

    connect(): void {
        this.manuallyClosed = false;
        this.open();
    }

    updateToken(token: string): void {
        this.token = token;
    }

    close(): void {
        this.manuallyClosed = true;
        this.clearTimers();
        if (this.ws) {
            try {
                this.ws.close();
            } catch (e) {
                // ignore
            }
            this.ws = null;
        }
        this.emitState('disconnected');
    }

    send(text: string): boolean {
        if (this.ws && this.ws.readyState === 1) {
            this.ws.send(text);
            return true;
        }
        return false;
    }

    private open(): void {
        this.clearReconnectTimer();
        this.emitState('disconnected');
        const WebSocketCtor = (globalThis as any).WebSocket;
        if (!WebSocketCtor) {
            this.emitState('error');
            return;
        }
        const url = this.buildUrl();
        try {
            const ws = new WebSocketCtor(url) as WebSocket;
            this.ws = ws;
            ws.onopen = () => {
                this.emitState('connected');
                this.startHeartbeat();
            };
            ws.onmessage = (event: MessageEvent) => this.handleMessage(event.data);
            ws.onerror = () => this.emitState('error');
            ws.onclose = (event: CloseEvent) => this.handleClose(event.code);
        } catch (e) {
            this.emitState('error');
            this.scheduleReconnect();
        }
    }

    private buildUrl(): string {
        if (/[?&]token=/.test(this.baseUrl)) {
            return this.baseUrl;
        }
        const separator = this.baseUrl.includes('?') ? '&' : '?';
        return `${this.baseUrl}${separator}token=${encodeURIComponent(this.token)}`;
    }

    private handleMessage(raw: unknown): void {
        if (typeof raw !== 'string') {
            return;
        }
        let frame: PushFrame;
        try {
            frame = JSON.parse(raw) as PushFrame;
        } catch (e) {
            return;
        }
        if (!frame || !frame.cmd) {
            return;
        }
        if (frame.cmd === 'push' && frame.data && this.pushHandler) {
            this.pushHandler(frame.data as PushMessage);
        }
        if (frame.cmd === 'connected') {
            this.reconnectAttempts = 0;
            this.emitState('connected');
        }
    }

    private startHeartbeat(): void {
        this.stopHeartbeat();
        this.heartbeatTimer = setInterval(() => {
            this.send('ping');
        }, 30000);
    }

    private stopHeartbeat(): void {
        if (this.heartbeatTimer !== null) {
            clearInterval(this.heartbeatTimer);
            this.heartbeatTimer = null;
        }
    }

    private handleClose(code: number): void {
        this.stopHeartbeat();
        this.ws = null;
        this.emitState('disconnected');
        // 4001 是推送 token 无效，重连没有意义；需要角色重新登录拿新 token。
        if (this.manuallyClosed || code === 4001) {
            return;
        }
        this.scheduleReconnect();
    }

    private scheduleReconnect(): void {
        this.clearReconnectTimer();
        this.reconnectAttempts++;
        if (this.reconnectAttempts > 10) {
            this.emitState('error');
            return;
        }
        const delay = Math.min(10000, 1000 * this.reconnectAttempts);
        this.reconnectTimer = setTimeout(() => this.open(), delay);
    }

    private clearTimers(): void {
        this.stopHeartbeat();
        this.clearReconnectTimer();
    }

    private clearReconnectTimer(): void {
        if (this.reconnectTimer !== null) {
            clearTimeout(this.reconnectTimer);
            this.reconnectTimer = null;
        }
    }

    private emitState(state: 'connected' | 'disconnected' | 'error'): void {
        if (this.stateHandler) {
            this.stateHandler(state);
        }
    }
}

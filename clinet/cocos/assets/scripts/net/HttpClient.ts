import { ApiEnvelope } from './Types';
import { randomNonce, signRequest } from './HmacSha256';

export interface AuthCredentials {
    accessId: string;
    secret: string;
}

export interface RequestOptions {
    params?: Record<string, string | number | boolean | undefined | null>;
    body?: unknown;
    signed?: boolean;
    headers?: Record<string, string>;
    timeoutMs?: number;
}

/** 服务端业务错误，HTTP 状态通常仍是 200。 */
export class ApiError extends Error {
    public readonly code: number;

    constructor(code: number, message: string) {
        super(message);
        this.name = 'ApiError';
        this.code = code;
    }
}

/**
 * 登录服/游戏服统一 HTTP 客户端。
 * signed=true 时自动生成 X-Access-Id / X-Timestamp / X-Nonce / X-Sign。
 */
export class HttpClient {
    private baseUrl: string;
    private readonly authProvider: () => AuthCredentials | null;
    private defaultTimeoutMs: number;

    constructor(baseUrl: string, authProvider: () => AuthCredentials | null, timeoutMs = 15000) {
        this.baseUrl = baseUrl.replace(/\/+$/, '');
        this.authProvider = authProvider;
        this.defaultTimeoutMs = timeoutMs;
    }

    setBaseUrl(baseUrl: string): void {
        this.baseUrl = baseUrl.replace(/\/+$/, '');
    }

    getBaseUrl(): string {
        return this.baseUrl;
    }

    get<T>(path: string, options: RequestOptions = {}): Promise<T> {
        return this.request<T>('GET', path, options);
    }

    post<T>(path: string, body?: unknown, options: RequestOptions = {}): Promise<T> {
        return this.request<T>('POST', path, { ...options, body });
    }

    put<T>(path: string, body?: unknown, options: RequestOptions = {}): Promise<T> {
        return this.request<T>('PUT', path, { ...options, body });
    }

    delete<T>(path: string, options: RequestOptions = {}): Promise<T> {
        return this.request<T>('DELETE', path, options);
    }

    private async request<T>(method: string, path: string, options: RequestOptions): Promise<T> {
        const pathWithQuery = buildPathWithQuery(path, options.params);
        const headers: Record<string, string> = {
            Accept: 'application/json',
            ...(options.headers || {})
        };
        const upperMethod = method.toUpperCase();
        if (options.signed) {
            const auth = this.authProvider();
            if (!auth || !auth.accessId || !auth.secret) {
                throw new ApiError(40100, '尚未登录或登录态缺失');
            }
            const timestamp = Date.now();
            const nonce = randomNonce();
            headers['X-Access-Id'] = auth.accessId;
            headers['X-Timestamp'] = String(timestamp);
            headers['X-Nonce'] = nonce;
            headers['X-Sign'] = signRequest(auth.secret, upperMethod, pathWithQuery,
                auth.accessId, timestamp, nonce);
        }

        let bodyText: string | null = null;
        if (options.body !== undefined) {
            headers['Content-Type'] = 'application/json;charset=UTF-8';
            bodyText = JSON.stringify(options.body);
        }

        const responseText = await send(this.baseUrl + pathWithQuery, upperMethod, headers,
            bodyText, options.timeoutMs || this.defaultTimeoutMs);
        let envelope: ApiEnvelope<T>;
        try {
            envelope = JSON.parse(responseText) as ApiEnvelope<T>;
        } catch (e) {
            throw new ApiError(50000, '服务器返回格式错误');
        }
        if (!envelope || typeof envelope.code !== 'number') {
            throw new ApiError(50000, '服务器返回格式错误');
        }
        if (envelope.code !== 0) {
            throw new ApiError(envelope.code, envelope.message || '请求失败');
        }
        return envelope.data;
    }
}

function buildPathWithQuery(path: string, params?: RequestOptions['params']): string {
    const normalizedPath = path.startsWith('/') ? path : `/${path}`;
    if (!params) {
        return normalizedPath;
    }
    const pairs: string[] = [];
    for (const key of Object.keys(params)) {
        const value = params[key];
        if (value === undefined || value === null) {
            continue;
        }
        pairs.push(`${encodeURIComponent(key)}=${encodeURIComponent(String(value))}`);
    }
    return pairs.length === 0 ? normalizedPath : `${normalizedPath}?${pairs.join('&')}`;
}

function send(url: string, method: string, headers: Record<string, string>, body: string | null,
              timeoutMs: number): Promise<string> {
    if (typeof XMLHttpRequest !== 'undefined') {
        return sendWithXhr(url, method, headers, body, timeoutMs);
    }
    if (typeof fetch !== 'undefined') {
        return sendWithFetch(url, method, headers, body, timeoutMs);
    }
    return Promise.reject(new ApiError(50000, '当前环境不支持 HTTP 请求'));
}

function sendWithXhr(url: string, method: string, headers: Record<string, string>, body: string | null,
                     timeoutMs: number): Promise<string> {
    return new Promise<string>((resolve, reject) => {
        const xhr = new XMLHttpRequest();
        xhr.open(method, url, true);
        xhr.timeout = timeoutMs;
        for (const key of Object.keys(headers)) {
            xhr.setRequestHeader(key, headers[key]);
        }
        xhr.onload = () => {
            if (xhr.status >= 200 && xhr.status < 300) {
                resolve(xhr.responseText || '');
            } else {
                reject(new ApiError(xhr.status || 50000, `HTTP ${xhr.status}`));
            }
        };
        xhr.onerror = () => reject(new ApiError(50000, '网络请求失败'));
        xhr.ontimeout = () => reject(new ApiError(50000, '网络请求超时'));
        xhr.send(body);
    });
}

async function sendWithFetch(url: string, method: string, headers: Record<string, string>, body: string | null,
                             timeoutMs: number): Promise<string> {
    const controller = typeof AbortController !== 'undefined' ? new AbortController() : null;
    const timer = controller ? setTimeout(() => controller.abort(), timeoutMs) : null;
    try {
        const response = await fetch(url, {
            method,
            headers,
            body: body === null ? undefined : body,
            signal: controller ? controller.signal : undefined
        });
        if (!response.ok) {
            throw new ApiError(response.status, `HTTP ${response.status}`);
        }
        return await response.text();
    } catch (e) {
        if (e instanceof ApiError) {
            throw e;
        }
        throw new ApiError(50000, '网络请求失败');
    } finally {
        if (timer !== null) {
            clearTimeout(timer);
        }
    }
}

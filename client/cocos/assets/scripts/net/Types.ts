/**
 * 服务端协议模型。字段名保持与 Java DTO 的 Jackson 输出一致。
 */

export interface ApiEnvelope<T> {
    code: number;
    message: string;
    data: T;
    timestamp?: number;
}

export interface ChannelInfo {
    code: string;
    label: string;
    thirdParty: boolean;
}

export interface ServerInfo {
    id: number;
    name: string;
    host: string;
    port: number;
    recommended: boolean;
    status: number;
    icon: string;
    description: string;
}

export interface AnnouncementInfo {
    id: number;
    title: string;
    content: string;
    type: number;
    priority: number;
    startTime: string | null;
    endTime: string | null;
    createdAt: string | null;
}

export interface ClientConfigRequest {
    channel?: string;
    platform?: string;
    promoCode?: string;
    promoChannel?: string;
    appVersion?: string;
    deviceId?: string;
    extra?: Record<string, string>;
}

export interface ClientConfigResponse {
    serverDomain: string;
    config: Record<string, unknown>;
}

export interface LoginResponse {
    accountId: string;
    accessId: string;
    secret: string;
    channel: string;
    nickname: string;
    avatar: string;
    expiresAt: number;
    newUser: boolean;
}

export interface MeResponse {
    accountId: string;
    accessId: string;
    channel: string;
    nickname: string;
    avatar: string;
    expiresAt: number;
}

export interface RoleInfo {
    id: number;
    accountId: number;
    serverId: number;
    serverName: string;
    name: string;
    level: number;
    exp: number;
    gold: number;
    diamond: number;
    avatar: string;
    status: number;
    createdAt: string | null;
    lastLoginAt: string | null;
}

export interface RoleLoginResponse {
    role: RoleInfo;
    pushToken: string;
    pushUrl: string;
    pushExpiresAt: number;
    unreadMailCount: number;
}

export interface PingResponse {
    accountId: string;
    channel: string;
    nickname: string;
    serverTime: number;
}

export interface MailInfo {
    id: number;
    accountId: number;
    serverId: number | null;
    title: string;
    content: string;
    mailType: string;
    status: number;
    createdAt: string | null;
    readAt: string | null;
}

export type PushType = 'WORLD_CHAT' | 'PRIVATE_CHAT' | 'MAIL' | 'SYSTEM' | 'ANNOUNCEMENT';
export type PushScope = 'GLOBAL' | 'PRIVATE';

export interface PushMessage {
    type: PushType;
    scope: PushScope;
    userId: number | null;
    roleId: number | null;
    serverId: number | null;
    title: string;
    content: string;
    data: Record<string, unknown>;
    createdAt: number;
}

export interface CreateRolePayload {
    serverId: number;
    name: string;
    avatar?: string;
}

export interface LoginPasswordPayload {
    username: string;
    password: string;
}

export interface RegisterPayload {
    username: string;
    password: string;
    nickname?: string;
}

export interface ThirdLoginPayload {
    code: string;
    anonymousCode?: string;
    nickname?: string;
    avatar?: string;
}

export interface WorldChatPayload {
    roleId: number;
    content: string;
}

export interface PrivateChatPayload {
    fromRoleId: number;
    targetRoleId: number;
    content: string;
}

export interface Envelope<T> {
    code: number;
    message: string;
    data: T;
}

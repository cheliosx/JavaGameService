System.register(["__unresolved_0", "cc", "__unresolved_1", "__unresolved_2"], function (_export, _context) {
  "use strict";

  var _reporterNs, _cclegacy, __checkObsolete__, __checkObsoleteInNamespace__, sys, HttpClient, PushSocket, GameClient, _crd, DEFAULT_BASE_URL, DEFAULT_PUSH_URL, SESSION_KEY, ACTIVE_ROLE_KEY;

  function writeJson(key, value) {
    try {
      sys.localStorage.setItem(key, JSON.stringify(value));
    } catch (e) {// 本地存储不可用时只保留内存态。
    }
  }

  function readJson(key) {
    try {
      const value = sys.localStorage.getItem(key);
      return value ? JSON.parse(value) : null;
    } catch (e) {
      return null;
    }
  }

  function _reportPossibleCrUseOfHttpClient(extras) {
    _reporterNs.report("HttpClient", "./HttpClient", _context.meta, extras);
  }

  function _reportPossibleCrUseOfAuthCredentials(extras) {
    _reporterNs.report("AuthCredentials", "./HttpClient", _context.meta, extras);
  }

  function _reportPossibleCrUseOfPushSocket(extras) {
    _reporterNs.report("PushSocket", "./PushSocket", _context.meta, extras);
  }

  function _reportPossibleCrUseOfAnnouncementInfo(extras) {
    _reporterNs.report("AnnouncementInfo", "./Types", _context.meta, extras);
  }

  function _reportPossibleCrUseOfChannelInfo(extras) {
    _reporterNs.report("ChannelInfo", "./Types", _context.meta, extras);
  }

  function _reportPossibleCrUseOfClientConfigRequest(extras) {
    _reporterNs.report("ClientConfigRequest", "./Types", _context.meta, extras);
  }

  function _reportPossibleCrUseOfClientConfigResponse(extras) {
    _reporterNs.report("ClientConfigResponse", "./Types", _context.meta, extras);
  }

  function _reportPossibleCrUseOfCreateRolePayload(extras) {
    _reporterNs.report("CreateRolePayload", "./Types", _context.meta, extras);
  }

  function _reportPossibleCrUseOfLoginPasswordPayload(extras) {
    _reporterNs.report("LoginPasswordPayload", "./Types", _context.meta, extras);
  }

  function _reportPossibleCrUseOfLoginResponse(extras) {
    _reporterNs.report("LoginResponse", "./Types", _context.meta, extras);
  }

  function _reportPossibleCrUseOfMailInfo(extras) {
    _reporterNs.report("MailInfo", "./Types", _context.meta, extras);
  }

  function _reportPossibleCrUseOfMeResponse(extras) {
    _reporterNs.report("MeResponse", "./Types", _context.meta, extras);
  }

  function _reportPossibleCrUseOfPingResponse(extras) {
    _reporterNs.report("PingResponse", "./Types", _context.meta, extras);
  }

  function _reportPossibleCrUseOfPrivateChatPayload(extras) {
    _reporterNs.report("PrivateChatPayload", "./Types", _context.meta, extras);
  }

  function _reportPossibleCrUseOfPushMessage(extras) {
    _reporterNs.report("PushMessage", "./Types", _context.meta, extras);
  }

  function _reportPossibleCrUseOfRegisterPayload(extras) {
    _reporterNs.report("RegisterPayload", "./Types", _context.meta, extras);
  }

  function _reportPossibleCrUseOfRoleInfo(extras) {
    _reporterNs.report("RoleInfo", "./Types", _context.meta, extras);
  }

  function _reportPossibleCrUseOfRoleLoginResponse(extras) {
    _reporterNs.report("RoleLoginResponse", "./Types", _context.meta, extras);
  }

  function _reportPossibleCrUseOfServerInfo(extras) {
    _reporterNs.report("ServerInfo", "./Types", _context.meta, extras);
  }

  function _reportPossibleCrUseOfThirdLoginPayload(extras) {
    _reporterNs.report("ThirdLoginPayload", "./Types", _context.meta, extras);
  }

  function _reportPossibleCrUseOfWorldChatPayload(extras) {
    _reporterNs.report("WorldChatPayload", "./Types", _context.meta, extras);
  }

  _export("GameClient", void 0);

  return {
    setters: [function (_unresolved_) {
      _reporterNs = _unresolved_;
    }, function (_cc) {
      _cclegacy = _cc.cclegacy;
      __checkObsolete__ = _cc.__checkObsolete__;
      __checkObsoleteInNamespace__ = _cc.__checkObsoleteInNamespace__;
      sys = _cc.sys;
    }, function (_unresolved_2) {
      HttpClient = _unresolved_2.HttpClient;
    }, function (_unresolved_3) {
      PushSocket = _unresolved_3.PushSocket;
    }],
    execute: function () {
      _crd = true;

      _cclegacy._RF.push({}, "2196b+oYcJGz5yqq5QvUFjs", "GameClient", undefined);

      __checkObsolete__(['sys']);

      _export("DEFAULT_BASE_URL", DEFAULT_BASE_URL = 'http://game.my-test.com');

      _export("DEFAULT_PUSH_URL", DEFAULT_PUSH_URL = 'ws://game.my-test.com/ws');

      SESSION_KEY = 'chelios.client.session';
      ACTIVE_ROLE_KEY = 'chelios.client.activeRole';
      /**
       * 登录服 + 游戏服 + 推送服完整客户端。
       * 所有 HTTP 响应自动解包 ApiResult.data，业务错误抛 ApiError。
       */

      _export("GameClient", GameClient = class GameClient {
        constructor(baseUrl = DEFAULT_BASE_URL, pushUrl = DEFAULT_PUSH_URL) {
          this.http = void 0;
          this.pushBaseUrl = void 0;
          this.pushSocket = null;
          this.session = null;
          this.activeRole = null;
          this.pushBaseUrl = pushUrl;
          this.session = readJson(SESSION_KEY);
          this.activeRole = readJson(ACTIVE_ROLE_KEY);
          this.http = new (_crd && HttpClient === void 0 ? (_reportPossibleCrUseOfHttpClient({
            error: Error()
          }), HttpClient) : HttpClient)(baseUrl, () => this.session, 15000);
        } // ---------------------------------------------------------------------
        // 登录服：客户端启动与元数据
        // ---------------------------------------------------------------------


        async getClientConfig(request) {
          return this.http.post('/api/client/config', request);
        }

        async getChannels() {
          return this.http.get('/api/meta/channels');
        }

        async getLoginHealth() {
          return this.http.get('/api/meta/health');
        }

        async getServers(channel = 'password') {
          return this.http.get('/api/servers', {
            params: {
              channel
            }
          });
        }

        async getAnnouncements(channel = 'password', limit = 20) {
          return this.http.get('/api/announcements', {
            params: {
              channel,
              limit
            }
          });
        } // ---------------------------------------------------------------------
        // 登录服：账号
        // ---------------------------------------------------------------------


        async register(payload) {
          const response = await this.http.post('/api/auth/register', payload);
          this.applyLogin(response, true);
          return response;
        }

        async loginPassword(payload) {
          const response = await this.http.post('/api/auth/login/password', payload);
          this.applyLogin(response, true);
          return response;
        }

        async loginWechat(payload) {
          return this.loginThird('wechat_mini', payload);
        }

        async loginDouyin(payload) {
          return this.loginThird('douyin_mini', payload);
        }

        async loginGoogle(payload) {
          return this.loginThird('google', payload);
        }

        async loginIos(payload) {
          return this.loginThird('apple_ios', payload);
        }
        /** 通用第三方入口：wechat_mini / douyin_mini / google / apple_ios。 */


        async loginThird(channel, payload) {
          const response = await this.http.post(`/api/auth/login/third/${encodeURIComponent(channel)}`, payload);
          this.applyLogin(response, true);
          return response;
        }

        async me() {
          return this.http.get('/api/auth/me', {
            signed: true
          });
        }
        /** 刷新登录态；服务端会轮换 accessId/secret。 */


        async refresh() {
          const response = await this.http.post('/api/auth/refresh', undefined, {
            signed: true
          });
          this.applyLogin(response);
          return response;
        }

        async logout() {
          try {
            if (this.hasSession()) {
              await this.http.post('/api/auth/logout', undefined, {
                signed: true
              });
            }
          } finally {
            this.disconnectPush();
            this.clearSession();
          }
        } // ---------------------------------------------------------------------
        // 游戏服：连通性、角色
        // ---------------------------------------------------------------------


        async getGameHealth() {
          return this.http.get('/api/game/health');
        }

        async ping() {
          return this.http.get('/api/game/role/ping', {
            signed: true
          });
        }

        async createRole(payload) {
          return this.http.post('/api/game/role/create', payload, {
            signed: true
          });
        }

        async listRoles(serverId) {
          return this.http.get('/api/game/role/list', {
            signed: true,
            params: serverId === undefined ? undefined : {
              serverId
            }
          });
        }

        async roleDetail(roleId) {
          return this.http.get(`/api/game/role/${roleId}`, {
            signed: true
          });
        }
        /** 角色进入游戏，返回 pushToken / pushUrl / 未读邮件数。 */


        async enterGame(roleId) {
          const response = await this.http.post('/api/game/role/login', {
            roleId
          }, {
            signed: true
          });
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

        async logoutRole(pushToken) {
          var _this$activeRole;

          const token = pushToken || ((_this$activeRole = this.activeRole) == null ? void 0 : _this$activeRole.pushToken);

          try {
            await this.http.post('/api/game/role/logout', token ? {
              pushToken: token
            } : {}, {
              signed: true
            });
          } finally {
            var _this$activeRole2;

            if (!pushToken || token === ((_this$activeRole2 = this.activeRole) == null ? void 0 : _this$activeRole2.pushToken)) {
              this.disconnectPush();
              this.activeRole = null;
              sys.localStorage.removeItem(ACTIVE_ROLE_KEY);
            }
          }
        }

        async getUnreadMailCount() {
          const data = await this.http.get('/api/game/role/unread-mail-count', {
            signed: true
          });
          return data.count;
        } // ---------------------------------------------------------------------
        // 游戏服：邮件、聊天
        // ---------------------------------------------------------------------


        async listMails(limit = 50) {
          return this.http.get('/api/game/mail/list', {
            signed: true,
            params: {
              limit
            }
          });
        }

        async readMail(mailId) {
          await this.http.post(`/api/game/mail/${mailId}/read`, undefined, {
            signed: true
          });
        }

        async sendWorldChat(roleId, content) {
          const payload = {
            roleId,
            content
          };
          await this.http.post('/api/game/push/world-chat', payload, {
            signed: true
          });
        }

        async sendPrivateChat(fromRoleId, targetRoleId, content) {
          const payload = {
            fromRoleId,
            targetRoleId,
            content
          };
          await this.http.post('/api/game/push/private-chat', payload, {
            signed: true
          });
        } // ---------------------------------------------------------------------
        // 推送 WebSocket
        // ---------------------------------------------------------------------

        /**
         * 连接推送服。默认使用角色登录返回的 pushUrl；
         * 如果返回的是 127.0.0.1/localhost，则替换成客户端配置的 game.my-test.com 地址。
         */


        connectPush(overridePushUrl) {
          if (!this.activeRole) {
            throw new Error('请先调用 enterGame(roleId)');
          }

          const token = this.activeRole.pushToken;
          const returnedUrl = overridePushUrl || this.activeRole.pushUrl || this.pushBaseUrl;
          const url = this.normalizePushUrl(returnedUrl, token);
          this.disconnectPush();
          this.pushSocket = new (_crd && PushSocket === void 0 ? (_reportPossibleCrUseOfPushSocket({
            error: Error()
          }), PushSocket) : PushSocket)(url, token);
          this.pushSocket.connect();
          return this.pushSocket;
        }

        onPush(handler) {
          if (!this.pushSocket) {
            throw new Error('请先 connectPush()');
          }

          this.pushSocket.onPush(handler);
          return this;
        }

        disconnectPush() {
          if (this.pushSocket) {
            this.pushSocket.close();
            this.pushSocket = null;
          }
        }

        getPushSocket() {
          return this.pushSocket;
        } // ---------------------------------------------------------------------
        // 登录态
        // ---------------------------------------------------------------------


        getSession() {
          return this.session;
        }

        getActiveRole() {
          return this.activeRole;
        }

        hasSession() {
          return !!this.session && !!this.session.accessId && !!this.session.secret && (this.session.expiresAt <= 0 || this.session.expiresAt > Date.now());
        }

        getBaseUrl() {
          return this.http.getBaseUrl();
        }

        setBaseUrl(baseUrl) {
          this.http.setBaseUrl(baseUrl);
        }

        setPushUrl(pushUrl) {
          this.pushBaseUrl = pushUrl;
        }

        clearSession() {
          this.session = null;
          this.activeRole = null;
          sys.localStorage.removeItem(SESSION_KEY);
          sys.localStorage.removeItem(ACTIVE_ROLE_KEY);
        }

        applyLogin(response, resetRole = false) {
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

        normalizePushUrl(url, token) {
          if (/[?&]token=/.test(url)) {
            return url;
          }

          if (!/127\.0\.0\.1|localhost/.test(url)) {
            return url;
          }

          const separator = this.pushBaseUrl.includes('?') ? '&' : '?';
          return `${this.pushBaseUrl}${separator}token=${encodeURIComponent(token)}`;
        }

      });

      _cclegacy._RF.pop();

      _crd = false;
    }
  };
});
//# sourceMappingURL=32adb0c386f3bd51440d64368306125d69fe47b3.js.map
System.register(["__unresolved_0", "cc", "__unresolved_1", "__unresolved_2"], function (_export, _context) {
  "use strict";

  var _reporterNs, _cclegacy, __checkObsolete__, __checkObsoleteInNamespace__, sys, HttpClient, PushSocket, GameClient, _crd, DEFAULT_BASE_URL, DEFAULT_PUSH_URL, SESSION_KEY, ACTIVE_ROLE_KEY;

  function asyncGeneratorStep(gen, resolve, reject, _next, _throw, key, arg) { try { var info = gen[key](arg); var value = info.value; } catch (error) { reject(error); return; } if (info.done) { resolve(value); } else { Promise.resolve(value).then(_next, _throw); } }

  function _asyncToGenerator(fn) { return function () { var self = this, args = arguments; return new Promise(function (resolve, reject) { var gen = fn.apply(self, args); function _next(value) { asyncGeneratorStep(gen, resolve, reject, _next, _throw, "next", value); } function _throw(err) { asyncGeneratorStep(gen, resolve, reject, _next, _throw, "throw", err); } _next(undefined); }); }; }

  function writeJson(key, value) {
    try {
      sys.localStorage.setItem(key, JSON.stringify(value));
    } catch (e) {// 本地存储不可用时只保留内存态。
    }
  }

  function readJson(key) {
    try {
      var value = sys.localStorage.getItem(key);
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
        constructor(baseUrl, pushUrl) {
          if (baseUrl === void 0) {
            baseUrl = DEFAULT_BASE_URL;
          }

          if (pushUrl === void 0) {
            pushUrl = DEFAULT_PUSH_URL;
          }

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


        getClientConfig(request) {
          var _this = this;

          return _asyncToGenerator(function* () {
            return _this.http.post('/api/client/config', request);
          })();
        }

        getChannels() {
          var _this2 = this;

          return _asyncToGenerator(function* () {
            return _this2.http.get('/api/meta/channels');
          })();
        }

        getLoginHealth() {
          var _this3 = this;

          return _asyncToGenerator(function* () {
            return _this3.http.get('/api/meta/health');
          })();
        }

        getServers(channel) {
          var _this4 = this;

          return _asyncToGenerator(function* () {
            if (channel === void 0) {
              channel = 'password';
            }

            return _this4.http.get('/api/servers', {
              params: {
                channel
              }
            });
          })();
        }

        getAnnouncements(channel, limit) {
          var _this5 = this;

          return _asyncToGenerator(function* () {
            if (channel === void 0) {
              channel = 'password';
            }

            if (limit === void 0) {
              limit = 20;
            }

            return _this5.http.get('/api/announcements', {
              params: {
                channel,
                limit
              }
            });
          })();
        } // ---------------------------------------------------------------------
        // 登录服：账号
        // ---------------------------------------------------------------------


        register(payload) {
          var _this6 = this;

          return _asyncToGenerator(function* () {
            var response = yield _this6.http.post('/api/auth/register', payload);

            _this6.applyLogin(response, true);

            return response;
          })();
        }

        loginPassword(payload) {
          var _this7 = this;

          return _asyncToGenerator(function* () {
            var response = yield _this7.http.post('/api/auth/login/password', payload);

            _this7.applyLogin(response, true);

            return response;
          })();
        }

        loginWechat(payload) {
          var _this8 = this;

          return _asyncToGenerator(function* () {
            return _this8.loginThird('wechat_mini', payload);
          })();
        }

        loginDouyin(payload) {
          var _this9 = this;

          return _asyncToGenerator(function* () {
            return _this9.loginThird('douyin_mini', payload);
          })();
        }

        loginGoogle(payload) {
          var _this10 = this;

          return _asyncToGenerator(function* () {
            return _this10.loginThird('google', payload);
          })();
        }

        loginIos(payload) {
          var _this11 = this;

          return _asyncToGenerator(function* () {
            return _this11.loginThird('apple_ios', payload);
          })();
        }
        /** 通用第三方入口：wechat_mini / douyin_mini / google / apple_ios。 */


        loginThird(channel, payload) {
          var _this12 = this;

          return _asyncToGenerator(function* () {
            var response = yield _this12.http.post("/api/auth/login/third/" + encodeURIComponent(channel), payload);

            _this12.applyLogin(response, true);

            return response;
          })();
        }

        me() {
          var _this13 = this;

          return _asyncToGenerator(function* () {
            return _this13.http.get('/api/auth/me', {
              signed: true
            });
          })();
        }
        /** 刷新登录态；服务端会轮换 accessId/secret。 */


        refresh() {
          var _this14 = this;

          return _asyncToGenerator(function* () {
            var response = yield _this14.http.post('/api/auth/refresh', undefined, {
              signed: true
            });

            _this14.applyLogin(response);

            return response;
          })();
        }

        logout() {
          var _this15 = this;

          return _asyncToGenerator(function* () {
            try {
              if (_this15.hasSession()) {
                yield _this15.http.post('/api/auth/logout', undefined, {
                  signed: true
                });
              }
            } finally {
              _this15.disconnectPush();

              _this15.clearSession();
            }
          })();
        } // ---------------------------------------------------------------------
        // 游戏服：连通性、角色
        // ---------------------------------------------------------------------


        getGameHealth() {
          var _this16 = this;

          return _asyncToGenerator(function* () {
            return _this16.http.get('/api/game/health');
          })();
        }

        ping() {
          var _this17 = this;

          return _asyncToGenerator(function* () {
            return _this17.http.get('/api/game/role/ping', {
              signed: true
            });
          })();
        }

        createRole(payload) {
          var _this18 = this;

          return _asyncToGenerator(function* () {
            return _this18.http.post('/api/game/role/create', payload, {
              signed: true
            });
          })();
        }

        listRoles(serverId) {
          var _this19 = this;

          return _asyncToGenerator(function* () {
            return _this19.http.get('/api/game/role/list', {
              signed: true,
              params: serverId === undefined ? undefined : {
                serverId
              }
            });
          })();
        }

        roleDetail(roleId) {
          var _this20 = this;

          return _asyncToGenerator(function* () {
            return _this20.http.get("/api/game/role/" + roleId, {
              signed: true
            });
          })();
        }
        /** 角色进入游戏，返回 pushToken / pushUrl / 未读邮件数。 */


        enterGame(roleId) {
          var _this21 = this;

          return _asyncToGenerator(function* () {
            var response = yield _this21.http.post('/api/game/role/login', {
              roleId
            }, {
              signed: true
            });
            _this21.activeRole = {
              roleId: response.role.id,
              serverId: response.role.serverId,
              pushToken: response.pushToken,
              pushUrl: response.pushUrl,
              pushExpiresAt: response.pushExpiresAt
            };
            writeJson(ACTIVE_ROLE_KEY, _this21.activeRole);
            return response;
          })();
        }

        logoutRole(pushToken) {
          var _this22 = this;

          return _asyncToGenerator(function* () {
            var _this22$activeRole;

            var token = pushToken || ((_this22$activeRole = _this22.activeRole) == null ? void 0 : _this22$activeRole.pushToken);

            try {
              yield _this22.http.post('/api/game/role/logout', token ? {
                pushToken: token
              } : {}, {
                signed: true
              });
            } finally {
              var _this22$activeRole2;

              if (!pushToken || token === ((_this22$activeRole2 = _this22.activeRole) == null ? void 0 : _this22$activeRole2.pushToken)) {
                _this22.disconnectPush();

                _this22.activeRole = null;
                sys.localStorage.removeItem(ACTIVE_ROLE_KEY);
              }
            }
          })();
        }

        getUnreadMailCount() {
          var _this23 = this;

          return _asyncToGenerator(function* () {
            var data = yield _this23.http.get('/api/game/role/unread-mail-count', {
              signed: true
            });
            return data.count;
          })();
        } // ---------------------------------------------------------------------
        // 游戏服：邮件、聊天
        // ---------------------------------------------------------------------


        listMails(limit) {
          var _this24 = this;

          return _asyncToGenerator(function* () {
            if (limit === void 0) {
              limit = 50;
            }

            return _this24.http.get('/api/game/mail/list', {
              signed: true,
              params: {
                limit
              }
            });
          })();
        }

        readMail(mailId) {
          var _this25 = this;

          return _asyncToGenerator(function* () {
            yield _this25.http.post("/api/game/mail/" + mailId + "/read", undefined, {
              signed: true
            });
          })();
        }

        sendWorldChat(roleId, content) {
          var _this26 = this;

          return _asyncToGenerator(function* () {
            var payload = {
              roleId,
              content
            };
            yield _this26.http.post('/api/game/push/world-chat', payload, {
              signed: true
            });
          })();
        }

        sendPrivateChat(fromRoleId, targetRoleId, content) {
          var _this27 = this;

          return _asyncToGenerator(function* () {
            var payload = {
              fromRoleId,
              targetRoleId,
              content
            };
            yield _this27.http.post('/api/game/push/private-chat', payload, {
              signed: true
            });
          })();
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

          var token = this.activeRole.pushToken;
          var returnedUrl = overridePushUrl || this.activeRole.pushUrl || this.pushBaseUrl;
          var url = this.normalizePushUrl(returnedUrl, token);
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

        applyLogin(response, resetRole) {
          if (resetRole === void 0) {
            resetRole = false;
          }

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

          var separator = this.pushBaseUrl.includes('?') ? '&' : '?';
          return "" + this.pushBaseUrl + separator + "token=" + encodeURIComponent(token);
        }

      });

      _cclegacy._RF.pop();

      _crd = false;
    }
  };
});
//# sourceMappingURL=32adb0c386f3bd51440d64368306125d69fe47b3.js.map
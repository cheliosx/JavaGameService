System.register(["__unresolved_0", "cc", "__unresolved_1", "__unresolved_2"], function (_export, _context) {
  "use strict";

  var _reporterNs, _cclegacy, __checkObsolete__, __checkObsoleteInNamespace__, _decorator, Component, log, warn, GameClient, DEFAULT_BASE_URL, DEFAULT_PUSH_URL, ApiError, _dec, _dec2, _dec3, _dec4, _dec5, _dec6, _dec7, _dec8, _class, _class2, _descriptor, _descriptor2, _descriptor3, _descriptor4, _descriptor5, _descriptor6, _descriptor7, _crd, ccclass, property, ClientProtocolDemo;

  function asyncGeneratorStep(gen, resolve, reject, _next, _throw, key, arg) { try { var info = gen[key](arg); var value = info.value; } catch (error) { reject(error); return; } if (info.done) { resolve(value); } else { Promise.resolve(value).then(_next, _throw); } }

  function _asyncToGenerator(fn) { return function () { var self = this, args = arguments; return new Promise(function (resolve, reject) { var gen = fn.apply(self, args); function _next(value) { asyncGeneratorStep(gen, resolve, reject, _next, _throw, "next", value); } function _throw(err) { asyncGeneratorStep(gen, resolve, reject, _next, _throw, "throw", err); } _next(undefined); }); }; }

  function _initializerDefineProperty(target, property, descriptor, context) { if (!descriptor) return; Object.defineProperty(target, property, { enumerable: descriptor.enumerable, configurable: descriptor.configurable, writable: descriptor.writable, value: descriptor.initializer ? descriptor.initializer.call(context) : void 0 }); }

  function _applyDecoratedDescriptor(target, property, decorators, descriptor, context) { var desc = {}; Object.keys(descriptor).forEach(function (key) { desc[key] = descriptor[key]; }); desc.enumerable = !!desc.enumerable; desc.configurable = !!desc.configurable; if ('value' in desc || desc.initializer) { desc.writable = true; } desc = decorators.slice().reverse().reduce(function (desc, decorator) { return decorator(target, property, desc) || desc; }, desc); if (context && desc.initializer !== void 0) { desc.value = desc.initializer ? desc.initializer.call(context) : void 0; desc.initializer = undefined; } if (desc.initializer === void 0) { Object.defineProperty(target, property, desc); desc = null; } return desc; }

  function _initializerWarningHelper(descriptor, context) { throw new Error('Decorating class property failed. Please ensure that ' + 'transform-class-properties is enabled and runs after the decorators transform.'); }

  function _reportPossibleCrUseOfGameClient(extras) {
    _reporterNs.report("GameClient", "./GameClient", _context.meta, extras);
  }

  function _reportPossibleCrUseOfDEFAULT_BASE_URL(extras) {
    _reporterNs.report("DEFAULT_BASE_URL", "./GameClient", _context.meta, extras);
  }

  function _reportPossibleCrUseOfDEFAULT_PUSH_URL(extras) {
    _reporterNs.report("DEFAULT_PUSH_URL", "./GameClient", _context.meta, extras);
  }

  function _reportPossibleCrUseOfApiError(extras) {
    _reporterNs.report("ApiError", "./HttpClient", _context.meta, extras);
  }

  function _reportPossibleCrUseOfPushMessage(extras) {
    _reporterNs.report("PushMessage", "./Types", _context.meta, extras);
  }

  return {
    setters: [function (_unresolved_) {
      _reporterNs = _unresolved_;
    }, function (_cc) {
      _cclegacy = _cc.cclegacy;
      __checkObsolete__ = _cc.__checkObsolete__;
      __checkObsoleteInNamespace__ = _cc.__checkObsoleteInNamespace__;
      _decorator = _cc._decorator;
      Component = _cc.Component;
      log = _cc.log;
      warn = _cc.warn;
    }, function (_unresolved_2) {
      GameClient = _unresolved_2.GameClient;
      DEFAULT_BASE_URL = _unresolved_2.DEFAULT_BASE_URL;
      DEFAULT_PUSH_URL = _unresolved_2.DEFAULT_PUSH_URL;
    }, function (_unresolved_3) {
      ApiError = _unresolved_3.ApiError;
    }],
    execute: function () {
      _crd = true;

      _cclegacy._RF.push({}, "81741V9kZRPy6CHyKnLPNwB", "ClientProtocolDemo", undefined);

      __checkObsolete__(['_decorator', 'Component', 'log', 'warn']);

      ({
        ccclass,
        property
      } = _decorator);
      /**
       * Cocos 客户端协议联调组件。
       * 默认只调用只读接口；登录、建角、聊天需要从编辑器或代码手动调用对应方法。
       */

      _export("ClientProtocolDemo", ClientProtocolDemo = (_dec = ccclass('ClientProtocolDemo'), _dec2 = property({
        tooltip: '登录服/游戏服域名'
      }), _dec3 = property({
        tooltip: '推送 WebSocket 地址'
      }), _dec4 = property({
        tooltip: '测试用户名'
      }), _dec5 = property({
        tooltip: '测试密码'
      }), _dec6 = property({
        tooltip: '登录渠道'
      }), _dec7 = property({
        tooltip: '平台'
      }), _dec8 = property({
        tooltip: '启动时只拉取客户端配置、健康状态、区服和公告'
      }), _dec(_class = (_class2 = class ClientProtocolDemo extends Component {
        constructor() {
          super(...arguments);

          _initializerDefineProperty(this, "baseUrl", _descriptor, this);

          _initializerDefineProperty(this, "pushUrl", _descriptor2, this);

          _initializerDefineProperty(this, "username", _descriptor3, this);

          _initializerDefineProperty(this, "password", _descriptor4, this);

          _initializerDefineProperty(this, "channel", _descriptor5, this);

          _initializerDefineProperty(this, "platform", _descriptor6, this);

          _initializerDefineProperty(this, "runReadOnlyOnStart", _descriptor7, this);

          this.client = new (_crd && GameClient === void 0 ? (_reportPossibleCrUseOfGameClient({
            error: Error()
          }), GameClient) : GameClient)();
        }

        start() {
          var _this = this;

          return _asyncToGenerator(function* () {
            _this.client.setBaseUrl(_this.baseUrl);

            _this.client.setPushUrl(_this.pushUrl);

            if (_this.runReadOnlyOnStart) {
              yield _this.checkPublicProtocols();
            }
          })();
        }
        /** 不登录即可调用的协议。 */


        checkPublicProtocols() {
          var _this2 = this;

          return _asyncToGenerator(function* () {
            try {
              var config = yield _this2.client.getClientConfig({
                channel: _this2.channel,
                platform: _this2.platform,
                appVersion: '1.0.0',
                deviceId: 'cocos-editor'
              });
              log('[ClientConfig]', config);
              var health = yield _this2.client.getLoginHealth();
              log('[LoginHealth]', health);
              var channels = yield _this2.client.getChannels();
              log('[Channels]', channels);
              var servers = yield _this2.client.getServers(_this2.channel);
              log('[Servers]', servers);
              var announcements = yield _this2.client.getAnnouncements(_this2.channel, 20);
              log('[Announcements]', announcements);
            } catch (e) {
              _this2.printError('checkPublicProtocols', e);
            }
          })();
        }
        /** 注册并登录测试账号。 */


        registerAndLogin() {
          var _this3 = this;

          return _asyncToGenerator(function* () {
            try {
              var response = yield _this3.client.register({
                username: _this3.username,
                password: _this3.password,
                nickname: _this3.username
              });
              log('[Register]', response);
            } catch (e) {
              // 已存在账号时走登录
              warn('[Register] 失败，尝试密码登录');
            }

            try {
              var _response = yield _this3.client.loginPassword({
                username: _this3.username,
                password: _this3.password
              });

              log('[PasswordLogin]', _response);
              var me = yield _this3.client.me();
              log('[Me]', me);
            } catch (e) {
              _this3.printError('registerAndLogin', e);
            }
          })();
        }
        /** 进入第一个区服，没角色时创建。 */


        enterFirstRole() {
          var _this4 = this;

          return _asyncToGenerator(function* () {
            try {
              var servers = yield _this4.client.getServers(_this4.channel);

              if (servers.length === 0) {
                warn('没有可用区服');
                return;
              }

              var serverId = servers[0].id;
              var roles = yield _this4.client.listRoles(serverId);

              if (roles.length === 0) {
                var _role = yield _this4.client.createRole({
                  serverId,
                  name: 'Cocos玩家',
                  avatar: ''
                });

                log('[CreateRole]', _role);
                roles = yield _this4.client.listRoles(serverId);
              }

              var role = roles[0];
              var login = yield _this4.client.enterGame(role.id);
              log('[EnterGame]', login);
              var count = yield _this4.client.getUnreadMailCount();
              log('[UnreadMailCount]', count);
              var mails = yield _this4.client.listMails(20);
              log('[Mails]', mails);

              if (mails.length > 0) {
                yield _this4.client.readMail(mails[0].id);
                log('[ReadMail]', mails[0].id);
              }

              var push = _this4.client.connectPush();

              push.onState(state => log('[PushState]', state));
              push.onPush(message => log('[PushMessage]', message));
              yield _this4.client.sendWorldChat(role.id, 'Cocos 客户端世界频道测试');
              log('[WorldChat] 已发送');
              var ping = yield _this4.client.ping();
              log('[GamePing]', ping);
            } catch (e) {
              _this4.printError('enterFirstRole', e);
            }
          })();
        }
        /** 刷新登录态。 */


        refreshSession() {
          var _this5 = this;

          return _asyncToGenerator(function* () {
            try {
              var response = yield _this5.client.refresh();
              log('[Refresh]', response);
            } catch (e) {
              _this5.printError('refreshSession', e);
            }
          })();
        }
        /** 角色注销并清理推送。 */


        leaveGame() {
          var _this6 = this;

          return _asyncToGenerator(function* () {
            try {
              yield _this6.client.logoutRole();
              log('[RoleLogout] ok');
            } catch (e) {
              _this6.printError('leaveGame', e);
            }
          })();
        }
        /** 完整登出并清理本地登录态。 */


        shutdown() {
          var _this7 = this;

          return _asyncToGenerator(function* () {
            try {
              yield _this7.client.logout();
            } catch (e) {
              _this7.printError('shutdown', e);
            }
          })();
        }

        printError(scope, error) {
          if (error instanceof (_crd && ApiError === void 0 ? (_reportPossibleCrUseOfApiError({
            error: Error()
          }), ApiError) : ApiError)) {
            warn("[" + scope + "] API " + error.code + ": " + error.message);
            return;
          }

          warn("[" + scope + "]", error);
        }

        onDestroy() {
          this.client.disconnectPush();
        }

      }, (_descriptor = _applyDecoratedDescriptor(_class2.prototype, "baseUrl", [_dec2], {
        configurable: true,
        enumerable: true,
        writable: true,
        initializer: function initializer() {
          return _crd && DEFAULT_BASE_URL === void 0 ? (_reportPossibleCrUseOfDEFAULT_BASE_URL({
            error: Error()
          }), DEFAULT_BASE_URL) : DEFAULT_BASE_URL;
        }
      }), _descriptor2 = _applyDecoratedDescriptor(_class2.prototype, "pushUrl", [_dec3], {
        configurable: true,
        enumerable: true,
        writable: true,
        initializer: function initializer() {
          return _crd && DEFAULT_PUSH_URL === void 0 ? (_reportPossibleCrUseOfDEFAULT_PUSH_URL({
            error: Error()
          }), DEFAULT_PUSH_URL) : DEFAULT_PUSH_URL;
        }
      }), _descriptor3 = _applyDecoratedDescriptor(_class2.prototype, "username", [_dec4], {
        configurable: true,
        enumerable: true,
        writable: true,
        initializer: function initializer() {
          return 'cocos_player';
        }
      }), _descriptor4 = _applyDecoratedDescriptor(_class2.prototype, "password", [_dec5], {
        configurable: true,
        enumerable: true,
        writable: true,
        initializer: function initializer() {
          return 'test123456';
        }
      }), _descriptor5 = _applyDecoratedDescriptor(_class2.prototype, "channel", [_dec6], {
        configurable: true,
        enumerable: true,
        writable: true,
        initializer: function initializer() {
          return 'password';
        }
      }), _descriptor6 = _applyDecoratedDescriptor(_class2.prototype, "platform", [_dec7], {
        configurable: true,
        enumerable: true,
        writable: true,
        initializer: function initializer() {
          return 'web';
        }
      }), _descriptor7 = _applyDecoratedDescriptor(_class2.prototype, "runReadOnlyOnStart", [_dec8], {
        configurable: true,
        enumerable: true,
        writable: true,
        initializer: function initializer() {
          return true;
        }
      })), _class2)) || _class));

      _cclegacy._RF.pop();

      _crd = false;
    }
  };
});
//# sourceMappingURL=58bc95c672b1784d266bdca723736792da136586.js.map
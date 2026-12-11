System.register(["__unresolved_0", "cc", "__unresolved_1", "__unresolved_2"], function (_export, _context) {
  "use strict";

  var _reporterNs, _cclegacy, __checkObsolete__, __checkObsoleteInNamespace__, _decorator, Component, log, warn, GameClient, DEFAULT_BASE_URL, DEFAULT_PUSH_URL, ApiError, _dec, _dec2, _dec3, _dec4, _dec5, _dec6, _dec7, _dec8, _class, _class2, _descriptor, _descriptor2, _descriptor3, _descriptor4, _descriptor5, _descriptor6, _descriptor7, _crd, ccclass, property, ClientProtocolDemo;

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
        constructor(...args) {
          super(...args);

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

        async start() {
          this.client.setBaseUrl(this.baseUrl);
          this.client.setPushUrl(this.pushUrl);

          if (this.runReadOnlyOnStart) {
            await this.checkPublicProtocols();
          }
        }
        /** 不登录即可调用的协议。 */


        async checkPublicProtocols() {
          try {
            const config = await this.client.getClientConfig({
              channel: this.channel,
              platform: this.platform,
              appVersion: '1.0.0',
              deviceId: 'cocos-editor'
            });
            log('[ClientConfig]', config);
            const health = await this.client.getLoginHealth();
            log('[LoginHealth]', health);
            const channels = await this.client.getChannels();
            log('[Channels]', channels);
            const servers = await this.client.getServers(this.channel);
            log('[Servers]', servers);
            const announcements = await this.client.getAnnouncements(this.channel, 20);
            log('[Announcements]', announcements);
          } catch (e) {
            this.printError('checkPublicProtocols', e);
          }
        }
        /** 注册并登录测试账号。 */


        async registerAndLogin() {
          try {
            const response = await this.client.register({
              username: this.username,
              password: this.password,
              nickname: this.username
            });
            log('[Register]', response);
          } catch (e) {
            // 已存在账号时走登录
            warn('[Register] 失败，尝试密码登录');
          }

          try {
            const response = await this.client.loginPassword({
              username: this.username,
              password: this.password
            });
            log('[PasswordLogin]', response);
            const me = await this.client.me();
            log('[Me]', me);
          } catch (e) {
            this.printError('registerAndLogin', e);
          }
        }
        /** 进入第一个区服，没角色时创建。 */


        async enterFirstRole() {
          try {
            const servers = await this.client.getServers(this.channel);

            if (servers.length === 0) {
              warn('没有可用区服');
              return;
            }

            const serverId = servers[0].id;
            let roles = await this.client.listRoles(serverId);

            if (roles.length === 0) {
              const role = await this.client.createRole({
                serverId,
                name: 'Cocos玩家',
                avatar: ''
              });
              log('[CreateRole]', role);
              roles = await this.client.listRoles(serverId);
            }

            const role = roles[0];
            const login = await this.client.enterGame(role.id);
            log('[EnterGame]', login);
            const count = await this.client.getUnreadMailCount();
            log('[UnreadMailCount]', count);
            const mails = await this.client.listMails(20);
            log('[Mails]', mails);

            if (mails.length > 0) {
              await this.client.readMail(mails[0].id);
              log('[ReadMail]', mails[0].id);
            }

            const push = this.client.connectPush();
            push.onState(state => log('[PushState]', state));
            push.onPush(message => log('[PushMessage]', message));
            await this.client.sendWorldChat(role.id, 'Cocos 客户端世界频道测试');
            log('[WorldChat] 已发送');
            const ping = await this.client.ping();
            log('[GamePing]', ping);
          } catch (e) {
            this.printError('enterFirstRole', e);
          }
        }
        /** 刷新登录态。 */


        async refreshSession() {
          try {
            const response = await this.client.refresh();
            log('[Refresh]', response);
          } catch (e) {
            this.printError('refreshSession', e);
          }
        }
        /** 角色注销并清理推送。 */


        async leaveGame() {
          try {
            await this.client.logoutRole();
            log('[RoleLogout] ok');
          } catch (e) {
            this.printError('leaveGame', e);
          }
        }
        /** 完整登出并清理本地登录态。 */


        async shutdown() {
          try {
            await this.client.logout();
          } catch (e) {
            this.printError('shutdown', e);
          }
        }

        printError(scope, error) {
          if (error instanceof (_crd && ApiError === void 0 ? (_reportPossibleCrUseOfApiError({
            error: Error()
          }), ApiError) : ApiError)) {
            warn(`[${scope}] API ${error.code}: ${error.message}`);
            return;
          }

          warn(`[${scope}]`, error);
        }

        onDestroy() {
          this.client.disconnectPush();
        }

      }, (_descriptor = _applyDecoratedDescriptor(_class2.prototype, "baseUrl", [_dec2], {
        configurable: true,
        enumerable: true,
        writable: true,
        initializer: function () {
          return _crd && DEFAULT_BASE_URL === void 0 ? (_reportPossibleCrUseOfDEFAULT_BASE_URL({
            error: Error()
          }), DEFAULT_BASE_URL) : DEFAULT_BASE_URL;
        }
      }), _descriptor2 = _applyDecoratedDescriptor(_class2.prototype, "pushUrl", [_dec3], {
        configurable: true,
        enumerable: true,
        writable: true,
        initializer: function () {
          return _crd && DEFAULT_PUSH_URL === void 0 ? (_reportPossibleCrUseOfDEFAULT_PUSH_URL({
            error: Error()
          }), DEFAULT_PUSH_URL) : DEFAULT_PUSH_URL;
        }
      }), _descriptor3 = _applyDecoratedDescriptor(_class2.prototype, "username", [_dec4], {
        configurable: true,
        enumerable: true,
        writable: true,
        initializer: function () {
          return 'cocos_player';
        }
      }), _descriptor4 = _applyDecoratedDescriptor(_class2.prototype, "password", [_dec5], {
        configurable: true,
        enumerable: true,
        writable: true,
        initializer: function () {
          return 'test123456';
        }
      }), _descriptor5 = _applyDecoratedDescriptor(_class2.prototype, "channel", [_dec6], {
        configurable: true,
        enumerable: true,
        writable: true,
        initializer: function () {
          return 'password';
        }
      }), _descriptor6 = _applyDecoratedDescriptor(_class2.prototype, "platform", [_dec7], {
        configurable: true,
        enumerable: true,
        writable: true,
        initializer: function () {
          return 'web';
        }
      }), _descriptor7 = _applyDecoratedDescriptor(_class2.prototype, "runReadOnlyOnStart", [_dec8], {
        configurable: true,
        enumerable: true,
        writable: true,
        initializer: function () {
          return true;
        }
      })), _class2)) || _class));

      _cclegacy._RF.pop();

      _crd = false;
    }
  };
});
//# sourceMappingURL=58bc95c672b1784d266bdca723736792da136586.js.map
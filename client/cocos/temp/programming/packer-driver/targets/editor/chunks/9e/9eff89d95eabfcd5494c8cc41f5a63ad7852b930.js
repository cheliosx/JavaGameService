System.register(["__unresolved_0", "cc", "__unresolved_1", "__unresolved_2", "__unresolved_3", "__unresolved_4"], function (_export, _context) {
  "use strict";

  var _reporterNs, _cclegacy, __checkObsolete__, __checkObsoleteInNamespace__, _decorator, Component, director, Label, getEntryContext, getGameClient, pickServerId, setServers, ApiError, Marquee, Toast, _dec, _dec2, _dec3, _dec4, _dec5, _dec6, _dec7, _class, _class2, _descriptor, _descriptor2, _descriptor3, _descriptor4, _descriptor5, _descriptor6, _crd, ccclass, property, PUSH_TYPE_LABELS, GameScene;

  function _initializerDefineProperty(target, property, descriptor, context) { if (!descriptor) return; Object.defineProperty(target, property, { enumerable: descriptor.enumerable, configurable: descriptor.configurable, writable: descriptor.writable, value: descriptor.initializer ? descriptor.initializer.call(context) : void 0 }); }

  function _applyDecoratedDescriptor(target, property, decorators, descriptor, context) { var desc = {}; Object.keys(descriptor).forEach(function (key) { desc[key] = descriptor[key]; }); desc.enumerable = !!desc.enumerable; desc.configurable = !!desc.configurable; if ('value' in desc || desc.initializer) { desc.writable = true; } desc = decorators.slice().reverse().reduce(function (desc, decorator) { return decorator(target, property, desc) || desc; }, desc); if (context && desc.initializer !== void 0) { desc.value = desc.initializer ? desc.initializer.call(context) : void 0; desc.initializer = undefined; } if (desc.initializer === void 0) { Object.defineProperty(target, property, desc); desc = null; } return desc; }

  function _initializerWarningHelper(descriptor, context) { throw new Error('Decorating class property failed. Please ensure that ' + 'transform-class-properties is enabled and runs after the decorators transform.'); }

  function errorText(error) {
    if (error instanceof (_crd && ApiError === void 0 ? (_reportPossibleCrUseOfApiError({
      error: Error()
    }), ApiError) : ApiError)) {
      return `API ${error.code}: ${error.message}`;
    }

    if (error instanceof Error) {
      return error.message;
    }

    return String(error);
  }

  function _reportPossibleCrUseOfGameClient(extras) {
    _reporterNs.report("GameClient", "../net/GameClient", _context.meta, extras);
  }

  function _reportPossibleCrUseOfgetEntryContext(extras) {
    _reporterNs.report("getEntryContext", "../net/ClientContext", _context.meta, extras);
  }

  function _reportPossibleCrUseOfgetGameClient(extras) {
    _reporterNs.report("getGameClient", "../net/ClientContext", _context.meta, extras);
  }

  function _reportPossibleCrUseOfpickServerId(extras) {
    _reporterNs.report("pickServerId", "../net/ClientContext", _context.meta, extras);
  }

  function _reportPossibleCrUseOfsetServers(extras) {
    _reporterNs.report("setServers", "../net/ClientContext", _context.meta, extras);
  }

  function _reportPossibleCrUseOfApiError(extras) {
    _reporterNs.report("ApiError", "../net/HttpClient", _context.meta, extras);
  }

  function _reportPossibleCrUseOfPushMessage(extras) {
    _reporterNs.report("PushMessage", "../net/Types", _context.meta, extras);
  }

  function _reportPossibleCrUseOfRoleInfo(extras) {
    _reporterNs.report("RoleInfo", "../net/Types", _context.meta, extras);
  }

  function _reportPossibleCrUseOfMarquee(extras) {
    _reporterNs.report("Marquee", "../ui/Marquee", _context.meta, extras);
  }

  function _reportPossibleCrUseOfToast(extras) {
    _reporterNs.report("Toast", "../ui/Toast", _context.meta, extras);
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
      director = _cc.director;
      Label = _cc.Label;
    }, function (_unresolved_2) {
      getEntryContext = _unresolved_2.getEntryContext;
      getGameClient = _unresolved_2.getGameClient;
      pickServerId = _unresolved_2.pickServerId;
      setServers = _unresolved_2.setServers;
    }, function (_unresolved_3) {
      ApiError = _unresolved_3.ApiError;
    }, function (_unresolved_4) {
      Marquee = _unresolved_4.Marquee;
    }, function (_unresolved_5) {
      Toast = _unresolved_5.Toast;
    }],
    execute: function () {
      _crd = true;

      _cclegacy._RF.push({}, "a5476kwGplPvIJoDJmLBHMb", "GameScene", undefined);

      __checkObsolete__(['_decorator', 'Component', 'director', 'Label']);

      ({
        ccclass,
        property
      } = _decorator);
      PUSH_TYPE_LABELS = {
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

      _export("GameScene", GameScene = (_dec = ccclass('GameScene'), _dec2 = property({
        type: Label,
        tooltip: '角色信息'
      }), _dec3 = property({
        type: Label,
        tooltip: '状态提示'
      }), _dec4 = property({
        type: _crd && Marquee === void 0 ? (_reportPossibleCrUseOfMarquee({
          error: Error()
        }), Marquee) : Marquee,
        tooltip: '跑马灯'
      }), _dec5 = property({
        type: _crd && Toast === void 0 ? (_reportPossibleCrUseOfToast({
          error: Error()
        }), Toast) : Toast,
        tooltip: '轻提示'
      }), _dec6 = property({
        tooltip: '没有角色时自动创建的角色名'
      }), _dec7 = property({
        tooltip: '渠道，用于拉取区服列表'
      }), _dec(_class = (_class2 = class GameScene extends Component {
        constructor(...args) {
          super(...args);

          _initializerDefineProperty(this, "roleLabel", _descriptor, this);

          _initializerDefineProperty(this, "statusLabel", _descriptor2, this);

          _initializerDefineProperty(this, "marquee", _descriptor3, this);

          _initializerDefineProperty(this, "toast", _descriptor4, this);

          _initializerDefineProperty(this, "roleName", _descriptor5, this);

          _initializerDefineProperty(this, "channel", _descriptor6, this);

          this.client = null;
        }

        onLoad() {
          this.client = (_crd && getGameClient === void 0 ? (_reportPossibleCrUseOfgetGameClient({
            error: Error()
          }), getGameClient) : getGameClient)();
          (_crd && getEntryContext === void 0 ? (_reportPossibleCrUseOfgetEntryContext({
            error: Error()
          }), getEntryContext) : getEntryContext)().channel = this.channel;
        }

        start() {
          if (this.marquee) {
            this.marquee.setMessage('欢迎来到游戏世界，祝您游戏愉快！');
          }

          void this.enterGameFlow();
        }

        async enterGameFlow() {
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

        async resolveServerId() {
          const cached = (_crd && pickServerId === void 0 ? (_reportPossibleCrUseOfpickServerId({
            error: Error()
          }), pickServerId) : pickServerId)();

          if (cached > 0) {
            return cached;
          }

          const servers = await this.client.getServers(this.channel);
          (_crd && setServers === void 0 ? (_reportPossibleCrUseOfsetServers({
            error: Error()
          }), setServers) : setServers)(servers);
          return (_crd && pickServerId === void 0 ? (_reportPossibleCrUseOfpickServerId({
            error: Error()
          }), pickServerId) : pickServerId)();
        }
        /** 角色名重复时（服务端 40005）追加账号尾号再试一次。 */


        async createRoleWithFallback(serverId) {
          const base = this.roleName || 'Cocos玩家';
          const session = this.client.getSession();
          const suffix = session ? session.accountId.slice(-4) : String(Date.now()).slice(-4);
          const names = [base, `${base}${suffix}`];
          let lastError = null;

          for (const name of names) {
            try {
              return await this.client.createRole({
                serverId,
                name,
                avatar: ''
              });
            } catch (e) {
              lastError = e;
              const nameTaken = e instanceof (_crd && ApiError === void 0 ? (_reportPossibleCrUseOfApiError({
                error: Error()
              }), ApiError) : ApiError) && e.code === 40005;

              if (!nameTaken) {
                throw e;
              }
            }
          }

          throw lastError;
        }

        async refreshRoleInfo() {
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

        connectPush() {
          try {
            const push = this.client.connectPush();
            push.onState(state => this.setStatus(`推送连接：${state}`));
            push.onPush(message => this.onPushMessage(message));
          } catch (e) {
            this.setStatus(`推送连接失败：${errorText(e)}`);
          }
        }

        onPushMessage(message) {
          const label = PUSH_TYPE_LABELS[message.type] || '消息';
          const content = message.content || message.title;

          if (content && this.marquee) {
            this.marquee.push(`[${label}] ${content}`);
          }
        }
        /** Button clickEvents 入口：退出登录并返回登录界面。 */


        onClickLogout() {
          void this.logoutFlow();
        }

        async logoutFlow() {
          try {
            await this.client.logoutRole();
          } catch (e) {// 角色注销失败也要清理本地登录态。
          }

          try {
            await this.client.logout();
          } catch (e) {
            this.client.clearSession();
            this.client.disconnectPush();
          }

          director.loadScene('Login');
        }

        setRoleText(text) {
          if (this.roleLabel) {
            this.roleLabel.string = text;
          }
        }

        setStatus(text) {
          if (this.statusLabel) {
            this.statusLabel.string = text;
          }
        }

        showToast(message, duration = 1.8) {
          if (this.toast) {
            this.toast.show(message, duration);
          }
        }

        onDestroy() {
          this.client.disconnectPush();
        }

      }, (_descriptor = _applyDecoratedDescriptor(_class2.prototype, "roleLabel", [_dec2], {
        configurable: true,
        enumerable: true,
        writable: true,
        initializer: function () {
          return null;
        }
      }), _descriptor2 = _applyDecoratedDescriptor(_class2.prototype, "statusLabel", [_dec3], {
        configurable: true,
        enumerable: true,
        writable: true,
        initializer: function () {
          return null;
        }
      }), _descriptor3 = _applyDecoratedDescriptor(_class2.prototype, "marquee", [_dec4], {
        configurable: true,
        enumerable: true,
        writable: true,
        initializer: function () {
          return null;
        }
      }), _descriptor4 = _applyDecoratedDescriptor(_class2.prototype, "toast", [_dec5], {
        configurable: true,
        enumerable: true,
        writable: true,
        initializer: function () {
          return null;
        }
      }), _descriptor5 = _applyDecoratedDescriptor(_class2.prototype, "roleName", [_dec6], {
        configurable: true,
        enumerable: true,
        writable: true,
        initializer: function () {
          return 'Cocos玩家';
        }
      }), _descriptor6 = _applyDecoratedDescriptor(_class2.prototype, "channel", [_dec7], {
        configurable: true,
        enumerable: true,
        writable: true,
        initializer: function () {
          return 'password';
        }
      })), _class2)) || _class));

      _cclegacy._RF.pop();

      _crd = false;
    }
  };
});
//# sourceMappingURL=9eff89d95eabfcd5494c8cc41f5a63ad7852b930.js.map
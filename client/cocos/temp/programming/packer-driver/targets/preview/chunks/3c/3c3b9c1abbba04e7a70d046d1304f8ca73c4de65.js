System.register(["__unresolved_0", "cc", "__unresolved_1", "__unresolved_2", "__unresolved_3", "__unresolved_4", "__unresolved_5", "__unresolved_6", "__unresolved_7"], function (_export, _context) {
  "use strict";

  var _reporterNs, _cclegacy, __checkObsolete__, __checkObsoleteInNamespace__, _decorator, Button, Color, Component, director, EditBox, Label, DEFAULT_BASE_URL, DEFAULT_PUSH_URL, getEntryContext, getGameClient, loadAccountHistory, rememberAccount, setServers, ApiError, AccountDropdown, AnnouncementDialog, RegisterDialog, Toast, _dec, _dec2, _dec3, _dec4, _dec5, _dec6, _dec7, _dec8, _dec9, _dec10, _dec11, _dec12, _dec13, _dec14, _dec15, _class, _class2, _descriptor, _descriptor2, _descriptor3, _descriptor4, _descriptor5, _descriptor6, _descriptor7, _descriptor8, _descriptor9, _descriptor10, _descriptor11, _descriptor12, _descriptor13, _descriptor14, _crd, ccclass, property, COLOR_OK, COLOR_FAIL, COLOR_WAIT, LoginScene;

  function asyncGeneratorStep(gen, resolve, reject, _next, _throw, key, arg) { try { var info = gen[key](arg); var value = info.value; } catch (error) { reject(error); return; } if (info.done) { resolve(value); } else { Promise.resolve(value).then(_next, _throw); } }

  function _asyncToGenerator(fn) { return function () { var self = this, args = arguments; return new Promise(function (resolve, reject) { var gen = fn.apply(self, args); function _next(value) { asyncGeneratorStep(gen, resolve, reject, _next, _throw, "next", value); } function _throw(err) { asyncGeneratorStep(gen, resolve, reject, _next, _throw, "throw", err); } _next(undefined); }); }; }

  function _initializerDefineProperty(target, property, descriptor, context) { if (!descriptor) return; Object.defineProperty(target, property, { enumerable: descriptor.enumerable, configurable: descriptor.configurable, writable: descriptor.writable, value: descriptor.initializer ? descriptor.initializer.call(context) : void 0 }); }

  function _applyDecoratedDescriptor(target, property, decorators, descriptor, context) { var desc = {}; Object.keys(descriptor).forEach(function (key) { desc[key] = descriptor[key]; }); desc.enumerable = !!desc.enumerable; desc.configurable = !!desc.configurable; if ('value' in desc || desc.initializer) { desc.writable = true; } desc = decorators.slice().reverse().reduce(function (desc, decorator) { return decorator(target, property, desc) || desc; }, desc); if (context && desc.initializer !== void 0) { desc.value = desc.initializer ? desc.initializer.call(context) : void 0; desc.initializer = undefined; } if (desc.initializer === void 0) { Object.defineProperty(target, property, desc); desc = null; } return desc; }

  function _initializerWarningHelper(descriptor, context) { throw new Error('Decorating class property failed. Please ensure that ' + 'transform-class-properties is enabled and runs after the decorators transform.'); }

  function errorText(error) {
    if (error instanceof (_crd && ApiError === void 0 ? (_reportPossibleCrUseOfApiError({
      error: Error()
    }), ApiError) : ApiError)) {
      return "API " + error.code + ": " + error.message;
    }

    if (error instanceof Error) {
      return error.message;
    }

    return String(error);
  }

  function _reportPossibleCrUseOfGameClient(extras) {
    _reporterNs.report("GameClient", "../net/GameClient", _context.meta, extras);
  }

  function _reportPossibleCrUseOfDEFAULT_BASE_URL(extras) {
    _reporterNs.report("DEFAULT_BASE_URL", "../net/GameClient", _context.meta, extras);
  }

  function _reportPossibleCrUseOfDEFAULT_PUSH_URL(extras) {
    _reporterNs.report("DEFAULT_PUSH_URL", "../net/GameClient", _context.meta, extras);
  }

  function _reportPossibleCrUseOfgetEntryContext(extras) {
    _reporterNs.report("getEntryContext", "../net/ClientContext", _context.meta, extras);
  }

  function _reportPossibleCrUseOfgetGameClient(extras) {
    _reporterNs.report("getGameClient", "../net/ClientContext", _context.meta, extras);
  }

  function _reportPossibleCrUseOfloadAccountHistory(extras) {
    _reporterNs.report("loadAccountHistory", "../net/ClientContext", _context.meta, extras);
  }

  function _reportPossibleCrUseOfrememberAccount(extras) {
    _reporterNs.report("rememberAccount", "../net/ClientContext", _context.meta, extras);
  }

  function _reportPossibleCrUseOfsetServers(extras) {
    _reporterNs.report("setServers", "../net/ClientContext", _context.meta, extras);
  }

  function _reportPossibleCrUseOfApiError(extras) {
    _reporterNs.report("ApiError", "../net/HttpClient", _context.meta, extras);
  }

  function _reportPossibleCrUseOfLoginResponse(extras) {
    _reporterNs.report("LoginResponse", "../net/Types", _context.meta, extras);
  }

  function _reportPossibleCrUseOfAccountDropdown(extras) {
    _reporterNs.report("AccountDropdown", "../ui/AccountDropdown", _context.meta, extras);
  }

  function _reportPossibleCrUseOfAnnouncementDialog(extras) {
    _reporterNs.report("AnnouncementDialog", "../ui/AnnouncementDialog", _context.meta, extras);
  }

  function _reportPossibleCrUseOfRegisterDialog(extras) {
    _reporterNs.report("RegisterDialog", "../ui/RegisterDialog", _context.meta, extras);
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
      Button = _cc.Button;
      Color = _cc.Color;
      Component = _cc.Component;
      director = _cc.director;
      EditBox = _cc.EditBox;
      Label = _cc.Label;
    }, function (_unresolved_2) {
      DEFAULT_BASE_URL = _unresolved_2.DEFAULT_BASE_URL;
      DEFAULT_PUSH_URL = _unresolved_2.DEFAULT_PUSH_URL;
    }, function (_unresolved_3) {
      getEntryContext = _unresolved_3.getEntryContext;
      getGameClient = _unresolved_3.getGameClient;
      loadAccountHistory = _unresolved_3.loadAccountHistory;
      rememberAccount = _unresolved_3.rememberAccount;
      setServers = _unresolved_3.setServers;
    }, function (_unresolved_4) {
      ApiError = _unresolved_4.ApiError;
    }, function (_unresolved_5) {
      AccountDropdown = _unresolved_5.AccountDropdown;
    }, function (_unresolved_6) {
      AnnouncementDialog = _unresolved_6.AnnouncementDialog;
    }, function (_unresolved_7) {
      RegisterDialog = _unresolved_7.RegisterDialog;
    }, function (_unresolved_8) {
      Toast = _unresolved_8.Toast;
    }],
    execute: function () {
      _crd = true;

      _cclegacy._RF.push({}, "8fe0eTuYyZLJ5yyF+RG3oIQ", "LoginScene", undefined);

      __checkObsolete__(['_decorator', 'Button', 'Color', 'Component', 'director', 'EditBox', 'Label']);

      ({
        ccclass,
        property
      } = _decorator);
      COLOR_OK = new Color(120, 220, 160, 255);
      COLOR_FAIL = new Color(235, 120, 120, 255);
      COLOR_WAIT = new Color(150, 166, 190, 255);
      /**
       * 登录场景逻辑。界面节点全部在编辑器中搭建，
       * 这里只通过 @property 注入节点引用，按钮点击通过 Button clickEvents 绑定到本类的 public 方法。
       */

      _export("LoginScene", LoginScene = (_dec = ccclass('LoginScene'), _dec2 = property({
        tooltip: '服务器根地址'
      }), _dec3 = property({
        tooltip: '推送 WebSocket 地址'
      }), _dec4 = property({
        tooltip: '渠道，例如 password/wechat_mini/douyin_mini'
      }), _dec5 = property({
        tooltip: '平台，例如 web/android/ios/wechat'
      }), _dec6 = property({
        tooltip: '默认测试账号，留空则不填充'
      }), _dec7 = property({
        tooltip: '默认测试密码，留空则不填充'
      }), _dec8 = property({
        type: EditBox,
        tooltip: '账号输入框'
      }), _dec9 = property({
        type: EditBox,
        tooltip: '密码输入框'
      }), _dec10 = property({
        type: Button,
        tooltip: '登录按钮'
      }), _dec11 = property({
        type: Label,
        tooltip: '服务器检查结果'
      }), _dec12 = property({
        type: _crd && Toast === void 0 ? (_reportPossibleCrUseOfToast({
          error: Error()
        }), Toast) : Toast,
        tooltip: '轻提示'
      }), _dec13 = property({
        type: _crd && AnnouncementDialog === void 0 ? (_reportPossibleCrUseOfAnnouncementDialog({
          error: Error()
        }), AnnouncementDialog) : AnnouncementDialog,
        tooltip: '公告弹窗'
      }), _dec14 = property({
        type: _crd && AccountDropdown === void 0 ? (_reportPossibleCrUseOfAccountDropdown({
          error: Error()
        }), AccountDropdown) : AccountDropdown,
        tooltip: '历史账号下拉框'
      }), _dec15 = property({
        type: _crd && RegisterDialog === void 0 ? (_reportPossibleCrUseOfRegisterDialog({
          error: Error()
        }), RegisterDialog) : RegisterDialog,
        tooltip: '注册弹窗'
      }), _dec(_class = (_class2 = class LoginScene extends Component {
        constructor() {
          super(...arguments);

          _initializerDefineProperty(this, "baseUrl", _descriptor, this);

          _initializerDefineProperty(this, "pushUrl", _descriptor2, this);

          _initializerDefineProperty(this, "channel", _descriptor3, this);

          _initializerDefineProperty(this, "platform", _descriptor4, this);

          _initializerDefineProperty(this, "defaultUsername", _descriptor5, this);

          _initializerDefineProperty(this, "defaultPassword", _descriptor6, this);

          _initializerDefineProperty(this, "accountInput", _descriptor7, this);

          _initializerDefineProperty(this, "passwordInput", _descriptor8, this);

          _initializerDefineProperty(this, "loginButton", _descriptor9, this);

          _initializerDefineProperty(this, "serverStatusLabel", _descriptor10, this);

          _initializerDefineProperty(this, "toast", _descriptor11, this);

          _initializerDefineProperty(this, "announcementDialog", _descriptor12, this);

          _initializerDefineProperty(this, "accountDropdown", _descriptor13, this);

          _initializerDefineProperty(this, "registerDialog", _descriptor14, this);

          this.client = null;
          this.busy = false;
          this.historyList = [];
        }

        onLoad() {
          this.client = (_crd && getGameClient === void 0 ? (_reportPossibleCrUseOfgetGameClient({
            error: Error()
          }), getGameClient) : getGameClient)();
          this.client.setBaseUrl(this.baseUrl);
          this.client.setPushUrl(this.pushUrl);
          var context = (_crd && getEntryContext === void 0 ? (_reportPossibleCrUseOfgetEntryContext({
            error: Error()
          }), getEntryContext) : getEntryContext)();
          context.channel = this.channel;
          context.platform = this.platform;
        }

        start() {
          this.historyList = (_crd && loadAccountHistory === void 0 ? (_reportPossibleCrUseOfloadAccountHistory({
            error: Error()
          }), loadAccountHistory) : loadAccountHistory)();
          var account = this.historyList.length > 0 ? this.historyList[0] : this.defaultUsername;

          if (this.accountInput) {
            this.accountInput.string = account;
          }

          if (this.passwordInput && account && account === this.defaultUsername && this.defaultPassword) {
            this.passwordInput.string = this.defaultPassword;
          }

          if (this.accountDropdown) {
            this.accountDropdown.onSelect = username => this.applyHistoryAccount(username);
          }

          if (this.registerDialog) {
            this.registerDialog.onSubmit = (username, password) => {
              void this.registerFlow(username, password);
            };
          }

          void this.checkServerOnce();
        }
        /** 服务器检查只在打开登录界面时执行一次，不做轮询。 */


        checkServerOnce() {
          var _this = this;

          return _asyncToGenerator(function* () {
            _this.setServerStatus('正在检查服务器...', COLOR_WAIT);

            try {
              yield _this.client.getLoginHealth();
              var servers = yield _this.client.getServers(_this.channel);
              (_crd && setServers === void 0 ? (_reportPossibleCrUseOfsetServers({
                error: Error()
              }), setServers) : setServers)(servers);

              _this.setServerStatus("\u670D\u52A1\u5668\u6B63\u5E38 \xB7 \u53EF\u7528\u533A\u670D " + servers.length + " \u4E2A", COLOR_OK);
            } catch (e) {
              _this.setServerStatus("\u670D\u52A1\u5668\u8FDE\u63A5\u5931\u8D25\uFF1A" + errorText(e), COLOR_FAIL);
            }
          })();
        }
        /** Button clickEvents 入口：账号密码登录。 */


        onClickLogin() {
          if (this.busy) {
            return;
          }

          if (this.accountDropdown) {
            this.accountDropdown.close();
          }

          void this.loginFlow();
        }

        loginFlow() {
          var _this2 = this;

          return _asyncToGenerator(function* () {
            var username = (_this2.accountInput ? _this2.accountInput.string : '').trim();
            var password = _this2.passwordInput ? _this2.passwordInput.string : '';

            if (!username || !password) {
              _this2.showToast('请输入账号和密码');

              return;
            }

            _this2.busy = true;

            _this2.setLoginEnabled(false);

            _this2.showToast('登录中...', 1.2);

            try {
              var response = yield _this2.client.loginPassword({
                username,
                password
              });

              _this2.finishLogin(username, response, '登录成功');
            } catch (e) {
              _this2.showToast(errorText(e), 2.4);

              _this2.setLoginEnabled(true);

              _this2.busy = false;
            }
          })();
        }
        /** Button clickEvents 入口：打开注册弹窗。 */


        onClickRegister() {
          if (this.registerDialog) {
            this.registerDialog.open();
          }
        }

        registerFlow(username, password) {
          var _this3 = this;

          return _asyncToGenerator(function* () {
            if (_this3.busy) {
              return;
            }

            _this3.busy = true;

            _this3.setLoginEnabled(false);

            _this3.showToast('注册中...', 1.2);

            try {
              var response = yield _this3.client.register({
                username,
                password,
                nickname: username
              });

              _this3.finishLogin(username, response, '注册成功');
            } catch (e) {
              _this3.showToast("\u6CE8\u518C\u5931\u8D25\uFF1A" + errorText(e), 2.4);

              _this3.setLoginEnabled(true);

              _this3.busy = false;
            }
          })();
        }
        /** Button clickEvents 入口：展开/收起历史账号下拉框。 */


        onClickHistory() {
          var dropdown = this.accountDropdown;

          if (!dropdown) {
            return;
          }

          if (dropdown.isOpen) {
            dropdown.close();
            return;
          }

          if (this.historyList.length === 0) {
            this.showToast('暂无历史账号，登录后自动记录');
            return;
          }

          dropdown.open(this.historyList);
        }
        /** 下拉框选中历史账号：只回填账号，密码需要重新输入。 */


        applyHistoryAccount(username) {
          if (this.accountInput) {
            this.accountInput.string = username;
          }

          if (this.passwordInput) {
            this.passwordInput.string = '';
          }
        }

        finishLogin(username, response, message) {
          (_crd && rememberAccount === void 0 ? (_reportPossibleCrUseOfrememberAccount({
            error: Error()
          }), rememberAccount) : rememberAccount)(username);
          this.historyList = (_crd && loadAccountHistory === void 0 ? (_reportPossibleCrUseOfloadAccountHistory({
            error: Error()
          }), loadAccountHistory) : loadAccountHistory)();
          (_crd && getEntryContext === void 0 ? (_reportPossibleCrUseOfgetEntryContext({
            error: Error()
          }), getEntryContext) : getEntryContext)().nickname = response.nickname || username;
          this.showToast(message);
          this.scheduleOnce(() => {
            director.loadScene('Game', err => {
              if (err) {
                this.showToast("\u8FDB\u5165\u6E38\u620F\u573A\u666F\u5931\u8D25\uFF1A" + (err.message || err), 2.4);
                this.setLoginEnabled(true);
                this.busy = false;
              }
            });
          }, 0.9);
        }
        /** Button clickEvents 入口：公告。 */


        onClickAnnouncement() {
          void this.openAnnouncement();
        }

        openAnnouncement() {
          var _this4 = this;

          return _asyncToGenerator(function* () {
            var dialog = _this4.announcementDialog;

            if (!dialog) {
              return;
            }

            dialog.open('公告加载中...');

            try {
              var list = yield _this4.client.getAnnouncements(_this4.channel, 10);

              if (list.length === 0) {
                dialog.open('暂无公告');
                return;
              }

              var text = list.map((item, index) => index + 1 + ". " + item.title + "\n" + item.content).join('\n\n');
              dialog.open(text);
            } catch (e) {
              dialog.open("\u516C\u544A\u52A0\u8F7D\u5931\u8D25\n" + errorText(e));
            }
          })();
        }
        /** Button clickEvents 入口：Google 登录（暂未接入）。 */


        onClickGoogle() {
          this.showToast('Google 登录暂未开放');
        }
        /** Button clickEvents 入口：iOS 登录（暂未接入）。 */


        onClickIos() {
          this.showToast('iOS 登录暂未开放');
        }
        /** Button clickEvents 入口：微信登录（暂未接入）。 */


        onClickWechat() {
          this.showToast('微信登录暂未开放');
        }
        /** Button clickEvents 入口：抖音登录（暂未接入）。 */


        onClickDouyin() {
          this.showToast('抖音登录暂未开放');
        }

        showToast(message, duration) {
          if (duration === void 0) {
            duration = 1.8;
          }

          if (this.toast) {
            this.toast.show(message, duration);
          }
        }

        setLoginEnabled(enabled) {
          if (this.loginButton) {
            this.loginButton.interactable = enabled;
          }
        }

        setServerStatus(text, color) {
          if (!this.serverStatusLabel) {
            return;
          }

          this.serverStatusLabel.string = text;
          this.serverStatusLabel.color = color;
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
      }), _descriptor3 = _applyDecoratedDescriptor(_class2.prototype, "channel", [_dec4], {
        configurable: true,
        enumerable: true,
        writable: true,
        initializer: function initializer() {
          return 'password';
        }
      }), _descriptor4 = _applyDecoratedDescriptor(_class2.prototype, "platform", [_dec5], {
        configurable: true,
        enumerable: true,
        writable: true,
        initializer: function initializer() {
          return 'web';
        }
      }), _descriptor5 = _applyDecoratedDescriptor(_class2.prototype, "defaultUsername", [_dec6], {
        configurable: true,
        enumerable: true,
        writable: true,
        initializer: function initializer() {
          return 'cocos_player';
        }
      }), _descriptor6 = _applyDecoratedDescriptor(_class2.prototype, "defaultPassword", [_dec7], {
        configurable: true,
        enumerable: true,
        writable: true,
        initializer: function initializer() {
          return 'test123456';
        }
      }), _descriptor7 = _applyDecoratedDescriptor(_class2.prototype, "accountInput", [_dec8], {
        configurable: true,
        enumerable: true,
        writable: true,
        initializer: function initializer() {
          return null;
        }
      }), _descriptor8 = _applyDecoratedDescriptor(_class2.prototype, "passwordInput", [_dec9], {
        configurable: true,
        enumerable: true,
        writable: true,
        initializer: function initializer() {
          return null;
        }
      }), _descriptor9 = _applyDecoratedDescriptor(_class2.prototype, "loginButton", [_dec10], {
        configurable: true,
        enumerable: true,
        writable: true,
        initializer: function initializer() {
          return null;
        }
      }), _descriptor10 = _applyDecoratedDescriptor(_class2.prototype, "serverStatusLabel", [_dec11], {
        configurable: true,
        enumerable: true,
        writable: true,
        initializer: function initializer() {
          return null;
        }
      }), _descriptor11 = _applyDecoratedDescriptor(_class2.prototype, "toast", [_dec12], {
        configurable: true,
        enumerable: true,
        writable: true,
        initializer: function initializer() {
          return null;
        }
      }), _descriptor12 = _applyDecoratedDescriptor(_class2.prototype, "announcementDialog", [_dec13], {
        configurable: true,
        enumerable: true,
        writable: true,
        initializer: function initializer() {
          return null;
        }
      }), _descriptor13 = _applyDecoratedDescriptor(_class2.prototype, "accountDropdown", [_dec14], {
        configurable: true,
        enumerable: true,
        writable: true,
        initializer: function initializer() {
          return null;
        }
      }), _descriptor14 = _applyDecoratedDescriptor(_class2.prototype, "registerDialog", [_dec15], {
        configurable: true,
        enumerable: true,
        writable: true,
        initializer: function initializer() {
          return null;
        }
      })), _class2)) || _class));

      _cclegacy._RF.pop();

      _crd = false;
    }
  };
});
//# sourceMappingURL=3c3b9c1abbba04e7a70d046d1304f8ca73c4de65.js.map
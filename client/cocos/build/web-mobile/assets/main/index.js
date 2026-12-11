System.register("chunks:///_virtual/AnnouncementDialog.ts", ['./rollupPluginModLoBabelHelpers.js', 'cc'], function (exports) {
  var _applyDecoratedDescriptor, _inheritsLoose, _initializerDefineProperty, _assertThisInitialized, cclegacy, _decorator, Label, Component;
  return {
    setters: [function (module) {
      _applyDecoratedDescriptor = module.applyDecoratedDescriptor;
      _inheritsLoose = module.inheritsLoose;
      _initializerDefineProperty = module.initializerDefineProperty;
      _assertThisInitialized = module.assertThisInitialized;
    }, function (module) {
      cclegacy = module.cclegacy;
      _decorator = module._decorator;
      Label = module.Label;
      Component = module.Component;
    }],
    execute: function () {
      var _dec, _dec2, _dec3, _class, _class2, _descriptor, _descriptor2;
      cclegacy._RF.push({}, "f86dckA9G5J17CafDtilMCk", "AnnouncementDialog", undefined);
      var ccclass = _decorator.ccclass,
        property = _decorator.property;

      /** 公告弹窗：由登录场景打开，关闭按钮在编辑器中绑定 onClickClose。 */
      var AnnouncementDialog = exports('AnnouncementDialog', (_dec = ccclass('AnnouncementDialog'), _dec2 = property({
        type: Label,
        tooltip: '公告标题'
      }), _dec3 = property({
        type: Label,
        tooltip: '公告正文'
      }), _dec(_class = (_class2 = /*#__PURE__*/function (_Component) {
        _inheritsLoose(AnnouncementDialog, _Component);
        function AnnouncementDialog() {
          var _this;
          for (var _len = arguments.length, args = new Array(_len), _key = 0; _key < _len; _key++) {
            args[_key] = arguments[_key];
          }
          _this = _Component.call.apply(_Component, [this].concat(args)) || this;
          _initializerDefineProperty(_this, "titleLabel", _descriptor, _assertThisInitialized(_this));
          _initializerDefineProperty(_this, "contentLabel", _descriptor2, _assertThisInitialized(_this));
          return _this;
        }
        var _proto = AnnouncementDialog.prototype;
        _proto.open = function open(content, title) {
          if (title === void 0) {
            title = '公告';
          }
          if (this.titleLabel) {
            this.titleLabel.string = title;
          }
          if (this.contentLabel) {
            this.contentLabel.string = content;
          }
          this.node.active = true;
        };
        _proto.close = function close() {
          this.node.active = false;
        }

        /** Button clickEvents 入口。 */;
        _proto.onClickClose = function onClickClose() {
          this.close();
        };
        return AnnouncementDialog;
      }(Component), (_descriptor = _applyDecoratedDescriptor(_class2.prototype, "titleLabel", [_dec2], {
        configurable: true,
        enumerable: true,
        writable: true,
        initializer: function initializer() {
          return null;
        }
      }), _descriptor2 = _applyDecoratedDescriptor(_class2.prototype, "contentLabel", [_dec3], {
        configurable: true,
        enumerable: true,
        writable: true,
        initializer: function initializer() {
          return null;
        }
      })), _class2)) || _class));
      cclegacy._RF.pop();
    }
  };
});

System.register("chunks:///_virtual/ClientContext.ts", ['cc', './GameClient.ts'], function (exports) {
  var cclegacy, GameClient;
  return {
    setters: [function (module) {
      cclegacy = module.cclegacy;
    }, function (module) {
      GameClient = module.GameClient;
    }],
    execute: function () {
      exports({
        getEntryContext: getEntryContext,
        getGameClient: getGameClient,
        pickServerId: pickServerId,
        setServers: setServers
      });
      cclegacy._RF.push({}, "05cb1d2w5BD7JKzA7Cni749", "ClientContext", undefined);

      /** 跨场景共享的登录入口上下文。 */

      var context = {
        channel: 'password',
        platform: 'web',
        nickname: '',
        roleName: 'Cocos玩家',
        servers: []
      };
      var sharedClient = null;

      /** 登录场景与游戏场景共用一个 GameClient，登录态、推送连接保持连续。 */
      function getGameClient() {
        if (!sharedClient) {
          sharedClient = new GameClient();
        }
        return sharedClient;
      }
      function getEntryContext() {
        return context;
      }
      function setServers(servers) {
        context.servers = servers;
      }

      /** 优先推荐区服，其次第一个区服；没有区服返回 0。 */
      function pickServerId() {
        var list = context.servers;
        if (list.length === 0) {
          return 0;
        }
        var recommended = list.find(function (item) {
          return item.recommended;
        });
        return (recommended || list[0]).id;
      }
      cclegacy._RF.pop();
    }
  };
});

System.register("chunks:///_virtual/ClientProtocolDemo.ts", ['./rollupPluginModLoBabelHelpers.js', 'cc', './GameClient.ts', './HttpClient.ts'], function (exports) {
  var _applyDecoratedDescriptor, _inheritsLoose, _initializerDefineProperty, _assertThisInitialized, _asyncToGenerator, _regeneratorRuntime, cclegacy, _decorator, warn, Component, log, GameClient, DEFAULT_BASE_URL, DEFAULT_PUSH_URL, ApiError;
  return {
    setters: [function (module) {
      _applyDecoratedDescriptor = module.applyDecoratedDescriptor;
      _inheritsLoose = module.inheritsLoose;
      _initializerDefineProperty = module.initializerDefineProperty;
      _assertThisInitialized = module.assertThisInitialized;
      _asyncToGenerator = module.asyncToGenerator;
      _regeneratorRuntime = module.regeneratorRuntime;
    }, function (module) {
      cclegacy = module.cclegacy;
      _decorator = module._decorator;
      warn = module.warn;
      Component = module.Component;
      log = module.log;
    }, function (module) {
      GameClient = module.GameClient;
      DEFAULT_BASE_URL = module.DEFAULT_BASE_URL;
      DEFAULT_PUSH_URL = module.DEFAULT_PUSH_URL;
    }, function (module) {
      ApiError = module.ApiError;
    }],
    execute: function () {
      var _dec, _dec2, _dec3, _dec4, _dec5, _dec6, _dec7, _dec8, _class, _class2, _descriptor, _descriptor2, _descriptor3, _descriptor4, _descriptor5, _descriptor6, _descriptor7;
      cclegacy._RF.push({}, "81741V9kZRPy6CHyKnLPNwB", "ClientProtocolDemo", undefined);
      var ccclass = _decorator.ccclass,
        property = _decorator.property;

      /**
       * Cocos 客户端协议联调组件。
       * 默认只调用只读接口；登录、建角、聊天需要从编辑器或代码手动调用对应方法。
       */
      var ClientProtocolDemo = exports('ClientProtocolDemo', (_dec = ccclass('ClientProtocolDemo'), _dec2 = property({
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
      }), _dec(_class = (_class2 = /*#__PURE__*/function (_Component) {
        _inheritsLoose(ClientProtocolDemo, _Component);
        function ClientProtocolDemo() {
          var _this;
          for (var _len = arguments.length, args = new Array(_len), _key = 0; _key < _len; _key++) {
            args[_key] = arguments[_key];
          }
          _this = _Component.call.apply(_Component, [this].concat(args)) || this;
          _initializerDefineProperty(_this, "baseUrl", _descriptor, _assertThisInitialized(_this));
          _initializerDefineProperty(_this, "pushUrl", _descriptor2, _assertThisInitialized(_this));
          _initializerDefineProperty(_this, "username", _descriptor3, _assertThisInitialized(_this));
          _initializerDefineProperty(_this, "password", _descriptor4, _assertThisInitialized(_this));
          _initializerDefineProperty(_this, "channel", _descriptor5, _assertThisInitialized(_this));
          _initializerDefineProperty(_this, "platform", _descriptor6, _assertThisInitialized(_this));
          _initializerDefineProperty(_this, "runReadOnlyOnStart", _descriptor7, _assertThisInitialized(_this));
          _this.client = new GameClient();
          return _this;
        }
        var _proto = ClientProtocolDemo.prototype;
        _proto.start = /*#__PURE__*/function () {
          var _start = _asyncToGenerator( /*#__PURE__*/_regeneratorRuntime().mark(function _callee() {
            return _regeneratorRuntime().wrap(function _callee$(_context) {
              while (1) switch (_context.prev = _context.next) {
                case 0:
                  this.client.setBaseUrl(this.baseUrl);
                  this.client.setPushUrl(this.pushUrl);
                  if (!this.runReadOnlyOnStart) {
                    _context.next = 5;
                    break;
                  }
                  _context.next = 5;
                  return this.checkPublicProtocols();
                case 5:
                case "end":
                  return _context.stop();
              }
            }, _callee, this);
          }));
          function start() {
            return _start.apply(this, arguments);
          }
          return start;
        }() /** 不登录即可调用的协议。 */;
        _proto.checkPublicProtocols = /*#__PURE__*/
        function () {
          var _checkPublicProtocols = _asyncToGenerator( /*#__PURE__*/_regeneratorRuntime().mark(function _callee2() {
            var config, health, channels, servers, announcements;
            return _regeneratorRuntime().wrap(function _callee2$(_context2) {
              while (1) switch (_context2.prev = _context2.next) {
                case 0:
                  _context2.prev = 0;
                  _context2.next = 3;
                  return this.client.getClientConfig({
                    channel: this.channel,
                    platform: this.platform,
                    appVersion: '1.0.0',
                    deviceId: 'cocos-editor'
                  });
                case 3:
                  config = _context2.sent;
                  log('[ClientConfig]', config);
                  _context2.next = 7;
                  return this.client.getLoginHealth();
                case 7:
                  health = _context2.sent;
                  log('[LoginHealth]', health);
                  _context2.next = 11;
                  return this.client.getChannels();
                case 11:
                  channels = _context2.sent;
                  log('[Channels]', channels);
                  _context2.next = 15;
                  return this.client.getServers(this.channel);
                case 15:
                  servers = _context2.sent;
                  log('[Servers]', servers);
                  _context2.next = 19;
                  return this.client.getAnnouncements(this.channel, 20);
                case 19:
                  announcements = _context2.sent;
                  log('[Announcements]', announcements);
                  _context2.next = 26;
                  break;
                case 23:
                  _context2.prev = 23;
                  _context2.t0 = _context2["catch"](0);
                  this.printError('checkPublicProtocols', _context2.t0);
                case 26:
                case "end":
                  return _context2.stop();
              }
            }, _callee2, this, [[0, 23]]);
          }));
          function checkPublicProtocols() {
            return _checkPublicProtocols.apply(this, arguments);
          }
          return checkPublicProtocols;
        }() /** 注册并登录测试账号。 */;
        _proto.registerAndLogin = /*#__PURE__*/
        function () {
          var _registerAndLogin = _asyncToGenerator( /*#__PURE__*/_regeneratorRuntime().mark(function _callee3() {
            var response, _response, me;
            return _regeneratorRuntime().wrap(function _callee3$(_context3) {
              while (1) switch (_context3.prev = _context3.next) {
                case 0:
                  _context3.prev = 0;
                  _context3.next = 3;
                  return this.client.register({
                    username: this.username,
                    password: this.password,
                    nickname: this.username
                  });
                case 3:
                  response = _context3.sent;
                  log('[Register]', response);
                  _context3.next = 10;
                  break;
                case 7:
                  _context3.prev = 7;
                  _context3.t0 = _context3["catch"](0);
                  // 已存在账号时走登录
                  warn('[Register] 失败，尝试密码登录');
                case 10:
                  _context3.prev = 10;
                  _context3.next = 13;
                  return this.client.loginPassword({
                    username: this.username,
                    password: this.password
                  });
                case 13:
                  _response = _context3.sent;
                  log('[PasswordLogin]', _response);
                  _context3.next = 17;
                  return this.client.me();
                case 17:
                  me = _context3.sent;
                  log('[Me]', me);
                  _context3.next = 24;
                  break;
                case 21:
                  _context3.prev = 21;
                  _context3.t1 = _context3["catch"](10);
                  this.printError('registerAndLogin', _context3.t1);
                case 24:
                case "end":
                  return _context3.stop();
              }
            }, _callee3, this, [[0, 7], [10, 21]]);
          }));
          function registerAndLogin() {
            return _registerAndLogin.apply(this, arguments);
          }
          return registerAndLogin;
        }() /** 进入第一个区服，没角色时创建。 */;
        _proto.enterFirstRole = /*#__PURE__*/
        function () {
          var _enterFirstRole = _asyncToGenerator( /*#__PURE__*/_regeneratorRuntime().mark(function _callee4() {
            var servers, serverId, roles, _role, role, login, count, mails, push, ping;
            return _regeneratorRuntime().wrap(function _callee4$(_context4) {
              while (1) switch (_context4.prev = _context4.next) {
                case 0:
                  _context4.prev = 0;
                  _context4.next = 3;
                  return this.client.getServers(this.channel);
                case 3:
                  servers = _context4.sent;
                  if (!(servers.length === 0)) {
                    _context4.next = 7;
                    break;
                  }
                  warn('没有可用区服');
                  return _context4.abrupt("return");
                case 7:
                  serverId = servers[0].id;
                  _context4.next = 10;
                  return this.client.listRoles(serverId);
                case 10:
                  roles = _context4.sent;
                  if (!(roles.length === 0)) {
                    _context4.next = 19;
                    break;
                  }
                  _context4.next = 14;
                  return this.client.createRole({
                    serverId: serverId,
                    name: 'Cocos玩家',
                    avatar: ''
                  });
                case 14:
                  _role = _context4.sent;
                  log('[CreateRole]', _role);
                  _context4.next = 18;
                  return this.client.listRoles(serverId);
                case 18:
                  roles = _context4.sent;
                case 19:
                  role = roles[0];
                  _context4.next = 22;
                  return this.client.enterGame(role.id);
                case 22:
                  login = _context4.sent;
                  log('[EnterGame]', login);
                  _context4.next = 26;
                  return this.client.getUnreadMailCount();
                case 26:
                  count = _context4.sent;
                  log('[UnreadMailCount]', count);
                  _context4.next = 30;
                  return this.client.listMails(20);
                case 30:
                  mails = _context4.sent;
                  log('[Mails]', mails);
                  if (!(mails.length > 0)) {
                    _context4.next = 36;
                    break;
                  }
                  _context4.next = 35;
                  return this.client.readMail(mails[0].id);
                case 35:
                  log('[ReadMail]', mails[0].id);
                case 36:
                  push = this.client.connectPush();
                  push.onState(function (state) {
                    return log('[PushState]', state);
                  });
                  push.onPush(function (message) {
                    return log('[PushMessage]', message);
                  });
                  _context4.next = 41;
                  return this.client.sendWorldChat(role.id, 'Cocos 客户端世界频道测试');
                case 41:
                  log('[WorldChat] 已发送');
                  _context4.next = 44;
                  return this.client.ping();
                case 44:
                  ping = _context4.sent;
                  log('[GamePing]', ping);
                  _context4.next = 51;
                  break;
                case 48:
                  _context4.prev = 48;
                  _context4.t0 = _context4["catch"](0);
                  this.printError('enterFirstRole', _context4.t0);
                case 51:
                case "end":
                  return _context4.stop();
              }
            }, _callee4, this, [[0, 48]]);
          }));
          function enterFirstRole() {
            return _enterFirstRole.apply(this, arguments);
          }
          return enterFirstRole;
        }() /** 刷新登录态。 */;
        _proto.refreshSession = /*#__PURE__*/
        function () {
          var _refreshSession = _asyncToGenerator( /*#__PURE__*/_regeneratorRuntime().mark(function _callee5() {
            var response;
            return _regeneratorRuntime().wrap(function _callee5$(_context5) {
              while (1) switch (_context5.prev = _context5.next) {
                case 0:
                  _context5.prev = 0;
                  _context5.next = 3;
                  return this.client.refresh();
                case 3:
                  response = _context5.sent;
                  log('[Refresh]', response);
                  _context5.next = 10;
                  break;
                case 7:
                  _context5.prev = 7;
                  _context5.t0 = _context5["catch"](0);
                  this.printError('refreshSession', _context5.t0);
                case 10:
                case "end":
                  return _context5.stop();
              }
            }, _callee5, this, [[0, 7]]);
          }));
          function refreshSession() {
            return _refreshSession.apply(this, arguments);
          }
          return refreshSession;
        }() /** 角色注销并清理推送。 */;
        _proto.leaveGame = /*#__PURE__*/
        function () {
          var _leaveGame = _asyncToGenerator( /*#__PURE__*/_regeneratorRuntime().mark(function _callee6() {
            return _regeneratorRuntime().wrap(function _callee6$(_context6) {
              while (1) switch (_context6.prev = _context6.next) {
                case 0:
                  _context6.prev = 0;
                  _context6.next = 3;
                  return this.client.logoutRole();
                case 3:
                  log('[RoleLogout] ok');
                  _context6.next = 9;
                  break;
                case 6:
                  _context6.prev = 6;
                  _context6.t0 = _context6["catch"](0);
                  this.printError('leaveGame', _context6.t0);
                case 9:
                case "end":
                  return _context6.stop();
              }
            }, _callee6, this, [[0, 6]]);
          }));
          function leaveGame() {
            return _leaveGame.apply(this, arguments);
          }
          return leaveGame;
        }() /** 完整登出并清理本地登录态。 */;
        _proto.shutdown = /*#__PURE__*/
        function () {
          var _shutdown = _asyncToGenerator( /*#__PURE__*/_regeneratorRuntime().mark(function _callee7() {
            return _regeneratorRuntime().wrap(function _callee7$(_context7) {
              while (1) switch (_context7.prev = _context7.next) {
                case 0:
                  _context7.prev = 0;
                  _context7.next = 3;
                  return this.client.logout();
                case 3:
                  _context7.next = 8;
                  break;
                case 5:
                  _context7.prev = 5;
                  _context7.t0 = _context7["catch"](0);
                  this.printError('shutdown', _context7.t0);
                case 8:
                case "end":
                  return _context7.stop();
              }
            }, _callee7, this, [[0, 5]]);
          }));
          function shutdown() {
            return _shutdown.apply(this, arguments);
          }
          return shutdown;
        }();
        _proto.printError = function printError(scope, error) {
          if (error instanceof ApiError) {
            warn("[" + scope + "] API " + error.code + ": " + error.message);
            return;
          }
          warn("[" + scope + "]", error);
        };
        _proto.onDestroy = function onDestroy() {
          this.client.disconnectPush();
        };
        return ClientProtocolDemo;
      }(Component), (_descriptor = _applyDecoratedDescriptor(_class2.prototype, "baseUrl", [_dec2], {
        configurable: true,
        enumerable: true,
        writable: true,
        initializer: function initializer() {
          return DEFAULT_BASE_URL;
        }
      }), _descriptor2 = _applyDecoratedDescriptor(_class2.prototype, "pushUrl", [_dec3], {
        configurable: true,
        enumerable: true,
        writable: true,
        initializer: function initializer() {
          return DEFAULT_PUSH_URL;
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
      cclegacy._RF.pop();
    }
  };
});

System.register("chunks:///_virtual/GameClient.ts", ['./rollupPluginModLoBabelHelpers.js', 'cc', './HttpClient.ts', './PushSocket.ts'], function (exports) {
  var _asyncToGenerator, _regeneratorRuntime, cclegacy, sys, HttpClient, PushSocket;
  return {
    setters: [function (module) {
      _asyncToGenerator = module.asyncToGenerator;
      _regeneratorRuntime = module.regeneratorRuntime;
    }, function (module) {
      cclegacy = module.cclegacy;
      sys = module.sys;
    }, function (module) {
      HttpClient = module.HttpClient;
    }, function (module) {
      PushSocket = module.PushSocket;
    }],
    execute: function () {
      cclegacy._RF.push({}, "2196b+oYcJGz5yqq5QvUFjs", "GameClient", undefined);
      var DEFAULT_BASE_URL = exports('DEFAULT_BASE_URL', 'http://game.my-test.com');
      var DEFAULT_PUSH_URL = exports('DEFAULT_PUSH_URL', 'ws://game.my-test.com/ws');
      var SESSION_KEY = 'chelios.client.session';
      var ACTIVE_ROLE_KEY = 'chelios.client.activeRole';

      /**
       * 登录服 + 游戏服 + 推送服完整客户端。
       * 所有 HTTP 响应自动解包 ApiResult.data，业务错误抛 ApiError。
       */
      var GameClient = exports('GameClient', /*#__PURE__*/function () {
        function GameClient(baseUrl, pushUrl) {
          var _this = this;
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
          this.http = new HttpClient(baseUrl, function () {
            return _this.session;
          }, 15000);
        }

        // ---------------------------------------------------------------------
        // 登录服：客户端启动与元数据
        // ---------------------------------------------------------------------
        var _proto = GameClient.prototype;
        _proto.getClientConfig = /*#__PURE__*/
        function () {
          var _getClientConfig = _asyncToGenerator( /*#__PURE__*/_regeneratorRuntime().mark(function _callee(request) {
            return _regeneratorRuntime().wrap(function _callee$(_context) {
              while (1) switch (_context.prev = _context.next) {
                case 0:
                  return _context.abrupt("return", this.http.post('/api/client/config', request));
                case 1:
                case "end":
                  return _context.stop();
              }
            }, _callee, this);
          }));
          function getClientConfig(_x) {
            return _getClientConfig.apply(this, arguments);
          }
          return getClientConfig;
        }();
        _proto.getChannels = /*#__PURE__*/function () {
          var _getChannels = _asyncToGenerator( /*#__PURE__*/_regeneratorRuntime().mark(function _callee2() {
            return _regeneratorRuntime().wrap(function _callee2$(_context2) {
              while (1) switch (_context2.prev = _context2.next) {
                case 0:
                  return _context2.abrupt("return", this.http.get('/api/meta/channels'));
                case 1:
                case "end":
                  return _context2.stop();
              }
            }, _callee2, this);
          }));
          function getChannels() {
            return _getChannels.apply(this, arguments);
          }
          return getChannels;
        }();
        _proto.getLoginHealth = /*#__PURE__*/function () {
          var _getLoginHealth = _asyncToGenerator( /*#__PURE__*/_regeneratorRuntime().mark(function _callee3() {
            return _regeneratorRuntime().wrap(function _callee3$(_context3) {
              while (1) switch (_context3.prev = _context3.next) {
                case 0:
                  return _context3.abrupt("return", this.http.get('/api/meta/health'));
                case 1:
                case "end":
                  return _context3.stop();
              }
            }, _callee3, this);
          }));
          function getLoginHealth() {
            return _getLoginHealth.apply(this, arguments);
          }
          return getLoginHealth;
        }();
        _proto.getServers = /*#__PURE__*/function () {
          var _getServers = _asyncToGenerator( /*#__PURE__*/_regeneratorRuntime().mark(function _callee4(channel) {
            return _regeneratorRuntime().wrap(function _callee4$(_context4) {
              while (1) switch (_context4.prev = _context4.next) {
                case 0:
                  if (channel === void 0) {
                    channel = 'password';
                  }
                  return _context4.abrupt("return", this.http.get('/api/servers', {
                    params: {
                      channel: channel
                    }
                  }));
                case 2:
                case "end":
                  return _context4.stop();
              }
            }, _callee4, this);
          }));
          function getServers(_x2) {
            return _getServers.apply(this, arguments);
          }
          return getServers;
        }();
        _proto.getAnnouncements = /*#__PURE__*/function () {
          var _getAnnouncements = _asyncToGenerator( /*#__PURE__*/_regeneratorRuntime().mark(function _callee5(channel, limit) {
            return _regeneratorRuntime().wrap(function _callee5$(_context5) {
              while (1) switch (_context5.prev = _context5.next) {
                case 0:
                  if (channel === void 0) {
                    channel = 'password';
                  }
                  if (limit === void 0) {
                    limit = 20;
                  }
                  return _context5.abrupt("return", this.http.get('/api/announcements', {
                    params: {
                      channel: channel,
                      limit: limit
                    }
                  }));
                case 3:
                case "end":
                  return _context5.stop();
              }
            }, _callee5, this);
          }));
          function getAnnouncements(_x3, _x4) {
            return _getAnnouncements.apply(this, arguments);
          }
          return getAnnouncements;
        }() // ---------------------------------------------------------------------
        // 登录服：账号
        // ---------------------------------------------------------------------
        ;

        _proto.register = /*#__PURE__*/
        function () {
          var _register = _asyncToGenerator( /*#__PURE__*/_regeneratorRuntime().mark(function _callee6(payload) {
            var response;
            return _regeneratorRuntime().wrap(function _callee6$(_context6) {
              while (1) switch (_context6.prev = _context6.next) {
                case 0:
                  _context6.next = 2;
                  return this.http.post('/api/auth/register', payload);
                case 2:
                  response = _context6.sent;
                  this.applyLogin(response, true);
                  return _context6.abrupt("return", response);
                case 5:
                case "end":
                  return _context6.stop();
              }
            }, _callee6, this);
          }));
          function register(_x5) {
            return _register.apply(this, arguments);
          }
          return register;
        }();
        _proto.loginPassword = /*#__PURE__*/function () {
          var _loginPassword = _asyncToGenerator( /*#__PURE__*/_regeneratorRuntime().mark(function _callee7(payload) {
            var response;
            return _regeneratorRuntime().wrap(function _callee7$(_context7) {
              while (1) switch (_context7.prev = _context7.next) {
                case 0:
                  _context7.next = 2;
                  return this.http.post('/api/auth/login/password', payload);
                case 2:
                  response = _context7.sent;
                  this.applyLogin(response, true);
                  return _context7.abrupt("return", response);
                case 5:
                case "end":
                  return _context7.stop();
              }
            }, _callee7, this);
          }));
          function loginPassword(_x6) {
            return _loginPassword.apply(this, arguments);
          }
          return loginPassword;
        }();
        _proto.loginWechat = /*#__PURE__*/function () {
          var _loginWechat = _asyncToGenerator( /*#__PURE__*/_regeneratorRuntime().mark(function _callee8(payload) {
            return _regeneratorRuntime().wrap(function _callee8$(_context8) {
              while (1) switch (_context8.prev = _context8.next) {
                case 0:
                  return _context8.abrupt("return", this.loginThird('wechat_mini', payload));
                case 1:
                case "end":
                  return _context8.stop();
              }
            }, _callee8, this);
          }));
          function loginWechat(_x7) {
            return _loginWechat.apply(this, arguments);
          }
          return loginWechat;
        }();
        _proto.loginDouyin = /*#__PURE__*/function () {
          var _loginDouyin = _asyncToGenerator( /*#__PURE__*/_regeneratorRuntime().mark(function _callee9(payload) {
            return _regeneratorRuntime().wrap(function _callee9$(_context9) {
              while (1) switch (_context9.prev = _context9.next) {
                case 0:
                  return _context9.abrupt("return", this.loginThird('douyin_mini', payload));
                case 1:
                case "end":
                  return _context9.stop();
              }
            }, _callee9, this);
          }));
          function loginDouyin(_x8) {
            return _loginDouyin.apply(this, arguments);
          }
          return loginDouyin;
        }();
        _proto.loginGoogle = /*#__PURE__*/function () {
          var _loginGoogle = _asyncToGenerator( /*#__PURE__*/_regeneratorRuntime().mark(function _callee10(payload) {
            return _regeneratorRuntime().wrap(function _callee10$(_context10) {
              while (1) switch (_context10.prev = _context10.next) {
                case 0:
                  return _context10.abrupt("return", this.loginThird('google', payload));
                case 1:
                case "end":
                  return _context10.stop();
              }
            }, _callee10, this);
          }));
          function loginGoogle(_x9) {
            return _loginGoogle.apply(this, arguments);
          }
          return loginGoogle;
        }();
        _proto.loginIos = /*#__PURE__*/function () {
          var _loginIos = _asyncToGenerator( /*#__PURE__*/_regeneratorRuntime().mark(function _callee11(payload) {
            return _regeneratorRuntime().wrap(function _callee11$(_context11) {
              while (1) switch (_context11.prev = _context11.next) {
                case 0:
                  return _context11.abrupt("return", this.loginThird('apple_ios', payload));
                case 1:
                case "end":
                  return _context11.stop();
              }
            }, _callee11, this);
          }));
          function loginIos(_x10) {
            return _loginIos.apply(this, arguments);
          }
          return loginIos;
        }() /** 通用第三方入口：wechat_mini / douyin_mini / google / apple_ios。 */;
        _proto.loginThird = /*#__PURE__*/
        function () {
          var _loginThird = _asyncToGenerator( /*#__PURE__*/_regeneratorRuntime().mark(function _callee12(channel, payload) {
            var response;
            return _regeneratorRuntime().wrap(function _callee12$(_context12) {
              while (1) switch (_context12.prev = _context12.next) {
                case 0:
                  _context12.next = 2;
                  return this.http.post("/api/auth/login/third/" + encodeURIComponent(channel), payload);
                case 2:
                  response = _context12.sent;
                  this.applyLogin(response, true);
                  return _context12.abrupt("return", response);
                case 5:
                case "end":
                  return _context12.stop();
              }
            }, _callee12, this);
          }));
          function loginThird(_x11, _x12) {
            return _loginThird.apply(this, arguments);
          }
          return loginThird;
        }();
        _proto.me = /*#__PURE__*/function () {
          var _me = _asyncToGenerator( /*#__PURE__*/_regeneratorRuntime().mark(function _callee13() {
            return _regeneratorRuntime().wrap(function _callee13$(_context13) {
              while (1) switch (_context13.prev = _context13.next) {
                case 0:
                  return _context13.abrupt("return", this.http.get('/api/auth/me', {
                    signed: true
                  }));
                case 1:
                case "end":
                  return _context13.stop();
              }
            }, _callee13, this);
          }));
          function me() {
            return _me.apply(this, arguments);
          }
          return me;
        }() /** 刷新登录态；服务端会轮换 accessId/secret。 */;
        _proto.refresh = /*#__PURE__*/
        function () {
          var _refresh = _asyncToGenerator( /*#__PURE__*/_regeneratorRuntime().mark(function _callee14() {
            var response;
            return _regeneratorRuntime().wrap(function _callee14$(_context14) {
              while (1) switch (_context14.prev = _context14.next) {
                case 0:
                  _context14.next = 2;
                  return this.http.post('/api/auth/refresh', undefined, {
                    signed: true
                  });
                case 2:
                  response = _context14.sent;
                  this.applyLogin(response);
                  return _context14.abrupt("return", response);
                case 5:
                case "end":
                  return _context14.stop();
              }
            }, _callee14, this);
          }));
          function refresh() {
            return _refresh.apply(this, arguments);
          }
          return refresh;
        }();
        _proto.logout = /*#__PURE__*/function () {
          var _logout = _asyncToGenerator( /*#__PURE__*/_regeneratorRuntime().mark(function _callee15() {
            return _regeneratorRuntime().wrap(function _callee15$(_context15) {
              while (1) switch (_context15.prev = _context15.next) {
                case 0:
                  _context15.prev = 0;
                  if (!this.hasSession()) {
                    _context15.next = 4;
                    break;
                  }
                  _context15.next = 4;
                  return this.http.post('/api/auth/logout', undefined, {
                    signed: true
                  });
                case 4:
                  _context15.prev = 4;
                  this.disconnectPush();
                  this.clearSession();
                  return _context15.finish(4);
                case 8:
                case "end":
                  return _context15.stop();
              }
            }, _callee15, this, [[0,, 4, 8]]);
          }));
          function logout() {
            return _logout.apply(this, arguments);
          }
          return logout;
        }() // ---------------------------------------------------------------------
        // 游戏服：连通性、角色
        // ---------------------------------------------------------------------
        ;

        _proto.getGameHealth = /*#__PURE__*/
        function () {
          var _getGameHealth = _asyncToGenerator( /*#__PURE__*/_regeneratorRuntime().mark(function _callee16() {
            return _regeneratorRuntime().wrap(function _callee16$(_context16) {
              while (1) switch (_context16.prev = _context16.next) {
                case 0:
                  return _context16.abrupt("return", this.http.get('/api/game/health'));
                case 1:
                case "end":
                  return _context16.stop();
              }
            }, _callee16, this);
          }));
          function getGameHealth() {
            return _getGameHealth.apply(this, arguments);
          }
          return getGameHealth;
        }();
        _proto.ping = /*#__PURE__*/function () {
          var _ping = _asyncToGenerator( /*#__PURE__*/_regeneratorRuntime().mark(function _callee17() {
            return _regeneratorRuntime().wrap(function _callee17$(_context17) {
              while (1) switch (_context17.prev = _context17.next) {
                case 0:
                  return _context17.abrupt("return", this.http.get('/api/game/role/ping', {
                    signed: true
                  }));
                case 1:
                case "end":
                  return _context17.stop();
              }
            }, _callee17, this);
          }));
          function ping() {
            return _ping.apply(this, arguments);
          }
          return ping;
        }();
        _proto.createRole = /*#__PURE__*/function () {
          var _createRole = _asyncToGenerator( /*#__PURE__*/_regeneratorRuntime().mark(function _callee18(payload) {
            return _regeneratorRuntime().wrap(function _callee18$(_context18) {
              while (1) switch (_context18.prev = _context18.next) {
                case 0:
                  return _context18.abrupt("return", this.http.post('/api/game/role/create', payload, {
                    signed: true
                  }));
                case 1:
                case "end":
                  return _context18.stop();
              }
            }, _callee18, this);
          }));
          function createRole(_x13) {
            return _createRole.apply(this, arguments);
          }
          return createRole;
        }();
        _proto.listRoles = /*#__PURE__*/function () {
          var _listRoles = _asyncToGenerator( /*#__PURE__*/_regeneratorRuntime().mark(function _callee19(serverId) {
            return _regeneratorRuntime().wrap(function _callee19$(_context19) {
              while (1) switch (_context19.prev = _context19.next) {
                case 0:
                  return _context19.abrupt("return", this.http.get('/api/game/role/list', {
                    signed: true,
                    params: serverId === undefined ? undefined : {
                      serverId: serverId
                    }
                  }));
                case 1:
                case "end":
                  return _context19.stop();
              }
            }, _callee19, this);
          }));
          function listRoles(_x14) {
            return _listRoles.apply(this, arguments);
          }
          return listRoles;
        }();
        _proto.roleDetail = /*#__PURE__*/function () {
          var _roleDetail = _asyncToGenerator( /*#__PURE__*/_regeneratorRuntime().mark(function _callee20(roleId) {
            return _regeneratorRuntime().wrap(function _callee20$(_context20) {
              while (1) switch (_context20.prev = _context20.next) {
                case 0:
                  return _context20.abrupt("return", this.http.get("/api/game/role/" + roleId, {
                    signed: true
                  }));
                case 1:
                case "end":
                  return _context20.stop();
              }
            }, _callee20, this);
          }));
          function roleDetail(_x15) {
            return _roleDetail.apply(this, arguments);
          }
          return roleDetail;
        }() /** 角色进入游戏，返回 pushToken / pushUrl / 未读邮件数。 */;
        _proto.enterGame = /*#__PURE__*/
        function () {
          var _enterGame = _asyncToGenerator( /*#__PURE__*/_regeneratorRuntime().mark(function _callee21(roleId) {
            var response;
            return _regeneratorRuntime().wrap(function _callee21$(_context21) {
              while (1) switch (_context21.prev = _context21.next) {
                case 0:
                  _context21.next = 2;
                  return this.http.post('/api/game/role/login', {
                    roleId: roleId
                  }, {
                    signed: true
                  });
                case 2:
                  response = _context21.sent;
                  this.activeRole = {
                    roleId: response.role.id,
                    serverId: response.role.serverId,
                    pushToken: response.pushToken,
                    pushUrl: response.pushUrl,
                    pushExpiresAt: response.pushExpiresAt
                  };
                  writeJson(ACTIVE_ROLE_KEY, this.activeRole);
                  return _context21.abrupt("return", response);
                case 6:
                case "end":
                  return _context21.stop();
              }
            }, _callee21, this);
          }));
          function enterGame(_x16) {
            return _enterGame.apply(this, arguments);
          }
          return enterGame;
        }();
        _proto.logoutRole = /*#__PURE__*/function () {
          var _logoutRole = _asyncToGenerator( /*#__PURE__*/_regeneratorRuntime().mark(function _callee22(pushToken) {
            var _this$activeRole;
            var token, _this$activeRole2;
            return _regeneratorRuntime().wrap(function _callee22$(_context22) {
              while (1) switch (_context22.prev = _context22.next) {
                case 0:
                  token = pushToken || ((_this$activeRole = this.activeRole) == null ? void 0 : _this$activeRole.pushToken);
                  _context22.prev = 1;
                  _context22.next = 4;
                  return this.http.post('/api/game/role/logout', token ? {
                    pushToken: token
                  } : {}, {
                    signed: true
                  });
                case 4:
                  _context22.prev = 4;
                  if (!pushToken || token === ((_this$activeRole2 = this.activeRole) == null ? void 0 : _this$activeRole2.pushToken)) {
                    this.disconnectPush();
                    this.activeRole = null;
                    sys.localStorage.removeItem(ACTIVE_ROLE_KEY);
                  }
                  return _context22.finish(4);
                case 7:
                case "end":
                  return _context22.stop();
              }
            }, _callee22, this, [[1,, 4, 7]]);
          }));
          function logoutRole(_x17) {
            return _logoutRole.apply(this, arguments);
          }
          return logoutRole;
        }();
        _proto.getUnreadMailCount = /*#__PURE__*/function () {
          var _getUnreadMailCount = _asyncToGenerator( /*#__PURE__*/_regeneratorRuntime().mark(function _callee23() {
            var data;
            return _regeneratorRuntime().wrap(function _callee23$(_context23) {
              while (1) switch (_context23.prev = _context23.next) {
                case 0:
                  _context23.next = 2;
                  return this.http.get('/api/game/role/unread-mail-count', {
                    signed: true
                  });
                case 2:
                  data = _context23.sent;
                  return _context23.abrupt("return", data.count);
                case 4:
                case "end":
                  return _context23.stop();
              }
            }, _callee23, this);
          }));
          function getUnreadMailCount() {
            return _getUnreadMailCount.apply(this, arguments);
          }
          return getUnreadMailCount;
        }() // ---------------------------------------------------------------------
        // 游戏服：邮件、聊天
        // ---------------------------------------------------------------------
        ;

        _proto.listMails = /*#__PURE__*/
        function () {
          var _listMails = _asyncToGenerator( /*#__PURE__*/_regeneratorRuntime().mark(function _callee24(limit) {
            return _regeneratorRuntime().wrap(function _callee24$(_context24) {
              while (1) switch (_context24.prev = _context24.next) {
                case 0:
                  if (limit === void 0) {
                    limit = 50;
                  }
                  return _context24.abrupt("return", this.http.get('/api/game/mail/list', {
                    signed: true,
                    params: {
                      limit: limit
                    }
                  }));
                case 2:
                case "end":
                  return _context24.stop();
              }
            }, _callee24, this);
          }));
          function listMails(_x18) {
            return _listMails.apply(this, arguments);
          }
          return listMails;
        }();
        _proto.readMail = /*#__PURE__*/function () {
          var _readMail = _asyncToGenerator( /*#__PURE__*/_regeneratorRuntime().mark(function _callee25(mailId) {
            return _regeneratorRuntime().wrap(function _callee25$(_context25) {
              while (1) switch (_context25.prev = _context25.next) {
                case 0:
                  _context25.next = 2;
                  return this.http.post("/api/game/mail/" + mailId + "/read", undefined, {
                    signed: true
                  });
                case 2:
                case "end":
                  return _context25.stop();
              }
            }, _callee25, this);
          }));
          function readMail(_x19) {
            return _readMail.apply(this, arguments);
          }
          return readMail;
        }();
        _proto.sendWorldChat = /*#__PURE__*/function () {
          var _sendWorldChat = _asyncToGenerator( /*#__PURE__*/_regeneratorRuntime().mark(function _callee26(roleId, content) {
            var payload;
            return _regeneratorRuntime().wrap(function _callee26$(_context26) {
              while (1) switch (_context26.prev = _context26.next) {
                case 0:
                  payload = {
                    roleId: roleId,
                    content: content
                  };
                  _context26.next = 3;
                  return this.http.post('/api/game/push/world-chat', payload, {
                    signed: true
                  });
                case 3:
                case "end":
                  return _context26.stop();
              }
            }, _callee26, this);
          }));
          function sendWorldChat(_x20, _x21) {
            return _sendWorldChat.apply(this, arguments);
          }
          return sendWorldChat;
        }();
        _proto.sendPrivateChat = /*#__PURE__*/function () {
          var _sendPrivateChat = _asyncToGenerator( /*#__PURE__*/_regeneratorRuntime().mark(function _callee27(fromRoleId, targetRoleId, content) {
            var payload;
            return _regeneratorRuntime().wrap(function _callee27$(_context27) {
              while (1) switch (_context27.prev = _context27.next) {
                case 0:
                  payload = {
                    fromRoleId: fromRoleId,
                    targetRoleId: targetRoleId,
                    content: content
                  };
                  _context27.next = 3;
                  return this.http.post('/api/game/push/private-chat', payload, {
                    signed: true
                  });
                case 3:
                case "end":
                  return _context27.stop();
              }
            }, _callee27, this);
          }));
          function sendPrivateChat(_x22, _x23, _x24) {
            return _sendPrivateChat.apply(this, arguments);
          }
          return sendPrivateChat;
        }() // ---------------------------------------------------------------------
        // 推送 WebSocket
        // ---------------------------------------------------------------------
        /**
         * 连接推送服。默认使用角色登录返回的 pushUrl；
         * 如果返回的是 127.0.0.1/localhost，则替换成客户端配置的 game.my-test.com 地址。
         */;

        _proto.connectPush = function connectPush(overridePushUrl) {
          if (!this.activeRole) {
            throw new Error('请先调用 enterGame(roleId)');
          }
          var token = this.activeRole.pushToken;
          var returnedUrl = overridePushUrl || this.activeRole.pushUrl || this.pushBaseUrl;
          var url = this.normalizePushUrl(returnedUrl, token);
          this.disconnectPush();
          this.pushSocket = new PushSocket(url, token);
          this.pushSocket.connect();
          return this.pushSocket;
        };
        _proto.onPush = function onPush(handler) {
          if (!this.pushSocket) {
            throw new Error('请先 connectPush()');
          }
          this.pushSocket.onPush(handler);
          return this;
        };
        _proto.disconnectPush = function disconnectPush() {
          if (this.pushSocket) {
            this.pushSocket.close();
            this.pushSocket = null;
          }
        };
        _proto.getPushSocket = function getPushSocket() {
          return this.pushSocket;
        }

        // ---------------------------------------------------------------------
        // 登录态
        // ---------------------------------------------------------------------
        ;

        _proto.getSession = function getSession() {
          return this.session;
        };
        _proto.getActiveRole = function getActiveRole() {
          return this.activeRole;
        };
        _proto.hasSession = function hasSession() {
          return !!this.session && !!this.session.accessId && !!this.session.secret && (this.session.expiresAt <= 0 || this.session.expiresAt > Date.now());
        };
        _proto.getBaseUrl = function getBaseUrl() {
          return this.http.getBaseUrl();
        };
        _proto.setBaseUrl = function setBaseUrl(baseUrl) {
          this.http.setBaseUrl(baseUrl);
        };
        _proto.setPushUrl = function setPushUrl(pushUrl) {
          this.pushBaseUrl = pushUrl;
        };
        _proto.clearSession = function clearSession() {
          this.session = null;
          this.activeRole = null;
          sys.localStorage.removeItem(SESSION_KEY);
          sys.localStorage.removeItem(ACTIVE_ROLE_KEY);
        };
        _proto.applyLogin = function applyLogin(response, resetRole) {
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
        };
        _proto.normalizePushUrl = function normalizePushUrl(url, token) {
          if (/[?&]token=/.test(url)) {
            return url;
          }
          if (!/127\.0\.0\.1|localhost/.test(url)) {
            return url;
          }
          var separator = this.pushBaseUrl.includes('?') ? '&' : '?';
          return "" + this.pushBaseUrl + separator + "token=" + encodeURIComponent(token);
        };
        return GameClient;
      }());
      function writeJson(key, value) {
        try {
          sys.localStorage.setItem(key, JSON.stringify(value));
        } catch (e) {
          // 本地存储不可用时只保留内存态。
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
      cclegacy._RF.pop();
    }
  };
});

System.register("chunks:///_virtual/GameScene.ts", ['./rollupPluginModLoBabelHelpers.js', 'cc', './ClientContext.ts', './HttpClient.ts', './Marquee.ts', './Toast.ts'], function (exports) {
  var _applyDecoratedDescriptor, _inheritsLoose, _initializerDefineProperty, _assertThisInitialized, _asyncToGenerator, _regeneratorRuntime, cclegacy, _decorator, Label, Component, director, getGameClient, getEntryContext, setServers, pickServerId, ApiError, Marquee, Toast;
  return {
    setters: [function (module) {
      _applyDecoratedDescriptor = module.applyDecoratedDescriptor;
      _inheritsLoose = module.inheritsLoose;
      _initializerDefineProperty = module.initializerDefineProperty;
      _assertThisInitialized = module.assertThisInitialized;
      _asyncToGenerator = module.asyncToGenerator;
      _regeneratorRuntime = module.regeneratorRuntime;
    }, function (module) {
      cclegacy = module.cclegacy;
      _decorator = module._decorator;
      Label = module.Label;
      Component = module.Component;
      director = module.director;
    }, function (module) {
      getGameClient = module.getGameClient;
      getEntryContext = module.getEntryContext;
      setServers = module.setServers;
      pickServerId = module.pickServerId;
    }, function (module) {
      ApiError = module.ApiError;
    }, function (module) {
      Marquee = module.Marquee;
    }, function (module) {
      Toast = module.Toast;
    }],
    execute: function () {
      var _dec, _dec2, _dec3, _dec4, _dec5, _dec6, _dec7, _class, _class2, _descriptor, _descriptor2, _descriptor3, _descriptor4, _descriptor5, _descriptor6;
      cclegacy._RF.push({}, "a5476kwGplPvIJoDJmLBHMb", "GameScene", undefined);
      var ccclass = _decorator.ccclass,
        property = _decorator.property;
      var PUSH_TYPE_LABELS = {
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
      var GameScene = exports('GameScene', (_dec = ccclass('GameScene'), _dec2 = property({
        type: Label,
        tooltip: '角色信息'
      }), _dec3 = property({
        type: Label,
        tooltip: '状态提示'
      }), _dec4 = property({
        type: Marquee,
        tooltip: '跑马灯'
      }), _dec5 = property({
        type: Toast,
        tooltip: '轻提示'
      }), _dec6 = property({
        tooltip: '没有角色时自动创建的角色名'
      }), _dec7 = property({
        tooltip: '渠道，用于拉取区服列表'
      }), _dec(_class = (_class2 = /*#__PURE__*/function (_Component) {
        _inheritsLoose(GameScene, _Component);
        function GameScene() {
          var _this;
          for (var _len = arguments.length, args = new Array(_len), _key = 0; _key < _len; _key++) {
            args[_key] = arguments[_key];
          }
          _this = _Component.call.apply(_Component, [this].concat(args)) || this;
          _initializerDefineProperty(_this, "roleLabel", _descriptor, _assertThisInitialized(_this));
          _initializerDefineProperty(_this, "statusLabel", _descriptor2, _assertThisInitialized(_this));
          _initializerDefineProperty(_this, "marquee", _descriptor3, _assertThisInitialized(_this));
          _initializerDefineProperty(_this, "toast", _descriptor4, _assertThisInitialized(_this));
          _initializerDefineProperty(_this, "roleName", _descriptor5, _assertThisInitialized(_this));
          _initializerDefineProperty(_this, "channel", _descriptor6, _assertThisInitialized(_this));
          _this.client = null;
          return _this;
        }
        var _proto = GameScene.prototype;
        _proto.onLoad = function onLoad() {
          this.client = getGameClient();
          getEntryContext().channel = this.channel;
        };
        _proto.start = function start() {
          if (this.marquee) {
            this.marquee.setMessage('欢迎来到游戏世界，祝您游戏愉快！');
          }
          void this.enterGameFlow();
        };
        _proto.enterGameFlow = /*#__PURE__*/function () {
          var _enterGameFlow = _asyncToGenerator( /*#__PURE__*/_regeneratorRuntime().mark(function _callee() {
            var role, serverId;
            return _regeneratorRuntime().wrap(function _callee$(_context) {
              while (1) switch (_context.prev = _context.next) {
                case 0:
                  if (this.client.hasSession()) {
                    _context.next = 5;
                    break;
                  }
                  this.setStatus('登录已失效，请重新登录');
                  this.showToast('登录已失效，请重新登录');
                  this.scheduleOnce(function () {
                    return director.loadScene('Login');
                  }, 0.9);
                  return _context.abrupt("return");
                case 5:
                  _context.prev = 5;
                  if (this.client.getActiveRole()) {
                    _context.next = 25;
                    break;
                  }
                  this.setStatus('正在获取角色...');
                  _context.next = 10;
                  return this.client.listRoles();
                case 10:
                  role = _context.sent[0];
                  if (role) {
                    _context.next = 22;
                    break;
                  }
                  _context.next = 14;
                  return this.resolveServerId();
                case 14:
                  serverId = _context.sent;
                  if (serverId) {
                    _context.next = 17;
                    break;
                  }
                  throw new Error('没有可用区服，无法创建角色');
                case 17:
                  this.setStatus('正在创建角色...');
                  _context.next = 20;
                  return this.client.createRole({
                    serverId: serverId,
                    name: this.roleName,
                    avatar: ''
                  });
                case 20:
                  role = _context.sent;
                  this.showToast("\u89D2\u8272 " + role.name + " \u521B\u5EFA\u6210\u529F");
                case 22:
                  this.setStatus('正在进入游戏...');
                  _context.next = 25;
                  return this.client.enterGame(role.id);
                case 25:
                  void this.refreshRoleInfo();
                  this.setStatus('已进入游戏');
                  this.connectPush();
                  _context.next = 34;
                  break;
                case 30:
                  _context.prev = 30;
                  _context.t0 = _context["catch"](5);
                  this.setStatus("\u8FDB\u5165\u6E38\u620F\u5931\u8D25\uFF1A" + errorText(_context.t0));
                  this.showToast(errorText(_context.t0), 2.4);
                case 34:
                case "end":
                  return _context.stop();
              }
            }, _callee, this, [[5, 30]]);
          }));
          function enterGameFlow() {
            return _enterGameFlow.apply(this, arguments);
          }
          return enterGameFlow;
        }();
        _proto.resolveServerId = /*#__PURE__*/function () {
          var _resolveServerId = _asyncToGenerator( /*#__PURE__*/_regeneratorRuntime().mark(function _callee2() {
            var cached, servers;
            return _regeneratorRuntime().wrap(function _callee2$(_context2) {
              while (1) switch (_context2.prev = _context2.next) {
                case 0:
                  cached = pickServerId();
                  if (!(cached > 0)) {
                    _context2.next = 3;
                    break;
                  }
                  return _context2.abrupt("return", cached);
                case 3:
                  _context2.next = 5;
                  return this.client.getServers(this.channel);
                case 5:
                  servers = _context2.sent;
                  setServers(servers);
                  return _context2.abrupt("return", pickServerId());
                case 8:
                case "end":
                  return _context2.stop();
              }
            }, _callee2, this);
          }));
          function resolveServerId() {
            return _resolveServerId.apply(this, arguments);
          }
          return resolveServerId;
        }();
        _proto.refreshRoleInfo = /*#__PURE__*/function () {
          var _refreshRoleInfo = _asyncToGenerator( /*#__PURE__*/_regeneratorRuntime().mark(function _callee3() {
            var active, role;
            return _regeneratorRuntime().wrap(function _callee3$(_context3) {
              while (1) switch (_context3.prev = _context3.next) {
                case 0:
                  active = this.client.getActiveRole();
                  if (active) {
                    _context3.next = 3;
                    break;
                  }
                  return _context3.abrupt("return");
                case 3:
                  _context3.prev = 3;
                  _context3.next = 6;
                  return this.client.roleDetail(active.roleId);
                case 6:
                  role = _context3.sent;
                  this.setRoleText(role.name + "  Lv." + role.level + "  \xB7  \u533A\u670D " + (role.serverName || active.serverId));
                  _context3.next = 13;
                  break;
                case 10:
                  _context3.prev = 10;
                  _context3.t0 = _context3["catch"](3);
                  this.setRoleText("\u89D2\u8272 ID " + active.roleId + "  \xB7  \u533A\u670D " + active.serverId);
                case 13:
                case "end":
                  return _context3.stop();
              }
            }, _callee3, this, [[3, 10]]);
          }));
          function refreshRoleInfo() {
            return _refreshRoleInfo.apply(this, arguments);
          }
          return refreshRoleInfo;
        }();
        _proto.connectPush = function connectPush() {
          var _this2 = this;
          try {
            var push = this.client.connectPush();
            push.onState(function (state) {
              return _this2.setStatus("\u63A8\u9001\u8FDE\u63A5\uFF1A" + state);
            });
            push.onPush(function (message) {
              return _this2.onPushMessage(message);
            });
          } catch (e) {
            this.setStatus("\u63A8\u9001\u8FDE\u63A5\u5931\u8D25\uFF1A" + errorText(e));
          }
        };
        _proto.onPushMessage = function onPushMessage(message) {
          var label = PUSH_TYPE_LABELS[message.type] || '消息';
          var content = message.content || message.title;
          if (content && this.marquee) {
            this.marquee.push("[" + label + "] " + content);
          }
        }

        /** Button clickEvents 入口：退出登录并返回登录界面。 */;
        _proto.onClickLogout = function onClickLogout() {
          void this.logoutFlow();
        };
        _proto.logoutFlow = /*#__PURE__*/function () {
          var _logoutFlow = _asyncToGenerator( /*#__PURE__*/_regeneratorRuntime().mark(function _callee4() {
            return _regeneratorRuntime().wrap(function _callee4$(_context4) {
              while (1) switch (_context4.prev = _context4.next) {
                case 0:
                  _context4.prev = 0;
                  _context4.next = 3;
                  return this.client.logoutRole();
                case 3:
                  _context4.next = 7;
                  break;
                case 5:
                  _context4.prev = 5;
                  _context4.t0 = _context4["catch"](0);
                case 7:
                  _context4.prev = 7;
                  _context4.next = 10;
                  return this.client.logout();
                case 10:
                  _context4.next = 16;
                  break;
                case 12:
                  _context4.prev = 12;
                  _context4.t1 = _context4["catch"](7);
                  this.client.clearSession();
                  this.client.disconnectPush();
                case 16:
                  director.loadScene('Login');
                case 17:
                case "end":
                  return _context4.stop();
              }
            }, _callee4, this, [[0, 5], [7, 12]]);
          }));
          function logoutFlow() {
            return _logoutFlow.apply(this, arguments);
          }
          return logoutFlow;
        }();
        _proto.setRoleText = function setRoleText(text) {
          if (this.roleLabel) {
            this.roleLabel.string = text;
          }
        };
        _proto.setStatus = function setStatus(text) {
          if (this.statusLabel) {
            this.statusLabel.string = text;
          }
        };
        _proto.showToast = function showToast(message, duration) {
          if (duration === void 0) {
            duration = 1.8;
          }
          if (this.toast) {
            this.toast.show(message, duration);
          }
        };
        _proto.onDestroy = function onDestroy() {
          this.client.disconnectPush();
        };
        return GameScene;
      }(Component), (_descriptor = _applyDecoratedDescriptor(_class2.prototype, "roleLabel", [_dec2], {
        configurable: true,
        enumerable: true,
        writable: true,
        initializer: function initializer() {
          return null;
        }
      }), _descriptor2 = _applyDecoratedDescriptor(_class2.prototype, "statusLabel", [_dec3], {
        configurable: true,
        enumerable: true,
        writable: true,
        initializer: function initializer() {
          return null;
        }
      }), _descriptor3 = _applyDecoratedDescriptor(_class2.prototype, "marquee", [_dec4], {
        configurable: true,
        enumerable: true,
        writable: true,
        initializer: function initializer() {
          return null;
        }
      }), _descriptor4 = _applyDecoratedDescriptor(_class2.prototype, "toast", [_dec5], {
        configurable: true,
        enumerable: true,
        writable: true,
        initializer: function initializer() {
          return null;
        }
      }), _descriptor5 = _applyDecoratedDescriptor(_class2.prototype, "roleName", [_dec6], {
        configurable: true,
        enumerable: true,
        writable: true,
        initializer: function initializer() {
          return 'Cocos玩家';
        }
      }), _descriptor6 = _applyDecoratedDescriptor(_class2.prototype, "channel", [_dec7], {
        configurable: true,
        enumerable: true,
        writable: true,
        initializer: function initializer() {
          return 'password';
        }
      })), _class2)) || _class));
      function errorText(error) {
        if (error instanceof ApiError) {
          return "API " + error.code + ": " + error.message;
        }
        if (error instanceof Error) {
          return error.message;
        }
        return String(error);
      }
      cclegacy._RF.pop();
    }
  };
});

System.register("chunks:///_virtual/HmacSha256.ts", ['cc'], function (exports) {
  var cclegacy;
  return {
    setters: [function (module) {
      cclegacy = module.cclegacy;
    }],
    execute: function () {
      exports({
        hmacSha256Hex: hmacSha256Hex,
        randomNonce: randomNonce,
        signRequest: signRequest
      });
      cclegacy._RF.push({}, "1127bPLKFFDhrCd8I4xAyH8", "HmacSha256", undefined);
      /**
       * 纯 TypeScript SHA-256 / HMAC-SHA256，避免 Cocos 原生平台依赖 Node crypto。
       * 服务端签名：hex(HMAC-SHA256(secret, canonical))。
       */

      var K = new Uint32Array([0x428a2f98, 0x71374491, 0xb5c0fbcf, 0xe9b5dba5, 0x3956c25b, 0x59f111f1, 0x923f82a4, 0xab1c5ed5, 0xd807aa98, 0x12835b01, 0x243185be, 0x550c7dc3, 0x72be5d74, 0x80deb1fe, 0x9bdc06a7, 0xc19bf174, 0xe49b69c1, 0xefbe4786, 0x0fc19dc6, 0x240ca1cc, 0x2de92c6f, 0x4a7484aa, 0x5cb0a9dc, 0x76f988da, 0x983e5152, 0xa831c66d, 0xb00327c8, 0xbf597fc7, 0xc6e00bf3, 0xd5a79147, 0x06ca6351, 0x14292967, 0x27b70a85, 0x2e1b2138, 0x4d2c6dfc, 0x53380d13, 0x650a7354, 0x766a0abb, 0x81c2c92e, 0x92722c85, 0xa2bfe8a1, 0xa81a664b, 0xc24b8b70, 0xc76c51a3, 0xd192e819, 0xd6990624, 0xf40e3585, 0x106aa070, 0x19a4c116, 0x1e376c08, 0x2748774c, 0x34b0bcb5, 0x391c0cb3, 0x4ed8aa4a, 0x5b9cca4f, 0x682e6ff3, 0x748f82ee, 0x78a5636f, 0x84c87814, 0x8cc70208, 0x90befffa, 0xa4506ceb, 0xbef9a3f7, 0xc67178f2]);
      var INITIAL = new Uint32Array([0x6a09e667, 0xbb67ae85, 0x3c6ef372, 0xa54ff53a, 0x510e527f, 0x9b05688c, 0x1f83d9ab, 0x5be0cd19]);
      function rotr(value, bits) {
        return (value >>> bits | value << 32 - bits) >>> 0;
      }
      function sha256Bytes(input) {
        var length = input.length;
        var paddedLength = Math.ceil((length + 9) / 64) * 64;
        var padded = new Uint8Array(paddedLength);
        padded.set(input);
        padded[length] = 0x80;
        var bitLength = length * 8;
        var view = new DataView(padded.buffer);
        view.setUint32(paddedLength - 8, Math.floor(bitLength / 0x100000000), false);
        view.setUint32(paddedLength - 4, bitLength >>> 0, false);
        var state = INITIAL.slice();
        var words = new Uint32Array(64);
        for (var offset = 0; offset < paddedLength; offset += 64) {
          for (var i = 0; i < 16; i++) {
            words[i] = view.getUint32(offset + i * 4, false);
          }
          for (var _i = 16; _i < 64; _i++) {
            var x = words[_i - 15];
            var y = words[_i - 2];
            var s0 = (rotr(x, 7) ^ rotr(x, 18) ^ x >>> 3) >>> 0;
            var s1 = (rotr(y, 17) ^ rotr(y, 19) ^ y >>> 10) >>> 0;
            words[_i] = words[_i - 16] + s0 + words[_i - 7] + s1 >>> 0;
          }
          var a = state[0];
          var b = state[1];
          var c = state[2];
          var d = state[3];
          var e = state[4];
          var f = state[5];
          var g = state[6];
          var h = state[7];
          for (var _i2 = 0; _i2 < 64; _i2++) {
            var _s = (rotr(e, 6) ^ rotr(e, 11) ^ rotr(e, 25)) >>> 0;
            var ch = (e & f ^ ~e & g) >>> 0;
            var temp1 = h + _s + ch + K[_i2] + words[_i2] >>> 0;
            var _s2 = (rotr(a, 2) ^ rotr(a, 13) ^ rotr(a, 22)) >>> 0;
            var maj = (a & b ^ a & c ^ b & c) >>> 0;
            var temp2 = _s2 + maj >>> 0;
            h = g;
            g = f;
            f = e;
            e = d + temp1 >>> 0;
            d = c;
            c = b;
            b = a;
            a = temp1 + temp2 >>> 0;
          }
          state[0] = state[0] + a >>> 0;
          state[1] = state[1] + b >>> 0;
          state[2] = state[2] + c >>> 0;
          state[3] = state[3] + d >>> 0;
          state[4] = state[4] + e >>> 0;
          state[5] = state[5] + f >>> 0;
          state[6] = state[6] + g >>> 0;
          state[7] = state[7] + h >>> 0;
        }
        var result = new Uint8Array(32);
        var out = new DataView(result.buffer);
        for (var _i3 = 0; _i3 < 8; _i3++) {
          out.setUint32(_i3 * 4, state[_i3], false);
        }
        return result;
      }
      function utf8Bytes(value) {
        if (typeof TextEncoder !== 'undefined') {
          return new TextEncoder().encode(value);
        }
        var bytes = [];
        for (var i = 0; i < value.length; i++) {
          var code = value.charCodeAt(i);
          if (code < 0x80) {
            bytes.push(code);
          } else if (code < 0x800) {
            bytes.push(0xc0 | code >> 6, 0x80 | code & 0x3f);
          } else if (code >= 0xd800 && code <= 0xdbff && i + 1 < value.length) {
            var next = value.charCodeAt(++i);
            code = 0x10000 + (code - 0xd800 << 10) + (next - 0xdc00);
            bytes.push(0xf0 | code >> 18, 0x80 | code >> 12 & 0x3f, 0x80 | code >> 6 & 0x3f, 0x80 | code & 0x3f);
          } else {
            bytes.push(0xe0 | code >> 12, 0x80 | code >> 6 & 0x3f, 0x80 | code & 0x3f);
          }
        }
        return new Uint8Array(bytes);
      }
      function concatBytes(first, second) {
        var result = new Uint8Array(first.length + second.length);
        result.set(first);
        result.set(second, first.length);
        return result;
      }
      function bytesToHex(bytes) {
        var out = '';
        for (var i = 0; i < bytes.length; i++) {
          var hex = bytes[i].toString(16);
          out += hex.length === 1 ? "0" + hex : hex;
        }
        return out;
      }

      /** HMAC-SHA256，输出小写十六进制。 */
      function hmacSha256Hex(secret, message) {
        var key = utf8Bytes(secret);
        if (key.length > 64) {
          key = sha256Bytes(key);
        }
        var ipad = new Uint8Array(64);
        var opad = new Uint8Array(64);
        for (var i = 0; i < 64; i++) {
          var value = i < key.length ? key[i] : 0;
          ipad[i] = value ^ 0x36;
          opad[i] = value ^ 0x5c;
        }
        var inner = sha256Bytes(concatBytes(ipad, utf8Bytes(message)));
        return bytesToHex(sha256Bytes(concatBytes(opad, inner)));
      }

      /** 生成 URL 安全的随机 nonce，长度 32。 */
      function randomNonce() {
        var bytes = new Uint8Array(16);
        var cryptoApi = globalThis.crypto;
        if (cryptoApi && typeof cryptoApi.getRandomValues === 'function') {
          cryptoApi.getRandomValues(bytes);
        } else {
          for (var i = 0; i < bytes.length; i++) {
            bytes[i] = Math.floor(Math.random() * 256);
          }
        }
        return bytesToHex(bytes);
      }

      /** 生成客户端请求签名。 */
      function signRequest(secret, method, pathWithQuery, accessId, timestamp, nonce) {
        var canonical = method.toUpperCase() + "\n" + pathWithQuery + "\n" + accessId + "\n" + timestamp + "\n" + nonce;
        return hmacSha256Hex(secret, canonical);
      }
      cclegacy._RF.pop();
    }
  };
});

System.register("chunks:///_virtual/HttpClient.ts", ['./rollupPluginModLoBabelHelpers.js', 'cc', './HmacSha256.ts'], function (exports) {
  var _inheritsLoose, _extends, _wrapNativeSuper, _asyncToGenerator, _regeneratorRuntime, cclegacy, randomNonce, signRequest;
  return {
    setters: [function (module) {
      _inheritsLoose = module.inheritsLoose;
      _extends = module.extends;
      _wrapNativeSuper = module.wrapNativeSuper;
      _asyncToGenerator = module.asyncToGenerator;
      _regeneratorRuntime = module.regeneratorRuntime;
    }, function (module) {
      cclegacy = module.cclegacy;
    }, function (module) {
      randomNonce = module.randomNonce;
      signRequest = module.signRequest;
    }],
    execute: function () {
      cclegacy._RF.push({}, "9dc84qBd5xAQrLtN2kljVX0", "HttpClient", undefined);
      /** 服务端业务错误，HTTP 状态通常仍是 200。 */
      var ApiError = exports('ApiError', /*#__PURE__*/function (_Error) {
        _inheritsLoose(ApiError, _Error);
        function ApiError(code, message) {
          var _this;
          _this = _Error.call(this, message) || this;
          _this.code = void 0;
          _this.name = 'ApiError';
          _this.code = code;
          return _this;
        }
        return ApiError;
      }( /*#__PURE__*/_wrapNativeSuper(Error)));

      /**
       * 登录服/游戏服统一 HTTP 客户端。
       * signed=true 时自动生成 X-Access-Id / X-Timestamp / X-Nonce / X-Sign。
       */
      var HttpClient = exports('HttpClient', /*#__PURE__*/function () {
        function HttpClient(baseUrl, authProvider, timeoutMs) {
          if (timeoutMs === void 0) {
            timeoutMs = 15000;
          }
          this.baseUrl = void 0;
          this.authProvider = void 0;
          this.defaultTimeoutMs = void 0;
          this.baseUrl = baseUrl.replace(/\/+$/, '');
          this.authProvider = authProvider;
          this.defaultTimeoutMs = timeoutMs;
        }
        var _proto = HttpClient.prototype;
        _proto.setBaseUrl = function setBaseUrl(baseUrl) {
          this.baseUrl = baseUrl.replace(/\/+$/, '');
        };
        _proto.getBaseUrl = function getBaseUrl() {
          return this.baseUrl;
        };
        _proto.get = function get(path, options) {
          if (options === void 0) {
            options = {};
          }
          return this.request('GET', path, options);
        };
        _proto.post = function post(path, body, options) {
          if (options === void 0) {
            options = {};
          }
          return this.request('POST', path, _extends({}, options, {
            body: body
          }));
        };
        _proto.put = function put(path, body, options) {
          if (options === void 0) {
            options = {};
          }
          return this.request('PUT', path, _extends({}, options, {
            body: body
          }));
        };
        _proto["delete"] = function _delete(path, options) {
          if (options === void 0) {
            options = {};
          }
          return this.request('DELETE', path, options);
        };
        _proto.request = /*#__PURE__*/function () {
          var _request = _asyncToGenerator( /*#__PURE__*/_regeneratorRuntime().mark(function _callee(method, path, options) {
            var pathWithQuery, headers, upperMethod, auth, timestamp, nonce, bodyText, responseText, envelope;
            return _regeneratorRuntime().wrap(function _callee$(_context) {
              while (1) switch (_context.prev = _context.next) {
                case 0:
                  pathWithQuery = buildPathWithQuery(path, options.params);
                  headers = _extends({
                    Accept: 'application/json'
                  }, options.headers || {});
                  upperMethod = method.toUpperCase();
                  if (!options.signed) {
                    _context.next = 13;
                    break;
                  }
                  auth = this.authProvider();
                  if (!(!auth || !auth.accessId || !auth.secret)) {
                    _context.next = 7;
                    break;
                  }
                  throw new ApiError(40100, '尚未登录或登录态缺失');
                case 7:
                  timestamp = Date.now();
                  nonce = randomNonce();
                  headers['X-Access-Id'] = auth.accessId;
                  headers['X-Timestamp'] = String(timestamp);
                  headers['X-Nonce'] = nonce;
                  headers['X-Sign'] = signRequest(auth.secret, upperMethod, pathWithQuery, auth.accessId, timestamp, nonce);
                case 13:
                  bodyText = null;
                  if (options.body !== undefined) {
                    headers['Content-Type'] = 'application/json;charset=UTF-8';
                    bodyText = JSON.stringify(options.body);
                  }
                  _context.next = 17;
                  return send(this.baseUrl + pathWithQuery, upperMethod, headers, bodyText, options.timeoutMs || this.defaultTimeoutMs);
                case 17:
                  responseText = _context.sent;
                  _context.prev = 18;
                  envelope = JSON.parse(responseText);
                  _context.next = 25;
                  break;
                case 22:
                  _context.prev = 22;
                  _context.t0 = _context["catch"](18);
                  throw new ApiError(50000, '服务器返回格式错误');
                case 25:
                  if (!(!envelope || typeof envelope.code !== 'number')) {
                    _context.next = 27;
                    break;
                  }
                  throw new ApiError(50000, '服务器返回格式错误');
                case 27:
                  if (!(envelope.code !== 0)) {
                    _context.next = 29;
                    break;
                  }
                  throw new ApiError(envelope.code, envelope.message || '请求失败');
                case 29:
                  return _context.abrupt("return", envelope.data);
                case 30:
                case "end":
                  return _context.stop();
              }
            }, _callee, this, [[18, 22]]);
          }));
          function request(_x, _x2, _x3) {
            return _request.apply(this, arguments);
          }
          return request;
        }();
        return HttpClient;
      }());
      function buildPathWithQuery(path, params) {
        var normalizedPath = path.startsWith('/') ? path : "/" + path;
        if (!params) {
          return normalizedPath;
        }
        var pairs = [];
        for (var _i = 0, _Object$keys = Object.keys(params); _i < _Object$keys.length; _i++) {
          var key = _Object$keys[_i];
          var value = params[key];
          if (value === undefined || value === null) {
            continue;
          }
          pairs.push(encodeURIComponent(key) + "=" + encodeURIComponent(String(value)));
        }
        return pairs.length === 0 ? normalizedPath : normalizedPath + "?" + pairs.join('&');
      }
      function send(url, method, headers, body, timeoutMs) {
        if (typeof XMLHttpRequest !== 'undefined') {
          return sendWithXhr(url, method, headers, body, timeoutMs);
        }
        if (typeof fetch !== 'undefined') {
          return sendWithFetch(url, method, headers, body, timeoutMs);
        }
        return Promise.reject(new ApiError(50000, '当前环境不支持 HTTP 请求'));
      }
      function sendWithXhr(url, method, headers, body, timeoutMs) {
        return new Promise(function (resolve, reject) {
          var xhr = new XMLHttpRequest();
          xhr.open(method, url, true);
          xhr.timeout = timeoutMs;
          for (var _i2 = 0, _Object$keys2 = Object.keys(headers); _i2 < _Object$keys2.length; _i2++) {
            var key = _Object$keys2[_i2];
            xhr.setRequestHeader(key, headers[key]);
          }
          xhr.onload = function () {
            if (xhr.status >= 200 && xhr.status < 300) {
              resolve(xhr.responseText || '');
            } else {
              reject(new ApiError(xhr.status || 50000, "HTTP " + xhr.status));
            }
          };
          xhr.onerror = function () {
            return reject(new ApiError(50000, '网络请求失败'));
          };
          xhr.ontimeout = function () {
            return reject(new ApiError(50000, '网络请求超时'));
          };
          xhr.send(body);
        });
      }
      function sendWithFetch(_x4, _x5, _x6, _x7, _x8) {
        return _sendWithFetch.apply(this, arguments);
      }
      function _sendWithFetch() {
        _sendWithFetch = _asyncToGenerator( /*#__PURE__*/_regeneratorRuntime().mark(function _callee2(url, method, headers, body, timeoutMs) {
          var controller, timer, response;
          return _regeneratorRuntime().wrap(function _callee2$(_context2) {
            while (1) switch (_context2.prev = _context2.next) {
              case 0:
                controller = typeof AbortController !== 'undefined' ? new AbortController() : null;
                timer = controller ? setTimeout(function () {
                  return controller.abort();
                }, timeoutMs) : null;
                _context2.prev = 2;
                _context2.next = 5;
                return fetch(url, {
                  method: method,
                  headers: headers,
                  body: body === null ? undefined : body,
                  signal: controller ? controller.signal : undefined
                });
              case 5:
                response = _context2.sent;
                if (response.ok) {
                  _context2.next = 8;
                  break;
                }
                throw new ApiError(response.status, "HTTP " + response.status);
              case 8:
                _context2.next = 10;
                return response.text();
              case 10:
                return _context2.abrupt("return", _context2.sent);
              case 13:
                _context2.prev = 13;
                _context2.t0 = _context2["catch"](2);
                if (!(_context2.t0 instanceof ApiError)) {
                  _context2.next = 17;
                  break;
                }
                throw _context2.t0;
              case 17:
                throw new ApiError(50000, '网络请求失败');
              case 18:
                _context2.prev = 18;
                if (timer !== null) {
                  clearTimeout(timer);
                }
                return _context2.finish(18);
              case 21:
              case "end":
                return _context2.stop();
            }
          }, _callee2, null, [[2, 13, 18, 21]]);
        }));
        return _sendWithFetch.apply(this, arguments);
      }
      cclegacy._RF.pop();
    }
  };
});

System.register("chunks:///_virtual/LoginScene.ts", ['./rollupPluginModLoBabelHelpers.js', 'cc', './GameClient.ts', './ClientContext.ts', './HttpClient.ts', './AnnouncementDialog.ts', './Toast.ts'], function (exports) {
  var _applyDecoratedDescriptor, _inheritsLoose, _initializerDefineProperty, _assertThisInitialized, _asyncToGenerator, _regeneratorRuntime, cclegacy, _decorator, Color, EditBox, Button, Label, Component, director, DEFAULT_BASE_URL, DEFAULT_PUSH_URL, getGameClient, getEntryContext, setServers, ApiError, AnnouncementDialog, Toast;
  return {
    setters: [function (module) {
      _applyDecoratedDescriptor = module.applyDecoratedDescriptor;
      _inheritsLoose = module.inheritsLoose;
      _initializerDefineProperty = module.initializerDefineProperty;
      _assertThisInitialized = module.assertThisInitialized;
      _asyncToGenerator = module.asyncToGenerator;
      _regeneratorRuntime = module.regeneratorRuntime;
    }, function (module) {
      cclegacy = module.cclegacy;
      _decorator = module._decorator;
      Color = module.Color;
      EditBox = module.EditBox;
      Button = module.Button;
      Label = module.Label;
      Component = module.Component;
      director = module.director;
    }, function (module) {
      DEFAULT_BASE_URL = module.DEFAULT_BASE_URL;
      DEFAULT_PUSH_URL = module.DEFAULT_PUSH_URL;
    }, function (module) {
      getGameClient = module.getGameClient;
      getEntryContext = module.getEntryContext;
      setServers = module.setServers;
    }, function (module) {
      ApiError = module.ApiError;
    }, function (module) {
      AnnouncementDialog = module.AnnouncementDialog;
    }, function (module) {
      Toast = module.Toast;
    }],
    execute: function () {
      var _dec, _dec2, _dec3, _dec4, _dec5, _dec6, _dec7, _dec8, _dec9, _dec10, _dec11, _dec12, _dec13, _class, _class2, _descriptor, _descriptor2, _descriptor3, _descriptor4, _descriptor5, _descriptor6, _descriptor7, _descriptor8, _descriptor9, _descriptor10, _descriptor11, _descriptor12;
      cclegacy._RF.push({}, "8fe0eTuYyZLJ5yyF+RG3oIQ", "LoginScene", undefined);
      var ccclass = _decorator.ccclass,
        property = _decorator.property;
      var COLOR_OK = new Color(120, 220, 160, 255);
      var COLOR_FAIL = new Color(235, 120, 120, 255);
      var COLOR_WAIT = new Color(150, 166, 190, 255);

      /**
       * 登录场景逻辑。界面节点全部在编辑器中搭建，
       * 这里只通过 @property 注入节点引用，按钮点击通过 Button clickEvents 绑定到本类的 public 方法。
       */
      var LoginScene = exports('LoginScene', (_dec = ccclass('LoginScene'), _dec2 = property({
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
        type: Toast,
        tooltip: '轻提示'
      }), _dec13 = property({
        type: AnnouncementDialog,
        tooltip: '公告弹窗'
      }), _dec(_class = (_class2 = /*#__PURE__*/function (_Component) {
        _inheritsLoose(LoginScene, _Component);
        function LoginScene() {
          var _this;
          for (var _len = arguments.length, args = new Array(_len), _key = 0; _key < _len; _key++) {
            args[_key] = arguments[_key];
          }
          _this = _Component.call.apply(_Component, [this].concat(args)) || this;
          _initializerDefineProperty(_this, "baseUrl", _descriptor, _assertThisInitialized(_this));
          _initializerDefineProperty(_this, "pushUrl", _descriptor2, _assertThisInitialized(_this));
          _initializerDefineProperty(_this, "channel", _descriptor3, _assertThisInitialized(_this));
          _initializerDefineProperty(_this, "platform", _descriptor4, _assertThisInitialized(_this));
          _initializerDefineProperty(_this, "defaultUsername", _descriptor5, _assertThisInitialized(_this));
          _initializerDefineProperty(_this, "defaultPassword", _descriptor6, _assertThisInitialized(_this));
          _initializerDefineProperty(_this, "accountInput", _descriptor7, _assertThisInitialized(_this));
          _initializerDefineProperty(_this, "passwordInput", _descriptor8, _assertThisInitialized(_this));
          _initializerDefineProperty(_this, "loginButton", _descriptor9, _assertThisInitialized(_this));
          _initializerDefineProperty(_this, "serverStatusLabel", _descriptor10, _assertThisInitialized(_this));
          _initializerDefineProperty(_this, "toast", _descriptor11, _assertThisInitialized(_this));
          _initializerDefineProperty(_this, "announcementDialog", _descriptor12, _assertThisInitialized(_this));
          _this.client = null;
          _this.busy = false;
          return _this;
        }
        var _proto = LoginScene.prototype;
        _proto.onLoad = function onLoad() {
          this.client = getGameClient();
          this.client.setBaseUrl(this.baseUrl);
          this.client.setPushUrl(this.pushUrl);
          var context = getEntryContext();
          context.channel = this.channel;
          context.platform = this.platform;
        };
        _proto.start = function start() {
          if (this.accountInput && this.defaultUsername) {
            this.accountInput.string = this.defaultUsername;
          }
          if (this.passwordInput && this.defaultPassword) {
            this.passwordInput.string = this.defaultPassword;
          }
          void this.checkServerOnce();
        }

        /** 服务器检查只在打开登录界面时执行一次，不做轮询。 */;
        _proto.checkServerOnce = /*#__PURE__*/
        function () {
          var _checkServerOnce = _asyncToGenerator( /*#__PURE__*/_regeneratorRuntime().mark(function _callee() {
            var servers;
            return _regeneratorRuntime().wrap(function _callee$(_context) {
              while (1) switch (_context.prev = _context.next) {
                case 0:
                  this.setServerStatus('正在检查服务器...', COLOR_WAIT);
                  _context.prev = 1;
                  _context.next = 4;
                  return this.client.getLoginHealth();
                case 4:
                  _context.next = 6;
                  return this.client.getServers(this.channel);
                case 6:
                  servers = _context.sent;
                  setServers(servers);
                  this.setServerStatus("\u670D\u52A1\u5668\u6B63\u5E38 \xB7 \u53EF\u7528\u533A\u670D " + servers.length + " \u4E2A", COLOR_OK);
                  _context.next = 14;
                  break;
                case 11:
                  _context.prev = 11;
                  _context.t0 = _context["catch"](1);
                  this.setServerStatus("\u670D\u52A1\u5668\u8FDE\u63A5\u5931\u8D25\uFF1A" + errorText(_context.t0), COLOR_FAIL);
                case 14:
                case "end":
                  return _context.stop();
              }
            }, _callee, this, [[1, 11]]);
          }));
          function checkServerOnce() {
            return _checkServerOnce.apply(this, arguments);
          }
          return checkServerOnce;
        }() /** Button clickEvents 入口：账号密码登录。 */;
        _proto.onClickLogin = function onClickLogin() {
          if (this.busy) {
            return;
          }
          void this.loginFlow();
        };
        _proto.loginFlow = /*#__PURE__*/function () {
          var _loginFlow = _asyncToGenerator( /*#__PURE__*/_regeneratorRuntime().mark(function _callee2() {
            var username, password, response;
            return _regeneratorRuntime().wrap(function _callee2$(_context2) {
              while (1) switch (_context2.prev = _context2.next) {
                case 0:
                  username = (this.accountInput ? this.accountInput.string : '').trim();
                  password = this.passwordInput ? this.passwordInput.string : '';
                  if (!(!username || !password)) {
                    _context2.next = 5;
                    break;
                  }
                  this.showToast('请输入账号和密码');
                  return _context2.abrupt("return");
                case 5:
                  this.busy = true;
                  this.setLoginEnabled(false);
                  this.showToast('登录中...', 1.2);
                  _context2.prev = 8;
                  _context2.next = 11;
                  return this.client.loginPassword({
                    username: username,
                    password: password
                  });
                case 11:
                  response = _context2.sent;
                  getEntryContext().nickname = response.nickname || username;
                  this.showToast('登录成功');
                  this.scheduleOnce(function () {
                    director.loadScene('Game');
                  }, 0.9);
                  _context2.next = 22;
                  break;
                case 17:
                  _context2.prev = 17;
                  _context2.t0 = _context2["catch"](8);
                  this.showToast(errorText(_context2.t0), 2.4);
                  this.setLoginEnabled(true);
                  this.busy = false;
                case 22:
                case "end":
                  return _context2.stop();
              }
            }, _callee2, this, [[8, 17]]);
          }));
          function loginFlow() {
            return _loginFlow.apply(this, arguments);
          }
          return loginFlow;
        }() /** Button clickEvents 入口：公告。 */;
        _proto.onClickAnnouncement = function onClickAnnouncement() {
          void this.openAnnouncement();
        };
        _proto.openAnnouncement = /*#__PURE__*/function () {
          var _openAnnouncement = _asyncToGenerator( /*#__PURE__*/_regeneratorRuntime().mark(function _callee3() {
            var dialog, list, text;
            return _regeneratorRuntime().wrap(function _callee3$(_context3) {
              while (1) switch (_context3.prev = _context3.next) {
                case 0:
                  dialog = this.announcementDialog;
                  if (dialog) {
                    _context3.next = 3;
                    break;
                  }
                  return _context3.abrupt("return");
                case 3:
                  dialog.open('公告加载中...');
                  _context3.prev = 4;
                  _context3.next = 7;
                  return this.client.getAnnouncements(this.channel, 10);
                case 7:
                  list = _context3.sent;
                  if (!(list.length === 0)) {
                    _context3.next = 11;
                    break;
                  }
                  dialog.open('暂无公告');
                  return _context3.abrupt("return");
                case 11:
                  text = list.map(function (item, index) {
                    return index + 1 + ". " + item.title + "\n" + item.content;
                  }).join('\n\n');
                  dialog.open(text);
                  _context3.next = 18;
                  break;
                case 15:
                  _context3.prev = 15;
                  _context3.t0 = _context3["catch"](4);
                  dialog.open("\u516C\u544A\u52A0\u8F7D\u5931\u8D25\n" + errorText(_context3.t0));
                case 18:
                case "end":
                  return _context3.stop();
              }
            }, _callee3, this, [[4, 15]]);
          }));
          function openAnnouncement() {
            return _openAnnouncement.apply(this, arguments);
          }
          return openAnnouncement;
        }() /** Button clickEvents 入口：Google 登录（暂未接入）。 */;
        _proto.onClickGoogle = function onClickGoogle() {
          this.showToast('Google 登录暂未开放');
        }

        /** Button clickEvents 入口：iOS 登录（暂未接入）。 */;
        _proto.onClickIos = function onClickIos() {
          this.showToast('iOS 登录暂未开放');
        }

        /** Button clickEvents 入口：微信登录（暂未接入）。 */;
        _proto.onClickWechat = function onClickWechat() {
          this.showToast('微信登录暂未开放');
        }

        /** Button clickEvents 入口：抖音登录（暂未接入）。 */;
        _proto.onClickDouyin = function onClickDouyin() {
          this.showToast('抖音登录暂未开放');
        };
        _proto.showToast = function showToast(message, duration) {
          if (duration === void 0) {
            duration = 1.8;
          }
          if (this.toast) {
            this.toast.show(message, duration);
          }
        };
        _proto.setLoginEnabled = function setLoginEnabled(enabled) {
          if (this.loginButton) {
            this.loginButton.interactable = enabled;
          }
        };
        _proto.setServerStatus = function setServerStatus(text, color) {
          if (!this.serverStatusLabel) {
            return;
          }
          this.serverStatusLabel.string = text;
          this.serverStatusLabel.color = color;
        };
        return LoginScene;
      }(Component), (_descriptor = _applyDecoratedDescriptor(_class2.prototype, "baseUrl", [_dec2], {
        configurable: true,
        enumerable: true,
        writable: true,
        initializer: function initializer() {
          return DEFAULT_BASE_URL;
        }
      }), _descriptor2 = _applyDecoratedDescriptor(_class2.prototype, "pushUrl", [_dec3], {
        configurable: true,
        enumerable: true,
        writable: true,
        initializer: function initializer() {
          return DEFAULT_PUSH_URL;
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
      })), _class2)) || _class));
      function errorText(error) {
        if (error instanceof ApiError) {
          return "API " + error.code + ": " + error.message;
        }
        if (error instanceof Error) {
          return error.message;
        }
        return String(error);
      }
      cclegacy._RF.pop();
    }
  };
});

System.register("chunks:///_virtual/main", ['./ClientContext.ts', './ClientProtocolDemo.ts', './GameClient.ts', './HmacSha256.ts', './HttpClient.ts', './PushSocket.ts', './Types.ts', './GameScene.ts', './LoginScene.ts', './AnnouncementDialog.ts', './Marquee.ts', './Toast.ts'], function () {
  return {
    setters: [null, null, null, null, null, null, null, null, null, null, null, null],
    execute: function () {}
  };
});

System.register("chunks:///_virtual/Marquee.ts", ['./rollupPluginModLoBabelHelpers.js', 'cc'], function (exports) {
  var _applyDecoratedDescriptor, _inheritsLoose, _initializerDefineProperty, _assertThisInitialized, cclegacy, _decorator, Node, UITransform, Label, HorizontalTextAlignment, Component;
  return {
    setters: [function (module) {
      _applyDecoratedDescriptor = module.applyDecoratedDescriptor;
      _inheritsLoose = module.inheritsLoose;
      _initializerDefineProperty = module.initializerDefineProperty;
      _assertThisInitialized = module.assertThisInitialized;
    }, function (module) {
      cclegacy = module.cclegacy;
      _decorator = module._decorator;
      Node = module.Node;
      UITransform = module.UITransform;
      Label = module.Label;
      HorizontalTextAlignment = module.HorizontalTextAlignment;
      Component = module.Component;
    }],
    execute: function () {
      var _dec, _dec2, _dec3, _dec4, _dec5, _class, _class2, _descriptor, _descriptor2, _descriptor3, _descriptor4;
      cclegacy._RF.push({}, "17f7eeF0LlPMYbCzNpFslrE", "Marquee", undefined);
      var ccclass = _decorator.ccclass,
        property = _decorator.property;

      /**
       * 跑马灯：文字从右向左滚动，用于展示推送消息。
       * 条形节点自身作为裁剪区域（编辑器里添加 Mask/GRAPHICS_RECT），
       * labelNode 为被裁剪的滚动文本节点。
       */
      var Marquee = exports('Marquee', (_dec = ccclass('Marquee'), _dec2 = property({
        type: Node,
        tooltip: '滚动文本节点'
      }), _dec3 = property({
        tooltip: '滚动速度（像素/秒）'
      }), _dec4 = property({
        tooltip: '循环间隔（像素）'
      }), _dec5 = property({
        tooltip: '最多缓存的推送条数'
      }), _dec(_class = (_class2 = /*#__PURE__*/function (_Component) {
        _inheritsLoose(Marquee, _Component);
        function Marquee() {
          var _this;
          for (var _len = arguments.length, args = new Array(_len), _key = 0; _key < _len; _key++) {
            args[_key] = arguments[_key];
          }
          _this = _Component.call.apply(_Component, [this].concat(args)) || this;
          _initializerDefineProperty(_this, "labelNode", _descriptor, _assertThisInitialized(_this));
          _initializerDefineProperty(_this, "speed", _descriptor2, _assertThisInitialized(_this));
          _initializerDefineProperty(_this, "gap", _descriptor3, _assertThisInitialized(_this));
          _initializerDefineProperty(_this, "maxQueue", _descriptor4, _assertThisInitialized(_this));
          _this.queue = [];
          _this.current = '';
          _this.contentWidth = 0;
          _this.halfWidth = 0;
          _this.label = null;
          _this.labelTransform = null;
          return _this;
        }
        var _proto = Marquee.prototype;
        _proto.onLoad = function onLoad() {
          var barTransform = this.getComponent(UITransform);
          this.halfWidth = barTransform ? barTransform.width / 2 : 0;
          if (this.labelNode) {
            this.label = this.labelNode.getComponent(Label);
            this.labelTransform = this.labelNode.getComponent(UITransform);
            if (this.label) {
              this.label.overflow = Label.Overflow.NONE;
              this.label.horizontalAlign = HorizontalTextAlignment.LEFT;
            }
            if (this.labelTransform) {
              this.labelTransform.anchorX = 0;
            }
          }
          if (!this.current) {
            this.setMessage('欢迎来到游戏世界，祝您游戏愉快！');
          }
        };
        _proto.setMessage = function setMessage(text) {
          this.current = text;
          if (!this.label || !this.labelNode || !this.labelTransform) {
            return;
          }
          this.label.string = text;
          this.contentWidth = this.estimateWidth(text);
          this.labelTransform.setContentSize(this.contentWidth, this.labelTransform.height);
          this.labelNode.setPosition(this.halfWidth, 0, 0);
        };
        _proto.push = function push(text) {
          if (!text) {
            return;
          }
          if (!this.current) {
            this.setMessage(text);
            return;
          }
          this.queue.push(text);
          while (this.queue.length > this.maxQueue) {
            this.queue.shift();
          }
        };
        _proto.update = function update(dt) {
          if (!this.labelNode || !this.current) {
            return;
          }
          var position = this.labelNode.position;
          var x = position.x - this.speed * dt;
          this.labelNode.setPosition(x, position.y, position.z);
          if (x < -(this.halfWidth + this.contentWidth + this.gap)) {
            if (this.queue.length > 0) {
              this.setMessage(this.queue.shift());
            } else {
              this.setMessage(this.current);
            }
          }
        }

        /** 中英文混排的近似宽度，仅用于计算滚动行程。 */;
        _proto.estimateWidth = function estimateWidth(text) {
          var size = this.label ? this.label.fontSize : 24;
          var width = 0;
          for (var i = 0; i < text.length; i++) {
            width += text.charCodeAt(i) > 255 ? size : size * 0.55;
          }
          return Math.max(width, size * 4);
        };
        return Marquee;
      }(Component), (_descriptor = _applyDecoratedDescriptor(_class2.prototype, "labelNode", [_dec2], {
        configurable: true,
        enumerable: true,
        writable: true,
        initializer: function initializer() {
          return null;
        }
      }), _descriptor2 = _applyDecoratedDescriptor(_class2.prototype, "speed", [_dec3], {
        configurable: true,
        enumerable: true,
        writable: true,
        initializer: function initializer() {
          return 60;
        }
      }), _descriptor3 = _applyDecoratedDescriptor(_class2.prototype, "gap", [_dec4], {
        configurable: true,
        enumerable: true,
        writable: true,
        initializer: function initializer() {
          return 60;
        }
      }), _descriptor4 = _applyDecoratedDescriptor(_class2.prototype, "maxQueue", [_dec5], {
        configurable: true,
        enumerable: true,
        writable: true,
        initializer: function initializer() {
          return 10;
        }
      })), _class2)) || _class));
      cclegacy._RF.pop();
    }
  };
});

System.register("chunks:///_virtual/PushSocket.ts", ['cc'], function (exports) {
  var cclegacy;
  return {
    setters: [function (module) {
      cclegacy = module.cclegacy;
    }],
    execute: function () {
      cclegacy._RF.push({}, "36496NhlA9JfKDjjCoOW2th", "PushSocket", undefined);
      /**
       * 推送服 WebSocket 客户端。
       * 地址示例：ws://game.my-test.com/ws?token=角色登录 pushToken
       */
      var PushSocket = exports('PushSocket', /*#__PURE__*/function () {
        function PushSocket(baseUrl, token) {
          this.baseUrl = void 0;
          this.token = void 0;
          this.ws = null;
          this.heartbeatTimer = null;
          this.reconnectTimer = null;
          this.reconnectAttempts = 0;
          this.manuallyClosed = false;
          this.pushHandler = null;
          this.stateHandler = null;
          this.baseUrl = baseUrl;
          this.token = token;
        }
        var _proto = PushSocket.prototype;
        _proto.onPush = function onPush(handler) {
          this.pushHandler = handler;
          return this;
        };
        _proto.onState = function onState(handler) {
          this.stateHandler = handler;
          return this;
        };
        _proto.connect = function connect() {
          this.manuallyClosed = false;
          this.open();
        };
        _proto.updateToken = function updateToken(token) {
          this.token = token;
        };
        _proto.close = function close() {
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
        };
        _proto.send = function send(text) {
          if (this.ws && this.ws.readyState === 1) {
            this.ws.send(text);
            return true;
          }
          return false;
        };
        _proto.open = function open() {
          var _this = this;
          this.clearReconnectTimer();
          this.emitState('disconnected');
          var WebSocketCtor = globalThis.WebSocket;
          if (!WebSocketCtor) {
            this.emitState('error');
            return;
          }
          var url = this.buildUrl();
          try {
            var ws = new WebSocketCtor(url);
            this.ws = ws;
            ws.onopen = function () {
              _this.emitState('connected');
              _this.startHeartbeat();
            };
            ws.onmessage = function (event) {
              return _this.handleMessage(event.data);
            };
            ws.onerror = function () {
              return _this.emitState('error');
            };
            ws.onclose = function (event) {
              return _this.handleClose(event.code);
            };
          } catch (e) {
            this.emitState('error');
            this.scheduleReconnect();
          }
        };
        _proto.buildUrl = function buildUrl() {
          if (/[?&]token=/.test(this.baseUrl)) {
            return this.baseUrl;
          }
          var separator = this.baseUrl.includes('?') ? '&' : '?';
          return "" + this.baseUrl + separator + "token=" + encodeURIComponent(this.token);
        };
        _proto.handleMessage = function handleMessage(raw) {
          if (typeof raw !== 'string') {
            return;
          }
          var frame;
          try {
            frame = JSON.parse(raw);
          } catch (e) {
            return;
          }
          if (!frame || !frame.cmd) {
            return;
          }
          if (frame.cmd === 'push' && frame.data && this.pushHandler) {
            this.pushHandler(frame.data);
          }
          if (frame.cmd === 'connected') {
            this.reconnectAttempts = 0;
            this.emitState('connected');
          }
        };
        _proto.startHeartbeat = function startHeartbeat() {
          var _this2 = this;
          this.stopHeartbeat();
          this.heartbeatTimer = setInterval(function () {
            _this2.send('ping');
          }, 30000);
        };
        _proto.stopHeartbeat = function stopHeartbeat() {
          if (this.heartbeatTimer !== null) {
            clearInterval(this.heartbeatTimer);
            this.heartbeatTimer = null;
          }
        };
        _proto.handleClose = function handleClose(code) {
          this.stopHeartbeat();
          this.ws = null;
          this.emitState('disconnected');
          // 4001 是推送 token 无效，重连没有意义；需要角色重新登录拿新 token。
          if (this.manuallyClosed || code === 4001) {
            return;
          }
          this.scheduleReconnect();
        };
        _proto.scheduleReconnect = function scheduleReconnect() {
          var _this3 = this;
          this.clearReconnectTimer();
          this.reconnectAttempts++;
          if (this.reconnectAttempts > 10) {
            this.emitState('error');
            return;
          }
          var delay = Math.min(10000, 1000 * this.reconnectAttempts);
          this.reconnectTimer = setTimeout(function () {
            return _this3.open();
          }, delay);
        };
        _proto.clearTimers = function clearTimers() {
          this.stopHeartbeat();
          this.clearReconnectTimer();
        };
        _proto.clearReconnectTimer = function clearReconnectTimer() {
          if (this.reconnectTimer !== null) {
            clearTimeout(this.reconnectTimer);
            this.reconnectTimer = null;
          }
        };
        _proto.emitState = function emitState(state) {
          if (this.stateHandler) {
            this.stateHandler(state);
          }
        };
        return PushSocket;
      }());
      cclegacy._RF.pop();
    }
  };
});

System.register("chunks:///_virtual/Toast.ts", ['./rollupPluginModLoBabelHelpers.js', 'cc'], function (exports) {
  var _applyDecoratedDescriptor, _inheritsLoose, _initializerDefineProperty, _assertThisInitialized, cclegacy, _decorator, Node, Label, Component;
  return {
    setters: [function (module) {
      _applyDecoratedDescriptor = module.applyDecoratedDescriptor;
      _inheritsLoose = module.inheritsLoose;
      _initializerDefineProperty = module.initializerDefineProperty;
      _assertThisInitialized = module.assertThisInitialized;
    }, function (module) {
      cclegacy = module.cclegacy;
      _decorator = module._decorator;
      Node = module.Node;
      Label = module.Label;
      Component = module.Component;
    }],
    execute: function () {
      var _dec, _dec2, _dec3, _class, _class2, _descriptor, _descriptor2;
      cclegacy._RF.push({}, "06faej2+y5EcJ9UFNEmkDxf", "Toast", undefined);
      var ccclass = _decorator.ccclass,
        property = _decorator.property;

      /**
       * 轻提示。节点常驻，内部 content 显隐；
       * 避免整个节点 inactive 导致组件调度器停止、隐藏计时不触发。
       */
      var Toast = exports('Toast', (_dec = ccclass('Toast'), _dec2 = property({
        type: Node,
        tooltip: '提示内容节点（默认隐藏）'
      }), _dec3 = property({
        type: Label,
        tooltip: '提示文本'
      }), _dec(_class = (_class2 = /*#__PURE__*/function (_Component) {
        _inheritsLoose(Toast, _Component);
        function Toast() {
          var _this;
          for (var _len = arguments.length, args = new Array(_len), _key = 0; _key < _len; _key++) {
            args[_key] = arguments[_key];
          }
          _this = _Component.call.apply(_Component, [this].concat(args)) || this;
          _initializerDefineProperty(_this, "content", _descriptor, _assertThisInitialized(_this));
          _initializerDefineProperty(_this, "label", _descriptor2, _assertThisInitialized(_this));
          _this.hideContent = function () {
            if (_this.content) {
              _this.content.active = false;
            }
          };
          return _this;
        }
        var _proto = Toast.prototype;
        _proto.show = function show(message, duration) {
          if (duration === void 0) {
            duration = 1.8;
          }
          if (!this.content) {
            return;
          }
          if (this.label) {
            this.label.string = message;
          }
          this.content.active = true;
          this.unschedule(this.hideContent);
          this.scheduleOnce(this.hideContent, duration);
        };
        _proto.hide = function hide() {
          this.unschedule(this.hideContent);
          this.hideContent();
        };
        return Toast;
      }(Component), (_descriptor = _applyDecoratedDescriptor(_class2.prototype, "content", [_dec2], {
        configurable: true,
        enumerable: true,
        writable: true,
        initializer: function initializer() {
          return null;
        }
      }), _descriptor2 = _applyDecoratedDescriptor(_class2.prototype, "label", [_dec3], {
        configurable: true,
        enumerable: true,
        writable: true,
        initializer: function initializer() {
          return null;
        }
      })), _class2)) || _class));
      cclegacy._RF.pop();
    }
  };
});

System.register("chunks:///_virtual/Types.ts", ['cc'], function () {
  var cclegacy;
  return {
    setters: [function (module) {
      cclegacy = module.cclegacy;
    }],
    execute: function () {
      cclegacy._RF.push({}, "f67dfQ2zpFLK5/XDRfJT2JO", "Types", undefined);
      /**
       * 服务端协议模型。字段名保持与 Java DTO 的 Jackson 输出一致。
       */
      cclegacy._RF.pop();
    }
  };
});

(function(r) {
  r('virtual:///prerequisite-imports/main', 'chunks:///_virtual/main'); 
})(function(mid, cid) {
    System.register(mid, [cid], function (_export, _context) {
    return {
        setters: [function(_m) {
            var _exportObj = {};

            for (var _key in _m) {
              if (_key !== "default" && _key !== "__esModule") _exportObj[_key] = _m[_key];
            }
      
            _export(_exportObj);
        }],
        execute: function () { }
    };
    });
});
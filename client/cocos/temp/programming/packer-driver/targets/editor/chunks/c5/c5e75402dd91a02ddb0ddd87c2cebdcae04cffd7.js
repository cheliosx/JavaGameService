System.register(["__unresolved_0", "cc", "__unresolved_1"], function (_export, _context) {
  "use strict";

  var _reporterNs, _cclegacy, __checkObsolete__, __checkObsoleteInNamespace__, sys, GameClient, _crd, context, sharedClient, ACCOUNT_KEY, MAX_ACCOUNTS;

  /** 登录场景与游戏场景共用一个 GameClient，登录态、推送连接保持连续。 */
  function getGameClient() {
    if (!sharedClient) {
      sharedClient = new (_crd && GameClient === void 0 ? (_reportPossibleCrUseOfGameClient({
        error: Error()
      }), GameClient) : GameClient)();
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
    const list = context.servers;

    if (list.length === 0) {
      return 0;
    }

    const recommended = list.find(item => item.recommended);
    return (recommended || list[0]).id;
  }

  /** 历史登录账号（只记录账号，不保存密码），最新的排在最前。 */
  function loadAccountHistory() {
    try {
      const raw = sys.localStorage.getItem(ACCOUNT_KEY);

      if (!raw) {
        return [];
      }

      const parsed = JSON.parse(raw);

      if (!Array.isArray(parsed)) {
        return [];
      }

      return parsed.filter(item => typeof item === 'string' && item.length > 0).slice(0, MAX_ACCOUNTS);
    } catch (e) {
      return [];
    }
  }
  /** 登录/注册成功后记录账号。 */


  function rememberAccount(username) {
    if (!username) {
      return;
    }

    const list = loadAccountHistory().filter(item => item !== username);
    list.unshift(username);

    try {
      sys.localStorage.setItem(ACCOUNT_KEY, JSON.stringify(list.slice(0, MAX_ACCOUNTS)));
    } catch (e) {// 本地存储不可用时只保留内存态。
    }
  }

  function _reportPossibleCrUseOfGameClient(extras) {
    _reporterNs.report("GameClient", "./GameClient", _context.meta, extras);
  }

  function _reportPossibleCrUseOfServerInfo(extras) {
    _reporterNs.report("ServerInfo", "./Types", _context.meta, extras);
  }

  _export({
    getGameClient: getGameClient,
    getEntryContext: getEntryContext,
    setServers: setServers,
    pickServerId: pickServerId,
    loadAccountHistory: loadAccountHistory,
    rememberAccount: rememberAccount
  });

  return {
    setters: [function (_unresolved_) {
      _reporterNs = _unresolved_;
    }, function (_cc) {
      _cclegacy = _cc.cclegacy;
      __checkObsolete__ = _cc.__checkObsolete__;
      __checkObsoleteInNamespace__ = _cc.__checkObsoleteInNamespace__;
      sys = _cc.sys;
    }, function (_unresolved_2) {
      GameClient = _unresolved_2.GameClient;
    }],
    execute: function () {
      _crd = true;

      _cclegacy._RF.push({}, "05cb1d2w5BD7JKzA7Cni749", "ClientContext", undefined);

      __checkObsolete__(['sys']);

      /** 跨场景共享的登录入口上下文。 */
      context = {
        channel: 'password',
        platform: 'web',
        nickname: '',
        roleName: 'Cocos玩家',
        servers: []
      };
      sharedClient = null;
      ACCOUNT_KEY = 'chelios.client.accounts';
      MAX_ACCOUNTS = 4;

      _cclegacy._RF.pop();

      _crd = false;
    }
  };
});
//# sourceMappingURL=c5e75402dd91a02ddb0ddd87c2cebdcae04cffd7.js.map
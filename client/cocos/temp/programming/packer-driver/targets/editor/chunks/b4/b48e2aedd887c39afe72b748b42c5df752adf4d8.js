System.register(["__unresolved_0", "cc"], function (_export, _context) {
  "use strict";

  var _reporterNs, _cclegacy, PushSocket, _crd;

  function _reportPossibleCrUseOfPushMessage(extras) {
    _reporterNs.report("PushMessage", "./Types", _context.meta, extras);
  }

  _export("PushSocket", void 0);

  return {
    setters: [function (_unresolved_) {
      _reporterNs = _unresolved_;
    }, function (_cc) {
      _cclegacy = _cc.cclegacy;
    }],
    execute: function () {
      _crd = true;

      _cclegacy._RF.push({}, "36496NhlA9JfKDjjCoOW2th", "PushSocket", undefined);

      /**
       * 推送服 WebSocket 客户端。
       * 地址示例：ws://game.my-test.com/ws?token=角色登录 pushToken
       */
      _export("PushSocket", PushSocket = class PushSocket {
        constructor(baseUrl, token) {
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

        onPush(handler) {
          this.pushHandler = handler;
          return this;
        }

        onState(handler) {
          this.stateHandler = handler;
          return this;
        }

        connect() {
          this.manuallyClosed = false;
          this.open();
        }

        updateToken(token) {
          this.token = token;
        }

        close() {
          this.manuallyClosed = true;
          this.clearTimers();

          if (this.ws) {
            try {
              this.ws.close();
            } catch (e) {// ignore
            }

            this.ws = null;
          }

          this.emitState('disconnected');
        }

        send(text) {
          if (this.ws && this.ws.readyState === 1) {
            this.ws.send(text);
            return true;
          }

          return false;
        }

        open() {
          this.clearReconnectTimer();
          this.emitState('disconnected');
          const WebSocketCtor = globalThis.WebSocket;

          if (!WebSocketCtor) {
            this.emitState('error');
            return;
          }

          const url = this.buildUrl();

          try {
            const ws = new WebSocketCtor(url);
            this.ws = ws;

            ws.onopen = () => {
              this.emitState('connected');
              this.startHeartbeat();
            };

            ws.onmessage = event => this.handleMessage(event.data);

            ws.onerror = () => this.emitState('error');

            ws.onclose = event => this.handleClose(event.code);
          } catch (e) {
            this.emitState('error');
            this.scheduleReconnect();
          }
        }

        buildUrl() {
          if (/[?&]token=/.test(this.baseUrl)) {
            return this.baseUrl;
          }

          const separator = this.baseUrl.includes('?') ? '&' : '?';
          return `${this.baseUrl}${separator}token=${encodeURIComponent(this.token)}`;
        }

        handleMessage(raw) {
          if (typeof raw !== 'string') {
            return;
          }

          let frame;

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
        }

        startHeartbeat() {
          this.stopHeartbeat();
          this.heartbeatTimer = setInterval(() => {
            this.send('ping');
          }, 30000);
        }

        stopHeartbeat() {
          if (this.heartbeatTimer !== null) {
            clearInterval(this.heartbeatTimer);
            this.heartbeatTimer = null;
          }
        }

        handleClose(code) {
          this.stopHeartbeat();
          this.ws = null;
          this.emitState('disconnected'); // 4001 是推送 token 无效，重连没有意义；需要角色重新登录拿新 token。

          if (this.manuallyClosed || code === 4001) {
            return;
          }

          this.scheduleReconnect();
        }

        scheduleReconnect() {
          this.clearReconnectTimer();
          this.reconnectAttempts++;

          if (this.reconnectAttempts > 10) {
            this.emitState('error');
            return;
          }

          const delay = Math.min(10000, 1000 * this.reconnectAttempts);
          this.reconnectTimer = setTimeout(() => this.open(), delay);
        }

        clearTimers() {
          this.stopHeartbeat();
          this.clearReconnectTimer();
        }

        clearReconnectTimer() {
          if (this.reconnectTimer !== null) {
            clearTimeout(this.reconnectTimer);
            this.reconnectTimer = null;
          }
        }

        emitState(state) {
          if (this.stateHandler) {
            this.stateHandler(state);
          }
        }

      });

      _cclegacy._RF.pop();

      _crd = false;
    }
  };
});
//# sourceMappingURL=b48e2aedd887c39afe72b748b42c5df752adf4d8.js.map
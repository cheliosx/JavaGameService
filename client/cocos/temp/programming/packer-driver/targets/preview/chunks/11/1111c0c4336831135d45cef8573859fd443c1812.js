System.register(["__unresolved_0", "cc", "__unresolved_1"], function (_export, _context) {
  "use strict";

  var _reporterNs, _cclegacy, randomNonce, signRequest, ApiError, HttpClient, _crd;

  function asyncGeneratorStep(gen, resolve, reject, _next, _throw, key, arg) { try { var info = gen[key](arg); var value = info.value; } catch (error) { reject(error); return; } if (info.done) { resolve(value); } else { Promise.resolve(value).then(_next, _throw); } }

  function _asyncToGenerator(fn) { return function () { var self = this, args = arguments; return new Promise(function (resolve, reject) { var gen = fn.apply(self, args); function _next(value) { asyncGeneratorStep(gen, resolve, reject, _next, _throw, "next", value); } function _throw(err) { asyncGeneratorStep(gen, resolve, reject, _next, _throw, "throw", err); } _next(undefined); }); }; }

  function _extends() { _extends = Object.assign ? Object.assign.bind() : function (target) { for (var i = 1; i < arguments.length; i++) { var source = arguments[i]; for (var key in source) { if (Object.prototype.hasOwnProperty.call(source, key)) { target[key] = source[key]; } } } return target; }; return _extends.apply(this, arguments); }

  function buildPathWithQuery(path, params) {
    var normalizedPath = path.startsWith('/') ? path : "/" + path;

    if (!params) {
      return normalizedPath;
    }

    var pairs = [];

    for (var key of Object.keys(params)) {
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
    return new Promise((resolve, reject) => {
      var xhr = new XMLHttpRequest();
      xhr.open(method, url, true);
      xhr.timeout = timeoutMs;

      for (var key of Object.keys(headers)) {
        xhr.setRequestHeader(key, headers[key]);
      }

      xhr.onload = () => {
        if (xhr.status >= 200 && xhr.status < 300) {
          resolve(xhr.responseText || '');
        } else {
          reject(new ApiError(xhr.status || 50000, "HTTP " + xhr.status));
        }
      };

      xhr.onerror = () => reject(new ApiError(50000, '网络请求失败'));

      xhr.ontimeout = () => reject(new ApiError(50000, '网络请求超时'));

      xhr.send(body);
    });
  }

  function sendWithFetch(_x, _x2, _x3, _x4, _x5) {
    return _sendWithFetch.apply(this, arguments);
  }

  function _sendWithFetch() {
    _sendWithFetch = _asyncToGenerator(function* (url, method, headers, body, timeoutMs) {
      var controller = typeof AbortController !== 'undefined' ? new AbortController() : null;
      var timer = controller ? setTimeout(() => controller.abort(), timeoutMs) : null;

      try {
        var response = yield fetch(url, {
          method,
          headers,
          body: body === null ? undefined : body,
          signal: controller ? controller.signal : undefined
        });

        if (!response.ok) {
          throw new ApiError(response.status, "HTTP " + response.status);
        }

        return yield response.text();
      } catch (e) {
        if (e instanceof ApiError) {
          throw e;
        }

        throw new ApiError(50000, '网络请求失败');
      } finally {
        if (timer !== null) {
          clearTimeout(timer);
        }
      }
    });
    return _sendWithFetch.apply(this, arguments);
  }

  function _reportPossibleCrUseOfApiEnvelope(extras) {
    _reporterNs.report("ApiEnvelope", "./Types", _context.meta, extras);
  }

  function _reportPossibleCrUseOfrandomNonce(extras) {
    _reporterNs.report("randomNonce", "./HmacSha256", _context.meta, extras);
  }

  function _reportPossibleCrUseOfsignRequest(extras) {
    _reporterNs.report("signRequest", "./HmacSha256", _context.meta, extras);
  }

  _export({
    ApiError: void 0,
    HttpClient: void 0
  });

  return {
    setters: [function (_unresolved_) {
      _reporterNs = _unresolved_;
    }, function (_cc) {
      _cclegacy = _cc.cclegacy;
    }, function (_unresolved_2) {
      randomNonce = _unresolved_2.randomNonce;
      signRequest = _unresolved_2.signRequest;
    }],
    execute: function () {
      _crd = true;

      _cclegacy._RF.push({}, "9dc84qBd5xAQrLtN2kljVX0", "HttpClient", undefined);

      /** 服务端业务错误，HTTP 状态通常仍是 200。 */
      _export("ApiError", ApiError = class ApiError extends Error {
        constructor(code, message) {
          super(message);
          this.code = void 0;
          this.name = 'ApiError';
          this.code = code;
        }

      });
      /**
       * 登录服/游戏服统一 HTTP 客户端。
       * signed=true 时自动生成 X-Access-Id / X-Timestamp / X-Nonce / X-Sign。
       */


      _export("HttpClient", HttpClient = class HttpClient {
        constructor(baseUrl, authProvider, timeoutMs) {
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

        setBaseUrl(baseUrl) {
          this.baseUrl = baseUrl.replace(/\/+$/, '');
        }

        getBaseUrl() {
          return this.baseUrl;
        }

        get(path, options) {
          if (options === void 0) {
            options = {};
          }

          return this.request('GET', path, options);
        }

        post(path, body, options) {
          if (options === void 0) {
            options = {};
          }

          return this.request('POST', path, _extends({}, options, {
            body
          }));
        }

        put(path, body, options) {
          if (options === void 0) {
            options = {};
          }

          return this.request('PUT', path, _extends({}, options, {
            body
          }));
        }

        delete(path, options) {
          if (options === void 0) {
            options = {};
          }

          return this.request('DELETE', path, options);
        }

        request(method, path, options) {
          var _this = this;

          return _asyncToGenerator(function* () {
            var pathWithQuery = buildPathWithQuery(path, options.params);

            var headers = _extends({
              Accept: 'application/json'
            }, options.headers || {});

            var upperMethod = method.toUpperCase();

            if (options.signed) {
              var auth = _this.authProvider();

              if (!auth || !auth.accessId || !auth.secret) {
                throw new ApiError(40100, '尚未登录或登录态缺失');
              }

              var timestamp = Date.now();
              var nonce = (_crd && randomNonce === void 0 ? (_reportPossibleCrUseOfrandomNonce({
                error: Error()
              }), randomNonce) : randomNonce)();
              headers['X-Access-Id'] = auth.accessId;
              headers['X-Timestamp'] = String(timestamp);
              headers['X-Nonce'] = nonce;
              headers['X-Sign'] = (_crd && signRequest === void 0 ? (_reportPossibleCrUseOfsignRequest({
                error: Error()
              }), signRequest) : signRequest)(auth.secret, upperMethod, pathWithQuery, auth.accessId, timestamp, nonce);
            }

            var bodyText = null;

            if (options.body !== undefined) {
              headers['Content-Type'] = 'application/json;charset=UTF-8';
              bodyText = JSON.stringify(options.body);
            }

            var responseText = yield send(_this.baseUrl + pathWithQuery, upperMethod, headers, bodyText, options.timeoutMs || _this.defaultTimeoutMs);
            var envelope;

            try {
              envelope = JSON.parse(responseText);
            } catch (e) {
              throw new ApiError(50000, '服务器返回格式错误');
            }

            if (!envelope || typeof envelope.code !== 'number') {
              throw new ApiError(50000, '服务器返回格式错误');
            }

            if (envelope.code !== 0) {
              throw new ApiError(envelope.code, envelope.message || '请求失败');
            }

            return envelope.data;
          })();
        }

      });

      _cclegacy._RF.pop();

      _crd = false;
    }
  };
});
//# sourceMappingURL=1111c0c4336831135d45cef8573859fd443c1812.js.map
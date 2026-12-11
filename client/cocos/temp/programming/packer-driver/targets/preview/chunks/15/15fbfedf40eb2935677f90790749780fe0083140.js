System.register(["cc"], function (_export, _context) {
  "use strict";

  var _cclegacy, __checkObsolete__, __checkObsoleteInNamespace__, _decorator, Component, EditBox, Label, _dec, _dec2, _dec3, _dec4, _dec5, _class, _class2, _descriptor, _descriptor2, _descriptor3, _descriptor4, _crd, ccclass, property, RegisterDialog;

  function _initializerDefineProperty(target, property, descriptor, context) { if (!descriptor) return; Object.defineProperty(target, property, { enumerable: descriptor.enumerable, configurable: descriptor.configurable, writable: descriptor.writable, value: descriptor.initializer ? descriptor.initializer.call(context) : void 0 }); }

  function _applyDecoratedDescriptor(target, property, decorators, descriptor, context) { var desc = {}; Object.keys(descriptor).forEach(function (key) { desc[key] = descriptor[key]; }); desc.enumerable = !!desc.enumerable; desc.configurable = !!desc.configurable; if ('value' in desc || desc.initializer) { desc.writable = true; } desc = decorators.slice().reverse().reduce(function (desc, decorator) { return decorator(target, property, desc) || desc; }, desc); if (context && desc.initializer !== void 0) { desc.value = desc.initializer ? desc.initializer.call(context) : void 0; desc.initializer = undefined; } if (desc.initializer === void 0) { Object.defineProperty(target, property, desc); desc = null; } return desc; }

  function _initializerWarningHelper(descriptor, context) { throw new Error('Decorating class property failed. Please ensure that ' + 'transform-class-properties is enabled and runs after the decorators transform.'); }

  return {
    setters: [function (_cc) {
      _cclegacy = _cc.cclegacy;
      __checkObsolete__ = _cc.__checkObsolete__;
      __checkObsoleteInNamespace__ = _cc.__checkObsoleteInNamespace__;
      _decorator = _cc._decorator;
      Component = _cc.Component;
      EditBox = _cc.EditBox;
      Label = _cc.Label;
    }],
    execute: function () {
      _crd = true;

      _cclegacy._RF.push({}, "0042f8Z17pDLJmsRzuemAVF", "RegisterDialog", undefined);

      __checkObsolete__(['_decorator', 'Component', 'EditBox', 'Label']);

      ({
        ccclass,
        property
      } = _decorator);
      /**
       * 注册弹窗：账号 + 密码 + 确认密码。
       * 校验通过后回调 onSubmit，由登录场景调用注册接口。
       */

      _export("RegisterDialog", RegisterDialog = (_dec = ccclass('RegisterDialog'), _dec2 = property({
        type: EditBox,
        tooltip: '注册账号输入框'
      }), _dec3 = property({
        type: EditBox,
        tooltip: '注册密码输入框'
      }), _dec4 = property({
        type: EditBox,
        tooltip: '确认密码输入框'
      }), _dec5 = property({
        type: Label,
        tooltip: '校验错误提示'
      }), _dec(_class = (_class2 = class RegisterDialog extends Component {
        constructor() {
          super(...arguments);

          _initializerDefineProperty(this, "usernameInput", _descriptor, this);

          _initializerDefineProperty(this, "passwordInput", _descriptor2, this);

          _initializerDefineProperty(this, "confirmInput", _descriptor3, this);

          _initializerDefineProperty(this, "errorLabel", _descriptor4, this);

          this.onSubmit = null;
        }

        open() {
          if (this.usernameInput) {
            this.usernameInput.string = '';
          }

          if (this.passwordInput) {
            this.passwordInput.string = '';
          }

          if (this.confirmInput) {
            this.confirmInput.string = '';
          }

          this.setError('');
          this.node.active = true;
        }

        close() {
          this.node.active = false;
        }
        /** Button clickEvents 入口：提交注册。 */


        onClickSubmit() {
          var username = (this.usernameInput ? this.usernameInput.string : '').trim();
          var password = this.passwordInput ? this.passwordInput.string : '';
          var confirm = this.confirmInput ? this.confirmInput.string : '';

          if (!username || !password) {
            this.setError('请输入账号和密码');
            return;
          }

          if (password.length < 6) {
            this.setError('密码至少 6 位');
            return;
          }

          if (password !== confirm) {
            this.setError('两次输入的密码不一致');
            return;
          }

          this.close();

          if (this.onSubmit) {
            this.onSubmit(username, password);
          }
        }
        /** Button clickEvents 入口：关闭弹窗。 */


        onClickCancel() {
          this.close();
        }

        setError(text) {
          if (this.errorLabel) {
            this.errorLabel.string = text;
          }
        }

      }, (_descriptor = _applyDecoratedDescriptor(_class2.prototype, "usernameInput", [_dec2], {
        configurable: true,
        enumerable: true,
        writable: true,
        initializer: function initializer() {
          return null;
        }
      }), _descriptor2 = _applyDecoratedDescriptor(_class2.prototype, "passwordInput", [_dec3], {
        configurable: true,
        enumerable: true,
        writable: true,
        initializer: function initializer() {
          return null;
        }
      }), _descriptor3 = _applyDecoratedDescriptor(_class2.prototype, "confirmInput", [_dec4], {
        configurable: true,
        enumerable: true,
        writable: true,
        initializer: function initializer() {
          return null;
        }
      }), _descriptor4 = _applyDecoratedDescriptor(_class2.prototype, "errorLabel", [_dec5], {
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
//# sourceMappingURL=15fbfedf40eb2935677f90790749780fe0083140.js.map
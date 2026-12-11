System.register(["cc"], function (_export, _context) {
  "use strict";

  var _cclegacy, __checkObsolete__, __checkObsoleteInNamespace__, _decorator, Component, Label, Node, UITransform, _dec, _dec2, _dec3, _dec4, _class, _class2, _descriptor, _descriptor2, _descriptor3, _crd, ccclass, property, AccountDropdown;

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
      Label = _cc.Label;
      Node = _cc.Node;
      UITransform = _cc.UITransform;
    }],
    execute: function () {
      _crd = true;

      _cclegacy._RF.push({}, "75de6Rn5eBJ5a3zpEVQjDg/", "AccountDropdown", undefined);

      __checkObsolete__(['_decorator', 'Component', 'Label', 'Node', 'UITransform']);

      ({
        ccclass,
        property
      } = _decorator);
      /**
       * 历史账号下拉框。行节点在编辑器中预先建好，按账号数量显隐与重排；
       * 行按钮在编辑器中绑定 onClickRow，customEventData 为行下标。
       */

      _export("AccountDropdown", AccountDropdown = (_dec = ccclass('AccountDropdown'), _dec2 = property({
        type: [Node],
        tooltip: '预置的历史账号行（最多几行就拖几个）'
      }), _dec3 = property({
        tooltip: '下拉框顶边在父节点中的 Y'
      }), _dec4 = property({
        tooltip: '单行高度'
      }), _dec(_class = (_class2 = class AccountDropdown extends Component {
        constructor() {
          super(...arguments);

          _initializerDefineProperty(this, "rows", _descriptor, this);

          _initializerDefineProperty(this, "topY", _descriptor2, this);

          _initializerDefineProperty(this, "rowHeight", _descriptor3, this);

          /** 选中某个账号时回调到登录场景。 */
          this.onSelect = null;
          this.isOpen = false;
          this.accounts = [];
        }

        open(accounts) {
          if (accounts.length === 0 || this.rows.length === 0) {
            return;
          }

          this.accounts = accounts.slice(0, this.rows.length);
          var count = this.accounts.length;
          var height = 12 + count * this.rowHeight;
          var transform = this.getComponent(UITransform);

          if (transform) {
            transform.setContentSize(transform.width, height);
          }

          this.node.setPosition(0, this.topY - height / 2, 0);

          for (var i = 0; i < this.rows.length; i++) {
            var row = this.rows[i];
            var active = i < count;
            row.active = active;

            if (!active) {
              continue;
            }

            row.setPosition(0, height / 2 - this.rowHeight / 2 - i * this.rowHeight, 0);
            var label = row.getComponentInChildren(Label);

            if (label) {
              label.string = this.accounts[i];
            }
          }

          this.node.active = true;
          this.isOpen = true;
        }

        close() {
          this.node.active = false;
          this.isOpen = false;
        }

        toggle(accounts) {
          if (this.isOpen) {
            this.close();
          } else {
            this.open(accounts);
          }
        }
        /** Button clickEvents 入口。 */


        onClickRow(_event, index) {
          var username = this.accounts[Number(index)];
          this.close();

          if (username && this.onSelect) {
            this.onSelect(username);
          }
        }

      }, (_descriptor = _applyDecoratedDescriptor(_class2.prototype, "rows", [_dec2], {
        configurable: true,
        enumerable: true,
        writable: true,
        initializer: function initializer() {
          return [];
        }
      }), _descriptor2 = _applyDecoratedDescriptor(_class2.prototype, "topY", [_dec3], {
        configurable: true,
        enumerable: true,
        writable: true,
        initializer: function initializer() {
          return 100;
        }
      }), _descriptor3 = _applyDecoratedDescriptor(_class2.prototype, "rowHeight", [_dec4], {
        configurable: true,
        enumerable: true,
        writable: true,
        initializer: function initializer() {
          return 68;
        }
      })), _class2)) || _class));

      _cclegacy._RF.pop();

      _crd = false;
    }
  };
});
//# sourceMappingURL=a3b01b9d932962f7accb26bbef2e98680baa2bc7.js.map
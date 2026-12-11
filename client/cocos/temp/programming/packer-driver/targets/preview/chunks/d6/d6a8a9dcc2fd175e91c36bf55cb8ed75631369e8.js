System.register(["cc"], function (_export, _context) {
  "use strict";

  var _cclegacy, __checkObsolete__, __checkObsoleteInNamespace__, _decorator, Component, HorizontalTextAlignment, Label, Node, UITransform, _dec, _dec2, _dec3, _dec4, _dec5, _class, _class2, _descriptor, _descriptor2, _descriptor3, _descriptor4, _crd, ccclass, property, Marquee;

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
      HorizontalTextAlignment = _cc.HorizontalTextAlignment;
      Label = _cc.Label;
      Node = _cc.Node;
      UITransform = _cc.UITransform;
    }],
    execute: function () {
      _crd = true;

      _cclegacy._RF.push({}, "17f7eeF0LlPMYbCzNpFslrE", "Marquee", undefined);

      __checkObsolete__(['_decorator', 'Component', 'HorizontalTextAlignment', 'Label', 'Node', 'UITransform']);

      ({
        ccclass,
        property
      } = _decorator);
      /**
       * 跑马灯：文字从右向左滚动，用于展示推送消息。
       * 条形节点自身作为裁剪区域（编辑器里添加 Mask/GRAPHICS_RECT），
       * labelNode 为被裁剪的滚动文本节点。
       */

      _export("Marquee", Marquee = (_dec = ccclass('Marquee'), _dec2 = property({
        type: Node,
        tooltip: '滚动文本节点'
      }), _dec3 = property({
        tooltip: '滚动速度（像素/秒）'
      }), _dec4 = property({
        tooltip: '循环间隔（像素）'
      }), _dec5 = property({
        tooltip: '最多缓存的推送条数'
      }), _dec(_class = (_class2 = class Marquee extends Component {
        constructor() {
          super(...arguments);

          _initializerDefineProperty(this, "labelNode", _descriptor, this);

          _initializerDefineProperty(this, "speed", _descriptor2, this);

          _initializerDefineProperty(this, "gap", _descriptor3, this);

          _initializerDefineProperty(this, "maxQueue", _descriptor4, this);

          this.queue = [];
          this.current = '';
          this.contentWidth = 0;
          this.halfWidth = 0;
          this.label = null;
          this.labelTransform = null;
        }

        onLoad() {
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
        }

        setMessage(text) {
          this.current = text;

          if (!this.label || !this.labelNode || !this.labelTransform) {
            return;
          }

          this.label.string = text;
          this.contentWidth = this.estimateWidth(text);
          this.labelTransform.setContentSize(this.contentWidth, this.labelTransform.height);
          this.labelNode.setPosition(this.halfWidth, 0, 0);
        }

        push(text) {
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
        }

        update(dt) {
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
        /** 中英文混排的近似宽度，仅用于计算滚动行程。 */


        estimateWidth(text) {
          var size = this.label ? this.label.fontSize : 24;
          var width = 0;

          for (var i = 0; i < text.length; i++) {
            width += text.charCodeAt(i) > 255 ? size : size * 0.55;
          }

          return Math.max(width, size * 4);
        }

      }, (_descriptor = _applyDecoratedDescriptor(_class2.prototype, "labelNode", [_dec2], {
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

      _cclegacy._RF.pop();

      _crd = false;
    }
  };
});
//# sourceMappingURL=d6a8a9dcc2fd175e91c36bf55cb8ed75631369e8.js.map
System.register(["cc"], function (_export, _context) {
  "use strict";

  var _cclegacy, __checkObsolete__, __checkObsoleteInNamespace__, Button, Color, Graphics, HorizontalTextAlignment, Label, Node, UITransform, VerticalTextAlignment, _crd, COLOR_BG, COLOR_PANEL, COLOR_BUTTON, COLOR_TEXT, COLOR_MUTED;

  /** 创建全屏纯色背景。 */
  function createBackground(parent, width, height) {
    var node = new Node('Background');
    var transform = node.addComponent(UITransform);
    transform.setContentSize(width, height);
    var graphics = node.addComponent(Graphics);
    graphics.fillColor = COLOR_BG;
    graphics.rect(-width / 2, -height / 2, width, height);
    graphics.fill();
    parent.addChild(node);
    return node;
  }
  /** 创建圆角面板。 */


  function createPanel(parent, name, width, height, color) {
    if (color === void 0) {
      color = COLOR_PANEL;
    }

    var node = new Node(name);
    var transform = node.addComponent(UITransform);
    transform.setContentSize(width, height);
    var graphics = node.addComponent(Graphics);
    graphics.fillColor = color;
    graphics.roundRect(-width / 2, -height / 2, width, height, 16);
    graphics.fill();
    parent.addChild(node);
    return node;
  }
  /** 创建单行/多行文本。 */


  function createLabel(parent, text, width, height, fontSize, color, align) {
    if (fontSize === void 0) {
      fontSize = 22;
    }

    if (color === void 0) {
      color = COLOR_TEXT;
    }

    if (align === void 0) {
      align = HorizontalTextAlignment.CENTER;
    }

    var node = new Node('Label');
    var transform = node.addComponent(UITransform);
    transform.setContentSize(width, height);
    var label = node.addComponent(Label);
    label.string = text;
    label.fontSize = fontSize;
    label.lineHeight = Math.max(fontSize + 6, 24);
    label.color = color;
    label.horizontalAlign = align;
    label.verticalAlign = VerticalTextAlignment.CENTER;
    label.overflow = Label.Overflow.CLAMP;
    label.enableWrapText = true;
    parent.addChild(node);
    return label;
  }
  /** 创建带底色的按钮。 */


  function createButton(parent, text, width, height, onClick) {
    var node = new Node(text);
    var transform = node.addComponent(UITransform);
    transform.setContentSize(width, height);
    var graphics = node.addComponent(Graphics);
    graphics.fillColor = COLOR_BUTTON;
    graphics.roundRect(-width / 2, -height / 2, width, height, 10);
    graphics.fill();
    var labelNode = new Node('Label');
    var labelTransform = labelNode.addComponent(UITransform);
    labelTransform.setContentSize(width - 20, height);
    var label = labelNode.addComponent(Label);
    label.string = text;
    label.fontSize = 22;
    label.lineHeight = 26;
    label.color = COLOR_TEXT;
    label.horizontalAlign = HorizontalTextAlignment.CENTER;
    label.verticalAlign = VerticalTextAlignment.CENTER;
    label.overflow = Label.Overflow.CLAMP;
    node.addChild(labelNode);
    var button = node.addComponent(Button);
    button.transition = Button.Transition.NONE;
    button.target = node;
    node.on(Button.EventType.CLICK, onClick);
    parent.addChild(node);
    return node;
  }

  _export({
    createBackground: createBackground,
    createPanel: createPanel,
    createLabel: createLabel,
    createButton: createButton
  });

  return {
    setters: [function (_cc) {
      _cclegacy = _cc.cclegacy;
      __checkObsolete__ = _cc.__checkObsolete__;
      __checkObsoleteInNamespace__ = _cc.__checkObsoleteInNamespace__;
      Button = _cc.Button;
      Color = _cc.Color;
      Graphics = _cc.Graphics;
      HorizontalTextAlignment = _cc.HorizontalTextAlignment;
      Label = _cc.Label;
      Node = _cc.Node;
      UITransform = _cc.UITransform;
      VerticalTextAlignment = _cc.VerticalTextAlignment;
    }],
    execute: function () {
      _crd = true;

      _cclegacy._RF.push({}, "5131c1tLC9F2aWbdpap+x2j", "UiKit", undefined);

      __checkObsolete__(['Button', 'Color', 'Graphics', 'HorizontalTextAlignment', 'Label', 'Node', 'UITransform', 'VerticalTextAlignment']);

      COLOR_BG = new Color(10, 15, 30, 255);
      COLOR_PANEL = new Color(22, 30, 50, 255);
      COLOR_BUTTON = new Color(55, 96, 190, 255);

      _export("COLOR_TEXT", COLOR_TEXT = new Color(235, 242, 255, 255));

      _export("COLOR_MUTED", COLOR_MUTED = new Color(150, 166, 190, 255));

      _cclegacy._RF.pop();

      _crd = false;
    }
  };
});
//# sourceMappingURL=80572c989ef10e4dc53110881bd460d1f1341874.js.map
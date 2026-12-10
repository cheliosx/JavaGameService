import {
    Button,
    Color,
    Graphics,
    HorizontalTextAlignment,
    Label,
    Node,
    UITransform,
    VerticalTextAlignment
} from 'cc';

const COLOR_BG = new Color(10, 15, 30, 255);
const COLOR_PANEL = new Color(22, 30, 50, 255);
const COLOR_BUTTON = new Color(55, 96, 190, 255);
const COLOR_TEXT = new Color(235, 242, 255, 255);
const COLOR_MUTED = new Color(150, 166, 190, 255);

/** 创建全屏纯色背景。 */
export function createBackground(parent: Node, width: number, height: number): Node {
    const node = new Node('Background');
    const transform = node.addComponent(UITransform);
    transform.setContentSize(width, height);
    const graphics = node.addComponent(Graphics);
    graphics.fillColor = COLOR_BG;
    graphics.rect(-width / 2, -height / 2, width, height);
    graphics.fill();
    parent.addChild(node);
    return node;
}

/** 创建圆角面板。 */
export function createPanel(parent: Node, name: string, width: number, height: number,
                            color: Color = COLOR_PANEL): Node {
    const node = new Node(name);
    const transform = node.addComponent(UITransform);
    transform.setContentSize(width, height);
    const graphics = node.addComponent(Graphics);
    graphics.fillColor = color;
    graphics.roundRect(-width / 2, -height / 2, width, height, 16);
    graphics.fill();
    parent.addChild(node);
    return node;
}

/** 创建单行/多行文本。 */
export function createLabel(parent: Node, text: string, width: number, height: number,
                            fontSize = 22, color: Color = COLOR_TEXT,
                            align: HorizontalTextAlignment = HorizontalTextAlignment.CENTER): Label {
    const node = new Node('Label');
    const transform = node.addComponent(UITransform);
    transform.setContentSize(width, height);
    const label = node.addComponent(Label);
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
export function createButton(parent: Node, text: string, width: number, height: number,
                             onClick: () => void): Node {
    const node = new Node(text);
    const transform = node.addComponent(UITransform);
    transform.setContentSize(width, height);
    const graphics = node.addComponent(Graphics);
    graphics.fillColor = COLOR_BUTTON;
    graphics.roundRect(-width / 2, -height / 2, width, height, 10);
    graphics.fill();

    const labelNode = new Node('Label');
    const labelTransform = labelNode.addComponent(UITransform);
    labelTransform.setContentSize(width - 20, height);
    const label = labelNode.addComponent(Label);
    label.string = text;
    label.fontSize = 22;
    label.lineHeight = 26;
    label.color = COLOR_TEXT;
    label.horizontalAlign = HorizontalTextAlignment.CENTER;
    label.verticalAlign = VerticalTextAlignment.CENTER;
    label.overflow = Label.Overflow.CLAMP;
    node.addChild(labelNode);

    const button = node.addComponent(Button);
    button.transition = Button.Transition.NONE;
    button.target = node;
    node.on(Button.EventType.CLICK, onClick);
    parent.addChild(node);
    return node;
}

export { COLOR_MUTED, COLOR_TEXT };

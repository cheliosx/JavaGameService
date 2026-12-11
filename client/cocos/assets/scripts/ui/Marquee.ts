import { _decorator, Component, HorizontalTextAlignment, Label, Node, UITransform } from 'cc';

const { ccclass, property } = _decorator;

/**
 * 跑马灯：文字从右向左滚动，用于展示推送消息。
 * 条形节点自身作为裁剪区域（编辑器里添加 Mask/GRAPHICS_RECT），
 * labelNode 为被裁剪的滚动文本节点。
 */
@ccclass('Marquee')
export class Marquee extends Component {
    @property({ type: Node, tooltip: '滚动文本节点' })
    public labelNode: Node | null = null;

    @property({ tooltip: '滚动速度（像素/秒）' })
    public speed = 60;

    @property({ tooltip: '循环间隔（像素）' })
    public gap = 60;

    @property({ tooltip: '最多缓存的推送条数' })
    public maxQueue = 10;

    private readonly queue: string[] = [];
    private current = '';
    private contentWidth = 0;
    private halfWidth = 0;
    private label: Label | null = null;
    private labelTransform: UITransform | null = null;

    onLoad(): void {
        const barTransform = this.getComponent(UITransform);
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

    setMessage(text: string): void {
        this.current = text;
        if (!this.label || !this.labelNode || !this.labelTransform) {
            return;
        }
        this.label.string = text;
        this.contentWidth = this.estimateWidth(text);
        this.labelTransform.setContentSize(this.contentWidth, this.labelTransform.height);
        this.labelNode.setPosition(this.halfWidth, 0, 0);
    }

    push(text: string): void {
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

    update(dt: number): void {
        if (!this.labelNode || !this.current) {
            return;
        }
        const position = this.labelNode.position;
        const x = position.x - this.speed * dt;
        this.labelNode.setPosition(x, position.y, position.z);
        if (x < -(this.halfWidth + this.contentWidth + this.gap)) {
            if (this.queue.length > 0) {
                this.setMessage(this.queue.shift() as string);
            } else {
                this.setMessage(this.current);
            }
        }
    }

    /** 中英文混排的近似宽度，仅用于计算滚动行程。 */
    private estimateWidth(text: string): number {
        const size = this.label ? this.label.fontSize : 24;
        let width = 0;
        for (let i = 0; i < text.length; i++) {
            width += text.charCodeAt(i) > 255 ? size : size * 0.55;
        }
        return Math.max(width, size * 4);
    }
}

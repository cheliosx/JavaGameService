import { _decorator, Component, Label, Node } from 'cc';

const { ccclass, property } = _decorator;

/**
 * 轻提示。节点常驻，内部 content 显隐；
 * 避免整个节点 inactive 导致组件调度器停止、隐藏计时不触发。
 */
@ccclass('Toast')
export class Toast extends Component {
    @property({ type: Node, tooltip: '提示内容节点（默认隐藏）' })
    public content: Node | null = null;

    @property({ type: Label, tooltip: '提示文本' })
    public label: Label | null = null;

    private readonly hideContent = (): void => {
        if (this.content) {
            this.content.active = false;
        }
    };

    show(message: string, duration = 1.8): void {
        if (!this.content) {
            return;
        }
        if (this.label) {
            this.label.string = message;
        }
        this.content.active = true;
        this.unschedule(this.hideContent);
        this.scheduleOnce(this.hideContent, duration);
    }

    hide(): void {
        this.unschedule(this.hideContent);
        this.hideContent();
    }
}

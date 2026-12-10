import { _decorator, Component, Label } from 'cc';

const { ccclass, property } = _decorator;

/** 公告弹窗：由登录场景打开，关闭按钮在编辑器中绑定 onClickClose。 */
@ccclass('AnnouncementDialog')
export class AnnouncementDialog extends Component {
    @property({ type: Label, tooltip: '公告标题' })
    public titleLabel: Label | null = null;

    @property({ type: Label, tooltip: '公告正文' })
    public contentLabel: Label | null = null;

    open(content: string, title = '公告'): void {
        if (this.titleLabel) {
            this.titleLabel.string = title;
        }
        if (this.contentLabel) {
            this.contentLabel.string = content;
        }
        this.node.active = true;
    }

    close(): void {
        this.node.active = false;
    }

    /** Button clickEvents 入口。 */
    onClickClose(): void {
        this.close();
    }
}

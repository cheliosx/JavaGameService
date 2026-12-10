import { _decorator, Component, Label, Node, UITransform } from 'cc';

const { ccclass, property } = _decorator;

/**
 * 历史账号下拉框。行节点在编辑器中预先建好，按账号数量显隐与重排；
 * 行按钮在编辑器中绑定 onClickRow，customEventData 为行下标。
 */
@ccclass('AccountDropdown')
export class AccountDropdown extends Component {
    @property({ type: [Node], tooltip: '预置的历史账号行（最多几行就拖几个）' })
    public rows: Node[] = [];

    @property({ tooltip: '下拉框顶边在父节点中的 Y' })
    public topY = 100;

    @property({ tooltip: '单行高度' })
    public rowHeight = 68;

    /** 选中某个账号时回调到登录场景。 */
    public onSelect: ((username: string) => void) | null = null;

    public isOpen = false;

    private accounts: string[] = [];

    open(accounts: string[]): void {
        if (accounts.length === 0 || this.rows.length === 0) {
            return;
        }
        this.accounts = accounts.slice(0, this.rows.length);
        const count = this.accounts.length;
        const height = 12 + count * this.rowHeight;
        const transform = this.getComponent(UITransform);
        if (transform) {
            transform.setContentSize(transform.width, height);
        }
        this.node.setPosition(0, this.topY - height / 2, 0);

        for (let i = 0; i < this.rows.length; i++) {
            const row = this.rows[i];
            const active = i < count;
            row.active = active;
            if (!active) {
                continue;
            }
            row.setPosition(0, height / 2 - this.rowHeight / 2 - i * this.rowHeight, 0);
            const label = row.getComponentInChildren(Label);
            if (label) {
                label.string = this.accounts[i];
            }
        }

        this.node.active = true;
        this.isOpen = true;
    }

    close(): void {
        this.node.active = false;
        this.isOpen = false;
    }

    toggle(accounts: string[]): void {
        if (this.isOpen) {
            this.close();
        } else {
            this.open(accounts);
        }
    }

    /** Button clickEvents 入口。 */
    onClickRow(_event: unknown, index: string): void {
        const username = this.accounts[Number(index)];
        this.close();
        if (username && this.onSelect) {
            this.onSelect(username);
        }
    }
}

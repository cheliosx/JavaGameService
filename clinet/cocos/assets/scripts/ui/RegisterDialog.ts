import { _decorator, Component, EditBox, Label } from 'cc';

const { ccclass, property } = _decorator;

/**
 * 注册弹窗：账号 + 密码 + 确认密码。
 * 校验通过后回调 onSubmit，由登录场景调用注册接口。
 */
@ccclass('RegisterDialog')
export class RegisterDialog extends Component {
    @property({ type: EditBox, tooltip: '注册账号输入框' })
    public usernameInput: EditBox | null = null;

    @property({ type: EditBox, tooltip: '注册密码输入框' })
    public passwordInput: EditBox | null = null;

    @property({ type: EditBox, tooltip: '确认密码输入框' })
    public confirmInput: EditBox | null = null;

    @property({ type: Label, tooltip: '校验错误提示' })
    public errorLabel: Label | null = null;

    public onSubmit: ((username: string, password: string) => void) | null = null;

    open(): void {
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

    close(): void {
        this.node.active = false;
    }

    /** Button clickEvents 入口：提交注册。 */
    onClickSubmit(): void {
        const username = (this.usernameInput ? this.usernameInput.string : '').trim();
        const password = this.passwordInput ? this.passwordInput.string : '';
        const confirm = this.confirmInput ? this.confirmInput.string : '';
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
    onClickCancel(): void {
        this.close();
    }

    setError(text: string): void {
        if (this.errorLabel) {
            this.errorLabel.string = text;
        }
    }
}

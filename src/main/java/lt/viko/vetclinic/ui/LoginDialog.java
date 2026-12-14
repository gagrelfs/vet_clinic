package lt.viko.vetclinic.ui;

import lt.viko.vetclinic.exception.AuthenticationException;
import lt.viko.vetclinic.service.AuthService;

import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.Window;
import java.util.Arrays;

/** Dialog 1: sign in. Stays open until the credentials are correct or the user cancels. */
public class LoginDialog extends FormDialog {
    private final AuthService auth;
    private final JTextField username = new JTextField(16);
    private final JPasswordField password = new JPasswordField(16);

    public LoginDialog(Window owner, AuthService auth) {
        super(owner, "Veterinary clinic - sign in");
        this.auth = auth;
        addField("User name:", username);
        addField("Password:", password);
    }

    @Override
    protected void apply() {
        char[] pw = password.getPassword();
        try {
            auth.login(username.getText(), pw);
        } catch (AuthenticationException e) {
            password.setText("");
            throw e;
        } finally {
            Arrays.fill(pw, '\0');
        }
    }
}

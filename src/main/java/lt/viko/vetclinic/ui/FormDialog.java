package lt.viko.vetclinic.ui;

import lt.viko.vetclinic.exception.ClinicException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;

/**
 * Template for modal data-entry dialogs. Subclasses add fields with {@link #addField} and
 * implement {@link #apply()}, which reads the fields, validates and saves. If apply() throws a
 * {@link ClinicException} the message is shown and the dialog stays open so the user can fix the input.
 */
abstract class FormDialog extends JDialog {
    private final JPanel form = new JPanel(new GridBagLayout());
    private int row;
    private boolean saved;

    protected FormDialog(Window owner, String title) {
        super(owner, title, ModalityType.APPLICATION_MODAL);
        form.setBorder(BorderFactory.createEmptyBorder(12, 12, 6, 12));
    }

    protected void addField(String label, JComponent component) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = row++;
        c.insets = new Insets(3, 3, 3, 3);
        c.anchor = GridBagConstraints.WEST;
        c.gridx = 0;
        form.add(new JLabel(label), c);
        c.gridx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        form.add(component, c);
    }

    /** Reads the form, validates and saves. Throw a ClinicException to report a problem. */
    protected abstract void apply();

    /** Shows the dialog and returns true when the user saved. */
    public boolean showDialog() {
        JButton ok = new JButton("Save");
        JButton cancel = new JButton("Cancel");
        ok.addActionListener(e -> {
            try {
                apply();
                saved = true;
                dispose();
            } catch (ClinicException ex) {
                Dialogs.error(this, ex);
            } catch (RuntimeException ex) {
                Dialogs.unexpected(this, ex);
            }
        });
        cancel.addActionListener(e -> dispose());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(ok);
        buttons.add(cancel);

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(form, BorderLayout.CENTER);
        getContentPane().add(buttons, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(ok);
        pack();
        setMinimumSize(getSize());
        setLocationRelativeTo(getOwner());
        setVisible(true);
        return saved;
    }
}

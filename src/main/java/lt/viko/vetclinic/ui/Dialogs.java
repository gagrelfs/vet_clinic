package lt.viko.vetclinic.ui;

import lt.viko.vetclinic.exception.ClinicException;

import javax.swing.JOptionPane;
import java.awt.Component;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Central place for showing messages, so that errors look the same everywhere. */
public final class Dialogs {
    private static final Logger LOG = Logger.getLogger(Dialogs.class.getName());

    private Dialogs() {
    }

    /** Shows a business or technical error that the application knows about. */
    public static void error(Component parent, ClinicException e) {
        if (e.getCause() != null) {
            LOG.log(Level.WARNING, e.getMessage(), e.getCause());
        }
        JOptionPane.showMessageDialog(parent, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }

    /** Shows an unexpected error; details go to the log, the user sees a short text. */
    public static void unexpected(Component parent, Exception e) {
        LOG.log(Level.SEVERE, "Unexpected error", e);
        JOptionPane.showMessageDialog(parent, "Unexpected error: " + e.getClass().getSimpleName()
                + (e.getMessage() == null ? "" : " - " + e.getMessage()), "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void info(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Information", JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirm(Component parent, String message) {
        return JOptionPane.showConfirmDialog(parent, message, "Please confirm",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION;
    }
}

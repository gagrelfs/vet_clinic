package lt.viko.vetclinic.ui;

import lt.viko.vetclinic.model.Owner;
import lt.viko.vetclinic.service.OwnerService;

import javax.swing.JTextField;
import java.awt.Window;

/** Dialog 2: add or edit an owner. */
public class OwnerDialog extends FormDialog {
    private final OwnerService service;
    private final Owner existing;
    private final JTextField fullName = new JTextField(24);
    private final JTextField phone = new JTextField(24);
    private final JTextField email = new JTextField(24);
    private final JTextField address = new JTextField(24);

    public OwnerDialog(Window owner, OwnerService service, Owner existing) {
        super(owner, existing == null ? "New owner" : "Edit owner");
        this.service = service;
        this.existing = existing;
        if (existing != null) {
            fullName.setText(existing.getFullName());
            phone.setText(existing.getPhone());
            email.setText(existing.getEmail());
            address.setText(existing.getAddress());
        }
        addField("Full name:", fullName);
        addField("Phone:", phone);
        addField("E-mail:", email);
        addField("Address:", address);
    }

    @Override
    protected void apply() {
        Owner owner = existing == null
                ? new Owner(0, fullName.getText(), phone.getText(), email.getText(), address.getText())
                : existing;
        if (existing != null) {
            owner.setFullName(fullName.getText());
            owner.setPhone(phone.getText());
            owner.setEmail(email.getText());
            owner.setAddress(address.getText());
        }
        service.save(owner);
    }
}

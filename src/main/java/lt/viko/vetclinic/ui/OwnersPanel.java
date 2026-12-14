package lt.viko.vetclinic.ui;

import lt.viko.vetclinic.AppContext;
import lt.viko.vetclinic.model.Owner;
import lt.viko.vetclinic.model.Permission;

import javax.swing.SwingUtilities;
import java.util.List;

class OwnersPanel extends BaseTablePanel<Owner> {
    private final AppContext ctx;

    OwnersPanel(AppContext ctx) {
        super(new String[]{"ID", "Full name", "Phone", "E-mail", "Address"});
        this.ctx = ctx;
        refresh();
    }

    @Override
    protected List<Owner> fetch(String text) {
        return ctx.owners.search(text);
    }

    @Override
    protected Object cell(Owner o, int column) {
        return switch (column) {
            case 0 -> o.getId();
            case 1 -> o.getFullName();
            case 2 -> o.getPhone();
            case 3 -> o.getEmail();
            default -> o.getAddress();
        };
    }

    @Override
    protected boolean openEditor(Owner item) {
        return new OwnerDialog(SwingUtilities.getWindowAncestor(this), ctx.owners, item).showDialog();
    }

    @Override
    protected void remove(Owner item) {
        ctx.owners.delete(item);
    }

    @Override
    protected boolean canEdit() {
        return ctx.session.can(Permission.MANAGE_OWNERS);
    }

    @Override
    protected boolean canDelete() {
        return ctx.session.can(Permission.DELETE_RECORDS);
    }
}

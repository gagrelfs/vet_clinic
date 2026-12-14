package lt.viko.vetclinic.ui;

import lt.viko.vetclinic.exception.ClinicException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.AbstractTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;

/**
 * Common layout of every list screen: search box, optional extra filters, table and
 * Add / Edit / Delete buttons. Subclasses supply the data and the entity-specific dialogs.
 */
abstract class BaseTablePanel<T> extends JPanel {
    protected final JTextField searchField = new JTextField(18);
    protected final JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT));

    private final String[] columns;
    private final JButton addButton = new JButton("Add");
    private final JButton editButton = new JButton("Edit");
    private final JButton deleteButton = new JButton("Delete");
    private final JTable table = new JTable();
    private List<T> rows = List.of();

    protected BaseTablePanel(String[] columns) {
        super(new BorderLayout());
        this.columns = columns;

        table.setModel(new AbstractTableModel() {
            @Override
            public int getRowCount() {
                return rows.size();
            }

            @Override
            public int getColumnCount() {
                return BaseTablePanel.this.columns.length;
            }

            @Override
            public String getColumnName(int column) {
                return BaseTablePanel.this.columns[column];
            }

            @Override
            public Object getValueAt(int row, int column) {
                return cell(rows.get(row), column);
            }
        });
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        table.setRowHeight(24);
        table.getSelectionModel().addListSelectionListener(e -> updateButtons());

        JButton searchButton = new JButton("Search");
        JButton clearButton = new JButton("Clear");
        searchButton.addActionListener(e -> refresh());
        searchField.addActionListener(e -> refresh());
        clearButton.addActionListener(e -> {
            searchField.setText("");
            clearFilters();
            refresh();
        });
        filterBar.add(new javax.swing.JLabel("Search:"));
        filterBar.add(searchField);
        filterBar.add(searchButton);
        filterBar.add(clearButton);

        addButton.addActionListener(e -> edit(null));
        editButton.addActionListener(e -> edit(selected()));
        deleteButton.addActionListener(e -> delete(selected()));
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2 && selected() != null && canEdit()) {
                    edit(selected());
                }
            }
        });

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(addButton);
        buttons.add(editButton);
        buttons.add(deleteButton);

        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        add(filterBar, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
    }

    // ---- to be implemented by each screen ----

    protected abstract List<T> fetch(String searchText);

    protected abstract Object cell(T item, int column);

    /** Opens the entity dialog (item == null means "add"). Returns true when something was saved. */
    protected abstract boolean openEditor(T itemOrNull);

    protected abstract void remove(T item);

    protected abstract boolean canEdit();

    protected abstract boolean canDelete();

    protected void clearFilters() {
    }

    // ---- shared behaviour ----

    public void refresh() {
        try {
            rows = fetch(searchField.getText().trim());
            ((AbstractTableModel) table.getModel()).fireTableDataChanged();
        } catch (ClinicException e) {
            Dialogs.error(this, e);
        } catch (RuntimeException e) {
            Dialogs.unexpected(this, e);
        }
        updateButtons();
    }

    private T selected() {
        int viewRow = table.getSelectedRow();
        return viewRow < 0 ? null : rows.get(table.convertRowIndexToModel(viewRow));
    }

    private void updateButtons() {
        boolean hasSelection = selected() != null;
        addButton.setEnabled(canEdit());
        editButton.setEnabled(canEdit() && hasSelection);
        deleteButton.setEnabled(canDelete() && hasSelection);
    }

    private void edit(T item) {
        try {
            if (openEditor(item)) {
                refresh();
            }
        } catch (ClinicException e) {
            Dialogs.error(this, e);
        } catch (RuntimeException e) {
            Dialogs.unexpected(this, e);
        }
    }

    private void delete(T item) {
        if (item == null || !Dialogs.confirm(this, "Delete the selected record?")) {
            return;
        }
        try {
            remove(item);
            refresh();
        } catch (ClinicException e) {
            Dialogs.error(this, e);
        } catch (RuntimeException e) {
            Dialogs.unexpected(this, e);
        }
    }
}

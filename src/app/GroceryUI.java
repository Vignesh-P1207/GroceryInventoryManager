package app;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class GroceryUI extends JFrame {
    private GroceryManager manager;
    private JTable table;
    private DefaultTableModel tableModel;

    private JTextField tfName, tfCategory, tfQuantity, tfPrice;
    private JButton btnAdd, btnUpdate, btnDelete, btnRefresh, btnClear;

    public GroceryUI() {
        super("Grocery Inventory Manager");
        manager = new GroceryManager("grocery.csv");
        initUI();
        loadTable();
    }

    private void initUI() {
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception e) { /* ignore */ }

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900,600);
        setLocationRelativeTo(null);

        JPanel main = new JPanel(new BorderLayout(10,10));
        main.setBorder(BorderFactory.createEmptyBorder(12,12,12,12));
        add(main);

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setPreferredSize(new Dimension(340, 0));
        form.setBorder(BorderFactory.createTitledBorder("Item Details"));

        tfName = new JTextField();
        tfCategory = new JTextField();
        tfQuantity = new JTextField();
        tfPrice = new JTextField();

        form.add(labeled("Item Name", tfName));
        form.add(labeled("Category", tfCategory));
        form.add(labeled("Quantity", tfQuantity));
        form.add(labeled("Price per Unit (₹)", tfPrice));

        btnAdd = new JButton("Add Item");
        btnUpdate = new JButton("Update Selected");
        btnDelete = new JButton("Delete Selected");
        btnRefresh = new JButton("Refresh");
        btnClear = new JButton("Clear Form");

        JPanel buttons = new JPanel(new GridLayout(5,1,6,6));
        buttons.add(btnAdd);
        buttons.add(btnUpdate);
        buttons.add(btnDelete);
        buttons.add(btnRefresh);
        buttons.add(btnClear);

        form.add(Box.createVerticalStrut(8));
        form.add(buttons);

        main.add(form, BorderLayout.WEST);

        String[] cols = {"ID","Name","Category","Quantity","Price"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setDefaultRenderer(Object.class, new StockCellRenderer());
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createTitledBorder("Inventory"));
        main.add(sp, BorderLayout.CENTER);

        // Actions
        btnAdd.addActionListener(e -> onAdd());
        btnUpdate.addActionListener(e -> onUpdate());
        btnDelete.addActionListener(e -> onDelete());
        btnRefresh.addActionListener(e -> loadTable());
        btnClear.addActionListener(e -> clearForm());

        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) populateFormFromSelection();
            }
        });
    }

    private JPanel labeled(String label, JComponent comp) {
        JPanel p = new JPanel(new BorderLayout(4,4));
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        JLabel l = new JLabel(label);
        l.setPreferredSize(new Dimension(120,20));
        p.add(l, BorderLayout.WEST);
        p.add(comp, BorderLayout.CENTER);
        return p;
    }

    private void onAdd() {
        try {
            String name = tfName.getText().trim();
            String category = tfCategory.getText().trim();
            int qty = Integer.parseInt(tfQuantity.getText().trim());
            double price = Double.parseDouble(tfPrice.getText().trim());
            if (name.isEmpty()) { JOptionPane.showMessageDialog(this, "Enter item name"); return; }
            manager.add(name, category, qty, price);
            loadTable();
            clearForm();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Invalid input: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private void onUpdate() {
        int sel = table.getSelectedRow();
        if (sel < 0) { JOptionPane.showMessageDialog(this, "Select an item to update"); return; }
        int id = Integer.parseInt(tableModel.getValueAt(sel, 0).toString());
        try {
            String name = tfName.getText().trim();
            String category = tfCategory.getText().trim();
            int qty = Integer.parseInt(tfQuantity.getText().trim());
            double price = Double.parseDouble(tfPrice.getText().trim());
            manager.update(id, name, category, qty, price);
            loadTable();
            clearForm();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Invalid input: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private void onDelete() {
        int sel = table.getSelectedRow();
        if (sel < 0) { JOptionPane.showMessageDialog(this, "Select an item to delete"); return; }
        int id = Integer.parseInt(tableModel.getValueAt(sel, 0).toString());
        int ans = JOptionPane.showConfirmDialog(this, "Delete item ID " + id + "?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (ans == JOptionPane.YES_OPTION) {
            manager.delete(id);
            loadTable();
            clearForm();
        }
    }

    private void populateFormFromSelection() {
        int sel = table.getSelectedRow();
        if (sel < 0) return;
        tfName.setText(tableModel.getValueAt(sel,1).toString());
        tfCategory.setText(tableModel.getValueAt(sel,2).toString());
        tfQuantity.setText(tableModel.getValueAt(sel,3).toString());
        tfPrice.setText(tableModel.getValueAt(sel,4).toString());
    }

    private void loadTable() {
        tableModel.setRowCount(0);
        List<GroceryItem> list = manager.list();
        for (GroceryItem r : list) {
            tableModel.addRow(new Object[] {
                r.getId(), r.getName(), r.getCategory(), r.getQuantity(), r.getPricePerUnit()
            });
        }
    }

    private void clearForm() {
        tfName.setText(""); tfCategory.setText(""); tfQuantity.setText(""); tfPrice.setText("");
    }

    // Custom renderer to highlight low stock rows
    private class StockCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus, int row, int col) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
            try {
                int qty = Integer.parseInt(table.getModel().getValueAt(row, 3).toString());
                if (!isSelected) {
                    if (qty <= 5) {
                        c.setBackground(new Color(255, 200, 200)); // light red for low stock
                    } else if (qty <= 15) {
                        c.setBackground(new Color(255, 255, 200)); // light yellow for medium
                    } else {
                        c.setBackground(Color.WHITE);
                    }
                } else {
                    c.setBackground(table.getSelectionBackground());
                }
            } catch (Exception e) {
                c.setBackground(Color.WHITE);
            }
            return c;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            GroceryUI ui = new GroceryUI();
            ui.setVisible(true);
        });
    }
}

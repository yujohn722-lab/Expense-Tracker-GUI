import javax.swing.*;
import javax.swing.table.*;
import javax.swing.event.*;
import java.awt.*;
import java.text.NumberFormat;

public class ExpenseTracker extends JFrame {
    private JTextField nameField, amountField, budgetField, budgetNameField;
    private JLabel totalLabel, budgetLabel, remainingLabel;
    private JTable table;
    private DefaultTableModel tableModel;
    private double totalExpense = 0.0;
    private double budget = 0.0;

    public ExpenseTracker() {
        setTitle("Expense Tracker");
        setSize(800, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setLayout(new BorderLayout());

        // ===== Top Panel =====
        JPanel topPanel = new JPanel(new BorderLayout());
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JButton deleteButton = new JButton("Delete Selected");
        JCheckBox skipConfirmCheckBox = new JCheckBox("Skip Confirmation");
        leftPanel.add(deleteButton);
        leftPanel.add(skipConfirmCheckBox);

        JLabel titleLabel = new JLabel("BUDGET PLAN", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        budgetField = new JTextField(8);
        JButton setBudgetButton = new JButton("Set Budget");
        rightPanel.add(new JLabel("Budget:"));
        rightPanel.add(budgetField);
        rightPanel.add(setBudgetButton);

        topPanel.add(leftPanel, BorderLayout.WEST);
        topPanel.add(titleLabel, BorderLayout.CENTER);
        topPanel.add(rightPanel, BorderLayout.EAST);

        // ===== Table Center Panel =====
        tableModel = new DefaultTableModel(new String[]{"Expense", "Amount"}, 0);
        table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);

        // Listen for edits and recalculate total
        tableModel.addTableModelListener(e -> {
            if (e.getType() == TableModelEvent.UPDATE) {
                recalculateTotalExpense();
            }
        });

        // ===== Bottom Panel =====
        JPanel bottomPanel = new JPanel(new BorderLayout());

        // Bottom Left: Inputs
        JPanel inputPanel = new JPanel();
        inputPanel.setLayout(new BoxLayout(inputPanel, BoxLayout.Y_AXIS));

        JPanel budgetNamePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        budgetNameField = new JTextField(10);
        JButton setNameButton = new JButton("Set Name");
        budgetNamePanel.add(new JLabel("Budget Name:"));
        budgetNamePanel.add(budgetNameField);
        budgetNamePanel.add(setNameButton);

        JPanel expensePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        nameField = new JTextField(10);
        amountField = new JTextField(6);
        JButton addButton = new JButton("Add Expense");

        expensePanel.add(new JLabel("Expense Name:"));
        expensePanel.add(nameField);
        expensePanel.add(new JLabel("Amount:"));
        expensePanel.add(amountField);
        expensePanel.add(addButton);

        inputPanel.add(budgetNamePanel);
        inputPanel.add(expensePanel);

        // Bottom Right: Summary
        JPanel summaryPanel = new JPanel();
        summaryPanel.setLayout(new BoxLayout(summaryPanel, BoxLayout.Y_AXIS));
        summaryPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        budgetLabel = new JLabel("Budget: ₱0");
        totalLabel = new JLabel("Costs: ₱0");
        remainingLabel = new JLabel("Remaining: ₱0");

        for (JLabel lbl : new JLabel[]{budgetLabel, totalLabel, remainingLabel}) {
            lbl.setAlignmentX(Component.RIGHT_ALIGNMENT);
            summaryPanel.add(lbl);
            summaryPanel.add(Box.createVerticalStrut(5));
        }

        bottomPanel.add(inputPanel, BorderLayout.CENTER);
        bottomPanel.add(summaryPanel, BorderLayout.EAST);

        // ===== Add Panels to Frame =====
        getContentPane().add(topPanel, BorderLayout.NORTH);
        getContentPane().add(scrollPane, BorderLayout.CENTER);
        getContentPane().add(bottomPanel, BorderLayout.SOUTH);

        // ===== Event Listeners =====
        addButton.addActionListener(e -> {
            String name = nameField.getText();
            String amountText = amountField.getText();

            if (name.isEmpty() || amountText.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter both name and amount.");
                return;
            }

            try {
                double amount = Double.parseDouble(amountText);
                tableModel.addRow(new Object[]{name, String.format("%.2f", amount)});
                totalExpense += amount;
                updateSummary();
                nameField.setText("");
                amountField.setText("");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid amount, please check your inputted value.\n(i.e. no invalid or special characters like \",\")");
            }
        });

        deleteButton.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                String name = tableModel.getValueAt(row, 0).toString();
                String amt = tableModel.getValueAt(row, 1).toString().replace("₱", "");
                double amount = 0.0;
                try {
                    amount = Double.parseDouble(amt);
                } catch (Exception ex) {}

                boolean skipConfirm = skipConfirmCheckBox.isSelected();

                if (!skipConfirm) {
                    String message = "Are you sure you want to delete this expense?\n\n"
                            + name + " - ₱" + amt;
                    int confirm = JOptionPane.showConfirmDialog(this, message,
                            "Confirm Deletion", JOptionPane.OK_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE);

                    if (confirm != JOptionPane.OK_OPTION) {
                        return; // Cancelled
                    }
                }

                totalExpense -= amount;
                tableModel.removeRow(row);
                updateSummary();
            } else {
                JOptionPane.showMessageDialog(this, "Please select an entry to delete.");
            }
        });

        setBudgetButton.addActionListener(e -> {
            String text = budgetField.getText();
            try {
                budget = Double.parseDouble(text);
                updateSummary();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid budget, please check your inputted value.\n(i.e. no invalid or special characters like \",\")");
            }
        });

        setNameButton.addActionListener(e -> {
            String name = budgetNameField.getText();
            if (!name.isEmpty()) {
                titleLabel.setText(name.toUpperCase());
            }
        });
    }

    private void recalculateTotalExpense() {
        totalExpense = 0.0;
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            String value = tableModel.getValueAt(i, 1).toString().replace("₱", "");
            try {
                totalExpense += Double.parseDouble(value);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid amount, please check your inputted value.");
            }
        }
        updateSummary();
    }

    private void updateSummary() {
        budgetLabel.setText("Budget: ₱" + putMoneyCommas(budget));
        totalLabel.setText("Costs: ₱" + putMoneyCommas(totalExpense));
        remainingLabel.setText("Remaining: ₱" + putMoneyCommas(budget - totalExpense));
    }
    
    private String putMoneyCommas(double theAmount) {
    	double amount = Double.parseDouble(String.format("%.2f", theAmount));
    	NumberFormat formatter = NumberFormat.getInstance();
    	String formattedNumber = formatter.format(amount);
    	return formattedNumber;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ExpenseTracker().setVisible(true));
    }
}
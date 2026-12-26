package quanlyphongtro;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/**
 * Các hàm tiện ích dùng chung cho giao diện Swing.
 */
public class UIHelper {

    public static JTable createTable(DefaultTableModel model) {
        JTable table = new JTable(model) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table.setRowHeight(26);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        return table;
    }

    public static String[] showForm(Component parent, String title, String[] labels, String[] defaultValues) {
        return showForm(parent, title, labels, defaultValues, null);
    }

    // Hiển thị hộp thoại nhập liệu; readOnly[i] = true sẽ khóa ô nhập thứ i
    public static String[] showForm(Component parent, String title, String[] labels,
                                    String[] defaultValues, boolean[] readOnly) {
        JPanel panel = new JPanel(new GridLayout(labels.length, 2, 8, 8));
        JTextField[] fields = new JTextField[labels.length];
        for (int i = 0; i < labels.length; i++) {
            panel.add(new JLabel(labels[i] + ":"));
            String initVal = (defaultValues != null && i < defaultValues.length) ? defaultValues[i] : "";
            fields[i] = new JTextField(initVal, 18);
            if (readOnly != null && i < readOnly.length && readOnly[i]) {
                fields[i].setEditable(false);
            }
            panel.add(fields[i]);
        }
        int result = JOptionPane.showConfirmDialog(
                parent, panel, title, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            String[] values = new String[labels.length];
            for (int i = 0; i < labels.length; i++) {
                values[i] = fields[i].getText().trim();
            }
            return values;
        }
        return null;
    }

    public static boolean confirm(Component parent, String message) {
        int result = JOptionPane.showConfirmDialog(
                parent, message, "Xác nhận", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        return result == JOptionPane.YES_OPTION;
    }

    public static String formatTien(long amount) {
        return String.format("%,d", amount);
    }
}

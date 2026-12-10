package quanlyphongtro;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class UIHelper {
    // Tạo bảng chuẩn không cho sửa trực tiếp trên ô
    public static JTable createTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setRowHeight(26);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        return table;
    }

    // Bật popup nhập liệu tự động từ danh sách nhãn
    public static String[] showForm(Component parent, String title, String[] labels, String[] defaults) {
        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));
        JTextField[] fields = new JTextField[labels.length];

        for (int i = 0; i < labels.length; i++) {
            panel.add(new JLabel(labels[i] + ":"));
            String val = (defaults != null && i < defaults.length) ? defaults[i] : "";
            fields[i] = new JTextField(val, 15);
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
        return null; // Người dùng bấm Hủy
    }
}
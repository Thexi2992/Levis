package quanlyphongtro;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {
    private final JTextField txtUser = new JTextField("admin");
    private final JPasswordField txtPass = new JPasswordField("123");

    public LoginFrame() {
        setTitle("Đăng Nhập Quản Lý Phòng Trọ");
        setSize(360, 210);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel lblTitle = new JLabel("HỆ THỐNG QUẢN LÝ TRỌ", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        root.add(lblTitle, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(2, 2, 8, 10));
        form.add(new JLabel("Tài khoản (admin / nv):"));
        form.add(txtUser);
        form.add(new JLabel("Mật khẩu (123):"));
        form.add(txtPass);
        root.add(form, BorderLayout.CENTER);

        JButton btnLogin = new JButton("Đăng nhập");
        btnLogin.addActionListener(e -> login());
        getRootPane().setDefaultButton(btnLogin);
        root.add(btnLogin, BorderLayout.SOUTH);

        add(root);
    }

    private void login() {
        String u = txtUser.getText().trim();
        String p = new String(txtPass.getPassword());

        if (u.equals("admin") && p.equals("123")) {
            new MainFrame(u, "CHU_TRO").setVisible(true);
            dispose();
        } else if (u.equals("nv") && p.equals("123")) {
            new MainFrame(u, "NHAN_VIEN").setVisible(true);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Sai tài khoản hoặc mật khẩu!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
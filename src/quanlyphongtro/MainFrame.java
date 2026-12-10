package quanlyphongtro;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class MainFrame extends JFrame {
    private final DefaultTableModel modelPhong = new DefaultTableModel(
            new String[]{"Mã phòng", "Loại phòng", "Giá thuê (VNĐ)", "Trạng thái"}, 0);
    private final DefaultTableModel modelHopDong = new DefaultTableModel(
            new String[]{"Mã HĐ", "Mã phòng", "Khách đại diện", "SĐT / CCCD", "Ở ghép", "Tiền cọc", "Trạng thái"}, 0);
    private final DefaultTableModel modelHoaDon = new DefaultTableModel(
            new String[]{"Kỳ", "Mã phòng", "Tiền phòng", "Điện (Cũ-Mới)", "Nước (Cũ-Mới)", "Tổng tiền", "Trạng thái"}, 0);

    private final JLabel lblThongKe = new JLabel("", SwingConstants.CENTER);

    public MainFrame(String user, String role) {
        setTitle("Quản Lý Phòng Trọ - Người dùng: " + user + " [" + role + "]");
        setSize(950, 560);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        seedData(); // Nạp dữ liệu mẫu ban đầu

        // Thanh trên cùng: Thông tin phiên & Đăng xuất
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        topBar.add(new JLabel("Xin chào: " + user + " (" + role + ")"), BorderLayout.WEST);

        JButton btnLogout = new JButton("Đăng xuất");
        btnLogout.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });
        topBar.add(btnLogout, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        // Hệ thống Tab chức năng
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("1. Phòng trọ", createTabPhong());
        tabs.addTab("2. Khách thuê & Hợp đồng", createTabHopDong());
        tabs.addTab("3. Điện nước & Hóa đơn", createTabHoaDon());

        // Phân quyền: Chỉ Chủ trọ mới thấy tab Thống kê doanh thu
        if ("CHU_TRO".equals(role)) {
            tabs.addTab("4. Thống kê doanh thu", createTabThongKe());
        }

        add(tabs, BorderLayout.CENTER);
        capNhatThongKe();
    }

    private void seedData() {
        modelPhong.addRow(new Object[]{"P101", "Phòng đơn", "2500000", "Đang thuê"});
        modelPhong.addRow(new Object[]{"P102", "Có gác", "3200000", "Trống"});
        modelHopDong.addRow(new Object[]{"HD01", "P101", "Nguyễn Văn A", "0901234567", "2 người", "2500000", "Hiệu lực"});
        modelHoaDon.addRow(new Object[]{"12/2026", "P101", "2500000", "100 - 150", "20 - 25", "2750000", "Chưa thu"});
    }

    // ================= TAB 1: QUẢN LÝ PHÒNG =================
    private JPanel createTabPhong() {
        JTable table = UIHelper.createTable(modelPhong);
        JButton btnThem = new JButton("Thêm phòng");
        JButton btnSua = new JButton("Sửa phòng");
        JButton btnXoa = new JButton("Xóa phòng");

        btnThem.addActionListener(e -> {
            String[] in = UIHelper.showForm(this, "Thêm Phòng Mới",
                    new String[]{"Mã phòng", "Loại phòng", "Giá thuê"}, null);
            if (in != null && !in[0].isEmpty()) {
                modelPhong.addRow(new Object[]{in[0], in[1], in[2], "Trống"});
                capNhatThongKe();
            }
        });

        btnSua.addActionListener(e -> {
            int r = table.getSelectedRow();
            if (r < 0) { msg("Chọn 1 phòng để sửa!"); return; }
            String[] cur = {
                modelPhong.getValueAt(r, 0).toString(),
                modelPhong.getValueAt(r, 1).toString(),
                modelPhong.getValueAt(r, 2).toString()
            };
            String[] in = UIHelper.showForm(this, "Cập Nhật Phòng",
                    new String[]{"Mã phòng", "Loại phòng", "Giá thuê"}, cur);
            if (in != null) {
                modelPhong.setValueAt(in[0], r, 0);
                modelPhong.setValueAt(in[1], r, 1);
                modelPhong.setValueAt(in[2], r, 2);
            }
        });

        btnXoa.addActionListener(e -> {
            int r = table.getSelectedRow();
            if (r < 0) { msg("Chọn 1 phòng để xóa!"); return; }
            if ("Đang thuê".equals(modelPhong.getValueAt(r, 3))) {
                msg("Không thể xóa phòng đang có hợp đồng thuê!");
                return;
            }
            modelPhong.removeRow(r);
            capNhatThongKe();
        });

        return wrapTab(table, btnThem, btnSua, btnXoa);
    }

    // ================= TAB 2: KHÁCH THUÊ & HỢP ĐỒNG =================
    private JPanel createTabHopDong() {
        JTable table = UIHelper.createTable(modelHopDong);
        JButton btnLapHD = new JButton("Lập hợp đồng mới");
        JButton btnThanhLy = new JButton("Thanh lý trả phòng");

        btnLapHD.addActionListener(e -> {
            String[] in = UIHelper.showForm(this, "Lập Hợp Đồng & Nhận Phòng",
                    new String[]{"Mã HĐ", "Mã phòng", "Tên khách đại diện", "SĐT / CCCD", "Số người ở", "Tiền cọc"}, null);
            if (in == null || in[0].isEmpty()) return;

            int roomRow = findRoomRow(in[1]);
            if (roomRow < 0 || !"Trống".equals(modelPhong.getValueAt(roomRow, 3))) {
                msg("Mã phòng không tồn tại hoặc đang có người thuê!");
                return;
            }
            modelHopDong.addRow(new Object[]{in[0], in[1], in[2], in[3], in[4], in[5], "Hiệu lực"});
            modelPhong.setValueAt("Đang thuê", roomRow, 3); // Tự động đổi trạng thái phòng
            capNhatThongKe();
        });

        btnThanhLy.addActionListener(e -> {
            int r = table.getSelectedRow();
            if (r < 0) { msg("Chọn hợp đồng cần thanh lý!"); return; }
            modelHopDong.setValueAt("Đã thanh lý", r, 6);
            int roomRow = findRoomRow(modelHopDong.getValueAt(r, 1).toString());
            if (roomRow >= 0) modelPhong.setValueAt("Trống", roomRow, 3); // Trả phòng về Trống
            capNhatThongKe();
        });

        return wrapTab(table, btnLapHD, btnThanhLy);
    }

    // ================= TAB 3: ĐIỆN NƯỚC & HÓA ĐƠN =================
    private JPanel createTabHoaDon() {
        JTable table = UIHelper.createTable(modelHoaDon);
        JButton btnTaoHD = new JButton("Chốt điện nước & Tính tiền");
        JButton btnThuTien = new JButton("Xác nhận đã thu tiền");

        btnTaoHD.addActionListener(e -> {
            String[] in = UIHelper.showForm(this, "Chốt Chỉ Số (Điện 3.5k/số, Nước 15k/khối)",
                    new String[]{"Kỳ (MM/YYYY)", "Mã phòng", "Điện cũ", "Điện mới", "Nước cũ", "Nước mới", "Phí dịch vụ"},
                    new String[]{"12/2026", "", "0", "0", "0", "0", "100000"});
            if (in == null) return;

            int roomRow = findRoomRow(in[1]);
            if (roomRow < 0) { msg("Không tìm thấy mã phòng!"); return; }

            try {
                long giaPhong = Long.parseLong(modelPhong.getValueAt(roomRow, 2).toString());
                int dCu = Integer.parseInt(in[2]), dMoi = Integer.parseInt(in[3]);
                int nCu = Integer.parseInt(in[4]), nMoi = Integer.parseInt(in[5]);
                long dv = Long.parseLong(in[6]);

                if (dMoi < dCu || nMoi < nCu) { msg("Chỉ số mới phải >= chỉ số cũ!"); return; }

                long tong = giaPhong + (dMoi - dCu) * 3500L + (nMoi - nCu) * 15000L + dv;
                modelHoaDon.addRow(new Object[]{
                        in[0], in[1], giaPhong, dCu + " - " + dMoi, nCu + " - " + nMoi, tong, "Chưa thu"
                });
                capNhatThongKe();
            } catch (NumberFormatException ex) {
                msg("Vui lòng nhập đúng định dạng số!");
            }
        });

        btnThuTien.addActionListener(e -> {
            int r = table.getSelectedRow();
            if (r < 0) { msg("Chọn hóa đơn cần xác nhận!"); return; }
            modelHoaDon.setValueAt("Đã thu", r, 6);
            capNhatThongKe();
        });

        return wrapTab(table, btnTaoHD, btnThuTien);
    }

    // ================= TAB 4: THỐNG KÊ TỰ ĐỘNG =================
    private JPanel createTabThongKe() {
        JPanel p = new JPanel(new BorderLayout());
        lblThongKe.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        p.add(lblThongKe, BorderLayout.CENTER);
        return p;
    }

    private void capNhatThongKe() {
        int tongPhong = modelPhong.getRowCount(), dangThue = 0;
        for (int i = 0; i < tongPhong; i++) {
            if ("Đang thuê".equals(modelPhong.getValueAt(i, 3))) dangThue++;
        }
        long daThu = 0, chuaThu = 0;
        for (int i = 0; i < modelHoaDon.getRowCount(); i++) {
            long tien = Long.parseLong(modelHoaDon.getValueAt(i, 5).toString());
            if ("Đã thu".equals(modelHoaDon.getValueAt(i, 6))) daThu += tien;
            else chuaThu += tien;
        }
        lblThongKe.setText(String.format(
                "<html><div style='line-height:2.0;'>"
                + "<h2>BÁO CÁO TỔNG HỢP HỆ THỐNG</h2>"
                + "• <b>Tình trạng phòng:</b> Đang thuê %d / %d phòng (Trống: %d)<br>"
                + "• <b>Doanh thu đã thu:</b> <font color='green'>%,d VNĐ</font><br>"
                + "• <b>Công nợ chưa thu:</b> <font color='red'>%,d VNĐ</font>"
                + "</div></html>",
                dangThue, tongPhong, (tongPhong - dangThue), daThu, chuaThu));
    }

    private JPanel wrapTab(JTable table, JButton... buttons) {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        for (JButton b : buttons) bar.add(b);
        panel.add(bar, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private int findRoomRow(String maPhong) {
        for (int i = 0; i < modelPhong.getRowCount(); i++) {
            if (modelPhong.getValueAt(i, 0).toString().equalsIgnoreCase(maPhong)) return i;
        }
        return -1;
    }

    private void msg(String text) {
        JOptionPane.showMessageDialog(this, text);
    }
}
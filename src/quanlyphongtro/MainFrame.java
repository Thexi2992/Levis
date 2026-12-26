package quanlyphongtro;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Cửa sổ chính của ứng dụng — chỉ xử lý giao diện và kiểm tra nhập liệu,
 * toàn bộ SQL được gọi qua QuanLyDAO.
 */
public final class MainFrame extends JFrame {
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter KY_FORMAT = DateTimeFormatter.ofPattern("MM/yyyy");

    private final transient QuanLyDAO dao = new QuanLyDAO();
    private final boolean laChuTro;

    // Danh sách đối tượng khớp 1-1 với từng dòng trên JTable
    private transient List<Phong> dsPhong = new ArrayList<>();
    private transient List<HopDong> dsHopDong = new ArrayList<>();
    private transient List<HoaDon> dsHoaDon = new ArrayList<>();

    private final DefaultTableModel modelPhong = new DefaultTableModel(
            new String[]{"Mã phòng", "Loại phòng", "Giá thuê (VNĐ)", "Trạng thái"}, 0);
    private final DefaultTableModel modelHopDong = new DefaultTableModel(
            new String[]{"Mã HĐ", "Mã phòng", "Khách đại diện", "SĐT / CCCD", "Ở ghép", "Tiền cọc (VNĐ)", "Trạng thái"}, 0);
    private final DefaultTableModel modelHoaDon = new DefaultTableModel(
            new String[]{"ID", "Kỳ", "Mã phòng", "Tiền phòng (VNĐ)", "Điện (Cũ-Mới)", "Nước (Cũ-Mới)", "Tổng tiền (VNĐ)", "Trạng thái"}, 0);
    private final DefaultTableModel modelThongKe = new DefaultTableModel(
            new String[]{"Kỳ", "Số HĐ", "Đã thu (VNĐ)", "Chưa thu (VNĐ)"}, 0);

    // Bộ lọc của từng tab
    private final JTextField txtTimPhong = new JTextField(14);
    private final JComboBox<String> cboLocPhong = new JComboBox<>(new String[]{"Tất cả", "Trống", "Đang thuê"});
    private final JTextField txtTimHD = new JTextField(14);
    private final JComboBox<String> cboLocHD = new JComboBox<>(new String[]{"Tất cả", "Hiệu lực", "Đã thanh lý"});
    private final JTextField txtTimHoaDon = new JTextField(14);
    private final JComboBox<String> cboLocHoaDon = new JComboBox<>(new String[]{"Tất cả", "Chưa thu", "Đã thu"});

    private final JLabel lblThongKe = new JLabel("", SwingConstants.CENTER);

    public MainFrame(String user, String role) {
        this.laChuTro = "CHU_TRO".equals(role);

        setTitle("Quản Lý Phòng Trọ - Người dùng: " + user + " [" + role + "]");
        setSize(980, 580);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Thanh trên cùng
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

        // Hệ thống Tab
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("1. Phòng trọ", createTabPhong());
        tabs.addTab("2. Khách thuê & Hợp đồng", createTabHopDong());
        tabs.addTab("3. Điện nước & Hóa đơn", createTabHoaDon());
        if (laChuTro) {
            tabs.addTab("4. Thống kê doanh thu", createTabThongKe());
        }
        add(tabs, BorderLayout.CENTER);

        loadPhong();
        loadHopDong();
        loadHoaDon();
        refreshThongKeNeuCan();
    }

    // ================= TẢI DỮ LIỆU THEO TỪNG BẢNG =================

    private void loadPhong() {
        try {
            String trangThai = String.valueOf(cboLocPhong.getSelectedItem());
            dsPhong = dao.layDanhSachPhong(txtTimPhong.getText(), trangThai);
            modelPhong.setRowCount(0);
            for (Phong p : dsPhong) {
                modelPhong.addRow(p.toRow());
            }
        } catch (SQLException e) {
            msg("Lỗi tải danh sách phòng: " + e.getMessage());
        }
    }

    private void loadHopDong() {
        try {
            String trangThai = String.valueOf(cboLocHD.getSelectedItem());
            dsHopDong = dao.layDanhSachHopDong(txtTimHD.getText(), trangThai);
            modelHopDong.setRowCount(0);
            for (HopDong hd : dsHopDong) {
                modelHopDong.addRow(hd.toRow());
            }
        } catch (SQLException e) {
            msg("Lỗi tải hợp đồng: " + e.getMessage());
        }
    }

    private void loadHoaDon() {
        try {
            String trangThai = String.valueOf(cboLocHoaDon.getSelectedItem());
            dsHoaDon = dao.layDanhSachHoaDon(txtTimHoaDon.getText(), trangThai);
            modelHoaDon.setRowCount(0);
            for (HoaDon hd : dsHoaDon) {
                modelHoaDon.addRow(hd.toRow());
            }
        } catch (SQLException e) {
            msg("Lỗi tải hóa đơn: " + e.getMessage());
        }
    }

    private void refreshThongKeNeuCan() {
        if (laChuTro) {
            capNhatThongKe();
        }
    }

    // ================= TAB 1: QUẢN LÝ PHÒNG =================

    private JPanel createTabPhong() {
        JTable table = UIHelper.createTable(modelPhong);
        JButton btnThem = new JButton("Thêm phòng");
        JButton btnSua = new JButton("Sửa phòng");
        JButton btnXoa = new JButton("Xóa phòng");

        // Chỉ chủ trọ mới được thêm/sửa/xóa phòng
        btnThem.setEnabled(laChuTro);
        btnSua.setEnabled(laChuTro);
        btnXoa.setEnabled(laChuTro);

        btnThem.addActionListener(e -> {
            String[] in = UIHelper.showForm(this, "Thêm Phòng Mới",
                    new String[]{"Mã phòng", "Loại phòng", "Giá thuê"}, null);
            if (in == null) return;
            if (in[0].isEmpty() || in[1].isEmpty()) {
                msg("Mã phòng và loại phòng không được để trống!");
                return;
            }
            try {
                long gia = Long.parseLong(in[2]);
                if (gia <= 0) {
                    msg("Giá thuê phải lớn hơn 0!");
                    return;
                }
                dao.themPhong(in[0], in[1], gia);
                loadPhong();
                refreshThongKeNeuCan();
            } catch (NumberFormatException ex) {
                msg("Giá thuê phải là số nguyên hợp lệ!");
            } catch (SQLException ex) {
                msg("Lỗi thêm phòng: " + ex.getMessage());
            }
        });

        btnSua.addActionListener(e -> {
            int r = table.getSelectedRow();
            if (r < 0) { msg("Chọn 1 phòng để sửa!"); return; }
            Phong p = dsPhong.get(r);
            String[] cur = {p.getMaPhong(), p.getLoaiPhong(), String.valueOf(p.getGiaThue())};
            boolean[] readOnly = {true, false, false}; // Khóa ô mã phòng
            String[] in = UIHelper.showForm(this, "Cập Nhật Phòng",
                    new String[]{"Mã phòng", "Loại phòng", "Giá thuê"}, cur, readOnly);
            if (in == null) return;
            if (in[1].isEmpty()) {
                msg("Loại phòng không được để trống!");
                return;
            }
            try {
                long gia = Long.parseLong(in[2]);
                if (gia <= 0) {
                    msg("Giá thuê phải lớn hơn 0!");
                    return;
                }
                dao.suaPhong(p.getMaPhong(), in[1], gia);
                loadPhong();
            } catch (NumberFormatException ex) {
                msg("Giá thuê phải là số nguyên hợp lệ!");
            } catch (SQLException ex) {
                msg("Lỗi cập nhật phòng: " + ex.getMessage());
            }
        });

        btnXoa.addActionListener(e -> {
            int r = table.getSelectedRow();
            if (r < 0) { msg("Chọn 1 phòng để xóa!"); return; }
            Phong p = dsPhong.get(r);
            if (!p.isTrong()) {
                msg("Không thể xóa phòng đang có người thuê!");
                return;
            }
            if (!UIHelper.confirm(this, "Bạn có chắc muốn xóa phòng " + p.getMaPhong() + "?")) {
                return;
            }
            try {
                dao.xoaPhong(p.getMaPhong());
                loadPhong();
                refreshThongKeNeuCan();
            } catch (SQLException ex) {
                msg("Lỗi xóa phòng (có thể đã có dữ liệu hợp đồng/hóa đơn cũ): " + ex.getMessage());
            }
        });

        JPanel filterBar = buildFilterBar(txtTimPhong, cboLocPhong, this::loadPhong);
        return wrapTab(table, filterBar, btnThem, btnSua, btnXoa);
    }

    // ================= TAB 2: KHÁCH THUÊ & HỢP ĐỒNG =================

    private JPanel createTabHopDong() {
        JTable table = UIHelper.createTable(modelHopDong);
        JButton btnLapHD = new JButton("Lập hợp đồng mới");
        JButton btnSuaHD = new JButton("Sửa SĐT / Ở ghép");
        JButton btnThanhLy = new JButton("Thanh lý trả phòng");

        btnLapHD.addActionListener(e -> {
            String[] in = UIHelper.showForm(this, "Lập Hợp Đồng & Nhận Phòng",
                    new String[]{"Mã HĐ", "Mã phòng", "Tên khách đại diện", "SĐT / CCCD", "Số người ở", "Tiền cọc"}, null);
            if (in == null) return;
            if (in[0].isEmpty() || in[1].isEmpty() || in[2].isEmpty() || in[3].isEmpty()) {
                msg("Mã HĐ, mã phòng, tên khách và SĐT/CCCD không được để trống!");
                return;
            }
            try {
                long tienCoc = Long.parseLong(in[5]);
                if (tienCoc < 0) {
                    msg("Tiền cọc phải >= 0!");
                    return;
                }
                Phong phong = dao.timPhong(in[1]);
                if (phong == null || !phong.isTrong()) {
                    msg("Mã phòng không tồn tại hoặc đang có người thuê!");
                    return;
                }
                dao.lapHopDong(in[0], phong.getMaPhong(), in[2], in[3], in[4], tienCoc);
                loadHopDong();
                loadPhong();
                refreshThongKeNeuCan();
            } catch (NumberFormatException ex) {
                msg("Tiền cọc phải là số nguyên hợp lệ!");
            } catch (SQLException ex) {
                msg("Lỗi lập hợp đồng: " + ex.getMessage());
            }
        });

        btnSuaHD.addActionListener(e -> {
            int r = table.getSelectedRow();
            if (r < 0) { msg("Chọn hợp đồng cần sửa!"); return; }
            HopDong hd = dsHopDong.get(r);
            String[] cur = {hd.getMaHD(), hd.getSdtCccd(), hd.getOGhep()};
            boolean[] readOnly = {true, false, false};
            String[] in = UIHelper.showForm(this, "Cập Nhật Thông Tin Hợp Đồng",
                    new String[]{"Mã HĐ", "SĐT / CCCD", "Số người ở"}, cur, readOnly);
            if (in == null) return;
            if (in[1].isEmpty()) {
                msg("SĐT / CCCD không được để trống!");
                return;
            }
            try {
                dao.suaHopDong(hd.getMaHD(), in[1], in[2]);
                loadHopDong();
            } catch (SQLException ex) {
                msg("Lỗi cập nhật hợp đồng: " + ex.getMessage());
            }
        });

        btnThanhLy.addActionListener(e -> {
            int r = table.getSelectedRow();
            if (r < 0) { msg("Chọn hợp đồng cần thanh lý!"); return; }
            HopDong hd = dsHopDong.get(r);
            if (!hd.isHieuLuc()) {
                msg("Hợp đồng này đã được thanh lý!");
                return;
            }
            try {
                if (dao.coHoaDonChuaThu(hd.getMaPhong())) {
                    msg("Phòng " + hd.getMaPhong() + " vẫn còn hóa đơn 'Chưa thu', chưa thể thanh lý!");
                    return;
                }
                if (!UIHelper.confirm(this, "Xác nhận thanh lý hợp đồng " + hd.getMaHD()
                        + " và trả phòng " + hd.getMaPhong() + "?")) {
                    return;
                }
                dao.thanhLyHopDong(hd.getMaHD(), hd.getMaPhong());
                loadHopDong();
                loadPhong();
                refreshThongKeNeuCan();
            } catch (SQLException ex) {
                msg("Lỗi thanh lý hợp đồng: " + ex.getMessage());
            }
        });

        JPanel filterBar = buildFilterBar(txtTimHD, cboLocHD, this::loadHopDong);
        return wrapTab(table, filterBar, btnLapHD, btnSuaHD, btnThanhLy);
    }

    // ================= TAB 3: ĐIỆN NƯỚC & HÓA ĐƠN =================

    private JPanel createTabHoaDon() {
        JTable table = UIHelper.createTable(modelHoaDon);
        JButton btnTaoHD = new JButton("Chốt điện nước & Tính tiền");
        JButton btnPhieuThu = new JButton("Xem phiếu thu");
        JButton btnThuTien = new JButton("Xác nhận đã thu tiền");
        JButton btnXoaHD = new JButton("Xóa hóa đơn");

        btnTaoHD.addActionListener(e -> {
            String kyMacDinh = YearMonth.now().format(KY_FORMAT);
            String[] in = UIHelper.showForm(this, "Chốt Chỉ Số (Điện 3.5k/số, Nước 15k/khối)",
                    new String[]{"Kỳ (MM/YYYY)", "Mã phòng", "Điện cũ", "Điện mới", "Nước cũ", "Nước mới", "Phí dịch vụ"},
                    new String[]{kyMacDinh, "", "0", "0", "0", "0", "100000"});
            if (in == null) return;
            if (in[0].isEmpty() || in[1].isEmpty()) {
                msg("Kỳ và mã phòng không được để trống!");
                return;
            }
            try {
                int dCu = Integer.parseInt(in[2]);
                int dMoi = Integer.parseInt(in[3]);
                int nCu = Integer.parseInt(in[4]);
                int nMoi = Integer.parseInt(in[5]);
                long dv = Long.parseLong(in[6]);
                if (dCu < 0 || dMoi < 0 || nCu < 0 || nMoi < 0 || dv < 0) {
                    msg("Chỉ số điện, nước và phí dịch vụ không được âm!");
                    return;
                }
                if (dMoi < dCu || nMoi < nCu) {
                    msg("Chỉ số mới phải >= chỉ số cũ!");
                    return;
                }
                Phong phong = dao.timPhong(in[1]);
                if (phong == null) {
                    msg("Không tìm thấy mã phòng!");
                    return;
                }
                if (phong.isTrong()) {
                    msg("Phòng " + phong.getMaPhong() + " đang trống, không thể chốt điện nước!");
                    return;
                }
                if (dao.daCoHoaDonKy(phong.getMaPhong(), in[0])) {
                    msg("Phòng " + phong.getMaPhong() + " đã có hóa đơn kỳ " + in[0] + "!");
                    return;
                }
                long tong = HoaDon.tinhTongTien(phong.getGiaThue(), dCu, dMoi, nCu, nMoi, dv);
                dao.themHoaDon(in[0], phong.getMaPhong(), phong.getGiaThue(),
                        dCu + " - " + dMoi, nCu + " - " + nMoi, tong);
                loadHoaDon();
                refreshThongKeNeuCan();
            } catch (NumberFormatException ex) {
                msg("Vui lòng nhập đúng định dạng số!");
            } catch (SQLException ex) {
                msg("Lỗi lưu hóa đơn: " + ex.getMessage());
            }
        });

        btnPhieuThu.addActionListener(e -> {
            int r = table.getSelectedRow();
            if (r < 0) { msg("Chọn hóa đơn cần xem phiếu thu!"); return; }
            HoaDon hd = dsHoaDon.get(r);
            JTextArea area = new JTextArea(hd.taoPhieuThu());
            area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
            area.setEditable(false);
            area.setOpaque(false);
            JOptionPane.showMessageDialog(this, area, "Phiếu thu #" + hd.getId(), JOptionPane.PLAIN_MESSAGE);
        });

        btnThuTien.addActionListener(e -> {
            int r = table.getSelectedRow();
            if (r < 0) { msg("Chọn hóa đơn cần xác nhận!"); return; }
            HoaDon hd = dsHoaDon.get(r);
            if (hd.isDaThu()) {
                msg("Hóa đơn này đã được thu tiền!");
                return;
            }
            if (!UIHelper.confirm(this, "Xác nhận đã thu " + UIHelper.formatTien(hd.getTongTien())
                    + " VNĐ cho hóa đơn #" + hd.getId() + " (phòng " + hd.getMaPhong() + ")?")) {
                return;
            }
            try {
                dao.xacNhanThuTien(hd.getId());
                loadHoaDon();
                refreshThongKeNeuCan();
            } catch (SQLException ex) {
                msg("Lỗi cập nhật trạng thái thu tiền: " + ex.getMessage());
            }
        });

        btnXoaHD.addActionListener(e -> {
            int r = table.getSelectedRow();
            if (r < 0) { msg("Chọn hóa đơn cần xóa!"); return; }
            HoaDon hd = dsHoaDon.get(r);
            if (hd.isDaThu()) {
                msg("Chỉ được xóa hóa đơn ở trạng thái 'Chưa thu'!");
                return;
            }
            if (!UIHelper.confirm(this, "Bạn có chắc muốn xóa hóa đơn #" + hd.getId()
                    + " kỳ " + hd.getKy() + " của phòng " + hd.getMaPhong() + "?")) {
                return;
            }
            try {
                dao.xoaHoaDon(hd.getId());
                loadHoaDon();
                refreshThongKeNeuCan();
            } catch (SQLException ex) {
                msg("Lỗi xóa hóa đơn: " + ex.getMessage());
            }
        });

        JPanel filterBar = buildFilterBar(txtTimHoaDon, cboLocHoaDon, this::loadHoaDon);
        return wrapTab(table, filterBar, btnTaoHD, btnPhieuThu, btnThuTien, btnXoaHD);
    }

    // ================= TAB 4: THỐNG KÊ DOANH THU =================

    private JPanel createTabThongKe() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        lblThongKe.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        p.add(lblThongKe, BorderLayout.NORTH);

        JTable tblThongKe = UIHelper.createTable(modelThongKe);
        p.add(new JScrollPane(tblThongKe), BorderLayout.CENTER);
        return p;
    }

    private void capNhatThongKe() {
        try {
            List<Phong> allPhong = dao.layDanhSachPhong("", "Tất cả");
            int tongPhong = allPhong.size();
            int dangThue = 0;
            for (Phong p : allPhong) {
                if (!p.isTrong()) {
                    dangThue++;
                }
            }

            long tongCoc = dao.tinhTongTienCocHieuLuc();
            List<Object[]> thongKeKy = dao.layThongKeTheoKy();
            long daThu = 0L;
            long chuaThu = 0L;
            modelThongKe.setRowCount(0);
            for (Object[] row : thongKeKy) {
                long thuKy = (Long) row[2];
                long noKy = (Long) row[3];
                daThu += thuKy;
                chuaThu += noKy;
                modelThongKe.addRow(new Object[]{
                        row[0],
                        row[1],
                        UIHelper.formatTien(thuKy),
                        UIHelper.formatTien(noKy)
                });
            }

            lblThongKe.setText(String.format(
                    "<html><div style='line-height:1.8;'>"
                    + "<h2>BÁO CÁO TỔNG HỢP HỆ THỐNG</h2>"
                    + "• <b>Tình trạng phòng:</b> Đang thuê %d / %d phòng (Trống: %d)<br>"
                    + "• <b>Tổng tiền cọc đang giữ:</b> <font color='#0055aa'>%s VNĐ</font><br>"
                    + "• <b>Doanh thu đã thu:</b> <font color='green'>%s VNĐ</font><br>"
                    + "• <b>Công nợ chưa thu:</b> <font color='red'>%s VNĐ</font>"
                    + "</div></html>",
                    dangThue, tongPhong, (tongPhong - dangThue),
                    UIHelper.formatTien(tongCoc),
                    UIHelper.formatTien(daThu),
                    UIHelper.formatTien(chuaThu)));
        } catch (SQLException e) {
            msg("Lỗi cập nhật thống kê: " + e.getMessage());
        }
    }

    // ================= HÀM DÙNG CHUNG GIAO DIỆN =================

    private JPanel buildFilterBar(JTextField txtSearch, JComboBox<String> cboStatus, Runnable onFilter) {
        JPanel filter = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        filter.add(new JLabel("Tìm:"));
        filter.add(txtSearch);
        filter.add(new JLabel("Trạng thái:"));
        filter.add(cboStatus);
        JButton btnLoc = new JButton("Lọc");
        btnLoc.addActionListener(e -> onFilter.run());
        txtSearch.addActionListener(e -> onFilter.run());
        cboStatus.addActionListener(e -> onFilter.run());
        filter.add(btnLoc);
        return filter;
    }

    private JPanel wrapTab(JTable table, JPanel filterBar, JButton... buttons) {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel top = new JPanel(new BorderLayout(8, 8));
        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        for (JButton b : buttons) {
            btnBar.add(b);
        }
        top.add(btnBar, BorderLayout.WEST);
        top.add(filterBar, BorderLayout.EAST);

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private void msg(String text) {
        JOptionPane.showMessageDialog(this, text);
    }
}

package quanlyphongtro;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Lớp truy cập dữ liệu (DAO) gom toàn bộ câu lệnh SQL và JDBC.
 */
public class QuanLyDAO {

    // Thực thi lệnh INSERT/UPDATE/DELETE đơn
    private void exec(String sql, Object... params) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            ps.executeUpdate();
        }
    }

    // Kiểm tra có tồn tại dòng dữ liệu thỏa điều kiện hay không
    private boolean exists(String sql, Object... params) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // ================= ĐĂNG NHẬP =================

    public String dangNhap(String username, String password) throws SQLException {
        String sql = "SELECT role FROM users WHERE username = ? AND password = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("role");
                }
            }
        }
        return null;
    }

    // ================= PHÒNG TRỌ =================

    public List<Phong> layDanhSachPhong(String tuKhoa, String trangThai) throws SQLException {
        List<Phong> ds = new ArrayList<>();
        String pattern = "%" + (tuKhoa == null ? "" : tuKhoa.trim()) + "%";
        boolean locTatCa = trangThai == null || trangThai.isEmpty() || "Tất cả".equals(trangThai);
        String sql = "SELECT ma_phong, loai_phong, gia_thue, trang_thai FROM phong_tro "
                + "WHERE (ma_phong ILIKE ? OR loai_phong ILIKE ?) "
                + (locTatCa ? "" : "AND trang_thai = ? ")
                + "ORDER BY ma_phong";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            if (!locTatCa) {
                ps.setString(3, trangThai);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ds.add(new Phong(
                            rs.getString("ma_phong"),
                            rs.getString("loai_phong"),
                            rs.getLong("gia_thue"),
                            rs.getString("trang_thai")));
                }
            }
        }
        return ds;
    }

    // Truy vấn trực tiếp một phòng trong DB (không phụ thuộc bộ lọc trên bảng)
    public Phong timPhong(String maPhong) throws SQLException {
        String sql = "SELECT ma_phong, loai_phong, gia_thue, trang_thai FROM phong_tro "
                + "WHERE LOWER(ma_phong) = LOWER(?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maPhong.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Phong(
                            rs.getString("ma_phong"),
                            rs.getString("loai_phong"),
                            rs.getLong("gia_thue"),
                            rs.getString("trang_thai"));
                }
            }
        }
        return null;
    }

    public void themPhong(String maPhong, String loaiPhong, long giaThue) throws SQLException {
        String sql = "INSERT INTO phong_tro (ma_phong, loai_phong, gia_thue, trang_thai) VALUES (?, ?, ?, 'Trống')";
        exec(sql, maPhong, loaiPhong, giaThue);
    }

    public void suaPhong(String maPhong, String loaiPhong, long giaThue) throws SQLException {
        String sql = "UPDATE phong_tro SET loai_phong = ?, gia_thue = ? WHERE ma_phong = ?";
        exec(sql, loaiPhong, giaThue, maPhong);
    }

    public void xoaPhong(String maPhong) throws SQLException {
        String sql = "DELETE FROM phong_tro WHERE ma_phong = ?";
        exec(sql, maPhong);
    }

    // ================= HỢP ĐỒNG =================

    public List<HopDong> layDanhSachHopDong(String tuKhoa, String trangThai) throws SQLException {
        List<HopDong> ds = new ArrayList<>();
        String pattern = "%" + (tuKhoa == null ? "" : tuKhoa.trim()) + "%";
        boolean locTatCa = trangThai == null || trangThai.isEmpty() || "Tất cả".equals(trangThai);
        String sql = "SELECT ma_hd, ma_phong, khach_dai_dien, sdt_cccd, o_ghep, tien_coc, trang_thai FROM hop_dong "
                + "WHERE (ma_hd ILIKE ? OR ma_phong ILIKE ? OR khach_dai_dien ILIKE ? OR sdt_cccd ILIKE ?) "
                + (locTatCa ? "" : "AND trang_thai = ? ")
                + "ORDER BY ma_hd";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            ps.setString(4, pattern);
            if (!locTatCa) {
                ps.setString(5, trangThai);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ds.add(new HopDong(
                            rs.getString("ma_hd"),
                            rs.getString("ma_phong"),
                            rs.getString("khach_dai_dien"),
                            rs.getString("sdt_cccd"),
                            rs.getString("o_ghep"),
                            rs.getLong("tien_coc"),
                            rs.getString("trang_thai")));
                }
            }
        }
        return ds;
    }

    // Transaction: vừa tạo hợp đồng mới vừa đổi trạng thái phòng sang 'Đang thuê'
    public void lapHopDong(String maHD, String maPhong, String khachDaiDien,
                           String sdtCccd, String oGhep, long tienCoc) throws SQLException {
        String sqlInsertHD = "INSERT INTO hop_dong (ma_hd, ma_phong, khach_dai_dien, sdt_cccd, o_ghep, tien_coc, trang_thai) "
                + "VALUES (?, ?, ?, ?, ?, ?, 'Hiệu lực')";
        String sqlUpdatePhong = "UPDATE phong_tro SET trang_thai = 'Đang thuê' WHERE ma_phong = ?";

        Connection conn = DatabaseConnection.getConnection();
        try {
            conn.setAutoCommit(false);
            try (PreparedStatement ps1 = conn.prepareStatement(sqlInsertHD);
                 PreparedStatement ps2 = conn.prepareStatement(sqlUpdatePhong)) {
                ps1.setString(1, maHD);
                ps1.setString(2, maPhong);
                ps1.setString(3, khachDaiDien);
                ps1.setString(4, sdtCccd);
                ps1.setString(5, oGhep);
                ps1.setLong(6, tienCoc);
                ps1.executeUpdate();

                ps2.setString(1, maPhong);
                ps2.executeUpdate();
                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        } finally {
            conn.setAutoCommit(true);
            conn.close();
        }
    }

    public void suaHopDong(String maHD, String sdtCccd, String oGhep) throws SQLException {
        String sql = "UPDATE hop_dong SET sdt_cccd = ?, o_ghep = ? WHERE ma_hd = ?";
        exec(sql, sdtCccd, oGhep, maHD);
    }

    // Transaction: vừa chuyển hợp đồng sang 'Đã thanh lý' vừa trả phòng về 'Trống'
    public void thanhLyHopDong(String maHD, String maPhong) throws SQLException {
        String sqlHD = "UPDATE hop_dong SET trang_thai = 'Đã thanh lý' WHERE ma_hd = ?";
        String sqlPhong = "UPDATE phong_tro SET trang_thai = 'Trống' WHERE ma_phong = ?";

        Connection conn = DatabaseConnection.getConnection();
        try {
            conn.setAutoCommit(false);
            try (PreparedStatement ps1 = conn.prepareStatement(sqlHD);
                 PreparedStatement ps2 = conn.prepareStatement(sqlPhong)) {
                ps1.setString(1, maHD);
                ps1.executeUpdate();

                ps2.setString(1, maPhong);
                ps2.executeUpdate();
                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        } finally {
            conn.setAutoCommit(true);
            conn.close();
        }
    }

    public boolean coHoaDonChuaThu(String maPhong) throws SQLException {
        String sql = "SELECT 1 FROM hoa_don WHERE ma_phong = ? AND trang_thai = 'Chưa thu'";
        return exists(sql, maPhong);
    }

    // ================= HÓA ĐƠN =================

    public List<HoaDon> layDanhSachHoaDon(String tuKhoa, String trangThai) throws SQLException {
        List<HoaDon> ds = new ArrayList<>();
        String pattern = "%" + (tuKhoa == null ? "" : tuKhoa.trim()) + "%";
        boolean locTatCa = trangThai == null || trangThai.isEmpty() || "Tất cả".equals(trangThai);
        String sql = "SELECT id, ky, ma_phong, tien_phong, dien_chi_so, nuoc_chi_so, tong_tien, trang_thai FROM hoa_don "
                + "WHERE (ky ILIKE ? OR ma_phong ILIKE ?) "
                + (locTatCa ? "" : "AND trang_thai = ? ")
                + "ORDER BY id DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            if (!locTatCa) {
                ps.setString(3, trangThai);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ds.add(new HoaDon(
                            rs.getInt("id"),
                            rs.getString("ky"),
                            rs.getString("ma_phong"),
                            rs.getLong("tien_phong"),
                            rs.getString("dien_chi_so"),
                            rs.getString("nuoc_chi_so"),
                            rs.getLong("tong_tien"),
                            rs.getString("trang_thai")));
                }
            }
        }
        return ds;
    }

    public boolean daCoHoaDonKy(String maPhong, String ky) throws SQLException {
        String sql = "SELECT 1 FROM hoa_don WHERE ma_phong = ? AND ky = ?";
        return exists(sql, maPhong, ky);
    }

    public void themHoaDon(String ky, String maPhong, long tienPhong,
                           String dienChiSo, String nuocChiSo, long tongTien) throws SQLException {
        String sql = "INSERT INTO hoa_don (ky, ma_phong, tien_phong, dien_chi_so, nuoc_chi_so, tong_tien, trang_thai) "
                + "VALUES (?, ?, ?, ?, ?, ?, 'Chưa thu')";
        exec(sql, ky, maPhong, tienPhong, dienChiSo, nuocChiSo, tongTien);
    }

    public void xacNhanThuTien(int idHoaDon) throws SQLException {
        String sql = "UPDATE hoa_don SET trang_thai = 'Đã thu' WHERE id = ?";
        exec(sql, idHoaDon);
    }

    public void xoaHoaDon(int idHoaDon) throws SQLException {
        String sql = "DELETE FROM hoa_don WHERE id = ?";
        exec(sql, idHoaDon);
    }

    // ================= THỐNG KÊ =================

    // Trả về danh sách dòng thống kê: Kỳ | Số HĐ | Đã thu | Chưa thu
    public List<Object[]> layThongKeTheoKy() throws SQLException {
        List<Object[]> ds = new ArrayList<>();
        String sql = "SELECT ky, COUNT(*) AS so_hd, "
                + "COALESCE(SUM(CASE WHEN trang_thai = 'Đã thu' THEN tong_tien ELSE 0 END), 0) AS da_thu, "
                + "COALESCE(SUM(CASE WHEN trang_thai = 'Chưa thu' THEN tong_tien ELSE 0 END), 0) AS chua_thu "
                + "FROM hoa_don GROUP BY ky ORDER BY ky DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ds.add(new Object[]{
                        rs.getString("ky"),
                        rs.getInt("so_hd"),
                        rs.getLong("da_thu"),
                        rs.getLong("chua_thu")
                });
            }
        }
        return ds;
    }

    public long tinhTongTienCocHieuLuc() throws SQLException {
        String sql = "SELECT COALESCE(SUM(tien_coc), 0) AS tong_coc FROM hop_dong WHERE trang_thai = 'Hiệu lực'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getLong("tong_coc");
            }
        }
        return 0L;
    }
}

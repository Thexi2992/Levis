package quanlyphongtro;

/**
 * Đại diện cho một hóa đơn điện nước trong bảng hoa_don.
 */
public class HoaDon {
    public static final long GIA_DIEN = 3500L;
    public static final long GIA_NUOC = 15000L;

    private final int id;
    private final String ky;
    private final String maPhong;
    private final long tienPhong;
    private final String dienChiSo;
    private final String nuocChiSo;
    private final long tongTien;
    private final String trangThai;

    public HoaDon(int id, String ky, String maPhong, long tienPhong,
                  String dienChiSo, String nuocChiSo, long tongTien, String trangThai) {
        this.id = id;
        this.ky = ky;
        this.maPhong = maPhong;
        this.tienPhong = tienPhong;
        this.dienChiSo = dienChiSo;
        this.nuocChiSo = nuocChiSo;
        this.tongTien = tongTien;
        this.trangThai = trangThai;
    }

    public int getId() { return id; }
    public String getKy() { return ky; }
    public String getMaPhong() { return maPhong; }
    public long getTienPhong() { return tienPhong; }
    public String getDienChiSo() { return dienChiSo; }
    public String getNuocChiSo() { return nuocChiSo; }
    public long getTongTien() { return tongTien; }
    public String getTrangThai() { return trangThai; }

    public boolean isDaThu() {
        return "Đã thu".equals(trangThai);
    }

    // Tính tổng tiền hóa đơn theo đơn giá điện, nước cố định
    public static long tinhTongTien(long giaPhong, int dienCu, int dienMoi,
                                    int nuocCu, int nuocMoi, long phiDichVu) {
        return giaPhong + (dienMoi - dienCu) * GIA_DIEN + (nuocMoi - nuocCu) * GIA_NUOC + phiDichVu;
    }

    // Tạo nội dung phiếu thu chỉ từ các khoản đang lưu trong DB
    public String taoPhieuThu() {
        return "PHIẾU THU TIỀN PHÒNG TRỌ\n"
                + "-----------------------------\n"
                + "Mã hóa đơn : #" + id + "\n"
                + "Kỳ thu     : " + ky + "\n"
                + "Mã phòng   : " + maPhong + "\n"
                + "Tiền phòng : " + UIHelper.formatTien(tienPhong) + " VNĐ\n"
                + "Chỉ số điện: " + dienChiSo + "\n"
                + "Chỉ số nước: " + nuocChiSo + "\n"
                + "-----------------------------\n"
                + "TỔNG TIỀN  : " + UIHelper.formatTien(tongTien) + " VNĐ\n"
                + "Trạng thái : " + trangThai;
    }

    public Object[] toRow() {
        return new Object[]{id, ky, maPhong, UIHelper.formatTien(tienPhong),
                dienChiSo, nuocChiSo, UIHelper.formatTien(tongTien), trangThai};
    }
}

package quanlyphongtro;

/**
 * Đại diện cho một phòng trọ trong bảng phong_tro.
 */
public class Phong {
    private final String maPhong;
    private final String loaiPhong;
    private final long giaThue;
    private final String trangThai;

    public Phong(String maPhong, String loaiPhong, long giaThue, String trangThai) {
        this.maPhong = maPhong;
        this.loaiPhong = loaiPhong;
        this.giaThue = giaThue;
        this.trangThai = trangThai;
    }

    public String getMaPhong() { return maPhong; }
    public String getLoaiPhong() { return loaiPhong; }
    public long getGiaThue() { return giaThue; }
    public String getTrangThai() { return trangThai; }

    public boolean isTrong() {
        return "Trống".equals(trangThai);
    }

    public Object[] toRow() {
        return new Object[]{maPhong, loaiPhong, UIHelper.formatTien(giaThue), trangThai};
    }
}

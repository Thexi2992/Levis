package quanlyphongtro;

/**
 * Đại diện cho một hợp đồng thuê phòng trong bảng hop_dong.
 */
public class HopDong {
    private final String maHD;
    private final String maPhong;
    private final String khachDaiDien;
    private final String sdtCccd;
    private final String oGhep;
    private final long tienCoc;
    private final String trangThai;

    public HopDong(String maHD, String maPhong, String khachDaiDien, String sdtCccd,
                   String oGhep, long tienCoc, String trangThai) {
        this.maHD = maHD;
        this.maPhong = maPhong;
        this.khachDaiDien = khachDaiDien;
        this.sdtCccd = sdtCccd;
        this.oGhep = oGhep;
        this.tienCoc = tienCoc;
        this.trangThai = trangThai;
    }

    public String getMaHD() { return maHD; }
    public String getMaPhong() { return maPhong; }
    public String getKhachDaiDien() { return khachDaiDien; }
    public String getSdtCccd() { return sdtCccd; }
    public String getOGhep() { return oGhep; }
    public long getTienCoc() { return tienCoc; }
    public String getTrangThai() { return trangThai; }

    public boolean isHieuLuc() {
        return "Hiệu lực".equals(trangThai);
    }

    public Object[] toRow() {
        return new Object[]{maHD, maPhong, khachDaiDien, sdtCccd, oGhep, UIHelper.formatTien(tienCoc), trangThai};
    }
}

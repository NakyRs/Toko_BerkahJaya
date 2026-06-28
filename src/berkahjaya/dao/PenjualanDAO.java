package berkahjaya.dao;

import berkahjaya.model.DetailPenjualan;
import berkahjaya.model.Penjualan;
import berkahjaya.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PenjualanDAO {
    private Connection conn;
    private BarangDAO barangDAO;

    public PenjualanDAO() {
        this.conn = DBConnection.getConnection();
        this.barangDAO = new BarangDAO();
    }

    /** Generate nomor faktur otomatis: INV-YYYYMMDD-NNN */
    public String generateNoFaktur() {
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyyMMdd");
        String today = sdf.format(new java.util.Date());
        String prefix = "INV-" + today + "-";
        String sql = "SELECT no_faktur FROM tb_penjualan WHERE no_faktur LIKE ? ORDER BY no_faktur DESC LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, prefix + "%");
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                String last = rs.getString(1);
                int num = Integer.parseInt(last.substring(last.lastIndexOf('-') + 1)) + 1;
                return prefix + String.format("%03d", num);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return prefix + "001";
    }

    /**
     * Simpan transaksi penjualan beserta detail.
     * Menggunakan database transaction agar atomic.
     */
    public boolean simpanTransaksi(Penjualan penjualan) {
        String sqlJual   = "INSERT INTO tb_penjualan (no_faktur,tgl_transaksi,id_customer,total_bayar,uang_bayar,kembalian,id_user) VALUES(?,DATE('now'),?,?,?,?,?)";
        String sqlDetail = "INSERT INTO tb_detail_penjualan (id_jual,id_barang,harga_satuan,jumlah_beli,subtotal) VALUES(?,?,?,?,?)";
        try {
            conn.setAutoCommit(false);

            // 1. Insert header penjualan
            PreparedStatement psJual = conn.prepareStatement(sqlJual, Statement.RETURN_GENERATED_KEYS);
            psJual.setString(1, penjualan.getNoFaktur());
            psJual.setString(2, penjualan.getIdCustomer());
            psJual.setDouble(3, penjualan.getTotalBayar());
            psJual.setDouble(4, penjualan.getUangBayar());
            psJual.setDouble(5, penjualan.getKembalian());
            psJual.setInt(6, penjualan.getIdUser());
            psJual.executeUpdate();

            ResultSet keys = psJual.getGeneratedKeys();
            if (!keys.next()) { conn.rollback(); return false; }
            int idJual = keys.getInt(1);

            // 2. Insert detail & kurangi stok
            PreparedStatement psDetail = conn.prepareStatement(sqlDetail);
            for (DetailPenjualan d : penjualan.getDetails()) {
                // Cek & kurangi stok (throw jika tidak cukup)
                if (!barangDAO.kurangiStok(d.getIdBarang(), d.getJumlahBeli(), conn)) {
                    conn.rollback();
                    throw new RuntimeException("Stok tidak mencukupi untuk: " + d.getNamaBarang());
                }
                psDetail.setInt(1, idJual);
                psDetail.setString(2, d.getIdBarang());
                psDetail.setDouble(3, d.getHargaSatuan());
                psDetail.setInt(4, d.getJumlahBeli());
                psDetail.setDouble(5, d.getSubtotal());
                psDetail.addBatch();
            }
            psDetail.executeBatch();

            conn.commit();
            conn.setAutoCommit(true);
            return true;
        } catch (RuntimeException re) {
            try { conn.rollback(); conn.setAutoCommit(true); } catch (SQLException ex) { ex.printStackTrace(); }
            throw re;
        } catch (SQLException e) {
            try { conn.rollback(); conn.setAutoCommit(true); } catch (SQLException ex) { ex.printStackTrace(); }
            e.printStackTrace();
            return false;
        }
    }

    /** Laporan semua penjualan */
    public List<Penjualan> getLaporan() {
        List<Penjualan> list = new ArrayList<>();
        String sql = "SELECT p.*, c.nama_customer, u.nama_lengkap " +
                     "FROM tb_penjualan p " +
                     "JOIN tb_customer c ON p.id_customer=c.id_customer " +
                     "JOIN tb_user u ON p.id_user=u.id_user " +
                     "ORDER BY p.tgl_transaksi DESC, p.id_jual DESC";
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Penjualan p = new Penjualan();
                p.setIdJual(rs.getInt("id_jual"));
                p.setNoFaktur(rs.getString("no_faktur"));
                String tgl = rs.getString("tgl_transaksi");
                p.setTglTransaksi(java.sql.Date.valueOf(tgl));
                // p.setTglTransaksi(rs.getDate("tgl_transaksi"));
                p.setIdCustomer(rs.getString("id_customer"));
                p.setNamaCustomer(rs.getString("nama_customer"));
                p.setTotalBayar(rs.getDouble("total_bayar"));
                p.setIdUser(rs.getInt("id_user"));
                p.setNamaUser(rs.getString("nama_lengkap"));
                try { p.setUangBayar(rs.getDouble("uang_bayar")); } catch (Exception ignored) {}
                try { p.setKembalian(rs.getDouble("kembalian"));  } catch (Exception ignored) {}
                list.add(p);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    /** Detail item dari satu faktur */
    public List<DetailPenjualan> getDetail(int idJual) {
        List<DetailPenjualan> list = new ArrayList<>();
        String sql = "SELECT d.*, b.nama_barang, b.satuan FROM tb_detail_penjualan d " +
                     "JOIN tb_barang b ON d.id_barang=b.id_barang WHERE d.id_jual=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idJual);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                DetailPenjualan d = new DetailPenjualan();
                d.setIdDetail(rs.getInt("id_detail"));
                d.setIdJual(idJual);
                d.setIdBarang(rs.getString("id_barang"));
                d.setNamaBarang(rs.getString("nama_barang"));
                d.setSatuan(rs.getString("satuan"));
                d.setHargaSatuan(rs.getDouble("harga_satuan"));
                d.setJumlahBeli(rs.getInt("jumlah_beli"));
                d.setSubtotal(rs.getDouble("subtotal"));
                list.add(d);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }
}

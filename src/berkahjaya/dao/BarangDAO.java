package berkahjaya.dao;

import berkahjaya.model.Barang;
import berkahjaya.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BarangDAO {
    private Connection conn;
    public BarangDAO() { this.conn = DBConnection.getConnection(); }

    public List<Barang> getAll() {
        List<Barang> list = new ArrayList<>();
        String sql = "SELECT b.*, k.nama_kategori FROM tb_barang b " +
                     "JOIN tb_kategori k ON b.id_kategori=k.id_kategori ORDER BY b.nama_barang";
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public Barang getById(String id) {
        String sql = "SELECT b.*, k.nama_kategori FROM tb_barang b " +
                     "JOIN tb_kategori k ON b.id_kategori=k.id_kategori WHERE b.id_barang=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    /** Auto-generate ID format BRGxxx */
    public String generateId() {
        String sql = "SELECT id_barang FROM tb_barang WHERE id_barang LIKE 'BRG%' " +
                     "ORDER BY id_barang DESC LIMIT 1";
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) {
                String last = rs.getString(1);
                try {
                    int num = Integer.parseInt(last.replaceAll("[^0-9]", "")) + 1;
                    return String.format("BRG%03d", num);
                } catch (NumberFormatException e) { /* fall through */ }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return "BRG001";
    }

    public boolean save(Barang b) {
        // satuan diisi "-" default, field tetap ada di DB
        String sql = "INSERT INTO tb_barang VALUES(?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, b.getIdBarang());
            ps.setInt(2, b.getIdKategori());
            ps.setString(3, b.getNamaBarang());
            ps.setString(4, "-");           // satuan tidak dipakai UI
            ps.setDouble(5, b.getHargaJual());
            ps.setInt(6, b.getStok());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean update(Barang b) {
        String sql = "UPDATE tb_barang SET id_kategori=?,nama_barang=?,harga_jual=?,stok=? WHERE id_barang=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, b.getIdKategori());
            ps.setString(2, b.getNamaBarang());
            ps.setDouble(3, b.getHargaJual());
            ps.setInt(4, b.getStok());
            ps.setString(5, b.getIdBarang());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean delete(String id) {
        String sql = "DELETE FROM tb_barang WHERE id_barang=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id); return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean kurangiStok(String idBarang, int jumlah, Connection c) throws SQLException {
        String sql = "UPDATE tb_barang SET stok = stok - ? WHERE id_barang = ? AND stok >= ?";
        PreparedStatement ps = c.prepareStatement(sql);
        ps.setInt(1, jumlah); ps.setString(2, idBarang); ps.setInt(3, jumlah);
        return ps.executeUpdate() > 0;
    }

    private Barang mapRow(ResultSet rs) throws SQLException {
        Barang b = new Barang(
            rs.getString("id_barang"), rs.getInt("id_kategori"),
            rs.getString("nama_barang"), rs.getString("satuan"),
            rs.getDouble("harga_jual"), rs.getInt("stok"));
        try { b.setNamaKategori(rs.getString("nama_kategori")); } catch (SQLException ignored) {}
        return b;
    }
}

package berkahjaya.dao;

import berkahjaya.model.Kategori;
import berkahjaya.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class KategoriDAO {
    private Connection conn;
    public KategoriDAO() { this.conn = DBConnection.getConnection(); }

    public List<Kategori> getAll() {
        List<Kategori> list = new ArrayList<>();
        String sql = "SELECT * FROM tb_kategori ORDER BY id_kategori";
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next())
                list.add(new Kategori(rs.getInt("id_kategori"), rs.getString("nama_kategori")));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public boolean save(String namaKategori) {
        String sql = "INSERT INTO tb_kategori (nama_kategori) VALUES(?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, namaKategori.trim());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean update(int id, String namaKategori) {
        String sql = "UPDATE tb_kategori SET nama_kategori=? WHERE id_kategori=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, namaKategori.trim()); ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM tb_kategori WHERE id_kategori=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id); return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }
}

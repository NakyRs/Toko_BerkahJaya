package berkahjaya.model;

import java.util.Date;
import java.util.List;
import java.util.ArrayList;

public class Penjualan {
    private int idJual;
    private String noFaktur;
    private Date tglTransaksi;
    private String idCustomer;
    private String namaCustomer;
    private double totalBayar;
    private double uangBayar;
    private double kembalian;
    private int idUser;
    private String namaUser;
    private List<DetailPenjualan> details = new ArrayList<>();

    public Penjualan() {}

    public int getIdJual()                  { return idJual; }
    public void setIdJual(int v)            { this.idJual = v; }
    public String getNoFaktur()             { return noFaktur; }
    public void setNoFaktur(String v)       { this.noFaktur = v; }
    public Date getTglTransaksi()           { return tglTransaksi; }
    public void setTglTransaksi(Date v)     { this.tglTransaksi = v; }
    public String getIdCustomer()           { return idCustomer; }
    public void setIdCustomer(String v)     { this.idCustomer = v; }
    public String getNamaCustomer()         { return namaCustomer; }
    public void setNamaCustomer(String v)   { this.namaCustomer = v; }
    public double getTotalBayar()           { return totalBayar; }
    public void setTotalBayar(double v)     { this.totalBayar = v; }
    public int getIdUser()                  { return idUser; }
    public void setIdUser(int v)            { this.idUser = v; }
    public double getUangBayar()          { return uangBayar; }
    public void setUangBayar(double v)    { this.uangBayar = v; }
    public double getKembalian()           { return kembalian; }
    public void setKembalian(double v)    { this.kembalian = v; }
    public String getNamaUser()             { return namaUser; }
    public void setNamaUser(String v)       { this.namaUser = v; }
    public List<DetailPenjualan> getDetails() { return details; }
    public void setDetails(List<DetailPenjualan> v) { this.details = v; }
    public void addDetail(DetailPenjualan d) { this.details.add(d); }
}

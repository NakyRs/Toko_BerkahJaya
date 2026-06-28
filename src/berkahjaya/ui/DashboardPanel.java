package berkahjaya.ui;

import berkahjaya.dao.BarangDAO;
import berkahjaya.dao.CustomerDAO;
import berkahjaya.dao.PenjualanDAO;
import berkahjaya.model.Barang;
import berkahjaya.model.Penjualan;
import berkahjaya.model.User;
import berkahjaya.util.ThemeUtil;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;

public class DashboardPanel extends JPanel {

    private final User         currentUser;
    private final PenjualanDAO penjDAO;
    private final BarangDAO    barangDAO;
    private final CustomerDAO  custDAO;
    private final NumberFormat rupiah = NumberFormat.getCurrencyInstance(new Locale("id","ID"));

    private JLabel lblPend, lblTrx, lblBarang, lblCust;
    private DefaultTableModel recentModel, stokModel;

    public DashboardPanel(User user) {
        currentUser = user;
        penjDAO  = new PenjualanDAO();
        barangDAO = new BarangDAO();
        custDAO  = new CustomerDAO();
        setBackground(ThemeUtil.BASE);
        setLayout(new BorderLayout(0,14));
        setBorder(new EmptyBorder(18,18,18,18));
        buildUI();
        refresh();
    }

    private void buildUI() {
        add(buildGreeting(),  BorderLayout.NORTH);
        add(buildContent(),   BorderLayout.CENTER);
    }

    // ── GREETING ─────────────────────────────────────────────────────────────
    private JPanel buildGreeting() {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(0,0,4,0));

        JLabel greet = new JLabel("Halo, " + currentUser.getNamaLengkap().split(" ")[0]);
        greet.setFont(new Font("Segoe UI",Font.BOLD,20));
        greet.setForeground(ThemeUtil.BRIGHT);

        JLabel dateLbl = new JLabel(
            new SimpleDateFormat("EEEE, dd MMMM yyyy",new Locale("id","ID")).format(new Date()));
        dateLbl.setFont(ThemeUtil.FONT_BODY);
        dateLbl.setForeground(ThemeUtil.DIM);

        p.add(greet,   BorderLayout.WEST);
        p.add(dateLbl, BorderLayout.EAST);
        return p;
    }

    // ── CONTENT: stat row + bottom split ─────────────────────────────────────
    private JPanel buildContent() {
        JPanel center = new JPanel(new BorderLayout(0,14));
        center.setOpaque(false);

        // Stat cards
        JPanel stats = new JPanel(new GridLayout(1,4,12,0));
        stats.setOpaque(false);
        stats.setPreferredSize(new Dimension(0,86));

        lblPend   = statVal(); lblTrx = statVal();
        lblBarang = statVal(); lblCust = statVal();

        stats.add(buildStatCard("PENDAPATAN HARI INI",  lblPend,   ThemeUtil.LIME));
        stats.add(buildStatCard("TRANSAKSI HARI INI",   lblTrx,    ThemeUtil.CYAN));
        stats.add(buildStatCard("TOTAL JENIS BARANG",   lblBarang, ThemeUtil.AMBER));
        stats.add(buildStatCard("TOTAL CUSTOMER",       lblCust,   ThemeUtil.GREEN));
        center.add(stats, BorderLayout.NORTH);

        // Bottom: 2 tabel berdampingan
        JPanel bottom = new JPanel(new GridLayout(1,2,12,0));
        bottom.setOpaque(false);
        bottom.add(buildRecentTable());
        bottom.add(buildStokRendahTable());
        center.add(bottom, BorderLayout.CENTER);

        return center;
    }

    private JPanel buildStatCard(String label, JLabel valLabel, Color accent) {
        JPanel card = new JPanel(null) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                // Shadow
                g2.setColor(new Color(0,0,0,40));
                g2.fillRoundRect(2,3,getWidth()-2,getHeight()-2,14,14);
                // Card
                g2.setColor(ThemeUtil.ELEVATED);
                g2.fillRoundRect(0,0,getWidth()-1,getHeight()-1,14,14);
                g2.setColor(ThemeUtil.STROKE);
                g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,14,14);
                // Top accent glow strip
                g2.setColor(accent);
                g2.setStroke(new BasicStroke(2f));
                g2.drawLine(18,0,getWidth()-18,0);
                // Glow
                g2.setColor(new Color(accent.getRed(),accent.getGreen(),accent.getBlue(),25));
                g2.fillRoundRect(0,0,getWidth()-1,38,14,14);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        card.setOpaque(false);

        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI",Font.BOLD,9));
        lbl.setForeground(ThemeUtil.DIM);
        lbl.setBounds(14,12,240,12);

        valLabel.setForeground(ThemeUtil.BRIGHT);
        valLabel.setBounds(14,28,260,34);

        card.add(lbl); card.add(valLabel);
        return card;
    }

    private JPanel buildRecentTable() {
        JPanel card = darkCard();
        card.setLayout(new BorderLayout(0,0));

        JPanel hdr = new JPanel(new BorderLayout(8,0));
        hdr.setOpaque(false);
        hdr.setBorder(new EmptyBorder(10,14,8,14));
        JLabel title = new JLabel("TRANSAKSI TERBARU");
        title.setFont(new Font("Segoe UI",Font.BOLD,10));
        title.setForeground(ThemeUtil.DIM);
        JTextField txtSearchRecent = ThemeUtil.createTextField("  🔍  Cari...");
        hdr.add(title, BorderLayout.WEST);
        hdr.add(txtSearchRecent, BorderLayout.EAST);
        card.add(hdr, BorderLayout.NORTH);

        recentModel = new DefaultTableModel(
            new String[]{"No. Faktur","Tanggal","Customer","Total"},0){
            @Override public boolean isCellEditable(int r,int c){ return false; }
        };
        JTable t = new JTable(recentModel);
        ThemeUtil.styleTable(t);
        t.getColumnModel().getColumn(0).setPreferredWidth(140);
        t.getColumnModel().getColumn(1).setMaxWidth(90);
        t.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer(){
            @Override public Component getTableCellRendererComponent(JTable tbl,Object v,boolean sel,boolean foc,int r,int c){
                super.getTableCellRendererComponent(tbl,v,sel,foc,r,c);
                setHorizontalAlignment(RIGHT); setBorder(new EmptyBorder(0,4,0,12));
                if(v instanceof Double) setText(rupiah.format(v));
                if(!sel){setBackground(r%2==0?ThemeUtil.ELEVATED:new Color(0x16161F));setForeground(ThemeUtil.LIME);}
                else{setBackground(new Color(0x1F2A14));setForeground(ThemeUtil.LIME);}
                return this;
            }
        });

        JScrollPane sc = new JScrollPane(t);
        sc.setBorder(BorderFactory.createEmptyBorder());
        sc.getViewport().setBackground(ThemeUtil.ELEVATED);
        card.add(sc, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildStokRendahTable() {
        JPanel card = darkCard();
        card.setLayout(new BorderLayout(0,0));

        JPanel hdr = new JPanel(new BorderLayout());
        hdr.setOpaque(false);
        hdr.setBorder(new EmptyBorder(14,16,10,16));
        JLabel title = new JLabel("STOK RENDAH  ≤ 10");
        title.setFont(new Font("Segoe UI",Font.BOLD,10));
        title.setForeground(ThemeUtil.RED);

        JLabel hint = new JLabel("Perlu restock segera");
        hint.setFont(ThemeUtil.FONT_SMALL);
        hint.setForeground(ThemeUtil.MUTED);
        hdr.add(title, BorderLayout.WEST);
        hdr.add(hint,  BorderLayout.EAST);
        card.add(hdr, BorderLayout.NORTH);

        stokModel = new DefaultTableModel(
            new String[]{"ID","Nama Barang","Stok","Satuan"},0){
            @Override public boolean isCellEditable(int r,int c){ return false; }
        };
        JTable t = new JTable(stokModel);
        ThemeUtil.styleTable(t);
        t.getColumnModel().getColumn(0).setMaxWidth(80);
        t.getColumnModel().getColumn(2).setMaxWidth(60);
        t.getColumnModel().getColumn(3).setMaxWidth(70);

        // Warnai stok
        t.getColumnModel().getColumn(2).setCellRenderer(new DefaultTableCellRenderer(){
            @Override public Component getTableCellRendererComponent(JTable tbl,Object v,boolean sel,boolean foc,int r,int c){
                super.getTableCellRendererComponent(tbl,v,sel,foc,r,c);
                setHorizontalAlignment(CENTER);
                try {
                    int s=Integer.parseInt(v.toString());
                    if(!sel){setForeground(s==0?ThemeUtil.RED:ThemeUtil.AMBER);setFont(ThemeUtil.FONT_BOLD);}
                    if(!sel) setBackground(r%2==0?ThemeUtil.ELEVATED:new Color(0x16161F));
                } catch(Exception ignored){}
                return this;
            }
        });

        JScrollPane sc = new JScrollPane(t);
        sc.setBorder(BorderFactory.createEmptyBorder());
        sc.getViewport().setBackground(ThemeUtil.ELEVATED);
        card.add(sc, BorderLayout.CENTER);
        return card;
    }

    public void refresh() {
        List<Penjualan> all = penjDAO.getLaporan();
        String today = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
        double pend = 0; int trx = 0;
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        recentModel.setRowCount(0);
        int shown = 0;
        for (Penjualan p : all) {
            if (new SimpleDateFormat("yyyy-MM-dd").format(p.getTglTransaksi()).equals(today))
                { pend += p.getTotalBayar(); trx++; }
            if (shown++ < 12)
                recentModel.addRow(new Object[]{
                    p.getNoFaktur(), sdf.format(p.getTglTransaksi()),
                    p.getNamaCustomer(), p.getTotalBayar()
                });
        }
        lblPend.setText(rupiah.format(pend));
        lblTrx.setText(String.valueOf(trx));

        List<Barang> allBarang = barangDAO.getAll();
        lblBarang.setText(String.valueOf(allBarang.size()));
        lblCust.setText(String.valueOf(custDAO.getAll().size()));

        // Stok rendah
        stokModel.setRowCount(0);
        allBarang.stream()
            .filter(b -> b.getStok() <= 10)
            .sorted(Comparator.comparingInt(Barang::getStok))
            .forEach(b -> stokModel.addRow(new Object[]{
                b.getIdBarang(), b.getNamaBarang(), b.getStok(), b.getSatuan()
            }));
    }

    private JLabel statVal() {
        JLabel l = new JLabel("–");
        l.setFont(new Font("Segoe UI",Font.BOLD,20));
        l.setForeground(ThemeUtil.BRIGHT);
        return l;
    }

    private JPanel darkCard() {
        JPanel p = new JPanel(){
            @Override protected void paintComponent(Graphics g){
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(ThemeUtil.ELEVATED);
                g2.fillRoundRect(0,0,getWidth()-1,getHeight()-1,14,14);
                g2.setColor(ThemeUtil.STROKE);
                g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,14,14);
                g2.dispose(); super.paintComponent(g);
            }
        };
        p.setOpaque(false); return p;
    }
}

package berkahjaya.ui;

import berkahjaya.dao.BarangDAO;
import berkahjaya.dao.CustomerDAO;
import berkahjaya.dao.PenjualanDAO;
import berkahjaya.model.*;
import berkahjaya.util.ThemeUtil;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.text.*;
import java.util.*;
import java.util.List;

public class TransaksiPanel extends JPanel {

    private final User         currentUser;
    private final PenjualanDAO penjDAO;
    private final BarangDAO    barangDAO;
    private final CustomerDAO  custDAO;
    private final NumberFormat rupiah = NumberFormat.getCurrencyInstance(new Locale("id","ID"));

    // Topbar
    private JTextField     txtNoFaktur;
    private JComboBox<Customer> cmbCustomer;

    // Picker
    private JComboBox<Barang> cmbBarang;
    private JLabel            lblStok, lblHargaSatuan;
    private JSpinner          spnJumlah;
    private JLabel            lblSubtotalVal;

    // Cart
    private final List<DetailPenjualan> cart         = new ArrayList<>();
    private final Map<String,Integer>   reservedStok = new HashMap<>();
    private DefaultTableModel cartModel;

    // Footer
    private JLabel     lblGrandTotal, lblKembalian;
    private JTextField txtBayar;

    public TransaksiPanel(User user) {
        currentUser = user;
        penjDAO  = new PenjualanDAO();
        barangDAO = new BarangDAO();
        custDAO  = new CustomerDAO();

        setBackground(ThemeUtil.BASE);
        setLayout(new BorderLayout(0, 0));
        setBorder(new EmptyBorder(16, 16, 16, 16));

        add(buildTopbar(),  BorderLayout.NORTH);
        add(buildMiddle(),  BorderLayout.CENTER);
        add(buildFooter(),  BorderLayout.SOUTH);

        loadData();
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  TOPBAR — info transaksi dalam satu baris kartu
    // ═══════════════════════════════════════════════════════════════════════════
    private JPanel buildTopbar() {
        JPanel card = darkCard();
        card.setLayout(new GridBagLayout());
        card.setBorder(new EmptyBorder(12, 16, 12, 16));

        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(0, 8, 0, 8);
        gc.gridy = 0;

        // No. Faktur
        gc.gridx=0; gc.weightx=0; card.add(chip("NO. FAKTUR"), gc);
        gc.gridx=1; gc.weightx=1;
        txtNoFaktur = ThemeUtil.createTextField("");
        txtNoFaktur.setEditable(false); txtNoFaktur.setForeground(ThemeUtil.DIM);
        card.add(txtNoFaktur, gc);

        // Tanggal
        gc.gridx=2; gc.weightx=0; card.add(chip("TANGGAL"), gc);
        gc.gridx=3; gc.weightx=0.6;
        JTextField txtTgl = ThemeUtil.createTextField("");
        txtTgl.setText(new SimpleDateFormat("dd/MM/yyyy", new Locale("id","ID")).format(new Date()));
        txtTgl.setEditable(false); txtTgl.setForeground(ThemeUtil.DIM);
        card.add(txtTgl, gc);

        // Customer
        gc.gridx=4; gc.weightx=0; card.add(chip("CUSTOMER"), gc);
        gc.gridx=5; gc.weightx=1.2;
        cmbCustomer = new JComboBox<>();
        ThemeUtil.styleComboBox(cmbCustomer);
        card.add(cmbCustomer, gc);

        // Kasir badge
        gc.gridx=6; gc.weightx=0;
        JLabel kasirBadge = new JLabel("  " + currentUser.getNamaLengkap() + "  ") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0x1F2A14));
                g2.fillRoundRect(0,0,getWidth()-1,getHeight()-1,20,20);
                g2.setColor(new Color(ThemeUtil.LIME.getRed(),ThemeUtil.LIME.getGreen(),ThemeUtil.LIME.getBlue(),80));
                g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,20,20);
                g2.dispose(); super.paintComponent(g);
            }
        };
        kasirBadge.setFont(new Font("Segoe UI",Font.BOLD,11));
        kasirBadge.setForeground(ThemeUtil.LIME);
        kasirBadge.setOpaque(false);
        kasirBadge.setBorder(new EmptyBorder(6,0,6,0));
        card.add(kasirBadge, gc);

        // Wrap with bottom margin
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.setBorder(new EmptyBorder(0,0,12,0));
        wrap.add(card);
        return wrap;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  MIDDLE — picker (kiri) + keranjang (kanan)
    // ═══════════════════════════════════════════════════════════════════════════
    private JPanel buildMiddle() {
        JPanel mid = new JPanel(new BorderLayout(12, 0));
        mid.setOpaque(false);
        mid.add(buildPicker(),  BorderLayout.WEST);
        mid.add(buildCart(),    BorderLayout.CENTER);
        return mid;
    }

    // Full barang list for search filtering
    private java.util.List<Barang> allBarangList = new java.util.ArrayList<>();

    private JPanel buildPicker() {
        JPanel card = darkCard();
        card.setPreferredSize(new Dimension(340, 0));
        card.setLayout(new BorderLayout(0, 0));

        // Section label
        JLabel sec = sectionLabel("PILIH ITEM");
        card.add(sec, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gc = formGbc();

        // Search field untuk filter barang
        gc.gridy=0; gc.gridx=0; gc.gridwidth=2; gc.insets=new Insets(0,8,6,8);
        JTextField txtBarangSearch = ThemeUtil.createTextField("  🔍  Cari nama / ID barang...");
        form.add(txtBarangSearch, gc);
        gc.gridwidth=1; gc.insets=new Insets(4,6,4,6);

        // Barang combobox
        gc.gridy=1; cmbBarang = new JComboBox<>();
        cmbBarang.setEditable(false);
        ThemeUtil.styleComboBox(cmbBarang);
        addFormRow(form, gc, "Barang", cmbBarang);

        // Wire search → filter combo
        txtBarangSearch.addKeyListener(new KeyAdapter(){
            @Override public void keyReleased(KeyEvent e){
                String q = txtBarangSearch.getText().trim().toLowerCase();
                Barang curSel = (Barang) cmbBarang.getSelectedItem();
                cmbBarang.removeAllItems();
                for (Barang b : allBarangList) {
                    if (q.isEmpty() || b.getNamaBarang().toLowerCase().contains(q)
                            || b.getIdBarang().toLowerCase().contains(q))
                        cmbBarang.addItem(b);
                }
                // Restore selection if still in list
                if (curSel != null)
                    for (int i=0;i<cmbBarang.getItemCount();i++)
                        if(cmbBarang.getItemAt(i).getIdBarang().equals(curSel.getIdBarang()))
                            {cmbBarang.setSelectedIndex(i);break;}
            }
        });

        // Stok
        gc.gridy=1; lblStok = new JLabel("—");
        lblStok.setFont(ThemeUtil.FONT_BOLD); lblStok.setForeground(ThemeUtil.DIM);
        addFormRow(form, gc, "Stok", lblStok);

        // Harga satuan
        gc.gridy=2; lblHargaSatuan = new JLabel("Rp 0");
        lblHargaSatuan.setFont(ThemeUtil.FONT_BOLD); lblHargaSatuan.setForeground(ThemeUtil.GHOST);
        addFormRow(form, gc, "Harga", lblHargaSatuan);

        // Jumlah spinner
        gc.gridy=3; spnJumlah = new JSpinner(new SpinnerNumberModel(1,1,9999,1));
        spnJumlah.setFont(ThemeUtil.FONT_BODY);
        spnJumlah.setBackground(ThemeUtil.INPUT_BG); spnJumlah.setForeground(ThemeUtil.BRIGHT);
        JTextField spinEdit = ((JSpinner.DefaultEditor)spnJumlah.getEditor()).getTextField();
        spinEdit.setBackground(ThemeUtil.INPUT_BG); spinEdit.setForeground(ThemeUtil.BRIGHT);
        spinEdit.setCaretColor(ThemeUtil.LIME);
        addFormRow(form, gc, "Jumlah", spnJumlah);

        // Subtotal display — large
        gc.gridy=4; gc.gridx=0; gc.gridwidth=2; gc.insets=new Insets(12,8,4,8);
        JPanel subBox = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0x0D1F07));
                g2.fillRoundRect(0,0,getWidth()-1,getHeight()-1,10,10);
                g2.setColor(new Color(ThemeUtil.LIME.getRed(),ThemeUtil.LIME.getGreen(),ThemeUtil.LIME.getBlue(),50));
                g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,10,10);
                g2.dispose(); super.paintComponent(g);
            }
        };
        subBox.setOpaque(false);
        subBox.setBorder(new EmptyBorder(10,14,10,14));
        JLabel subLabel = new JLabel("SUBTOTAL");
        subLabel.setFont(new Font("Segoe UI",Font.BOLD,9)); subLabel.setForeground(ThemeUtil.DIM);
        lblSubtotalVal = new JLabel("Rp 0", SwingConstants.RIGHT);
        lblSubtotalVal.setFont(new Font("Segoe UI",Font.BOLD,18)); lblSubtotalVal.setForeground(ThemeUtil.LIME);
        subBox.add(subLabel, BorderLayout.WEST);
        subBox.add(lblSubtotalVal, BorderLayout.CENTER);
        form.add(subBox, gc);

        // Tambah button
        gc.gridy=5; gc.gridwidth=2; gc.insets=new Insets(8,8,4,8);
        JButton btnAdd = ThemeUtil.createButton("+  Tambahkan ke Keranjang", ThemeUtil.LIME, ThemeUtil.BASE);
        btnAdd.setFont(new Font("Segoe UI",Font.BOLD,12));
        btnAdd.setPreferredSize(new Dimension(0,42));
        form.add(btnAdd, gc);

        card.add(form, BorderLayout.CENTER);

        // Events
        cmbBarang.addActionListener(e -> onBarangChanged());
        spnJumlah.addChangeListener(e -> hitungSubtotal());
        btnAdd.addActionListener(e -> tambahItem());

        return card;
    }

    private JPanel buildCart() {
        JPanel card = darkCard();
        card.setLayout(new BorderLayout(0,0));

        JLabel sec = sectionLabel("KERANJANG BELANJA  —  klik ✕ untuk hapus");
        card.add(sec, BorderLayout.NORTH);

        cartModel = new DefaultTableModel(new String[]{"Nama Barang","Harga Satuan","Qty","Subtotal","✕"},0){
            @Override public boolean isCellEditable(int r,int c){ return false; }
        };
        JTable table = new JTable(cartModel);
        ThemeUtil.styleTable(table);
        table.getColumnModel().getColumn(0).setPreferredWidth(220);
        table.getColumnModel().getColumn(1).setPreferredWidth(120);
        table.getColumnModel().getColumn(2).setMaxWidth(50);
        table.getColumnModel().getColumn(3).setPreferredWidth(130);
        table.getColumnModel().getColumn(4).setMaxWidth(36);

        DefaultTableCellRenderer moneyR = moneyRenderer();
        table.getColumnModel().getColumn(1).setCellRenderer(moneyR);
        table.getColumnModel().getColumn(3).setCellRenderer(moneyR);
        table.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer(){
            @Override public Component getTableCellRendererComponent(JTable t,Object v,boolean sel,boolean foc,int r,int c){
                super.getTableCellRendererComponent(t,v,sel,foc,r,c);
                setHorizontalAlignment(CENTER); setForeground(ThemeUtil.RED);
                setFont(new Font("Segoe UI",Font.BOLD,15));
                setBackground(r%2==0?ThemeUtil.ELEVATED:new Color(0x16161F));
                if(sel){ setBackground(new Color(0x1F2A14)); setForeground(ThemeUtil.RED); }
                return this;
            }
        });

        table.addMouseListener(new MouseAdapter(){
            public void mouseClicked(MouseEvent e){
                int row=table.rowAtPoint(e.getPoint()), col=table.columnAtPoint(e.getPoint());
                if(col==4&&row>=0&&row<cart.size()) hapusItem(row);
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(ThemeUtil.ELEVATED);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  FOOTER — total + bayar + kembalian + tombol
    // ═══════════════════════════════════════════════════════════════════════════
    private JPanel buildFooter() {
        JPanel card = darkCard();
        card.setBorder(new EmptyBorder(14,16,14,16));
        card.setLayout(new GridBagLayout());

        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(0,10,0,10);
        gc.gridy = 0;

        // TOTAL
        gc.gridx=0; gc.weightx=0; card.add(footerChip("TOTAL BELANJA"), gc);
        gc.gridx=1; gc.weightx=1;
        lblGrandTotal = new JLabel(rupiah.format(0));
        lblGrandTotal.setFont(new Font("Segoe UI",Font.BOLD,20));
        lblGrandTotal.setForeground(ThemeUtil.BRIGHT);
        card.add(lblGrandTotal, gc);

        // Separator
        gc.gridx=2; gc.weightx=0;
        card.add(vSep(), gc);

        // UANG DITERIMA
        gc.gridx=3; gc.weightx=0; card.add(footerChip("UANG DITERIMA"), gc);
        gc.gridx=4; gc.weightx=1;
        txtBayar = ThemeUtil.createTextField("0");
        txtBayar.setFont(new Font("Segoe UI",Font.BOLD,16));
        txtBayar.setHorizontalAlignment(SwingConstants.RIGHT);
        card.add(txtBayar, gc);

        // Separator
        gc.gridx=5; gc.weightx=0; card.add(vSep(), gc);

        // KEMBALIAN
        gc.gridx=6; gc.weightx=0; card.add(footerChip("KEMBALIAN"), gc);
        gc.gridx=7; gc.weightx=1;
        lblKembalian = new JLabel(rupiah.format(0));
        lblKembalian.setFont(new Font("Segoe UI",Font.BOLD,20));
        lblKembalian.setForeground(ThemeUtil.LIME);
        card.add(lblKembalian, gc);

        // Separator
        gc.gridx=8; gc.weightx=0; card.add(vSep(), gc);

        // BUTTONS
        gc.gridx=9; gc.weightx=0; gc.insets=new Insets(0,6,0,4);
        JButton btnBatal = ThemeUtil.createButton("✕  Batal", ThemeUtil.ELEVATED, ThemeUtil.GHOST);
        btnBatal.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(ThemeUtil.STROKE,1,true), new EmptyBorder(10,16,10,16)));
        card.add(btnBatal, gc);

        gc.gridx=10; gc.insets=new Insets(0,4,0,0);
        JButton btnSimpan = ThemeUtil.createButton("✓  Proses Pembayaran", ThemeUtil.LIME, ThemeUtil.BASE);
        btnSimpan.setFont(new Font("Segoe UI Emoji",Font.BOLD,13));
        btnSimpan.setBorder(new EmptyBorder(10,20,10,20));
        card.add(btnSimpan, gc);

        // Wrap with top margin
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.setBorder(new EmptyBorder(12,0,0,0));
        wrap.add(card);

        // Events
        txtBayar.addKeyListener(new KeyAdapter(){
            public void keyReleased(KeyEvent e){ hitungKembalian(); }
        });
        txtBayar.addFocusListener(new FocusAdapter(){
            public void focusGained(FocusEvent e){ if("0".equals(txtBayar.getText())) txtBayar.selectAll(); }
        });
        btnBatal.addActionListener(e -> clearForm());
        btnSimpan.addActionListener(e -> simpanTransaksi());

        return wrap;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  DATA & LOGIC (identik v2 — tidak ada yang dikurangi)
    // ═══════════════════════════════════════════════════════════════════════════
    private void loadData() {
        txtNoFaktur.setText(penjDAO.generateNoFaktur());
        cmbCustomer.removeAllItems();
        List<Customer> custs = custDAO.getAll();
        if (custs.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Belum ada data customer. Tambahkan dulu di menu Customer.",
                "Perhatian", JOptionPane.WARNING_MESSAGE);
            return;
        }
        for (Customer c : custs) cmbCustomer.addItem(c);
        refreshBarangCombo();
    }

    private void refreshBarangCombo() {
        Barang sel = (Barang) cmbBarang.getSelectedItem();
        allBarangList = barangDAO.getAll();
        cmbBarang.removeAllItems();
        for (Barang b : allBarangList) cmbBarang.addItem(b);
        if (sel != null)
            for (int i = 0; i < cmbBarang.getItemCount(); i++)
                if (cmbBarang.getItemAt(i).getIdBarang().equals(sel.getIdBarang()))
                    { cmbBarang.setSelectedIndex(i); break; }
    }

    private void onBarangChanged() {
        Barang b = (Barang) cmbBarang.getSelectedItem();
        if (b == null) {
            lblStok.setText("—"); lblStok.setForeground(ThemeUtil.DIM);
            lblHargaSatuan.setText("Rp 0"); return;
        }
        int inCart = reservedStok.getOrDefault(b.getIdBarang(), 0);
        int avail  = b.getStok() - inCart;
        lblStok.setText(avail + " " + b.getSatuan() + (inCart>0?" (+"+inCart+" keranjang)":""));
        lblStok.setForeground(avail > 0 ? ThemeUtil.LIME : ThemeUtil.RED);
        lblHargaSatuan.setText(rupiah.format(b.getHargaJual()));
        lblHargaSatuan.setForeground(ThemeUtil.BODY);
        hitungSubtotal();
    }

    private void hitungSubtotal() {
        Barang b = (Barang) cmbBarang.getSelectedItem();
        if (b == null) { lblSubtotalVal.setText("Rp 0"); return; }
        lblSubtotalVal.setText(rupiah.format(b.getHargaJual() * (int) spnJumlah.getValue()));
    }

    private void hitungKembalian() {
        double total = grandTotal(), bayar = parseBayar(), kmb = bayar - total;
        if (kmb < 0) { lblKembalian.setText("Kurang " + rupiah.format(-kmb)); lblKembalian.setForeground(ThemeUtil.RED); }
        else         { lblKembalian.setText(rupiah.format(kmb));                lblKembalian.setForeground(ThemeUtil.LIME); }
    }

    private void tambahItem() {
        Barang b = (Barang) cmbBarang.getSelectedItem();
        if (b == null) { warn("Pilih barang terlebih dahulu."); return; }
        int qty = (int) spnJumlah.getValue();
        Barang fresh = barangDAO.getById(b.getIdBarang());
        if (fresh == null) { warn("Barang tidak ditemukan di database."); return; }
        int reserved = reservedStok.getOrDefault(fresh.getIdBarang(), 0);
        int avail    = fresh.getStok() - reserved;
        if (avail <= 0) {
            JOptionPane.showMessageDialog(this,
                "<html><b>Stok Habis!</b><br>" + fresh.getNamaBarang()
                + "<br>Stok DB: " + fresh.getStok() + "  |  Di keranjang: " + reserved + "</html>",
                "Stok Habis", JOptionPane.WARNING_MESSAGE); return;
        }
        if (qty > avail) {
            JOptionPane.showMessageDialog(this,
                "<html><b>Stok Tidak Cukup</b><br>Diminta: " + qty + "  |  Tersedia: " + avail + "</html>",
                "Stok Tidak Cukup", JOptionPane.WARNING_MESSAGE); return;
        }
        // Merge jika sudah ada di cart
        for (DetailPenjualan d : cart) {
            if (d.getIdBarang().equals(fresh.getIdBarang())) {
                d.setJumlahBeli(d.getJumlahBeli() + qty);
                reservedStok.put(fresh.getIdBarang(), reserved + qty);
                refreshCart(); onBarangChanged(); return;
            }
        }
        cart.add(new DetailPenjualan(fresh.getIdBarang(), fresh.getNamaBarang(),
                                     fresh.getSatuan(), fresh.getHargaJual(), qty));
        reservedStok.put(fresh.getIdBarang(), reserved + qty);
        refreshCart(); onBarangChanged(); spnJumlah.setValue(1);
    }

    private void hapusItem(int row) {
        DetailPenjualan d = cart.get(row);
        int was = reservedStok.getOrDefault(d.getIdBarang(), 0);
        int nw  = was - d.getJumlahBeli();
        if (nw <= 0) reservedStok.remove(d.getIdBarang());
        else         reservedStok.put(d.getIdBarang(), nw);
        cart.remove(row); refreshCart(); onBarangChanged();
    }

    private void refreshCart() {
        cartModel.setRowCount(0);
        double grand = 0;
        for (DetailPenjualan d : cart) {
            cartModel.addRow(new Object[]{
                d.getNamaBarang(), d.getHargaSatuan(),
                d.getJumlahBeli(), d.getSubtotal(), "✕"
            });
            grand += d.getSubtotal();
        }
        lblGrandTotal.setText(rupiah.format(grand));
        hitungKembalian();
    }

    private void simpanTransaksi() {
        if (cart.isEmpty()) { warn("Keranjang masih kosong!"); return; }
        Customer cust = (Customer) cmbCustomer.getSelectedItem();
        if (cust == null) { warn("Pilih customer terlebih dahulu!"); return; }
        double total = grandTotal(), bayar = parseBayar();
        if (bayar <= 0) { warn("Masukkan jumlah uang yang diterima."); return; }
        if (bayar < total) {
            warn("<html>Uang diterima <b>" + rupiah.format(bayar) + "</b> kurang dari total <b>"
                + rupiah.format(total) + "</b>.<br>Kekurangan: <b>" + rupiah.format(total-bayar) + "</b></html>"); return;
        }
        // Real-time stok check sebelum simpan
        for (DetailPenjualan d : cart) {
            Barang fresh = barangDAO.getById(d.getIdBarang());
            if (fresh == null) { warn("Barang " + d.getIdBarang() + " tidak ada di database."); return; }
            if (d.getJumlahBeli() > fresh.getStok()) {
                JOptionPane.showMessageDialog(this,
                    "<html><b>Stok tidak cukup saat proses!</b><br>"
                    + fresh.getNamaBarang() + " — Stok: " + fresh.getStok() + "</html>",
                    "Error", JOptionPane.ERROR_MESSAGE); return;
            }
        }
        double kmb = bayar - total;
        int ok = JOptionPane.showConfirmDialog(this,
            "<html><b>Konfirmasi Transaksi</b><br><br>"
            + "Customer  : " + cust.getNamaCustomer() + "<br>"
            + "Total     : <b>" + rupiah.format(total) + "</b><br>"
            + "Bayar     : <b>" + rupiah.format(bayar) + "</b><br>"
            + "Kembalian : <b>" + rupiah.format(kmb)   + "</b><br><br>"
            + "Simpan?</html>",
            "Konfirmasi", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (ok != JOptionPane.YES_OPTION) return;

        Penjualan p = new Penjualan();
        p.setNoFaktur(txtNoFaktur.getText());
        p.setIdCustomer(cust.getIdCustomer());
        p.setTotalBayar(total); p.setUangBayar(bayar); p.setKembalian(kmb);
        p.setIdUser(currentUser.getIdUser());
        p.setDetails(new ArrayList<>(cart));

        try {
            if (penjDAO.simpanTransaksi(p)) {
                showStruk(p.getNoFaktur(), cust.getNamaCustomer(), total, bayar, kmb);
                clearForm(); loadData();
            } else warn("Gagal menyimpan transaksi.");
        } catch (RuntimeException ex) { warn(ex.getMessage()); }
    }

    private void showStruk(String no, String cust, double total, double bayar, double kmb) {
        StringBuilder sb = new StringBuilder("<html><div style='font-family:Consolas;font-size:12px;'>");
        sb.append("<b>══════ BERKAH JAYA POS ══════</b><br>");
        sb.append("Faktur : ").append(no).append("<br>Kasir  : ")
          .append(currentUser.getNamaLengkap()).append("<br>Cust   : ").append(cust).append("<br>")
          .append(new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new Date())).append("<br><hr>");
        for (DetailPenjualan d : cart)
            sb.append(d.getNamaBarang()).append("<br>&nbsp;&nbsp;")
              .append(d.getJumlahBeli()).append(" × ").append(rupiah.format(d.getHargaSatuan()))
              .append(" = <b>").append(rupiah.format(d.getSubtotal())).append("</b><br>");
        sb.append("<hr>Total    : <b>").append(rupiah.format(total)).append("</b><br>")
          .append("Bayar    : <b>").append(rupiah.format(bayar)).append("</b><br>")
          .append("<font color='#A8FF3E'>Kembalian: <b>").append(rupiah.format(kmb)).append("</b></font><br><br>")
          .append("<b>Terima kasih!</b></div></html>");
        JOptionPane.showMessageDialog(this, sb.toString(), "✓ Transaksi Berhasil", JOptionPane.INFORMATION_MESSAGE);
    }

    private void clearForm() {
        cart.clear(); reservedStok.clear(); refreshCart();
        spnJumlah.setValue(1); txtBayar.setText("0");
        lblKembalian.setText(rupiah.format(0)); lblKembalian.setForeground(ThemeUtil.LIME);
        lblSubtotalVal.setText("Rp 0");
        txtNoFaktur.setText(penjDAO.generateNoFaktur()); refreshBarangCombo();
    }

    private double grandTotal() { return cart.stream().mapToDouble(DetailPenjualan::getSubtotal).sum(); }
    private double parseBayar() {
        try { return Double.parseDouble(txtBayar.getText().trim().replaceAll("[^0-9]","")); }
        catch (Exception e) { return 0; }
    }
    private void warn(String msg) {
        JOptionPane.showMessageDialog(this,"<html>"+msg+"</html>","Peringatan",JOptionPane.WARNING_MESSAGE);
    }

    // ── UI helpers ────────────────────────────────────────────────────────────
    private JPanel darkCard() {
        JPanel p = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(ThemeUtil.ELEVATED);
                g2.fillRoundRect(0,0,getWidth()-1,getHeight()-1,14,14);
                g2.setColor(ThemeUtil.STROKE);
                g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,14,14);
                g2.dispose(); super.paintComponent(g);
            }
        };
        p.setOpaque(false); p.setBorder(new EmptyBorder(12,14,12,14)); return p;
    }

    private JLabel sectionLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI",Font.BOLD,10));
        l.setForeground(ThemeUtil.DIM);
        l.setBorder(new EmptyBorder(0,2,10,2));
        return l;
    }

    private JLabel chip(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI",Font.BOLD,9));
        l.setForeground(ThemeUtil.DIM);
        l.setBorder(new EmptyBorder(0,4,0,4));
        return l;
    }

    private JLabel footerChip(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI",Font.BOLD,9));
        l.setForeground(ThemeUtil.DIM);
        return l;
    }

    private JSeparator vSep() {
        JSeparator s = new JSeparator(JSeparator.VERTICAL);
        s.setForeground(ThemeUtil.STROKE);
        s.setPreferredSize(new Dimension(1, 36));
        return s;
    }

    private GridBagConstraints formGbc() {
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(4,6,4,6); gc.weightx = 1;
        return gc;
    }

    private void addFormRow(JPanel p, GridBagConstraints gc, String label, JComponent comp) {
        gc.gridx=0; gc.weightx=0; gc.gridwidth=1;
        JLabel l = new JLabel(label);
        l.setFont(new Font("Segoe UI",Font.BOLD,10));
        l.setForeground(ThemeUtil.GHOST);
        l.setPreferredSize(new Dimension(70,30));
        p.add(l, gc);
        gc.gridx=1; gc.weightx=1; p.add(comp, gc);
    }

    private DefaultTableCellRenderer moneyRenderer() {
        return new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(t,v,sel,foc,r,c);
                setHorizontalAlignment(RIGHT); setBorder(new EmptyBorder(0,4,0,12));
                if (v instanceof Double) setText(rupiah.format(v));
                if (sel) { setBackground(new Color(0x1F2A14)); setForeground(ThemeUtil.LIME); }
                else     { setBackground(r%2==0?ThemeUtil.ELEVATED:new Color(0x16161F)); setForeground(ThemeUtil.BODY); }
                return this;
            }
        };
    }
}

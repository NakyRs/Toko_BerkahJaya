package berkahjaya.ui;

import berkahjaya.dao.CustomerDAO;
import berkahjaya.dao.PenjualanDAO;
import berkahjaya.model.Customer;
import berkahjaya.model.DetailPenjualan;
import berkahjaya.model.Penjualan;
import berkahjaya.util.ExcelExporter;
import berkahjaya.util.ThemeUtil;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.io.*;
import java.text.*;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

public class LaporanPanel extends JPanel {

    private final PenjualanDAO dao      = new PenjualanDAO();
    private final CustomerDAO  custDAO  = new CustomerDAO();
    private final NumberFormat rupiah   = NumberFormat.getCurrencyInstance(new Locale("id","ID"));
    private final SimpleDateFormat sdf  = new SimpleDateFormat("dd/MM/yyyy");
    private final SimpleDateFormat sqlF = new SimpleDateFormat("yyyy-MM-dd");

    private DefaultTableModel mainModel, detailModel;
    private JTable mainTable;
    private JLabel lblTotal, lblCount, lblDetailHeader;
    private List<Penjualan> allData    = new ArrayList<>();  // full data dari DB
    private List<Penjualan> filtered   = new ArrayList<>();  // setelah filter

    // Filter controls
    private JSpinner spnDariTgl, spnSampaiTgl;
    private JComboBox<String> cmbCustomerFilter;
    private JTextField txtSearch;

    public LaporanPanel() {
        setBackground(ThemeUtil.BASE);
        setLayout(new BorderLayout(0,12));
        setBorder(new EmptyBorder(16,16,16,16));
        buildUI();
        refresh();
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  UI
    // ═══════════════════════════════════════════════════════════════════════════
    private void buildUI() {
        add(buildFilterBar(), BorderLayout.NORTH);
        add(buildContent(),   BorderLayout.CENTER);
    }

    // ── FILTER BAR ────────────────────────────────────────────────────────────
    private JPanel buildFilterBar() {
        JPanel card = darkCard();
        card.setLayout(new GridBagLayout());
        card.setBorder(new EmptyBorder(12,16,12,16));
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(0,6,0,6); gc.gridy=0;

        // Stat: total + count
        gc.gridx=0; gc.weightx=0;
        JPanel statBox = new JPanel(null);
        statBox.setOpaque(false);
        statBox.setPreferredSize(new Dimension(260,50));
        JLabel lTotLbl=new JLabel("TOTAL PENDAPATAN (FILTER)");
        lTotLbl.setFont(new Font("Segoe UI",Font.BOLD,9)); lTotLbl.setForeground(ThemeUtil.DIM); lTotLbl.setBounds(0,2,260,12);
        lblTotal=new JLabel("Rp 0");
        lblTotal.setFont(new Font("Segoe UI",Font.BOLD,20)); lblTotal.setForeground(ThemeUtil.LIME); lblTotal.setBounds(0,16,260,26);
        lblCount=new JLabel("0 transaksi");
        lblCount.setFont(ThemeUtil.FONT_SMALL); lblCount.setForeground(ThemeUtil.DIM); lblCount.setBounds(0,44,260,14);
        statBox.add(lTotLbl); statBox.add(lblTotal); statBox.add(lblCount);
        card.add(statBox, gc);

        // Separator
        gc.gridx=1; gc.weightx=0;
        JSeparator vs=new JSeparator(JSeparator.VERTICAL); vs.setForeground(ThemeUtil.STROKE); vs.setPreferredSize(new Dimension(1,50));
        card.add(vs, gc);

        // Dari tanggal
        gc.gridx=2; gc.weightx=0;
        JLabel lDari=new JLabel("DARI"); lDari.setFont(new Font("Segoe UI",Font.BOLD,9)); lDari.setForeground(ThemeUtil.DIM);
        card.add(lDari, gc);
        gc.gridx=3; gc.weightx=0.8;
        spnDariTgl = buildDateSpinner(minusMonths(1));
        card.add(spnDariTgl, gc);

        // Sampai tanggal
        gc.gridx=4; gc.weightx=0;
        JLabel lSmp=new JLabel("SAMPAI"); lSmp.setFont(new Font("Segoe UI",Font.BOLD,9)); lSmp.setForeground(ThemeUtil.DIM);
        card.add(lSmp, gc);
        gc.gridx=5; gc.weightx=0.8;
        spnSampaiTgl = buildDateSpinner(new Date());
        card.add(spnSampaiTgl, gc);

        // Customer filter
        gc.gridx=6; gc.weightx=0;
        JLabel lCust=new JLabel("CUSTOMER"); lCust.setFont(new Font("Segoe UI",Font.BOLD,9)); lCust.setForeground(ThemeUtil.DIM);
        card.add(lCust, gc);
        gc.gridx=7; gc.weightx=1.0;
        cmbCustomerFilter = new JComboBox<>();
        ThemeUtil.styleComboBox(cmbCustomerFilter);
        card.add(cmbCustomerFilter, gc);

        // Search
        gc.gridx=8; gc.weightx=1.2;
        txtSearch = ThemeUtil.createTextField("  🔍  Cari no. faktur / customer...");
        card.add(txtSearch, gc);

        // Action buttons
        gc.gridx=9; gc.weightx=0;
        JPanel btns=new JPanel(new GridLayout(1,3,6,0)); btns.setOpaque(false);
        JButton btnFilter   = btn("Terapkan",      ThemeUtil.LIME,    ThemeUtil.BASE);
        JButton btnReset    = btn("Reset",          ThemeUtil.ELEVATED,ThemeUtil.GHOST);
        JButton btnExport   = btn("⬇ Export",      new Color(0x1A3A5C),ThemeUtil.CYAN);
        btns.add(btnReset); btns.add(btnFilter); btns.add(btnExport);
        card.add(btns, gc);

        // Events
        btnFilter.addActionListener(e  -> applyFilter());
        btnReset.addActionListener(e   -> resetFilter());
        btnExport.addActionListener(e  -> showExportMenu(btnExport));
        txtSearch.addKeyListener(new KeyAdapter(){
            @Override public void keyReleased(KeyEvent e){ applyFilter(); }
        });
        cmbCustomerFilter.addActionListener(e -> applyFilter());

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.add(card);
        return wrap;
    }

    // ── CONTENT: tabel transaksi + detail ─────────────────────────────────────
    private JPanel buildContent() {
        JPanel wrap = new JPanel(new BorderLayout(0,12));
        wrap.setOpaque(false);

        // Main table
        JPanel mainCard = darkCard();
        mainCard.setLayout(new BorderLayout());
        JPanel mHdr=new JPanel(new BorderLayout()); mHdr.setOpaque(false); mHdr.setBorder(new EmptyBorder(12,16,8,16));
        JLabel mTitle=new JLabel("RIWAYAT TRANSAKSI"); mTitle.setFont(new Font("Segoe UI",Font.BOLD,10)); mTitle.setForeground(ThemeUtil.DIM);
        JLabel mHint=new JLabel("Klik baris → lihat detail item"); mHint.setFont(ThemeUtil.FONT_SMALL); mHint.setForeground(ThemeUtil.MUTED);
        mHdr.add(mTitle,BorderLayout.WEST); mHdr.add(mHint,BorderLayout.EAST);
        mainCard.add(mHdr,BorderLayout.NORTH);

        mainModel = new DefaultTableModel(
            new String[]{"No. Faktur","Tanggal","Customer","Kasir","Total Belanja","Uang Bayar","Kembalian"},0){
            @Override public boolean isCellEditable(int r,int c){ return false; }
        };
        mainTable = new JTable(mainModel);
        ThemeUtil.styleTable(mainTable);
        mainTable.getSelectionModel().setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        mainTable.getColumnModel().getColumn(0).setPreferredWidth(160);
        mainTable.getColumnModel().getColumn(1).setMaxWidth(95);
        mainTable.getColumnModel().getColumn(4).setPreferredWidth(130);
        mainTable.getColumnModel().getColumn(5).setPreferredWidth(120);
        mainTable.getColumnModel().getColumn(6).setPreferredWidth(120);
        mainTable.getColumnModel().getColumn(4).setCellRenderer(moneyR(ThemeUtil.BODY));
        mainTable.getColumnModel().getColumn(5).setCellRenderer(moneyR(ThemeUtil.BODY));
        mainTable.getColumnModel().getColumn(6).setCellRenderer(moneyR(ThemeUtil.LIME));

        JScrollPane s1=new JScrollPane(mainTable); s1.setBorder(BorderFactory.createEmptyBorder()); s1.getViewport().setBackground(ThemeUtil.ELEVATED);
        mainCard.add(s1,BorderLayout.CENTER);

        // Detail table
        JPanel detCard = darkCard();
        detCard.setLayout(new BorderLayout());
        detCard.setPreferredSize(new Dimension(0,190));
        JPanel dHdr=new JPanel(new BorderLayout()); dHdr.setOpaque(false); dHdr.setBorder(new EmptyBorder(10,16,8,16));
        lblDetailHeader=new JLabel("DETAIL ITEM  —  pilih transaksi di atas");
        lblDetailHeader.setFont(new Font("Segoe UI",Font.BOLD,10)); lblDetailHeader.setForeground(ThemeUtil.DIM);
        dHdr.add(lblDetailHeader,BorderLayout.WEST);
        detCard.add(dHdr,BorderLayout.NORTH);

        detailModel = new DefaultTableModel(new String[]{"ID Barang","Nama Barang","Harga Satuan","Qty","Subtotal"},0){
            @Override public boolean isCellEditable(int r,int c){ return false; }
        };
        JTable detTable=new JTable(detailModel); ThemeUtil.styleTable(detTable);
        detTable.getColumnModel().getColumn(0).setMaxWidth(90);
        detTable.getColumnModel().getColumn(2).setCellRenderer(moneyR(ThemeUtil.BODY));
        detTable.getColumnModel().getColumn(4).setCellRenderer(moneyR(ThemeUtil.LIME));
        detTable.getColumnModel().getColumn(3).setMaxWidth(50);
        JScrollPane s2=new JScrollPane(detTable); s2.setBorder(BorderFactory.createEmptyBorder()); s2.getViewport().setBackground(ThemeUtil.ELEVATED);
        detCard.add(s2,BorderLayout.CENTER);

        // Split
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, mainCard, detCard);
        split.setDividerLocation(350); split.setDividerSize(7);
        split.setBorder(null); split.setOpaque(false); split.setBackground(ThemeUtil.BASE);
        split.setUI(new javax.swing.plaf.basic.BasicSplitPaneUI(){
            @Override public javax.swing.plaf.basic.BasicSplitPaneDivider createDefaultDivider(){
                return new javax.swing.plaf.basic.BasicSplitPaneDivider(this){
                    @Override public void paint(Graphics g){g.setColor(ThemeUtil.STROKE);g.fillRect(0,getHeight()/2-1,getWidth(),2);}
                };
            }
        });
        wrap.add(split, BorderLayout.CENTER);

        mainTable.getSelectionModel().addListSelectionListener(e->{
            if(!e.getValueIsAdjusting()&&mainTable.getSelectedRow()>=0)
                loadDetail(mainTable.getSelectedRow());
        });
        return wrap;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  DATA
    // ═══════════════════════════════════════════════════════════════════════════
    public void refresh() {
        allData = dao.getLaporan();
        // Populate customer filter
        String prevSel = (String) cmbCustomerFilter.getSelectedItem();
        cmbCustomerFilter.removeAllItems();
        cmbCustomerFilter.addItem("Semua Customer");
        Set<String> added = new LinkedHashSet<>();
        for(Penjualan p: allData) if(added.add(p.getNamaCustomer())) cmbCustomerFilter.addItem(p.getNamaCustomer());
        if(prevSel!=null) for(int i=0;i<cmbCustomerFilter.getItemCount();i++)
            if(cmbCustomerFilter.getItemAt(i).equals(prevSel)){cmbCustomerFilter.setSelectedIndex(i);break;}
        applyFilter();
    }

    private void applyFilter() {
        Date dari   = (Date) spnDariTgl.getValue();
        Date sampai = (Date) spnSampaiTgl.getValue();
        String custSel = (String) cmbCustomerFilter.getSelectedItem();
        String q = txtSearch.getText().trim().toLowerCase();

        // Normalise sampai to end-of-day
        Calendar cal = Calendar.getInstance(); cal.setTime(sampai);
        cal.set(Calendar.HOUR_OF_DAY,23); cal.set(Calendar.MINUTE,59); cal.set(Calendar.SECOND,59);
        Date sampaiEod = cal.getTime();

        filtered = allData.stream().filter(p -> {
            if(p.getTglTransaksi().before(dari)||p.getTglTransaksi().after(sampaiEod)) return false;
            if(custSel!=null&&!custSel.equals("Semua Customer")&&!p.getNamaCustomer().equals(custSel)) return false;
            if(!q.isEmpty()&&!p.getNoFaktur().toLowerCase().contains(q)
               &&!p.getNamaCustomer().toLowerCase().contains(q)
               &&!p.getNamaUser().toLowerCase().contains(q)) return false;
            return true;
        }).collect(Collectors.toList());

        mainModel.setRowCount(0);
        detailModel.setRowCount(0);
        lblDetailHeader.setText("DETAIL ITEM  —  pilih transaksi di atas");
        double total=0;
        for(Penjualan p: filtered){
            mainModel.addRow(new Object[]{
                p.getNoFaktur(), sdf.format(p.getTglTransaksi()),
                p.getNamaCustomer(), p.getNamaUser(),
                p.getTotalBayar(), p.getUangBayar(), p.getKembalian()
            });
            total+=p.getTotalBayar();
        }
        lblTotal.setText(rupiah.format(total));
        lblCount.setText(filtered.size()+" transaksi");
    }

    private void resetFilter() {
        spnDariTgl.setValue(minusMonths(1));
        spnSampaiTgl.setValue(new Date());
        cmbCustomerFilter.setSelectedIndex(0);
        txtSearch.setText("");
        applyFilter();
    }

    private void loadDetail(int idx) {
        if(filtered==null||idx>=filtered.size()) return;
        Penjualan p=filtered.get(idx);
        lblDetailHeader.setText("DETAIL ITEM  —  "+p.getNoFaktur()+"  ·  "+p.getNamaCustomer()
            +"  ·  "+sdf.format(p.getTglTransaksi()));
        List<DetailPenjualan> details=dao.getDetail(p.getIdJual());
        detailModel.setRowCount(0);
        for(DetailPenjualan d:details)
            detailModel.addRow(new Object[]{
                d.getIdBarang(), d.getNamaBarang(),
                d.getHargaSatuan(), d.getJumlahBeli(), d.getSubtotal()
            });
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  EXPORT
    // ═══════════════════════════════════════════════════════════════════════════
    private void showExportMenu(JButton anchor) {
        if(filtered.isEmpty()){
            JOptionPane.showMessageDialog(this,"Tidak ada data untuk diekspor.","Export",JOptionPane.WARNING_MESSAGE); return;
        }
        JPopupMenu menu = new JPopupMenu();
        menu.setBackground(ThemeUtil.ELEVATED);
        JMenuItem xlsx = new JMenuItem("📊  Export Excel (.xlsx)");
        JMenuItem csv  = new JMenuItem("📄  Export CSV (.csv)");
        JMenuItem txt  = new JMenuItem("📝  Export Teks (.txt)");
        for(JMenuItem mi: new JMenuItem[]{xlsx,csv,txt}){
            mi.setBackground(ThemeUtil.ELEVATED); mi.setForeground(ThemeUtil.BODY);
            mi.setFont(ThemeUtil.FONT_BODY);
        }
        xlsx.addActionListener(e -> exportExcel());
        csv.addActionListener(e  -> exportCSV());
        txt.addActionListener(e  -> exportTXT());
        menu.add(xlsx); menu.addSeparator(); menu.add(csv); menu.add(txt);
        menu.show(anchor, 0, anchor.getHeight());
    }

    private void exportExcel() {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("laporan_"+new SimpleDateFormat("yyyyMMdd_HHmm").format(new Date())+".xlsx"));
        fc.setFileFilter(new FileNameExtensionFilter("Excel Workbook (*.xlsx)","xlsx"));
        if(fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File file = ensureExt(fc.getSelectedFile(), ".xlsx");

        // Build header & data matching the exact table columns shown in UI
        String[] headers = {"No. Faktur","Tanggal","Customer","Kasir",
                            "Total Belanja","Uang Bayar","Kembalian"};
        Object[][] rows = new Object[filtered.size()][headers.length];
        for(int i=0; i<filtered.size(); i++){
            Penjualan p = filtered.get(i);
            rows[i][0] = p.getNoFaktur();
            rows[i][1] = sdf.format(p.getTglTransaksi());
            rows[i][2] = p.getNamaCustomer();
            rows[i][3] = p.getNamaUser();
            rows[i][4] = p.getTotalBayar();
            rows[i][5] = p.getUangBayar();
            rows[i][6] = p.getKembalian();
        }

        String title = "Laporan Penjualan Berkah Jaya"
            + "  |  " + sdf.format((Date)spnDariTgl.getValue())
            + " s/d " + sdf.format((Date)spnSampaiTgl.getValue());

        try {
            ExcelExporter.export(file, "Laporan Penjualan", headers, rows, title);
            JOptionPane.showMessageDialog(this,
                "<html>File Excel berhasil disimpan:<br>" + file.getAbsolutePath() + "</html>",
                "Export Berhasil", JOptionPane.INFORMATION_MESSAGE);
        } catch(IOException ex){
            JOptionPane.showMessageDialog(this,"Gagal ekspor: "+ex.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);
        }
    }

    private void exportCSV() {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("laporan_"+new SimpleDateFormat("yyyyMMdd_HHmm").format(new Date())+".csv"));
        fc.setFileFilter(new FileNameExtensionFilter("CSV Files","csv"));
        if(fc.showSaveDialog(this)!=JFileChooser.APPROVE_OPTION) return;
        File f=ensureExt(fc.getSelectedFile(),".csv");
        try(PrintWriter pw=new PrintWriter(new OutputStreamWriter(new FileOutputStream(f),"UTF-8"))){
            pw.println("\uFEFF" + // BOM for Excel
                "No. Faktur,Tanggal,Customer,Kasir,Total Belanja,Uang Bayar,Kembalian");
            for(Penjualan p:filtered)
                pw.printf("%s,%s,%s,%s,%.0f,%.0f,%.0f%n",
                    p.getNoFaktur(), sdf.format(p.getTglTransaksi()),
                    csvEsc(p.getNamaCustomer()), csvEsc(p.getNamaUser()),
                    p.getTotalBayar(), p.getUangBayar(), p.getKembalian());
            JOptionPane.showMessageDialog(this,"File disimpan:\n"+f.getAbsolutePath(),"Export Berhasil",JOptionPane.INFORMATION_MESSAGE);
        } catch(IOException ex){ JOptionPane.showMessageDialog(this,"Gagal ekspor: "+ex.getMessage(),"Error",JOptionPane.ERROR_MESSAGE); }
    }

    private void exportTXT() {
        JFileChooser fc=new JFileChooser();
        fc.setSelectedFile(new File("laporan_"+new SimpleDateFormat("yyyyMMdd_HHmm").format(new Date())+".txt"));
        fc.setFileFilter(new FileNameExtensionFilter("Text Files","txt"));
        if(fc.showSaveDialog(this)!=JFileChooser.APPROVE_OPTION) return;
        File f=ensureExt(fc.getSelectedFile(),".txt");
        try(PrintWriter pw=new PrintWriter(new OutputStreamWriter(new FileOutputStream(f),"UTF-8"))){
            pw.println("========================================");
            pw.println("       LAPORAN PENJUALAN BERKAH JAYA");
            pw.println("  Cetak: "+new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new Date()));
            pw.println("========================================");
            double grandTotal=0;
            for(Penjualan p:filtered){
                pw.println("Faktur   : "+p.getNoFaktur());
                pw.println("Tanggal  : "+sdf.format(p.getTglTransaksi()));
                pw.println("Customer : "+p.getNamaCustomer());
                pw.println("Kasir    : "+p.getNamaUser());
                pw.printf ("Total    : %s%n",rupiah.format(p.getTotalBayar()));
                pw.printf ("Bayar    : %s%n",rupiah.format(p.getUangBayar()));
                pw.printf ("Kembali  : %s%n",rupiah.format(p.getKembalian()));
                pw.println("----------------------------------------");
                grandTotal+=p.getTotalBayar();
            }
            pw.println("========================================");
            pw.println("TOTAL PENDAPATAN : "+rupiah.format(grandTotal));
            pw.println("JUMLAH TRANSAKSI : "+filtered.size());
            pw.println("========================================");
            JOptionPane.showMessageDialog(this,"File disimpan:\n"+f.getAbsolutePath(),"Export Berhasil",JOptionPane.INFORMATION_MESSAGE);
        } catch(IOException ex){ JOptionPane.showMessageDialog(this,"Gagal ekspor: "+ex.getMessage(),"Error",JOptionPane.ERROR_MESSAGE); }
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  HELPERS
    // ═══════════════════════════════════════════════════════════════════════════
    private JSpinner buildDateSpinner(Date init) {
        SpinnerDateModel model = new SpinnerDateModel(init, null, null, Calendar.DAY_OF_MONTH);
        JSpinner sp = new JSpinner(model);
        sp.setEditor(new JSpinner.DateEditor(sp,"dd/MM/yyyy"));
        sp.setBackground(ThemeUtil.INPUT_BG); sp.setForeground(ThemeUtil.BRIGHT);
        sp.setFont(ThemeUtil.FONT_BODY);
        JSpinner.DateEditor de=(JSpinner.DateEditor)sp.getEditor();
        de.getTextField().setBackground(ThemeUtil.INPUT_BG);
        de.getTextField().setForeground(ThemeUtil.BRIGHT);
        de.getTextField().setCaretColor(ThemeUtil.LIME);
        de.getTextField().setBorder(new EmptyBorder(4,6,4,6));
        sp.setBorder(new LineBorder(ThemeUtil.STROKE,1,true));
        return sp;
    }

    private Date minusMonths(int m) {
        Calendar c=Calendar.getInstance(); c.add(Calendar.MONTH,-m);
        c.set(Calendar.HOUR_OF_DAY,0); c.set(Calendar.MINUTE,0); c.set(Calendar.SECOND,0);
        return c.getTime();
    }

    private File ensureExt(File f, String ext){
        if(!f.getName().endsWith(ext)) f=new File(f.getAbsolutePath()+ext); return f;
    }

    private String csvEsc(String s){ return s==null?"":("\""+s.replace("\"","\"\"")+"\""); }

    private DefaultTableCellRenderer moneyR(Color textColor){
        return new DefaultTableCellRenderer(){
            @Override public Component getTableCellRendererComponent(JTable t,Object v,boolean sel,boolean foc,int r,int c){
                super.getTableCellRendererComponent(t,v,sel,foc,r,c);
                setHorizontalAlignment(RIGHT); setBorder(new EmptyBorder(0,4,0,14));
                if(v instanceof Double) setText(rupiah.format(v));
                if(sel){setBackground(new Color(0x1F2A14));setForeground(ThemeUtil.LIME);}
                else{setBackground(r%2==0?ThemeUtil.ELEVATED:new Color(0x16161F));setForeground(textColor);}
                return this;
            }
        };
    }

    private JPanel darkCard(){
        JPanel p=new JPanel(){
            @Override protected void paintComponent(Graphics g){
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(ThemeUtil.ELEVATED);g2.fillRoundRect(0,0,getWidth()-1,getHeight()-1,14,14);
                g2.setColor(ThemeUtil.STROKE);g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,14,14);
                g2.dispose();super.paintComponent(g);
            }
        };
        p.setOpaque(false);p.setBorder(new EmptyBorder(0,0,0,0));return p;
    }

    private JButton btn(String txt,Color bg,Color fg){
        JButton b=ThemeUtil.createButton(txt,bg,fg);
        b.setBorder(BorderFactory.createCompoundBorder(new LineBorder(ThemeUtil.STROKE,1,true),new EmptyBorder(8,12,8,12)));
        return b;
    }
}

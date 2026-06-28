package berkahjaya.ui;

import berkahjaya.dao.BarangDAO;
import berkahjaya.dao.KategoriDAO;
import berkahjaya.model.Barang;
import berkahjaya.model.Kategori;
import berkahjaya.model.User;
import berkahjaya.util.ThemeUtil;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class BarangPanel extends JPanel {

    private final boolean     isAdmin;
    private final BarangDAO   dao     = new BarangDAO();
    private final KategoriDAO katDAO  = new KategoriDAO();
    private final NumberFormat rupiah = NumberFormat.getCurrencyInstance(new Locale("id","ID"));

    private DefaultTableModel     tableModel;
    private JTable                table;
    private JTextField            txtId, txtNama, txtHarga, txtStok, txtSearch;
    private JComboBox<Kategori>   cmbKategori;
    private JPanel                formPanel;

    public BarangPanel(User user) {
        this.isAdmin = "admin".equalsIgnoreCase(user.getLevel());
        setBackground(ThemeUtil.BASE);
        setLayout(new BorderLayout(0,12));
        setBorder(new EmptyBorder(16,16,16,16));
        buildUI(); applyRole(); loadTable();
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  BUILD UI
    // ═══════════════════════════════════════════════════════════════════════════
    private void buildUI() {
        formPanel = buildFormCard();
        add(formPanel, BorderLayout.NORTH);
        add(buildTableSection(), BorderLayout.CENTER);
    }

    private JPanel buildFormCard() {
        JPanel card = darkCard();
        card.setLayout(new BorderLayout(0,10));
        card.add(sec("FORM DATA BARANG"), BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(0,6,0,6); gc.gridy = 0;

        // Labels row
        String[] lbls  = {"ID Barang (auto)","Nama Barang","Kategori","Harga Jual (Rp)","Stok"};
        double[] wts   = {0.7, 1.6, 1.2, 1.0, 0.5};
        for (int i=0; i<lbls.length; i++) {
            gc.gridx=i; gc.weightx=wts[i];
            JLabel l = new JLabel(lbls[i]);
            l.setFont(new Font("Segoe UI",Font.BOLD,9));
            l.setForeground(ThemeUtil.DIM);
            fields.add(l, gc);
        }
        // Extra col for '+' button label
        gc.gridx=5; gc.weightx=0;
        fields.add(new JLabel(""), gc);

        // Inputs row
        gc.gridy=1; gc.insets=new Insets(4,6,0,6);

        txtId = ThemeUtil.createTextField("(otomatis)");
        txtId.setEditable(false); txtId.setForeground(ThemeUtil.DIM);
        gc.gridx=0; gc.weightx=0.7; fields.add(txtId, gc);

        txtNama = ThemeUtil.createTextField("Nama produk");
        gc.gridx=1; gc.weightx=1.6; fields.add(txtNama, gc);

        // Kategori combo + tombol '+'
        JPanel katPanel = new JPanel(new BorderLayout(4,0));
        katPanel.setOpaque(false);
        cmbKategori = new JComboBox<>();
        ThemeUtil.styleComboBox(cmbKategori);
        loadKategoriCombo();

        JButton btnAddKat = new JButton("+") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color bg = getModel().isRollover()
                    ? ThemeUtil.LIME
                    : new Color(ThemeUtil.LIME.getRed(),ThemeUtil.LIME.getGreen(),ThemeUtil.LIME.getBlue(),180);
                g2.setColor(bg);
                g2.fillRoundRect(0,0,getWidth()-1,getHeight()-1,8,8);
                g2.dispose(); super.paintComponent(g);
            }
        };
        btnAddKat.setFont(new Font("Segoe UI",Font.BOLD,16));
        btnAddKat.setForeground(ThemeUtil.BASE);
        btnAddKat.setContentAreaFilled(false);
        btnAddKat.setBorderPainted(false);
        btnAddKat.setFocusPainted(false);
        btnAddKat.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnAddKat.setPreferredSize(new Dimension(34,34));
        btnAddKat.setToolTipText("Tambah kategori baru");
        btnAddKat.setVisible(isAdmin);
        btnAddKat.addActionListener(e -> showKategoriDialog());

        katPanel.add(cmbKategori, BorderLayout.CENTER);
        katPanel.add(btnAddKat,   BorderLayout.EAST);

        gc.gridx=2; gc.weightx=1.2; fields.add(katPanel, gc);

        txtHarga = ThemeUtil.createTextField("0");
        gc.gridx=3; gc.weightx=1.0; fields.add(txtHarga, gc);

        txtStok = ThemeUtil.createTextField("0");
        gc.gridx=4; gc.weightx=0.5; fields.add(txtStok, gc);

        card.add(fields, BorderLayout.CENTER);

        // Action buttons
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0));
        btns.setOpaque(false);
        JButton btnClear  = btn("✕  Clear",   ThemeUtil.ELEVATED,   ThemeUtil.GHOST);
        JButton btnDelete = btn("🗑  Hapus",  new Color(0x3A1020),  ThemeUtil.RED);
        JButton btnUpdate = btn("✏  Update",  new Color(0x1A3A5C),  ThemeUtil.CYAN);
        JButton btnSave   = btn("💾  Simpan", ThemeUtil.LIME,       ThemeUtil.BASE);
        btns.add(btnClear); btns.add(btnDelete); btns.add(btnUpdate); btns.add(btnSave);
        card.add(btns, BorderLayout.SOUTH);

        btnSave.addActionListener(e   -> save());
        btnUpdate.addActionListener(e -> update());
        btnDelete.addActionListener(e -> delete());
        btnClear.addActionListener(e  -> clearForm());

        return card;
    }

    // ── Kategori Dialog (admin only) ──────────────────────────────────────────
    private void showKategoriDialog() {
        if (!isAdmin) { denied(); return; }

        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
            "Kelola Kategori", true);
        dlg.setSize(420, 380);
        dlg.setLocationRelativeTo(this);
        dlg.setUndecorated(false);

        JPanel root = new JPanel(new BorderLayout(0,10));
        root.setBackground(ThemeUtil.BASE);
        root.setBorder(new EmptyBorder(16,16,16,16));
        dlg.setContentPane(root);

        // List kategori
        DefaultListModel<Kategori> listModel = new DefaultListModel<>();
        JList<Kategori> listKat = new JList<>(listModel);
        listKat.setBackground(ThemeUtil.ELEVATED);
        listKat.setForeground(ThemeUtil.BODY);
        listKat.setFont(ThemeUtil.FONT_BODY);
        listKat.setSelectionBackground(new Color(0x1F2A14));
        listKat.setSelectionForeground(ThemeUtil.LIME);
        listKat.setBorder(new EmptyBorder(4,8,4,8));
        refreshKategoriList(listModel);

        JScrollPane scroll = new JScrollPane(listKat);
        scroll.setBorder(new LineBorder(ThemeUtil.STROKE,1,true));
        scroll.getViewport().setBackground(ThemeUtil.ELEVATED);
        root.add(scroll, BorderLayout.CENTER);

        // Input + buttons
        JPanel bottom = new JPanel(new BorderLayout(8,8));
        bottom.setOpaque(false);

        JTextField txtKatNama = ThemeUtil.createTextField("Nama kategori baru...");
        bottom.add(txtKatNama, BorderLayout.CENTER);

        JPanel btnRow = new JPanel(new GridLayout(1,3,8,0));
        btnRow.setOpaque(false);
        JButton btnTambah = btn("＋ Tambah", ThemeUtil.LIME,         ThemeUtil.BASE);
        JButton btnEdit   = btn("✏ Rename",  new Color(0x1A3A5C),    ThemeUtil.CYAN);
        JButton btnHapus  = btn("🗑 Hapus",  new Color(0x3A1020),    ThemeUtil.RED);
        btnRow.add(btnTambah); btnRow.add(btnEdit); btnRow.add(btnHapus);
        bottom.add(btnRow, BorderLayout.SOUTH);

        JLabel hint = new JLabel("Pilih kategori dari daftar, lalu Edit/Hapus");
        hint.setFont(ThemeUtil.FONT_SMALL); hint.setForeground(ThemeUtil.DIM);
        hint.setBorder(new EmptyBorder(4,0,0,0));
        bottom.add(hint, BorderLayout.NORTH);
        root.add(bottom, BorderLayout.SOUTH);

        // Events
        btnTambah.addActionListener(e -> {
            String nm = txtKatNama.getText().trim();
            if (nm.isEmpty()) { JOptionPane.showMessageDialog(dlg,"Nama kategori kosong."); return; }
            if (katDAO.save(nm)) {
                JOptionPane.showMessageDialog(dlg, "Kategori \""+nm+"\" berhasil ditambahkan.");
                txtKatNama.setText(""); refreshKategoriList(listModel); loadKategoriCombo();
            } else JOptionPane.showMessageDialog(dlg,"Gagal menambahkan.","Error",JOptionPane.ERROR_MESSAGE);
        });

        btnEdit.addActionListener(e -> {
            Kategori sel = listKat.getSelectedValue();
            if (sel==null){JOptionPane.showMessageDialog(dlg,"Pilih kategori dari daftar.");return;}
            String nm=txtKatNama.getText().trim();
            if(nm.isEmpty()){JOptionPane.showMessageDialog(dlg,"Masukkan nama baru di kolom input.");return;}
            if(katDAO.update(sel.getIdKategori(),nm)){
                JOptionPane.showMessageDialog(dlg,"Kategori diperbarui.");
                txtKatNama.setText(""); refreshKategoriList(listModel); loadKategoriCombo();
            } else JOptionPane.showMessageDialog(dlg,"Gagal mengupdate.","Error",JOptionPane.ERROR_MESSAGE);
        });

        btnHapus.addActionListener(e -> {
            Kategori sel=listKat.getSelectedValue();
            if(sel==null){JOptionPane.showMessageDialog(dlg,"Pilih kategori dari daftar.");return;}
            int c=JOptionPane.showConfirmDialog(dlg,"Hapus kategori \""+sel.getNamaKategori()+"\"?\n(Barang dengan kategori ini tidak bisa dihapus)","Konfirmasi",JOptionPane.YES_NO_OPTION);
            if(c==JOptionPane.YES_OPTION){
                if(katDAO.delete(sel.getIdKategori())){
                    JOptionPane.showMessageDialog(dlg,"Kategori dihapus.");
                    refreshKategoriList(listModel); loadKategoriCombo();
                } else JOptionPane.showMessageDialog(dlg,"Gagal. Kategori mungkin masih dipakai barang.","Error",JOptionPane.ERROR_MESSAGE);
            }
        });

        // Double-click to fill input
        listKat.addMouseListener(new java.awt.event.MouseAdapter(){
            public void mouseClicked(java.awt.event.MouseEvent e){
                if(e.getClickCount()==2&&listKat.getSelectedValue()!=null)
                    txtKatNama.setText(listKat.getSelectedValue().getNamaKategori());
            }
        });

        dlg.setVisible(true);
        loadTable(); // refresh after dialog closes
    }

    private void refreshKategoriList(DefaultListModel<Kategori> model) {
        model.clear();
        for (Kategori k : katDAO.getAll()) model.addElement(k);
    }

    private void loadKategoriCombo() {
        Kategori sel = (Kategori) cmbKategori.getSelectedItem();
        cmbKategori.removeAllItems();
        List<Kategori> list = katDAO.getAll();
        for (Kategori k : list) cmbKategori.addItem(k);
        // Restore selection
        if (sel != null)
            for (int i=0; i<cmbKategori.getItemCount(); i++)
                if (cmbKategori.getItemAt(i).getIdKategori()==sel.getIdKategori())
                    { cmbKategori.setSelectedIndex(i); break; }
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  TABLE SECTION
    // ═══════════════════════════════════════════════════════════════════════════
    private JPanel buildTableSection() {
        JPanel wrap = new JPanel(new BorderLayout(0,10));
        wrap.setOpaque(false);

        JPanel bar = new JPanel(new BorderLayout(8,0));
        bar.setOpaque(false);
        txtSearch = ThemeUtil.createTextField("  🔍  Cari nama / ID / kategori barang...");
        JButton btnRefresh = btn("↻  Refresh", ThemeUtil.ELEVATED, ThemeUtil.BODY);
        bar.add(txtSearch, BorderLayout.CENTER);
        bar.add(btnRefresh, BorderLayout.EAST);
        wrap.add(bar, BorderLayout.NORTH);

        JPanel tcard = darkCard();
        tcard.setLayout(new BorderLayout());
        tcard.setBorder(new EmptyBorder(0,0,0,0));

        tableModel = new DefaultTableModel(
            new String[]{"ID Barang","Nama Barang","Kategori","Harga Jual","Stok"},0){
            @Override public boolean isCellEditable(int r,int c){ return false; }
        };
        table = new JTable(tableModel);
        ThemeUtil.styleTable(table);
        table.getColumnModel().getColumn(0).setMaxWidth(90);
        table.getColumnModel().getColumn(2).setPreferredWidth(130);
        table.getColumnModel().getColumn(3).setPreferredWidth(140);
        table.getColumnModel().getColumn(4).setMaxWidth(70);

        // Harga
        table.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer(){
            @Override public Component getTableCellRendererComponent(JTable t,Object v,boolean sel,boolean foc,int r,int c){
                super.getTableCellRendererComponent(t,v,sel,foc,r,c);
                setHorizontalAlignment(RIGHT); setBorder(new EmptyBorder(0,4,0,14));
                if(!sel){setBackground(r%2==0?ThemeUtil.ELEVATED:new Color(0x16161F));setForeground(ThemeUtil.BODY);}
                else{setBackground(new Color(0x1F2A14));setForeground(ThemeUtil.LIME);}
                return this;
            }
        });

        // Stok — merah/kuning/hijau
        table.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer(){
            @Override public Component getTableCellRendererComponent(JTable t,Object v,boolean sel,boolean foc,int r,int c){
                super.getTableCellRendererComponent(t,v,sel,foc,r,c);
                setHorizontalAlignment(CENTER); setBorder(new EmptyBorder(0,4,0,4));
                try {
                    int s=Integer.parseInt(v.toString());
                    if(!sel){
                        setForeground(s<=5?ThemeUtil.RED:s<=10?ThemeUtil.AMBER:ThemeUtil.GREEN);
                        setBackground(r%2==0?ThemeUtil.ELEVATED:new Color(0x16161F));
                        setFont(s<=10?ThemeUtil.FONT_BOLD:ThemeUtil.FONT_BODY);
                    } else{setBackground(new Color(0x1F2A14));setForeground(ThemeUtil.LIME);}
                } catch(Exception ignored){}
                return this;
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(ThemeUtil.ELEVATED);
        tcard.add(scroll);
        wrap.add(tcard, BorderLayout.CENTER);

        // Selection → fill form
        table.getSelectionModel().addListSelectionListener(e -> {
            if(!e.getValueIsAdjusting()&&table.getSelectedRow()>=0&&isAdmin){
                int r=table.getSelectedRow();
                txtId.setText(tableModel.getValueAt(r,0).toString());
                txtNama.setText(tableModel.getValueAt(r,1).toString());
                String katNama=tableModel.getValueAt(r,2).toString();
                for(int i=0;i<cmbKategori.getItemCount();i++)
                    if(cmbKategori.getItemAt(i).getNamaKategori().equalsIgnoreCase(katNama))
                        {cmbKategori.setSelectedIndex(i);break;}
                txtHarga.setText(tableModel.getValueAt(r,3).toString().replaceAll("[^0-9]",""));
                txtStok.setText(tableModel.getValueAt(r,4).toString());
            }
        });

        txtSearch.addKeyListener(new KeyAdapter(){
            @Override public void keyReleased(KeyEvent e){ search(); }
        });
        btnRefresh.addActionListener(e -> { txtSearch.setText(""); loadTable(); });

        return wrap;
    }

    public void applyRole() {
        formPanel.setVisible(isAdmin);
        if (isAdmin) { loadKategoriCombo(); txtId.setText(dao.generateId()); }
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  DATA OPS
    // ═══════════════════════════════════════════════════════════════════════════
    private void loadTable() {
        tableModel.setRowCount(0);
        for(Barang b: dao.getAll())
            tableModel.addRow(new Object[]{
                b.getIdBarang(), b.getNamaBarang(), b.getNamaKategori(),
                rupiah.format(b.getHargaJual()), b.getStok()
            });
    }

    private void save() {
        if(!isAdmin){denied();return;}
        String nm=txtNama.getText().trim();
        if(nm.isEmpty()){warn("Nama Barang wajib diisi.");return;}
        if(cmbKategori.getItemCount()==0){warn("Belum ada kategori. Tambahkan kategori dulu dengan tombol +");return;}
        double h; int s;
        try{
            h=Double.parseDouble(txtHarga.getText().trim().replaceAll("[^0-9]",""));
            s=Integer.parseInt(txtStok.getText().trim().isEmpty()?"0":txtStok.getText().trim());
        } catch(Exception ex){warn("Harga dan Stok harus angka.");return;}
        if(h<0||s<0){warn("Harga/Stok tidak boleh negatif.");return;}
        String id=dao.generateId();
        int katId=((Kategori)cmbKategori.getSelectedItem()).getIdKategori();
        if(dao.save(new Barang(id,katId,nm,"-",h,s)))
            {ok("Barang disimpan. ID: "+id);loadTable();clearForm();}
        else warn("Gagal menyimpan.");
    }

    private void update() {
        if(!isAdmin){denied();return;}
        String id=txtId.getText().trim();
        if(id.isEmpty()||id.equals("(otomatis)")){warn("Pilih barang dari tabel untuk diupdate.");return;}
        String nm=txtNama.getText().trim();
        if(nm.isEmpty()){warn("Nama wajib diisi.");return;}
        double h; int s;
        try{
            h=Double.parseDouble(txtHarga.getText().trim().replaceAll("[^0-9]",""));
            s=Integer.parseInt(txtStok.getText().trim().isEmpty()?"0":txtStok.getText().trim());
        } catch(Exception ex){warn("Harga dan Stok harus angka.");return;}
        if(h<0||s<0){warn("Harga/Stok tidak boleh negatif.");return;}
        int katId=((Kategori)cmbKategori.getSelectedItem()).getIdKategori();
        if(dao.update(new Barang(id,katId,nm,"-",h,s)))
            {ok("Barang berhasil diperbarui.");loadTable();clearForm();}
        else warn("Gagal mengupdate.");
    }

    private void delete() {
        if(!isAdmin){denied();return;}
        String id=txtId.getText().trim();
        if(id.isEmpty()||id.equals("(otomatis)")){warn("Pilih barang dari tabel untuk dihapus.");return;}
        if(JOptionPane.showConfirmDialog(this,"Hapus barang "+id+"?","Konfirmasi",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION)
            if(dao.delete(id)){ok("Barang berhasil dihapus.");loadTable();clearForm();}
            else warn("Gagal hapus — barang ada di riwayat transaksi.");
    }

    private void search() {
        String q=txtSearch.getText().trim().toLowerCase();
        tableModel.setRowCount(0);
        for(Barang b:dao.getAll())
            if(b.getNamaBarang().toLowerCase().contains(q)||b.getIdBarang().toLowerCase().contains(q)
               ||(b.getNamaKategori()!=null&&b.getNamaKategori().toLowerCase().contains(q)))
                tableModel.addRow(new Object[]{
                    b.getIdBarang(),b.getNamaBarang(),b.getNamaKategori(),
                    rupiah.format(b.getHargaJual()),b.getStok()
                });
    }

    private void clearForm() {
        txtId.setText(dao.generateId());
        txtNama.setText(""); txtHarga.setText(""); txtStok.setText("");
        if(cmbKategori.getItemCount()>0) cmbKategori.setSelectedIndex(0);
        table.clearSelection();
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    private void warn(String m)  {JOptionPane.showMessageDialog(this,"<html>"+m+"</html>","Peringatan",JOptionPane.WARNING_MESSAGE);}
    private void ok(String m)    {JOptionPane.showMessageDialog(this,m,"Berhasil",JOptionPane.INFORMATION_MESSAGE);}
    private void denied()        {JOptionPane.showMessageDialog(this,"<html>Fitur ini hanya untuk <b>Admin</b>.</html>","Akses Ditolak",JOptionPane.ERROR_MESSAGE);}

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
        p.setOpaque(false);p.setBorder(new EmptyBorder(12,14,12,14));return p;
    }
    private JButton btn(String txt,Color bg,Color fg){
        JButton b=ThemeUtil.createButton(txt,bg,fg);
        b.setBorder(BorderFactory.createCompoundBorder(new LineBorder(ThemeUtil.STROKE,1,true),new EmptyBorder(8,14,8,14)));
        return b;
    }
    private JLabel sec(String t){
        JLabel l=new JLabel(t);l.setFont(new Font("Segoe UI",Font.BOLD,10));
        l.setForeground(ThemeUtil.DIM);l.setBorder(new EmptyBorder(0,2,8,2));return l;
    }
}

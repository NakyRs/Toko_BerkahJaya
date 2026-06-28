package berkahjaya.ui;

import berkahjaya.dao.CustomerDAO;
import berkahjaya.model.Customer;
import berkahjaya.model.User;
import berkahjaya.util.ThemeUtil;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;

public class CustomerPanel extends JPanel {

    private final boolean isAdmin;
    private final CustomerDAO dao = new CustomerDAO();

    private DefaultTableModel tableModel;
    private JTable table;
    private JTextField txtId, txtNama, txtAlamat, txtTelepon, txtSearch;
    private JPanel formPanel;

    public CustomerPanel(User user) {
        this.isAdmin = "admin".equalsIgnoreCase(user.getLevel());
        setBackground(ThemeUtil.BASE);
        setLayout(new BorderLayout(0,12));
        setBorder(new EmptyBorder(16,16,16,16));
        buildUI(); applyRole(); loadTable();
    }

    private void buildUI() {
        formPanel = buildFormCard();
        add(formPanel, BorderLayout.NORTH);
        add(buildTableSection(), BorderLayout.CENTER);
    }

    private JPanel buildFormCard() {
        JPanel card = darkCard();
        card.setLayout(new BorderLayout(0,10));
        card.add(sec("FORM DATA CUSTOMER"), BorderLayout.NORTH);

        // Inline horizontal fields
        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(0,6,0,6); gc.gridy = 0;

        String[] labels  = {"ID Customer","Nama Customer","Alamat","No. Telepon"};
        double[] weights = {0.6, 1.2, 1.8, 0.9};
        for (int i=0; i<labels.length; i++) {
            gc.gridx=i; gc.weightx=weights[i];
            JLabel l=new JLabel(labels[i]); l.setFont(new Font("Segoe UI",Font.BOLD,9)); l.setForeground(ThemeUtil.DIM);
            fields.add(l,gc);
        }
        gc.gridy=1; gc.insets=new Insets(4,6,0,6);
        txtId = ThemeUtil.createTextField("Auto");
        txtId.setEditable(false); txtId.setForeground(ThemeUtil.DIM);
        gc.gridx=0; gc.weightx=0.6; fields.add(txtId,gc);
        txtNama = ThemeUtil.createTextField("Nama lengkap");
        gc.gridx=1; gc.weightx=1.2; fields.add(txtNama,gc);
        txtAlamat = ThemeUtil.createTextField("Alamat lengkap");
        gc.gridx=2; gc.weightx=1.8; fields.add(txtAlamat,gc);
        txtTelepon = ThemeUtil.createTextField("08xx");
        gc.gridx=3; gc.weightx=0.9; fields.add(txtTelepon,gc);

        card.add(fields, BorderLayout.CENTER);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0));
        btns.setOpaque(false);
        JButton btnClear  = btn("✕  Clear",    ThemeUtil.ELEVATED,   ThemeUtil.GHOST);
        JButton btnDelete = btn("🗑  Hapus",   new Color(0x3A1020),  ThemeUtil.RED);
        JButton btnUpdate = btn("✏  Update",   new Color(0x1A3A5C),  ThemeUtil.CYAN);
        JButton btnSave   = btn("💾  Simpan",  ThemeUtil.LIME,       ThemeUtil.BASE);
        btns.add(btnClear); btns.add(btnDelete); btns.add(btnUpdate); btns.add(btnSave);
        card.add(btns, BorderLayout.SOUTH);

        btnSave.addActionListener(e -> save());
        btnUpdate.addActionListener(e -> update());
        btnDelete.addActionListener(e -> delete());
        btnClear.addActionListener(e -> clearForm());
        return card;
    }

    private JPanel buildTableSection() {
        JPanel wrap = new JPanel(new BorderLayout(0,10));
        wrap.setOpaque(false);

        JPanel bar = new JPanel(new BorderLayout(8,0)); bar.setOpaque(false);
        txtSearch = ThemeUtil.createTextField("  🔍  Cari nama / ID / telepon customer...");
        JButton btnRefresh = btn("↻  Refresh",ThemeUtil.ELEVATED,ThemeUtil.BODY);
        bar.add(txtSearch,BorderLayout.CENTER); bar.add(btnRefresh,BorderLayout.EAST);
        wrap.add(bar,BorderLayout.NORTH);

        JPanel tcard = darkCard(); tcard.setLayout(new BorderLayout()); tcard.setBorder(new EmptyBorder(0,0,0,0));
        tableModel = new DefaultTableModel(new String[]{"ID Customer","Nama Customer","Alamat","No. Telepon"},0){
            @Override public boolean isCellEditable(int r,int c){ return false; }
        };
        table = new JTable(tableModel); ThemeUtil.styleTable(table);
        table.getColumnModel().getColumn(0).setMaxWidth(110);
        table.getColumnModel().getColumn(3).setMaxWidth(150);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(ThemeUtil.ELEVATED);
        tcard.add(scroll); wrap.add(tcard,BorderLayout.CENTER);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()&&table.getSelectedRow()>=0&&isAdmin) {
                int r=table.getSelectedRow();
                txtId.setText(tableModel.getValueAt(r,0).toString());
                txtNama.setText(tableModel.getValueAt(r,1).toString());
                txtAlamat.setText(tableModel.getValueAt(r,2).toString());
                txtTelepon.setText(tableModel.getValueAt(r,3).toString());
            }
        });
        // Realtime search
        txtSearch.addKeyListener(new java.awt.event.KeyAdapter(){
            @Override public void keyReleased(java.awt.event.KeyEvent e){ search(); }
        });
        btnRefresh.addActionListener(e -> { txtSearch.setText(""); loadTable(); });
        return wrap;
    }

    public void applyRole() { formPanel.setVisible(isAdmin); }

    private void loadTable() {
        tableModel.setRowCount(0);
        for (Customer c : dao.getAll())
            tableModel.addRow(new Object[]{c.getIdCustomer(),c.getNamaCustomer(),c.getAlamat(),c.getTelepon()});
        if (isAdmin) txtId.setText(dao.generateId());
    }

    private void save() {
        if (!isAdmin) { denied(); return; }
        String nm=txtNama.getText().trim(); if (nm.isEmpty()) { warn("Nama wajib diisi."); return; }
        String tel=txtTelepon.getText().trim();
        if (!tel.isEmpty()&&!tel.matches("0[0-9]{8,14}")) { warn("Format telepon tidak valid."); return; }
        if (dao.save(new Customer(txtId.getText().trim(),nm,txtAlamat.getText().trim(),tel)))
            { ok("Customer berhasil disimpan."); loadTable(); clearForm(); }
        else warn("Gagal menyimpan. ID mungkin sudah ada.");
    }

    private void update() {
        if (!isAdmin) { denied(); return; }
        String id=txtId.getText().trim(); if (id.isEmpty()) { warn("Pilih customer dari tabel."); return; }
        String nm=txtNama.getText().trim(); if (nm.isEmpty()) { warn("Nama wajib diisi."); return; }
        String tel=txtTelepon.getText().trim();
        if (!tel.isEmpty()&&!tel.matches("0[0-9]{8,14}")) { warn("Format telepon tidak valid."); return; }
        if (dao.update(new Customer(id,nm,txtAlamat.getText().trim(),tel)))
            { ok("Data diperbarui."); loadTable(); clearForm(); }
        else warn("Gagal mengupdate.");
    }

    private void delete() {
        if (!isAdmin) { denied(); return; }
        String id=txtId.getText().trim(); if (id.isEmpty()) { warn("Pilih customer dari tabel."); return; }
        if (JOptionPane.showConfirmDialog(this,"Hapus customer "+id+"?","Konfirmasi",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION)
            if (dao.delete(id)) { ok("Customer dihapus."); loadTable(); clearForm(); }
            else warn("Gagal hapus — ada riwayat transaksi.");
    }

    private void search() {
        String q=txtSearch.getText().trim().toLowerCase(); tableModel.setRowCount(0);
        for (Customer c : dao.getAll())
            if (c.getNamaCustomer().toLowerCase().contains(q)||c.getIdCustomer().toLowerCase().contains(q)||c.getTelepon().contains(q))
                tableModel.addRow(new Object[]{c.getIdCustomer(),c.getNamaCustomer(),c.getAlamat(),c.getTelepon()});
    }

    private void clearForm() {
        txtNama.setText(""); txtAlamat.setText(""); txtTelepon.setText("");
        if (isAdmin) txtId.setText(dao.generateId()); table.clearSelection();
    }

    private void warn(String m)  { JOptionPane.showMessageDialog(this,"<html>"+m+"</html>","Peringatan",JOptionPane.WARNING_MESSAGE); }
    private void ok(String m)    { JOptionPane.showMessageDialog(this,m,"Berhasil",JOptionPane.INFORMATION_MESSAGE); }
    private void denied()        { JOptionPane.showMessageDialog(this,"<html>Fitur ini hanya untuk <b>Admin</b>.</html>","Akses Ditolak",JOptionPane.ERROR_MESSAGE); }

    private JPanel darkCard() {
        JPanel p=new JPanel(){
            @Override protected void paintComponent(Graphics g){
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(ThemeUtil.ELEVATED);g2.fillRoundRect(0,0,getWidth()-1,getHeight()-1,14,14);
                g2.setColor(ThemeUtil.STROKE);g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,14,14);
                g2.dispose();super.paintComponent(g);
            }
        };
        p.setOpaque(false); p.setBorder(new EmptyBorder(12,14,12,14)); return p;
    }

    private JButton btn(String txt, Color bg, Color fg) {
        JButton b=ThemeUtil.createButton(txt,bg,fg);
        b.setBorder(BorderFactory.createCompoundBorder(new LineBorder(ThemeUtil.STROKE,1,true),new EmptyBorder(8,14,8,14)));
        return b;
    }

    private JLabel sec(String t) {
        JLabel l=new JLabel(t); l.setFont(new Font("Segoe UI",Font.BOLD,10));
        l.setForeground(ThemeUtil.DIM); l.setBorder(new EmptyBorder(0,2,8,2)); return l;
    }
}

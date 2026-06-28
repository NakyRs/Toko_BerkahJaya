package berkahjaya.ui;

import berkahjaya.dao.UserDAO;
import berkahjaya.model.User;
import berkahjaya.util.ThemeUtil;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;

public class UserPanel extends JPanel {

    private final UserDAO dao = new UserDAO();
    private DefaultTableModel tableModel;
    private JTable table;
    private JTextField txtId, txtUsername, txtPassword, txtNama;
    private JComboBox<String> cmbLevel;

    public UserPanel() {
        setBackground(ThemeUtil.BASE);
        setLayout(new BorderLayout(0,12));
        setBorder(new EmptyBorder(16,16,16,16));
        buildUI(); loadTable();
    }

    private void buildUI() {
        // ── TOP: form inline ──────────────────────────────────────────────
        JPanel formCard = darkCard();
        formCard.setLayout(new BorderLayout(0,10));

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);
        topRow.add(sec("KELOLA USER / KASIR"), BorderLayout.WEST);
        // Admin badge
        JLabel badge = new JLabel("  ⚠  Fitur eksklusif Admin  ") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(ThemeUtil.AMBER.getRed(),ThemeUtil.AMBER.getGreen(),ThemeUtil.AMBER.getBlue(),20));
                g2.fillRoundRect(0,0,getWidth()-1,getHeight()-1,20,20);
                g2.dispose(); super.paintComponent(g);
            }
        };
        badge.setFont(new Font("Segoe UI Emoji",Font.BOLD,10));
        badge.setForeground(ThemeUtil.AMBER);
        badge.setOpaque(false);
        badge.setBorder(new EmptyBorder(4,10,4,10));
        topRow.add(badge, BorderLayout.EAST);
        formCard.add(topRow, BorderLayout.NORTH);

        // Inline fields
        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(0,6,0,6); gc.gridy=0;

        String[] labels  = {"ID","Username","Password","Nama Lengkap","Level"};
        double[] weights = {0.3, 0.8, 0.8, 1.2, 0.5};
        for (int i=0;i<labels.length;i++) {
            gc.gridx=i; gc.weightx=weights[i];
            JLabel l=new JLabel(labels[i]); l.setFont(new Font("Segoe UI Emoji",Font.BOLD,9)); l.setForeground(ThemeUtil.DIM);
            fields.add(l,gc);
        }
        gc.gridy=1; gc.insets=new Insets(4,6,0,6);
        txtId=ThemeUtil.createTextField("auto"); txtId.setEditable(false); txtId.setForeground(ThemeUtil.DIM);
        gc.gridx=0; gc.weightx=0.3; fields.add(txtId,gc);
        txtUsername=ThemeUtil.createTextField("username");
        gc.gridx=1; gc.weightx=0.8; fields.add(txtUsername,gc);
        txtPassword=ThemeUtil.createTextField("password");
        gc.gridx=2; gc.weightx=0.8; fields.add(txtPassword,gc);
        txtNama=ThemeUtil.createTextField("Nama lengkap");
        gc.gridx=3; gc.weightx=1.2; fields.add(txtNama,gc);
        cmbLevel=new JComboBox<>(new String[]{"kasir","admin"}); ThemeUtil.styleComboBox(cmbLevel);
        gc.gridx=4; gc.weightx=0.5; fields.add(cmbLevel,gc);

        formCard.add(fields, BorderLayout.CENTER);

        JPanel btns=new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0)); btns.setOpaque(false);
        JButton btnClear  = btn("✕  Clear",   ThemeUtil.ELEVATED,  ThemeUtil.GHOST);
        JButton btnDelete = btn("🗑  Hapus",  new Color(0x3A1020), ThemeUtil.RED);
        JButton btnUpdate = btn("✏  Update",  new Color(0x1A3A5C), ThemeUtil.CYAN);
        JButton btnSave   = btn("＋  Tambah", ThemeUtil.LIME,      ThemeUtil.BASE);
        btns.add(btnClear); btns.add(btnDelete); btns.add(btnUpdate); btns.add(btnSave);
        formCard.add(btns, BorderLayout.SOUTH);

        add(formCard, BorderLayout.NORTH);

        // ── CENTER: tabel ─────────────────────────────────────────────────
        JPanel tcard = darkCard(); tcard.setLayout(new BorderLayout()); tcard.setBorder(new EmptyBorder(0,0,0,0));
        JPanel tTopRow = new JPanel(new BorderLayout(8,0)); tTopRow.setOpaque(false); tTopRow.setBorder(new EmptyBorder(10,14,8,14));
        JLabel tSec = sec("DAFTAR USER TERDAFTAR"); tSec.setBorder(new EmptyBorder(0,0,0,0));
        JTextField txtSearchUser = ThemeUtil.createTextField("  🔍  Cari username / nama...");
        JButton btnRefreshUser = btn("↻",ThemeUtil.ELEVATED,ThemeUtil.GHOST);
        btnRefreshUser.setBorder(BorderFactory.createCompoundBorder(new LineBorder(ThemeUtil.STROKE,1,true),new EmptyBorder(6,10,6,10)));
        tTopRow.add(tSec, BorderLayout.WEST); tTopRow.add(txtSearchUser,BorderLayout.CENTER); tTopRow.add(btnRefreshUser,BorderLayout.EAST);
        tcard.add(tTopRow, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new String[]{"ID","Username","Nama Lengkap","Level"},0){
            @Override public boolean isCellEditable(int r,int c){ return false; }
        };
        table = new JTable(tableModel); ThemeUtil.styleTable(table);
        table.getColumnModel().getColumn(0).setMaxWidth(44);
        table.getColumnModel().getColumn(1).setMaxWidth(160);
        table.getColumnModel().getColumn(3).setMaxWidth(90);

        // Color-coded level
        table.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer(){
            @Override public Component getTableCellRendererComponent(JTable t,Object v,boolean sel,boolean foc,int r,int c){
                super.getTableCellRendererComponent(t,v,sel,foc,r,c);
                setHorizontalAlignment(CENTER); setBorder(new EmptyBorder(0,8,0,8));
                boolean adm="admin".equals(v);
                if (!sel) {
                    setForeground(adm?ThemeUtil.AMBER:ThemeUtil.GREEN);
                    setBackground(r%2==0?ThemeUtil.ELEVATED:new Color(0x16161F));
                    setFont(ThemeUtil.FONT_BOLD);
                }
                return this;
            }
        });

        JScrollPane scroll=new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(ThemeUtil.ELEVATED);
        tcard.add(scroll, BorderLayout.CENTER);
        add(tcard, BorderLayout.CENTER);

        // Events
        table.getSelectionModel().addListSelectionListener(e->{
            if (!e.getValueIsAdjusting()&&table.getSelectedRow()>=0){
                int r=table.getSelectedRow();
                txtId.setText(tableModel.getValueAt(r,0).toString());
                txtUsername.setText(tableModel.getValueAt(r,1).toString());
                txtNama.setText(tableModel.getValueAt(r,2).toString());
                cmbLevel.setSelectedItem(tableModel.getValueAt(r,3).toString());
                txtPassword.setText("");
            }
        });
        btnSave.addActionListener(e->save());
        btnUpdate.addActionListener(e->update());
        btnDelete.addActionListener(e->delete());
        btnClear.addActionListener(e->clearForm());
        txtSearchUser.addKeyListener(new java.awt.event.KeyAdapter(){
            @Override public void keyReleased(java.awt.event.KeyEvent e){ filterUsers(txtSearchUser); }
        });
        btnRefreshUser.addActionListener(e->{ txtSearchUser.setText(""); loadTable(); });
    }

    private void filterUsers(JTextField txtSearchUser) {
        String q = txtSearchUser.getText().trim().toLowerCase();
        tableModel.setRowCount(0);
        for (User u : dao.getAll())
            if (u.getUsername().toLowerCase().contains(q) || u.getNamaLengkap().toLowerCase().contains(q)
                || u.getLevel().toLowerCase().contains(q))
                tableModel.addRow(new Object[]{u.getIdUser(),u.getUsername(),u.getNamaLengkap(),u.getLevel()});
    }

    private void loadTable(){
        tableModel.setRowCount(0);
        for (User u:dao.getAll())
            tableModel.addRow(new Object[]{u.getIdUser(),u.getUsername(),u.getNamaLengkap(),u.getLevel()});
    }

    private void save(){
        String un=txtUsername.getText().trim(),pw=txtPassword.getText().trim(),nm=txtNama.getText().trim();
        if (un.isEmpty()||pw.isEmpty()||nm.isEmpty()){ warn("Semua field wajib diisi."); return; }
        if (dao.save(new User(0,un,pw,nm,(String)cmbLevel.getSelectedItem())))
            { ok("User berhasil ditambahkan."); loadTable(); clearForm(); }
        else warn("Gagal. Username mungkin sudah ada.");
    }
    private void update(){
        String id=txtId.getText().trim(); if(id.isEmpty()){warn("Pilih user dari tabel.");return;}
        String un=txtUsername.getText().trim(),nm=txtNama.getText().trim();
        if(un.isEmpty()||nm.isEmpty()){warn("Username dan nama wajib diisi.");return;}
        if(dao.update(new User(Integer.parseInt(id),un,txtPassword.getText().trim(),nm,(String)cmbLevel.getSelectedItem())))
            {ok("User diperbarui.");loadTable();clearForm();}
        else warn("Gagal mengupdate.");
    }
    private void delete(){
        String id=txtId.getText().trim(); if(id.isEmpty()){warn("Pilih user dari tabel.");return;}
        if(JOptionPane.showConfirmDialog(this,"Hapus user ini?","Konfirmasi",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION)
            if(dao.delete(Integer.parseInt(id))){ok("User dihapus.");loadTable();clearForm();}
            else warn("Gagal menghapus.");
    }
    private void clearForm(){txtId.setText("");txtUsername.setText("");txtPassword.setText("");txtNama.setText("");cmbLevel.setSelectedIndex(0);table.clearSelection();}

    private void warn(String m){JOptionPane.showMessageDialog(this,"<html>"+m+"</html>","Peringatan",JOptionPane.WARNING_MESSAGE);}
    private void ok(String m)  {JOptionPane.showMessageDialog(this,m,"Berhasil",JOptionPane.INFORMATION_MESSAGE);}

    private JPanel darkCard(){
        JPanel p=new JPanel(){@Override protected void paintComponent(Graphics g){Graphics2D g2=(Graphics2D)g.create();g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);g2.setColor(ThemeUtil.ELEVATED);g2.fillRoundRect(0,0,getWidth()-1,getHeight()-1,14,14);g2.setColor(ThemeUtil.STROKE);g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,14,14);g2.dispose();super.paintComponent(g);}};
        p.setOpaque(false);p.setBorder(new EmptyBorder(12,14,12,14));return p;
    }
    private JButton btn(String txt,Color bg,Color fg){JButton b=ThemeUtil.createButton(txt,bg,fg);b.setBorder(BorderFactory.createCompoundBorder(new LineBorder(ThemeUtil.STROKE,1,true),new EmptyBorder(8,14,8,14)));return b;}
    private JLabel sec(String t){JLabel l=new JLabel(t);l.setFont(new Font("Segoe UI Emoji",Font.BOLD,10));l.setForeground(ThemeUtil.DIM);l.setBorder(new EmptyBorder(0,2,8,2));return l;}
}

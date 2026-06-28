package berkahjaya.ui;

import berkahjaya.model.User;
import berkahjaya.util.ThemeUtil;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;

public class MainFrame extends JFrame {

    private final User    currentUser;
    private final boolean isAdmin;

    private JPanel contentArea;
    private JLabel lblPageTitle, lblClock, lblBreadcrumb;
    private final Map<String, JPanel> railBtns = new LinkedHashMap<>();
    private String activePage = "";

    // Pages
    private DashboardPanel dashboardPanel;
    private TransaksiPanel transaksiPanel;
    private BarangPanel    barangPanel;
    private CustomerPanel  customerPanel;
    private LaporanPanel   laporanPanel;
    private UserPanel      userPanel;

    public MainFrame(User user) {
        this.currentUser = user;
        this.isAdmin     = "admin".equalsIgnoreCase(user.getLevel());
        initUI();
        startClock();
        showPage("dashboard");
    }

    private void initUI() {
        setTitle("Berkah Jaya POS");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1280, 760);
        setMinimumSize(new Dimension(1024, 640));
        setLocationRelativeTo(null);

        // Root: dark background
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(ThemeUtil.BASE);
        setContentPane(root);

        root.add(buildRail(),    BorderLayout.WEST);
        root.add(buildTopbar(),  BorderLayout.NORTH);

        contentArea = new JPanel(new BorderLayout());
        contentArea.setBackground(ThemeUtil.BASE);
        root.add(contentArea, BorderLayout.CENTER);
    }

    // ── ICON RAIL (64px) ─────────────────────────────────────────────────────
    private JPanel buildRail() {
        JPanel rail = new JPanel(null) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(ThemeUtil.SURFACE);
                g2.fillRect(0,0,getWidth(),getHeight());
                // right border
                g2.setColor(ThemeUtil.STROKE);
                g2.drawLine(getWidth()-1,0,getWidth()-1,getHeight());
                g2.dispose();
            }
        };
        rail.setPreferredSize(new Dimension(64,0));
        rail.setOpaque(false);

        // Logo mark at top
        JLabel logo = new JLabel("◆", SwingConstants.CENTER);
        logo.setFont(new Font("Segoe UI Emoji",Font.BOLD,20));
        logo.setForeground(ThemeUtil.LIME);
        logo.setBounds(0,18,64,28);
        rail.add(logo);

        // Separator
        JSeparator sep = new JSeparator();
        sep.setForeground(ThemeUtil.STROKE);
        sep.setBounds(10,56,44,1);
        rail.add(sep);

        // Nav items: icon, tooltip, pageId
        Object[][] nav = {
            {"⌂","Dashboard","dashboard"},
            {"🧾","Transaksi","transaksi"},
            {"▦","Data Barang","barang"},
            {"◎","Data Customer","customer"},
            {"=","Laporan","laporan"},
        };

        int y = 70;
        for (Object[] n : nav) {
            String icon   = (String)n[0];
            String tip    = (String)n[1];
            String pageId = (String)n[2];
            JPanel btn = makeRailBtn(icon, tip, pageId);
            btn.setBounds(10, y, 44, 44);
            rail.add(btn);
            railBtns.put(pageId, btn);
            y += 52;
        }

        if (isAdmin) {
            JSeparator sep2 = new JSeparator();
            sep2.setForeground(ThemeUtil.STROKE);
            sep2.setBounds(10,y+2,44,1);
            rail.add(sep2);
            y += 10;
            JPanel btnUser = makeRailBtn("⚙","Kelola User","user");
            btnUser.setBounds(10, y+2, 44, 44);
            rail.add(btnUser);
            railBtns.put("user", btnUser);
            y += 52;
        }

        // Bottom: user avatar + logout
        JPanel avatar = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0x1F2A14));
                g2.fillOval(0,0,getWidth()-1,getHeight()-1);
                g2.setColor(ThemeUtil.LIME_DIM);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawOval(0,0,getWidth()-1,getHeight()-1);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        avatar.setOpaque(false);
        avatar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        avatar.setToolTipText(currentUser.getNamaLengkap() + " [" + currentUser.getLevel().toUpperCase() + "] — Klik untuk logout");
        String initials = currentUser.getNamaLengkap().trim().substring(0,1).toUpperCase();
        JLabel avLbl = new JLabel(initials, SwingConstants.CENTER);
        avLbl.setFont(new Font("Segoe UI Emoji",Font.BOLD,16));
        avLbl.setForeground(ThemeUtil.LIME);
        avatar.add(avLbl);
        avatar.setBounds(10,680-56,44,44);
        avatar.addMouseListener(new MouseAdapter(){
            public void mouseClicked(MouseEvent e){ doLogout(); }
        });
        rail.add(avatar);

        return rail;
    }

    private JPanel makeRailBtn(String icon, String tooltip, String pageId) {
        JPanel btn = new JPanel(new GridBagLayout()) {
            private boolean hov = false;
            {
                addMouseListener(new MouseAdapter(){
                    public void mouseEntered(MouseEvent e){ hov=true; repaint(); }
                    public void mouseExited(MouseEvent e) { hov=false; repaint(); }
                    public void mouseClicked(MouseEvent e){ showPage(pageId); }
                });
            }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                boolean active = pageId.equals(activePage);
                if (active) {
                    g2.setColor(new Color(0x1F2A14));
                    g2.fillRoundRect(0,0,getWidth()-1,getHeight()-1,10,10);
                    g2.setColor(new Color(ThemeUtil.LIME.getRed(),ThemeUtil.LIME.getGreen(),ThemeUtil.LIME.getBlue(),160));
                    g2.setStroke(new BasicStroke(1.5f));
                    g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,10,10);
                } else if (hov) {
                    g2.setColor(ThemeUtil.MUTED);
                    g2.fillRoundRect(0,0,getWidth()-1,getHeight()-1,10,10);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setOpaque(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setToolTipText(tooltip);

        JLabel lbl = new JLabel(icon, SwingConstants.CENTER);
        lbl.setFont(new Font("Segoe UI Emoji",Font.BOLD,18));
        lbl.setForeground(pageId.equals(activePage) ? ThemeUtil.LIME : ThemeUtil.GHOST);
        btn.add(lbl);
        btn.putClientProperty("iconLabel", lbl);
        btn.putClientProperty("pageId",    pageId);
        return btn;
    }

    // ── TOPBAR ────────────────────────────────────────────────────────────────
    private JPanel buildTopbar() {
        JPanel bar = new JPanel(null) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(ThemeUtil.SURFACE);
                g2.fillRect(0,0,getWidth(),getHeight());
                g2.setColor(ThemeUtil.STROKE);
                g2.drawLine(0,getHeight()-1,getWidth(),getHeight()-1);
                g2.dispose();
            }
        };
        bar.setOpaque(false);
        bar.setPreferredSize(new Dimension(0,56));

        // Breadcrumb
        lblBreadcrumb = new JLabel("Berkah Jaya  /");
        lblBreadcrumb.setFont(new Font("Segoe UI Emoji",Font.PLAIN,12));
        lblBreadcrumb.setForeground(ThemeUtil.DIM);
        lblBreadcrumb.setBounds(20,16,160,22);
        bar.add(lblBreadcrumb);

        lblPageTitle = new JLabel("Dashboard");
        lblPageTitle.setName("pageTitle");
        lblPageTitle.setFont(new Font("Segoe UI Emoji",Font.BOLD,14));
        lblPageTitle.setForeground(ThemeUtil.BRIGHT);
        lblPageTitle.setBounds(166,16,260,22);
        bar.add(lblPageTitle);

        // Role badge
        JLabel roleBadge = new JLabel(isAdmin ? " ADMIN " : " KASIR ") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                Color bc = isAdmin ? ThemeUtil.AMBER : ThemeUtil.GREEN;
                g2.setColor(new Color(bc.getRed(),bc.getGreen(),bc.getBlue(),30));
                g2.fillRoundRect(0,0,getWidth(),getHeight(),6,6);
                g2.setColor(bc);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,6,6);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        roleBadge.setFont(new Font("Segoe UI Emoji",Font.BOLD,10));
        roleBadge.setForeground(isAdmin ? ThemeUtil.AMBER : ThemeUtil.GREEN);
        roleBadge.setOpaque(false);
        roleBadge.setBounds(430,18,60,20);
        bar.add(roleBadge);

        lblClock = new JLabel("", SwingConstants.RIGHT);
        lblClock.setFont(new Font("Consolas",Font.PLAIN,12));
        lblClock.setForeground(ThemeUtil.DIM);
        bar.add(lblClock);

        return bar;
    }

    // ── PAGE ROUTING ──────────────────────────────────────────────────────────
    public void showPage(String pageId) {
        if ("user".equals(pageId) && !isAdmin) {
            JOptionPane.showMessageDialog(this,
                "<html>Halaman <b>Kelola User</b> hanya untuk <b>Admin</b>.</html>",
                "Akses Ditolak", JOptionPane.WARNING_MESSAGE);
            return;
        }

        activePage = pageId;

        // Update rail button states
        for (Map.Entry<String, JPanel> e : railBtns.entrySet()) {
            JPanel btn = e.getValue();
            JLabel lbl = (JLabel) btn.getClientProperty("iconLabel");
            if (lbl != null)
                lbl.setForeground(e.getKey().equals(pageId) ? ThemeUtil.LIME : ThemeUtil.GHOST);
            btn.repaint();
        }

        contentArea.removeAll();
        JPanel page;
        String title;

        switch (pageId) {
            case "transaksi":
                if (transaksiPanel==null) transaksiPanel=new TransaksiPanel(currentUser);
                page=transaksiPanel; title="Transaksi Penjualan"; break;
            case "barang":
                if (barangPanel==null) barangPanel=new BarangPanel(currentUser);
                else barangPanel.applyRole();
                page=barangPanel; title="Data Barang"+(isAdmin?"":" — Hanya Lihat"); break;
            case "customer":
                if (customerPanel==null) customerPanel=new CustomerPanel(currentUser);
                else customerPanel.applyRole();
                page=customerPanel; title="Data Customer"+(isAdmin?"":" — Hanya Lihat"); break;
            case "laporan":
                if (laporanPanel==null) laporanPanel=new LaporanPanel();
                else laporanPanel.refresh();
                page=laporanPanel; title="Laporan Penjualan"; break;
            case "user":
                if (userPanel==null) userPanel=new UserPanel();
                page=userPanel; title="Kelola User"; break;
            default:
                if (dashboardPanel==null) dashboardPanel=new DashboardPanel(currentUser);
                else dashboardPanel.refresh();
                page=dashboardPanel; title="Dashboard"; break;
        }

        contentArea.add(page, BorderLayout.CENTER);
        contentArea.revalidate();
        contentArea.repaint();
        lblPageTitle.setText(title);
        lblBreadcrumb.setText("Berkah Jaya  /");
    }

    private void doLogout() {
        int c = JOptionPane.showConfirmDialog(this,
            "<html>Logout dari sesi <b>" + currentUser.getNamaLengkap() + "</b>?</html>",
            "Konfirmasi Logout", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (c==JOptionPane.YES_OPTION) {
            new LoginForm().setVisible(true); dispose();
        }
    }

    private void startClock() {
        Timer t = new Timer(1000, e -> {
            String txt = new SimpleDateFormat("EEE dd MMM yyyy  HH:mm:ss",
                new java.util.Locale("id","ID")).format(new Date());
            lblClock.setText(txt + "  ");
            int w = getWidth()-64;
            lblClock.setBounds(w-280,16,272,22);
        });
        t.start();
    }
}

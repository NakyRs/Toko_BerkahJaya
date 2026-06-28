package berkahjaya.ui;

import berkahjaya.dao.UserDAO;
import berkahjaya.model.User;
import berkahjaya.util.ThemeUtil;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;

public class LoginForm extends JFrame {

    private final UserDAO dao = new UserDAO();
    private JTextField     txtUser;
    private JPasswordField txtPass;
    private JLabel         lblStatus;

    // Animasi — dot pulse
    private float glowPhase = 0f;
    private Timer animTimer;

    public LoginForm() { initUI(); }

    private void initUI() {
        setTitle("Berkah Jaya POS");
        setUndecorated(true);
        setSize(900, 580);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setShape(new RoundRectangle2D.Double(0,0,900,580,18,18));

        JPanel root = new JPanel(new GridLayout(1,2));
        root.setBackground(ThemeUtil.BASE);
        setContentPane(root);

        root.add(buildLeftPanel());
        root.add(buildRightPanel());

        // Start glow animation
        animTimer = new Timer(40, e -> {
            glowPhase += 0.04f;
            if (glowPhase > (float)(Math.PI*2)) glowPhase -= (float)(Math.PI*2);
            root.getComponent(0).repaint();
        });
        animTimer.start();
    }

    // ── LEFT: Branding ────────────────────────────────────────────────────────
    private JPanel buildLeftPanel() {
        JPanel p = new JPanel(null) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Base background
                g2.setColor(ThemeUtil.BASE);
                g2.fillRect(0,0,getWidth(),getHeight());

                // Animated radial glow (lime)
                float pulse = (float)(0.5 + 0.5*Math.sin(glowPhase));
                int gx=getWidth()/2, gy=getHeight()/2+40;
                RadialGradientPaint rgp = new RadialGradientPaint(
                    new Point2D.Float(gx,gy), 240,
                    new float[]{0f,1f},
                    new Color[]{
                        new Color(ThemeUtil.LIME.getRed(),ThemeUtil.LIME.getGreen(),ThemeUtil.LIME.getBlue(),
                            (int)(55*pulse)),
                        new Color(0,0,0,0)});
                g2.setPaint(rgp);
                g2.fillOval(gx-240,gy-240,480,480);

                // Dot grid pattern
                g2.setColor(new Color(0x2A2A3A));
                for (int x = 12; x < getWidth(); x+=22)
                    for (int y = 12; y < getHeight(); y+=22)
                        g2.fillOval(x-1,y-1,2,2);

                // Corner accent lines (top-left)
                g2.setColor(ThemeUtil.LIME);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawLine(30,30,80,30);
                g2.drawLine(30,30,30,80);

                // Bottom-right corner
                g2.drawLine(getWidth()-30,getHeight()-30,getWidth()-80,getHeight()-30);
                g2.drawLine(getWidth()-30,getHeight()-30,getWidth()-30,getHeight()-80);

                g2.dispose();
                super.paintComponent(g);
            }
        };
        p.setOpaque(false);

        // Logo mark — geometric diamond
        JLabel logoMark = new JLabel("◆") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // glow behind
                float pulse = (float)(0.5 + 0.5*Math.sin(glowPhase));
                g2.setColor(new Color(ThemeUtil.LIME.getRed(),ThemeUtil.LIME.getGreen(),ThemeUtil.LIME.getBlue(),(int)(80*pulse)));
                g2.fillOval(-8,-8,getWidth()+16,getHeight()+16);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        logoMark.setFont(new Font("Segoe UI Emoji",Font.BOLD,36));
        logoMark.setForeground(ThemeUtil.LIME);
        logoMark.setBounds(60,90,60,50);
        p.add(logoMark);

        JLabel brandName = new JLabel("BERKAH");
        brandName.setFont(new Font("Segoe UI",Font.BOLD,44));
        brandName.setForeground(ThemeUtil.BRIGHT);
        brandName.setBounds(58,148,300,54);
        p.add(brandName);

        JLabel brandName2 = new JLabel("JAYA");
        brandName2.setFont(new Font("Segoe UI",Font.BOLD,44));
        brandName2.setForeground(ThemeUtil.LIME);
        brandName2.setBounds(58,196,200,54);
        p.add(brandName2);

        JLabel sub = new JLabel("Point of Sale System");
        sub.setFont(new Font("Segoe UI",Font.PLAIN,13));
        sub.setForeground(ThemeUtil.DIM);
        sub.setBounds(62,252,260,20);
        p.add(sub);

        // Feature pills
        String[] feats = {"Transaksi Real-time","Manajemen Stok","Laporan Lengkap"};
        int fy = 320;
        for (String feat : feats) {
            JLabel pill = new JLabel("  " + feat) {
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(new Color(0x1F2A14));
                    g2.fillRoundRect(0,0,getWidth()-1,getHeight()-1,20,20);
                    g2.setColor(new Color(ThemeUtil.LIME.getRed(),ThemeUtil.LIME.getGreen(),ThemeUtil.LIME.getBlue(),60));
                    g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,20,20);
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            pill.setFont(new Font("Segoe UI",Font.BOLD,11));
            pill.setForeground(ThemeUtil.LIME);
            pill.setOpaque(false);
            pill.setBorder(new EmptyBorder(5,12,5,16));
            int pw = 180;
            pill.setBounds(58, fy, pw, 28);
            p.add(pill);
            fy += 38;
        }

        // Version
        JLabel ver = new JLabel("v2.0 © 2025");
        ver.setFont(new Font("Segoe UI",Font.PLAIN,10));
        ver.setForeground(ThemeUtil.MUTED);
        ver.setBounds(62,510,160,16);
        p.add(ver);

        return p;
    }

    // ── RIGHT: Form ───────────────────────────────────────────────────────────
    private JPanel buildRightPanel() {
        JPanel p = new JPanel(null) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(ThemeUtil.SURFACE);
                g2.fillRect(0,0,getWidth(),getHeight());
                // subtle left border
                g2.setColor(ThemeUtil.STROKE);
                g2.drawLine(0,0,0,getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        p.setOpaque(false);

        // Drag support
        MouseAdapter drag = new MouseAdapter() {
            Point start;
            public void mousePressed(MouseEvent e)  { start=e.getPoint(); }
            public void mouseDragged(MouseEvent e)  {
                Point loc=getLocation();
                setLocation(loc.x+e.getX()-start.x, loc.y+e.getY()-start.y);
            }
        };
        p.addMouseListener(drag);
        p.addMouseMotionListener(drag);

        // Close button
        JButton btnClose = new JButton("×");
        btnClose.setFont(new Font("Segoe UI",Font.PLAIN,18));
        btnClose.setForeground(ThemeUtil.DIM);
        btnClose.setContentAreaFilled(false);
        btnClose.setBorderPainted(false);
        btnClose.setFocusPainted(false);
        btnClose.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnClose.setBounds(400,14,36,30);
        btnClose.addMouseListener(new MouseAdapter(){
            public void mouseEntered(MouseEvent e){btnClose.setForeground(ThemeUtil.RED);}
            public void mouseExited(MouseEvent e) {btnClose.setForeground(ThemeUtil.DIM);}
        });
        btnClose.addActionListener(e -> System.exit(0));
        p.add(btnClose);

        // Heading
        JLabel head = new JLabel("Selamat datang kembali");
        head.setFont(new Font("Segoe UI",Font.BOLD,20));
        head.setForeground(ThemeUtil.BRIGHT);
        head.setBounds(52,100,340,28);
        p.add(head);

        JLabel sub = new JLabel("Masuk ke sistem kasir Anda");
        sub.setFont(ThemeUtil.FONT_BODY);
        sub.setForeground(ThemeUtil.DIM);
        sub.setBounds(52,130,280,20);
        p.add(sub);

        // Divider
        JSeparator div = new JSeparator();
        div.setForeground(ThemeUtil.STROKE);
        div.setBounds(52,164,336,1);
        p.add(div);

        // Username
        JLabel lblU = new JLabel("USERNAME");
        lblU.setFont(new Font("Segoe UI",Font.BOLD,10));
        lblU.setForeground(ThemeUtil.DIM);
        lblU.setBounds(52,182,200,14);
        p.add(lblU);

        txtUser = ThemeUtil.createTextField("");
        txtUser.setBounds(52,200,336,40);
        p.add(txtUser);

        // Password
        JLabel lblP = new JLabel("PASSWORD");
        lblP.setFont(new Font("Segoe UI",Font.BOLD,10));
        lblP.setForeground(ThemeUtil.DIM);
        lblP.setBounds(52,256,200,14);
        p.add(lblP);

        txtPass = ThemeUtil.createPasswordField("");
        txtPass.setBounds(52,274,336,40);
        p.add(txtPass);

        // Status
        lblStatus = new JLabel(" ");
        lblStatus.setFont(new Font("Segoe UI",Font.PLAIN,11));
        lblStatus.setForeground(ThemeUtil.RED);
        lblStatus.setBounds(52,326,336,18);
        p.add(lblStatus);

        // Login button
        JButton btnLogin = ThemeUtil.createButton("MASUK  →", ThemeUtil.LIME, ThemeUtil.BASE);
        btnLogin.setFont(new Font("Segoe UI",Font.BOLD,13));
        btnLogin.setBounds(52,350,336,44);
        p.add(btnLogin);

        // Hint
        JLabel hint = new JLabel("Default: admin / admin123  |  kasir1 / kasir123");
        hint.setFont(new Font("Segoe UI",Font.PLAIN,10));
        hint.setForeground(ThemeUtil.MUTED);
        hint.setBounds(52,408,340,16);
        p.add(hint);

        // Events
        btnLogin.addActionListener(e -> doLogin());
        txtPass.addKeyListener(new KeyAdapter(){
            public void keyPressed(KeyEvent e){ if(e.getKeyCode()==KeyEvent.VK_ENTER) doLogin(); }
        });
        txtUser.addKeyListener(new KeyAdapter(){
            public void keyPressed(KeyEvent e){ if(e.getKeyCode()==KeyEvent.VK_ENTER) txtPass.requestFocus(); }
        });

        return p;
    }

    private void doLogin() {
        String u = txtUser.getText().trim();
        String pw = new String(txtPass.getPassword());
        if (u.isEmpty()||pw.isEmpty()) {
            lblStatus.setForeground(ThemeUtil.AMBER);
            lblStatus.setText("⚠  Username dan password tidak boleh kosong");
            return;
        }
        User user = dao.login(u, pw);
        if (user != null) {
            lblStatus.setForeground(ThemeUtil.GREEN);
            lblStatus.setText("✓  Login berhasil, memuat...");
            animTimer.stop();
            SwingUtilities.invokeLater(() -> {
                new MainFrame(user).setVisible(true);
                dispose();
            });
        } else {
            lblStatus.setForeground(ThemeUtil.RED);
            lblStatus.setText("✕  Username atau password salah");
            txtPass.setText("");
        }
    }
}

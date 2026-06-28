package berkahjaya.util;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;

/**
 * "Midnight Slate + Electric Lime"
 *
 * Inspirasi: Linear, Vercel, Raycast — dark-mode premium, minimalis tajam.
 *
 * PALETTE:
 *   BASE      #0A0A0F  — background paling gelap
 *   SURFACE   #111118  — panel / sidebar
 *   ELEVATED  #1A1A26  — card surface
 *   STROKE    #2A2A3A  — border / divider
 *   MUTED     #3D3D55  — disabled / placeholder bg
 *   DIM       #6B6B8A  — muted text
 *   GHOST     #9898B0  — secondary text
 *   BODY      #D4D4E8  — body text
 *   BRIGHT    #F0F0FA  — heading / primary text
 *   LIME      #A8FF3E  — aksen utama (electric lime)
 *   LIME_DIM  #6DBF1F  — lime gelap / hover
 *   CYAN      #3EFFD4  — aksen sekunder
 *   RED       #FF4D6A  — danger
 *   AMBER     #FFB547  — warning
 *   GREEN     #2ECC8F  — success
 */
public class ThemeUtil {

    // ── Core Palette ─────────────────────────────────────────────────────────
    public static final Color BASE     = new Color(0x0A0A0F);
    public static final Color SURFACE  = new Color(0x111118);
    public static final Color ELEVATED = new Color(0x1A1A26);
    public static final Color STROKE   = new Color(0x2A2A3A);
    public static final Color MUTED    = new Color(0x3D3D55);
    public static final Color DIM      = new Color(0x6B6B8A);
    public static final Color GHOST    = new Color(0x9898B0);
    public static final Color BODY     = new Color(0xD4D4E8);
    public static final Color BRIGHT   = new Color(0xF0F0FA);
    public static final Color LIME     = new Color(0xA8FF3E);
    public static final Color LIME_DIM = new Color(0x6DBF1F);
    public static final Color CYAN     = new Color(0x3EFFD4);
    public static final Color RED      = new Color(0xFF4D6A);
    public static final Color AMBER    = new Color(0xFFB547);
    public static final Color GREEN    = new Color(0x2ECC8F);

    // ── Legacy aliases (untuk panel yang masih pakai nama lama) ──────────────
    public static final Color PRIMARY      = SURFACE;
    public static final Color SECONDARY    = ELEVATED;
    public static final Color ACCENT       = LIME;
    public static final Color HIGHLIGHT    = LIME;
    public static final Color CARD         = ELEVATED;
    public static final Color TEXT_DARK    = BRIGHT;
    public static final Color TEXT_MUTED   = DIM;
    public static final Color TEXT_LIGHT   = BRIGHT;
    public static final Color SUCCESS      = GREEN;
    public static final Color WARNING      = AMBER;
    public static final Color DANGER       = RED;
    public static final Color BORDER_COLOR = STROKE;
    public static final Color INPUT_BG     = new Color(0x16161F);
    public static final Color SIDEBAR_BG   = SURFACE;
    public static final Color OBSIDIAN     = BASE;
    public static final Color PAPER        = ELEVATED;
    public static final Color DIVIDER      = STROKE;
    public static final Color CLAY         = DIM;
    public static final Color STONE        = GHOST;
    public static final Color TERRACOTTA   = LIME;
    public static final Color EMBER        = CYAN;
    public static final Color SAGE         = GREEN;
    public static final Color CRIMSON      = RED;
    public static final Color GOLD         = AMBER;
    public static final Color SAND         = SURFACE;
    public static final Color INPUT_BORDER = STROKE;

    // ── Typography ────────────────────────────────────────────────────────────
    public static final Font FONT_DISPLAY = new Font("Segoe UI Emoji", Font.BOLD,  26);
    public static final Font FONT_TITLE   = new Font("Segoe UI Emoji", Font.BOLD,  18);
    public static final Font FONT_HEADING = new Font("Segoe UI Emoji", Font.BOLD,  14);
    public static final Font FONT_SUBHEAD = new Font("Segoe UI Emoji", Font.PLAIN, 12);
    public static final Font FONT_BODY    = new Font("Segoe UI Emoji", Font.PLAIN, 12);
    public static final Font FONT_BOLD    = new Font("Segoe UI Emoji", Font.BOLD,  12);
    public static final Font FONT_SMALL   = new Font("Segoe UI Emoji", Font.PLAIN, 11);
    public static final Font FONT_MONO    = new Font("Consolas",  Font.BOLD,  14);
    public static final Font FONT_NUMBER  = new Font("Segoe UI Emoji", Font.BOLD,  20);

    // ── Card ──────────────────────────────────────────────────────────────────
    public static JPanel card(int radius, int elevation) {
        return new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (elevation > 0) {
                    g2.setColor(new Color(0, 0, 0, 60));
                    g2.fillRoundRect(2, 4, getWidth()-2, getHeight()-2, radius, radius);
                }
                g2.setColor(ELEVATED);
                g2.fillRoundRect(0, 0, getWidth()-1, getHeight()-1, radius, radius);
                g2.setColor(STROKE);
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, radius, radius);
                g2.dispose();
                super.paintComponent(g);
            }
        };
    }

    public static JPanel colorCard(Color bg, Color border, int radius) {
        return new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth()-1, getHeight()-1, radius, radius);
                if (border != null) { g2.setColor(border); g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,radius,radius); }
                g2.dispose();
                super.paintComponent(g);
            }
        };
    }

    // ── Button ────────────────────────────────────────────────────────────────
    public static JButton createButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text) {
            private boolean hov = false;
            { addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { hov=true; repaint(); }
                public void mouseExited(MouseEvent e)  { hov=false; repaint(); }
            }); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color c = getModel().isPressed() ? bg.darker()
                        : hov ? brighten(bg, 0.15f) : bg;
                g2.setColor(c);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                // subtle top highlight
                g2.setColor(new Color(255,255,255,18));
                g2.fillRoundRect(0, 0, getWidth(), getHeight()/2, 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setForeground(fg);
        btn.setFont(FONT_BOLD);
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(9, 16, 9, 16));
        return btn;
    }

    // ── TextField ─────────────────────────────────────────────────────────────
    public static JTextField createTextField(String placeholder) {
        JTextField f = new JTextField() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(INPUT_BG);
                g2.fillRoundRect(0,0,getWidth()-1,getHeight()-1,7,7);
                if (hasFocus()) {
                    g2.setColor(new Color(LIME.getRed(),LIME.getGreen(),LIME.getBlue(),100));
                    g2.setStroke(new BasicStroke(1.5f));
                    g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,7,7);
                } else {
                    g2.setColor(STROKE);
                    g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,7,7);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        f.setFont(FONT_BODY);
        f.setBackground(INPUT_BG);
        f.setForeground(BRIGHT);
        f.setCaretColor(LIME);
        f.setOpaque(false);
        f.setBorder(new EmptyBorder(8, 11, 8, 11));
        return f;
    }

    public static JPasswordField createPasswordField(String ph) {
        JPasswordField f = new JPasswordField() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(INPUT_BG);
                g2.fillRoundRect(0,0,getWidth()-1,getHeight()-1,7,7);
                if (hasFocus()) {
                    g2.setColor(new Color(LIME.getRed(),LIME.getGreen(),LIME.getBlue(),100));
                    g2.setStroke(new BasicStroke(1.5f));
                    g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,7,7);
                } else {
                    g2.setColor(STROKE);
                    g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,7,7);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        f.setFont(FONT_BODY);
        f.setBackground(INPUT_BG);
        f.setForeground(BRIGHT);
        f.setCaretColor(LIME);
        f.setOpaque(false);
        f.setBorder(new EmptyBorder(8, 11, 8, 11));
        return f;
    }

    // ── ComboBox ──────────────────────────────────────────────────────────────
    public static void styleComboBox(JComboBox<?> c) {
        c.setFont(FONT_BODY);
        c.setBackground(INPUT_BG);
        c.setForeground(BRIGHT);
        c.setBorder(new LineBorder(STROKE, 1, true));
        c.setRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(
                    JList<?> list, Object val, int idx, boolean sel, boolean foc) {
                super.getListCellRendererComponent(list,val,idx,sel,foc);
                setBorder(new EmptyBorder(6,10,6,10));
                setFont(FONT_BODY);
                if (sel) { setBackground(new Color(0x1F2A14)); setForeground(LIME); }
                else     { setBackground(ELEVATED);             setForeground(BODY); }
                return this;
            }
        });
        ((JComponent)c.getEditor().getEditorComponent()).setBackground(INPUT_BG);
    }

    // ── Table ─────────────────────────────────────────────────────────────────
    public static void styleTable(JTable t) {
        t.setFont(FONT_BODY);
        t.setRowHeight(38);
        t.setShowVerticalLines(false);
        t.setShowHorizontalLines(true);
        t.setGridColor(STROKE);
        t.setBackground(ELEVATED);
        t.setForeground(BODY);
        t.setSelectionBackground(new Color(0x1F2A14));
        t.setSelectionForeground(LIME);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setFillsViewportHeight(true);

        JTableHeader h = t.getTableHeader();
        h.setFont(new Font("Segoe UI Emoji", Font.BOLD, 11));
        h.setBackground(SURFACE);
        h.setForeground(DIM);
        h.setPreferredSize(new Dimension(0, 38));
        h.setBorder(new MatteBorder(0,0,1,0,STROKE));
        h.setReorderingAllowed(false);

        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(
                    JTable tbl, Object val, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(tbl,val,sel,foc,row,col);
                setBorder(new EmptyBorder(0,12,0,12));
                setFont(FONT_BODY);
                if (sel) {
                    setBackground(new Color(0x1F2A14));
                    setForeground(LIME);
                } else {
                    setBackground(row%2==0 ? ELEVATED : new Color(0x16161F));
                    setForeground(BODY);
                }
                return this;
            }
        });
    }

    // ── Stat Card ─────────────────────────────────────────────────────────────
    public static JPanel statCard(String label, JLabel valueLabel, Color accent) {
        JPanel p = new JPanel(null) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0,0,0,40));
                g2.fillRoundRect(2,3,getWidth()-2,getHeight()-2,14,14);
                g2.setColor(ELEVATED);
                g2.fillRoundRect(0,0,getWidth()-1,getHeight()-1,14,14);
                g2.setColor(STROKE);
                g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,14,14);
                // top accent line
                g2.setColor(accent);
                g2.setStroke(new BasicStroke(2));
                g2.drawLine(14,0,getWidth()-14,0);
                // glow behind top line
                g2.setColor(new Color(accent.getRed(),accent.getGreen(),accent.getBlue(),30));
                g2.fillRoundRect(0,0,getWidth()-1,40,14,14);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        p.setOpaque(false);

        JLabel lbl = new JLabel(label.toUpperCase());
        lbl.setFont(new Font("Segoe UI Emoji",Font.BOLD,9));
        lbl.setForeground(DIM);
        lbl.setBounds(16,16,220,12);

        valueLabel.setFont(FONT_NUMBER);
        valueLabel.setForeground(BRIGHT);
        valueLabel.setBounds(16,32,220,28);

        p.add(lbl); p.add(valueLabel);
        return p;
    }

    // ── Icon Rail Button (sidebar) ────────────────────────────────────────────
    /**
     * Buat tombol sidebar berbentuk kotak kecil untuk icon rail.
     * text: karakter unicode emoji / text singkat
     * tooltip: label yang muncul saat hover
     */
    public static JPanel iconRailBtn(String icon, String tooltip, boolean active, Runnable onClick) {
        JPanel btn = new JPanel(new GridBagLayout()) {
            private boolean hov = false;
            { addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { hov=true; repaint(); }
                public void mouseExited(MouseEvent e)  { hov=false; repaint(); }
                public void mouseClicked(MouseEvent e) { onClick.run(); }
            }); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (active) {
                    g2.setColor(new Color(0x1F2A14));
                    g2.fillRoundRect(0,0,getWidth()-1,getHeight()-1,10,10);
                    g2.setColor(new Color(LIME.getRed(),LIME.getGreen(),LIME.getBlue(),180));
                    g2.setStroke(new BasicStroke(1.5f));
                    g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,10,10);
                } else if (hov) {
                    g2.setColor(MUTED);
                    g2.fillRoundRect(0,0,getWidth()-1,getHeight()-1,10,10);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setOpaque(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setToolTipText(tooltip);
        btn.setPreferredSize(new Dimension(44,44));

        JLabel lbl = new JLabel(icon, SwingConstants.CENTER);
        lbl.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 18));
        lbl.setForeground(active ? LIME : GHOST);
        btn.add(lbl);
        return btn;
    }

    // ── Rounded Border ────────────────────────────────────────────────────────
    public static class RoundedBorder implements Border {
        private final Color color; private final int radius;
        public RoundedBorder(Color c, int r) { color=c; radius=r; }
        @Override public void paintBorder(Component c,Graphics g,int x,int y,int w,int h){
            Graphics2D g2=(Graphics2D)g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color); g2.drawRoundRect(x,y,w-1,h-1,radius,radius); g2.dispose();
        }
        @Override public Insets getBorderInsets(Component c){return new Insets(1,1,1,1);}
        @Override public boolean isBorderOpaque(){return false;}
    }

    // ── Utility ───────────────────────────────────────────────────────────────
    private static Color brighten(Color c, float f) {
        float[] hsb = Color.RGBtoHSB(c.getRed(),c.getGreen(),c.getBlue(),null);
        hsb[2] = Math.min(1f, hsb[2]+f);
        return Color.getHSBColor(hsb[0],hsb[1],hsb[2]);
    }

    // MatteBorder shortcut
    public static class MatteBorder extends javax.swing.border.MatteBorder {
        public MatteBorder(int t,int l,int b,int r,Color c){super(t,l,b,r,c);}
    }
}

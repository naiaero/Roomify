package view;

import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.border.Border;
import javax.swing.plaf.basic.BasicTabbedPaneUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.io.File;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Palet warna, tipografi, komponen Swing bergaya web modern (shadow card,
 * web navbar, sidebar nav, pill badge, hover/focus), dan pemuat aset gambar Roomify.
 */
public final class UiTheme {
    public static final Color PRIMARY = new Color(24, 34, 53);          // Deep Slate Navy
    public static final Color PRIMARY_DARK = new Color(15, 23, 42);
    public static final Color PRIMARY_SOFT = new Color(39, 53, 79);
    public static final Color ACCENT = new Color(217, 119, 6);          // Warm Amber Gold
    public static final Color ACCENT_HOVER = new Color(180, 83, 9);
    public static final Color ACCENT_SOFT = new Color(254, 243, 199);
    public static final Color BG_LIGHT = new Color(244, 247, 251);      // Web App Canvas
    public static final Color CARD_BG = Color.WHITE;
    public static final Color SURFACE_ALT = new Color(248, 250, 252);
    public static final Color BORDER = new Color(226, 232, 240);
    public static final Color BORDER_STRONG = new Color(203, 213, 225);
    public static final Color TEXT_PRIMARY = new Color(15, 23, 42);
    public static final Color TEXT_MUTED = new Color(100, 116, 139);
    public static final Color SUCCESS = new Color(21, 128, 61);
    public static final Color SUCCESS_BG = new Color(220, 252, 231);
    public static final Color INFO = new Color(29, 78, 216);
    public static final Color INFO_BG = new Color(219, 234, 254);
    public static final Color WARNING_TEXT = new Color(180, 83, 9);
    public static final Color WARNING_BG = new Color(254, 243, 199);
    public static final Color DANGER = new Color(220, 38, 38);
    public static final Color DANGER_HOVER = new Color(185, 28, 28);
    public static final Color DANGER_BG = new Color(254, 226, 226);
    public static final Color SELECTION_BG = new Color(239, 246, 255);

    private static final String UI_FONT_NAME = resolveUiFont();

    public static final Font FONT_BRAND = new Font(UI_FONT_NAME, Font.BOLD, 24);
    public static final Font FONT_HERO = new Font(UI_FONT_NAME, Font.BOLD, 22);
    public static final Font FONT_TITLE = new Font(UI_FONT_NAME, Font.BOLD, 18);
    public static final Font FONT_SUBTITLE = new Font(UI_FONT_NAME, Font.PLAIN, 13);
    public static final Font FONT_SECTION = new Font(UI_FONT_NAME, Font.BOLD, 14);
    public static final Font FONT_BODY = new Font(UI_FONT_NAME, Font.PLAIN, 13);
    public static final Font FONT_BODY_BOLD = new Font(UI_FONT_NAME, Font.BOLD, 13);
    public static final Font FONT_SMALL = new Font(UI_FONT_NAME, Font.PLAIN, 12);
    public static final Font FONT_SMALL_BOLD = new Font(UI_FONT_NAME, Font.BOLD, 12);

    private UiTheme() {}

    private static String resolveUiFont() {
        String[] available = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
        List<String> list = Arrays.asList(available);
        if (list.contains("Segoe UI")) return "Segoe UI";
        if (list.contains("Inter")) return "Inter";
        return "SansSerif";
    }

    public static void installLookAndFeel() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
            UIManager.put("control", BG_LIGHT);
            UIManager.put("nimbusBase", PRIMARY);
            UIManager.put("nimbusFocus", ACCENT);
            UIManager.put("nimbusSelectionBackground", SELECTION_BG);
            UIManager.put("TabbedPane.tabInsets", new Insets(8, 16, 8, 16));
            UIManager.put("TabbedPane.contentOpaque", Boolean.FALSE);
            UIManager.put("OptionPane.background", Color.WHITE);
            UIManager.put("Panel.background", BG_LIGHT);
        } catch (Exception ignored) {
            // Gunakan LookAndFeel default jika gagal dimuat
        }
    }

    // ---------- Asset Loaders ----------

    public static ImageIcon loadIcon(String relativePath) {
        if (relativePath == null || relativePath.isEmpty()) return null;
        String normalized = relativePath.replace('\\', '/');
        if (normalized.startsWith("/")) normalized = normalized.substring(1);

        URL url = UiTheme.class.getResource("/assets/" + normalized);
        if (url != null) {
            return new ImageIcon(url);
        }

        File[] candidates = {
                new File("src/assets/" + normalized),
                new File("assets/" + normalized),
                new File("../src/assets/" + normalized)
        };
        for (File file : candidates) {
            if (file.isFile()) {
                return new ImageIcon(file.getAbsolutePath());
            }
        }
        return null;
    }

    public static ImageIcon loadScaledIcon(String relativePath, int width, int height) {
        ImageIcon raw = loadIcon(relativePath);
        if (raw == null || raw.getIconWidth() <= 0 || raw.getIconHeight() <= 0) return raw;
        if (raw.getIconWidth() == width && raw.getIconHeight() == height) return raw;
        Image scaled = raw.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
        return new ImageIcon(scaled);
    }

    public static void applyWindowIcons(Window window) {
        List<Image> icons = new ArrayList<>();
        for (String path : new String[]{
                "brand/roomify-icon-32.png",
                "brand/roomify-icon-64.png",
                "brand/roomify-icon.png"
        }) {
            ImageIcon ic = loadIcon(path);
            if (ic != null) icons.add(ic.getImage());
        }
        if (!icons.isEmpty()) {
            window.setIconImages(icons);
        }
    }

    public static void setButtonIcon(AbstractButton button, String relativePath) {
        ImageIcon icon = loadIcon(relativePath);
        if (icon != null) {
            button.setIcon(icon);
            button.setIconTextGap(8);
        }
    }

    public static JLabel createBrandLogoLabel(boolean darkText, int width, int height) {
        String path = darkText ? "brand/roomify-logo-dark.png" : "brand/roomify-logo-light.png";
        ImageIcon logo = loadScaledIcon(path, width, height);
        if (logo != null) {
            JLabel lbl = new JLabel(logo);
            lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
            return lbl;
        }
        JLabel fallback = new JLabel("ROOMIFY");
        fallback.setFont(FONT_BRAND);
        fallback.setForeground(darkText ? PRIMARY : ACCENT);
        fallback.setAlignmentX(Component.LEFT_ALIGNMENT);
        return fallback;
    }

    // ---------- Modern & Web Buttons ----------

    public static JButton createPrimaryButton(String text) {
        return new ModernButton(text, PRIMARY, PRIMARY_SOFT, Color.WHITE, null);
    }

    public static JButton createAccentButton(String text) {
        return new ModernButton(text, ACCENT, ACCENT_HOVER, Color.WHITE, null);
    }

    public static JButton createDangerButton(String text) {
        return new ModernButton(text, DANGER, DANGER_HOVER, Color.WHITE, null);
    }

    public static JButton createSecondaryButton(String text) {
        return new ModernButton(text, Color.WHITE, SURFACE_ALT, PRIMARY, BORDER_STRONG);
    }

    public static WebNavButton createWebNavButton(String text, String iconPath) {
        return new WebNavButton(text, loadIcon(iconPath), false);
    }

    public static WebNavButton createSidebarNavButton(String text, String iconPath) {
        return new WebNavButton(text, loadIcon(iconPath), true);
    }

    // ---------- Web Cards, Badges, Headers & Inputs ----------

    public static JPanel createCardPanel() {
        return createCardPanel(new BorderLayout(0, 12), 16);
    }

    public static JPanel createCardPanel(LayoutManager layout, int padding) {
        JPanel panel = new ShadowRoundedPanel(layout, 14, CARD_BG, BORDER, 2);
        panel.setBorder(BorderFactory.createEmptyBorder(padding + 1, padding + 2, padding + 3, padding + 2));
        return panel;
    }

    public static JPanel createFlatCard(LayoutManager layout, int padding, Color bg, Color stroke, int radius) {
        JPanel panel = new ShadowRoundedPanel(layout, radius, bg, stroke, 0);
        panel.setBorder(BorderFactory.createEmptyBorder(padding, padding, padding, padding));
        return panel;
    }

    public static JLabel createWebPill(String text, Color bg, Color fg) {
        JLabel pill = new JLabel(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 999, 999);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        pill.setFont(FONT_SMALL_BOLD);
        pill.setBackground(bg);
        pill.setForeground(fg);
        pill.setOpaque(false);
        pill.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        return pill;
    }

    public static void makeTabbedPaneFrameless(JTabbedPane tabs) {
        tabs.setBorder(BorderFactory.createEmptyBorder());
        tabs.setOpaque(false);
        tabs.setUI(new BasicTabbedPaneUI() {
            @Override protected int calculateTabAreaHeight(int tabPlacement, int horizRunCount, int maxTabHeight) { return 0; }
            @Override protected int calculateTabAreaWidth(int tabPlacement, int vertRunCount, int maxTabWidth) { return 0; }
            @Override protected void paintTabArea(Graphics g, int tabPlacement, int selectedIndex) {}
            @Override protected void paintContentBorder(Graphics g, int tabPlacement, int selectedIndex) {}
        });
    }

    public static JPanel createGradientHeader() {
        return new GradientHeaderPanel();
    }

    public static void styleTextField(JTextField field) {
        field.setFont(FONT_BODY);
        field.setForeground(TEXT_PRIMARY);
        field.setBackground(Color.WHITE);
        field.setOpaque(true);
        field.setBorder(createInputBorder(BORDER_STRONG));
        field.setPreferredSize(new Dimension(260, 38));
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                field.setBorder(createInputBorder(ACCENT));
                field.repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                field.setBorder(createInputBorder(BORDER_STRONG));
                field.repaint();
            }
        });
    }

    public static void styleSpinner(JSpinner spinner, int width, int height) {
        spinner.setFont(FONT_BODY);
        spinner.setBackground(Color.WHITE);
        spinner.setOpaque(true);
        spinner.setBorder(BorderFactory.createCompoundBorder(
                new RoundedLineBorder(BORDER_STRONG, 1, 9, Color.WHITE),
                BorderFactory.createEmptyBorder(2, 6, 2, 4)
        ));
        spinner.setPreferredSize(new Dimension(width, height));
        JComponent editor = spinner.getEditor();
        if (editor instanceof JSpinner.DefaultEditor) {
            JFormattedTextField tf = ((JSpinner.DefaultEditor) editor).getTextField();
            tf.setFont(FONT_BODY);
            tf.setForeground(TEXT_PRIMARY);
            tf.setBackground(Color.WHITE);
            tf.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 4));
        }
    }

    public static void styleComboBox(JComboBox<?> combo, int width, int height) {
        combo.setFont(FONT_BODY);
        combo.setForeground(TEXT_PRIMARY);
        combo.setBackground(Color.WHITE);
        combo.setBorder(BorderFactory.createLineBorder(BORDER_STRONG, 1));
        int w = width > 0 ? width : combo.getPreferredSize().width;
        combo.setPreferredSize(new Dimension(w, height));
    }

    public static JPanel createLabeledFilterControl(String labelText, JComponent input) {
        JPanel box = new JPanel(new BorderLayout(0, 4));
        box.setOpaque(false);
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(FONT_SMALL);
        lbl.setForeground(TEXT_MUTED);
        box.add(lbl, BorderLayout.NORTH);
        box.add(input, BorderLayout.CENTER);
        return box;
    }

    public static JPanel createFilterButtonSlot(JButton button, int width, int height) {
        int w = Math.max(width, button.getPreferredSize().width);
        button.setPreferredSize(new Dimension(w, height));
        return createLabeledFilterControl(" ", button);
    }

    public static Border createInputBorder() {
        return createInputBorder(BORDER_STRONG);
    }

    private static Border createInputBorder(Color lineColor) {
        return BorderFactory.createCompoundBorder(
                new RoundedLineBorder(lineColor, 1, 9, Color.WHITE),
                BorderFactory.createEmptyBorder(6, 11, 6, 11)
        );
    }

    public static Border createCardBorder() {
        return BorderFactory.createCompoundBorder(
                new RoundedLineBorder(BORDER, 1, 14, CARD_BG),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)
        );
    }

    public static JPanel createAuthHeader(String title, String subtitle) {
        JPanel header = createGradientHeader();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBorder(BorderFactory.createEmptyBorder(22, 28, 22, 28));

        JLabel lblBrand = createBrandLogoLabel(false, 195, 49);

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(FONT_TITLE);
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setBorder(BorderFactory.createEmptyBorder(10, 0, 2, 0));
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSub = new JLabel(subtitle);
        lblSub.setFont(FONT_SUBTITLE);
        lblSub.setForeground(new Color(203, 213, 225));
        lblSub.setAlignmentX(Component.LEFT_ALIGNMENT);

        header.add(lblBrand);
        header.add(lblTitle);
        header.add(lblSub);
        return header;
    }

    public static JPanel createHeroSidebar(String headline, String tagline) {
        JPanel hero = new GradientHeaderPanel(true);
        hero.setLayout(new BorderLayout(0, 18));
        hero.setPreferredSize(new Dimension(365, 0));
        hero.setBorder(BorderFactory.createEmptyBorder(28, 26, 26, 26));

        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setOpaque(false);

        JLabel lblLogo = createBrandLogoLabel(false, 200, 50);
        JLabel lblHeadline = new JLabel("<html><body style='width:215px'>" + headline + "</body></html>");
        lblHeadline.setFont(FONT_HERO);
        lblHeadline.setForeground(Color.WHITE);
        lblHeadline.setBorder(BorderFactory.createEmptyBorder(18, 0, 8, 0));
        lblHeadline.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblTagline = new JLabel("<html><body style='width:215px'>" + tagline + "</body></html>");
        lblTagline.setFont(FONT_SUBTITLE);
        lblTagline.setForeground(new Color(203, 213, 225));
        lblTagline.setAlignmentX(Component.LEFT_ALIGNMENT);

        top.add(lblLogo);
        top.add(lblHeadline);
        top.add(lblTagline);

        JPanel features = new JPanel();
        features.setLayout(new BoxLayout(features, BoxLayout.Y_AXIS));
        features.setOpaque(false);
        features.add(createFeatureRow("icons/icon-verify.png", "Reservasi Kamar & Add-On", "Pilihan kamar lengkap dengan Extra Bed & Sarapan"));
        features.add(Box.createVerticalStrut(12));
        features.add(createFeatureRow("icons/icon-crown.png", "Meja Resto & Kolam Renang", "Cek jadwal meja & kuota sesi kolam secara langsung"));
        features.add(Box.createVerticalStrut(12));
        features.add(createFeatureRow("icons/icon-qr.png", "QRIS 2 Menit & Member 15%", "Bayar instan QRIS atau di tempat plus E-Receipt PNG"));

        JLabel lblFooter = new JLabel("Roomify Web Hospitality Suite");
        lblFooter.setFont(FONT_SMALL);
        lblFooter.setForeground(new Color(148, 163, 184));

        hero.add(top, BorderLayout.NORTH);
        hero.add(features, BorderLayout.CENTER);
        hero.add(lblFooter, BorderLayout.SOUTH);
        return hero;
    }

    private static JPanel createFeatureRow(String iconPath, String title, String desc) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 68));

        JLabel ic = new JLabel(loadIcon(iconPath));
        ic.setVerticalAlignment(SwingConstants.TOP);
        ic.setBorder(BorderFactory.createEmptyBorder(3, 0, 0, 0));

        JPanel text = new JPanel(new BorderLayout(0, 2));
        text.setOpaque(false);

        JLabel t = new JLabel(title);
        t.setFont(FONT_BODY_BOLD);
        t.setForeground(Color.WHITE);
        t.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 6));
        JLabel d = new JLabel("<html><body style='width:205px;margin:0'>" + desc + "</body></html>");
        d.setFont(FONT_SMALL);
        d.setForeground(new Color(186, 200, 218));

        text.add(t, BorderLayout.NORTH);
        text.add(d, BorderLayout.CENTER);
        row.add(ic, BorderLayout.WEST);
        row.add(text, BorderLayout.CENTER);
        return row;
    }

    // ---------- Modern Table & Cell Renderers ----------

    public static void styleTable(JTable table) {
        table.setFont(FONT_BODY);
        table.setRowHeight(38);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setGridColor(BORDER);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionBackground(SELECTION_BG);
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setFillsViewportHeight(true);
        table.setDefaultRenderer(Object.class, createModernCellRenderer(SwingConstants.LEFT, false));

        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_SMALL_BOLD);
        header.setPreferredSize(new Dimension(0, 38));
        header.setBackground(PRIMARY);
        header.setForeground(Color.WHITE);
        header.setReorderingAllowed(false);
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable tbl, Object value, boolean isSelected, boolean hasFocus, int row, int column
            ) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
                lbl.setBackground(SURFACE_ALT);
                lbl.setForeground(TEXT_MUTED);
                lbl.setFont(FONT_SMALL_BOLD);
                lbl.setHorizontalAlignment(SwingConstants.LEFT);
                lbl.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 2, 0, BORDER),
                        BorderFactory.createEmptyBorder(0, 10, 0, 10)
                ));
                return lbl;
            }
        });
    }

    public static DefaultTableCellRenderer createRightCellRenderer() {
        return createModernCellRenderer(SwingConstants.RIGHT, false);
    }

    public static DefaultTableCellRenderer createStatusCellRenderer() {
        return createModernCellRenderer(SwingConstants.CENTER, true);
    }

    private static DefaultTableCellRenderer createModernCellRenderer(int align, boolean statusMode) {
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable tbl, Object value, boolean isSelected, boolean hasFocus, int row, int column
            ) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
                lbl.setHorizontalAlignment(align);
                lbl.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                lbl.setFont(statusMode ? FONT_SMALL_BOLD : FONT_BODY);

                if (isSelected) {
                    lbl.setBackground(SELECTION_BG);
                    lbl.setForeground(TEXT_PRIMARY);
                } else {
                    lbl.setBackground(row % 2 == 0 ? Color.WHITE : SURFACE_ALT);
                    lbl.setForeground(TEXT_PRIMARY);
                }

                if (statusMode && value != null) {
                    String s = value.toString();
                    if ("LUNAS".equals(s) || "DIKONFIRMASI".equals(s) || "MEMBER".equals(s) || "Tersedia".equals(s)) {
                        lbl.setForeground(SUCCESS);
                        if (!isSelected) lbl.setBackground(SUCCESS_BG);
                    } else if ("MENUNGGU".equals(s) || "MENUNGGU_VERIFIKASI".equals(s)) {
                        lbl.setForeground(WARNING_TEXT);
                        if (!isSelected) lbl.setBackground(WARNING_BG);
                    } else if ("CHECK_IN".equals(s) || "CHECK_OUT".equals(s)) {
                        lbl.setForeground(INFO);
                        if (!isSelected) lbl.setBackground(INFO_BG);
                    } else if ("EXPIRED".equals(s) || "BATAL".equals(s)) {
                        lbl.setForeground(DANGER);
                        if (!isSelected) lbl.setBackground(DANGER_BG);
                    }
                }
                return lbl;
            }
        };
        renderer.setHorizontalAlignment(align);
        return renderer;
    }

    // ---------- Custom Anti-Aliased Web Swing Components ----------

    public static final class WebNavButton extends JButton {
        private final boolean darkSidebarMode;
        private boolean active;
        private boolean hovered;

        WebNavButton(String text, Icon icon, boolean darkSidebarMode) {
            super(text, icon);
            this.darkSidebarMode = darkSidebarMode;
            setFont(FONT_BODY_BOLD);
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setOpaque(false);
            setIconTextGap(9);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            if (darkSidebarMode) {
                setHorizontalAlignment(SwingConstants.LEFT);
                setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
                setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            } else {
                setBorder(BorderFactory.createEmptyBorder(9, 14, 10, 14));
            }
            updateColors();

            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hovered = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hovered = false; repaint(); }
            });
        }

        public void setActive(boolean active) {
            this.active = active;
            updateColors();
            repaint();
        }

        private void updateColors() {
            if (darkSidebarMode) {
                setForeground(active ? Color.WHITE : new Color(203, 213, 225));
            } else {
                setForeground(active ? PRIMARY : TEXT_MUTED);
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();

            if (darkSidebarMode) {
                if (active) {
                    g2.setColor(new Color(217, 119, 6, 40));
                    g2.fillRoundRect(0, 0, w, h, 10, 10);
                    g2.setColor(ACCENT);
                    g2.fillRoundRect(0, 6, 4, h - 12, 4, 4);
                } else if (hovered) {
                    g2.setColor(new Color(255, 255, 255, 18));
                    g2.fillRoundRect(0, 0, w, h, 10, 10);
                }
            } else {
                if (active) {
                    g2.setColor(ACCENT_SOFT);
                    g2.fillRoundRect(0, 2, w, h - 6, 10, 10);
                    g2.setColor(ACCENT);
                    g2.fillRoundRect(8, h - 3, w - 16, 3, 3, 3);
                } else if (hovered) {
                    g2.setColor(SURFACE_ALT);
                    g2.fillRoundRect(0, 2, w, h - 6, 10, 10);
                }
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static void applyToggleStyle(JButton button, boolean active) {
        if (button instanceof ModernButton) {
            ModernButton mb = (ModernButton) button;
            if (active) {
                mb.setPalette(PRIMARY, PRIMARY_SOFT, Color.WHITE, null);
            } else {
                mb.setPalette(Color.WHITE, SURFACE_ALT, PRIMARY, BORDER_STRONG);
            }
        }
    }

    private static final class ModernButton extends JButton {
        private Color baseBg;
        private Color hoverBg;
        private Color borderColor;
        private boolean hovered;

        ModernButton(String text, Color baseBg, Color hoverBg, Color fg, Color borderColor) {
            super(text);
            this.baseBg = baseBg;
            this.hoverBg = hoverBg;
            this.borderColor = borderColor;
            setFont(FONT_BODY_BOLD);
            setForeground(fg);
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(9, 16, 9, 16));

            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hovered = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hovered = false; repaint(); }
            });
        }

        void setPalette(Color baseBg, Color hoverBg, Color fg, Color borderColor) {
            this.baseBg = baseBg;
            this.hoverBg = hoverBg;
            this.borderColor = borderColor;
            setForeground(fg);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Color fill;
            if (!isEnabled()) {
                fill = new Color(203, 213, 225);
            } else if (getModel().isPressed()) {
                fill = hoverBg.darker();
            } else if (hovered) {
                fill = hoverBg;
            } else {
                fill = baseBg;
            }

            int w = getWidth();
            int h = getHeight();
            Shape round = new RoundRectangle2D.Float(0, 0, w - 1f, h - 1f, 10, 10);
            g2.setColor(fill);
            g2.fill(round);

            if (borderColor != null) {
                g2.setColor(isEnabled() ? borderColor : BORDER);
                g2.draw(round);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static final class ShadowRoundedPanel extends JPanel {
        private final int radius;
        private final Color fillColor;
        private final Color strokeColor;
        private final int shadowDepth;

        ShadowRoundedPanel(LayoutManager layout, int radius, Color fillColor, Color strokeColor, int shadowDepth) {
            super(layout);
            this.radius = radius;
            this.fillColor = fillColor;
            this.strokeColor = strokeColor;
            this.shadowDepth = shadowDepth;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();

            for (int i = shadowDepth; i >= 1; i--) {
                g2.setColor(new Color(15, 23, 42, 7));
                g2.fillRoundRect(i, i + 1, w - 1 - i * 2, h - 1 - i * 2, radius + 2, radius + 2);
            }

            int inset = shadowDepth > 0 ? 1 : 0;
            Shape rect = new RoundRectangle2D.Float(inset, inset, w - 1f - inset * 2, h - 1f - inset * 2, radius, radius);
            g2.setColor(fillColor);
            g2.fill(rect);
            g2.setColor(strokeColor);
            g2.draw(rect);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static final class GradientHeaderPanel extends JPanel {
        private final boolean decorativeOrbs;

        GradientHeaderPanel() {
            this(false);
        }

        GradientHeaderPanel(boolean decorativeOrbs) {
            this.decorativeOrbs = decorativeOrbs;
            setOpaque(true);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            int w = getWidth();
            int h = getHeight();
            GradientPaint gp = new GradientPaint(0, 0, PRIMARY_DARK, w, h, new Color(36, 51, 77));
            g2.setPaint(gp);
            g2.fillRect(0, 0, w, h);

            if (decorativeOrbs) {
                g2.setColor(new Color(217, 119, 6, 22));
                g2.fillOval(w - 130, -50, 210, 210);
                g2.setColor(new Color(59, 130, 246, 20));
                g2.fillOval(-60, h - 140, 200, 200);
            }

            g2.setColor(ACCENT);
            g2.fillRect(0, h - 3, w, 3);
            g2.dispose();
        }
    }

    private static final class RoundedLineBorder extends AbstractBorder {
        private final Color color;
        private final int thickness;
        private final int radius;
        private final Color fillBehind;

        RoundedLineBorder(Color color, int thickness, int radius, Color fillBehind) {
            this.color = color;
            this.thickness = thickness;
            this.radius = radius;
            this.fillBehind = fillBehind;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (fillBehind != null && c instanceof JComponent && !c.isOpaque()) {
                g2.setColor(fillBehind);
                g2.drawRoundRect(x, y, width - 1, height - 1, radius, radius);
            }
            g2.setColor(color);
            g2.setStroke(new BasicStroke(thickness));
            g2.drawRoundRect(x, y, width - 1, height - 1, radius, radius);
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(thickness, thickness, thickness, thickness);
        }
    }
}

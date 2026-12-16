package view;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.io.File;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

/**
 * Palet warna, tipografi, utilitas komponen Swing, dan pemuat aset gambar Roomify.
 */
public final class UiTheme {
    public static final Color PRIMARY = new Color(30, 41, 59);       // Slate Navy
    public static final Color PRIMARY_DARK = new Color(15, 23, 42);
    public static final Color ACCENT = new Color(217, 119, 6);       // Warm Gold
    public static final Color BG_LIGHT = new Color(248, 250, 252);
    public static final Color CARD_BG = Color.WHITE;
    public static final Color BORDER = new Color(203, 213, 225);
    public static final Color TEXT_PRIMARY = new Color(15, 23, 42);
    public static final Color TEXT_MUTED = new Color(100, 116, 139);
    public static final Color SUCCESS = new Color(21, 128, 61);
    public static final Color DANGER = new Color(185, 28, 28);

    public static final Font FONT_BRAND = new Font("SansSerif", Font.BOLD, 24);
    public static final Font FONT_TITLE = new Font("SansSerif", Font.BOLD, 18);
    public static final Font FONT_SUBTITLE = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONT_SECTION = new Font("SansSerif", Font.BOLD, 14);
    public static final Font FONT_BODY = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONT_BODY_BOLD = new Font("SansSerif", Font.BOLD, 13);
    public static final Font FONT_SMALL = new Font("SansSerif", Font.PLAIN, 12);

    private UiTheme() {}

    public static void installLookAndFeel() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    return;
                }
            }
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Gunakan LookAndFeel default jika Nimbus/System gagal dimuat
        }
    }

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

    public static JButton createPrimaryButton(String text) {
        return createStyledButton(text, PRIMARY, Color.WHITE);
    }

    public static JButton createAccentButton(String text) {
        return createStyledButton(text, ACCENT, Color.WHITE);
    }

    public static JButton createDangerButton(String text) {
        return createStyledButton(text, DANGER, Color.WHITE);
    }

    public static JButton createSecondaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BODY_BOLD);
        btn.setForeground(PRIMARY);
        btn.setBackground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                BorderFactory.createEmptyBorder(8, 16, 8, 16)
        ));
        return btn;
    }

    private static JButton createStyledButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BODY_BOLD);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));
        return btn;
    }

    public static void styleTextField(JTextField field) {
        field.setFont(FONT_BODY);
        field.setForeground(TEXT_PRIMARY);
        field.setBackground(Color.WHITE);
        field.setBorder(createInputBorder());
        field.setPreferredSize(new Dimension(260, 36));
    }

    public static Border createInputBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        );
    }

    public static Border createCardBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)
        );
    }

    public static JPanel createAuthHeader(String title, String subtitle) {
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(PRIMARY);
        header.setBorder(BorderFactory.createEmptyBorder(20, 28, 20, 28));

        JLabel lblBrand = createBrandLogoLabel(false, 200, 50);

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

    public static void styleTable(JTable table) {
        table.setFont(FONT_BODY);
        table.setRowHeight(28);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setGridColor(new Color(226, 232, 240));
        table.setShowVerticalLines(false);
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_BODY_BOLD);
        header.setBackground(PRIMARY);
        header.setForeground(Color.WHITE);
        header.setReorderingAllowed(false);
    }
}

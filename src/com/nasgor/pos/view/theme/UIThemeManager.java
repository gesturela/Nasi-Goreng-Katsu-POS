package com.nasgor.pos.view.theme;

import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.extras.FlatAnimatedLafChange;
import com.formdev.flatlaf.fonts.roboto.FlatRobotoFont;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/**
 * ╔══════════════════════════════════════════════════════╗
 * ║         NASGORKATSU UI Theme Manager                 ║
 * ║    Sistem Manajemen Inventori & Pengadaan Bahan Baku ║
 * ╚══════════════════════════════════════════════════════╝
 *
 * Cara pakai:
 *   1. Tambahkan FlatLaf dependency di project
 *   2. Panggil UIThemeManager.setup() di main() SEBELUM new JFrame()
 *   3. Pakai helper method di class ini untuk styling komponen
 *
 * Dependency Maven:
 *   <dependency>
 *     <groupId>com.formdev</groupId>
 *     <artifactId>flatlaf</artifactId>
 *     <version>3.4.1</version>
 *   </dependency>
 *   <dependency>
 *     <groupId>com.formdev</groupId>
 *     <artifactId>flatlaf-fonts-roboto</artifactId>
 *     <version>3.4.1</version>
 *   </dependency>
 */
public class UIThemeManager {

    // ═══════════════════════════════════════════════════
    //  PALET WARNA — Tema NASGORKATSU (Warm Professional)
    // ═══════════════════════════════════════════════════

    /** Warna utama: merah tua elegan */
    public static final Color PRIMARY         = new Color(0xC0392B);
    /** Warna hover primary */
    public static final Color PRIMARY_HOVER   = new Color(0xA93226);
    /** Warna primer gelap (pressed) */
    public static final Color PRIMARY_DARK    = new Color(0x922B21);
    /** Warna aksen emas */
    public static final Color ACCENT          = new Color(0xD4AC0D);
    /** Warna sukses */
    public static final Color SUCCESS         = new Color(0x1E8449);
    /** Warna warning */
    public static final Color WARNING         = new Color(0xCA6F1E);
    /** Warna danger/hapus */
    public static final Color DANGER          = new Color(0xC0392B);
    /** Warna info/biru */
    public static final Color INFO            = new Color(0x1A5276);

    // Background
    public static final Color BG_MAIN         = new Color(0xF5F5F0);
    public static final Color BG_CARD         = new Color(0xFFFFFF);
    public static final Color BG_SIDEBAR      = new Color(0x2C3E50);
    public static final Color BG_SIDEBAR_ITEM = new Color(0x34495E);
    public static final Color BG_TABLE_HEADER = new Color(0x2C3E50);
    public static final Color BG_TABLE_ROW    = new Color(0xFFFFFF);
    public static final Color BG_TABLE_ALT    = new Color(0xFAF9F7);
    public static final Color BG_TABLE_SEL    = new Color(0xFDECEC);

    // Text
    public static final Color TEXT_PRIMARY    = new Color(0x1C2833);
    public static final Color TEXT_SECONDARY  = new Color(0x5D6D7E);
    public static final Color TEXT_MUTED      = new Color(0x95A5A6);
    public static final Color TEXT_ON_DARK    = new Color(0xFFFFFF);
    public static final Color TEXT_ON_PRIMARY = new Color(0xFFFFFF);

    // Border
    public static final Color BORDER_DEFAULT  = new Color(0xD5D8DC);
    public static final Color BORDER_FOCUS    = new Color(0xC0392B);
    public static final Color BORDER_INPUT    = new Color(0xBFC9CA);

    // ═══════════════════════════════════════════════════
    //  TIPOGRAFI
    // ═══════════════════════════════════════════════════

    public static Font FONT_REGULAR;
    public static Font FONT_MEDIUM;
    public static Font FONT_BOLD;
    public static Font FONT_TITLE;
    public static Font FONT_SMALL;
    public static Font FONT_TABLE;
    public static Font FONT_TABLE_HEADER;

    // ═══════════════════════════════════════════════════
    //  UKURAN & RADIUS
    // ═══════════════════════════════════════════════════

    public static final int RADIUS_SM   = 6;
    public static final int RADIUS_MD   = 10;
    public static final int RADIUS_LG   = 14;
    public static final int BTN_HEIGHT  = 36;
    public static final int INPUT_HEIGHT = 34;

    // ═══════════════════════════════════════════════════
    //  SETUP UTAMA — Panggil ini pertama kali di main()
    // ═══════════════════════════════════════════════════

    public static void setup() {
        // 1. Install font Roboto dari FlatLaf
        FlatRobotoFont.install();

        // 2. Set font global
        initFonts();

        // 3. Terapkan FlatLaf tema terang kustom
        applyFlatLafProperties();

        // 4. Install FlatLaf
        FlatLaf.setup(new NasgorkatsuLightTheme());

        // 5. Update UI setelah properties diset
        FlatLaf.updateUI();
    }

    private static void initFonts() {
        String fontName = FlatRobotoFont.FAMILY;
        FONT_REGULAR      = new Font(fontName, Font.PLAIN,  13);
        FONT_MEDIUM       = new Font(fontName, Font.PLAIN,  13);
        FONT_BOLD         = new Font(fontName, Font.BOLD,   13);
        FONT_TITLE        = new Font(fontName, Font.BOLD,   18);
        FONT_SMALL        = new Font(fontName, Font.PLAIN,  11);
        FONT_TABLE        = new Font(fontName, Font.PLAIN,  12);
        FONT_TABLE_HEADER = new Font(fontName, Font.BOLD,   12);
    }

    private static void applyFlatLafProperties() {
        // ── Global ──────────────────────────────────────
        UIManager.put("defaultFont",                  FONT_REGULAR);
        UIManager.put("Component.arc",                RADIUS_MD);
        UIManager.put("Component.focusWidth",         2);
        UIManager.put("Component.innerFocusWidth",    1);
        UIManager.put("Component.focusColor",         BORDER_FOCUS);
        UIManager.put("Component.borderColor",        BORDER_INPUT);
        UIManager.put("Component.disabledBorderColor",new Color(0xE0E0E0));

        // ── Button ──────────────────────────────────────
        UIManager.put("Button.arc",                   RADIUS_MD);
        UIManager.put("Button.margin",                new Insets(6, 18, 6, 18));
        UIManager.put("Button.font",                  FONT_BOLD);
        UIManager.put("Button.background",            PRIMARY);
        UIManager.put("Button.foreground",            TEXT_ON_PRIMARY);
        UIManager.put("Button.hoverBackground",       PRIMARY_HOVER);
        UIManager.put("Button.pressedBackground",     PRIMARY_DARK);
        UIManager.put("Button.focusedBackground",     PRIMARY_HOVER);
        UIManager.put("Button.borderWidth",           0);
        UIManager.put("Button.shadow.color",          new Color(0x33000000, true));

        // ── TextField ───────────────────────────────────
        UIManager.put("TextField.arc",                RADIUS_SM);
        UIManager.put("TextField.margin",             new Insets(4, 10, 4, 10));
        UIManager.put("TextField.font",               FONT_REGULAR);
        UIManager.put("TextField.background",         BG_CARD);
        UIManager.put("TextField.foreground",         TEXT_PRIMARY);
        UIManager.put("TextField.caretColor",         PRIMARY);
        UIManager.put("TextField.placeholderForeground", TEXT_MUTED);
        UIManager.put("TextField.focusedBackground",  new Color(0xFFF8F8));

        // ── PasswordField ────────────────────────────────
        UIManager.put("PasswordField.arc",            RADIUS_SM);
        UIManager.put("PasswordField.margin",         new Insets(4, 10, 4, 10));
        UIManager.put("PasswordField.font",           FONT_REGULAR);
        UIManager.put("PasswordField.background",     BG_CARD);
        UIManager.put("PasswordField.foreground",     TEXT_PRIMARY);
        UIManager.put("PasswordField.caretColor",     PRIMARY);
        UIManager.put("PasswordField.showRevealButton", true);

        // ── ComboBox ─────────────────────────────────────
        UIManager.put("ComboBox.arc",                 RADIUS_SM);
        UIManager.put("ComboBox.padding",             new Insets(4, 10, 4, 10));
        UIManager.put("ComboBox.font",                FONT_REGULAR);
        UIManager.put("ComboBox.background",          BG_CARD);
        UIManager.put("ComboBox.foreground",          TEXT_PRIMARY);
        UIManager.put("ComboBox.selectionBackground", new Color(0xFDECEC));
        UIManager.put("ComboBox.selectionForeground", PRIMARY);
        UIManager.put("ComboBox.buttonBackground",    new Color(0xF0F0F0));
        UIManager.put("ComboBox.buttonArrowColor",    TEXT_SECONDARY);
        UIManager.put("ComboBox.buttonHoverArrowColor", PRIMARY);

        // ── TabbedPane ───────────────────────────────────
        UIManager.put("TabbedPane.font",              FONT_BOLD);
        UIManager.put("TabbedPane.tabArc",            RADIUS_SM);
        UIManager.put("TabbedPane.selectedBackground",BG_CARD);
        UIManager.put("TabbedPane.underlineColor",    PRIMARY);
        UIManager.put("TabbedPane.hoverColor",        new Color(0xFDECEC));
        UIManager.put("TabbedPane.focusColor",        new Color(0xFDECEC));
        UIManager.put("TabbedPane.tabInsets",         new Insets(8, 16, 8, 16));
        UIManager.put("TabbedPane.selectedForeground",PRIMARY);
        UIManager.put("TabbedPane.showTabSeparators", false);
        UIManager.put("TabbedPane.tabSeparatorColor", BORDER_DEFAULT);

        // ── Table ────────────────────────────────────────
        UIManager.put("Table.font",                   FONT_TABLE);
        UIManager.put("Table.rowHeight",              32);
        UIManager.put("Table.background",             BG_TABLE_ROW);
        UIManager.put("Table.alternateRowColor",      BG_TABLE_ALT);
        UIManager.put("Table.selectionBackground",    BG_TABLE_SEL);
        UIManager.put("Table.selectionForeground",    TEXT_PRIMARY);
        UIManager.put("Table.gridColor",              new Color(0xEBEBEB));
        UIManager.put("Table.showHorizontalLines",    true);
        UIManager.put("Table.showVerticalLines",      false);
        UIManager.put("Table.intercellSpacing",       new Dimension(0, 0));
        UIManager.put("TableHeader.font",             FONT_TABLE_HEADER);
        UIManager.put("TableHeader.background",       BG_TABLE_HEADER);
        UIManager.put("TableHeader.foreground",       TEXT_ON_DARK);
        UIManager.put("TableHeader.separatorColor",   new Color(0x3D566E));
        UIManager.put("TableHeader.bottomSeparatorColor", new Color(0x3D566E));

        // ── ScrollPane ───────────────────────────────────
        UIManager.put("ScrollPane.arc",               RADIUS_MD);
        UIManager.put("ScrollBar.width",              8);
        UIManager.put("ScrollBar.thumbArc",           999);
        UIManager.put("ScrollBar.thumb",              new Color(0xBFC9CA));
        UIManager.put("ScrollBar.thumbHover",         new Color(0x95A5A6));
        UIManager.put("ScrollBar.thumbPressed",       PRIMARY);
        UIManager.put("ScrollBar.track",              new Color(0xF2F3F4));
        UIManager.put("ScrollBar.showButtons",        false);

        // ── ToggleButton ─────────────────────────────────
        UIManager.put("ToggleButton.arc",             RADIUS_MD);
        UIManager.put("ToggleButton.font",            FONT_BOLD);
        UIManager.put("ToggleButton.margin",          new Insets(6, 18, 6, 18));
        UIManager.put("ToggleButton.background",      new Color(0xF0F0F0));
        UIManager.put("ToggleButton.foreground",      TEXT_SECONDARY);
        UIManager.put("ToggleButton.selectedBackground", PRIMARY);
        UIManager.put("ToggleButton.selectedForeground", TEXT_ON_DARK);
        UIManager.put("ToggleButton.hoverBackground", new Color(0xE8E8E8));
        UIManager.put("ToggleButton.pressedBackground",PRIMARY_DARK);

        // ── Panel ────────────────────────────────────────
        UIManager.put("Panel.background",             BG_MAIN);

        // ── Label ────────────────────────────────────────
        UIManager.put("Label.foreground",             TEXT_PRIMARY);
        UIManager.put("Label.font",                   FONT_REGULAR);

        // ── Tooltip ──────────────────────────────────────
        UIManager.put("ToolTip.background",           new Color(0x2C3E50));
        UIManager.put("ToolTip.foreground",           Color.WHITE);
        UIManager.put("ToolTip.font",                 FONT_SMALL);
        UIManager.put("ToolTip.border",               BorderFactory.createEmptyBorder(6, 10, 6, 10));

        // ── OptionPane ───────────────────────────────────
        UIManager.put("OptionPane.background",        BG_CARD);
        UIManager.put("OptionPane.messageForeground", TEXT_PRIMARY);
        UIManager.put("OptionPane.font",              FONT_REGULAR);
    }

    // ═══════════════════════════════════════════════════
    //  HELPER: BUTTON FACTORY
    // ═══════════════════════════════════════════════════

    /** Tombol utama merah — aksi utama (Simpan, Tambah) */
    public static JButton createButtonPrimary(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(PRIMARY);
        btn.setForeground(Color.WHITE);
        btn.setFont(FONT_BOLD);
        btn.setPreferredSize(new Dimension(btn.getPreferredSize().width, BTN_HEIGHT));
        btn.putClientProperty("JButton.buttonType", "");
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    /** Tombol outline — aksi sekunder (Edit, Detail) */
    public static JButton createButtonOutline(String text) {
        JButton btn = new JButton(text);
        btn.putClientProperty("JButton.buttonType", "outline");
        btn.setForeground(PRIMARY);
        btn.setFont(FONT_BOLD);
        btn.setPreferredSize(new Dimension(btn.getPreferredSize().width, BTN_HEIGHT));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    /** Tombol merah transparan — aksi hapus */
    public static JButton createButtonDanger(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(DANGER);
        btn.setForeground(Color.WHITE);
        btn.setFont(FONT_BOLD);
        btn.setPreferredSize(new Dimension(btn.getPreferredSize().width, BTN_HEIGHT));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    /** Tombol hijau — aksi sukses (Konfirmasi, Cetak) */
    public static JButton createButtonSuccess(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(SUCCESS);
        btn.setForeground(Color.WHITE);
        btn.setFont(FONT_BOLD);
        btn.setPreferredSize(new Dimension(btn.getPreferredSize().width, BTN_HEIGHT));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    /** Tombol abu — aksi netral (Batal, Reset) */
    public static JButton createButtonSecondary(String text) {
        JButton btn = new JButton(text);
        btn.putClientProperty("JButton.buttonType", "borderless");
        btn.setForeground(TEXT_SECONDARY);
        btn.setFont(FONT_BOLD);
        btn.setPreferredSize(new Dimension(btn.getPreferredSize().width, BTN_HEIGHT));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    // ═══════════════════════════════════════════════════
    //  HELPER: PANEL / CARD
    // ═══════════════════════════════════════════════════

    /** Panel kartu putih dengan shadow dan rounded corner */
    public static JPanel createCardPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(BG_CARD);
        panel.putClientProperty("FlatLaf.style",
            "border: 1,#D5D8DC,#D5D8DC,#D5D8DC,#D5D8DC;" +
            "arc: 14;");
        panel.setBorder(BorderFactory.createCompoundBorder(
            new RoundedShadowBorder(RADIUS_LG, new Color(0x22000000, true), 6),
            BorderFactory.createEmptyBorder(16, 20, 16, 20)
        ));
        return panel;
    }

    /** Panel dengan judul section bergaris bawah */
    public static JPanel createSectionPanel(String title) {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(BG_MAIN);
        panel.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(FONT_BOLD.deriveFont(14f));
        lblTitle.setForeground(PRIMARY);
        lblTitle.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 2, 0, PRIMARY),
            BorderFactory.createEmptyBorder(0, 0, 6, 0)
        ));
        panel.add(lblTitle, BorderLayout.NORTH);
        return panel;
    }

    // ═══════════════════════════════════════════════════
    //  HELPER: TEXT FIELD
    // ═══════════════════════════════════════════════════

    /** TextField dengan placeholder */
    public static JTextField createTextField(String placeholder) {
        JTextField tf = new JTextField();
        tf.putClientProperty("JTextField.placeholderText", placeholder);
        tf.setPreferredSize(new Dimension(200, INPUT_HEIGHT));
        tf.setFont(FONT_REGULAR);
        return tf;
    }

    /** PasswordField dengan reveal button */
    public static JPasswordField createPasswordField(String placeholder) {
        JPasswordField pf = new JPasswordField();
        pf.putClientProperty("JTextField.placeholderText", placeholder);
        pf.putClientProperty("JPasswordField.showRevealButton", true);
        pf.setPreferredSize(new Dimension(200, INPUT_HEIGHT));
        pf.setFont(FONT_REGULAR);
        return pf;
    }

    // ═══════════════════════════════════════════════════
    //  HELPER: LABEL
    // ═══════════════════════════════════════════════════

    /** Label form (di atas input) */
    public static JLabel createLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_MEDIUM.deriveFont(Font.BOLD));
        lbl.setForeground(TEXT_SECONDARY);
        return lbl;
    }

    /** Label judul halaman */
    public static JLabel createTitleLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_TITLE);
        lbl.setForeground(TEXT_PRIMARY);
        return lbl;
    }

    /** Label subtitle/keterangan */
    public static JLabel createSubtitleLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_SMALL);
        lbl.setForeground(TEXT_MUTED);
        return lbl;
    }

    /** Label badge status */
    public static JLabel createBadge(String text, Color bgColor) {
        JLabel lbl = new JLabel(" " + text + " ");
        lbl.setFont(FONT_SMALL.deriveFont(Font.BOLD));
        lbl.setForeground(Color.WHITE);
        lbl.setOpaque(true);
        lbl.setBackground(bgColor);
        lbl.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));
        lbl.putClientProperty("FlatLaf.style", "arc: 999;");
        return lbl;
    }

    // ═══════════════════════════════════════════════════
    //  HELPER: TABLE
    // ═══════════════════════════════════════════════════

    /** Style JTable agar tampil profesional */
    public static void styleTable(JTable table) {
        table.setFont(FONT_TABLE);
        table.setRowHeight(32);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setGridColor(new Color(0xEBEBEB));
        table.setSelectionBackground(BG_TABLE_SEL);
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setFocusable(false);
        table.getTableHeader().setReorderingAllowed(false);

        // Style header
        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_TABLE_HEADER);
        header.setBackground(BG_TABLE_HEADER);
        header.setForeground(TEXT_ON_DARK);
        header.setPreferredSize(new Dimension(0, 38));
        header.setBorder(BorderFactory.createEmptyBorder());

        // Center header text
        DefaultTableCellRenderer centerHeader = new DefaultTableCellRenderer();
        centerHeader.setHorizontalAlignment(JLabel.CENTER);
        centerHeader.setBackground(BG_TABLE_HEADER);
        centerHeader.setForeground(TEXT_ON_DARK);
        centerHeader.setFont(FONT_TABLE_HEADER);

        // Alternate row renderer
        table.setDefaultRenderer(Object.class, new AlternatingRowRenderer());
    }

    /** Renderer baris selang-seling */
    public static class AlternatingRowRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {

            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setFont(FONT_TABLE);
            setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));

            if (isSelected) {
                setBackground(BG_TABLE_SEL);
                setForeground(TEXT_PRIMARY);
            } else {
                setBackground(row % 2 == 0 ? BG_TABLE_ROW : BG_TABLE_ALT);
                setForeground(TEXT_PRIMARY);
            }
            return this;
        }
    }

    // ═══════════════════════════════════════════════════
    //  HELPER: TABBEDPANE
    // ═══════════════════════════════════════════════════

    /** Style JTabbedPane dengan underline merah */
    public static void styleTabbedPane(JTabbedPane tabs) {
        tabs.putClientProperty("JTabbedPane.tabType",         "underlined");
        tabs.putClientProperty("JTabbedPane.showTabSeparators", false);
        tabs.setFont(FONT_BOLD);
        tabs.setBackground(BG_MAIN);
    }

    // ═══════════════════════════════════════════════════
    //  HELPER: COMBOBOX
    // ═══════════════════════════════════════════════════

    /** ComboBox standar bertema */
    public static <T> JComboBox<T> createComboBox(T[] items) {
        JComboBox<T> combo = new JComboBox<>(items);
        combo.setFont(FONT_REGULAR);
        combo.setPreferredSize(new Dimension(200, INPUT_HEIGHT));
        combo.setBackground(BG_CARD);
        combo.putClientProperty("JComboBox.isEditable", false);
        return combo;
    }

    // ═══════════════════════════════════════════════════
    //  HELPER: TOGGLE BUTTON
    // ═══════════════════════════════════════════════════

    /** Toggle button Aktif/Nonaktif */
    public static JToggleButton createToggleButton(String text) {
        JToggleButton tb = new JToggleButton(text);
        tb.setFont(FONT_BOLD);
        tb.setFocusPainted(false);
        tb.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return tb;
    }

    // ═══════════════════════════════════════════════════
    //  HELPER: SCROLLPANE
    // ═══════════════════════════════════════════════════

    /** ScrollPane bertampilan bersih */
    public static JScrollPane createScrollPane(Component view) {
        JScrollPane sp = new JScrollPane(view);
        sp.setBorder(new RoundedBorder(RADIUS_MD, BORDER_DEFAULT));
        sp.getVerticalScrollBar().setUnitIncrement(14);
        sp.setBackground(BG_CARD);
        return sp;
    }

    // ═══════════════════════════════════════════════════
    //  HELPER: ANIMASI TRANSISI TEMA
    // ═══════════════════════════════════════════════════

    /** Animasi ganti tema (dark/light) */
    public static void toggleTheme(boolean isDark) {
        FlatAnimatedLafChange.showSnapshot();
        if (isDark) {
            com.formdev.flatlaf.FlatDarkLaf.setup();
        } else {
            FlatLaf.setup(new NasgorkatsuLightTheme());
        }
        FlatLaf.updateUI();
        FlatAnimatedLafChange.hideSnapshotWithAnimation();
    }

    // ═══════════════════════════════════════════════════
    //  BORDER KUSTOM — Rounded
    // ═══════════════════════════════════════════════════

    public static class RoundedBorder extends AbstractBorder {
        private final int radius;
        private final Color color;

        public RoundedBorder(int radius, Color color) {
            this.radius = radius;
            this.color = color;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.drawRoundRect(x, y, w - 1, h - 1, radius, radius);
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) { return new Insets(1, 1, 1, 1); }
    }

    /** Border dengan bayangan elegan */
    public static class RoundedShadowBorder extends AbstractBorder {
        private final int radius, shadowSize;
        private final Color shadowColor;

        public RoundedShadowBorder(int radius, Color shadowColor, int shadowSize) {
            this.radius = radius;
            this.shadowColor = shadowColor;
            this.shadowSize = shadowSize;
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(shadowSize, shadowSize, shadowSize + 2, shadowSize + 2);
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            // Shadow berlapis
            for (int i = shadowSize; i >= 1; i--) {
                float alpha = 0.04f * (shadowSize - i + 1);
                g2.setColor(new Color(
                    shadowColor.getRed(), shadowColor.getGreen(), shadowColor.getBlue(),
                    Math.min(255, (int)(alpha * 255))));
                g2.fill(new RoundRectangle2D.Float(
                    x + i, y + i, w - i * 2, h - i * 2, radius, radius));
            }
            // Border tipis
            g2.setColor(BORDER_DEFAULT);
            g2.draw(new RoundRectangle2D.Float(
                x + shadowSize, y + shadowSize,
                w - shadowSize * 2 - 1, h - shadowSize * 2 - 1,
                radius, radius));
            g2.dispose();
        }
    }
}
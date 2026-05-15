package com.nasgor.pos;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */

import com.nasgor.pos.config.DatabaseConfig;
import com.nasgor.pos.view.DashboardFrame;
import com.nasgor.pos.view.LoginFrame;

import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import javax.swing.JOptionPane;

import java.sql.Connection;
import java.sql.SQLException;

/**
 *
 * @author aleew
 */
public class Main {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        // TODO code application logic here
        try 
        {
            // ============================================================
            // FLATLAF THEME CONFIGURATION
            // Tema  : Arc Orange (Dark Variant)
            // Palet : Berdasarkan image_49c23b.png
            // Versi : 1.0.0
            // ============================================================

            // --- 1. DEFINISI PALET WARNA ---
            // Primary  : Aksen utama tombol & highlight
            // Secondary: Background gelap sidebar & header
            // Tertiary : Surface card & panel
            // Neutral  : Background terang konten utama
            // Danger   : Indikator error / hapus
            // Success  : Indikator sukses / konfirmasi
            // Warning  : Indikator peringatan / stok menipis
            java.awt.Color primaryOrange   = java.awt.Color.decode("#FF7043"); // Tombol utama, aksen
            java.awt.Color primaryHover    = java.awt.Color.decode("#FF5722"); // Hover tombol utama
            java.awt.Color primaryDark     = java.awt.Color.decode("#E64A19"); // Pressed / aktif
            java.awt.Color secondaryDark   = java.awt.Color.decode("#263238"); // Header, sidebar
            java.awt.Color secondaryMedium = java.awt.Color.decode("#2E3D45"); // Panel dalam sidebar
            java.awt.Color tertiarySlate   = java.awt.Color.decode("#37474F"); // Card surface
            java.awt.Color neutralLight    = java.awt.Color.decode("#F5F5F5"); // Background utama
            java.awt.Color neutralWhite    = java.awt.Color.decode("#FFFFFF"); // Input field
            java.awt.Color neutralBorder   = java.awt.Color.decode("#CFD8DC"); // Border default
            java.awt.Color textPrimary     = java.awt.Color.decode("#212121"); // Teks utama
            java.awt.Color textSecondary   = java.awt.Color.decode("#546E7A"); // Teks sub-label
            java.awt.Color textDisabled    = java.awt.Color.decode("#B0BEC5"); // Teks non-aktif

            // Warna transparan (untuk seleksi & hover ringan)
            java.awt.Color orangeSelection = new java.awt.Color(255, 112, 67, 45);  // 18% opacity
            java.awt.Color orangeHoverBg   = new java.awt.Color(255, 112, 67, 25);  // 10% opacity
            // ============================================================
            // 2. KONFIGURASI GLOBAL KOMPONEN
            // ============================================================

            // --- 2a. Radius Arc (Sudut Membulat) ---
            // Konsistensi visual antar komponen agar terlihat modern
            UIManager.put("Component.arc",           16); // Default semua komponen
            UIManager.put("Button.arc",              20); // Tombol lebih bulat
            UIManager.put("TextComponent.arc",       10); // Input field
            UIManager.put("CheckBox.arc",             5); // Checkbox kecil
            UIManager.put("RadioButton.arc",          5); // Tidak berlaku (selalu bulat)
            UIManager.put("ProgressBar.arc",         10); // Progress bar
            UIManager.put("ScrollBar.arc",          999); // Scrollbar penuh bulat
            UIManager.put("Spinner.arc",             10); // Spinner angka
            UIManager.put("ComboBox.arc",            10); // Dropdown
            
            // --- 2b. Arrow & Icon Style ---
            UIManager.put("Component.arrowType",    "chevron"); // Panah gaya chevron (>)
            UIManager.put("Component.iconSize",             16); // Ukuran ikon default

            // --- 2c. Focus & Aksen (Penting saat Input Transaksi) ---
            UIManager.put("Component.focusWidth",         2);   // Lebar garis fokus luar
            UIManager.put("Component.innerFocusWidth",     1);   // Lebar garis fokus dalam
            UIManager.put("Component.focusColor",   primaryOrange);
            UIManager.put("Component.accentColor",  primaryOrange); // Warna aksen global
            UIManager.put("Component.borderWidth",          1);  // Lebar border default

            // --- 2d. Animasi & Transisi ---
            UIManager.put("Component.animationDuration",  150); // ms - transisi hover/fokus
            UIManager.put("Button.pressedAnimationDuration", 60);

            // ============================================================
            // 3. BUTTON STYLING
            // ============================================================

            // Tombol Default
            UIManager.put("Button.background",             primaryOrange);
            UIManager.put("Button.foreground",             neutralWhite);
            UIManager.put("Button.hoverBackground",        primaryHover);
            UIManager.put("Button.pressedBackground",      primaryDark);
            UIManager.put("Button.focusedBackground",      primaryHover);
            UIManager.put("Button.disabledBackground",     textDisabled);
            UIManager.put("Button.disabledText",           neutralLight);
            UIManager.put("Button.borderWidth",            0);
            UIManager.put("Button.innerFocusWidth",        1);
            UIManager.put("Button.margin",                 new java.awt.Insets(6, 18, 6, 18));

            // Tombol Secondary (Outlined / Danger)
            // Gunakan client property: button.putClientProperty("JButton.buttonType","outlineButton")
            UIManager.put("Button.default.background",     primaryOrange);
            UIManager.put("Button.default.foreground",     neutralWhite);
            UIManager.put("Button.default.hoverBackground",primaryHover);
            UIManager.put("Button.default.boldText",       true);

            // Tombol Help (bulat kecil)
            UIManager.put("Button.help.background",        tertiarySlate);
            UIManager.put("Button.help.foreground",        neutralWhite);

            // ToggleButton
            UIManager.put("ToggleButton.arc",              20);
            UIManager.put("ToggleButton.background",       neutralLight);
            UIManager.put("ToggleButton.foreground",       textPrimary);
            UIManager.put("ToggleButton.selectedBackground", primaryOrange);
            UIManager.put("ToggleButton.selectedForeground", neutralWhite);
            UIManager.put("ToggleButton.hoverBackground",  orangeHoverBg);

            // ============================================================
            // 4. TEXTFIELD, TEXTAREA, SPINNER, PASSWORDFIELD, COMBOBOX
            // ============================================================

            // Field Umum (TextField, FormattedTextField, PasswordField)
            UIManager.put("TextField.background",          neutralWhite);
            UIManager.put("TextField.foreground",          textPrimary);
            UIManager.put("TextField.placeholderForeground", textDisabled);
            UIManager.put("TextField.selectionBackground", orangeSelection);
            UIManager.put("TextField.selectionForeground", textPrimary);
            UIManager.put("TextField.caretColor",          primaryOrange);
            UIManager.put("TextField.borderColor",         neutralBorder);
            UIManager.put("TextField.focusedBorderColor",  primaryOrange);
            UIManager.put("TextField.padding",             new java.awt.Insets(4, 8, 4, 8));

            // TextArea (catatan transaksi, deskripsi produk)
            UIManager.put("TextArea.background",           neutralWhite);
            UIManager.put("TextArea.foreground",           textPrimary);
            UIManager.put("TextArea.caretColor",           primaryOrange);
            UIManager.put("TextArea.selectionBackground",  orangeSelection);
            UIManager.put("TextArea.padding",              new java.awt.Insets(6, 8, 6, 8));

            // PasswordField
            UIManager.put("PasswordField.background",      neutralWhite);
            UIManager.put("PasswordField.foreground",      textPrimary);
            UIManager.put("PasswordField.caretColor",      primaryOrange);
            UIManager.put("PasswordField.showRevealButton", true); // Tampilkan tombol mata

            // Spinner (qty barang, nominal)
            UIManager.put("Spinner.background",            neutralWhite);
            UIManager.put("Spinner.foreground",            textPrimary);
            UIManager.put("Spinner.buttonBackground",      neutralLight);
            UIManager.put("Spinner.padding",               new java.awt.Insets(2, 6, 2, 4));

            // ComboBox / Dropdown (pilih kategori, metode bayar)
            UIManager.put("ComboBox.background",           neutralWhite);
            UIManager.put("ComboBox.foreground",           textPrimary);
            UIManager.put("ComboBox.selectionBackground",  primaryOrange);
            UIManager.put("ComboBox.selectionForeground",  neutralWhite);
            UIManager.put("ComboBox.buttonBackground",     neutralLight);
            UIManager.put("ComboBox.buttonEditableBackground", neutralWhite);
            UIManager.put("ComboBox.padding",              new java.awt.Insets(2, 8, 2, 4));
            UIManager.put("ComboBox.popupBackground",      neutralWhite);
            UIManager.put("ComboBox.popupInsets",          new java.awt.Insets(4, 4, 4, 4));

            // ============================================================
            // 5. CHECKBOX & RADIOBUTTON
            // ============================================================

            UIManager.put("CheckBox.icon.arc",               4);
            UIManager.put("CheckBox.icon.background",        neutralWhite);
            UIManager.put("CheckBox.icon.borderColor",       neutralBorder);
            UIManager.put("CheckBox.icon.selectedBackground", primaryOrange);
            UIManager.put("CheckBox.icon.selectedBorderColor", primaryOrange);
            UIManager.put("CheckBox.icon.checkmarkColor",    neutralWhite);
            UIManager.put("CheckBox.icon.hoverBorderColor",  primaryOrange);
            UIManager.put("CheckBox.icon.focusedBackground", orangeHoverBg);

            UIManager.put("RadioButton.icon.background",     neutralWhite);
            UIManager.put("RadioButton.icon.borderColor",    neutralBorder);
            UIManager.put("RadioButton.icon.selectedBackground", primaryOrange);
            UIManager.put("RadioButton.icon.selectedBorderColor", primaryOrange);
            UIManager.put("RadioButton.icon.centerDotColor", neutralWhite);

            // ============================================================
            // 6. JTABBEDPANE (NAVIGASI DASHBOARD)
            // ============================================================
            // Gunakan style "underlined" agar navigasi bersih & modern

            UIManager.put("TabbedPane.tabType",               "underlined");
            UIManager.put("TabbedPane.underlineColor",         primaryOrange);
            UIManager.put("TabbedPane.inactiveUnderlineColor", neutralBorder);
            UIManager.put("TabbedPane.selectedBackground",     neutralWhite);
            UIManager.put("TabbedPane.selectedForeground",     primaryOrange);
            UIManager.put("TabbedPane.foreground",             textSecondary);
            UIManager.put("TabbedPane.disabledForeground",     textDisabled);
            UIManager.put("TabbedPane.hoverColor",             orangeHoverBg);
            UIManager.put("TabbedPane.focusColor",             orangeHoverBg);
            UIManager.put("TabbedPane.tabHeight",              45);
            UIManager.put("TabbedPane.tabInsets",              new java.awt.Insets(0, 16, 0, 16));
            UIManager.put("TabbedPane.showTabSeparators",      true);
            UIManager.put("TabbedPane.tabSeparatorsFullHeight", false);
            UIManager.put("TabbedPane.hasFullBorder",          false); // Tanpa border luar
            UIManager.put("TabbedPane.tabAreaInsets",          new java.awt.Insets(0, 0, 0, 0));
            UIManager.put("TabbedPane.scrollButtonsPlacement", "both"); // Scroll tab kiri-kanan

            // ============================================================
            // 7. JTABLE (DATA TRANSAKSI, PRODUK, LAPORAN)
            // ============================================================

            // Body Tabel
            UIManager.put("Table.background",              neutralWhite);
            UIManager.put("Table.foreground",              textPrimary);
            UIManager.put("Table.gridColor",               neutralBorder);
            UIManager.put("Table.showHorizontalLines",      true);
            UIManager.put("Table.showVerticalLines",        false);
            UIManager.put("Table.intercellSpacing",         new java.awt.Dimension(0, 1));
            UIManager.put("Table.rowHeight",                36);
            UIManager.put("Table.cellMargins",              new java.awt.Insets(4, 10, 4, 10));
            UIManager.put("Table.alternateRowColor",        new java.awt.Color(248, 249, 250));

            // Seleksi Baris (highlight ringan, teks tetap terbaca)
            UIManager.put("Table.selectionBackground",      orangeSelection);
            UIManager.put("Table.selectionForeground",      textPrimary);
            UIManager.put("Table.selectionInactiveBackground", new java.awt.Color(207, 216, 220, 80));
            UIManager.put("Table.selectionInactiveForeground", textSecondary);

            // Header Tabel (sidebar dark tone)
            UIManager.put("TableHeader.background",         secondaryDark);
            UIManager.put("TableHeader.foreground",         neutralLight);
            UIManager.put("TableHeader.separatorColor",     secondaryMedium);
            UIManager.put("TableHeader.bottomSeparatorColor", secondaryMedium);
            UIManager.put("TableHeader.height",             38);
            UIManager.put("TableHeader.cellMargins",        new java.awt.Insets(4, 10, 4, 10));
            UIManager.put("TableHeader.hoverBackground",    tertiarySlate);
            UIManager.put("TableHeader.pressedBackground",  secondaryMedium);
            UIManager.put("TableHeader.sortIconColor",      primaryOrange); // Ikon sort column

            // ============================================================
            // 8. JLIST (RIWAYAT, PILIHAN PRODUK)
            // ============================================================

            UIManager.put("List.background",               neutralWhite);
            UIManager.put("List.foreground",               textPrimary);
            UIManager.put("List.selectionBackground",      primaryOrange);
            UIManager.put("List.selectionForeground",      neutralWhite);
            UIManager.put("List.selectionInactiveBackground", neutralLight);
            UIManager.put("List.selectionInactiveForeground", textSecondary);
            UIManager.put("List.hoverBackground",          orangeHoverBg);
            UIManager.put("List.cellMargins",              new java.awt.Insets(4, 10, 4, 10));
            UIManager.put("List.cellHeight",               36);

            // ============================================================
            // 9. JTREE (KATEGORI PRODUK, MENU HIERARKI)
            // ============================================================

            UIManager.put("Tree.background",               neutralWhite);
            UIManager.put("Tree.foreground",               textPrimary);
            UIManager.put("Tree.selectionBackground",      primaryOrange);
            UIManager.put("Tree.selectionForeground",      neutralWhite);
            UIManager.put("Tree.selectionInactiveBackground", neutralLight);
            UIManager.put("Tree.hoverBackground",          orangeHoverBg);
            UIManager.put("Tree.rowHeight",                30);
            UIManager.put("Tree.leftChildIndent",          12);
            UIManager.put("Tree.rightChildIndent",         12);
            UIManager.put("Tree.showDefaultIcons",         true);
            UIManager.put("Tree.paintLines",               false); // Tanpa garis penghubung
            UIManager.put("Tree.expandedIcon.color",       primaryOrange);
            UIManager.put("Tree.collapsedIcon.color",      textSecondary);

            // ============================================================
            // 10. SCROLLBAR (SLIM & MODERN)
            // ============================================================

            UIManager.put("ScrollBar.width",               10); // Lebar scrollbar (slim)
            UIManager.put("ScrollBar.trackArc",           999); // Track penuh bulat
            UIManager.put("ScrollBar.thumbArc",           999); // Thumb penuh bulat
            UIManager.put("ScrollBar.trackInsets",         new java.awt.Insets(2, 4, 2, 4));
            UIManager.put("ScrollBar.thumbInsets",         new java.awt.Insets(2, 2, 2, 2));
            UIManager.put("ScrollBar.track",               neutralLight);
            UIManager.put("ScrollBar.thumb",               neutralBorder);
            UIManager.put("ScrollBar.hoverThumbColor",     textSecondary);
            UIManager.put("ScrollBar.pressedThumbColor",   primaryOrange);
            UIManager.put("ScrollBar.showButtons",         false); // Sembunyikan panah atas/bawah
            UIManager.put("ScrollBar.minimumThumbSize",    new java.awt.Dimension(0, 32));
            UIManager.put("ScrollBar.floatingThumb",       true); // Thumb mengambang saat hover

            // ============================================================
            // 11. JSLIDER (FILTER RENTANG HARGA/TANGGAL)
            // ============================================================

            UIManager.put("Slider.trackWidth",               4);
            UIManager.put("Slider.thumbSize",                new java.awt.Dimension(16, 16));
            UIManager.put("Slider.trackColor",               neutralBorder);
            UIManager.put("Slider.thumbColor",               primaryOrange);
            UIManager.put("Slider.thumbBorderColor",         primaryOrange);
            UIManager.put("Slider.focusedThumbBorderColor",  primaryDark);
            UIManager.put("Slider.hoverThumbColor",          primaryHover);
            UIManager.put("Slider.pressedThumbColor",        primaryDark);
            UIManager.put("Slider.tickColor",                textDisabled);

            // ============================================================
            // 12. PROGRESSBAR (LOADING, UPLOAD LAPORAN)
            // ============================================================

            UIManager.put("ProgressBar.arc",               10);
            UIManager.put("ProgressBar.background",        neutralLight);
            UIManager.put("ProgressBar.foreground",        primaryOrange);
            UIManager.put("ProgressBar.selectionBackground", primaryOrange);  // Teks di atas bar
            UIManager.put("ProgressBar.selectionForeground", neutralWhite);   // Teks di luar bar
            UIManager.put("ProgressBar.horizontalSize",    new java.awt.Dimension(200, 12));
            UIManager.put("ProgressBar.verticalSize",      new java.awt.Dimension(12, 200));
            UIManager.put("ProgressBar.repaintInterval",   50); // ms - animasi halus

            // ============================================================
            // 13. MENU, MENUBAR, POPUPMENU
            // ============================================================

            // MenuBar (navigation bar utama)
            UIManager.put("MenuBar.background",            secondaryDark);
            UIManager.put("MenuBar.foreground",            neutralLight);
            UIManager.put("MenuBar.selectionBackground",   tertiarySlate);
            UIManager.put("MenuBar.selectionForeground",   neutralWhite);
            UIManager.put("MenuBar.borderColor",           secondaryMedium);
            UIManager.put("MenuBar.hoverBackground",       tertiarySlate);
            UIManager.put("MenuBar.itemMargins",           new java.awt.Insets(4, 10, 4, 10));
            UIManager.put("MenuBar.underlineSelectionBackground", primaryOrange);

            // Menu & MenuItem
            UIManager.put("Menu.background",               neutralWhite);
            UIManager.put("Menu.foreground",               textPrimary);
            UIManager.put("Menu.selectionBackground",      primaryOrange);
            UIManager.put("Menu.selectionForeground",      neutralWhite);
            UIManager.put("Menu.margin",                   new java.awt.Insets(4, 0, 4, 0));

            UIManager.put("MenuItem.background",           neutralWhite);
            UIManager.put("MenuItem.foreground",           textPrimary);
            UIManager.put("MenuItem.selectionBackground",  primaryOrange);
            UIManager.put("MenuItem.selectionForeground",  neutralWhite);
            UIManager.put("MenuItem.disabledForeground",   textDisabled);
            UIManager.put("MenuItem.acceleratorForeground", textSecondary);
            UIManager.put("MenuItem.acceleratorSelectionForeground", neutralWhite);
            UIManager.put("MenuItem.checkBackground",      primaryOrange);
            UIManager.put("MenuItem.underlineSelectionBackground", primaryOrange);

            // PopupMenu (dropdown klik kanan)
            UIManager.put("PopupMenu.background",          neutralWhite);
            UIManager.put("PopupMenu.borderColor",         neutralBorder);
            UIManager.put("PopupMenu.dropShadowPainted",   true); // Drop shadow
            UIManager.put("PopupMenu.arc",                 10);
            UIManager.put("PopupMenuSeparator.stripeColor", neutralBorder);

            // ============================================================
            // 14. TOOLTIP (KETERANGAN SINGKAT TOMBOL & FIELD)
            // ============================================================

            UIManager.put("ToolTip.background",            secondaryDark);
            UIManager.put("ToolTip.foreground",            neutralLight);
            UIManager.put("ToolTip.border",                javax.swing.BorderFactory.createEmptyBorder(6, 10, 6, 10));
            UIManager.put("ToolTip.arc",                   8);

            // ============================================================
            // 15. DIALOG, OPTIONPANE (KONFIRMASI TRANSAKSI)
            // ============================================================

            // JOptionPane (dialog konfirmasi, peringatan stok, error)
            UIManager.put("OptionPane.background",         neutralWhite);
            UIManager.put("OptionPane.foreground",         textPrimary);
            UIManager.put("OptionPane.messageForeground",  textPrimary);
            UIManager.put("OptionPane.messageFont",        new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 13));
            UIManager.put("OptionPane.buttonPadding",      12);
            UIManager.put("OptionPane.sameSizeButtons",    true);
            UIManager.put("OptionPane.errorIcon",          UIManager.getIcon("OptionPane.errorIcon"));   // Default red
            UIManager.put("OptionPane.warningIcon",        UIManager.getIcon("OptionPane.warningIcon")); // Default yellow
            UIManager.put("OptionPane.informationIcon",    UIManager.getIcon("OptionPane.informationIcon"));
            UIManager.put("OptionPane.questionIcon",       UIManager.getIcon("OptionPane.questionIcon"));
            UIManager.put("OptionPane.maxCharactersPerLineCount", 80);

            // JDialog
            UIManager.put("Dialog.background",             neutralWhite);

            // ============================================================
            // 16. PANEL & FRAME (STRUKTUR UTAMA)
            // ============================================================

            UIManager.put("Panel.background",              neutralLight);
            UIManager.put("RootPane.background",           neutralLight);
            UIManager.put("DesktopPane.background",        neutralLight);

            // Viewport (container scroll)
            UIManager.put("Viewport.background",           neutralWhite);

            // TitledBorder (judul panel section)
            UIManager.put("TitledBorder.titleColor",       primaryOrange);
            UIManager.put("TitledBorder.borderColor",      neutralBorder);

            // ============================================================
            // 17. LABEL (TIPOGRAFI KONSISTEN)
            // ============================================================

            UIManager.put("Label.foreground",              textPrimary);
            UIManager.put("Label.disabledForeground",      textDisabled);

            // ============================================================
            // 18. SEPARATOR (PEMISAH SECTION)
            // ============================================================

            UIManager.put("Separator.foreground",          neutralBorder);
            UIManager.put("Separator.stripeWidth",         1);
            UIManager.put("Separator.stripeIndent",        0);

            // ============================================================
            // 19. SPLITPANE (LAYOUT PANEL KIRI-KANAN)
            // ============================================================

            UIManager.put("SplitPane.background",          neutralLight);
            UIManager.put("SplitPane.dividerSize",         5);
            UIManager.put("SplitPane.oneTouchExpandable",  true);
            UIManager.put("SplitPaneDivider.draggingColor", primaryOrange);
            UIManager.put("SplitPaneDivider.hoverColor",   orangeHoverBg);

            // ============================================================
            // 20. SCROLLPANE
            // ============================================================

            UIManager.put("ScrollPane.background",         neutralWhite);
            UIManager.put("ScrollPane.borderColor",        neutralBorder);
            UIManager.put("ScrollPane.arc",                10);

            // ============================================================
            // 21. FILECHOOSER (IMPORT / EXPORT DATA)
            // ============================================================

            UIManager.put("FileChooser.readOnly",          false);
            UIManager.put("FileView.directoryIcon",        UIManager.getIcon("FileView.directoryIcon"));

            // ============================================================
            // 22. AKTIVASI TEMA (HARUS DI AKHIR SETELAH SEMUA UIManager.put)
            // ============================================================
            // Menggunakan Arc Orange sebagai basis tema IntelliJ.
            // setup() akan menimpa properti yang belum di-override di atas,
            // sedangkan properti yang sudah di-set akan tetap dipertahankan
            // jika FlatLaf menggunakan UIManager.getLookAndFeelDefaults().
            // Pastikan UIManager.put() dipanggil SETELAH setup() jika properti
            // tertentu ditimpa oleh tema. Pindahkan setup() ke baris pertama
            // jika ada konflik dengan properti tema.
            com.formdev.flatlaf.intellijthemes.FlatArcOrangeIJTheme.setup();

            // Re-apply properti kritis pasca setup (opsional, jika tema menimpa)
            UIManager.put("Component.accentColor",  primaryOrange);
            UIManager.put("Component.focusColor",   primaryOrange);
            UIManager.put("TabbedPane.underlineColor", primaryOrange);
            UIManager.put("TableHeader.background", secondaryDark);
            UIManager.put("TableHeader.foreground", neutralLight);
        } 
        catch (NumberFormatException ex) 
        {
            System.err.println("[FlatLaf] Gagal memuat tema: " + ex.getMessage());
            // Tampilkan stack trace untuk debugging

            // Fallback ke tema sistem default agar aplikasi tetap berjalan
            try 
            { 
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); 
            } 
            catch (ClassNotFoundException | IllegalAccessException | InstantiationException | UnsupportedLookAndFeelException fallbackEx) 
            { 
                System.err.println("[FlatLaf] Fallback tema gagal: " + fallbackEx.getMessage()); 
            }
        }
        // 2. Test Koneksi Database sebelum aplikasi berjalan
        if (checkDatabaseConnection()) 
        {
            // 3. Jalankan UI jika koneksi sukses
            java.awt.EventQueue.invokeLater(() -> 
            {
                int mode = JOptionPane.showOptionDialog(null, 
                    "Pilih mode aplikasi:", 
                    "Mode Aplikasi", 
                    JOptionPane.DEFAULT_OPTION, 
                    JOptionPane.INFORMATION_MESSAGE, 
                    null, 
                    new String[]{"Dashboard", "Login"}, // Opsi mode
                    "Dashboard"); // Default pilihan

                if (mode == 1) 
                {
                    LoginFrame loginFrame = new LoginFrame();
                    loginFrame.setVisible(true);
                    loginFrame.setLocationRelativeTo(null);
                }
                else 
                {
                    DashboardFrame dashboardFrame = new DashboardFrame();
                    
                    dashboardFrame.setExtendedState(java.awt.Frame.MAXIMIZED_BOTH); // Buka fullscreen
                    dashboardFrame.setVisible(true);
                    dashboardFrame.setLocationRelativeTo(null);
                }
            });
        } 
        else 
        {
            // Keluar jika database tidak siap
            System.exit(0);
        }
    }
    
    private static boolean checkDatabaseConnection() 
    {
        try (Connection conn = DatabaseConfig.getConnection()) 
        {
            if (conn != null) 
            {
                System.out.println("Database Terhubung!");
                return true;
            }
        } 
        catch (SQLException e) 
        {
            JOptionPane.showMessageDialog(null, 
                "Gagal terhubung ke database!\nPastikan MySQL (XAMPP) sudah aktif.\nError: " + e.getMessage(),
                "Database Error", 
                JOptionPane.ERROR_MESSAGE);
        }
        return false;
    }
}

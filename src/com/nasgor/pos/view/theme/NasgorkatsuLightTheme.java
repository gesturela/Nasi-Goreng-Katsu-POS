package com.nasgor.pos.view.theme;

import com.formdev.flatlaf.FlatLightLaf;

/**
 * Tema FlatLaf kustom NASGORKATSU
 * Override properti di resources/themes/nasgorkatsu.properties
 */
public class NasgorkatsuLightTheme extends FlatLightLaf {

    public static final String NAME = "Nasgorkatsu Light";

    @Override
    public String getName() { return NAME; }

    @Override
    public String getDescription() {
        return "NASGORKATSU — Sistem Manajemen Inventori & Pengadaan Bahan Baku";
    }

    public static boolean setup() {
        return setup(new NasgorkatsuLightTheme());
    }

    @Override
    public boolean isDark() { return false; }
}
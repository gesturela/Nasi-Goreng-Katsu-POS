package com.nasgor.pos.utils;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.NumberFormat;
import java.util.Locale;

/**
 * Utilitas untuk menangani konversi mata uang Rupiah.
 * Menggunakan static final formatter untuk efisiensi memori.
 */
public class CurrencyHelper 
{
    private static final Locale IDN_LOCALE = new Locale("id", "ID");
    private static final DecimalFormat RUPIAH_FORMATTER = createFormatter();

    /**
     * Konfigurasi internal formatter agar tidak melakukan instansiasi berulang kali.
     */
    private static DecimalFormat createFormatter() 
    {
        DecimalFormat df = (DecimalFormat) NumberFormat.getCurrencyInstance(IDN_LOCALE);
        DecimalFormatSymbols dfs = df.getDecimalFormatSymbols();
        
        dfs.setCurrencySymbol("Rp ");
        dfs.setMonetaryDecimalSeparator(',');
        dfs.setGroupingSeparator('.');
        
        df.setDecimalFormatSymbols(dfs);
        // Menghilangkan desimal secara formal (bukan replace string)
        df.setMaximumFractionDigits(0);
        df.setMinimumFractionDigits(0);
        
        return df;
    }

    /**
     * Mengubah angka menjadi format Rupiah.
     * Contoh: 25000 -> "Rp 25.000"
     */
    public static String formatRupiah(double value) 
    {
        return RUPIAH_FORMATTER.format(value);
    }

    /**
     * Mengubah String format Rupiah kembali menjadi double secara robust.
     * Mampu menangani spasi, simbol Rp, dan pemisah ribuan.
     */
    public static double parseRupiah(String value) 
    {
        if (value == null || value.trim().isEmpty()) 
        {
            return 0.0;
        }

        try 
        {
            // Menghapus semua karakter kecuali angka dan koma desimal
            // Mengganti koma desimal Indonesia menjadi titik standar Java
            String cleanString = value.replaceAll("[^0-9,]", "")
                                      .replace(",", ".")
                                      .trim();
                                      
            return Double.parseDouble(cleanString);
        } 
        catch (NumberFormatException e) 
        {
            // Logging teknis tanpa menghentikan runtime aplikasi
            System.err.println("[CurrencyHelper] Gagal konversi: '" + value + "' - " + e.getMessage());
            return 0.0;
        }
    }
}
package com.nasgor.pos.utils;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.table.DefaultTableModel;

public class ReceiptUtil 
{
    private static final String STORE_NAME = "NASGORKATSU";
    private static final String STORE_ADDRESS = "Bekasi Regency, West Java";
    private static final String STORE_TAGLINE = "Rasa Katsu, Harga Rakyat";

    /**
     * Membangun HTML struk yang lengkap dan informatif sesuai skema db_nasgor.
     * @param model Model tabel dari keranjang belanja.
     * @param idTrx ID Transaksi dari tabel 'transaksi'.
     * @param idDetailPrefix Prefiks ID Detail Transaksi.
     * @param kasir Nama/ID User dari tabel 'user'.
     * @param metode Metode bayar (Tunai/QRIS/Transfer).
     * @param total Total harga dari transaksi.
     * @param tunai Jumlah uang yang diterima.
     */
    public static String buildReceiptHtml(DefaultTableModel model, String idTrx, String idDetailPrefix, String kasir, String metode, double total, double tunai) 
    {
        if (model == null || model.getRowCount() == 0) 
        {
            return "<html><body><center>Data Keranjang Kosong</center></body></html>";
        }

        double kembali = tunai - total;
        String date = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new Date());
        
        DecimalFormatSymbols symbols = new DecimalFormatSymbols();
        symbols.setGroupingSeparator('.');
        DecimalFormat df = new DecimalFormat("#,###", symbols);

        StringBuilder html = new StringBuilder();

        // 1. CSS Teroptimasi (Khusus Renderer Swing agar tidak terpotong)
        html.append("<html><head><style>")
            // Body diberi margin kanan ekstra (20px) untuk mencegah clipping pada renderer JEditorPane
            .append("body { font-family: 'Monospaced', Courier, monospace; width: 280px; margin: 0; padding: 0 20px 0 0; color: #000; background-color: #fff; } ") 
            .append(".header { text-align: center; margin-bottom: 5px; } ")
            .append(".store-name { font-size: 16px; font-weight: bold; margin-bottom: 2px; } ")
            .append(".tagline { font-size: 10px; font-style: italic; margin-bottom: 5px; } ")
            .append(".address { font-size: 8px; margin-bottom: 10px; } ")
            .append(".separator { border-top: 1px dashed #000; margin: 5px 0; } ")
            // Gunakan width 95% agar tidak menempel ke tepi kanan komponen
            .append(".table-full { width: 95%; border-collapse: collapse; font-size: 10px; } ")
            .append(".item-table td { padding: 2px 0; vertical-align: top; } ")
            // Padding kanan pada text-right ditambah untuk memberikan 'safety zone'
            .append(".text-right { text-align: right; padding-right: 5px; } ") 
            .append(".bold { font-weight: bold; } ")
            .append(".footer { text-align: center; margin-top: 15px; font-size: 9px; line-height: 1.2; } ")
            .append("</style></head><body>");

        // 2. Header Toko
        html.append("<div class='header'>")
            .append("<div class='store-name'>").append(STORE_NAME).append("</div>")
            .append("<div class='tagline'>").append(STORE_TAGLINE).append("</div>")
            .append("<div class='address'>").append(STORE_ADDRESS).append("</div>")
            .append("</div>");

        html.append("<div class='separator'></div>");

        // 3. Metadata Transaksi
        html.append("<table class='table-full'>")
            .append("<tr><td>ID TRX</td><td class='text-right'>").append(idTrx.isEmpty() ? "-" : idTrx).append("</td></tr>")
            .append("<tr><td>KASIR</td><td class='text-right'>").append(kasir.toUpperCase()).append("</td></tr>")
            .append("<tr><td>METODE</td><td class='text-right'>").append(metode.toUpperCase()).append("</td></tr>")
            .append("<tr><td>WAKTU</td><td class='text-right'>").append(date).append("</td></tr>")
            .append("</table>");

        html.append("<div class='separator'></div>");

        // 4. Daftar Item (Detail Transaksi)
        html.append("<table class='table-full item-table'>");
        
        for (int i = 0; i < model.getRowCount(); i++) 
        {
            try 
            {
                String rawNama = model.getValueAt(i, 0).toString();
                String rawHarga = model.getValueAt(i, 1).toString().replaceAll("[^0-9]", "");
                String rawQty = model.getValueAt(i, 2).toString().replaceAll("[^0-9]", "");
                String rawSub = model.getValueAt(i, 3).toString().replaceAll("[^0-9]", "");

                double valHarga = Double.parseDouble(rawHarga);
                int qty = Integer.parseInt(rawQty);
                double valSub = Double.parseDouble(rawSub);

                String currentDetailId = String.format("%s%03d", idDetailPrefix, (i + 1));

                // Baris 1: ID Detail & Nama Menu
                html.append("<tr><td colspan='2'><span style='font-size:8px; color:#666;'>[")
                    .append(currentDetailId).append("]</span> <span class='bold'>")
                    .append(rawNama).append("</span></td></tr>");
                
                // Baris 2: Kalkulasi & Subtotal
                html.append("<tr>")
                    .append("<td style='padding-left: 10px; color: #333;'>")
                    .append(df.format(valHarga)).append(" x").append(qty).append("</td>")
                    .append("<td class='text-right'>").append(df.format(valSub)).append("</td>")
                    .append("</tr>");
            } 
            catch (Exception e) 
            {
                continue; 
            }
        }
        html.append("</table>");

        html.append("<div class='separator'></div>");

        // 5. Informasi Keuangan
        html.append("<table class='table-full'>");
        
        // Total
        html.append("<tr class='bold'><td style='font-size: 12px;'>TOTAL</td><td class='text-right' style='font-size: 12px;'>")
            .append(df.format(total)).append("</td></tr>");
        
        // Tunai
        html.append("<tr><td>TUNAI</td><td class='text-right'>")
            .append(df.format(tunai)).append("</td></tr>");
        
        // Kembalian
        html.append("<tr class='bold'><td>KEMBALIAN</td><td class='text-right'>")
            .append(df.format(kembali)).append("</td></tr>");
            
        html.append("</table>");

        // 6. Footer
        html.append("<div class='footer'>")
            .append("<b>TERIMA KASIH</b><br>")
            .append("Selamat Menikmati Hidangan Kami!<br>")
            .append("<br>Barang yang sudah dibeli tidak dapat<br>ditukar atau dikembalikan.")
            .append("</div>")
            .append("</body></html>");

        return html.toString();
    }

    public static void showReceiptPreview(String htmlContent)
    {
        javax.swing.JEditorPane pane = new javax.swing.JEditorPane();
        pane.setContentType("text/html");
        pane.setText(htmlContent);
        pane.setEditable(false);
        pane.setBackground(java.awt.Color.WHITE);
        
        // Hilangkan border default agar tidak memakan space
        pane.setBorder(null);

        // Margin kertas manual menggunakan JPanel pembungkus
        javax.swing.JPanel paper = new javax.swing.JPanel(new java.awt.BorderLayout());
        paper.setBackground(java.awt.Color.WHITE);
        paper.add(pane);
        
        // Tambahkan padding di sini (Top, Left, Bottom, Right)
        // Berikan Right padding lebih besar (25-30) untuk mencegah clipping
        paper.setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 20, 20, 30));

        // Hitung ukuran dinamis
        pane.setSize(300, Short.MAX_VALUE); 
        java.awt.Dimension d = pane.getPreferredSize();
        
        // Lebar kontainer dibuat sedikit lebih besar dari lebar pane (300 + padding)
        paper.setPreferredSize(new java.awt.Dimension(350, d.height + 40));

        javax.swing.UIManager.put("OptionPane.okButtonText", "Cetak Struk");

        javax.swing.JOptionPane.showMessageDialog(
            null, 
            paper, 
            "NASGORKATSU - Bukti Pembayaran", 
            javax.swing.JOptionPane.PLAIN_MESSAGE
        );
    }
}
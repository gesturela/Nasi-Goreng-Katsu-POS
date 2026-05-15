package com.nasgor.pos.model;

import java.util.Date;
import javax.swing.table.DefaultTableModel;
import com.nasgor.pos.utils.CurrencyHelper;

public class Pesanan 
{
    private String idPesanan;
    private Date tglPesanan;
    private double totalHarga;

    public Pesanan() 
    {
        this.tglPesanan = new Date();
    }

    // ============================================================
    // 1. inputPesanan: Dipanggil saat klik tombol "Pilih Menu"
    // Logika: Jika menu sudah ada di tabel, tambah qty. Jika belum, insert row.
    // ============================================================
    public void inputPesanan(DefaultTableModel model, String idMenu, String namaMenu, double harga) 
    {
        boolean ditemukan = false;
        
        for (int i = 0; i < model.getRowCount(); i++) 
        {
            if (model.getValueAt(i, 0).toString().equals(idMenu)) 
            {
                // Jika menu sudah ada di tabel proses, panggil logika tambah jumlah
                tambahItem(model, i); 
                ditemukan = true;
                
                break;
            }
        }

        // Jika benar-benar menu baru, lakukan insert ke tabel proses
        if (!ditemukan) 
        {
            Object[] rowData = { idMenu, namaMenu, CurrencyHelper.formatRupiah(harga), 1, CurrencyHelper.formatRupiah(harga) };
            model.addRow(rowData);
        }
    }

    // ============================================================
    // 2. tambahItem: Dipanggil oleh inputPesanan() atau tombol (+)
    // Logika: Hanya menaikkan jumlah (qty) pada baris yang sudah ada
    // ============================================================
    public void tambahItem(DefaultTableModel model, int selectedRow) 
    {
        if (selectedRow != -1)
        {
            int qtyLama = Integer.parseInt(model.getValueAt(selectedRow, 3).toString());
            double hargaAsli = CurrencyHelper.parseRupiah(model.getValueAt(selectedRow, 2).toString());
            
            int qtyBaru = qtyLama + 1;
            double subtotalBaru = qtyBaru * hargaAsli;

            model.setValueAt(qtyBaru, selectedRow, 3);
            model.setValueAt(CurrencyHelper.formatRupiah(subtotalBaru), selectedRow, 4);
        }
    }

    // ============================================================
    // 3. kurangiItem: Dipanggil oleh tombol (-)
    // Logika: Mengurangi jumlah. Return true jika qty sisa 1 (trigger hapus di UI).
    // ============================================================
    public boolean kurangiItem(DefaultTableModel model, int selectedRow) 
    {
        if (selectedRow == -1) 
        {
            return false;
        }

        int qtySaatIni = Integer.parseInt(model.getValueAt(selectedRow, 3).toString());
        
        if (qtySaatIni > 1) 
        {
            double hargaAsli = CurrencyHelper.parseRupiah(model.getValueAt(selectedRow, 2).toString());
            int qtyBaru = qtySaatIni - 1;
            double subtotalBaru = qtyBaru * hargaAsli;

            model.setValueAt(qtyBaru, selectedRow, 3);
            model.setValueAt(CurrencyHelper.formatRupiah(subtotalBaru), selectedRow, 4);
            
            return false; 
        } 
        else 
        {
            return true; // Indikasi untuk hapus item karena qty sudah 1
        }
    }
    
    //Hapus item: Dipanggil oleh tombol "Hapus Item"
    public void hapusItem(DefaultTableModel model, int selectedRow) 
    {
        if (selectedRow != -1) 
        {
            model.removeRow(selectedRow);
        }
    }

    /**
     * Re-kalkulasi total harga dari tabel proses
     */
    public double hitungTotal(DefaultTableModel model) 
    {
        double akumulasi = 0;
        
        for (int i = 0; i < model.getRowCount(); i++) 
        {
            akumulasi += CurrencyHelper.parseRupiah(model.getValueAt(i, 4).toString());
        }
        
        this.totalHarga = akumulasi;
        return akumulasi;
    }
    
    // Getter Setter untuk ID Pesanan jika diperlukan
    public String getIdPesanan() { return idPesanan; }
    public void setIdPesanan(String id) { this.idPesanan = id; }
}
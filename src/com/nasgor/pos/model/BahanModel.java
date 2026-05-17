package com.nasgor.pos.model;

/**
 * Entity Model yang merepresentasikan tabel 'bahan' di database nasgorkatsu.
 * Berfungsi sebagai objek pembawa data (Data Carrier) antar layer arsitektur.
 */
public class BahanModel
{
    private String idBahan;
    private String namaBahan;
    private double stok;
    private String satuan;

    // Constructor Kosong (Standard JavaBeans)
    public BahanModel()
    {
    }

    // Constructor Penuh
    public BahanModel(String idBahan, String namaBahan, double stok, String satuan)
    {
        this.idBahan = idBahan;
        this.namaBahan = namaBahan;
        this.stok = stok;
        this.satuan = satuan;
    }

    // Encapsulation: Getter dan Setter
    public String getIdBahan() 
    {
        return idBahan;
    }

    public void setIdBahan(String idBahan) 
    {
        this.idBahan = idBahan;
    }

    public String getNamaBahan() 
    {
        return namaBahan;
    }

    public void setNamaBahan(String namaBahan) 
    {
        this.namaBahan = namaBahan;
    }

    public double getStok() 
    {
        return stok;
    }

    public void setStok(double stok) 
    {
        this.stok = stok;
    }

    public String getSatuan() 
    {
        return satuan;
    }

    public void setSatuan(String satuan) 
    {
        this.satuan = satuan;
    }
}
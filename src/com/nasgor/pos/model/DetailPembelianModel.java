package com.nasgor.pos.model;

public class DetailPembelianModel 
{
    private String idDetailPembelian;
    private String idPembelian;
    private String idBahan;
    private double jumlah;
    private double hargaBeli;
    private double subtotal;

    public DetailPembelianModel() 
    {
    }

    public DetailPembelianModel(String idDetailPembelian, String idPembelian, String idBahan, double jumlah, double hargaBeli, double subtotal) 
    {
        this.idDetailPembelian = idDetailPembelian;
        this.idPembelian = idPembelian;
        this.idBahan = idBahan;
        this.jumlah = jumlah;
        this.hargaBeli = hargaBeli;
        this.subtotal = subtotal;
    }

    public String getIdDetailPembelian() 
    {
        return idDetailPembelian;
    }

    public void setIdDetailPembelian(String idDetailPembelian) 
    {
        this.idDetailPembelian = idDetailPembelian;
    }

    public String getIdPembelian() 
    {
        return idPembelian;
    }

    public void setIdPembelian(String idPembelian) 
    {
        this.idPembelian = idPembelian;
    }

    public String getIdBahan() 
    {
        return idBahan;
    }

    public void setIdBahan(String idBahan) 
    {
        this.idBahan = idBahan;
    }

    public double getJumlah() 
    {
        return jumlah;
    }

    public void setJumlah(double jumlah) 
    {
        this.jumlah = jumlah;
    }

    public double getHargaBeli() 
    {
        return hargaBeli;
    }

    public void setHargaBeli(double hargaBeli) 
    {
        this.hargaBeli = hargaBeli;
    }

    public double getSubtotal() 
    {
        return subtotal;
    }

    public void setSubtotal(double subtotal) 
    {
        this.subtotal = subtotal;
    }
}
package com.nasgor.pos.model;

public class DetailTransaksiModel 
{
    private String idDetailTransaksi;
    private String idTransaksi;
    private String idMenu;
    private int jumlah;
    private double hargaSnapshot;
    private double subtotal;

    public DetailTransaksiModel() 
    {
    }

    public DetailTransaksiModel(String idDetailTransaksi, String idTransaksi, String idMenu, int jumlah, double hargaSnapshot, double subtotal) 
    {
        this.idDetailTransaksi = idDetailTransaksi;
        this.idTransaksi = idTransaksi;
        this.idMenu = idMenu;
        this.jumlah = jumlah;
        this.hargaSnapshot = hargaSnapshot;
        this.subtotal = subtotal;
    }

    public String getIdDetailTransaksi() 
    {
        return idDetailTransaksi;
    }

    public void setIdDetailTransaksi(String idDetailTransaksi) 
    {
        this.idDetailTransaksi = idDetailTransaksi;
    }

    public String getIdTransaksi() 
    {
        return idTransaksi;
    }

    public void setIdTransaksi(String idTransaksi) 
    {
        this.idTransaksi = idTransaksi;
    }

    public String getIdMenu() 
    {
        return idMenu;
    }

    public void setIdMenu(String idMenu) 
    {
        this.idMenu = idMenu;
    }

    public int getJumlah() 
    {
        return jumlah;
    }

    public void setJumlah(int jumlah) 
    {
        this.jumlah = jumlah;
    }

    public double getHargaSnapshot() 
    {
        return hargaSnapshot;
    }

    public void setHargaSnapshot(double hargaSnapshot) 
    {
        this.hargaSnapshot = hargaSnapshot;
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
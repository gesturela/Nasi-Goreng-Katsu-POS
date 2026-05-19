package com.nasgor.pos.model;

import java.sql.Timestamp;

public class TransaksiModel 
{
    private String idTransaksi;
    private String idUser;
    private Timestamp tanggal;
    private double totalHarga;
    private String metodeBayar;

    public TransaksiModel() 
    {
    }

    public TransaksiModel(String idTransaksi, String idUser, Timestamp tanggal, double totalHarga, String metodeBayar) 
    {
        this.idTransaksi = idTransaksi;
        this.idUser = idUser;
        this.tanggal = tanggal;
        this.totalHarga = totalHarga;
        this.metodeBayar = metodeBayar;
    }

    public String getIdTransaksi() 
    {
        return idTransaksi;
    }

    public void setIdTransaksi(String idTransaksi) 
    {
        this.idTransaksi = idTransaksi;
    }

    public String getIdUser() 
    {
        return idUser;
    }

    public void setIdUser(String idUser) 
    {
        this.idUser = idUser;
    }

    public Timestamp getTanggal() 
    {
        return tanggal;
    }

    public void setTanggal(Timestamp tanggal) 
    {
        this.tanggal = tanggal;
    }

    public double getTotalHarga() 
    {
        return totalHarga;
    }

    public void setTotalHarga(double totalHarga) 
    {
        this.totalHarga = totalHarga;
    }

    public String getMetodeBayar() 
    {
        return metodeBayar;
    }

    public void setMetodeBayar(String metodeBayar) 
    {
        this.metodeBayar = metodeBayar;
    }
}
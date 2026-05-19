package com.nasgor.pos.model;

import java.sql.Timestamp;

public class PembelianBahanModel 
{
    private String idPembelian;
    private String idUser;
    private String idSupplier;
    private Timestamp tanggalPembelian;
    private double totalBeli;

    public PembelianBahanModel() 
    {
    }

    public PembelianBahanModel(String idPembelian, String idUser, String idSupplier, Timestamp tanggalPembelian, double totalBeli) 
    {
        this.idPembelian = idPembelian;
        this.idUser = idUser;
        this.idSupplier = idSupplier;
        this.tanggalPembelian = tanggalPembelian;
        this.totalBeli = totalBeli;
    }

    public String getIdPembelian() 
    {
        return idPembelian;
    }

    public void setIdPembelian(String idPembelian) 
    {
        this.idPembelian = idPembelian;
    }

    public String getIdUser() 
    {
        return idUser;
    }

    public void setIdUser(String idUser) 
    {
        this.idUser = idUser;
    }

    public String getIdSupplier() 
    {
        return idSupplier;
    }

    public void setIdSupplier(String idSupplier) 
    {
        this.idSupplier = idSupplier;
    }

    public Timestamp getTanggalPembelian() 
    {
        return tanggalPembelian;
    }

    public void setTanggalPembelian(Timestamp tanggalPembelian) 
    {
        this.tanggalPembelian = tanggalPembelian;
    }

    public double getTotalBeli() 
    {
        return totalBeli;
    }

    public void setTotalBeli(double totalBeli) 
    {
        this.totalBeli = totalBeli;
    }
}
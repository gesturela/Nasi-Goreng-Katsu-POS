package com.nasgor.pos.model;

/**
 * Entity Model yang merepresentasikan tabel 'supplier' di database nasgorkatsu.
 * Berfungsi sebagai objek pembawa data (Data Carrier) antar layer arsitektur.
 */
public class SupplierModel
{
    private String idSupplier;
    private String namaSupplier;
    private String alamat;
    private String noTlp;

    // Constructor Kosong (Standard JavaBeans)
    public SupplierModel()
    {
    }

    // Constructor Penuh (Sesuai Batasan Skema SQL Fisik)
    public SupplierModel(String idSupplier, String namaSupplier, String alamat, String noTlp)
    {
        this.idSupplier = idSupplier;
        this.namaSupplier = namaSupplier;
        this.alamat = alamat;
        this.noTlp = noTlp;
    }

    // Encapsulation: Getter dan Setter Mutator
    public String getIdSupplier() 
    {
        return idSupplier;
    }

    public void setIdSupplier(String idSupplier) 
    {
        this.idSupplier = idSupplier;
    }

    public String getNamaSupplier() 
    {
        return namaSupplier;
    }

    public void setNamaSupplier(String namaSupplier) 
    {
        this.namaSupplier = namaSupplier;
    }

    public String getAlamat() 
    {
        return alamat;
    }

    public void setAlamat(String alamat) 
    {
        this.alamat = alamat;
    }

    public String getNoTlp() 
    {
        return noTlp;
    }

    public void setNoTlp(String noTlp) 
    {
        this.noTlp = noTlp;
    }
}
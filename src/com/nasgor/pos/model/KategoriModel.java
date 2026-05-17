package com.nasgor.pos.model;

/**
 * Entity Model yang merepresentasikan tabel 'kategori'.
 * Berfungsi sebagai objek pembawa data (Data Carrier) antar layer.
 */
public class KategoriModel
{
    private String idKategori;
    private String namaKategori;

    // Constructor Kosong (Standard JavaBeans)
    public KategoriModel()
    {
    }

    // Constructor Penuh
    public KategoriModel(String idKategori, String namaKategori)
    {
        this.idKategori = idKategori;
        this.namaKategori = namaKategori;
    }

    // Encapsulation: Getter dan Setter
    public String getIdKategori() 
    {
        return idKategori;
    }

    public void setIdKategori(String idKategori) 
    {
        this.idKategori = idKategori;
    }

    public String getNamaKategori() 
    {
        return namaKategori;
    }

    public void setNamaKategori(String namaKategori) 
    {
        this.namaKategori = namaKategori;
    }
}
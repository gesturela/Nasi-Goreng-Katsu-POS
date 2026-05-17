package com.nasgor.pos.model;

/**
 * Entity Model yang merepresentasikan struktur data tabel 'menu'.
 * Digunakan sebagai media transfer data antar layer (Data Carrier).
 */
public class MenuModel
{
    private String idMenu;
    private String namaMenu;
    private double harga;
    private String statusTersedia;
    private String idKategori;

    // Constructor Kosong (JavaBeans Standard)
    public MenuModel()
    {
    }

    // Constructor Penuh
    public MenuModel(String idMenu, String namaMenu, double harga, String statusTersedia, String idKategori)
    {
        this.idMenu = idMenu;
        this.namaMenu = namaMenu;
        this.harga = harga;
        this.statusTersedia = statusTersedia;
        this.idKategori = idKategori;
    }

    // Getter dan Setter Encapsulation
    public String getIdMenu() 
    {
        return idMenu;
    }

    public void setIdMenu(String idMenu) 
    {
        this.idMenu = idMenu;
    }

    public String getNamaMenu() 
    {
        return namaMenu;
    }

    public void setNamaMenu(String namaMenu) 
    {
        this.namaMenu = namaMenu;
    }

    public double getHarga() 
    {
        return harga;
    }

    public void setHarga(double harga) 
    {
        this.harga = harga;
    }

    public String getIdKategori() 
    {
        return idKategori;
    }

    public void setIdKategori(String idKategori) 
    {
        this.idKategori = idKategori;
    }

    public String getStatusTersedia() 
    {
        return statusTersedia;
    }

    public void setStatusTersedia(String statusTersedia) 
    {
        this.statusTersedia = statusTersedia;
    }
}
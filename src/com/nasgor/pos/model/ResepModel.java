package com.nasgor.pos.model;

/**
 * Entity Model yang merepresentasikan tabel 'resep' di database nasgorkatsu.
 * Berfungsi sebagai objek pembawa data (Data Carrier) antar layer arsitektur.
 */
public class ResepModel
{
    private String idResep;
    private String idMenu;
    private String idBahan;
    private double takaran;
    private String satuanTakaran;
    
    // Atribut tambahan (Non-database column) untuk keperluan representasi UI data JOIN
    private String namaMenu;
    private String namaBahan;

    // Constructor Kosong (Standard JavaBeans)
    public ResepModel()
    {
    }

    // Constructor Penuh (Sesuai Skema Database fisik)
    public ResepModel(String idResep, String idMenu, String idBahan, double takaran, String satuanTakaran)
    {
        this.idResep = idResep;
        this.idMenu = idMenu;
        this.idBahan = idBahan;
        this.takaran = takaran;
        this.satuanTakaran = satuanTakaran;
    }

    // Encapsulation: Getter dan Setter Mutator
    public String getIdResep() 
    {
        return idResep;
    }

    public void setIdResep(String idResep) 
    {
        this.idResep = idResep;
    }

    public String getIdMenu() 
    {
        return idMenu;
    }

    public void setIdMenu(String idMenu) 
    {
        this.idMenu = idMenu;
    }

    public String getIdBahan() 
    {
        return idBahan;
    }

    public void setIdBahan(String idBahan) 
    {
        this.idBahan = idBahan;
    }

    public double getTakaran() 
    {
        return takaran;
    }

    public void setTakaran(double takaran) 
    {
        this.takaran = takaran;
    }

    public String getSatuanTakaran() 
    {
        return satuanTakaran;
    }

    public void setSatuanTakaran(String satuanTakaran) 
    {
        this.satuanTakaran = satuanTakaran;
    }

    public String getNamaMenu() 
    {
        return namaMenu;
    }

    public void setNamaMenu(String namaMenu) 
    {
        this.namaMenu = namaMenu;
    }

    public String getNamaBahan() 
    {
        return namaBahan;
    }

    public void setNamaBahan(String namaBahan) 
    {
        this.namaBahan = namaBahan;
    }
}
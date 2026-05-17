package com.nasgor.pos.model;

/**
 * Entity Model yang merepresentasikan struktur data tabel 'user'.
 * Berfungsi sebagai objek pembawa data (Data Carrier) antar layer arsitektur.
 */
public class UserModel
{
    private String idUser;
    private String namaUser;
    private String username;
    private String password;
    private String role;

    // Constructor Kosong (Standard JavaBeans)
    public UserModel()
    {
    }

    // Constructor Penuh (Sesuai Struktur Skema DB Fisik)
    public UserModel(String idUser, String namaUser, String username, String password, String role)
    {
        this.idUser = idUser;
        this.namaUser = namaUser;
        this.username = username;
        this.password = password;
        this.role = role;
    }

    // Encapsulation: Getter dan Setter Mutator
    public String getIdUser() 
    {
        return idUser;
    }

    public void setIdUser(String idUser) 
    {
        this.idUser = idUser;
    }

    public String getNamaUser() 
    {
        return namaUser;
    }

    public void setNamaUser(String namaUser) 
    {
        this.namaUser = namaUser;
    }

    public String getUsername() 
    {
        return username;
    }

    public void setUsername(String username) 
    {
        this.username = username;
    }

    public String getPassword() 
    {
        return password;
    }

    public void setPassword(String password) 
    {
        this.password = password;
    }

    public String getRole() 
    {
        return role;
    }

    public void setRole(String role) 
    {
        this.role = role;
    }
}
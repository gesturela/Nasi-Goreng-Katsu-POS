package com.nasgor.pos.utils;

/**
 * Global Session Handler untuk menyimpan data user yang sedang login.
 * Menggunakan static member agar data persisten di seluruh lifecycle aplikasi.
 */
public class UserSession 
{
    private static String idUser;
    private static String username;
    private static String namaLengkap;
    private static String role;

    // --- GETTER & SETTER (STATIC) ---

    public static String getIdUser() 
    {
        return idUser;
    }

    public static void setIdUser(String idUser) 
    {
        UserSession.idUser = idUser;
    }

    public static String getUsername() 
    {
        return username;
    }

    public static void setUsername(String username) 
    {
        UserSession.username = username;
    }

    public static String getNamaLengkap() 
    {
        return namaLengkap;
    }

    public static void setNamaLengkap(String namaLengkap) 
    {
        UserSession.namaLengkap = namaLengkap;
    }

    public static String getRole() 
    {
        return role;
    }

    public static void setRole(String role) 
    {
        UserSession.role = role;
    }

    /**
     * Menghapus seluruh data sesi (digunakan saat logout).
     */
    public static void clear() 
    {
        idUser = null;
        username = null;
        namaLengkap = null;
        role = null;
    }
}
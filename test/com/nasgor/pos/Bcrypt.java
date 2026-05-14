/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.nasgor.pos;

import org.mindrot.jbcrypt.BCrypt;

/**
 *
 * @author aleew
 */
public class Bcrypt {
    public static void main(String[] args) {
        
        String passwordAsli = "admin123";
        
        String hasilHash = BCrypt.hashpw(passwordAsli, BCrypt.gensalt(12));
        
        System.out.println("Password Asli:" + passwordAsli);
        System.out.println("Password Hash:" + hasilHash);
        
        if(BCrypt.checkpw(passwordAsli, hasilHash))
        {
            System.out.println("Hash sesuai");
        }
        else
        {
            System.out.println("Hash tidak sesuai");
        }
     }
}

package com.manuel_rivera.vacantes.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class GenHash {
    public static void main(String[] args) {
        var enc = new BCryptPasswordEncoder();
        System.out.println("1234 => " + enc.encode("1234"));
        System.out.println("123  => " + enc.encode("123"));
    }
}

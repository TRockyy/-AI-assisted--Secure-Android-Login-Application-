package com.example.myapplication;

import android.util.Base64;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

public class EncryptionUtils {

    // Method to generate a secret key for AES encryption
    public static SecretKey generateSecretKey() throws Exception {
        KeyGenerator keyGenerator = KeyGenerator.getInstance("AES");
        keyGenerator.init(256); // 256-bit AES encryption
        return keyGenerator.generateKey();
    }

    // Encrypt the password using AES encryption
    public static String encrypt(String password, SecretKey secretKey) throws Exception {
        Cipher cipher = Cipher.getInstance("AES");
        cipher.init(Cipher.ENCRYPT_MODE, secretKey);
        byte[] encryptedBytes = cipher.doFinal(password.getBytes());
        return Base64.encodeToString(encryptedBytes, Base64.DEFAULT); // Return Base64 encoded encrypted password
    }

    // Decrypt the password using AES decryption
    public static String decrypt(String encryptedPassword, SecretKey secretKey) throws Exception {
        Cipher cipher = Cipher.getInstance("AES");
        cipher.init(Cipher.DECRYPT_MODE, secretKey);
        byte[] decodedBytes = Base64.decode(encryptedPassword, Base64.DEFAULT);
        byte[] decryptedBytes = cipher.doFinal(decodedBytes);
        return new String(decryptedBytes);
    }

    // Use a constant key for the sake of simplicity in this example (use a secure method in production)
    public static SecretKey getDefaultSecretKey() {
        String key = "12345678901234561234567890123456"; // 32-byte key (256-bit)
        return new SecretKeySpec(key.getBytes(), "AES");
    }
}

package com.semple.manager.utils.util;

import lombok.extern.slf4j.Slf4j;

import javax.crypto.Cipher;
import java.security.*;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

/**
 * packageName com.semple.manager.utils.util
 *
 * @author feilong
 * @version JDK 8
 * @className RSAUtils
 * @date 2024/7/16
 * @description RSA加解密密工具类
 */
@Slf4j
public class RSAUtils {
    private static final String RSA = "RSA";
    private static final int KEY_SIZE = 2048;

    /**
     * @author feilong
     * @description // 生成公私钥
     * @date  2024/7/16 下午2:34
     * @return * @return {@link KeyPair }
     **/
    public static KeyPair generateKeyPair() {
        try {
            KeyPairGenerator keyGen = KeyPairGenerator.getInstance(RSA);
            keyGen.initialize(KEY_SIZE);
            return keyGen.generateKeyPair();
        } catch (NoSuchAlgorithmException e) {
            log.error("Error generating RSA key pair {}", e);
        }
        return null;
    }

    /***
     * @author feilong
     * @description // rsa公钥转base64字符串
     * @date  2024/7/16 下午2:42
     * @param  publicKey
     * @return * @return {@link null }
     **/
    public static String publicKeyToBase64(Key publicKey) {
        return Base64.getEncoder().encodeToString(publicKey.getEncoded());
    }


    /***
     * @author feilong
     * @description // rsa私钥转base64字符串
     * @date  2024/7/16 下午2:42
     * @param privateKey
     * @return * @return {@link String }
     **/
    public static String privateKeyToBase64(Key privateKey) {
        return Base64.getEncoder().encodeToString(privateKey.getEncoded());
    }

    /**
     * 将Base64编码的公钥字符串转换为PublicKey对象
     *
     * @param base64EncodedPublicKey Base64编码的公钥字符串
     * @return PublicKey 公钥对象
     */
    public static PublicKey base64ToPublicKey(String base64EncodedPublicKey) {
        try {
            byte[] keyBytes = Base64.getDecoder().decode(base64EncodedPublicKey);
            X509EncodedKeySpec spec = new X509EncodedKeySpec(keyBytes);
            KeyFactory kf = KeyFactory.getInstance("RSA");
            return kf.generatePublic(spec);
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new RuntimeException("Failed to convert Base64 encoded string to PublicKey", e);
        }
    }

    /**
     * 将Base64编码的私钥字符串转换为PrivateKey对象
     *
     * @param base64EncodedPrivateKey Base64编码的私钥字符串
     * @return PrivateKey 私钥对象
     */
    public static PrivateKey base64ToPrivateKey(String base64EncodedPrivateKey) {
        try {
            byte[] keyBytes = Base64.getDecoder().decode(base64EncodedPrivateKey);
            PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(keyBytes);
            KeyFactory kf = KeyFactory.getInstance("RSA");
            return kf.generatePrivate(spec);
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new RuntimeException("Failed to convert Base64 encoded string to PrivateKey", e);
        }
    }


    /***
     * @author feilong
     * @description // 加密后返回base64
     * @date  2024/7/16 下午2:35
     * @param publicKey
     * @param text
     * @return * @return {@link String }
     **/
    public static String encryptWithPublicKey(PublicKey publicKey, String text) {
        try {
            Cipher cipher = Cipher.getInstance(RSA);
            cipher.init(Cipher.ENCRYPT_MODE, publicKey);
            byte[] encryptedBytes = cipher.doFinal(text.getBytes());
            return Base64.getEncoder().encodeToString(encryptedBytes);
        } catch (Exception e) {
            throw new RuntimeException("Encryption failed", e);
        }
    }

    /***
     * @author feilong
     * @description //解密base64后的结果
     * @date  2024/7/16 下午2:35
     * @param privateKey
     * @param encryptedText
     * @return * @return {@link String }
     **/
    public static String decryptWithPrivateKey(PrivateKey privateKey, String encryptedText) {
        try {
            byte[] encryptedBytes = Base64.getDecoder().decode(encryptedText);
            Cipher cipher = Cipher.getInstance(RSA);
            cipher.init(Cipher.DECRYPT_MODE, privateKey);
            byte[] decryptedBytes = cipher.doFinal(encryptedBytes);
            return new String(decryptedBytes);
        } catch (Exception e) {
            throw new RuntimeException("Decryption failed", e);
        }
    }

}


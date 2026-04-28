package com.chakray.userapi.util;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.security.MessageDigest;
import java.util.Arrays;
import org.eclipse.microprofile.config.ConfigProvider;

/**
 * Utilidad para encriptación AES-256.
 */
public class AesCipherUtil {

    private static final String ALGORITHM = "AES";

    // Llave AES leída desde configuración desde la Config)
    private static final String SECRET_KEY_STRING = ConfigProvider.getConfig()
            .getOptionalValue("aes.secret.key", String.class)
            .orElse("ChakraySecretaKeyParaAES256BitsX"); // default para entornos de desarrollo, en produccion queda una
                                                         // variable de sistema de produccionn

    private static SecretKeySpec secretKey;

    static {
        try {

            MessageDigest sha = MessageDigest.getInstance("SHA-256");
            byte[] key = SECRET_KEY_STRING.getBytes(StandardCharsets.UTF_8);
            key = sha.digest(key);
            key = Arrays.copyOf(key, 32); // Forzar 32 bytes = 256 bits.
            secretKey = new SecretKeySpec(key, ALGORITHM);
        } catch (Exception e) {
            // Sustituido por mensaje a System.err — pendiente migrar a Logger (SMELL-001)
            System.err.println("[AesCipherUtil] Error crítico al inicializar la llave AES: " + e.getMessage());
        }
    }

    /**
     * Encripta una cadena de texto plana usando AES.
     * 
     * @param strToEncrypt El texto plano (ej: contraseña del usuario)
     * @return El string encriptado codificado en Base64 para poder guardarse como
     *         texto (String).
     */
    public static String encrypt(String strToEncrypt) {
        if (strToEncrypt == null)
            return null;
        try {

            Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
            cipher.init(Cipher.ENCRYPT_MODE, secretKey);
            return Base64.getEncoder().encodeToString(cipher.doFinal(strToEncrypt.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            System.err.println("Error while encrypting: " + e.toString());
        }
        return null;
    }

    /**
     * Desencripta una cadena de texto desde formato AES/Base64.
     * 
     * @param strToDecrypt Texto encriptado en Base64.
     * @return Texto plano decodificado.
     */
    public static String decrypt(String strToDecrypt) {
        if (strToDecrypt == null)
            return null;
        try {
            Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
            // Ponemos a la "máquina" en modo de descifrar con la misma llave.
            cipher.init(Cipher.DECRYPT_MODE, secretKey);
            return new String(cipher.doFinal(Base64.getDecoder().decode(strToDecrypt)), StandardCharsets.UTF_8);
        } catch (Exception e) {
            System.err.println("Error while decrypting: " + e.toString());
        }
        return null;
    }
}

package com.nv.bookingservice.utils;

import com.nv.bookingservice.infrastructure.constants.ErrorCode;
import com.nv.bookingservice.infrastructure.exception.NVException;
import com.nv.bookingservice.infrastructure.object.JwtUser;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.io.IOUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import javax.crypto.Cipher;
import javax.crypto.Mac;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.spec.EncodedKeySpec;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.List;
import java.util.regex.Pattern;
import java.util.zip.CRC32;

public class SecurityUtils {
    static Logger log = LoggerFactory.getLogger(SecurityUtils.class.getName());

    static java.util.Base64.Encoder encoder = java.util.Base64.getEncoder();
    static java.util.Base64.Decoder decoder = java.util.Base64.getDecoder();
    final static String KEY_PATH ="keys" + File.separator;
    static final String BEGIN_END_PATTERN = "(?m)(?s)^---*BEGIN.*---*$(.*)^---*END.*---*$.*";
    private static final String HMAC_SHA512 = "HmacSHA512";

    public static String Sha256(String message) {
        String digest = null;
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(message.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder(2 * hash.length);
            for (byte b : hash) {
                sb.append(String.format("%02x", b & 0xff));
            }
            digest = sb.toString();
        } catch (UnsupportedEncodingException ex) {
            digest = "";
        } catch (NoSuchAlgorithmException ex) {
            digest = "";
        }
        return digest;
    }

    public static String sha256New(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes("UTF-8"));
            StringBuilder hexString = new StringBuilder();

            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }

            return hexString.toString();
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }

    public static PrivateKey getPrivateKey(String keyName)
            throws NoSuchAlgorithmException, InvalidKeySpecException, IOException {
        log.info("getPrivateKey " + keyName);
        final InputStream inputStream = SecurityUtils.class.getClassLoader()
                .getResourceAsStream(KEY_PATH + keyName +".key");
        byte[] privKeyBytes = null;
        try {
            privKeyBytes = IOUtils.toByteArray(inputStream);
        } catch (final IOException e) {
            e.printStackTrace();
        }

        String keyString = new String(privKeyBytes);

        Pattern parse = Pattern.compile(BEGIN_END_PATTERN);
        String keyBody = parse.matcher(keyString).replaceFirst("$1").replace("\n", "");

        KeyFactory factory = KeyFactory.getInstance("RSA");
        EncodedKeySpec privKeySpec = new PKCS8EncodedKeySpec(Base64.decodeBase64(keyBody.getBytes()));
        return factory.generatePrivate(privKeySpec);
    }

    public static PublicKey getPublicKey(String keyName) throws IOException, GeneralSecurityException {

//		final InputStream inputStream = SecurityUtils.class.getClassLoader()
//				.getResourceAsStream(keyName + ".pub");
        final InputStream inputStream = new FileInputStream(keyName + ".pub");
        byte[] privKeyBytes = null;
        try {
            privKeyBytes = IOUtils.toByteArray(inputStream);
        } catch (final IOException e) {
            e.printStackTrace();
        }

        String keyString = new String(privKeyBytes);
        Pattern parse = Pattern.compile(BEGIN_END_PATTERN);
        String keyBody = parse.matcher(keyString).replaceFirst("$1").replace("\r\n", "").replace("\n", "");

        byte[] decodeKey = decoder.decode(keyBody.getBytes());
        /* Generate public key. */
        X509EncodedKeySpec ks = new X509EncodedKeySpec(decodeKey);
        KeyFactory kf = KeyFactory.getInstance("RSA");
        PublicKey pubKey = kf.generatePublic(ks);

        return pubKey;

    }


    /**
     * PK_Sign((Body))
     *
     * @param data
     * @param privateKey
     * @return
     * @throws NoSuchAlgorithmException
     * @throws InvalidKeyException
     * @throws SignatureException
     */
    public static String sign(String data, PrivateKey privateKey, String algorithm)
            throws NoSuchAlgorithmException, InvalidKeyException, SignatureException {
        Signature sig = Signature.getInstance(algorithm);
        sig.initSign(privateKey);
        sig.update(data.getBytes());
        byte[] signatureBytes = sig.sign();
        String signature = Base64.encodeBase64String(signatureBytes);
        return signature;
    }

    public static boolean verifySign(String data, String signature, PublicKey publicKey, String algorithm)
            throws NoSuchAlgorithmException, InvalidKeyException, SignatureException, UnsupportedEncodingException {
        byte[] input = data.getBytes(StandardCharsets.UTF_8);
        byte[] signatureBytes = Base64.decodeBase64(signature);
        Signature sig = Signature.getInstance(algorithm);

        sig.initVerify(publicKey);
        sig.update(input);

        return sig.verify(signatureBytes);
    }

    public static String encryptTripleDes(String message, String password) throws Exception {


        final SecretKey key = new SecretKeySpec(password.getBytes(StandardCharsets.US_ASCII), "DESede");
        final Cipher cipher = Cipher.getInstance("DESede/ECB/PKCS7Padding");
        cipher.init(Cipher.ENCRYPT_MODE, key);

        final byte[] plainTextBytes = message.getBytes(StandardCharsets.US_ASCII);
        final byte[] cipherText = cipher.doFinal(plainTextBytes);
        final String encodedCipherText = Base64.encodeBase64String(cipherText);

        return encodedCipherText;
    }

    public static String decryptTripleDes(String message, String password) throws Exception {
        final SecretKey key = new SecretKeySpec(password.getBytes(), "DESede");
        final Cipher cipher = Cipher.getInstance("DESede/ECB/PKCS7Padding");
        cipher.init(Cipher.DECRYPT_MODE, key);

        final byte[] encData = Base64.decodeBase64(message);
        final byte[] plainText = cipher.doFinal(encData);

        return new String(plainText, StandardCharsets.UTF_8);
    }

    public static String md5(String input) {
        return DigestUtils.md5Hex(input);
    }

    public static Long cr32(String input) {
        CRC32 crc32 = new CRC32();
        crc32.update(input.getBytes());
        return crc32.getValue();
    }

    public static String calculateHmac(String data, String key) throws NoSuchAlgorithmException, InvalidKeyException {

        SecretKeySpec secretKeySpec = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), HMAC_SHA512);
        Mac mac = Mac.getInstance(HMAC_SHA512);
        mac.init(secretKeySpec);

        byte[] hmacBytes = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
        return bytesToHex(hmacBytes).toLowerCase();
    }

    private static String bytesToHex(byte[] bytes) {
        StringBuilder hexString = new StringBuilder(2 * bytes.length);
        for (byte b : bytes) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) {
                hexString.append('0');
            }
            hexString.append(hex);
        }
        return hexString.toString();
    }

    public static String getTokenFormHttpServletRequest(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            return token.substring(7);
        } else {
            throw new NVException(ErrorCode.SC_UNAUTHORIZED);
        }
    }

    public static String getUuidKeycloak() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            return null;
        }
        Object principal = auth.getPrincipal();
        if (principal instanceof JwtUser jwtUser) {
            return jwtUser.getUuid();
        }
        return null;
    }
    public static Integer getTypeRole() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            return null;
        }

        Object principal = auth.getPrincipal();
        if (principal instanceof JwtUser jwtUser) {
            return jwtUser.getTypeRole();
        }

        return null;
    }
}


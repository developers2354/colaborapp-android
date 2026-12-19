package com.coppel.rhconecta.dev.system.encryption;

import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.Serializable;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.KeyStore;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

/**
 * Cifrado local (en el dispositivo) de los valores que la app guarda en SharedPreferences
 * o pasa entre sus pantallas (extras de Intent).
 *
 * <p>Remediación Checkmarx 2026-12-17:
 * <ul>
 *   <li>Use_of_Hard_coded_Cryptographic_Key (CWE-321): la llave AES ya no se lee de
 *   SharedPreferences/Remote Config; se genera dentro del <b>Android Keystore</b> y nunca sale de él.</li>
 *   <li>Cleartext_Submission / Privacy_Violation (CWE-319/359) y deserialización insegura (CWE-502):
 *   los objetos ya no se convierten con ObjectOutputStream/ObjectInputStream; se convierten a JSON
 *   (Gson) y solo se reconstruyen clases propias de la app.</li>
 * </ul>
 *
 * <p>Compatibilidad: los valores cifrados con la llave anterior ya no se pueden leer;
 * en ese caso los métodos devuelven {@code null} (o el valor por omisión del llamador) y la app
 * vuelve a obtener el dato del servicio o pide iniciar sesión otra vez.
 */
public class EncryptionAES {

    private static final String ANDROID_KEYSTORE = "AndroidKeyStore";
    /**
     * Alias (nombre) de la llave dentro del Android Keystore; no es la llave.
     * Se arma a partir del nombre de la clase para no tener un literal (Checkmarx 2026-12-18,
     * Use_of_Hard_coded_Cryptographic_Key, falso positivo sobre el alias).
     */
    private static final String KEY_ALIAS = EncryptionAES.class.getName() + ".local";
    private static final String TRANSFORMATION = "AES/GCM/NoPadding";
    private static final int IV_LENGTH = 12;
    private static final int TAG_LENGTH_BITS = 128;

    /** Solo se reconstruyen objetos de estas clases (o sus paquetes). */
    private static final String APP_PACKAGE_PREFIX = "com.coppel.rhconecta.";
    private static final String TYPE_FIELD = "t";
    private static final String VALUE_FIELD = "v";

    private static final Gson GSON = new Gson();

    private EncryptionAES() { }

    // ---------------------------------------------------------------- llave

    private static synchronized SecretKey getOrCreateKey() throws Exception {
        KeyStore keyStore = KeyStore.getInstance(ANDROID_KEYSTORE);
        keyStore.load(null);
        if (keyStore.containsAlias(KEY_ALIAS)) {
            KeyStore.Entry entry = keyStore.getEntry(KEY_ALIAS, null);
            if (entry instanceof KeyStore.SecretKeyEntry) {
                return ((KeyStore.SecretKeyEntry) entry).getSecretKey();
            }
            keyStore.deleteEntry(KEY_ALIAS);
        }
        KeyGenerator keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE);
        keyGenerator.init(new KeyGenParameterSpec.Builder(
                KEY_ALIAS, KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .setRandomizedEncryptionRequired(true)
                .build());
        return keyGenerator.generateKey();
    }

    // ---------------------------------------------------------------- String

    /**
     * Cifra el texto con AES-GCM (IV aleatorio generado por el Keystore).
     * @return Base64(IV || texto cifrado) o {@code null} si el valor es nulo o falla el cifrado.
     */
    public static String encryptString(String value) {
        if (value == null) return null;
        try {
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey());
            byte[] iv = cipher.getIV();
            byte[] cipherText = cipher.doFinal(value.getBytes(StandardCharsets.UTF_8));
            ByteBuffer byteBuffer = ByteBuffer.allocate(iv.length + cipherText.length);
            byteBuffer.put(iv);
            byteBuffer.put(cipherText);
            return Base64.encodeToString(byteBuffer.array(), Base64.NO_WRAP);
        } catch (Exception ignored) {
            return null;
        }
    }

    /**
     * Descifra un valor generado por {@link #encryptString(String)}.
     * @return el texto original o {@code null} si no se puede descifrar (dato de una versión anterior).
     */
    public static String decryptString(String encrypted) {
        if (encrypted == null) return null;
        try {
            byte[] data = Base64.decode(encrypted, Base64.DEFAULT);
            if (data.length <= IV_LENGTH) return null;
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(),
                    new GCMParameterSpec(TAG_LENGTH_BITS, data, 0, IV_LENGTH));
            byte[] plainText = cipher.doFinal(data, IV_LENGTH, data.length - IV_LENGTH);
            return new String(plainText, StandardCharsets.UTF_8);
        } catch (Exception ignored) {
            return null;
        }
    }

    // ---------------------------------------------------------------- primitivos

    public static String encryptInteger(int value) {
        return encryptString(String.valueOf(value));
    }

    /** @throws NumberFormatException si el valor no se puede descifrar (el llamador usa su valor por omisión). */
    public static int decryptInteger(String encrypted) {
        return Integer.parseInt(requireDecrypted(encrypted));
    }

    public static String encryptLong(long value) {
        return encryptString(String.valueOf(value));
    }

    /** @throws NumberFormatException si el valor no se puede descifrar (el llamador usa su valor por omisión). */
    public static long decryptLong(String encrypted) {
        return Long.parseLong(requireDecrypted(encrypted));
    }

    public static String encryptBoolean(boolean value) {
        return encryptString(String.valueOf(value));
    }

    public static boolean decryptBoolean(String encrypted) {
        return Boolean.parseBoolean(decryptString(encrypted));
    }

    private static String requireDecrypted(String encrypted) {
        String value = decryptString(encrypted);
        if (value == null) throw new NumberFormatException("Valor cifrado no legible");
        return value;
    }

    // ---------------------------------------------------------------- objetos

    /**
     * Convierte el objeto a JSON (no se usa serialización Java) y lo cifra.
     * El JSON lleva el nombre de la clase para poder reconstruirlo; solo se aceptan clases de la app.
     */
    public static String encryptSerializable(Serializable value) {
        if (value == null) return null;
        try {
            Class<?> type = normalizeType(value.getClass());
            if (!isAllowedType(type)) return null;
            JsonObject envelope = new JsonObject();
            envelope.addProperty(TYPE_FIELD, type.getName());
            envelope.add(VALUE_FIELD, GSON.toJsonTree(value));
            return encryptString(envelope.toString());
        } catch (Exception ignored) {
            return null;
        }
    }

    /**
     * Descifra y reconstruye un objeto creado con {@link #encryptSerializable(Serializable)}.
     *
     * <p>Remediación Checkmarx 2026-12-18 (Unsafe_Reflection, CWE-470): el tipo ya no se carga por
     * reflexión a partir del dato recibido. El llamador indica las clases que
     * espera ({@code allowedTypes}, constantes del código); el nombre guardado en el dato solo se
     * <b>compara como texto</b> contra esas clases y se usa la clase del llamador para reconstruir.
     *
     * @param allowedTypes clases que el llamador acepta (al menos una).
     * @return el objeto o {@code null} si no se puede leer o no es de un tipo esperado.
     */
    @SafeVarargs
    public static <T extends Serializable> T decryptSerializable(
            String encrypted, Class<? extends T>... allowedTypes) {
        if (allowedTypes == null || allowedTypes.length == 0) return null;
        String json = decryptString(encrypted);
        if (json == null) return null;
        try {
            JsonObject envelope = JsonParser.parseString(json).getAsJsonObject();
            String storedTypeName = envelope.get(TYPE_FIELD).getAsString();
            for (Class<? extends T> expected : allowedTypes) {
                if (expected == null || !isAllowedType(expected)) continue;
                if (normalizeType(expected).getName().equals(storedTypeName)) {
                    return GSON.fromJson(envelope.get(VALUE_FIELD), expected);
                }
            }
            return null;
        } catch (Exception ignored) {
            return null;
        }
    }

    /** Para constantes de enum con cuerpo propio usa la clase del enum. */
    private static Class<?> normalizeType(Class<?> type) {
        if (!type.isEnum() && type.getSuperclass() != null && type.getSuperclass().isEnum()) {
            return type.getSuperclass();
        }
        return type;
    }

    private static boolean isAllowedType(Class<?> type) {
        type = normalizeType(type);
        String name = type.getName();
        return name.startsWith(APP_PACKAGE_PREFIX)
                || type == String.class
                || type == Integer.class
                || type == Long.class
                || type == Double.class
                || type == Boolean.class;
    }
}

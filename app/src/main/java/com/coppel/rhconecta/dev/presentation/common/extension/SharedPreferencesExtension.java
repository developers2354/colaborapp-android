package com.coppel.rhconecta.dev.presentation.common.extension;


import android.content.Context;
import android.content.SharedPreferences;

import com.coppel.rhconecta.dev.system.encryption.EncryptionAES;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.Serializable;

/* */
public class SharedPreferencesExtension {

    /**
     *
     */
    public static void putString(
            SharedPreferences sharedPreferences,
            String key,
            String value
    ) {
        String encryptedValue = EncryptionAES.encryptString(value);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(key, encryptedValue);
        editor.apply();
    }

    /**
     *
     */
    public static String getString(
            SharedPreferences sharedPreferences,
            String key,
            String defaultValue
    ) {
        String savedValue = "";
        try {
            savedValue = sharedPreferences.getString(key, defaultValue);
            // Se debe agregar una validacion doble ya que puede haber dispositivos que actualmente
            // tengan informacion sin cifrar
            return EncryptionAES.decryptString(savedValue);
        } catch (Exception exception) {
            // Para que no se pierda dicha informacion se intentara consumir la informacion y
            // transformar de tal modo que se obtenga y cifre en una accion.
            putString(sharedPreferences, key, savedValue);
            return savedValue;
        }
    }

    /**
     *
     */
    public static void putInteger(
            SharedPreferences sharedPreferences,
            String key,
            int value
    ) {
        String encryptedSerializable = EncryptionAES.encryptInteger(value);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(key, encryptedSerializable);
        editor.apply();
    }

    /**
     *
     */
    public static int getInteger(
            SharedPreferences sharedPreferences,
            String key,
            int defaultValue
    ) {
        // Se debe agregar una validacion doble ya que puede haber dispositivos que actualmente
        // tengan informacion sin cifrar
        try {
            String encryptedValue = sharedPreferences.getString(key, null);
            if (encryptedValue == null)
                return defaultValue;
            return EncryptionAES.decryptInteger(encryptedValue);
        } catch (Exception exception) {
            // Para que no se pierda dicha informacion se intentara consumir la informacion y
            // transformar de tal modo que se obtenga y cifre en una accion.
            try {
                int notEncryptedValue = sharedPreferences.getInt(key, defaultValue);
                putInteger(sharedPreferences, key, notEncryptedValue);
                return notEncryptedValue;
            } catch (Exception ignore) { /* PASS */ }
            // Si no es posible obtener el valor de forma String o Integer, se retorna el valor
            // por omision.
            return defaultValue;
        }
    }

    /**
     *
     */
    public static void putLong(
            SharedPreferences sharedPreferences,
            String key,
            long value
    ) {
        String encryptedSerializable = EncryptionAES.encryptLong(value);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(key, encryptedSerializable);
        editor.apply();
    }

    /**
     *
     */
    public static long getLong(
            SharedPreferences sharedPreferences,
            String key,
            long defaultValue
    ) {
        try {
            String encryptedValue = sharedPreferences.getString(key, null);
            if (encryptedValue == null)
                return defaultValue;
            return EncryptionAES.decryptLong(encryptedValue);
        } catch (Exception exception) {
            return defaultValue;
        }
    }

    /**
     *
     */
    public static void putBoolean(
            SharedPreferences sharedPreferences,
            String key,
            boolean value
    ) {
        // Se guarda cifrado (AES) igual que putString: nunca en claro (CWE-312/CWE-922).
        String encryptedValue = EncryptionAES.encryptString(String.valueOf(value));
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(key, encryptedValue);
        editor.apply();
    }

    /**
     *
     */
    public static boolean getBoolean(
            SharedPreferences sharedPreferences,
            String key,
            boolean defaultValue
    ) {
        // Se debe agregar una validacion doble ya que puede haber dispositivos que actualmente
        // tengan informacion sin cifrar
        try {
            String storedValue = sharedPreferences.getString(key, null);
            if (storedValue == null)
                return defaultValue;
            // Valor anterior guardado en claro ("true"/"false"): se lee y se reescribe cifrado.
            if ("true".equalsIgnoreCase(storedValue) || "false".equalsIgnoreCase(storedValue)) {
                boolean legacyValue = Boolean.parseBoolean(storedValue);
                putBoolean(sharedPreferences, key, legacyValue);
                return legacyValue;
            }
            try {
                return Boolean.parseBoolean(EncryptionAES.decryptString(storedValue));
            } catch (Exception decryptError) {
                return defaultValue;
            }
        } catch (Exception exception) {
            // Para que no se pierda dicha informacion se intentara consumir la informacion y
            // transformar de tal modo que se obtenga y cifre en una accion.
            try {
                boolean notEncryptedValue = sharedPreferences.getBoolean(key, defaultValue);
                putBoolean(sharedPreferences, key, notEncryptedValue);
                return notEncryptedValue;
            } catch (Exception ignore) { /* PASS */ }
            // Si no es posible obtener el valor de forma String o Boolean, se retorna el valor
            // por omision.
            return defaultValue;
        }
    }

    /**
     *
     */
    public static void putSerializable(
            SharedPreferences sharedPreferences,
            String key,
            Serializable value
    ) {
        String encryptedSerializable = EncryptionAES.encryptSerializable(value);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(key, encryptedSerializable);
        editor.apply();
    }

    public static Serializable getSerializable(
            SharedPreferences sharedPreferences,
            String key
    ) {
        // Remediacion Checkmarx 2026-12-17 (CWE-502): ya no se deserializa con ObjectInputStream
        // ningun valor heredado en claro; si el valor no se puede descifrar se trata como ausente.
        if (key == null) return null;
        try {
            String encryptedValue = sharedPreferences.getString(key, null);
            if (encryptedValue == null) return null;
            return EncryptionAES.decryptSerializable(encryptedValue);
        } catch (Exception exception) {
            return null;
        }
    }


    public static void putJsonObject(
            SharedPreferences sharedPreferences,
            String key,
            String value
    ) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(key, value);
        editor.apply();
    }

    public static JsonObject getJsonObject(
            SharedPreferences sharedPreferences,
            String key
    ) {
        String savedValue = "";
        try {
            savedValue = sharedPreferences.getString(key, null);
            return (JsonObject) new JsonParser().parse(savedValue);
        } catch (Exception exception) {
            putString(sharedPreferences, key, savedValue);
            return (JsonObject) new JsonParser().parse(savedValue);
        }
    }

}

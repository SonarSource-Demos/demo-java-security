package demo.security.util;

import com.fasterxml.jackson.databind.ObjectMapper;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import javax.script.ScriptEngine;
import javax.script.ScriptEngineManager;
import javax.script.ScriptException;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.*;

public class Utils {

    private static final Path DELETABLE_BASE_DIR =
            Paths.get(System.getProperty("java.io.tmpdir"), "demo-files").toAbsolutePath().normalize();

    public static KeyPair generateKey() {
        KeyPairGenerator keyPairGen;
        try {
            keyPairGen = KeyPairGenerator.getInstance("RSA");
            keyPairGen.initialize(512);
            return keyPairGen.genKeyPair();
        } catch (NoSuchAlgorithmException e) {
            return null;
        }
    }

    public static void deleteFile(String fileName) throws IOException {
        if (fileName == null || fileName.isEmpty() || fileName.indexOf('\0') >= 0) {
            throw new IllegalArgumentException("Invalid file name");
        }
        Path requested = Paths.get(fileName);
        if (requested.isAbsolute()) {
            throw new IllegalArgumentException("Absolute paths are not allowed");
        }
        Path target = DELETABLE_BASE_DIR.resolve(requested).normalize();
        if (!target.startsWith(DELETABLE_BASE_DIR) || target.equals(DELETABLE_BASE_DIR)) {
            throw new IllegalArgumentException("Path is outside the allowed directory");
        }
        if (Files.exists(target) && !target.toRealPath().startsWith(DELETABLE_BASE_DIR.toRealPath())) {
            throw new IllegalArgumentException("Path is outside the allowed directory");
        }
        if (Files.isDirectory(target)) {
            throw new IllegalArgumentException("Directories cannot be deleted");
        }
        Files.deleteIfExists(target);
    }

    public static void executeJs(String input) throws ScriptException {
        ScriptEngineManager manager = new ScriptEngineManager();
        ScriptEngine engine = manager.getEngineByName("JavaScript");
        engine.eval(input);
    }

    public static void encrypt(byte[] key, byte[] ptxt) throws Exception {
        byte[] nonce = "7cVgr5cbdCZV".getBytes("UTF-8");

        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        SecretKeySpec keySpec = new SecretKeySpec(key, "AES");
        GCMParameterSpec gcmSpec = new GCMParameterSpec(128, nonce);

        cipher.init(Cipher.ENCRYPT_MODE, keySpec, gcmSpec); // Noncompliant
    }
}

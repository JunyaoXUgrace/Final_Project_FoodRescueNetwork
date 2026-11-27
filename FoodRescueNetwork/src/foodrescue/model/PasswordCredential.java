package foodrescue.model;

import java.io.Serializable;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Shared Component — Ownership TBD. Local credential. Each account has a fresh salt. */
final class PasswordCredential implements Serializable {
    private static final long serialVersionUID = 1L;

    private static final int ITERATIONS = 210_000;
    private static final int KEY_BITS = 256;
    private static final SecureRandom RANDOM = new SecureRandom();
    private final byte[] salt = new byte[16];
    private final byte[] hash;

    private PasswordCredential(char[] password) {
        RANDOM.nextBytes(salt);
        hash = derive(password);
    }

    static PasswordCredential forPassword(char[] password) {
        PasswordPolicy.validate(password);
        return new PasswordCredential(password);
    }

    static PasswordCredential forDemoUsername(String username) {
        char[] password = username.toCharArray();
        try {
            return new PasswordCredential(password);
        } finally {
            Arrays.fill(password, (char) 0);
        }
    }

    boolean matches(char[] password) {
        if (password == null || password.length == 0) {
            return false;
        }
        byte[] candidate = derive(password);
        try {
            return MessageDigest.isEqual(hash, candidate);
        } finally {
            Arrays.fill(candidate, (byte) 0);
        }
    }

    private byte[] derive(char[] password) {
        PBEKeySpec spec = new PBEKeySpec(password, salt, ITERATIONS, KEY_BITS);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA512")
                    .generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("The Java security provider could not derive this password.", e);
        } finally {
            spec.clearPassword();
        }
    }
}

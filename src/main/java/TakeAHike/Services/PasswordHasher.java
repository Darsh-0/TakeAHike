package TakeAHike.Services;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.SecureRandom;
import java.util.Base64;

public class PasswordHasher {
    private static final int ITERATIONS = 65536; // (2^16) to slow down brute force attacks
    private static final int KEY_LENGTH = 256;

    /**
     * Generates a random 16-byte salt.
     */
    public static String generateSalt() {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }

    /**
     * Hashes a password using the provided salt.
     * Returns a Base64-encoded hash string.
     */
    public static String[] hashPassword(String password, String saltBase64) throws Exception {
        if (saltBase64 == null) { saltBase64 = generateSalt(); }
        byte[] salt = Base64.getDecoder().decode(saltBase64);
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_LENGTH);
        SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
        byte[] hash = factory.generateSecret(spec).getEncoded();
        return new String[]{Base64.getEncoder().encodeToString(hash), saltBase64};
    }

    /**
     * Verifies that a given password matches the stored hash and salt.
     */
    public static boolean verifyPassword(String enteredPassword, String storedSaltBase64, String storedHashBase64) throws Exception {
        // Recreate the hash from the entered password and stored salt
        String[] result = hashPassword(enteredPassword, storedSaltBase64);
        String newHashBase64 = result[0];

        // Constant-time comparison to prevent timing attacks
        byte[] storedHash = Base64.getDecoder().decode(storedHashBase64);
        byte[] newHash = Base64.getDecoder().decode(newHashBase64);

        if (storedHash.length != newHash.length) return false;
        int diff = 0;
        for (int i = 0; i < storedHash.length; i++) {
            diff |= storedHash[i] ^ newHash[i];
        }
        return diff == 0;
    }

}

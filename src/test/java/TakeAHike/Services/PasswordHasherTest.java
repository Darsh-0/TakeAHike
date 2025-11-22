package TakeAHike.Services;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class PasswordHasherTest {
    static String password;
    static String hash;
    static String salt;

    @BeforeAll
    public static void setUp() throws Exception {
        password = "password1";
        String[] result = PasswordHasher.hashPassword(password, null);
        hash = result[0];
        salt = result[1];

    }

    // generate salt is random
    @Test
    public void generateSaltTestIsRandom(){
        // every user should get a new salt to ensure security
        String salt1 = PasswordHasher.generateSalt();
        String salt2 = PasswordHasher.generateSalt();
        assertNotEquals(salt1, salt2);
    }

    // password hashes correctly with same salt
    @Test
    public void hashPasswordTestCorrect() throws Exception {
        String generatedPassword = PasswordHasher.hashPassword(password, salt)[0];
        assertEquals(hash, generatedPassword);
    }

    // password is not the same with different salt
    @Test
    public void hashPasswordTestIncorrect() throws Exception {
        String newSalt = PasswordHasher.generateSalt();
        String generatedPassword = PasswordHasher.hashPassword(password, newSalt)[0];
        assertNotEquals(hash, generatedPassword);
    }

    // verify password correct
    @Test
    public void verifyPasswordTestCorrect() throws Exception {
        boolean verify = PasswordHasher.verifyPassword(password, salt, hash);
        assertTrue(verify);
    }

    //verify password incorrect
    @Test
    public void verifyPasswordTestIncorrect() throws Exception {
        String newSalt = PasswordHasher.generateSalt();
        boolean verify = PasswordHasher.verifyPassword(password, newSalt, hash);
        assertFalse(verify);
    }
}

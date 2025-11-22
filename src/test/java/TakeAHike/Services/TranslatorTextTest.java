package TakeAHike.Services;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

public class TranslatorTextTest {
    static TranslatorText translator;

    @BeforeAll
    public static void beforeAll() {
        translator = new TranslatorText();
    }

    @Test
    public void testGetTranslationCaseDifference() {
        String input = "DIFFICULTY";
        String expected = "Uaua";
        String actual = translator.getTranslation(input);
        assertEquals(expected, actual, "Translation for uppercase input failed");
    }

    @Test
    public void getTranslationNotFound() {
        String text = "Not there";
        String result = translator.getTranslation(text);

        assertEquals(text, result, "Translation should return the original text if not found");
    }

    @Test
    public void testGetTextFromJsonWorksCorrectly() {
        String jsonInput = "[{\"translations\":[{\"text\":\"hello there\",\"to\":\"mi\"}]}]";
        String expected = "hello there";
        String actual = translator.getTextFromJson(jsonInput);
        assertEquals(expected, actual, "JSON parsing failed to extract the correct text");
    }

//    @Test
//    public void PostReturnsTranslation() throws IOException {
//        String testText = "hello there";
//        String result = translator.Post(testText);
//        assertEquals("tena koe", result);
//    }
//
//    @Test
//    public void PostReturnsStringNotJson() throws IOException {
//        String testText = "hello there";
//        String result = translator.Post(testText);
//        String json = "[{\"translations\":[{\"text\":\"tena koe\",\"to\":\"mi\"}]}]";
//        assertNotEquals(json, result);
//    }


}

package TakeAHike.Services;

import java.io.*;
import java.util.*;

import com.google.gson.*;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

/**
 * This class handles interactions with the Azure AI Translator, and formats the output from the Translator.
 * It also loads the local dictionary with Te Reo Maori translations.
 */
public class TranslatorText {
    private static final String key = "2AntnAKJUESiW0hFe3WUMowVvCrRQo3JdSfDD909V1AV8MflOdGaJQQJ99BIACi0881XJ3w3AAAbACOGJO2o"; // needs to be removed, something with Azure vault
    private final String endpoint = "https://api.cognitive.microsofttranslator.com";
    private final String routeToMaori = "/translate?api-version=3.0&from=en&to=mi";

    private final String url = endpoint.concat(routeToMaori); // this will only work to translate to te reo maori

    // location, also known as region.
    private final static String location = "japaneast";

    // Instantiates the OkHttpClient.
    private final OkHttpClient client = new OkHttpClient();

    // Dictionary
    private static final Map<String, String> dict = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);

    /**
     * Static initializer block used to load the local dictionary.
     */
    static {
        try (InputStreamReader reader = new InputStreamReader(Objects.requireNonNull(TranslatorText.class.getResourceAsStream("/dictionary.json")))) {
            Gson gson = new Gson();
            Map<String, String> original = gson.fromJson(reader, Map.class);
            // Add English to Maori
            dict.putAll(original);
            // Add Maori to English (reverse mapping)
            for (Map.Entry<String, String> entry : original.entrySet()) {
                dict.put(entry.getValue(), entry.getKey());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * This function performs a POST request, which gives the translated text in the form [{"translations":[{"text":"<translation>","to":"mi"}]}]
     * Before returning the response, getTextFromJson is called to return only the translated text.
     * @param textToTranslate input text that will be translated.
     * @return The translated message as a String.
     * @throws IOException when connecting to the Azure server fails for some reason.
     */
    public String Post(String textToTranslate) throws IOException {
        MediaType mediaType = MediaType.parse("application/json");

        // RequestBody content needs a specific format
        RequestBody body = RequestBody.create(mediaType,
                "[{\"Text\": \"" + textToTranslate + "\"}]");
        Request request = new Request.Builder()
                .url(url)
                .post(body)
                .addHeader("Ocp-Apim-Subscription-Key", key)
                // location required if you're using a multi-service or regional (not global) resource.
                .addHeader("Ocp-Apim-Subscription-Region", location)
                .addHeader("Content-type", "application/json")
                .build();
        Response response = client.newCall(request).execute();
        assert response.body() != null;
        return getTextFromJson(response.body().string());
    }

    /**
     * This function extracts the translation from the Json response from the Post request.
     * @param json_text text received from Post request
     * @return String of the translated text.
     */
    public static String getTextFromJson(String json_text) {
        JsonArray arr = JsonParser.parseString(json_text).getAsJsonArray();
        JsonObject firstObj = arr.get(0).getAsJsonObject();
        JsonArray translations = firstObj.getAsJsonArray("translations");
        JsonObject firstTranslation = translations.get(0).getAsJsonObject();

        return firstTranslation.get("text").getAsString();
    }

    /**
     * Returns translation from an English word to a Te Reo Maori word, and vice versa
     * @param text English OR Maori word to be translated
     * @return translated text
     */
    public static String getTranslation(String text) {
        if (!dict.containsKey(text)) {

            // Split into words while keeping punctuation separate
            String[] words = text.split(" ");
            StringBuilder result = new StringBuilder();

            for (int i = 0; i < words.length; ) {
                boolean matched = false;

                // Try to match the longest phrase first
                for (int len = Math.min(3, words.length - i); len > 0; len--) {
                    StringBuilder phraseBuilder = new StringBuilder();

                    for (int j = 0; j < len; j++) {
                        if (j > 0) phraseBuilder.append(" ");
                        phraseBuilder.append(words[i + j].replaceAll("[^a-zA-Z0-9]+$", ""));
                    }

                    String phrase = phraseBuilder.toString();
                    String translation = dict.get(phrase);

                    if (translation != null) {
                        // Get punctuation from last word in phrase
                        String lastWord = words[i + len - 1];
                        String punctuation = lastWord.substring(lastWord.replaceAll("[^a-zA-Z0-9]+$", "").length());

                        result.append(translation).append(punctuation).append(" ");
                        i += len;
                        matched = true;
                        break;
                    }
                }

                // No phrase is matched, so use single words
                if (!matched) {
                    String baseWord = words[i].replaceAll("[^a-zA-Z0-9]+$", "");
                    String punctuation = words[i].substring(baseWord.length());

                    String translation = dict.getOrDefault(baseWord, baseWord);
                    result.append(translation).append(punctuation).append(" ");
                    i++;
                }
            }

            return result.toString().trim();
        } else {
            return dict.get(text);
        }
    }

    public static void main(String[] args) throws IOException {
        TranslatorText translatorText = new TranslatorText();
        System.out.println(translatorText.Post("Tautuhi ano i nga whiriwhiringa katoa"));
    }

}

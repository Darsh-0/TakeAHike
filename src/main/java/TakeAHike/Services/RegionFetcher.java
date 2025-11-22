package TakeAHike.Services;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Reverse geocodes latitude/longitude to get the region.
 */
public class RegionFetcher {
    /**
     * Reverse geocodes latitude/longitude to get the region.
     * @param lat Latitude
     * @param lon Longitude
     * @return Region name, or null if not found
     */
    public static String getRegion(double lat, double lon) {
        try {
            String apiKey = "f9dcc5d436e44f72a5c442debd592716";
            String urlStr = String.format("https://api.opencagedata.com/geocode/v1/json?q=%f+%f&key=%s", lat, lon, apiKey);

            // call API
            URL url = new URL(urlStr);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");

            // read response into a string
            BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
            reader.close();

            //extract results from JSON file
            JSONObject json = new JSONObject(response.toString());
            JSONArray results = json.getJSONArray("results");

            if (!results.isEmpty()) {
                JSONObject components = results.getJSONObject(0).getJSONObject("components");
                if (components.has("state")) {
                    return components.getString("state"); // region is called state becuase api is so american
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        System.out.println("Couldn't get region");
        return null;
    }
}

package TakeAHike.Services;

import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * Utility class for fetching elevation data from the OpenTopoData API.
 * Provides a method to retrieve elevation (in meters) for a given latitude and longitude.
 */
public class ElevationFetcher {

    private static final String API_URL = "https://api.opentopodata.org/v1/srtm90m";

    /**
     * Get elevation in meters for a given latitude and longitude.
     * @param lat Latitude in decimal degrees
     * @param lon Longitude in decimal degrees
     * @return elevation in meters, or null if failed
     */
    public static Double getElevation(double lat, double lon) {
        try {
            // make the url thing with lat and lon
            String requestUrl = API_URL + "?locations=" + lat + "," + lon;
            URL url = new URL(requestUrl);

            // open the http connection
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(5000); // 5 seconds
            conn.setReadTimeout(5000);

            // check if it actually worked
            int status = conn.getResponseCode();
            if (status != 200) {
                System.err.println("Error: HTTP status " + status); // print if dead
                return null;
            }

            // read what comes back
            BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            String inputLine;
            StringBuilder content = new StringBuilder();
            while ((inputLine = in.readLine()) != null) {
                content.append(inputLine); // put all lines into one big string
            }

            // cleanup
            in.close();
            conn.disconnect();

            // parse the json
            JSONObject json = new JSONObject(content.toString());
            if (!json.getString("status").equals("OK")) {
                return null; // api said nope
            }
            if (!json.has("results") || json.getJSONArray("results").isEmpty()) {
                return null;
            }
            // actually grab the elevation value
            JSONObject result = json.getJSONArray("results").getJSONObject(0);

            if (result.isNull("elevation")) {
                return null;
            }

            return result.getDouble("elevation");

        } catch (Exception e) {
            // something broke (prob internet)
            System.err.println("Exception while fetching elevation: " + e.getMessage());
            return null;
        }
    }

}

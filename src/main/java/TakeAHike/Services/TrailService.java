package TakeAHike.Services;

import com.esri.arcgisruntime.geometry.Point;

/**
 * Provides utility methods for validating trail data and calculating trail durations.
 * <p>
 * Includes methods to convert duration to minutes and to check trail data for errors.
 */
public class TrailService {

    /**
     * turns duration into an integer that can be stored in the database
     * @param minutes to complete the trail
     * @param hours to complete the trail
     * @param days to complete the trail
     * @return Integer of the duration
     */
    public Integer getDuration(int minutes, int hours, int days) {
        int duration = 0;
        duration += minutes;
        duration += hours*60;
        duration += days*24*60;
        return duration;
    }
    /**
     * turns duration into an sTRING that can be stored in the database
     * @param minutes to complete the trail
     * @param hours to complete the trail
     * @param days to complete the trail
     * @return string of the duration
     */
    public String getDurationString(int minutes, int hours, int days) {
        String durationString = "";
        if (days >  0) {
            durationString += days + " days ";
        }
        if (hours > 0){
            durationString += hours + " hours ";
        }
        if (minutes > 0){
            durationString += minutes + " minutes ";
        }
        return durationString;
    }

    /**
     * returns an error message about what is wrong with the data input
     * @param name of the trail
     * @param description of the trail
     * @param difficulty of the trail
     * @param distance of the trail
     * @param minutes to complete trail
     * @param hours to complete trail
     * @param days days to complete trail
     * @param wgs84Point point of the start of the trail
     * @return an error message detailing what is wrong or null if nothing is wrong
     */
    public String errorMessage(boolean translated, String name, String description, String difficulty, Double distance, int minutes, int hours, int days, Point wgs84Point) {
        if (name != null && name.length() >= 4 && description != null && description.length() >= 10 && difficulty != null && distance > 0 && (minutes > 0 || days > 0 || hours > 0) && wgs84Point != null && ElevationFetcher.getElevation(wgs84Point.getY(), wgs84Point.getX()) != null) {
            return null;
        } else {
            String prompt = translated ? "Ko nga raraunga i whakauruhia e koe kaore i te tika: \n" : "The data you entered is not valid: \n";
            if (name == null || name.length() < 4) {
                prompt += translated ? "Whakauruhia koa he ingoa me te 5 neke atu nga tohu;\n" : "Please enter a name with at least 5 characters;\n";
            }
            if (description == null || description.length() < 10) {
                prompt += translated ? "Whakaurua koa he whakaahuatanga mo te 10 neke atu nga tohu; \n" : "Please enter a description of at least 10 characters; \n";
            }
            if (difficulty == null) {
                prompt += translated ? "Tena koa whiriwhiria he uaua;\n" : "Please choose a difficulty; \n";
            }
            if (distance <= 0) {
                prompt += translated ? "Me nui ake te tawhiti i te 0;\n" : "Distance must be greater than 0;\n";
            }
            if (minutes <= 0 && hours <= 0 && days <= 0) {
                prompt += translated ? "Me nui ake te wa i te 0;\n" : "Time must be greater than 0;\n";
            }
            if ((wgs84Point == null) || ElevationFetcher.getElevation(wgs84Point.getY(), wgs84Point.getX() ) == null) {
                prompt += translated ? "Tīpakohia he wāhi kei runga i te mapi;\n" : "Please select a location on the map;\n";
            }
            return prompt;
        }
    }
}

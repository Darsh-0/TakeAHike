package TakeAHike.Data;

import TakeAHike.Services.RegionFetcher;

/**
 * Represents a hiking trail with its key attributes such as name, description,
 * difficulty, distance, duration, location, elevation, and region.
 */
public class Trail {
    private String description;
    private String id;
    private String trailName;
    private String difficulty;
    private Integer duration;
    private String image;
    private String webpageUrl;
    private Double distance;
    private Double latitude;
    private Double longitude;
    private Double elevation;
    private String region;
    private String durationString;

    /**
     * Constructor method of the Trail object used when the database retrieves a trail
     * @param id unique id number of each trail.
     * @param trailName Name of the trail
     * @param description Short description of the trail
     * @param difficulty Difficulty the trail is rated
     * @param duration The duration the trail takes to complete
     * @param image the url of the image for the trail
     * @param url the url of the website for the trail
     * @param distance The distance of the trail in KILOMETERS.
     * @param x the latitude
     * @param y the longitude
     * @param elevation the elevation of the start of trail
     * @param region the region the trail is in
     */
    public Trail(String id, String trailName, String description, String difficulty, Integer duration, String image, String url, Double distance, Double x, Double y, Double elevation, String region, String durationString) {
        this.id = id;
        this.trailName = trailName;
        this.description = description;
        this.difficulty = difficulty;
        this.duration = duration;
        this.image = image;
        this.webpageUrl = url;
        this.distance = distance;
        this.latitude = x;
        this.longitude = y;
        this.elevation = elevation;
        if (region != null) {
            this.region = region;
        } else {
            this.region = RegionFetcher.getRegion(x, y);
        }
        if (durationString == null && duration != null) {
            this.durationString = "";
            int days = duration/ (24 * 60);
            int hours = (duration % (24 * 60)) / 60;
            int minutes = duration % 60;
            if (days > 0) {
                this.durationString += days + " days ";
            }
            if (hours > 0) {
                this.durationString += hours + " hours ";
            }
            if (minutes > 0) {
                this.durationString += minutes + " minutes ";
            }
        } else {
            this.durationString = durationString;
        }

    }

    public String getId() {
        return id;
    }
    public void setId(String id) {
        this.id = id;
    }
    public String getTrailName() {
        return trailName;
    }
    public String getDescription() {
        return description;
    }
    public String getDifficulty() {
        return difficulty;
    }
    public Integer getDuration() {
        return duration;
    }
    public String getDurationString() {
        return durationString;

    }

    // Getters
    public String getImage() {
        return image;
    }
    public String getWebpageUrl() {
        return webpageUrl;
    }
    public double getDistance() {
        return distance;
    }
    public double getLatitude() {
        return latitude;
    }
    public double getLongitude() {
        return longitude;
    }
    public Double getElevation() {
        return elevation;
    }
    public String getRegion() {
        return region;
    }

    // Setters
    public void setTrailName(String trailName) { this.trailName = trailName;}
    public void setDescription(String description) { this.description = description; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty;}
    public void setDuration(Integer duration) { this.duration = duration; }
    public void setImage(String image) { this.image = image; }
    public void setWebpageUrl(String webpageUrl) { this.webpageUrl = webpageUrl; }
    public void setDistance(Double distance) { this.distance = distance; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }
    public void setElevation(Double elevation) { this.elevation = elevation; }
    public void setRegion(String region) { this.region = region; }

    public void setDurationString(String duration) {
        this.durationString = duration;
    }



    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Trail)) return false;
        Trail t = (Trail) o;
        return id.equals(t.id) &&
                trailName.equals(t.trailName) &&
                description.equals(t.description) &&
                difficulty.equals(t.difficulty) &&
                Double.compare(latitude, t.latitude) == 0 &&
                Double.compare(longitude, t.longitude) == 0 &&
                region.equals(t.region) &&
                durationString.equals(t.durationString);
    }

}

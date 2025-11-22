package TakeAHike.Data;
import TakeAHike.Services.TranslatorText;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Model class of a review stored in the database
 */
public class Review {
    private Integer id;
    private final String trailId;
    private final String text;
    private String translation;
    private final String imageUrls;
    private final boolean cultural;
    private final int rating;
    private final Integer userId;

    /**
     * Initialises a review - this is used when retrieving a review from the database
     * @param id of the review
     * @param trailId references the trail the review belongs to
     * @param text the review itself
     * @param imageUrls a string of images
     * @param cultural boolean value of whether the review is culturally relevant or not
     * @param translation the translation of the review into Te Reo Maori
     */
    public Review(Integer id, String trailId, String text, String imageUrls, boolean cultural, String translation, int rating, Integer userId) {
        this.id = id;
        this.trailId = trailId;
        this.text = text;
        this.cultural = cultural;
        this.rating = rating;
        this.imageUrls = imageUrls;
        this.userId = userId;


        if (translation != null) {
            this.translation = translation;
        } else {
            try {
                TranslatorText translatorText = new TranslatorText();
                this.translation = translatorText.Post(text);
            } catch (IOException e) {
                this.translation = null;
            }
        }
    }

    // Getters
    public int getId() {
        return id;
    }
    public String getTrailId() {
        return trailId;
    }
    public String getText() {
        return text;
    }
    public String getTranslation() {
        return translation;
    }
    public String getImageUrls() {
        return imageUrls;
    }
    public int getRating() { return rating; }
    public boolean isCultural() {
        return cultural;
    }
    public Integer getUserId() {return userId;}

    // Setters
    public void setId(int id) {
        this.id = id;
    }

    /**
     * formats image string into a list of images
     * @return a list of image urls
     */
    public List<String> getImageUrlsList() {
        if (imageUrls != null && !imageUrls.isEmpty()) {
            return List.of((imageUrls.split(",")));
        }
        return new ArrayList<>();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Review other)) return false;
        return id.equals(other.getId()) &&
                trailId.equals(other.getTrailId()) &&
                text.equals(other.getText()) &&
                rating == other.getRating();
    }

}


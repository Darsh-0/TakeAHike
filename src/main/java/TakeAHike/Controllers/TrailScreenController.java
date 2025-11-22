package TakeAHike.Controllers;

import TakeAHike.AppManager;
import TakeAHike.Data.*;
import TakeAHike.Services.*;
import javafx.animation.ScaleTransition;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.stage.Popup;
import javafx.stage.Stage;

import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import static java.lang.String.format;
import javafx.util.Duration;
import org.controlsfx.control.CheckComboBox;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;

/**
 * Controller class for displaying a selected trail and its details.
 * This class manages the Trail Screen UI, including trail information, reviews, ratings,
 * elevation graph, wishlist functionality, and image uploads. It also handles user interactions
 * such as submitting and cancelling reviews, deleting trails, and editing trail details.
 */
public class TrailScreenController extends ScreenController {
    private static final Logger log = LoggerFactory.getLogger(TrailScreenController.class);
    public String trailId;
    public String prevScreen;
    public TrailDAO trailDAO = new TrailDAO(getAppManager().getDatabase());
    public ReviewDAO reviewDAO = new ReviewDAO(getAppManager().getDatabase());
    public WishlistDAO wishlistDAO = new WishlistDAO(getAppManager().getDatabase());
    private final UserDAO userDAO = new UserDAO(getAppManager().getDatabase());
    private final List<File> selectedFiles = new ArrayList<>();
//    private final Boolean translatedIntoMaori = getAppManager().getTranslatedIntoMaori();
    private int rating = 0;
    final int MAX_REVIEW_LENGTH = 500;
    private final DialogMaker dialogMaker = new DialogMaker(getAppManager());
    private boolean heartSelected;
    private final Image heartOutline = new Image(getClass().getResourceAsStream("/icons/heart.png"));
    private final Image heartFilled = new Image(getClass().getResourceAsStream("/icons/heart_fill.png"));


    @Override protected String getFxmlFile() {
        return "/fxml/TrailScreen2.fxml";
    }

    @Override protected String getTitle() {
        return "Trail Screen";
    }

    // FXML components
    @FXML private CheckComboBox<String> filterComboBox;
    @FXML private Button star1, star2, star3, star4, star5;
    @FXML private Button homeButton;
    @FXML private Label trailName;
    @FXML private Text trailLocation;
    @FXML private Label trailDistance;
    @FXML private Label trailDifficulty;
    @FXML private Label trailTime;
    @FXML private Label trailDescription;
    @FXML private ImageView trailImage;
    @FXML private Button deleteButton;
    @FXML private ListView<Review> reviewView;
    @FXML private Button reviewButton;
    @FXML private Button submitButton;
    @FXML private Button cancelButton;
    @FXML private Button imageButton;
    @FXML private ImageView image1;
    @FXML private ImageView image2;
    @FXML private ImageView image3;
    @FXML private AnchorPane pane;
    @FXML private TextArea reviewText;
    @FXML private CheckBox culturalCheck;
    @FXML private Label imageLabel;
    @FXML private Label culturalLabel;
    @FXML private LineChart elevationGraph;
    @FXML private Button editButton;
    @FXML private PieChart ratingChart;
    @FXML private TabPane chartTabPane;
    @FXML private Tab elevationTab;
    @FXML private Tab reviewsTab;
    @FXML private Tab avgratingTab;
    @FXML private Label averageRatingLabel;
    @FXML private Label noReviewsLabel;
    @FXML private ImageView mapIcon;
    @FXML private ImageView heartIcon;
    @FXML private Label charCountLabel;
    @FXML private Label userReviewsLabel;
    @FXML private NumberAxis elevationAxis;
    @FXML private CategoryAxis distanceAxis;
    @FXML private Label childLabel;
    @FXML private Button DOCButton;

    public TrailScreenController(AppManager appManager) {
        super(appManager);
    }

    /**
     * Initializes the trail screen, setting up UI components, event handlers, and
     * loading trail details, reviews, ratings, and elevation data.
     */
    @FXML
    public void initialize() {
        Trail trail = trailDAO.getTrail(getAppManager().getTableName(), trailId, getAppManager().getUser().getId(), true);
        setHeartIcon(wishlistDAO.containsTrail(getAppManager().getUser().getId(), trailId));
        setChildLabel(trail);
        pane.setVisible(false);
        pane.setBackground(new Background(new BackgroundFill(Color.WHITE, null, null)));

        chartTabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        if (prevScreen.equals("MainScreen") || prevScreen.equals("AddTrailScreen")) {
            homeButton.setOnAction(event -> getAppManager().getNavigator().launchMainScreen(getAppManager()));
        } else if (prevScreen.equals("MapScreen")) {
            homeButton.setOnAction(event -> getAppManager().getNavigator().launchMapScreen(getAppManager(), trailId));
        } else if (prevScreen.equals("WishlistScreen")) {
            homeButton.setOnAction(event -> getAppManager().getNavigator().launchWishlistScreen(getAppManager()));
        } else if (prevScreen.equals("SearchScreen")) {
            homeButton.setOnAction(event -> getAppManager().getNavigator().launchSearchScreen(getAppManager()));
        }

        cancelButton.setOnAction(event -> cancelReview());
        DOCButton.setOnAction(event -> DOCButtonClicked(trail));
        imageButton.setOnAction(event -> uploadImage());
        culturalCheck.setSelected(false);
        editButton.setOnAction(event -> {editButtonClicked();});
        mapIcon.setOnMouseClicked(event -> getAppManager().getNavigator().launchMapScreen(getAppManager(), trailId));

        addHoverEffect(mapIcon);
        addHoverEffect(heartIcon);

        if (trail.getImage() != null && !trail.getImage().isEmpty()) {
            trailImage.setImage(new Image(trail.getImage()));
        }

        heartIcon.setOnMouseClicked(event -> heartIconClicked());

        deleteButton.setOnAction(event -> {
            try {
                deleteTrail();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
        reviewButton.setOnAction(event -> {pane.setVisible(true); pane.toFront();
            imageButton.setDisable(false); culturalCheck.setSelected(false); });
        submitButton.setOnAction(event -> {
            try {
                submitReview();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });

        showReviews();
        updateAverageRating();
        populateRatingChart();

        reviewView.setSelectionModel(null);
        reviewView.setFocusTraversable(false);

        setChartTabPane();


        elevationGraph.setCreateSymbols(false);
        List<Double> hasElevationData = ElevationManager.getElevations("src/main/resources/Data/SHPfile/Files/DOC_Tracks_with_ObjectID.shp", Integer.parseInt(trailId));
        if (hasElevationData.isEmpty()) {
            chartTabPane.getTabs().remove(elevationTab);
        } else {
            GraphMaker.plotElevation(elevationGraph, Integer.parseInt(trailId), trail.getDistance());
        }


        setTrailDetails(trail);

        Button[] stars = {star1, star2, star3, star4, star5};
        for (int i = 0; i < stars.length; i++) {
            final int starIndex = i + 1;
            stars[i].setOnAction(e -> setRating(starIndex));
        }

        Boolean translatedIntoMaori = getAppManager().getTranslatedIntoMaori();
        if (translatedIntoMaori) {
            filterComboBox.getItems().addAll("Tikanga", "1 whetū", "2 whetū", "3 whetū", "4 whetū", "5 whetū");
        }else {
            filterComboBox.getItems().addAll("Cultural", "1 Star", "2 Stars", "3 Stars", "4 Stars", "5 Stars");
        }

        updateFilterComboBoxText();

        filterComboBox.getCheckModel().getCheckedItems().addListener((ListChangeListener<String>) change -> {
            updateFilterComboBoxText();
            updateFilteredReviews();
        });

        reviewText.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue.length() > MAX_REVIEW_LENGTH) {
                reviewText.setText(newValue.substring(0, MAX_REVIEW_LENGTH));
            }
            charCountLabel.setText(reviewText.getText().length() + " / " + MAX_REVIEW_LENGTH);
        });
        setTranslations(translatedIntoMaori);


        reviewText.setWrapText(true);
    }

    /**
     * Sets the trail details in the UI components, including name, description, difficulty,
     * distance, duration, location, and image.
     *
     * @param trail The Trail object containing all details for display.
     */
    private void setTrailDetails(Trail trail) {
        trailName.setText(trail.getTrailName());

        trailDescription.setText(trail.getDescription());
        String difficulty = trail.getDifficulty().replace("\"", "");
        trailDifficulty.setText(difficulty);

        Boolean translatedIntoMaori = getAppManager().getTranslatedIntoMaori();
        if (difficulty.contains(translatedIntoMaori ? TranslatorText.getTranslation("Easy") : "Easy") || difficulty.contains(translatedIntoMaori ? TranslatorText.getTranslation("Easiest") : "Easiest")) {
            trailDifficulty.setStyle("-fx-background-color: #DCFCE7; -fx-text-fill: #166534; -fx-background-radius: 30; -fx-label-padding: 5 10 5 10;");
        } else if (difficulty.contains(translatedIntoMaori ? TranslatorText.getTranslation("Intermediate") : "Intermediate")) {
            trailDifficulty.setStyle("-fx-background-color: #FEF3C7; -fx-text-fill: #854D0E; -fx-background-radius: 30; -fx-label-padding: 5 10 5 10;");
        } else {
            trailDifficulty.setStyle("-fx-background-color: #FEE2E2; -fx-text-fill: #9b2c2c; -fx-background-radius: 30; -fx-label-padding: 5 10 5 10"); // red background
        }

        trailTime.setText(trail.getDurationString());
        trailLocation.setText(trail.getRegion());
        if (trail.getImage() != null && !trail.getImage().equals("NULL")) {
            Image image = new Image(trail.getImage(), true);
            trailImage.setImage(image);
            trailImage.setPreserveRatio(false);
            trailImage.setSmooth(true);
        }
        trailDistance.setText(format("%.2f km", trail.getDistance()));
    }

    /**
     * Sets up the behavior of the chart tab pane to show or hide the "No Reviews" label
     * depending on the selected tab and whether reviews exist.
     */
    private void setChartTabPane() {
        chartTabPane.getSelectionModel().selectedItemProperty().addListener((obs, oldTab, newTab) -> {
            if (newTab.getText().equals("Average Rating") || newTab.getText().equals("Whakatauranga Tōharite")) {
                if (reviewDAO.getTrailReviews(trailId).isEmpty()) {
                    noReviewsLabel.setVisible(true);
                    noReviewsLabel.toFront();
                } else {
                    noReviewsLabel.setVisible(false);
                }
            } else {
                noReviewsLabel.setVisible(false);
            }
        });
    }

    /**
     * Handles clicks on the heart icon to add or remove the current trail from the user's wishlist.
     */
    private void heartIconClicked() {
        boolean currentlyInWishlist = wishlistDAO.containsTrail(getAppManager().getUser().getId(), trailId);
        if (!currentlyInWishlist) {
            wishlistDAO.addToWishlist(getAppManager().getUser().getId(), trailId);
            setHeartIcon(true);
            showWishlistPopup("Added to wishlist");
        } else {
            wishlistDAO.removeFromWishlist(getAppManager().getUser().getId(), trailId);
            setHeartIcon(false);
            showWishlistPopup("Removed from wishlist");
        }
    }

    private void setChildLabel(Trail trail) {
        boolean translatedIntoMaori = getAppManager().getTranslatedIntoMaori();
        childLabel.setWrapText(true);
        if (trail.getDistance() > 15 || trail.getDuration() > 3*60 || !(trail.getDifficulty().contains("Easiest")||trail.getDifficulty().contains("Easy")) || trail.getElevation() > 700) {
            childLabel.setText(translatedIntoMaori ? TranslatorText.getTranslation("This track is possibly not suitable for children under 12yrs, or even older children") : "This track is possibly not suitable for children under 12yrs, or even older children");
            childLabel.setStyle("-fx-background-color: #FEE2E2; -fx-text-fill: #9b2c2c; -fx-background-radius: 30; -fx-label-padding: 5 10 5 10");
        } else if (trail.getDistance() <2 && trail.getDuration() < 30 && trail.getDifficulty().contains("Easiest")  && trail.getElevation() < 150) {
            childLabel.setText(translatedIntoMaori ? TranslatorText.getTranslation("Trail is suitable for children of any age") : "This track is possibly not suitable for children of any age");
            childLabel.setStyle("-fx-background-color: #DCFCE7; -fx-text-fill: #166534; -fx-background-radius: 30; -fx-label-padding: 5 10 5 10;");
        } else if (trail.getDistance() < 5 && trail.getDuration() < 60 && trail.getDifficulty().contains("Easiest")  && trail.getElevation() < 300) {
            childLabel.setText(translatedIntoMaori ? TranslatorText.getTranslation("Trail is suitable for children older than 3yrs"): "Trail is suitable for children older than 3yrs");
            childLabel.setStyle("-fx-background-color: #DCFCE7; -fx-text-fill: #166534; -fx-background-radius: 30; -fx-label-padding: 5 10 5 10;");
        } else if (trail.getDistance() < 10 && trail.getDuration() < 120 && (trail.getDifficulty().contains("Easiest")|| trail.getDifficulty().contains("Easy"))  && trail.getElevation() < 500){
            childLabel.setText(translatedIntoMaori ? TranslatorText.getTranslation("Trail is suitable for children older than 6yrs") : "Trail is suitable for children older than 6yrs");
            childLabel.setStyle("-fx-background-color: #FEF3C7; -fx-text-fill: #854D0E; -fx-background-radius: 30; -fx-label-padding: 5 10 5 10;");
        } else if (trail.getDistance() < 15 && trail.getDuration() < 180 && (trail.getDifficulty().contains("Easiest")|| trail.getDifficulty().contains("Easy"))  && trail.getElevation() < 700) {
            childLabel.setText(translatedIntoMaori ? TranslatorText.getTranslation("Trail is suitable for children older than 9yrs") : "Trail is suitable for children older than 9yrs");
            childLabel.setStyle("-fx-background-color: #FEF3C7; -fx-text-fill: #854D0E; -fx-background-radius: 30; -fx-label-padding: 5 10 5 10;");
        }
        childLabel.setTooltip(new Tooltip(translatedIntoMaori ? TranslatorText.getTranslation("Have a look at the difficulty, duration, distance and description to see if it is suitable for you") : "Have a look at the difficulty, duration, distance and description to see if it is suitable for you"));
    }

    /**
     * Shows a temporary popup message near the bottom of the screen.
     *
     * @param message The message to display in the popup.
     */
    private void showWishlistPopup(String message) {
        Popup popup = new Popup();

        Label label = new Label(message);
        label.setStyle(
                "-fx-background-color: rgba(0, 0, 0, 0.85); " +
                        "-fx-text-fill: white; " +
                        "-fx-padding: 10px 20px; " +
                        "-fx-background-radius: 10px; " +
                        "-fx-font-size: 14px;"
        );
        label.setFont(Font.font("System", 14));
        label.setTextFill(Color.WHITE);

        popup.getContent().add(label);
        popup.setAutoFix(true);
        popup.setAutoHide(true);
        Stage stage = (Stage) pane.getScene().getWindow();
        double x = stage.getX() + stage.getWidth() / 2 - 100;
        double y = stage.getY() + stage.getHeight() - 100;
        popup.show(stage, x, y);
        javafx.animation.PauseTransition delay = new javafx.animation.PauseTransition(Duration.seconds(2));
        delay.setOnFinished(event -> popup.hide());
        delay.play();
    }

    /**
     * Adds a hover effect to the given ImageView icon with scale animation and cursor styling.
     *
     * @param icon The ImageView to add the hover effect to.
     */
    private void addHoverEffect(ImageView icon) {
        ScaleTransition scaleUp = new ScaleTransition(Duration.millis(150), icon);
        scaleUp.setToX(1.1);
        scaleUp.setToY(1.1);

        ScaleTransition scaleDown = new ScaleTransition(Duration.millis(150), icon);
        scaleDown.setToX(1.0);
        scaleDown.setToY(1.0);

        icon.setOnMouseEntered(event -> {
            icon.setStyle(
                    "-fx-background-color: linear-gradient(white, #f2f2f2); " +
                            "-fx-background-radius: 10; " +
                            "-fx-cursor: hand;"
            );
            scaleUp.playFromStart();
        });

        icon.setOnMouseExited(event -> {
            icon.setStyle(
                    "-fx-background-color: white; " +
                            "-fx-background-radius: 10; " +
                            "-fx-cursor: hand;"
            );
            scaleDown.playFromStart();
        });
    }

    /**
     * Updates the heart icon image based on whether the trail is in the user's wishlist.
     *
     * @param selected True if the trail is in the wishlist, false otherwise.
     */
    private void setHeartIcon(boolean selected) {
        heartSelected = selected;
        if (heartSelected) {
            heartIcon.setImage(heartFilled);
        } else {
            heartIcon.setImage(heartOutline);
        }
    }

    /**
     * Sets the displayed trail's ID and the previous screen to allow navigation.
     *
     * @param trailId    The ID of the trail to display.
     * @param prevScreen The name of the previous screen to navigate back to.
     */
    public void setTrailId(String trailId, String prevScreen) {
        this.trailId = trailId;
        this.prevScreen = prevScreen;
    }

    /**
     * Sets the current rating and updates the star buttons to reflect the selected number of stars.
     *
     * @param starsFilled Number of stars to fill (1 to 5).
     */
    private void setRating(int starsFilled) {
        rating = starsFilled;
        Button[] stars = {star1, star2, star3, star4, star5};
        for (int i = 0; i < stars.length; i++) {
            stars[i].setText(i < starsFilled ? "★" : "☆");
        }
    }

    /**
     * Calculates and displays the average rating for the trail in the UI label.
     * Updates the visibility of the rating chart and "No Reviews" label.
     */
    private void updateAverageRating() {
        List<Review> reviews = reviewDAO.getTrailReviews(trailId);
        Boolean translatedIntoMaori = getAppManager().getTranslatedIntoMaori();

        if (reviews.isEmpty()) {
            averageRatingLabel.setText("☆☆☆☆☆    0.00  (0)");
            noReviewsLabel.setText(translatedIntoMaori ? "Kāore he arotake" : "No Reviews");
            ratingChart.setVisible(false);
            return;
        } else {
            noReviewsLabel.setVisible(false);
            ratingChart.setVisible(true);
        }

        double sum = 0;
        for (Review review : reviews) {
            sum += review.getRating();
        }
        double average = sum / reviews.size();

        StringBuilder stars = new StringBuilder();
        int fullStars = (int) Math.round(average);
        for (int i = 0; i < 5; i++) {
            stars.append(i < fullStars ? "★" : "☆");
        }

        int numReviews = reviews.size();
        String text = String.format("%s    %.2f  (%d)", stars, average, numReviews);
        averageRatingLabel.setText(text);
    }

    /**
     * Populates the rating PieChart with the distribution of ratings for the current trail.
     */
    private void populateRatingChart() {
        List<Review> reviews = reviewDAO.getTrailReviews(trailId);

        int[] starCounts = new int[5];
        for (Review review : reviews) {
            int rating = review.getRating();
            if (rating >= 1 && rating <= 5) {
                starCounts[rating - 1]++;
            }
        }

        Boolean translatedIntoMaori = getAppManager().getTranslatedIntoMaori();
        ObservableList<PieChart.Data> ratingData = FXCollections.observableArrayList(
                new PieChart.Data(translatedIntoMaori ? "1 whetū" : "1 Star" , starCounts[0]),
                new PieChart.Data(translatedIntoMaori ?"2 whetū" : "2 Stars", starCounts[1]),
                new PieChart.Data(translatedIntoMaori ?"3 whetū" : "3 Stars", starCounts[2]),
                new PieChart.Data(translatedIntoMaori ?"4 whetū" : "4 Stars", starCounts[3]),
                new PieChart.Data(translatedIntoMaori ?"5 whetū" : "5 Stars", starCounts[4])
        );

        ratingChart.setData(ratingData);
        ratingChart.setTitle(translatedIntoMaori ? TranslatorText.getTranslation("Review Rating Distribution") : "Review Rating Distribution");
    }

    /**
     * Updates the title of the filter combo box based on the selected filters.
     */
    private void updateFilterComboBoxText() {
        ObservableList<String> checked = filterComboBox.getCheckModel().getCheckedItems();
        Boolean translatedIntoMaori = getAppManager().getTranslatedIntoMaori();
        if (checked.isEmpty()) {
            filterComboBox.setTitle(translatedIntoMaori ? "Katoa" : "All");
        } else {
            String joined = String.join(", ", checked);
            filterComboBox.setTitle(joined);
        }
    }

    /**
     * Updates the review list view based on the selected filters in the filter combo box.
     */
    private void updateFilteredReviews() {
        List<String> selectedFilters = new ArrayList<>(filterComboBox.getCheckModel().getCheckedItems());
        if (selectedFilters.isEmpty()) {
            reviewView.setItems(FXCollections.observableArrayList(reviewDAO.getTrailReviews(trailId)));
        } else {
            reviewView.setItems(FXCollections.observableArrayList(reviewDAO.getFilteredTrailReviews(trailId, selectedFilters)));
        }
    }

    /**
     * This method calls the deleteTrail method from TrailDAO to remove a trail from the database.
     */
    public void deleteTrail() throws Exception {
        Boolean translatedIntoMaori = getAppManager().getTranslatedIntoMaori();
        if (dialogMaker.confirmEvent(translatedIntoMaori
                ? "E tino hiahia ana koe ki te muku i tenei huarahi?"
                : "Are you sure you want to delete this trail?")) {

            if (getAppManager().getUser().getParentalPassword()) {
                boolean cancelled = false;
                while (!cancelled) {
                    Optional<String> result = dialogMaker.showPasswordDialog();

                    if (result.isEmpty()) {
                        cancelled = true;
                    } else {
                        String enteredPassword = result.get();
                        String salt = getAppManager().getUser().getSalt();
                        String actualPassword = getAppManager().getUser().getPassword();

                        if (PasswordHasher.verifyPassword(enteredPassword, salt, actualPassword)) {
                            trailDAO.markTrailAsDeleted(getAppManager().getUser().getId(), Integer.parseInt(trailId));
                            dialogMaker.informationEvent(translatedIntoMaori ? " Kua Mukua te Ara !" : "Trail Deleted!", null);
                            switch (prevScreen) {
                                case "MapScreen" -> getAppManager().getNavigator().launchMapScreen(getAppManager(), trailId);
                                case "WishlistScreen" -> getAppManager().getNavigator().launchWishlistScreen(getAppManager());
                                case "SearchScreen" -> getAppManager().getNavigator().launchSearchScreen(getAppManager());
                                case "AddTrailScreen" -> getAppManager().getNavigator().launchAddTrailScreen(getAppManager(), null);
                                default -> getAppManager().getNavigator().launchMainScreen(getAppManager());
                            }
                            break;
                        } else {
                            dialogMaker.informationEvent(
                                    translatedIntoMaori
                                            ? "Kupuhipa hē! Tēnā, whakauru anō i tō kupuhipa kia haere tonu ai."
                                            : "Wrong password! Please re-enter your password to continue.",
                                    null
                            );
                        }
                    }
                }
            } else {
                trailDAO.markTrailAsDeleted(getAppManager().getUser().getId(), Integer.parseInt(trailId));
                dialogMaker.informationEvent(translatedIntoMaori ? " Kua Mukua te Ara !" : "Trail Deleted!", null);
                switch (prevScreen) {
                    case "MapScreen" -> getAppManager().getNavigator().launchMapScreen(getAppManager(), trailId);
                    case "WishlistScreen" -> getAppManager().getNavigator().launchWishlistScreen(getAppManager());
                    case "SearchScreen" -> getAppManager().getNavigator().launchSearchScreen(getAppManager());
                    case "AddTrailScreen" -> getAppManager().getNavigator().launchAddTrailScreen(getAppManager(), null);
                    default -> getAppManager().getNavigator().launchMainScreen(getAppManager());
                }
            }
        }
    }


    /**
     * This method allows the user to upload an image to include in their review.
     */
    private void uploadImage() {
        FileChooser fileChooser = new FileChooser();
        Boolean translatedIntoMaori = getAppManager().getTranslatedIntoMaori();
        fileChooser.setTitle(translatedIntoMaori ? "Kōwhiri Kōnae Atahanga" : "Choose Image File");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif"));
        Stage stage = (Stage) imageButton.getScene().getWindow();

        File file = fileChooser.showOpenDialog(stage);
        if (file != null) {
            selectedFiles.add(file);
            image1.setImage(new Image(selectedFiles.get(0).toURI().toString()));
            if ((selectedFiles).size() >= 2) {
                image2.setImage(new Image(selectedFiles.get(1).toURI().toString()));
            }
            if ((selectedFiles).size() == 3) {
                image3.setImage(new Image(selectedFiles.get(2).toURI().toString()));
                imageButton.setDisable(true);
            }
        }
    }

    /**
     * Submits a review for the currently displayed trail after user confirmation.
     * This method validates that a rating and review text are provided, copies selected images
     * to the application's image folder, and updates the review list, average rating, and charts.
     *
     * @throws IOException If an error occurs when handling image files or translating review text.
     */
    private void submitReview() throws IOException {
        Boolean translatedIntoMaori = getAppManager().getTranslatedIntoMaori();
        if (rating == 0) {
            dialogMaker.informationEvent(
                    translatedIntoMaori
                            ? "Tīpakohia koa he whakatauranga i mua i te tuku arotake"
                            : "Please select a rating",
                    null
            );
            return;
        }

        if (reviewText.getText().isEmpty()) {
            dialogMaker.informationEvent(
                    translatedIntoMaori
                            ? "Whakaurua koa tō arotake"
                            : "Please enter your review",
                    null
            );
            return;
        }

        if (dialogMaker.confirmEvent(
                translatedIntoMaori
                        ? "Kei te tino hiahia koe ki te tuku i tēnei arotake?"
                        : "Are you sure you want to submit this review?"
        )) {
            List<String> images = new ArrayList<>();
            try {
                File imageDir = new File("images");
                if (!imageDir.exists()) {
                    imageDir.mkdirs();
                }
                for (File file : selectedFiles) {
                    File destFile = new File(imageDir, file.getName());
                    Files.copy(file.toPath(), destFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
                    images.add(destFile.toURI().toString());
                }
            } catch (Exception e) {
                e.printStackTrace();
            }

            Review review = new Review(null, trailId, reviewText.getText(),
                    String.join(",", images), culturalCheck.isSelected(), null, rating, getAppManager().getUser().getId());

            reviewDAO.addReview(review);
            pane.setVisible(false);

            showReviews();
            updateAverageRating();
            populateRatingChart();
            selectedFiles.clear();
            image1.setImage(null);
            image2.setImage(null);
            image3.setImage(null);
            reviewText.clear();
            setRating(0);
        }
    }

    /**
     * Cancels the current review entry and clears the form.
     * <p>
     * Prompts the user for confirmation before discarding any input.
     */
    private void cancelReview() {
        Boolean translatedIntoMaori = getAppManager().getTranslatedIntoMaori();
        if (dialogMaker.confirmEvent(translatedIntoMaori ? "Kei te tino hiahia koe ki te whakakore i tenei arotake" : "Are you sure you want to discard this review")) {
            pane.setVisible(false);
            selectedFiles.clear();
            image1.setImage(null);
            image2.setImage(null);
            image3.setImage(null);
            reviewText.clear();
            setRating(0);
        }
    }

    /**
     * This method is called to display all the reviews for the trail currently being viewed.
     */
    private void showReviews() {
        ObservableList<Review> observableList = FXCollections.observableArrayList(reviewDAO.getTrailReviews(trailId));
        reviewView.setItems(observableList);

        reviewView.setCellFactory(listView -> new ListCell<Review>() {
            private final VBox container = new VBox(5);
            private final Label textLabel = new Label();
            private final Label culturalLabel = new Label();
            private final HBox imageBox = new HBox(5);
            private final Button deleteButton = new Button(getAppManager().getTranslatedIntoMaori()? TranslatorText.getTranslation("Delete Review") : "Delete Review");
            {
                container.getChildren().addAll(textLabel, imageBox, culturalLabel, deleteButton);

                // Wrap text and bind width to ListView
                textLabel.setWrapText(true);
                textLabel.maxWidthProperty().bind(reviewView.widthProperty().subtract(30)); // subtract padding
                culturalLabel.setWrapText(true);
                culturalLabel.maxWidthProperty().bind(reviewView.widthProperty().subtract(30));
            }

            @Override
            protected void updateItem(Review review, boolean empty) {
                super.updateItem(review, empty);
                if (empty || review == null) {
                    setGraphic(null);
                } else {
                    if(getAppManager().getTranslatedIntoMaori()){
                        textLabel.setText(review.getTranslation());
                    } else {
                        textLabel.setText(review.getText());
                    }


                    String username = userDAO.getUsernameById(review.getUserId());
                    Label usernameLabel = new Label("👤 " + username);
                    usernameLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #333;");
                    usernameLabel.setWrapText(true);
                    usernameLabel.maxWidthProperty().bind(reviewView.widthProperty().subtract(30));

                    StringBuilder stars = new StringBuilder();
                    for (int i = 0; i < 5; i++) {
                        stars.append(i < review.getRating() ? "★" : "☆");
                    }
                    Label ratingLabel = new Label(stars.toString());
                    ratingLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: gold;");

                    if (review.isCultural()) {
                        Boolean translatedIntoMaori = getAppManager().getTranslatedIntoMaori();
                        culturalLabel.setText("🌿 " + (translatedIntoMaori ? "Tikanga ahurea " : "Culturally Relevant"));
                        culturalLabel.setStyle("-fx-text-fill: green; -fx-font-weight: bold;");
                    } else {
                        culturalLabel.setText("");
                    }

                    imageBox.getChildren().clear();
                    for (String url : review.getImageUrlsList()) {
                        ImageView imgView = new ImageView(new Image(url));
                        imgView.setFitWidth(80);
                        imgView.setFitHeight(80);
                        imgView.setPreserveRatio(true);
                        imageBox.getChildren().add(imgView);
                    }

                    User currentUser = getAppManager().getUser();
                    if (currentUser != null && currentUser.getId().equals(review.getUserId())) {
                        deleteButton.setVisible(true);
                        deleteButton.setOnAction(event -> {
                            Boolean translatedIntoMaori = getAppManager().getTranslatedIntoMaori();
                            if (dialogMaker.confirmEvent(translatedIntoMaori ? "Kei te tino hiahia koe ki te whakakore i tenei arotake" :"Are you sure you want to delete this review?")) {
                                reviewDAO.deleteReview(review);
                                getListView().getItems().remove(review);
                                updateAverageRating();
                                populateRatingChart();
                            }
                        });
                    } else {
                        deleteButton.setVisible(false);
                    }

                    container.getChildren().setAll(usernameLabel, textLabel, ratingLabel, imageBox, culturalLabel);
                    if (deleteButton.isVisible()) container.getChildren().add(deleteButton);

                    setGraphic(container);
                }
            }
        });
    }
    public void DOCButtonClicked(Trail trail) {
        // Wrap the desktop call in SwingUtilities to ensure it's on the right thread
        SwingUtilities.invokeLater(() -> {
            try {
                String url = trail.getWebpageUrl();
                if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                    Desktop.getDesktop().browse(new URI(url));
                } else {
                    System.err.println("Desktop browse not supported on this system.");
                }
            } catch (IOException | URISyntaxException e) {
                e.printStackTrace();
            }
        });
    }

    /**
     * This method sets the translations of all the visible text
     * @param translatedIntoMaori Boolean indicating whether the text must be translated into Te Reo Maori or not.
     */
    private void setTranslations(Boolean translatedIntoMaori) {
        reviewButton.setText(translatedIntoMaori ? TranslatorText.getTranslation("Leave a Review") : "Leave a Review");
        deleteButton.setText(translatedIntoMaori ? TranslatorText.getTranslation("Delete Trail") : "Delete Trail");
        imageButton.setText(translatedIntoMaori ? "Tuku whakaahua" : "Upload images");
        submitButton.setText(translatedIntoMaori ? TranslatorText.getTranslation("Submit") : "Submit");
        cancelButton.setText(translatedIntoMaori ? TranslatorText.getTranslation("Cancel") : "Cancel");
        imageLabel.setText(translatedIntoMaori ? "taapiri kia 3 nga whakaahua" : "add up to 3 images");
        culturalLabel.setText(translatedIntoMaori ? "Kei roto i to arotake etahi korero e pa ana ki te ahurea?" : "Does your review include any culturally relevant information? ");
        reviewText.setPromptText(translatedIntoMaori ? "Tuhia he arotake" : "Write a review");
        reviewsTab.setText(translatedIntoMaori ? TranslatorText.getTranslation("Reviews") : "Reviews");
        elevationTab.setText(translatedIntoMaori ? TranslatorText.getTranslation("Elevation") : "Elevation");
        avgratingTab.setText(translatedIntoMaori ? TranslatorText.getTranslation("Average rating") : "Average rating");
        userReviewsLabel.setText(translatedIntoMaori ? TranslatorText.getTranslation("User reviews") : "User reviews");
        editButton.setText(translatedIntoMaori ? TranslatorText.getTranslation("Edit trail") : "Edit trail");
        distanceAxis.setLabel(translatedIntoMaori ? TranslatorText.getTranslation("Distance") : "Distance");
        elevationAxis.setLabel(translatedIntoMaori ? TranslatorText.getTranslation("Elevation") : "Elevation");
        elevationGraph.setTitle(translatedIntoMaori ? TranslatorText.getTranslation("Elevation Gain") : "Elevation Gain");
    }

    /**
     * Launches the Add Trail screen to edit the currently displayed trail.
     */
    private void editButtonClicked(){
        getAppManager().getNavigator().launchAddTrailScreen(getAppManager(), trailDAO.getTrail(getAppManager().getTableName(), trailId,  getAppManager().getUser().getId(), true));
    }



}

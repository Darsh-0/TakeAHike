package TakeAHike.Controllers;

import TakeAHike.AppManager;
import TakeAHike.Data.*;
import TakeAHike.Services.DialogMaker;
import TakeAHike.Services.TranslatorText;
import javafx.animation.ScaleTransition;
import javafx.event.Event;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.util.Duration;

import java.util.List;

/**
 * This class displays the trails the user has added to their wishlist.
 */
public class WishlistController extends ScreenController {
    public WishlistController(AppManager appManager) {
        super(appManager);
    }

    @Override
    protected String getFxmlFile() { return "/fxml/WishlistScreen.fxml"; }

    @Override
    protected String getTitle() { return "Wishlist"; }

    @FXML private Button homeButton;
    @FXML private ListView<Trail> wishlistView;
    @FXML private Button trailButton;
    @FXML private Button mapButton;
    @FXML private Label trailName;
    @FXML private Label trailDescription;
    @FXML private Label emptyLabel;
    @FXML private Label titleLabel;
    @FXML private ImageView logo;

    private final Boolean translatedIntoMaori = getAppManager().getTranslatedIntoMaori();
    private Trail currentTrail;
    private final DialogMaker dialogMaker = new DialogMaker(getAppManager());


    /**
     * In this function, the trails in the user's wishlist are loaded into the List view and the trail details are displayed.
     */
    @FXML
    public void initialize() {
        homeButton.setOnAction(event -> getAppManager().getNavigator().launchMainScreen(getAppManager()));
        logo.setOnMouseClicked(event -> getAppManager().getNavigator().launchMainScreen(getAppManager()));

        ScaleTransition scaleUp = new ScaleTransition(Duration.millis(150), logo);
        scaleUp.setToX(1.1);
        scaleUp.setToY(1.1);

        ScaleTransition scaleDown = new ScaleTransition(Duration.millis(150), logo);
        scaleDown.setToX(1.0);
        scaleDown.setToY(1.0);

        logo.setOnMouseEntered(event -> {
            logo.setStyle(
                    "-fx-background-color: linear-gradient(white, #f2f2f2); " +  // Slightly darker gradient
                            "-fx-background-radius: 10; " +
                            "-fx-cursor: hand;"
            );
            scaleUp.playFromStart();
        });

        logo.setOnMouseExited(event -> {
            logo.setStyle(
                    "-fx-background-color: white; " +
                            "-fx-background-radius: 10; " +
                            "-fx-cursor: hand;"
            );
            scaleDown.playFromStart();
        });

        setTranslations(getAppManager().getTranslatedIntoMaori());

        wishlistView.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Trail trail, boolean empty) {
                super.updateItem(trail, empty);

                if (empty || trail == null) {
                    setGraphic(null);
                    setOnMouseClicked(null);
                } else {
                    GridPane grid = new GridPane();
                    grid.setHgap(10);
                    grid.setVgap(5);

                    // Image
                    ImageView imageView = new ImageView();
                    if (trail.getImage() != null) {
                        imageView.setImage(new Image(trail.getImage(), 160, 120, true, true));
                    }
                    grid.add(imageView, 0, 0, 1, 3);

                    // Trail name
                    Label name = new Label(trail.getTrailName());
                    name.setStyle("-fx-font-weight: bold; -fx-font-size: 14;");
                    grid.add(name, 1, 0);

                    // Trail details
                    setTrailDetails(trail, grid);

                    // Remove button
                    removeButtonInitialize(trail, grid);

                    setGraphic(grid);
                    setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
                    setMaxWidth(Double.MAX_VALUE);

                    setGraphic(grid);

                    setOnMouseClicked(event -> {
                        currentTrail = trail;
                        trailName.setText(trail.getTrailName());
                        trailDescription.setText(trail.getDescription());
                        mapButton.setOnAction(e -> getAppManager().getNavigator().launchMapScreen(getAppManager(), trail.getId()));
                        trailButton.setOnAction(e -> getAppManager().getNavigator().launchTrailScreen(getAppManager(), trail.getId(), "WishlistScreen"));
                        trailButton.setVisible(true);
                        mapButton.setVisible(true);
                    });
                }
            }
        });

        WishlistDAO wishlistDAO = new WishlistDAO(getAppManager().getDatabase());

        List<Trail> trails = wishlistDAO.getTrails(getAppManager().getTableName(), getAppManager().getUser().getId());
        if (trails.isEmpty()) {
            emptyLabel.setVisible(true);
        } else {
            for (Trail trail : trails) {
                wishlistView.getItems().add(trail);
            }
        }
    }

    /**
     * This method sets the color of the difficulty of the trail, as well as its other details.
     * @param trail The trail being displayed in the List View.
     * @param grid The gridpane the Trail is added to
     */
    private void setTrailDetails(Trail trail, GridPane grid) {
        String difficulty = trail.getDifficulty();
        Label trailDifficulty = new Label(difficulty);
        if (difficulty.contains(translatedIntoMaori ? TranslatorText.getTranslation("Easy") : "Easy") || difficulty.contains(translatedIntoMaori ? TranslatorText.getTranslation("Easiest") : "Easiest")) {
            trailDifficulty.setStyle("-fx-background-color: #DCFCE7; -fx-text-fill: #166534; -fx-background-radius: 30; -fx-label-padding: 5 10 5 10;");
        } else if (difficulty.contains(translatedIntoMaori ? TranslatorText.getTranslation("Intermediate") : "Intermediate")) {
            trailDifficulty.setStyle("-fx-background-color: #FEF3C7; -fx-text-fill: #854D0E; -fx-background-radius: 30; -fx-label-padding: 5 10 5 10;");
        } else {
            trailDifficulty.setStyle("-fx-background-color: #FEE2E2; -fx-text-fill: #9b2c2c; -fx-background-radius: 30; -fx-label-padding: 5 10 5 10"); // red background
        }
        grid.add(trailDifficulty, 1, 1);

        Label details = new Label(trail.getDifficulty() + " • " + trail.getDuration() + " • " + String.format("%.1f km", trail.getDistance()));
        grid.add(details, 1, 2);
    }

    /**
     * This method initializes the remove button for each trail in the wishlist.
     * @param trail The trail displayed in the wishlist
     * @param grid The GridPane where the trail is displayed
     */
    private void removeButtonInitialize(Trail trail, GridPane grid){
        // Remove button
        Button removeBtn = new Button(translatedIntoMaori ? TranslatorText.getTranslation("Remove") : "Remove");
        WishlistDAO wishlistDAO = new WishlistDAO(getAppManager().getDatabase());
        removeBtn.setOnAction(event -> {
            if (dialogMaker.confirmEvent(translatedIntoMaori ? "Kei te tino hiahia koe ki te tango i tenei huarahi mai i to rarangi hiahia?" : "Are you sure you want to remove this trail from your wishlist?")) {
                if (currentTrail == trail) {
                    trailName.setText(translatedIntoMaori? "Kaore he huarahi i tohua" : "No Trail Selected");
                    trailDescription.setText(translatedIntoMaori ? "Tīpakohia he huarahi kia kite i tana whakaahuatanga" : "Select a trail to see its description");
                }
                wishlistView.getItems().remove(trail);
                //remove from database
                wishlistDAO.removeFromWishlist(getAppManager().getUser().getId(), trail.getId());
                emptyLabel.setVisible(wishlistView.getItems().isEmpty());
            }


        });
        removeBtn.setOnMouseClicked(Event::consume);

        grid.add(removeBtn, 2, 2);
        GridPane.setHalignment(removeBtn, javafx.geometry.HPos.RIGHT);
        GridPane.setValignment(removeBtn, javafx.geometry.VPos.CENTER);
    }

    /**
     * This method sets the translations of all the visible text
     * @param translated Boolean indicating whether the text must be translated into Te Reo Maori or not.
     */
    public void setTranslations(Boolean translated) {
        titleLabel.setText(translated ? "Rarangi Hiahia" : "Wishlist");
        trailName.setText(translated ? "Kaore he huarahi i tohua" : "No Trail Selected");
        trailDescription.setText(translated ? "Tīpakohia he huarahi kia kite i tana whakaahuatanga" : "Select a trail to see its description");
        emptyLabel.setText(translated ? "Kei te putua to Rarangi Hiahia! Ngana ki te taapiri i etahi ara" : "Your Wishlist is empty! Try adding some trails");
        trailButton.setText(translated ? TranslatorText.getTranslation("Details") : "View Details");
        mapButton.setText(translated ? TranslatorText.getTranslation("View on Map") : "View on Map");
    }

}

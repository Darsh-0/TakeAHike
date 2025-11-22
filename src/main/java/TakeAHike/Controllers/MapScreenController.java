package TakeAHike.Controllers;

import TakeAHike.AppManager;
import TakeAHike.Services.MapManager;
import TakeAHike.Data.Trail;
import TakeAHike.Services.TranslatorText;
import javafx.animation.*;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.geometry.Point2D;
import javafx.scene.layout.Pane;
import javafx.util.Duration;
import javafx.scene.image.ImageView;
import javafx.animation.PauseTransition;

/**
 * This class handles the display of the MapView
 */
public class MapScreenController extends ScreenController {
    private Timeline rollingTimeline;
    String trailId;

    @FXML private Button homeButton;
    @FXML private Button trailButton;
    @FXML private Label trailName;
    @FXML private Label trailDescription;
    @FXML private AnchorPane mapContainer;
    @FXML private ImageView logo;
    @FXML private Pane pane;
    @FXML private Label easyLabel;
    @FXML private Label intermediateLabel;
    @FXML private Label hardLabel;
    @FXML private Label selectedLabel;

    public MapScreenController(AppManager appManager) {
        super(appManager);
    }

    @Override protected String getFxmlFile() {
        return "/fxml/MapScreen.fxml";
    }

    @Override protected String getTitle() {
        return "Map Screen";
    }

    /**
     * In this method, the map is initialized
     */
    @FXML
    public void initialize() {
        homeButton.setOnAction(event -> getAppManager().getNavigator().launchMainScreen(getAppManager()));

        // Initialize and attach map
        MapManager mapManager = new MapManager(getAppManager());
        mapManager.attachToContainer(mapContainer);
        mapManager.getMapView().setOnMouseClicked(event -> {
            Point2D clickPoint = new Point2D(event.getX(), event.getY());

            mapManager.getTrailAtPoint(clickPoint, clickedTrail -> {
                if (clickedTrail != null) {
                    // Call the updateTrailText method instead of setting labels directly
                    updateTrailText(clickedTrail);
                }
            });
        });

        if (trailId != null) {
            Trail trail = mapManager.zoomOnTrail(trailId);
            updateTrailText(trail);
        }
        PauseTransition resizePause = new PauseTransition(Duration.millis(300));
        resizePause.setOnFinished(e -> startRolling());
        pane.widthProperty().addListener((obs, oldVal, newVal) -> {
            resizePause.playFromStart();
        });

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

    }

    /**
     * This method will update the display to show the details of the trail selected.
     * @param trail
     */
    private void updateTrailText(Trail trail) {
        if (!trailButton.isVisible()) {
            trailButton.setVisible(true);
        }
        trailName.setText(trail.getTrailName());
        trailDescription.setText(trail.getDescription());
        trailButton.setOnAction(event -> getAppManager().getNavigator().launchTrailScreen(getAppManager(), trail.getId(), "MapScreen"));


    }

    /**
     * This method starts the logo animation.
     */
    private void startRolling() {
        if (rollingTimeline != null) {
            rollingTimeline.stop();
        }

        final double step = 2;
        final double rotationStep = 5;
        final double frameDuration = 20;

        final int[] direction = {1}; // 1 = right, -1 = left

        rollingTimeline = new Timeline(new KeyFrame(Duration.millis(frameDuration), event -> {
            double paneWidth = pane.getWidth();
            double imageWidth = logo.getFitWidth();

            double newX = logo.getTranslateX() + step * direction[0];

            if (newX + imageWidth >= paneWidth) {
                newX = paneWidth - imageWidth;
                direction[0] = -1;
            } else if (newX <= 0) {
                newX = 0;
                direction[0] = 1;
            }

            logo.setTranslateX(newX);
            logo.setRotate(logo.getRotate() + rotationStep * direction[0]);
        }));

        rollingTimeline.setCycleCount(Animation.INDEFINITE);
        rollingTimeline.play();
    }


    public void setTrailId(String trailId) {
        this.trailId = trailId;
    }

    /**
     * This method sets the translations of all the visible text
     * @param translated Boolean indicating whether the text must be translated into Te Reo Maori or not.
     */
    private void setTranslations(Boolean translated){
        trailName.setText(translated ? "Kaore he huarahi i tohua" : "No Trail Selected");
        trailDescription.setText(translated ? "Tīpakohia he tohu i runga i te mapi kia kite i tona huarahi" : "Select a point on the map to see its trail");
        trailButton.setText(translated ? "Tirohia nga taipitopito" : "View Details");
        easyLabel.setText(translated ? TranslatorText.getTranslation("Easy") : "Easy");
        intermediateLabel.setText(translated ? TranslatorText.getTranslation("Intermediate") : "Intermediate");
        hardLabel.setText(translated ? TranslatorText.getTranslation("Advanced") : "Advanced");
        selectedLabel.setText(translated ? TranslatorText.getTranslation("Selected") : "Selected");
    }



}

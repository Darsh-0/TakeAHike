package TakeAHike.Controllers;
import TakeAHike.AppManager;
import TakeAHike.Data.*;
import TakeAHike.Services.*;
import com.esri.arcgisruntime.geometry.Point;
import com.esri.arcgisruntime.geometry.SpatialReferences;
import com.esri.arcgisruntime.loadable.LoadStatus;
import com.esri.arcgisruntime.mapping.ArcGISMap;
import com.esri.arcgisruntime.mapping.Viewpoint;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Optional;

import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.scene.layout.AnchorPane;
import javafx.geometry.Point2D;
import javafx.scene.control.Button;

import static java.lang.String.format;

/**
 * This class provides the user with an interface where they can add a trail to the database.
 */
public class AddTrailScreenController extends ScreenController {
    private File selectedFile;
    private String imageUrl = null;
    private final TrailDAO trailDAO = new TrailDAO(getAppManager().getDatabase());
    private Point wgs84Point;
    private final TrailService trailService= new TrailService();
    MapManager mapManager = new MapManager(getAppManager());

    private Trail trail;
    private final DialogMaker dialogMaker = new DialogMaker(getAppManager());

    public AddTrailScreenController(AppManager appManager) {
        super(appManager);

    }
    @Override protected String getFxmlFile() {
        return "/fxml/AddTrailScreen2.fxml";
    }

    @Override protected String getTitle() {
        return "Add Trail Screen";
    }

    @FXML public TextField nameField;
    @FXML public TextArea descriptionField;
    @FXML public ComboBox<String> difficultyBox;
    @FXML public Spinner<Integer> minutesSpinner;
    @FXML public Spinner<Integer> daysSpinner;
    @FXML public Spinner<Integer> hoursSpinner;
    @FXML public Spinner<Double> distanceSpinner;
    @FXML public Button submitButton;
    @FXML public Button uploadButton;
    @FXML public ImageView trailImage;
    @FXML public Button cancelButton;
    @FXML public AnchorPane mapAnchorPane;
    @FXML public Label nameLabel;
    @FXML public Label descriptionLabel;
    @FXML public Label difficultyLabel;
    @FXML public Label imageLabel;
    @FXML public Label durationLabel;
    @FXML public Label minutesLabel;
    @FXML public Label hoursLabel;
    @FXML public Label daysLabel;
    @FXML public Label distanceLabel;
    @FXML public Label locationLabel;
    @FXML public Label latitudeTextLabel;
    @FXML public Label longitudeTextLabel;
    @FXML public Label titleLabel;

    public void setTrail(Trail trail) {
        this.trail = trail;
    }

    /**
     * This method sets the fxml components
     */
    @FXML
    public void initialize() {
        setTranslations(getAppManager().getTranslatedIntoMaori());
        minutesSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 60, 0, 1));
        hoursSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 24, 0, 1));
        daysSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 300, 0, 1));
        distanceSpinner.setValueFactory(new SpinnerValueFactory.DoubleSpinnerValueFactory(0, 500, 0, 1));
        submitButton.setOnAction(event -> {
            try {
                submitTrail();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
        uploadButton.setOnAction(event -> uploadImage());
        cancelButton.setOnAction(event -> {
            if(confirmEvent(getAppManager().getTranslatedIntoMaori() ? "Kei te tino hiahia koe ki te whakakore?" : "Are you sure you want to cancel?")){
            getAppManager().getNavigator().launchMainScreen(getAppManager());
            }
        });
        mapManager.attachToContainer(mapAnchorPane);
        mapManager.getMapView().setOnMouseClicked(event -> handleMapClick(mapManager, event));

        if (trail != null) {
            //editing
            nameField.setText(trail.getTrailName());
            descriptionField.setText(trail.getDescription());
            difficultyBox.setValue(trail.getDifficulty());
            distanceSpinner.getValueFactory().setValue(trail.getDistance());

            //map
            Point nzCenter = new Point(trail.getLongitude(), trail.getLatitude(), SpatialReferences.getWgs84());
            ArcGISMap map = mapManager.getMapView().getMap();
            map.addDoneLoadingListener(() -> {
                if (map.getLoadStatus() == LoadStatus.LOADED) {
                    mapManager.getMapView().setViewpointAsync(new Viewpoint(nzCenter, 10_000), 2.0f);
                }
            });
//            trail.setLatitude(wgs84Point.getY());
//            trail.setLongitude(wgs84Point.getX());
            longitudeTextLabel.setText("Longitude: " + format("%.2f", trail.getLongitude()));
            latitudeTextLabel.setText("Latitude: " +format("%.2f", trail.getLatitude()));
//            wgs84Point = (Point) com.esri.arcgisruntime.geometry.GeometryEngine.project(mapPoint, SpatialReferences.getWgs84());

            //duration
            int totalMinutes = trail.getDuration();
            int days = totalMinutes / (24 * 60); // 1 day = 24*60 minutes
            int hours = (totalMinutes % (24 * 60)) / 60; // remainder / 60
            int minutes = totalMinutes % 60;
            minutesSpinner.getValueFactory().setValue(minutes);
            hoursSpinner.getValueFactory().setValue(hours);
            daysSpinner.getValueFactory().setValue(days);

        }
    }

    /**
     * This method is called when the user clicks the submitButton
     */
    public void submitTrail() throws Exception {
        if (trail != null) {
            trail.setTrailName(nameField.getText());
            trail.setDescription(descriptionField.getText());
            trail.setDifficulty(difficultyBox.getValue());
            trail.setDistance(distanceSpinner.getValue());

            int minutes = minutesSpinner.getValue();
            int days = daysSpinner.getValue();
            int hours = hoursSpinner.getValue();
            trail.setDuration(trailService.getDuration(minutes, hours, days));
            trail.setDurationString(trailService.getDurationString(minutes, hours, days));

            if (wgs84Point != null) {
                trail.setLatitude(wgs84Point.getY());
                trail.setLongitude(wgs84Point.getX());
                trail.setElevation(null);
                trail.setRegion(RegionFetcher.getRegion(wgs84Point.getX(), wgs84Point.getY()));
            }

            if (selectedFile != null) {
                try {
                    File imageDir = new File("images");
                    if (!imageDir.exists()) imageDir.mkdirs();

                    File destFile = new File(imageDir, selectedFile.getName());
                    Files.copy(selectedFile.toPath(), destFile.toPath(), StandardCopyOption.REPLACE_EXISTING);

                    trail.setImage(destFile.toURI().toString());

                    trailImage.setImage(new Image(trail.getImage()));

                } catch (Exception e) {
                    dialogMaker.informationEvent(
                            getAppManager().getTranslatedIntoMaori() ? "I rahua te tuku pikitia. Me ngana ano." : "Uploading image failed. Please try again.",
                            "Cannot update trail"
                    );
                }
            }

            if (dialogMaker.confirmEvent(
                    getAppManager().getTranslatedIntoMaori()
                            ? "Kei te tino hiahia koe ki te whakahou i tenei huarahi?"
                            : "Are you sure you want to update this trail?")) {

                trailDAO.updateTrail(trail);
                getAppManager().getNavigator().launchTrailScreen(getAppManager(), trail.getId(), "AddTrailScreen");
            }
        } else {
            addTrail();
        }
    }


    public void addTrail(){
        String name = nameField.getText();
        String description = descriptionField.getText();
        String difficulty = difficultyBox.getValue();
        int minutes = minutesSpinner.getValue();
        int days = daysSpinner.getValue();
        int hours = hoursSpinner.getValue();
        double distance = distanceSpinner.getValue();
        String prompt = trailService.errorMessage(getAppManager().getTranslatedIntoMaori(), name, description, difficulty, distance, minutes, hours, days, wgs84Point);
        if (prompt == null) {
            Integer duration = trailService.getDuration(minutes, hours, days);
            if (dialogMaker.confirmEvent(getAppManager().getTranslatedIntoMaori() ? "Kei te tino hiahia koe ki te taapiri i tenei huarahi?" : "Are you sure you want to add this trail?")) {
                if (selectedFile != null) {
                    try {
                        //create image directory if one does not already exist
                        File imageDir = new File("images");
                        if (!imageDir.exists()) {
                            imageDir.mkdirs();
                        }
                        File destFile = new File(imageDir, selectedFile.getName());
                        Files.copy(selectedFile.toPath(), destFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
                        imageUrl = destFile.toURI().toString();
                    } catch (Exception e) {
                        dialogMaker.informationEvent(getAppManager().getTranslatedIntoMaori() ? "I rahua te tuku pikitia. Me ngana ano." : "Uploading image failed. Please try again.", "Cannot add trail");
                    }
                }
                Trail trail = new Trail(null, name, description, difficulty, duration, imageUrl, null, distance, wgs84Point.getY(), wgs84Point.getX(), null, null, null);
                trailDAO.addTrail(trail, "trails");
                TranslatorText translatorText = getAppManager().getTranslator();
                try{
                    Trail translatedTrail = new Trail(trail.getId(), translatorText.Post(name), translatorText.Post(description), TranslatorText.getTranslation(difficulty), duration, imageUrl, null, distance, wgs84Point.getY(), wgs84Point.getX(), null, null, null);
                    trailDAO.addTrail(translatedTrail, "maoriTrails");
                } catch (Exception e){
                    dialogMaker.informationEvent(getAppManager().getTranslatedIntoMaori() ? "Kaore e taea te whakamaori. Kua taapirihia te huarahi me te kore whakamaoritanga." : "Unable to translate. Trail added without translation.", null);
                    trailDAO.addTrail(trail, "maoriTrails");
                }


                getAppManager().getNavigator().launchTrailScreen(getAppManager(), trail.getId(), "MainScreen");
            }
        } else {
            informationEvent(prompt, null);
        }
    }


    /**
     * This method allows the user to upload an image of the trail
     */
    public void uploadImage() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle(getAppManager().getTranslatedIntoMaori() ? "Kōwhiri Kōnae Atahanga" : "Choose Image File");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif"));
        Stage stage = (Stage) uploadButton.getScene().getWindow();

        File file = fileChooser.showOpenDialog(stage);
        if (file != null) {
            selectedFile = file;
            trailImage.setImage(new Image(selectedFile.toURI().toString()));
            uploadButton.setText(getAppManager().getTranslatedIntoMaori() ? "Hurihia te ahua" : "Change image");
        }
    }


    /**
     * This method sets the translations of all the visible text
     * @param translatedIntoMaori Boolean indicating whether the text must be translated into Te Reo Maori or not.
     */
    public void setTranslations(Boolean translatedIntoMaori){
        titleLabel.setText(translatedIntoMaori ? "Tāpirihia he huarahi" : "Add a Trail");
        nameLabel.setText(translatedIntoMaori ? TranslatorText.getTranslation("Name:") :"Name:");
        descriptionLabel.setText(translatedIntoMaori ?  TranslatorText.getTranslation("Description:") : "Description:");
        difficultyLabel.setText(translatedIntoMaori ? TranslatorText.getTranslation("Difficulty:") : "Difficulty:");
        imageLabel.setText(translatedIntoMaori ? "Tukuna he whakaahua mena kei a koe:" : "Upload an Image (Optional):");
        distanceLabel.setText(translatedIntoMaori ? TranslatorText.getTranslation("Distance (km):") : "Distance (km):");
        hoursLabel.setText(translatedIntoMaori ? TranslatorText.getTranslation("Hours") : "Hours");
        daysLabel.setText(translatedIntoMaori ? TranslatorText.getTranslation("Days")  : "Days");
        locationLabel.setText(translatedIntoMaori ? TranslatorText.getTranslation("Location")   : "Location:");
        latitudeTextLabel.setText(translatedIntoMaori ? TranslatorText.getTranslation("Latitude:")  : "Latitude:");
        longitudeTextLabel.setText(translatedIntoMaori ? TranslatorText.getTranslation("Longitude:")   : "Longitude:");
        cancelButton.setText(translatedIntoMaori ? TranslatorText.getTranslation("Cancel") : "Cancel");
        submitButton.setText(translatedIntoMaori ? TranslatorText.getTranslation("Submit") : "Submit");
        minutesLabel.setText(translatedIntoMaori ? TranslatorText.getTranslation("Minutes")  : "Minutes");
        hoursLabel.setText(translatedIntoMaori ? TranslatorText.getTranslation("Hours") : "Hours");
        daysLabel.setText(translatedIntoMaori ? TranslatorText.getTranslation("Days")   : "Days");
        durationLabel.setText(translatedIntoMaori ? TranslatorText.getTranslation("Duration:") : "Duration:");

        String easiestText = "Easiest";
        String easyText = "Easy";
        String intermediateText = "Intermediate";
        String advancedText = "Advanced";
        String expertText = "Expert";

        easiestText = translatedIntoMaori ? TranslatorText.getTranslation(easiestText)  : easiestText;
        easyText = translatedIntoMaori ? TranslatorText.getTranslation(easyText)  : easyText;
        intermediateText = translatedIntoMaori ? TranslatorText.getTranslation(intermediateText)  : intermediateText;
        advancedText = translatedIntoMaori ? TranslatorText.getTranslation(advancedText)  : advancedText;
        expertText = translatedIntoMaori ? TranslatorText.getTranslation(expertText)  : expertText;


        ObservableList<String> items = FXCollections.observableArrayList(easiestText, easyText, intermediateText, advancedText, expertText, null);
        difficultyBox.setPromptText(translatedIntoMaori ? "Kōwhiria he uaua" : "Choose a difficulty");
        difficultyBox.setItems(items);

        uploadButton.setText(translatedIntoMaori ? "Tukuake te ahua" : "Upload image");
        nameField.setPromptText(translatedIntoMaori ?  "Whakauruhia te ingoa o te huarahi..." : "Enter the name of the trail...");
        descriptionField.setPromptText(translatedIntoMaori ? " Whakauruhia he whakaahuatanga poto mo te huarahi...":"Enter a brief description of the trail...");
    }


    /**
     * This method will handle getting the input from the user clicking on the map
     * @param mapManager The MapManager used
     * @param event The MouseClickEvent used to get the location
     */
    private void handleMapClick(MapManager mapManager, javafx.scene.input.MouseEvent event) {
        Point mapPoint = mapManager.getMapView().screenToLocation(new Point2D(event.getX(), event.getY()));
        wgs84Point = (Point) com.esri.arcgisruntime.geometry.GeometryEngine.project(mapPoint, SpatialReferences.getWgs84());

        double longitude = wgs84Point.getX();
        double latitude = wgs84Point.getY();

        longitudeTextLabel.setText("Longitude: " + format("%.2f", longitude));
        latitudeTextLabel.setText("Latitude: " +format("%.2f", latitude));

        mapManager.addTempPoint(latitude, longitude);
    }

    /**
     * Displays an informational alert to the user.
     * @param prompt The message to display.
     * @param title The title of the alert; if null, a default title is used.
     */
    public void informationEvent(String prompt, String title) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        if(title == null) {
            alert.setTitle(getAppManager().getTranslatedIntoMaori()  ? "Pārongo" : "Information");
        } else {
            alert.setTitle(title);
        }
        alert.setHeaderText(null);
        alert.setContentText(prompt);
        alert.showAndWait();
    }

    /**
     * This method produces an alert and seeks input from the user to confirm.
     * @param prompt The message that will be displayed to the user entailing what they are confirming.
     * @return What the user selected.
     */
    public Boolean confirmEvent(String prompt) {
        ButtonType yesButton = new ButtonType(getAppManager().getTranslatedIntoMaori() ?"Āe" : "Yes");
        ButtonType noButton = new ButtonType(getAppManager().getTranslatedIntoMaori() ? "Kāo" : "No");
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "", yesButton, noButton);
        confirm.setTitle(getAppManager().getTranslatedIntoMaori() ? "Whakaū Mahi" : "Confirm Action");

        confirm.setHeaderText(null);
        confirm.setContentText(prompt);
        Optional<ButtonType> response = confirm.showAndWait();
        return response.isPresent() && response.get() == yesButton;
    }

}

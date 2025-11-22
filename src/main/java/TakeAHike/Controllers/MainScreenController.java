package TakeAHike.Controllers;

import TakeAHike.AppManager;
import TakeAHike.Data.*;
import TakeAHike.Services.DialogMaker;
import TakeAHike.Services.PasswordHasher;
import TakeAHike.Services.TranslatorText;
import javafx.animation.ScaleTransition;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.image.ImageView;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import javafx.util.Duration;
import javafx.scene.layout.VBox;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.*;
import java.util.List;

/**
 * This class handles the main screen of the application, acting as the starting point of navigation.
 */
public class MainScreenController extends ScreenController {

    /**
     * Constructs a new {@code MainScreenController} with the provided application manager.
     *
     * @param appManager The {@link AppManager} instance used to handle navigation and shared state.
     */
    public MainScreenController(AppManager appManager) {
        super(appManager);

    }

    /** @return The path to the FXML file associated with this controller. */
    @Override protected String getFxmlFile() {
        return "/fxml/MainScreen.fxml";
    }

    /** @return The title of this screen. */
    @Override protected String getTitle() {
        return "Main Screen";
    }

    // FXML components
    @FXML public Button searchButton;
    @FXML public Button trailsButton;
    @FXML public Button mapButton;
    @FXML public TextField searchBar;
    @FXML public Button addTrailButton;
    @FXML public Button wishlistButton;
    @FXML public MenuButton settingsButton;
    @FXML public Label trail1name;
    @FXML public Label trail2name;
    @FXML public Label trail3name;
    @FXML public Label trail1description;
    @FXML public Label trail2description;
    @FXML public Label trail3description;
    @FXML public ImageView trail1photo;
    @FXML public ImageView trail2photo;
    @FXML public ImageView trail3photo;
    @FXML public VBox trailButton1;
    @FXML public VBox trailButton2;
    @FXML public VBox trailButton3;
    @FXML public Label difficulty1;
    @FXML public Label difficulty2;
    @FXML public Label difficulty3;
    @FXML public Label region1;
    @FXML public Label region2;
    @FXML public Label region3;
    @FXML public Label length1;
    @FXML public Label length2;
    @FXML public Label length3;
    @FXML public Button learnMoreButton;
    @FXML public MenuItem profileOption;
    @FXML public MenuItem languageOption;
    @FXML public MenuItem logoutOption;
    @FXML public MenuItem undeleteTrailOption;
    @FXML public Label titleLabel;
    @FXML public TextFlow backgroundText;
    @FXML public TextFlow emergencyText;

    private final Database database = getAppManager().getDatabase();
    private final TrailDAO trailDAO = new TrailDAO(database);
    private Trail trail1 = null;
    private Trail trail2  = null;
    private Trail trail3 = null;
    private final DialogMaker dialogMaker = new DialogMaker(getAppManager());
    /**
     * Initializes the main screen.
     * <p>
     * Sets up event handlers for all interactive elements, initializes the three
     * featured trails, configures the settings menu, and ensures the text translation
     * is updated based on user preferences.
     * </p>
     */
    public void initialize() {
        searchButton.setOnAction(event -> search());
        trailsButton.setOnAction(event -> getAppManager().getNavigator().launchSearchScreen(getAppManager()));
        mapButton.setOnAction(event -> getAppManager().getNavigator().launchMapScreen(getAppManager(), null));
        addTrailButton.setOnAction(event -> getAppManager().getNavigator().launchAddTrailScreen(getAppManager(), null));
        wishlistButton.setOnAction(event -> getAppManager().getNavigator().launchWishlistScreen(getAppManager()));

        searchBar.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER && searchBar.isFocused()) {
                search();
            }
        });
        addTrailButton.setOnAction(event -> {
            try {
                addTrailButtonClicked();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
        wishlistButton.setOnAction(event -> getAppManager().getNavigator().launchWishlistScreen(getAppManager()));
        learnMoreButton.setOnAction(event -> learnMoreButtonClicked());

        List<Trail> trails = trailDAO.getRandomTrails(
                getAppManager().getTranslatedIntoMaori() ? "maoriTrails" : "trails",
                getAppManager().getUser().getId()
        );
        trail1 = trails.get(0);
        trail2 = trails.get(1);
        trail3 = trails.get(2);

        setupTrailDisplay(trail1, trail1name, trail1description, trail1photo, trailButton1, difficulty1, region1, length1);
        setupTrailDisplay(trail2, trail2name, trail2description, trail2photo, trailButton2, difficulty2, region2, length2);
        setupTrailDisplay(trail3, trail3name, trail3description, trail3photo, trailButton3, difficulty3, region3, length3);
        setUpSettings();
        languageOption.setOnAction(event -> languageOptionSelected());
        profileOption.setOnAction(event -> {
            try {
                profileOptionSelected();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
        undeleteTrailOption.setOnAction(event -> undeleteTrailOptionSelected());
        logoutOption.setOnAction(event -> {logoutButtonClicked();});
        setTexts(getAppManager().getTranslatedIntoMaori());
    }

    /**
     * Configures the display of an individual trail card on the main screen.
     *
     * @param trail             The {@link Trail} object containing trail data.
     * @param nameLabel         Label for displaying the trail’s name.
     * @param descriptionLabel  Label for displaying the trail’s description.
     * @param photoView         ImageView for the trail’s photo.
     * @param trailButton       VBox representing the clickable area for the trail card.
     * @param difficultyLabel   Label for displaying difficulty text and color.
     * @param regionLabel       Label for the trail’s region.
     * @param lengthLabel       Label for the trail’s length.
     */
    private void setupTrailDisplay(Trail trail, Label nameLabel, Label descriptionLabel, ImageView photoView, VBox trailButton, Label difficultyLabel, Label regionLabel, Label lengthLabel) {

        nameLabel.setText(trail.getTrailName());
        descriptionLabel.setText(trail.getDescription());
        regionLabel.setText(trail.getRegion().replace("Manawatū-", ""));
        lengthLabel.setText(String.format("%.2f", trail.getDistance()) + " Km");

        Image image = new Image(trail.getImage(), true);
        photoView.setImage(image);

        photoView.setPreserveRatio(true);
        photoView.setTranslateX(5);

        Rectangle clip = new Rectangle();
        clip.widthProperty().bind(photoView.fitWidthProperty());
        clip.heightProperty().bind(photoView.fitHeightProperty());
        clip.setArcWidth(20);
        clip.setArcHeight(20);
        photoView.setClip(clip);

        String diff = trail.getDifficulty().replace("\"", "");
        difficultyLabels(diff, difficultyLabel);

        trailButton.setOnMouseClicked(event -> getAppManager().getNavigator().launchTrailScreen(getAppManager(), trail.getId(), "MainScreen"));
        ScaleTransition scaleUp = new ScaleTransition(Duration.millis(150), trailButton);
        scaleUp.setToX(1.03);
        scaleUp.setToY(1.03);

        ScaleTransition scaleDown = new ScaleTransition(Duration.millis(150), trailButton);
        scaleDown.setToX(1.0);
        scaleDown.setToY(1.0);

        trailButton.setOnMouseEntered(event -> {
            trailButton.setStyle(
                    "-fx-background-color: linear-gradient(white, #f2f2f2); " +
                            "-fx-background-radius: 10; " +
                            "-fx-cursor: hand;"
            );
            scaleUp.playFromStart();
        });

        trailButton.setOnMouseExited(event -> {
            trailButton.setStyle(
                    "-fx-background-color: white; " +
                            "-fx-background-radius: 10; " +
                            "-fx-cursor: hand;"
            );
            scaleDown.playFromStart();
        });
    }

    /**
     * This method sets the difficulty labels to display the difficulty as well as change the colour.
     * @param diff The difficulty of the trail
     * @param difficultyLabel The Label that will display the difficulty
     */
    public void difficultyLabels(String diff, Label difficultyLabel){
        Boolean translated = getAppManager().getTranslatedIntoMaori();
        difficultyLabel.setText(translated ? TranslatorText.getTranslation(diff) : diff);
        if (diff.contains(translated ? TranslatorText.getTranslation("Easy") :"Easy") || diff.contains(translated ? TranslatorText.getTranslation("Easiest") : "Easiest")) {
            difficultyLabel.setStyle("-fx-background-color: #DCFCE7; -fx-text-fill: #166534; -fx-background-radius: 30; -fx-label-padding: 5 10 5 10;");
        } else if (diff.contains(translated ? TranslatorText.getTranslation("Intermediate") : "Intermediate")) {
            difficultyLabel.setStyle("-fx-background-color: #FEF3C7; -fx-text-fill: #854D0E; -fx-background-radius: 30; -fx-label-padding: 5 10 5 10;");
        } else {
            difficultyLabel.setStyle("-fx-background-color: #FEE2E2; -fx-text-fill: #9b2c2c; -fx-background-radius: 30; -fx-label-padding: 5 10 5 10;");
        }
    }

    /**
     * This method searches through the database and navigates the user to the search screen
     */
    public void search() {
        getAppManager().setSearch(searchBar.getText());
        getAppManager().getNavigator().launchSearchScreen(getAppManager());
    }

    /**
     * This function sets the text of various fxml components on the Main Screen. If appManager.translatedIntoMaori is true,
     * these components will have a Te Reo Maori text.
     * @param translatedMaori boolean value stored in AppManager indicating whether translation is needed.
     */
    public void setTexts(Boolean translatedMaori){
        trailsButton.setText(translatedMaori ? TranslatorText.getTranslation("Trails") : "Trails");
        mapButton.setText(translatedMaori ? TranslatorText.getTranslation("Map") : "Map");
        wishlistButton.setText(translatedMaori ? TranslatorText.getTranslation("Wishlist") : "Wishlist");
        trailsButton.setText(translatedMaori ? TranslatorText.getTranslation("Trails") : "Trails");
        mapButton.setText(translatedMaori ? TranslatorText.getTranslation("Map") : "Map");
        addTrailButton.setText(getAppManager().getTranslatedIntoMaori() ? TranslatorText.getTranslation("Add Trail") : "Add Trail");
        settingsButton.setText(translatedMaori ? TranslatorText.getTranslation("Settings") : "Settings");
        profileOption.setText(translatedMaori ? TranslatorText.getTranslation("Edit Profile") : "Edit Profile");
        logoutOption.setText(translatedMaori ? TranslatorText.getTranslation("Log out") : "Log out");
        undeleteTrailOption.setText(translatedMaori ? TranslatorText.getTranslation("Restore trail(s)") : "Restore trail(s)");
        titleLabel.setText(translatedMaori ? "Kia ora! Nau mai ki TakeAHike!" : "Kia ora! Welcome to TakeAHike!");
        searchBar.setPromptText(translatedMaori ? TranslatorText.getTranslation("Search for trails") : "Search for trails");

        trail1 = trailDAO.getTrail(getAppManager().getTableName(), trail1.getId(), getAppManager().getUser().getId(), false);
        trail2 = trailDAO.getTrail(getAppManager().getTableName(), trail2.getId(), getAppManager().getUser().getId(), false);
        trail3 = trailDAO.getTrail(getAppManager().getTableName(), trail3.getId(), getAppManager().getUser().getId(), false);

        trail1name.setText(trail1.getTrailName());
        trail2name.setText(trail2.getTrailName());
        trail3name.setText(trail3.getTrailName());

        trail1description.setText(trail1.getDescription());
        trail2description.setText(trail2.getDescription());
        trail3description.setText(trail3.getDescription());

        difficulty1.setText(trail1.getDifficulty());
        difficulty2.setText(trail2.getDifficulty());
        difficulty3.setText(trail3.getDifficulty());
        translateBackgroundAndEmergency();
    }

    /**
     * Handles the language toggle option, prompting the user for confirmation before switching.
     */
    public void languageOptionSelected() {
        Boolean translated = getAppManager().getTranslatedIntoMaori();

        String prompt = translated ? "Kei te tino hiahia koe ki te whakamāori ki te reo Ingarihi" : "Are you sure you want to translate to Te Reo Māori?";
        Boolean confirmed = dialogMaker.confirmEvent(prompt);
        if (confirmed) {
            getAppManager().translateButtonClicked();
        }
    }

    /**
     * Handles selection of the profile editing option,
     * prompting the user for password verification before navigation.
     *
     * @throws Exception if password verification fails.
     */
    public void profileOptionSelected() throws Exception {
        String actualPassword = getAppManager().getUser().getPassword();
        boolean cancelled = false;

        while (!cancelled) {
            Optional<String> result = dialogMaker.showPasswordDialog();

            if (result.isEmpty()) {
                cancelled = true;
            } else {
                String enteredPassword = result.get();
                if (PasswordHasher.verifyPassword(enteredPassword, getAppManager().getUser().getSalt(), actualPassword)) {
                    getAppManager().getNavigator().launchEditProfileScreen(getAppManager());
                    break;
                } else {
                    dialogMaker.informationEvent("Wrong password! Please re-enter your password to continue", null);
                }
            }
        }
    }

    /**
     * Handles the "Restore trail(s)" option, allowing users to restore deleted trails immediately.
     */
    public void undeleteTrailOptionSelected() {
        DeletedTrailDAO deletedTrailDAO = new DeletedTrailDAO(getAppManager().getDatabase());
        User user = getAppManager().getUser();
        var deletedTrailIds = deletedTrailDAO.getDeletedTrailsForUser(user.getId());

        if (deletedTrailIds.isEmpty()) {
            informationEvent("You have no deleted trails to restore.");
            return;
        }

        var trailDAO = new TrailDAO(getAppManager().getDatabase());
        Map<String, String> nameToIdMap = new LinkedHashMap<>();

        for (String trailId : deletedTrailIds) {
            var trail = trailDAO.getTrail(getAppManager().getTableName(), trailId, user.getId(), true);
            if (trail != null) {
                nameToIdMap.put(trail.getTrailName(), trailId);
            } else {
                nameToIdMap.put("Unknown Trail (" + trailId + ")", trailId);
            }
        }

        Dialog<List<String>> dialog = new Dialog<>();
        dialog.setTitle("Restore Deleted Trails");
        dialog.setHeaderText("Select one or more trails to restore:");
        DialogPane pane = dialog.getDialogPane();
        pane.lookup(".header-panel").setStyle(
                "-fx-background-color: white; " +
                        "-fx-background-radius: 10; " +
                        "-fx-padding: 10;"
        );

        pane.lookup(".header-panel .label").setStyle(
                "-fx-text-fill: black;"
        );

        ButtonType confirmButton = new ButtonType("Restore", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(confirmButton, ButtonType.CANCEL);

        String gradientStyle = """
        -fx-background-color: linear-gradient(from 0% 0% to 0% 100%, #DCFCE7, #F0FDF4);
        -fx-background-radius: 15;
        -fx-border-radius: 15;
        -fx-padding: 15;
    """;

        VBox content = new VBox(15);
        content.setStyle(gradientStyle);

        CheckBox selectAll = new CheckBox("Select All");
        selectAll.setStyle("-fx-font-weight: bold; -fx-font-size: 13px;");

        ListView<String> listView = new ListView<>();
        listView.getItems().addAll(nameToIdMap.keySet());
        listView.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        listView.setPrefHeight(250);
        listView.setStyle("""
        -fx-background-color: white;
        -fx-border-color: #d1d5db;
        -fx-border-radius: 8;
        -fx-background-radius: 8;
        -fx-padding: 4;
    """);

        selectAll.setOnAction(event -> {
            if (selectAll.isSelected()) {
                listView.getSelectionModel().selectAll();
            } else {
                listView.getSelectionModel().clearSelection();
            }
        });

        Label hint = new Label("Tip: Hold Ctrl (or Command) to select multiple trails.");
        hint.setStyle("-fx-text-fill: #6b7280; -fx-font-size: 11px;");

        content.getChildren().addAll(selectAll, listView, hint);

        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().setStyle(gradientStyle);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == confirmButton) {
                return new ArrayList<>(listView.getSelectionModel().getSelectedItems());
            }
            return null;
        });

        Optional<List<String>> result = dialog.showAndWait();
        result.ifPresent(selectedNames -> {
            if (selectedNames.isEmpty()) {
                informationEvent("No trails selected to restore.");
                return;
            }

            int restoredCount = 0;
            for (String name : selectedNames) {
                String id = nameToIdMap.get(name);
                if (id != null) {
                    deletedTrailDAO.restoreTrail(user.getId(), id);
                    restoredCount++;
                }
            }

            informationEvent(restoredCount + " trail(s) restored successfully!");
        });
    }

    /**
     * Displays an informational dialog box with a given message.
     *
     * @param prompt The message to display.
     */
    public void informationEvent(String prompt) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Trail Can't be Added");
        alert.setHeaderText(null);
        alert.setContentText(prompt);
        alert.showAndWait();
    }

    /**
     * Opens the trail safety "Learn More" URL in the system default browser.
     */
    public void learnMoreButtonClicked() {
    // Wrap the desktop call in SwingUtilities to ensure it's on the right thread
    SwingUtilities.invokeLater(() -> {
        try {
            String url = "https://www.doc.govt.nz/parks-and-recreation/know-before-you-go/land-safety-code/";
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
     * Initializes the settings menu options and their associated event handlers.
     */
    public void setUpSettings() {
        profileOption = new MenuItem(getAppManager().getTranslatedIntoMaori() ? TranslatorText.getTranslation("Edit profile") : "Edit profile");
        languageOption = new MenuItem("Translate | Whakamāori");
        logoutOption = new MenuItem("Logout");
        undeleteTrailOption = new MenuItem("Restore trail(s)");
        settingsButton.getItems().addAll(profileOption, languageOption, undeleteTrailOption, logoutOption);
        languageOption.setOnAction(event -> languageOptionSelected());
        profileOption.setOnAction(event -> {
            try {
                profileOptionSelected();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });


    }

    /**
     * Handles the Add Trail button click.
     * If a parental password is required, prompts for password verification.
     *
     * @throws Exception if navigation fails.
     */
    public void addTrailButtonClicked() throws Exception {
        if(getAppManager().getUser().getParentalPassword()) {
            // user enters password
            boolean cancelled = false;
            while (!cancelled) {
                Optional<String> result = dialogMaker.showPasswordDialog();

                if (result.isEmpty()) {
                    cancelled = true;
                } else {
                    String enteredPassword = result.get();
                    String salt = getAppManager().getUser().getSalt();
                    String actualPassword = getAppManager().getUser().getPassword();
                    if (PasswordHasher.verifyPassword(enteredPassword,salt , actualPassword)) {
                        // password is correct
                        getAppManager().getNavigator().launchAddTrailScreen(getAppManager(), null);
                        break;
                    } else {
                        dialogMaker.informationEvent(getAppManager().getTranslatedIntoMaori()? "Kupuhipa hē! Tēnā, whakauru anō i tō kupuhipa kia haere tonu ai." : "Wrong password! Please re-enter your password to continue", null);
                    }
                }
            }
        } else {
            getAppManager().getNavigator().launchAddTrailScreen(getAppManager(), null);
        }
    }

    /**
     * This method is called when the logoutButton is clicked
     */
    private void logoutButtonClicked() {
        if (dialogMaker.confirmEvent("Are you sure you want to log out?")) {
            dialogMaker.informationEvent("You have been logged out.", null);
            getAppManager().getNavigator().launchLoginScreen(getAppManager());
        }
    }

    private void translateBackgroundAndEmergency(){
        String background = "Who Are the Māori?\nMāori are the first people of New Zealand\nMāori believe in looking after the land, people, and nature.\n" +
                "Rules for Tramping on Māori Land\nAsk first if you want to go onto Māori land.\nSome places are tapu meaning sacred, don’t go there unless allowed.\nAlways take your rubbish with you. Be a tidy kiwi!" +
                "Stay on the track, don’t damage plants or animals.";

        String maoriBackground = "Ko wai ngā Māori?\nKo ngā Māori te iwi tuatahi o Aotearoa.\nE whakapono ana te Māori ki te tiaki i te whenua, te tangata, me te taiao.\n" +
                "Ngā Ture mō te Hīkoi i runga i te Whenua Māori\nMe tono whakaae i mua i te haere ki runga i te whenua Māori.\nHe wāhi tapu ētahi wāhi, arā, he wāhi tapu — kaua e haere ki reira mēnā kāore koe i whakaaetia.\nTangohia ō para, kia noho hei Kiwi mā!\n" +
                "Noho tonu ki te ara, kaua e whakangaro i ngā tipu, i ngā kararehe rānei.";

        String emergency = "Conservation emergencies (24/7 hotline)\nCall 0800 DOC HOT (0800 362 468). Call 111 for all fire, search and rescue and threats to life emergencies.\n" +
                "Be prepared by following the five easy steps of the Land Safety Code to stay safe when you're outdoors";

        String maoriEmergency = "Ngā Pārongo Ohotata\nWaea atu ki te 0800 DOC HOT (0800 362 468) mō ngā ohotata tiaki taiao (rārangi waea 24/7).\nWaea atu ki te 111 mō ngā ahi, ngā mahi rapu me te whakaora, me ngā ohotata e pā ana ki te oranga o te tangata.\n" +
                "Kia rite mā te whai i ngā hikoinga e rima o te Waehere Haumaru Whenua kia noho haumaru koe i te wā e waho ana koe.";

        Text text = new Text(getAppManager().getTranslatedIntoMaori() ? maoriEmergency : emergency);
        emergencyText.getChildren().setAll(text);
        Text text1 = new Text(getAppManager().getTranslatedIntoMaori() ? maoriBackground : background);
        backgroundText.getChildren().setAll(text1);

    }


}

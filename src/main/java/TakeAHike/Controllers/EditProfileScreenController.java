package TakeAHike.Controllers;

import TakeAHike.AppManager;
import TakeAHike.Data.*;
import TakeAHike.Services.DialogMaker;
import TakeAHike.Services.PasswordHasher;
import TakeAHike.Services.TranslatorText;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import java.util.*;

/**
 * Controller class for the Edit Profile screen.
 * Handles updating user information, restoring deleted trails, and logging out.
 * Extends the ScreenController base class.
 */
public class EditProfileScreenController extends ScreenController{
    /**
     * Creates an instance of a ScreenController with the given
     *
     * @param appManager The car manager used by this ScreenController
     */
    protected EditProfileScreenController(AppManager appManager) {
        super(appManager);
    }

    @Override
    protected String getFxmlFile() {
        return "/fxml/EditProfileScreen.fxml";
    }

    @Override
    protected String getTitle() {
        return "Edit Profile";
    }

    // fxml components
    @FXML private TextField usernameField;
    @FXML private TextField passwordField;
    @FXML private TextField confirmField;
    @FXML private CheckBox parentalCheckBox;
    @FXML private Label passwordLabel;
    @FXML private Label confirmLabel;
    @FXML private Label usernameLabel;
    @FXML private Button saveButton;
    @FXML private Button cancelEditButton;
    @FXML private Button restoreTrailsButton;
    @FXML private Label titleLabel;
    @FXML private Button logoutButton;

    private User user;
    private final DialogMaker dialogMaker = new DialogMaker(getAppManager());
    private List<String> trailsToRestore = new ArrayList<>();
    private final boolean translated = getAppManager().getTranslatedIntoMaori();


    @FXML
    public void initialize() {
        saveButton.setOnAction(e -> {
            try {
                saveButtonClicked();
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
        });
        cancelEditButton.setOnAction(e -> cancelButtonClicked());
        confirmField.setVisible(false);
        confirmLabel.setVisible(false);
        passwordField.setOnKeyPressed(event -> {
            confirmField.setVisible(true);
            confirmLabel.setVisible(true);
        });
        logoutButton.setOnAction(e -> logoutButtonClicked());


        user = getAppManager().getUser();
        loadValues();
        setTranslations();
    }

    /**
     * Loads the current user's data into the UI fields.
     */
    private void loadValues() {
        usernameField.setText(user.getUsername());
    }

    /**
     * Handles saving the user's edited profile.
     * Validates username and password fields, updates the user in the database, and navigates back to the main screen.
     *
     * @throws Exception If any database or hashing errors occur
     */
    private void saveButtonClicked() throws Exception {
        String password = passwordField.getText();
        String username = usernameField.getText();

        if (username.length() < 4) {
            dialogMaker.informationEvent("Username must be at least 4 characters.", "Username incorrect");
            return;
        }

        if (password.length() < 8) {
            dialogMaker.informationEvent("Password must be at least 8 characters.", "Password incorrect");
            return;
        }

        if (confirmField.isVisible()) {
            String confirm = confirmField.getText();
            if (!password.equals(confirm)) {
                dialogMaker.informationEvent("Passwords do not match.", "Password incorrect");
                return;
            }
        }

        UserDAO userDAO = new UserDAO(getAppManager().getDatabase());
        user.setUsername(username);
        password = PasswordHasher.hashPassword(password, userDAO.getSalt(user.getUsername()))[0];
        user.setPassword(password);
        user.setParentalPassword(parentalCheckBox.isSelected());
        userDAO.editUser(user);


        dialogMaker.informationEvent("Profile successfully updated!", null);
        getAppManager().getNavigator().launchMainScreen(getAppManager());

    }

    /**
     * Handles discarding changes when the cancel button is clicked.
     * Prompts for confirmation before navigating back to the main screen.
     */
    public void cancelButtonClicked() {
        boolean confirmed = dialogMaker.confirmEvent( "Are you sure you want to discard the changes?");
        if(confirmed) {
            getAppManager().getNavigator().launchMainScreen(getAppManager());
            trailsToRestore.clear();
        }
    }

    /**
     * Displays a dialog allowing the user to restore previously deleted trails.
     * Populates the dialog with trail names and updates the list of trails to restore based on user selection.
     */
    private void showUndeleteDialog() {
        DeletedTrailDAO deletedTrailDAO = new DeletedTrailDAO(getAppManager().getDatabase());
        User user = getAppManager().getUser();
        var deletedTrailIds = deletedTrailDAO.getDeletedTrailsForUser(user.getId());

        if (deletedTrailIds.isEmpty()) {
            dialogMaker.informationEvent("You have no deleted trails to restore", "Alert");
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
        dialog.setTitle(getAppManager().getTranslatedIntoMaori() ? "Whakahokia nga huarahi kua Mukua" : "Restore Deleted Trails");
        dialog.setHeaderText(getAppManager().getTranslatedIntoMaori() ? "Tīpakohia nga huarahi e hiahia ana koe ki te whakaora:" : "Select the trails you want to restore:");

        ButtonType restoreButton = new ButtonType(getAppManager().getTranslatedIntoMaori() ? "Whakaora" : "Restore", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(restoreButton, ButtonType.CANCEL);

        VBox content = new VBox(10);

        CheckBox selectAll = new CheckBox(getAppManager().getTranslatedIntoMaori() ? "Tīpakohia Katoa" : "Select All");
        ListView<String> listView = new ListView<>();
        listView.getItems().addAll(nameToIdMap.keySet());
        listView.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);

        selectAll.setOnAction(event -> {
            if (selectAll.isSelected()) {
                listView.getSelectionModel().selectAll();
            } else {
                listView.getSelectionModel().clearSelection();
            }
        });

        content.getChildren().addAll(selectAll, listView);
        dialog.getDialogPane().setContent(content);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == restoreButton) {
                return new ArrayList<>(listView.getSelectionModel().getSelectedItems());
            }
            return null;
        });

        Optional<List<String>> result = dialog.showAndWait();
        result.ifPresent(selectedNames -> {
            trailsToRestore.clear();
            for (String name : selectedNames) {
                String id = nameToIdMap.get(name);
                trailsToRestore.add(id);
            }
            String prompt = getAppManager().getTranslatedIntoMaori() ? "ngā ara kua tīpakohia hei whakahoki mai. Pāwhiritia te Tiaki kia whai mana ai." : " trail(s) selected to be restored.  Press Save to apply.";
            dialogMaker.informationEvent(trailsToRestore.size() + prompt, "Alert");
        });
    }

    /**
     * Sets the text of all labels, buttons, and prompts to match the current language selection.
     */
    public void setTranslations() {
        titleLabel.setText(translated ? TranslatorText.getTranslation("Edit profile") : "Edit Profile");
        usernameLabel.setText(translated ? TranslatorText.getTranslation("Username:") : "Username:");
        passwordLabel.setText(translated ? TranslatorText.getTranslation("Password:") : "Password:");
        confirmLabel.setText(translated ? TranslatorText.getTranslation("Confirm password:") : "Confirm password:");

        usernameField.setPromptText(translated ? TranslatorText.getTranslation("Enter your username") : "Enter your username");
        passwordField.setPromptText(translated ? TranslatorText.getTranslation("Enter your password") : "Enter your password");
        confirmField.setPromptText(translated? TranslatorText.getTranslation("Re-enter your password") : "Re-enter your password");
        parentalCheckBox.setText(translated ? TranslatorText.getTranslation("Do you wish to enable a parental password?") : "Do you wish to enable a parental password?");
        saveButton.setText(translated ? TranslatorText.getTranslation("Save") : "Save");
        cancelEditButton.setText(translated ? TranslatorText.getTranslation("Cancel") : "Cancel");
        logoutButton.setText(translated ? TranslatorText.getTranslation("Log out") : "Log out");
    }

    /**
     * Logs the user out after confirmation.
     * Displays an informational dialog and navigates to the login screen.
     */
    private void logoutButtonClicked() {
        if (dialogMaker.confirmEvent("Are you sure you want to log out?")) {
            dialogMaker.informationEvent("You have been logged out.", null);
            getAppManager().getNavigator().launchLoginScreen(getAppManager());
        }
    }
}

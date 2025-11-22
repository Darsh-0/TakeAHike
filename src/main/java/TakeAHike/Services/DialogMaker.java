package TakeAHike.Services;

import TakeAHike.AppManager;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import java.util.Optional;

/**
 * Utility class for creating dialogs and alerts with optional Māori translation support.
 * Provides methods for password prompts, confirmation dialogs, and informational alerts.
 */
public class DialogMaker {
    private final boolean translated;

    public DialogMaker(AppManager appManager){
        translated = appManager.getTranslatedIntoMaori();
    }

    /**
     * Creates a dialog prompting the user to enter their password.
     * @return An Optional containing the password entered, or empty if cancelled.
     */
    public Optional<String> showPasswordDialog() {
        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle(translated ? TranslatorText.getTranslation("Confirm Password") : "Confirm Password");
        dialog.setHeaderText(translated ? "Whakauruhia to kupuhipa kia haere tonu" : "Please enter your password to continue");

        ButtonType okButtonType = new ButtonType(translated ? TranslatorText.getTranslation("Confirm") : "Confirm",
                                    ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(okButtonType, ButtonType.CANCEL);

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText(translated ? TranslatorText.getTranslation("Password") : "Password");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.add(new Label(translated ? TranslatorText.getTranslation("Password") + ":" : "Password:"), 0, 0);
        grid.add(passwordField, 1, 0);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == okButtonType) {
                return passwordField.getText();
            }
            return null;
        });

        return dialog.showAndWait();
    }


    /**
     * This method produces an alert and seeks input from the user to confirm.
     * @param prompt The message that will be displayed to the user entailing what they are confirming.
     * @return What the user selected.
     */
    public Boolean confirmEvent(String prompt) {
        ButtonType yesButton = new ButtonType(translated ?"Āe" : "Yes");
        ButtonType noButton = new ButtonType(translated ? "Kāo" : "No");
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "", yesButton, noButton);
        confirm.setTitle(translated ? "Whakaū Mahi" : "Confirm Action");

        confirm.setHeaderText(null);
        confirm.setContentText(translated ? TranslatorText.getTranslation(prompt) : prompt);
        Optional<ButtonType> response = confirm.showAndWait();
        return response.isPresent() && response.get() == yesButton;
    }

    /**
     * Displays an informational alert to the user.
     * @param prompt The message to display.
     * @param title The title of the alert; if null, a default title is used.
     */
    public void informationEvent(String prompt, String title) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        if(title == null) {
            alert.setTitle(translated  ? "Pārongo" : "Information");
        } else {
            alert.setTitle(translated ? TranslatorText.getTranslation(title) : title);
        }
        alert.setHeaderText(null);
        alert.setContentText(translated  ? TranslatorText.getTranslation(prompt) : prompt);
        alert.showAndWait();
    }
}

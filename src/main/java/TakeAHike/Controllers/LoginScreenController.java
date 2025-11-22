package TakeAHike.Controllers;

import TakeAHike.AppManager;
import TakeAHike.Data.*;
import TakeAHike.Services.DialogMaker;
import TakeAHike.Services.PasswordHasher;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.*;


public class LoginScreenController extends ScreenController{
    private static final Logger log = LogManager.getLogger("seng202");
    /**
     * Creates an instance of a ScreenController with the given
     *
     * @param appManager The car manager used by this ScreenController
     */
    protected LoginScreenController(AppManager appManager) {
        super(appManager);
    }

    @Override
    protected String getFxmlFile() {
        return "/fxml/LoginScreen.fxml";
    }

    @Override
    protected String getTitle() {
        return "Login Screen";
    }

    // FXML
    @FXML private Button enterButton;
    @FXML private TextField usernameField;
    @FXML private TextField passwordField;
    @FXML private TextField confirmField;
    @FXML private Button loginButton;
    @FXML private Button signupButton;
    @FXML private Label usernameLabel;
    @FXML private Label passwordLabel;
    @FXML private Label confirmLabel;
    @FXML private CheckBox parentalCheckBox;
    @FXML private Label signinLabel;

    private String username;
    private String password;
    private Boolean loggingIn=false;
    private final DialogMaker dialogMaker = new DialogMaker(getAppManager());

    public void initialize() throws SQLException {
        signupButton.setStyle("-fx-background-color: #D0D3D9;");

        signupButton.setOnAction(event -> signupButtonClicked());
        loginButton.setOnAction(event -> loginButtonClicked());
        enterButton.setOnAction(event -> {
            try {
                enterButtonClicked();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
        setEnterKeyListener(usernameField);
        setEnterKeyListener(passwordField);
        setEnterKeyListener(confirmField);

    }

    private void setEnterKeyListener(TextField field) {
        field.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                try {
                    enterButtonClicked();
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
        });
    }

    /**
     * This method is called when the user clicks the enter button. It checks if the user is in the database, and adds
     * them if not.
     * @throws SQLException thrown when SQL fails
     */
    public void loginEnter() throws Exception {
        //store username, password in database
        // look if username is already in database
        UserDAO userDAO = new UserDAO(getAppManager().getDatabase());

        Boolean exists = userDAO.checkUserExists(username);
        if(exists){ // user is already in database
            // check password matches
            User user = userDAO.getUser(username);
            String salt = userDAO.getSalt(user.getUsername());

            if(PasswordHasher.verifyPassword(password, salt, userDAO.getPassword(username))){
                dialogMaker.informationEvent("Login Successful!", null);
                // go to main screen
                getAppManager().setUser(user);
                getAppManager().getNavigator().launchMainScreen(getAppManager());
            } else {
                // error message displaying : Password doesnt match
                dialogMaker.informationEvent("Error: Password is incorrect", null);
            }
        } else {
            dialogMaker.informationEvent("User does not exist. Please sign up first.",  null);
            signupButtonClicked();
        }

    }

    public void signupEnter() throws Exception {
        Database database = getAppManager().getDatabase();

        // create new user
        UserDAO userDAO = new UserDAO(database);

        Boolean exists = userDAO.checkUserExists(username);
        if(exists){
            dialogMaker.informationEvent("Username is already in use! Please log in.", null);
            loginButtonClicked();
            return;
        }


        String[] hashResult = PasswordHasher.hashPassword(passwordField.getText(), null);
        String password = hashResult[0];
        String salt = hashResult[1];

        User newUser = new User(null, username, password, salt, parentalCheckBox.isSelected());
        userDAO.addUser(newUser);
        dialogMaker.informationEvent("Sign up Successful!", null);
        getAppManager().setUser(newUser);
        // go to main screen
        getAppManager().getNavigator().launchMainScreen(getAppManager());
    }


    public void signupButtonClicked(){
        signupButton.setStyle("-fx-background-color: #D0D3D9;"); // pressed
        loginButton.setStyle("-fx-background-color: #FFFFFF;"); // not pressed
        loggingIn = false;
        usernameLabel.setVisible(true);
        passwordLabel.setVisible(true);
        confirmLabel.setVisible(true);
        usernameField.setVisible(true);
        passwordField.setVisible(true);
        confirmField.setVisible(true);
        parentalCheckBox.setVisible(true);
        usernameField.requestFocus();
        signinLabel.setText("Sign Up!");
    }

    public void loginButtonClicked(){
        loginButton.setStyle("-fx-background-color: #D0D3D9;"); // pressed
        signupButton.setStyle("-fx-background-color: #FFFFFF;"); // not pressed
        loggingIn = true;
        usernameLabel.setVisible(true);
        passwordLabel.setVisible(true);
        usernameField.setVisible(true);
        passwordField.setVisible(true);
        passwordField.setText(null);
        confirmLabel.setVisible(false);
        confirmField.setVisible(false);
        parentalCheckBox.setVisible(false);
        usernameField.requestFocus();
        signinLabel.setText("Log In!");
    }

    /**
     *
     * @throws Exception for the hashing of the password
     */
    public void enterButtonClicked() throws Exception {
        // check if text fields are empty

        if(loggingIn){
            // check username and password fields are empty
            if(usernameField.getText().isEmpty() || passwordField.getText().isEmpty()) {
                dialogMaker.informationEvent("Please fill out all fields", "Empty fields");
                return;
            }

            // fields have been filled in
            username =  usernameField.getText();
            password = passwordField.getText();

            // all fields valid
            try {
                loginEnter();
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        } else { // signing up
            // check username, password, confirm fields are empty
            if (usernameField.getText().isEmpty() || passwordField.getText().isEmpty() || confirmField.getText().isEmpty()){
                dialogMaker.informationEvent("Please fill out all fields", "Empty fields");
                return;
            }

            username =  usernameField.getText();
            password = passwordField.getText();
            String confirmPassword = confirmField.getText();

            // check length
            if (username.length() < 4) {
                dialogMaker.informationEvent("Username must be at least 4 characters", "Username incorrect");
                usernameField.requestFocus();
                return;
            }

            if (password.length() < 8) {
                dialogMaker.informationEvent("Password must be at least 8 characters", "Password incorrect");
                passwordField.requestFocus();
                return;
            }

            if (!password.equals(confirmPassword)){
                dialogMaker.informationEvent("Passwords do not match. Please re-enter.", "Password incorrect");
                passwordField.requestFocus();
                return;
            }
            // passwords match
            try {
                signupEnter();
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }

        }

    }

}

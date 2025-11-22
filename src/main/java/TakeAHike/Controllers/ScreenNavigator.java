package TakeAHike.Controllers;

import TakeAHike.AppManager;
import TakeAHike.Data.Trail;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

import java.io.IOException;

public class ScreenNavigator {
    private final Stage stage;
    private final BorderPane rootPane;

    private MainScreenController mainScreenController;
    private MapScreenController mapScreenController;
    private SearchScreenController searchScreenController;
    private TrailScreenController trailScreenController;
    private WishlistController wishlistController;

    /**
     * Creates a ScreenNavigator with the given stage.
     *
     * @param stage The JavaFX stage
     */
    public ScreenNavigator(Stage stage) {
        this.stage = stage;

        // Use a border pane as the root component to allow children to be resizable.
        rootPane = new BorderPane();
        rootPane.setPrefHeight(800);
        rootPane.setPrefWidth(1000);
        Scene scene = new Scene(rootPane);
        stage.setScene(scene);
        stage.show();
    }

    /**
     * Loads and sets the specified screen into the center of the root pane.
     *
     * @param controller The controller for the screen to be launched.
     */
    private void launchScreen(ScreenController controller) {
        try {
            FXMLLoader setupLoader = new FXMLLoader(getClass().getResource(controller.getFxmlFile()));
            setupLoader.setControllerFactory(param -> controller);
            Parent setupParent  = setupLoader.load();
            rootPane.setCenter(setupParent);
            stage.setTitle(controller.getTitle());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void launchLoginScreen(AppManager appManager) {
        LoginScreenController loginController = new LoginScreenController(appManager);
        launchScreen(loginController);
    }

    /**
     * Launches the Main screen.
     *
     * @param appManager The app manager used by the screen.
     */
    public void launchMainScreen(AppManager appManager) {
        mainScreenController = new MainScreenController(appManager);
        launchScreen(mainScreenController);
    }

    /**
     * Launches the Map screen.
     *
     * @param appManager The app manager used by the screen.
     */
    public void launchMapScreen(AppManager appManager, String trailId) {
        mapScreenController = new MapScreenController(appManager);
        mapScreenController.setTrailId(trailId);
        launchScreen(mapScreenController);
    }

    /**
     * Launches the Trail screen.
     *
     * @param appManager The app manager used by the screen.
     * @param trailId used to tell TrailScreenController what trail to display
     */
    public void launchTrailScreen(AppManager appManager, String trailId, String prevScreen) {
        trailScreenController = new TrailScreenController(appManager);
        trailScreenController.setTrailId(trailId, prevScreen);
        launchScreen(trailScreenController);
    }
    /**
     * Launches the Search screen.
     *
     * @param appManager The app manager used by the screen.
     */
    public void launchSearchScreen(AppManager appManager) {
        searchScreenController = new SearchScreenController(appManager);
        launchScreen(searchScreenController);
    }

    /**
     * Launches the Main screen.
     */
    public MainScreenController getMainScreenController() {
        return mainScreenController;
    }

    /**
     * Launches the Wishlist screen.
     *
     * @param appManager The app manager used by the screen.
     */
    public void launchWishlistScreen(AppManager appManager) {
        wishlistController = new WishlistController(appManager);
        launchScreen(wishlistController);
    }

    /**
     * Launches the Add Trail screen
     *
     * @param appManager The app manager used by the screen.
     * @param trail the trail to be edited if edited was selected
     */
    public void launchAddTrailScreen(AppManager appManager, Trail trail) {
        AddTrailScreenController controller = new AddTrailScreenController(appManager);
        controller.setTrail(trail);
        launchScreen(controller);
    }

    /**
     * Launches the Edit Profile Screen
     *
     * @param appManager The app manager used by the screen.
     */
    public void launchEditProfileScreen(AppManager appManager) {
        EditProfileScreenController controller = new EditProfileScreenController(appManager);
        launchScreen(controller);
    }
}

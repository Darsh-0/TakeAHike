package TakeAHike.Controllers;

import TakeAHike.AppManager;

public abstract class ScreenController {
    private final AppManager appManager;

    /**
     * Creates an instance of a ScreenController with the given
     * @param appManager The car manager used by this ScreenController
     */
    protected ScreenController(final AppManager appManager) {
        this.appManager = appManager;
    }

    /**
     * Gets the FXML file that will be loaded for this controller.
     *
     * @return The full path to the FXML file for this controller
     */
    protected abstract String getFxmlFile();

    /**
     * Gets the screen title for this controller.
     *
     * @return The title to be displayed for this screen
     */
    protected abstract String getTitle();

    /**
     * Gets the car manager associated with this screen controller.
     * @return The car manager for this controller
     */
    protected AppManager getAppManager() {
        return appManager;
    }
}

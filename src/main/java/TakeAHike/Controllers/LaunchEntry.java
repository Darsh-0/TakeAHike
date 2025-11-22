package TakeAHike.Controllers;

import TakeAHike.AppManager;
import TakeAHike.Data.ArcGISNativeCopier;
import TakeAHike.Services.TranslatorText;
import javafx.application.Application;
import javafx.stage.Stage;

import java.io.IOException;

public class LaunchEntry extends Application {

    public LaunchEntry() {
    }

    public void start(Stage primaryStage) throws IOException {
        ArcGISNativeCopier.copyNativesIfNeeded();
        ScreenNavigator navigator = new ScreenNavigator(primaryStage);
        TranslatorText translator = new TranslatorText();
        AppManager manager = new AppManager(navigator, translator);
        navigator.launchLoginScreen(manager);
    }

    public static void launchWrapper(String [] args) {
        launch(args);
    }
}

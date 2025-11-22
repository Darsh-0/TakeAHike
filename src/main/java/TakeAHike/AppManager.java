package TakeAHike;

import TakeAHike.Controllers.ScreenNavigator;
import TakeAHike.Data.Database;
import TakeAHike.Services.TranslatorText;
import TakeAHike.Data.User;

/**
 * This class acts as the central application coordinator
 */
public class AppManager {

    private final ScreenNavigator navigator;
    private final TranslatorText translator;
    private User user;
    private String search;
    private final Database database;

    private boolean translatedIntoMaori;
    String dbPath = System.getProperty("user.dir") + "/trailDatabase.db";
    private final String url = "jdbc:sqlite:" + dbPath;
    private String tableName;

    /**
     * Constructor for app manager
     * @param navigator to switch between screens
     * @param translator to translate texts
     */
    public AppManager(ScreenNavigator navigator, TranslatorText translator) {
        this.navigator = navigator;
        this.translator = translator;
        database = new Database(url, false);
        translatedIntoMaori = false;
        tableName = "trails";
    }

    public ScreenNavigator getNavigator() {
        return navigator;
    }
    public TranslatorText getTranslator() {
        return translator;
    }
    public String getSearch() {
        return search;
    }
    public void setSearch(String search) {
        this.search = search;
    }
    public Database getDatabase() {
        return database;
    }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user;}
    public String getTableName() { return tableName; }
    public Boolean getTranslatedIntoMaori() {
        return translatedIntoMaori;
    }

    /**
     * sets the translated boolean and stores correct table name to retrieve data from
     */
    public void translateButtonClicked() {
        this.translatedIntoMaori = !this.translatedIntoMaori;

        // setting the table to be used
        if (this.translatedIntoMaori){
            this.tableName = "maoriTrails";
        } else {
            this.tableName = "trails";
        }

        navigator.getMainScreenController().setTexts(translatedIntoMaori);

    }

}

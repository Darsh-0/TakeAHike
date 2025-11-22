package TakeAHike.Data;

import TakeAHike.Services.PasswordHasher;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.sql.*;

/**
 * The Database class handles the creation, connection, and initialization of
 * an SQLite database for the application. It provides methods to connect to
 * the database, run SQL commands, create default tables, and optionally
 * preload trail data from CSV files.
 */
public class Database {
    private static final Logger log = LogManager.getLogger("seng202");
    private final String url;
    private final TrailDAO trailDAO = new TrailDAO(this);

    /**
     * initialises database and creates the database if it doesn't exist already
     */
    public Database(String url, boolean skipDataLoad) {
        this.url = url;
        if(!checkDatabaseExists(url)) {
            createDatabaseFile(url);
            createDefaultTables();
            if (!skipDataLoad) {
                trailDAO.addTrailsFromCSV("trails.csv", "maoriTrails.csv"); //add initial data
                UserDAO userDAO = new UserDAO(this);
                PasswordHasher passwordHasher = new PasswordHasher();
                userDAO.addUser(new User(1, "System", "Password", passwordHasher.generateSalt(), false));
                ReviewDAO reviewDAO = new ReviewDAO(this);
                reviewDAO.addReview(new Review(1, "701671", "Kātiki is an important place for Ngāi Tahu. It’s where the pā Te Raki-a-Hineātea once stood and where a big battle between the ancestors Taoka and Tāwhaki-te-raki took place. The story of that fight is still remembered as part of local Māori history and whakapapa.", null, true, null, 5, 1 ));
                reviewDAO.addReview(new Review(1, "702050", "Lake Māhinapua is a sacred Māori site with a rich history. Over 200 years ago, a major battle took place here. Later, from 1914 to 1957, a tram line carried logged trees to the Mananui Mill at the western end of the walk.", null, true, null, 5, 1 ));
                reviewDAO.addReview(new Review(1, "701492", "On this trail you can find Cape Brett. For the first Maori arriving in Aotearoa, the light reflecting off these cliffs helped guide their waka to a safe landfall. I highly recommend going on this track!", null, true, null, 5, 1 ));

            }
        }
    }

    /**
     * Check that a database exists in the expected location
     * @param url expected location to check for database
     * @return True if database exists else false
     */
    private boolean checkDatabaseExists(String url) {
        if (!url.startsWith("jdbc:sqlite:")) {
            throw new IllegalArgumentException("Invalid SQLite URL: " + url);
        }
        String path = url.substring("jdbc:sqlite:".length());
        File f = new File(path);
        return f.exists() && !f.isDirectory();
    }
    /**
     * Connect to the database
     * @return database connection
     */
    public Connection connect(){
        Connection conn = null;
        try {
            conn = DriverManager.getConnection(this.url);
        } catch (SQLException e) {
            log.error(e.getMessage());
        }
        return conn;
    }

    /**
     * This runs a sql command without returning any data
     * @param sql proompt
     */
    public void runSql(String sql) {
        try (Connection conn = this.connect();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            log.error(e.getMessage());
        }
    }

    /**
     * Create a database file
     */
    private void createDatabaseFile(String url){
        try (Connection conn = DriverManager.getConnection(url)) {
            if (conn != null) {
                DatabaseMetaData meta = conn.getMetaData();
                log.debug("The driver name is {}", meta.getDriverName());
                log.debug("A new database has been created.");
            }
        } catch (SQLException e) {
            log.error(e.getMessage());
        }
    }

    /**
     * initialises default trail, maori translation and review tables and loads initial data from a csv
     */
    public void createDefaultTables(){
        System.out.println("Creating default tables...");
        runSql("Create Table IF NOT EXISTS trails " +
                "(id INTEGER PRIMARY KEY autoincrement," +
                " name TEXT NOT NULL," +
                " description TEXT," +
                " difficulty TEXT," +
                " duration REAL," +
                " image TEXT," +
                " webpage TEXT," +
                " distance REAL," +
                " latitude REAL," +
                " longitude REAL," +
                " elevation REAL," +
                " region TEXT, " +
                " durationString TEXT);");
        runSql("Create Table IF NOT EXISTS maoriTrails " +
                "(id INTEGER PRIMARY KEY autoincrement," +
                " name TEXT NOT NULL," +
                " description TEXT," +
                " difficulty TEXT," +
                " duration INTEGER," +
                " image TEXT," +
                " webpage TEXT," +
                " distance REAL," +
                " latitude REAL," +
                " longitude REAL," +
                " elevation REAL," +
                " region TEXT," +
                " durationString TEXT);");

        runSql("Create Table IF NOT EXISTS reviews " +
                "(id INTEGER PRIMARY KEY autoincrement," +
                " review TEXT NOT NULL," +
                " translation TEXT," +
                " isCultural BOOLEAN NOT NULL," +
                " images TEXT," +
                " trailID INTEGER references trails(id)," +
                "rating INTEGER NOT NULL DEFAULT 0," +
                "userId INTEGER REFERENCES user(id)" +
                ");");

        runSql("Create Table IF NOT EXISTS user "+
                "(id INTEGER PRIMARY KEY AUTOINCREMENT,"+
                " username TEXT UNIQUE NOT NULL,"+
                " password_hash VARCHAR(88) NOT NULL,"+
                " salt VARCHAR(24) NOT NULL,"+
                " parentalPassword BOOLEAN NOT NULL DEFAULT 0);");

        runSql("CREATE TABLE IF NOT EXISTS deleted_trails (" +
                "userId INTEGER REFERENCES user(id)," +
                "trailId INTEGER REFERENCES trails(id)," +
                "PRIMARY KEY (userId, trailId)" +
                ");");

        runSql("Create Table IF NOT EXISTS wishlist " +
                "(userId TEXT REFERENCES user(id),"+
                " trailId INTEGER REFERENCES trails(id));");
    }
}

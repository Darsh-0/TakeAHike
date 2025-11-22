package TakeAHike.Data;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DataManagerTest {

    private DataManager dataManager;
    private List<Trail> trails;

    @BeforeEach
    void setUp() {
        dataManager = new DataManager();

        // Use the constructor with full params
        Trail t1 = new Trail("1", "Trail1", "description", "difficulty", 1,
                "url", "url", 1.0, 1.0, 1.0, 1.0, "region", "time");

        Trail t2 = new Trail("2", "Trail2", "description", "difficulty", 1,
                "url", "url", 1.0, 1.0, 1.0, 1.0, "region", "time");

        Trail t3 = new Trail("3", "Trail3", "description", "difficulty", 1,
                "url", "url", 1.0, 1.0, 1.0, 1.0, "region", "time");

        trails = List.of(t1, t2, t3);
    }
    @Test
    void getTrailsTest() {
        List <Trail> result = dataManager.loadFileAsTrails("test.csv");
        for (int i = 0; i < trails.size(); i++) {
            assertEquals(trails.get(i), result.get(i));
        }
    }

}

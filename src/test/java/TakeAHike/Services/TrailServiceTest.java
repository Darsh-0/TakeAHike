package TakeAHike.Services;

import com.esri.arcgisruntime.geometry.Point;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class TrailServiceTest {
    private TrailService trailService = new TrailService();

    @Test
    public void getDurationTest() {
        assertEquals(8885, trailService.getDuration(5, 4, 6));
        assertEquals(8880, trailService.getDuration(0, 4, 6));
        assertEquals(240, trailService.getDuration(0, 4, 0));
    }

    @Test
    public void errorMessageTest() {
        assertNull(trailService.errorMessage(false, "name", "Description", "difficulty", 5.0, 2, 3, 0, new Point( 172, -43.2)));
        assertEquals("The data you entered is not valid: \nPlease enter a name with at least 5 characters;\n",trailService.errorMessage(false, "n", "Description", "difficulty", 5.0, 2, 3, 0, new Point( 172, -43.2)));
        assertEquals("The data you entered is not valid: \nPlease enter a name with at least 5 characters;\nPlease select a location on the map;\n",trailService.errorMessage(false, "n", "Description", "difficulty", 5.0, 2, 3, 0, new Point( 43, 172)));
        assertEquals("The data you entered is not valid: \nPlease enter a name with at least 5 characters;\nPlease select a location on the map;\n",trailService.errorMessage(false, "n", "Description", "difficulty", 5.0, 2, 3, 0, null));

    }
}

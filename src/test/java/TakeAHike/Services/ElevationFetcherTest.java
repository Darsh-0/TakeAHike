package TakeAHike.Services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ElevationFetcherIntegrationTest {
    @BeforeEach
    void waitBeforeTest() throws InterruptedException {
        Thread.sleep(1000); // wait 1 second (1000 milliseconds)
    }
    @Test
    void testlocation1() {
        Double elevation = ElevationFetcher.getElevation(-39.95625006, 176.0153962);
        assertNotNull(elevation);
        assertEquals(736, elevation.intValue()); // expected 736m
    }

    @Test
    void testlocation2() {
        Double elevation = ElevationFetcher.getElevation(-45.87447281, 170.6999479);
        assertNotNull(elevation);
        assertEquals(9, elevation.intValue()); // expected 9m
    }

    @Test
    void testZeroZero() {
        Double elevation = ElevationFetcher.getElevation(0, 0);
        assertNull(elevation, "Elevation should be null when no data exists");
    }
}

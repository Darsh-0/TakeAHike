package TakeAHike.Services;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RegionFetcherTest {

    @Test
    void testChristchurchRegion() {
        String region = RegionFetcher.getRegion(-43.517764, 172.598397); // Christchurch
        assertEquals("Canterbury", region, "Expected region for Christchurch");
    }

    @Test
    void testAucklandRegion() {
        String region = RegionFetcher.getRegion(-36.869320, 174.761276); // Auckland
        assertTrue(region.contains("Auckland"), "Expected Auckland region but got: " + region);
    }

    @Test
    void testWellingtonRegion() {
        String region = RegionFetcher.getRegion(-41.262507, 174.775735); // Wellington
        assertTrue(region.contains("Wellington"), "Expected Wellington region but got: " + region);
    }

    @Test
    void testNothingRegion() {
        String region = RegionFetcher.getRegion(0, 0); // Wellington
        assertTrue(region == null, "Expected 'null' region but got: " + region);
    }
}

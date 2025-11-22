package TakeAHike.Services;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class NZTMConverterTest {

    @Test
    void testKnownPointWellington() {
        // NZTM2000 coordinates for Wellington
        double x = 1740000.0;
        double y = 5420000.0;

        double[] latLon = NZTMConverter.nztm2000ToLatLon(x, y);

        // should be approximate coordinates of Wellington -41.28, 174.77
        assertEquals(-41.3, latLon[0], 0.2, "Latitude should be close to Wellington");
        assertEquals(174.8, latLon[1], 0.2, "Longitude should be close to Wellington");
    }

    @Test
    void testKnownPointAuckland() {
        // NZTM2000 coordinates for Auckland
        double x = 1750000.0;
        double y = 5920000.0;

        double[] latLon = NZTMConverter.nztm2000ToLatLon(x, y);

        // should be approximate coordinates of Auckland -36.85, 174.76
        assertEquals(-36.9, latLon[0], 0.2, "Latitude should be close to Auckland");
        assertEquals(174.8, latLon[1], 0.2, "Longitude should be close to Auckland");
    }

    @Test
    void testKnownPointChristchurch() {
        // NZTM2000 coordinates for Christchurch
        double x = 1570000.0;
        double y = 5180000.0;

        double[] latLon = NZTMConverter.nztm2000ToLatLon(x, y);

        // should get approximate coordinates of Christchurch -43.53, 172.63
        assertEquals(-43.5, latLon[0], 0.1, "Latitude should be close to Christchurch");
        assertEquals(172.6, latLon[1], 0.1, "Longitude should be close to Christchurch");
    }

    @Test
    void testOriginShifted() {
        double x = 1600000.0;
        double y = 10000000.0;

        double[] latLon = NZTMConverter.nztm2000ToLatLon(x, y);

        assertTrue(latLon[1] > 172 && latLon[1] < 174, "Longitude should be near central meridian");
    }

    @Test
    void testSymmetryNorthVsSouth() {
        double[] north = NZTMConverter.nztm2000ToLatLon(1600000.0, 6000000.0);
        double[] south = NZTMConverter.nztm2000ToLatLon(1600000.0, 4000000.0);

        assertNotEquals(north[0], south[0], "Latitudes should differ for north vs south points");
    }
}

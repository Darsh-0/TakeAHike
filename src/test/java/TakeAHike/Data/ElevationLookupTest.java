package TakeAHike.Data;

import TakeAHike.Services.ElevationLookup;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ElevationLookupTest {

    @Test
    public void testGetElevation_noFile_returnsNull() {
        // Coordinates outside known HGT files
        double lat = 0.0;
        double lon = 0.0;

        Integer elevation = ElevationLookup.getElevation(lat, lon);

        assertNull(elevation, "Elevation should be null if HGT file not found");
    }
}

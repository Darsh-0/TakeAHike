package TakeAHike.Services;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/**
 * Provides elevation data for a given latitude and longitude using local HGT files.
 * Reads SRTM HGT files to return the elevation in meters, or null if the data is missing
 * or the file cannot be found.
 */
public class ElevationLookup {

    private static final int SIZE = 3601; // SRTM-1 resolution
    private static final int NO_DATA = -32768;

    /**
     * Get elevation for given latitude and longitude using HGT files.
     *
     * @param lat   Latitude in decimal degrees
     * @param lon   Longitude in decimal degrees
     * @return Elevation in meters, or null if file not found or data missing
     */
    public static Integer getElevation(double lat, double lon) {
        String hgtFolder = "src/main/resources/Data/SHPfile/NZDEM-HGT-30-master/HGT";
        String hgtFileName = getHgtFileName(lat, lon);
        File hgtFile = new File(hgtFolder, hgtFileName);

        try (FileInputStream fis = new FileInputStream(hgtFile)) {
            int latBase = (int) Math.floor(lat);
            int lonBase = (int) Math.floor(lon);

            double latFraction = lat - latBase;
            double lonFraction = lon - lonBase;

            int row = (int) Math.round((1.0 - latFraction) * (SIZE - 1));
            int col = (int) Math.round(lonFraction * (SIZE - 1));


            int index = (row * SIZE + col) * 2;

            byte[] buffer = new byte[2];
            fis.skip(index);

            int bytesRead = fis.read(buffer);

            if (bytesRead != 2) {
                System.err.println("Could not read elevation data at index: " + index);
                return null;
            }

            ByteBuffer bb = ByteBuffer.wrap(buffer);
            bb.order(ByteOrder.BIG_ENDIAN);
            short elevation = bb.getShort();

            if (elevation == NO_DATA) return null;
            return (int) elevation;

        } catch (IOException e) {
            System.err.println("Error reading HGT file: " + e.getMessage());
            return null;
        }
    }

    private static String getHgtFileName(double lat, double lon) {
        String ns = lat >= 0 ? "N" : "S";
        String ew = lon >= 0 ? "E" : "W";
        int latInt = (int) Math.abs(Math.floor(lat));
        int lonInt = (int) Math.abs(Math.floor(lon));
        return String.format("%s%02d%s%03d.hgt", ns, latInt, ew, lonInt);
    }

}

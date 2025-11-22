package TakeAHike.Data;
import java.io.*;
import java.util.*;
import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvValidationException;

/**
 * The DataManager class handles reading and processing data files.
 * Currently, it supports loading trail data from CSV files and converting them into Trail objects.
 */
public class DataManager {

    /**
     * @param filename the name of the file that is to be read
     * @return a list of Trail objects
     */
    public List<Trail> loadFileAsTrails(String filename) {
        String[] parts;
        List<Trail> trails = new ArrayList<>();
        InputStream is = DataManager.class.getClassLoader().getResourceAsStream(filename);
        System.out.println(DataManager.class.getClassLoader().getResourceAsStream(filename));
        if (is == null) {
            throw new IllegalArgumentException("File not found on classpath: " + filename);
        }

        try (CSVReader cr = new CSVReader(new InputStreamReader(is))) {
            parts = cr.readNext(); // skip header
            while ((parts = cr.readNext()) != null) {
                if (parts.length > 14) { // ensure valid line
                    Trail trail;
                    Integer duration;
                    Double elevation;
                    try {
                        duration = Integer.parseInt(parts[4]);
                    } catch (NumberFormatException e) {
                        duration = null;
                    }
                    try {
                        elevation = Double.parseDouble(parts[12]);
                    } catch (NumberFormatException e) {
                        elevation = null;
                    }
                    trail = new Trail(parts[0], parts[1], parts[2], parts[3], duration, parts[6], parts[7], Double.parseDouble(parts[9]) / 1000, Double.parseDouble(parts[10]), Double.parseDouble(parts[11]), elevation, parts[13], parts[14]);

                    trails.add(trail);
                }
            }
        } catch (IOException | CsvValidationException e) {
            e.printStackTrace();
        }
        return trails;
    }


}



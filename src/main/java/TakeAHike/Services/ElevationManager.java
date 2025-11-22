package TakeAHike.Services;

import com.esri.arcgisruntime.data.Feature;
import com.esri.arcgisruntime.data.QueryParameters;
import com.esri.arcgisruntime.data.ShapefileFeatureTable;
import com.esri.arcgisruntime.geometry.Geometry;
import com.esri.arcgisruntime.geometry.ImmutablePart;
import com.esri.arcgisruntime.geometry.Point;
import com.esri.arcgisruntime.geometry.Polyline;
import com.esri.arcgisruntime.loadable.LoadStatus;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.CountDownLatch;

/**
 * Utility class for retrieving geometries and elevations from trail shapefiles.
 * Provides methods to get a feature's geometry by Object ID and to extract
 * elevations along a polyline trail using NZTM coordinates.
 */
public class ElevationManager {
    private static final ElevationLookup elevationLookup = new ElevationLookup();
    /**
     * Finds the geometry of a feature by Object ID_ in the shapefile.
     * @param shapefilePath full path to the .shp file
     * @param objectId the Object ID value to search for (assuming integer here)
     * @return Geometry of the matched feature or null if not found or error
     */
    public static Geometry getGeometryByObjectId(String shapefilePath, int objectId) {
        File file = new File(shapefilePath);
        if (!file.exists()) {
            System.err.println("Shapefile does not exist: " + shapefilePath);
            return null;
        }

        ShapefileFeatureTable shapefileFeatureTable = new ShapefileFeatureTable(shapefilePath);
        shapefileFeatureTable.loadAsync();

        // Wait for load to complete (simplified sync wait using CountDownLatch)
        CountDownLatch latch = new CountDownLatch(1);
        final Geometry[] resultGeometry = new Geometry[1];
        final boolean[] found = {false};

        shapefileFeatureTable.addDoneLoadingListener(() -> {
            if (shapefileFeatureTable.getLoadStatus() == LoadStatus.LOADED) {
                QueryParameters query = new QueryParameters();
                String whereClause = "\"Object ID_\" = " + objectId;
                query.setWhereClause(whereClause);

                try {
                    Iterable<Feature> features = shapefileFeatureTable.queryFeaturesAsync(query).get();
                    for (Feature feature : features) {
                        resultGeometry[0] = feature.getGeometry();
                        found[0] = true;
                        break;
                    }
                } catch (InterruptedException | ExecutionException e) {
                    System.err.println("Error querying shapefile: " + e.getMessage());
                }
            }
            latch.countDown();
        });

        try {
            latch.await(); // Wait for loading and query to finish
        } catch (InterruptedException e) {
            System.err.println("Interrupted while waiting: " + e.getMessage());
        }

        if (!found[0]) {
            return null;
        }

        return resultGeometry[0];
    }

    public static List<Double> getElevations(String shppath, int trailID) {
        Geometry geometry = getGeometryByObjectId(shppath, trailID);

        if (geometry == null) {
            return new ArrayList<>();
        }

        if (!(geometry instanceof Polyline)) {
            return new ArrayList<>();
        }

        Polyline polyline = (Polyline) geometry;
        List<Double> elevations = new ArrayList<>();

        for (ImmutablePart part : polyline.getParts()) {
            for (Point point : part.getPoints()) {
                double[] latLon = NZTMConverter.nztm2000ToLatLon(point.getX(), point.getY());
                double lat = latLon[0];
                double lon = latLon[1];

                double elevation = elevationLookup.getElevation(lat, lon);
                elevations.add(elevation);
            }
        }

        return elevations;
    }

}

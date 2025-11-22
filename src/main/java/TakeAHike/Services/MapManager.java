package TakeAHike.Services;

import TakeAHike.AppManager;
import TakeAHike.Data.Database;
import TakeAHike.Data.Trail;
import TakeAHike.Data.TrailDAO;
import com.esri.arcgisruntime.ArcGISRuntimeEnvironment;
import com.esri.arcgisruntime.geometry.Envelope;
import com.esri.arcgisruntime.geometry.Point;
import com.esri.arcgisruntime.geometry.SpatialReferences;
import com.esri.arcgisruntime.loadable.LoadStatus;
import com.esri.arcgisruntime.mapping.ArcGISMap;
import com.esri.arcgisruntime.mapping.BasemapStyle;
import com.esri.arcgisruntime.mapping.Viewpoint;
import com.esri.arcgisruntime.mapping.view.Graphic;
import com.esri.arcgisruntime.mapping.view.GraphicsOverlay;
import com.esri.arcgisruntime.mapping.view.MapView;
import com.esri.arcgisruntime.symbology.SimpleLineSymbol;
import com.esri.arcgisruntime.symbology.SimpleMarkerSymbol;
import com.esri.arcgisruntime.concurrent.ListenableFuture;
import com.esri.arcgisruntime.mapping.view.IdentifyGraphicsOverlayResult;

import javafx.scene.layout.AnchorPane;
import javafx.scene.paint.Color;
import javafx.geometry.Point2D;

import java.util.HashMap;
import java.util.Map;

/**
 * This class handles the MapView
 */
public class MapManager {
    private final AppManager appManager;

    private final MapView mapView;
    private final GraphicsOverlay graphicsOverlay;
    private float currentMarkerSize = -1;

    private final Database database;
    private final TrailDAO trailDAO;

    private final Map<String, Graphic> graphicsById = new HashMap<>();
    private final Map<Graphic, Color> selectedGraphic = new HashMap<>();

    private Graphic tempPointGraphic = null;

    public MapManager(AppManager appManager) {
        this.appManager = appManager;
        database = appManager.getDatabase();
        trailDAO = new TrailDAO(database);
        // TODO: move API key into env/config later
        ArcGISRuntimeEnvironment.setApiKey("AAPTxy8BH1VEsoebNVZXo8HurJiq83uOj2QT8DR84bsL5xSPxsfbxrSo3mcWGeO1AW-8sG_0LRQZuTm9-cNUBptoYeS0lRDPaqacF0teQ9ZhIIhbz-VnYVH4qOnL6zgX8utkQqvFJmRGv5siiaJmC1Pg3aqPdyepvnQQEYFhjl9xiDuZ6RVw0BDEswlGeLfSAbUt5CzOLFWFN3ZaPwl9Y3E8qrEXzuReiflk9FrIyhTWz-Y.AT1_OEmSa60O");

        mapView = new MapView();
        ArcGISMap map = new ArcGISMap(BasemapStyle.ARCGIS_TOPOGRAPHIC);
        mapView.setMap(map);

        // center on NZ
        Point nzCenter = new Point(174.885971, -40.900557, SpatialReferences.getWgs84());
        mapView.setViewpoint(new Viewpoint(nzCenter, 30_000_000));

        // Lock to NZ bounding box
        Envelope nzEnvelope = new Envelope(166.0, -47.5, 179.0, -34.0, SpatialReferences.getWgs84());
        map.setMaxExtent(nzEnvelope);

        //Create overlay for graphics (points, lines, polygons)
        graphicsOverlay = new GraphicsOverlay();
        mapView.getGraphicsOverlays().add(graphicsOverlay);

        // Adding points
        Map<Integer, Map<String, Object>> trailCoords = trailDAO.getTrailCoordinates();
        addPoints(trailCoords);
        mapView.addViewpointChangedListener(event -> updateMarkerSizes());
    }

    public MapView getMapView() {
        return mapView;
    }

    /**
     * This method attaches the map to the container given
     * @param container the AnchorPane the map is attached to
     */
    public void attachToContainer(AnchorPane container) {
        AnchorPane.setTopAnchor(mapView, 0.0);
        AnchorPane.setBottomAnchor(mapView, 0.0);
        AnchorPane.setLeftAnchor(mapView, 0.0);
        AnchorPane.setRightAnchor(mapView, 0.0);

        if (!container.getChildren().contains(mapView)) {
            container.getChildren().add(mapView);
        }
    }

    /**
     * Adds the Points to the map, Changes the colour based on Difficulty and sets an ID.
     */
    public void addPoints(Map<Integer, Map<String, Object>> pointsMap) {
        SimpleLineSymbol outline = new SimpleLineSymbol(SimpleLineSymbol.Style.SOLID, Color.WHITE, 1.5f);

        for (Map.Entry<Integer, Map<String, Object>> entry : pointsMap.entrySet()) {
            Map<String, Object> data = entry.getValue();
            Point point = (Point) data.get("location");
            String difficulty = (String) data.get("difficulty");
            int id = entry.getKey();

            SimpleMarkerSymbol markerSymbol;
            if (difficulty.contains("Easy") || difficulty.contains("Easiest")) {
                markerSymbol = new SimpleMarkerSymbol(SimpleMarkerSymbol.Style.CIRCLE, Color.GREEN, 3.0f);
            } else if (difficulty.contains("Intermediate")) {
                markerSymbol = new SimpleMarkerSymbol(SimpleMarkerSymbol.Style.CIRCLE, Color.ORANGE, 3.0f);
            } else {
                markerSymbol = new SimpleMarkerSymbol(SimpleMarkerSymbol.Style.CIRCLE, Color.RED, 3.0f);
            }
            markerSymbol.setOutline(outline);

            Graphic graphic = new Graphic(point, markerSymbol);
            graphic.getAttributes().put("id", id);

            graphicsOverlay.getGraphics().add(graphic);
            graphicsById.put(String.valueOf(id), graphic); // store for quick lookup
        }
    }
    /**
     * When point is clicked then highlight that point by making it blue
     */
    public void selectedPoint(String id) {
        if (!selectedGraphic.isEmpty()) {
            Graphic prevGraphic = selectedGraphic.keySet().iterator().next();
            Color originalColor = selectedGraphic.get(prevGraphic);
            if (prevGraphic.getSymbol() instanceof SimpleMarkerSymbol) {
                ((SimpleMarkerSymbol) prevGraphic.getSymbol()).setColor(originalColor);
            }
            selectedGraphic.clear();
        }

        Graphic graphic = graphicsById.get(id);
        if (graphic != null && graphic.getSymbol() instanceof SimpleMarkerSymbol) {
            Color originalColor = ((SimpleMarkerSymbol) graphic.getSymbol()).getColor();
            selectedGraphic.put(graphic, originalColor);
            ((SimpleMarkerSymbol) graphic.getSymbol()).setColor(Color.BLUE);
        }
    }


    /**
     * Determines where the user clicked on the map and determines if there is a point there, if so then call select point function
     */
    public void getTrailAtPoint(Point2D clickPoint, java.util.function.Consumer<Trail> callback) {
        ListenableFuture<IdentifyGraphicsOverlayResult> future = mapView.identifyGraphicsOverlayAsync(graphicsOverlay, clickPoint, 0, false, 1);

        future.addDoneListener(() -> {
            try {
                IdentifyGraphicsOverlayResult result = future.get();
                if (!result.getGraphics().isEmpty()) {
                    String id = String.valueOf(result.getGraphics().get(0).getAttributes().get("id"));
                    Trail current = trailDAO.getTrail(appManager.getTableName(), id, appManager.getUser().getId(), false);
                    selectedPoint(id);
                    callback.accept(current);
                } else {
                    callback.accept(null);
                }
            } catch (Exception e) {
                e.printStackTrace();
                callback.accept(null);
            }
        });
    }
    /**
     * When user zooms in and out, the points will scale
     */
    private void updateMarkerSizes() {
        double scale = mapView.getMapScale();
        float newSize;

        if (scale < 500_000) {
            newSize = 20.0f;
        } else if (scale < 2_000_000) {
            newSize = 10.0f;
        } else {
            newSize = 5.0f;
        }

        if (newSize != currentMarkerSize) {
            currentMarkerSize = newSize;

            for (Graphic graphic : graphicsOverlay.getGraphics()) {
                if (graphic.getSymbol() instanceof SimpleMarkerSymbol) {
                    SimpleMarkerSymbol oldSymbol = (SimpleMarkerSymbol) graphic.getSymbol();
                    SimpleMarkerSymbol newSymbol = new SimpleMarkerSymbol(
                            oldSymbol.getStyle(),
                            oldSymbol.getColor(),
                            newSize
                    );
                    newSymbol.setOutline(oldSymbol.getOutline());
                    graphic.setSymbol(newSymbol);
                }
            }
        }
    }
    /**
     * Zooms in on a certain point on the map
     * @param id String id of point that wil be zoomed in on
     */
    public Trail zoomOnTrail(String id) {

        Trail trail = trailDAO.getTrail(appManager.getTableName(), id, appManager.getUser().getId(), false);
        Point nzCenter = new Point(trail.getLongitude(), trail.getLatitude(), SpatialReferences.getWgs84());

        ArcGISMap map = mapView.getMap();
        map.addDoneLoadingListener(() -> {
            if (map.getLoadStatus() == LoadStatus.LOADED) {
                mapView.setViewpointAsync(new Viewpoint(nzCenter, 10_000), 2.0f);
            }
        });
        selectedPoint(id);
        return trail;
    }

    /** Clear all points */
    public void clearPoints() {
        graphicsOverlay.getGraphics().clear();
    }

    /**
     * When adding a new trail, this function is called to show where user clicked
     */
    public void addTempPoint(double lat, double lon) {
        // Remove previous temp point if exists
        if (tempPointGraphic != null) {
            graphicsOverlay.getGraphics().remove(tempPointGraphic);
            tempPointGraphic = null;
        }

        // Create a blue marker with white outline
        SimpleLineSymbol outline = new SimpleLineSymbol(SimpleLineSymbol.Style.SOLID, Color.WHITE, 1.5f);
        SimpleMarkerSymbol blueMarker = new SimpleMarkerSymbol(SimpleMarkerSymbol.Style.CIRCLE, Color.BLUE, 10.0f);
        blueMarker.setOutline(outline);

        Point point = new Point(lon, lat, SpatialReferences.getWgs84());
        tempPointGraphic = new Graphic(point, blueMarker);

        // Add to overlay
        graphicsOverlay.getGraphics().add(tempPointGraphic);
    }
    /**
     * Deletes map
     */
    public void dispose() {
        if (mapView != null) {
            mapView.dispose();
        }
    }
}

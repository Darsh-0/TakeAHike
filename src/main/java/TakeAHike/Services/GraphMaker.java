package TakeAHike.Services;

import javafx.scene.chart.LineChart;
import javafx.scene.chart.XYChart;
import java.util.List;

public class GraphMaker {

    /**
     * Plots elevation data on the given LineChart.
     * Assumes the xAxis of the chart is a CategoryAxis (strings).
     *
     * @param chart The LineChart to plot on.
     */
    public static void plotElevation(LineChart<String, Number> chart, int trailID, double totalDistanceMeters) {
        // Clear any existing data
        chart.getData().clear();

        String shppath = "src/main/resources/Data/SHPfile/Files/DOC_Tracks_with_ObjectID.shp";
        List<Double> elevations = ElevationManager.getElevations(shppath, trailID);




        // Create a new data series
        XYChart.Series<String, Number> series = new XYChart.Series<>();

        // Distance between points (assuming even spacing along the trail)
        int numPoints = elevations.size();
        double interval = (numPoints > 1) ? totalDistanceMeters / (numPoints - 1) : 0;

        // Add elevation data points to series
        for (int i = 0; i < numPoints; i++) {
            double distanceAtPoint = i * interval;
            String xValue = String.format("%.1f", distanceAtPoint);  // Label x-axis with distance in meters
            Number elevation = elevations.get(i);
            series.getData().add(new XYChart.Data<>(xValue, elevation));
        }

        // Add the series to the chart
        chart.setLegendVisible(false);
        chart.getData().add(series);
    }
}

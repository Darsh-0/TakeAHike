package TakeAHike.Controllers;
import TakeAHike.AppManager;
import TakeAHike.Data.TrailDAO;
import TakeAHike.Services.TranslatorText;
import javafx.animation.ScaleTransition;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import TakeAHike.Data.Trail;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.util.Duration;
import javafx.scene.image.ImageView;
import org.controlsfx.control.*;

import java.util.*;

/**
 * Controller for the Search Screen.
 * <p>
 * This screen allows users to search and filter trails using keywords, difficulty,
 * distance, duration, or age-based presets. It retrieves trail data from the database
 * and updates the UI accordingly.
 */
public class SearchScreenController extends ScreenController {
    private List<Trail> allTrails;
    private List<Trail> displayedTrails;
    private TrailDAO trailDAO;
    ObservableList<String> items;
    ObservableList<String> regions;
    Boolean translatedIntoMaori = getAppManager().getTranslatedIntoMaori();
    private final HashMap<String, String> sortMap = new HashMap<>();


    /**
     * Controller for the Search Screen.
     * <p>
     * This screen allows users to search and filter trails using keywords, difficulty,
     * distance, duration, or age-based presets. It retrieves trail data from the database
     * and updates the UI accordingly.
     */
    public SearchScreenController(AppManager appManager) {
        super(appManager);
    }

    /**
     * @return the path to the FXML file used for this screen
     */
    @Override
    protected String getFxmlFile() {
        return "/fxml/SearchScreen2.fxml";
    }

    /**
     * @return the title of the Search Screen
     */
    @Override
    protected String getTitle() {
        return "Search Screen";
    }

    // UI Components
    @FXML private TextField searchBar;
    @FXML private Button searchButton;
    @FXML private Button homeButton;
    @FXML private ListView<Trail> dataListView;
    @FXML private CheckComboBox<String> difficulty;
    @FXML private Button clearButton;
    @FXML private RangeSlider distanceSlider;
    @FXML private RangeSlider durationSlider;
    @FXML private ComboBox<String> durationUnit;
    @FXML private ComboBox<String> kidAges;
    @FXML private Label distanceLabel;
    @FXML private Label durationLabel;
    @FXML private CheckComboBox<String> regionBox;
    @FXML private Label regionLabel;
    @FXML private Label difficultyLabel;
    @FXML private Label childrenLabel;
    @FXML private ComboBox<String> sortBox;
    @FXML private ListView<String> sortListView;
    @FXML private ImageView logo;
    @FXML private Label listLabel;
    @FXML private ComboBox<String> sortOrderBox;
    @FXML private Button sortButton;
    @FXML private Tab filterTab;
    @FXML private Tab sortTab;

    /**
     * Initializes the UI components and sets up event handlers.
     * Loads trails, sets up sliders, comboboxes, buttons, and kid presets.
     */
    @FXML
    public void initialize() {
        setTexts(getAppManager().getTranslatedIntoMaori());
        setToolTips();
        trailDAO =  new TrailDAO(getAppManager().getDatabase());

        // Load all trails
        loadTrails();

        // Apply previous search if set
        if (getAppManager().getSearch() != null) {
            searchData(getAppManager().getSearch());
            searchBar.setText(getAppManager().getSearch());
            getAppManager().setSearch(null);
        }

        // Button actions
        homeButton.setOnAction(event -> getAppManager().getNavigator().launchMainScreen(getAppManager()));
        clearButton.setOnAction(event -> clear());
        searchButton.setOnAction(event -> applyAllFilters());
        searchBar.setOnKeyPressed(event -> {if (searchBar.isFocused()) {applyAllFilters();}});

        // listeners for combo boxes to select all
        difficulty.getCheckModel().getCheckedItems().addListener((ListChangeListener<String>) change ->setDifficulty());

        //initialise fx components for sorting, region filtering and sliders
        initializeSort();
        addRegionListener();
        initializeSliders();

        // List selection handling
        setDataCells();
        dataListView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            int index = dataListView.getSelectionModel().getSelectedIndex();
            if (index >= 0 && index < displayedTrails.size()) {
                Trail selectedTrail = displayedTrails.get(index);
                getAppManager().getNavigator().launchTrailScreen(getAppManager(), selectedTrail.getId(), "SearchScreen");
            }
        });

        // Duration unit action

        durationUnit.setOnAction(event -> setDuration());

        // Kid age presets
        kidAges.setOnAction(event -> setKidAges());

        logo.setOnMouseClicked(event -> getAppManager().getNavigator().launchMainScreen(getAppManager()));

        ScaleTransition scaleUp = new ScaleTransition(Duration.millis(150), logo);
        scaleUp.setToX(1.1);
        scaleUp.setToY(1.1);

        ScaleTransition scaleDown = new ScaleTransition(Duration.millis(150), logo);
        scaleDown.setToX(1.0);
        scaleDown.setToY(1.0);

        logo.setOnMouseEntered(event -> {
            logo.setStyle(
                    "-fx-background-color: linear-gradient(white, #f2f2f2); " +  // Slightly darker gradient
                            "-fx-background-radius: 10; " +
                            "-fx-cursor: hand;"
            );
            scaleUp.playFromStart();
        });

        logo.setOnMouseExited(event -> {
            logo.setStyle(
                    "-fx-background-color: white; " +
                            "-fx-background-radius: 10; " +
                            "-fx-cursor: hand;"
            );
            scaleDown.playFromStart();
        });
    }

    private void setToolTips() {
        durationUnit.setTooltip(new Tooltip(translatedIntoMaori ? TranslatorText.getTranslation("Pick whether you want to filter durations in days, hours or minutes") : "Pick whether you want to filter durations in days, hours or minutes"));
        regionBox.setTooltip(new Tooltip(translatedIntoMaori ? TranslatorText.getTranslation("Select Regions to see trails for - unselect all to deselect all trails, select all to select all trails") : "Select Regions to see trails for - unselect all to deselect all trails, select all to select all trails"));
        clearButton.setTooltip(new Tooltip(translatedIntoMaori ? TranslatorText.getTranslation("Reset all filters") : "Reset all filters"));
        Tooltip.install(difficulty, new Tooltip(translatedIntoMaori ? TranslatorText.getTranslation("Choose how challenging you want your tramp to be - from short, easy walks to more advanced and difficult routes") : "Choose how challenging you want your tramp to be - from short, easy walks to more advanced and difficult routes")
        );kidAges.setTooltip(new Tooltip(translatedIntoMaori ? TranslatorText.getTranslation("Reset all filters") : "Choose the children’s age range for filtering tracks. Tracks suitable for younger kids are also suitable for any older children"));
    }

    /**
     * Initializes the distance and duration sliders with default min/max values,
     * major/minor tick units, block increments, and starting values. It also initializes
     * sliders to update
     * <p>
     * Distance slider: 0–150 km, major tick 15 km
     * Duration slider: 0–12 (Days), major tick 1, minor tick 1
     */
    public void initializeSliders(){
        // distance slider
        distanceSlider.setMin(0);
        distanceSlider.setMax(150);
        distanceSlider.setMajorTickUnit(15);
        distanceSlider.setBlockIncrement(10);
        distanceSlider.setLowValue(0);
        distanceSlider.setHighValue(150);
        distanceSlider.lowValueProperty().addListener((obs, oldVal, newVal) -> {applyAllFilters();});
        distanceSlider.highValueProperty().addListener((obs, oldVal, newVal) -> {applyAllFilters();});


        // duration slider
        durationSlider.setMin(0);
        durationSlider.setMax(12);
        durationSlider.setMajorTickUnit(1);
        durationSlider.setLowValue(0);
        durationSlider.setHighValue(durationSlider.getMax());
        durationSlider.lowValueProperty().addListener((obs, oldVal, newVal) -> {applyAllFilters();});
        durationSlider.highValueProperty().addListener((obs, oldVal, newVal) -> {applyAllFilters();});

    }

    /**
     * Creates region listener so when all is ticked all items become checked and when
     * all is unchecked all items are unselected
     */
    private void addRegionListener() {
        final Boolean[] ignoreChanges = {false};
        regionBox.getCheckModel().getCheckedItems().addListener((ListChangeListener<String>) change -> {
            if (ignoreChanges[0]) {
                return;
            }
            ignoreChanges[0] = true;
            while (change.next()) {
                if (change.wasAdded() && change.getAddedSubList().contains("All") || change.getRemoved().contains("Katoa")) {
                    for (String region : regionBox.getItems()) {
                        regionBox.getCheckModel().check(region);
                    }
                } else if (change.wasRemoved() && (change.getRemoved().contains("All") || change.getRemoved().contains("Katoa"))) {
                    for (String region : regionBox.getItems()) {
                        regionBox.getCheckModel().clearCheck(region);
                    }
                }
            }
            ignoreChanges[0] = false;
            if (new HashSet<>(regionBox.getCheckModel().getCheckedItems()).containsAll(regionBox.getItems())) {
                regionBox.setTitle(getAppManager().getTranslatedIntoMaori() ? TranslatorText.getTranslation("All Regions") : "All Regions");
            } else if (regionBox.getCheckModel().getCheckedItems().isEmpty()) {
                regionBox.setTitle(getAppManager().getTranslatedIntoMaori() ? TranslatorText.getTranslation("No Region Selected") : "No Region Selected");
            } else {
                regionBox.setTitle(String.join(", ",regionBox.getCheckModel().getCheckedItems()));
            }
            applyAllFilters();
        });
    }

    /**
     * Sets up the ListView cells to display Trail information.
     * <p>
     * Each cell shows the trail's name and details. Clicking a cell opens the trail's detail screen.
     * Empty cells are cleared.
     */
    private void setDataCells() {
        dataListView.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Trail trail, boolean empty) {
                super.updateItem(trail, empty);
                if (empty || trail == null) {
                    setGraphic(null);
                    setOnMouseClicked(null);
                } else {
                    GridPane grid = new GridPane();
                    grid.setHgap(10);
                    grid.setVgap(5);
                    // Trail name
                    Label name = new Label(trail.getTrailName());
                    name.setStyle("-fx-font-weight: bold; -fx-font-size: 14;");
                    grid.add(name, 1, 0);
                    // Trail details
                    setTrailDetails(trail, grid);
                    setGraphic(grid);
                    setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
                    setMaxWidth(Double.MAX_VALUE);
                    setGraphic(grid);
                    setOnMouseClicked(event -> {getAppManager().getNavigator().launchTrailScreen(getAppManager(), trail.getId(), "SearchScreen");
                    });
                }
            }
        });
    }

    /**
     * Sets up sorting options and behavior.
     * <p>
     * Initializes sort criteria and order, configures the sort button to add selections,
     * allows removing items from the sort list, and updates the view when the sort list changes.
     */
    private void initializeSort() {
        sortMap.put("Distance - Ascending", "ROUND(distance, 2)");
        sortMap.put("Distance - Descending", "ROUND(distance, 2) DESC");
        sortMap.put("Track Name - Ascending", "name");
        sortMap.put("Track Name - Descending", "name DESC");
        sortMap.put("Duration - Ascending", "duration");
        sortMap.put("Duration - Descending", "duration DESC");
        sortMap.put("Difficulty - Ascending", "difficulty");
        sortMap.put("Difficulty - Descending", "difficulty DESC");
        sortMap.put("Tawhiti - Heke", "ROUND(distance, 2)");
        sortMap.put("Tawhiti - Whakapiki", "ROUND(distance, 2) DESC");
        sortMap.put("Huarahi Ingoa - Heke", "name");
        sortMap.put("Huarahi Ingoa - Whakapiki", "name DESC");
        sortMap.put("Roanga - Heke", "duration");
        sortMap.put("Roanga - Whakapiki", "duration DESC");
        sortMap.put("Uaua - Heke", "difficulty");
        sortMap.put("Uaua - Whakapiki", "difficulty DESC");
        ObservableList<String> maoriSorts = FXCollections.observableArrayList("Tawhiti","Roanga", "Huarahi Ingoa", "Uaua");
        ObservableList<String> sorts = FXCollections.observableArrayList("Distance", "Duration", "Track Name", "Difficulty");
        sortBox.setItems(getAppManager().getTranslatedIntoMaori() ? maoriSorts : sorts);
        ObservableList<String> maoriSortOrders = FXCollections.observableArrayList("Heke", "Whakapiki");
        ObservableList<String> sortOrders = FXCollections.observableArrayList("Ascending", "Descending");
        sortOrderBox.setItems(getAppManager().getTranslatedIntoMaori() ? maoriSortOrders : sortOrders);
        sortOrderBox.getSelectionModel().selectFirst();
        sortButton.setOnAction(event -> {if (!sortListView.getItems().contains(sortBox.getSelectionModel().getSelectedItem() + " - " + sortOrderBox.getSelectionModel().getSelectedItem()) && sortBox.getSelectionModel().getSelectedItem() != null)
                                                        {sortListView.getItems().add(sortBox.getSelectionModel().getSelectedItem() + " - " + sortOrderBox.getSelectionModel().getSelectedItem());}});
        sortListView.setOnMouseClicked(event -> {
            if (sortListView.getSelectionModel().getSelectedItem() != null) {
                sortListView.getItems().remove(sortListView.getSelectionModel().getSelectedItem());
            }
        });
        sortListView.getItems().addListener((ListChangeListener<String>) change -> applyAllFilters());
        sortListView.setCellFactory(lv -> new ListCell<>() {
            private final HBox content = new HBox(10);
            private final Label label = new Label();
            private final Button removeButton = new Button("❌");
            {
                content.getChildren().addAll(label, removeButton);
                removeButton.setOnAction(event -> {
                    String item = getItem();
                    if (item != null) {
                        getListView().getItems().remove(item);
                    }
                });
                content.setAlignment(Pos.CENTER_LEFT);
                removeButton.setStyle("-fx-background-color: transparent; -fx-cursor: hand;");
            }
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    label.setText(item);
                    setGraphic(content);
                }
            }
        });
    }


    /**
     * Configures filters based on the selected kid age range.
     * <p>
     * If no age range is selected, all difficulties and sliders are enabled and reset to full range.
     * If an age range is selected, sliders and difficulty checks are set according to the preset
     * and controls are disabled to prevent manual changes.
     * All filters are applied to update the data after this.
     */
    private void setKidAges() {
        String ageRange = kidAges.getValue();
        String noneText = getAppManager().getTranslatedIntoMaori() ? TranslatorText.getTranslation("None") : "None";
        if (ageRange == null || ageRange.equals(noneText)) {
            for (String item : difficulty.getItems()) {
                difficulty.getCheckModel().check(item);
            }
            distanceSlider.setDisable(false);
            durationSlider.setDisable(false);
            durationUnit.setDisable(false);
            difficulty.setDisable(false);
            distanceSlider.setLowValue(distanceSlider.getMin());
            distanceSlider.setHighValue(distanceSlider.getMax());
            durationUnit.setValue(getAppManager().getTranslatedIntoMaori() ? TranslatorText.getTranslation("Days") : "Days");
            durationSlider.setLowValue(durationSlider.getMin());
            durationSlider.setHighValue(durationSlider.getMax());
            return;
        }
        TrailFilterPreset preset = getAppManager().getTranslatedIntoMaori() ? kidAgePresetsMaori.get(ageRange) : kidAgePresets.get(ageRange);
        if (preset != null) {
            distanceSlider.setLowValue(0);
            distanceSlider.setHighValue(preset.distance);
            durationUnit.setValue(preset.durationUnit);
            durationSlider.setLowValue(0);
            durationSlider.setHighValue(preset.duration);
            for (String item : difficulty.getItems()) {
                difficulty.getCheckModel().clearCheck(item);
            }
            difficulty.getCheckModel().check(getAppManager().getTranslatedIntoMaori() ? TranslatorText.getTranslation("Easiest") : "Easiest");
            difficulty.getCheckModel().check(preset.difficulty);
            distanceSlider.setDisable(true);
            durationSlider.setDisable(true);
            durationUnit.setDisable(true);
            difficulty.setDisable(true);
        }
        applyAllFilters();
    }

    /**
     * This method initializes the sliders with values based on the time units
     */
    private void setDuration() {
        String unit = durationUnit.getValue();
        switch (unit) {
            case "Meneti":
            case "Minutes":
                durationSlider.setMin(0);
                durationSlider.setMax(60);
                durationSlider.setMajorTickUnit(10);
                durationSlider.setMinorTickCount(1);
                break;
            case "Ngā hāora":
            case "Hours":
                durationSlider.setMin(0);
                durationSlider.setMax(24);
                durationSlider.setMajorTickUnit(3);
                durationSlider.setMinorTickCount(0);
                break;
            case "Ngā rā":
            case "Days":
                durationSlider.setMin(0);
                durationSlider.setMax(12);
                durationSlider.setMajorTickUnit(1);
                durationSlider.setMinorTickCount(0);
                break;
        }
        durationSlider.setLowValue(durationSlider.getMin());
        durationSlider.setHighValue(durationSlider.getMax());
        applyAllFilters();
    }

    /**
     * updates the difficulty filter title based on the selected items.
     */
    private void setDifficulty() {
        if (difficulty.getCheckModel().getCheckedItems().containsAll(items)) {
            difficulty.setTitle(getAppManager().getTranslatedIntoMaori() ? TranslatorText.getTranslation("Any Difficulty") : "Any Difficulty");
        } else if (difficulty.getCheckModel().getCheckedItems().isEmpty()) {
            difficulty.setTitle(getAppManager().getTranslatedIntoMaori() ? TranslatorText.getTranslation("None Selected") : "None Selected");
        } else {
            difficulty.setTitle(String.join(", ",difficulty.getCheckModel().getCheckedItems()));
        }
        applyAllFilters();
    }

    /**
     * Applies all active filters and sorts and updates the displayed trail list.
     * Filters include keyword, difficulty, distance, duration, kid age preset and region.
     * Sorts can be distance, difficulty or track name, and they can either be ascending or descending
     */
    public void applyAllFilters() {
        ObservableList<String> selectedRegion = regionBox.getCheckModel().getCheckedItems();
        if (selectedRegion.contains("All") || selectedRegion.contains("Katoa")) {
            selectedRegion = null;
        }

        String kidAgeValue = kidAges.getValue();

        ObservableList<String> difficultyValue = difficulty.getCheckModel().getCheckedItems();
        String durationUnitValue = durationUnit.getValue();

        if (difficultyValue.contains("Any Difficulty") || difficultyValue.contains("Tetahi") || difficultyValue.isEmpty()) {
            difficultyValue = null;
        }

        int childFlag = 0;
        if ("1-3yrs".equals(kidAgeValue) || "1-3tau".equals(kidAgeValue)) {
            childFlag = 1;
        } else if (kidAgeValue.equals("4-6yrs") || kidAgeValue.equals("4-6tau")) {
            childFlag = 2;
        } else if (kidAgeValue.equals("7-9yrs") || kidAgeValue.equals("7-9tau")) {
            childFlag = 3;
        } else if (kidAgeValue.equals("10-12yrs") || kidAgeValue.equals("10-12tau")) {
            childFlag = 4;
        }
        List<String> sortList = null;
        if (!sortListView.getItems().isEmpty()) {
            sortList = new ArrayList<>();
            for (String item : sortListView.getItems()) {
                sortList.add(sortMap.get(item));
            }
        }

        displayedTrails = trailDAO.filterTrails(
                searchBar.getText(),                     // keyword search
                getAppManager().getTableName(),          // table name
                difficultyValue,                         // difficulty filter
                durationSlider.getLowValue(),
                durationSlider.getHighValue(),           // duration value
                durationUnitValue,                       // duration unit
                distanceSlider.getLowValue(),
                distanceSlider.getHighValue(),           //distance
                selectedRegion,                          // region
                childFlag,
                sortList,
                getAppManager().getUser().getId()
        );
        dataListView.setItems(FXCollections.observableArrayList(displayedTrails
        ));
    }

    /**
     * Sets all UI labels, prompts, and combobox values.
     *
     * @param translatedMaori true if UI should be translated to Māori
     */
    public void setTexts(Boolean translatedMaori) {
        String yrsText = translatedMaori ? TranslatorText.getTranslation("yrs") : "yrs";
        listLabel.setText("No data found");
        searchBar.setPromptText(translatedMaori ? TranslatorText.getTranslation("Search") : "Search");
        searchButton.setText(translatedMaori ? TranslatorText.getTranslation("Search") : "Search");
        homeButton.setText(translatedMaori ? TranslatorText.getTranslation("Home") : "Home");
        clearButton.setText(translatedMaori ? TranslatorText.getTranslation("Clear") : "Clear");
        distanceLabel.setText(translatedMaori ? TranslatorText.getTranslation("Distance (km)") : "Distance (km)");
        durationLabel.setText(translatedMaori ? TranslatorText.getTranslation("Duration") : "Duration");
        regionLabel.setText(translatedMaori ? TranslatorText.getTranslation("Region") : "Region");
        difficultyLabel.setText(translatedMaori ? TranslatorText.getTranslation("Difficulty") : "Difficulty");
        childrenLabel.setText(translatedMaori ? TranslatorText.getTranslation("Age Suitability") : "Age Suitability");
        filterTab.setText(translatedMaori ? TranslatorText.getTranslation("Filter") : "Filter");
        sortTab.setText(translatedMaori ? TranslatorText.getTranslation("Sort") : "Sort");
        sortBox.setPromptText(translatedMaori ? TranslatorText.getTranslation("Choose a sort") : "Choose a sort");
        sortButton.setText(translatedMaori ? TranslatorText.getTranslation("Add a sort") : "Add a sort");

        // Set difficulty combobox
        String difficultyText = translatedMaori ? TranslatorText.getTranslation("Any") : "Any Difficulty";
        String easiestText = translatedMaori ? TranslatorText.getTranslation("Easiest") : "Easiest";
        String easyText = translatedMaori ? TranslatorText.getTranslation("Easy") : "Easy";
        String intermediateText = translatedMaori ? TranslatorText.getTranslation("Intermediate") : "Intermediate";
        String advancedText = translatedMaori ? TranslatorText.getTranslation("Advanced") : "Advanced";
        String expertText = translatedMaori ? TranslatorText.getTranslation("Expert") : "Expert";

        items = FXCollections.observableArrayList(easiestText, easyText, intermediateText, advancedText, expertText);
        difficulty.getItems().setAll(items);
        for (String item : items) {
            difficulty.getCheckModel().check(item);
        }
        difficulty.setTitle(difficultyText);


        // Set up region combobox
        String allValue = "All";
        regions = FXCollections.observableArrayList(
                allValue, "Northland", "Auckland", "Waikato", "Bay of Plenty", "Gisborne",
                "Hawke's Bay", "Taranaki", "Manawatū-Whanganui", "Wellington",
                "Tasman", "Nelson", "Marlborough", "West Coast", "Canterbury", "Otago", "Southland", "Chatham Islands Territory"
        );
        regionBox.getItems().setAll(regions);
        for (String region : regions) {
            regionBox.getCheckModel().check(region);
        }
        regionBox.setTitle(translatedMaori ? TranslatorText.getTranslation("All Regions") : "All Regions");



        // Initialise duration unit combo box
        String minutesText = translatedMaori ? TranslatorText.getTranslation("Minutes") : "Minutes";
        String hoursText = translatedMaori ? TranslatorText.getTranslation("Hours") : "Hours";
        String daysText = translatedMaori ? TranslatorText.getTranslation("Days") : "Days";

        durationUnit.setItems(FXCollections.observableArrayList(minutesText, hoursText, daysText));
        durationUnit.setValue(daysText);

        // Kid age presets setup
        String noneText = translatedMaori ? TranslatorText.getTranslation("None") : "None";
        kidAges.setItems(FXCollections.observableArrayList(noneText, "1-3"+yrsText, "4-6"+yrsText, "7-9"+yrsText, "10-12"+yrsText));
        kidAges.setValue(noneText);
    }

    /** Preset filter values for specific child age ranges. */
    private final Map<String, TrailFilterPreset> kidAgePresets = Map.of(
            "1-3yrs", new TrailFilterPreset(2, 30, "Easiest", "Minutes"),
            "4-6yrs", new TrailFilterPreset(5, 1, "Easiest", "Hours"),
            "7-9yrs", new TrailFilterPreset(10, 2, "Easy", "Hours"),
            "10-12yrs", new TrailFilterPreset(15, 3, "Easy", "Hours")
    );

    /** Preset filter values for specific child age ranges. */
    private final Map<String, TrailFilterPreset> kidAgePresetsMaori = Map.of(
            "1-3tau", new TrailFilterPreset(2, 30, "Māmā", "Meneti"),
            "4-6tau", new TrailFilterPreset(5, 1, "Māmā", "Ngā hāora"),
            "7-9tau", new TrailFilterPreset(10, 2, "Ngawari", "Ngā hāora"),
            "10-12tau", new TrailFilterPreset(15, 3, "Ngawari", "Ngā hāora")
    );

    /**
     * Holds preset filter values for a trail search.
     */
    private static class TrailFilterPreset {
        double distance;
        double duration;
        String difficulty;
        String durationUnit;

        /**
         * Constructs a preset filter with specific values.
         *
         * @param distance     maximum distance in km
         * @param duration     maximum duration
         * @param difficulty   difficulty level
         * @param durationUnit unit of time ("Minutes", "Hours", "Days")
         */
        public TrailFilterPreset(double distance, double duration, String difficulty, String durationUnit) {
            this.distance = distance;
            this.duration = duration;
            this.difficulty = difficulty;
            this.durationUnit = durationUnit;
        }
    }

    /**
     * Performs a keyword-only search and updates the list view.
     *
     * @param keyword the keyword to search for
     */
    public void searchData(String keyword) {
        if (keyword == null || keyword.isEmpty()) {
            displayedTrails = allTrails;
            dataListView.setItems(FXCollections.observableArrayList(displayedTrails));
            return;
        }
        displayedTrails = trailDAO.filterTrails(keyword, getAppManager().getTableName(), null, null, null, null, null, null, null, 0, null, getAppManager().getUser().getId());
        dataListView.setItems(FXCollections.observableArrayList(displayedTrails));
    }

    /**
     * Clears all filters, resets UI controls, and restores the full trail list.
     */
    public void clear() {
        searchData(searchBar.getText());
        distanceSlider.setLowValue(distanceSlider.getMin());
        distanceSlider.setHighValue(distanceSlider.getMax());
        durationSlider.setLowValue(durationSlider.getMin());
        durationSlider.setHighValue(durationSlider.getMax());
        durationUnit.setValue(getAppManager().getTranslatedIntoMaori() ? "Ngā rā" : "Days");
        kidAges.setValue(getAppManager().getTranslatedIntoMaori() ? "Karekau" : "None");

        if (getAppManager().getTranslatedIntoMaori()) {
            difficulty.getCheckModel().check("Tetahi");
        } else {
            difficulty.getCheckModel().check("Any Difficulty");
        }

        if (getAppManager().getTranslatedIntoMaori()) {
            regionBox.getCheckModel().check("Ngā Rohe Katoa");
        } else {
            regionBox.getCheckModel().check("All Regions");
        }

        // Re-enable sliders/dropdowns in case they were disabled by kidAge preset
        distanceSlider.setDisable(false);
        durationSlider.setDisable(false);
        durationUnit.setDisable(false);
        difficulty.setDisable(false);
        applyAllFilters();
    }

    /**
     * This method sets the color of the difficulty of the trail, as well as its other details.
     * @param trail The trail being displayed in the List View.
     * @param grid The gridpane the Trail is added to
     */
    private void setTrailDetails(Trail trail, GridPane grid) {
        String difficulty = trail.getDifficulty();
        Label trailDifficulty = new Label(difficulty);
        if (difficulty.contains(translatedIntoMaori ? TranslatorText.getTranslation("Easy") : "Easy") || difficulty.contains(translatedIntoMaori ? TranslatorText.getTranslation("Easiest") : "Easiest")) {
            trailDifficulty.setStyle("-fx-background-color: #DCFCE7; -fx-text-fill: #166534; -fx-background-radius: 30; -fx-label-padding: 5 10 5 10;");
        } else if (difficulty.contains(translatedIntoMaori ? TranslatorText.getTranslation("Intermediate") : "Intermediate")) {
            trailDifficulty.setStyle("-fx-background-color: #FEF3C7; -fx-text-fill: #854D0E; -fx-background-radius: 30; -fx-label-padding: 5 10 5 10;");
        } else {
            trailDifficulty.setStyle("-fx-background-color: #FEE2E2; -fx-text-fill: #9b2c2c; -fx-background-radius: 30; -fx-label-padding: 5 10 5 10"); // red background
        }
        grid.add(trailDifficulty, 1, 1);

        Label details = new Label(trail.getRegion() + " • " + trail.getDurationString() + " • " + String.format("%.2f km", trail.getDistance()));
        grid.add(details, 1, 2);
        Label description = new Label(trail.getDescription());
        description.setWrapText(true);
        description.maxWidthProperty().bind(dataListView.widthProperty().subtract(60));
        grid.add(description, 1, 3);
    }

    /**
     * Loads all trails into the listview
     */
    private void loadTrails() {
        allTrails = trailDAO.getAllTrails(getAppManager().getTableName(), getAppManager().getUser().getId());
        displayedTrails = allTrails;
        ObservableList<Trail> observableList = FXCollections.observableArrayList(allTrails);
        dataListView.setItems(observableList);
    }
}

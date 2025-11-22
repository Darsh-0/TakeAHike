<p align="center">
  <img src="src/main/resources/icons/TakeAHike.png" alt="TakeAHike! Logo" width="200"/>
</p>

<p align="center"><strong>TakeAHike!</strong> is a Java-based desktop application for exploring hiking trails across New Zealand. Users can view trails on an interactive map, apply filters, search for trails, and maintain a wishlist of favorites.</p>

<p align="center">The application uses <strong>JavaFX</strong> for the GUI, <strong>FXML</strong> for layouts, and integrates with <strong>ArcGIS</strong> for geospatial data.</p>

<p>TakeAHike! Now features filtering and sorting through a trail database. You can also specially choose to filter through trails by selecting an age group tpo find a trail suitable for your kids. TakeAHike!</p>
## Goals

- Provide a comprehensive and interactive view of New Zealand hiking trails
- Enable searching, filtering, and wishlisting of trails
- Deliver a user-friendly experience with a clear interface
- Serve as a foundation for further evolution and feature expansion

## Differentiators

- Coverage of New Zealand trails
- Integration with ArcGIS for accurate mapping
- Interactive wishlist and filtering features which targets the demographic of Hikers with children
- Built with JavaFX for a responsive desktop experience
- Translation to Te Reo Maori
- Contains elevation graph for most trails

## Product Version

- **Current Version:** 2.0.0 (Phase 3 MVP)
- **Executable:** `seng202-25-team3.jar`
- **Build Tool:** Gradle
- **Java Version Required:** 21+
- **Other Resources:** Data files and images included in the repository

## Current Product Description

- **Features Implemented**: Adding / Deleting Trail, Adding / Deleting Review, Translations, Map, Wishlist, Random Trails, Improved Searching / Filtering
- **Most Proud Feature**: Reviews because you can add images and is translated into Te reo. Map because it looks better than we expected. The elevation Graph which uses a 3d map of New Zealand to find how elevation changes throughout a trail
- **Requirements and features not implemented yet**: Editing a trail, Improve GUI, Improve kid friendly filtering, Improving translation functions, User Documentation

## Reference
- DOC trail dataset used: https://catalogue.data.govt.nz/dataset/doc-walking-and-tramping-experiences-locations4

## API reference
- Microsoft Azure AI Translator: https://learn.microsoft.com/en-us/azure/ai-services/translator/
- Azure AI Translator: https://learn.microsoft.com/en-us/azure/ai-services/translator/
- Elevation Fetcher: https://api.opentopodata.org
- Region Fetcher: https://opencagedata.com/

## Attributions
- Settings Icon: <a href="https://www.flaticon.com/free-icons/settings" title="settings icons">Settings icons created by Freepik - Flaticon</a>
- Back Icon: <a href="https://www.flaticon.com/free-icons/ui" title="ui icons">Ui icons created by Tanjil Arafat - Flaticon</a>
- Search Icon: <a href="https://www.flaticon.com/free-icons/discover" title="discover icons">Discover icons created by Smashicons - Flaticon</a>
- Siren Icon: <a href="https://www.flaticon.com/free-icons/emergency" title="emergency icons">Emergency icons created by Freepik - Flaticon</a>
- Culture Icon: <a href="https://www.flaticon.com/free-icons/maori" title="maori icons">Maori icons created by Freepik - Flaticon</a>
- Nature Icon: <a href="https://www.flaticon.com/free-icons/environment" title="environment icons">Environment icons created by Freepik - Flaticon</a>
- Emergency Icon: <a href="https://www.flaticon.com/free-icons/emergency" title="emergency icons">Emergency icons created by Awicon - Flaticon</a>
- Map Icon: <a href="https://www.flaticon.com/free-icons/map" title="map icons">Map icons created by Pixel perfect - Flaticon</a>
## Installation

1. Make sure you have **Java 17 or later** installed on your system.

2. Clone the repository:

```bash
git clone https://eng-git.canterbury.ac.nz/seng202-2025/seng202-25-team3.git
```
3. Open a terminal and navigate to the folder containing the seng202-25-team3.jar file.

4. Run this command in terminal

```bash
./gradlew copyNatives
```

5. Run the application with the command:

```bash
java -jar seng202-25-team3.jar
```
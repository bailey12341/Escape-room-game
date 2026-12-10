package com.escaperoom.world;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Registry of available maps shown on the start screen.
 * Currently Small Airport is fully built and playable; Police Station and Firehouse
 * are listed as planned upcoming maps using the same MapDefinition architecture.
 */
public class MapRegistry {
    private final List<MapCatalogEntry> catalog = new ArrayList<>();
    private final Map<String, MapDefinition> playableMaps = new LinkedHashMap<>();

    public MapRegistry() {
        AirportMapBuilder airportBuilder = new AirportMapBuilder();
        playableMaps.put(airportBuilder.getId(), airportBuilder);

        catalog.add(new MapCatalogEntry(
                "small_airport",
                "Small Airport",
                3,
                "20–25 min",
                "Navigate the Check-In Lobby, Security & Baggage Hall, and Boarding Gate to board your plane.",
                true,
                new Color(37, 99, 235)));

        catalog.add(new MapCatalogEntry(
                "police_station",
                "Police Station",
                2,
                "10–15 min",
                "Inspect dispatch logs, evidence lockers, and precinct security panels to clear the exit.",
                false,
                new Color(51, 65, 85)));

        catalog.add(new MapCatalogEntry(
                "firehouse",
                "Firehouse",
                1,
                "8–12 min",
                "Decode the shift board, hose-bay pressure valves, and alarm panel to open the bay doors.",
                false,
                new Color(185, 28, 28)));
    }

    public List<MapCatalogEntry> getCatalog() {
        return Collections.unmodifiableList(catalog);
    }

    public MapDefinition getMapDefinition(String mapId) {
        return playableMaps.get(mapId);
    }
}

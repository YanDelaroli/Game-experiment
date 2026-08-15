package com.yandelaroli.rpgsolo.core.exploration;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.yandelaroli.rpgsolo.core.model.WorldPosition;

import org.junit.Test;

import java.util.ArrayList;
import java.util.EnumSet;

public class ExplorationMapTest {
    @Test
    public void frontierMapContainsFourRegionsAndEveryLocationType() {
        ExplorationMap map = ExplorationWorldFactory.createMap();
        EnumSet<LocationType> types = EnumSet.noneOf(LocationType.class);
        for (ExplorationLocation location : map.getLocations()) types.add(location.getType());

        assertEquals(12, map.getWidth());
        assertEquals(8, map.getHeight());
        assertEquals(4, map.getRegions().size());
        assertEquals(EnumSet.allOf(LocationType.class), types);
    }

    @Test
    public void eachQuadrantBelongsToExpectedRegion() {
        ExplorationMap map = ExplorationWorldFactory.createMap();

        assertEquals(ExplorationWorldFactory.AMBER_FIELDS_ID,
                map.getRegionAt(new WorldPosition(1, 1)).getId());
        assertEquals(ExplorationWorldFactory.WHISPERING_WOODS_ID,
                map.getRegionAt(new WorldPosition(8, 1)).getId());
        assertEquals(ExplorationWorldFactory.IRON_MIRE_ID,
                map.getRegionAt(new WorldPosition(2, 6)).getId());
        assertEquals(ExplorationWorldFactory.BROKEN_HEIGHTS_ID,
                map.getRegionAt(new WorldPosition(9, 6)).getId());
    }

    @Test
    public void roadsAreFastAndDeepWaterBlocksTravel() {
        ExplorationMap map = ExplorationWorldFactory.createMap();

        assertEquals(TerrainType.ROAD, map.getTile(new WorldPosition(6, 4)).getTerrain());
        assertEquals(1, map.getTile(new WorldPosition(6, 4)).getTerrain().getTravelHours());
        assertEquals(TerrainType.WATER, map.getTile(new WorldPosition(1, 3)).getTerrain());
        assertFalse(map.getTile(new WorldPosition(1, 3)).getTerrain().isTraversable());
    }

    @Test
    public void locationsCanBeFoundByPositionAndIdentifier() {
        ExplorationMap map = ExplorationWorldFactory.createMap();

        assertEquals(ExplorationWorldFactory.STARTING_CITY_ID,
                map.findLocationAt(ExplorationWorldFactory.STARTING_POSITION).get().getId());
        assertEquals(LocationType.POINT_OF_INTEREST,
                map.findLocationById(ExplorationWorldFactory.LANTERN_BRIDGE_ID).get().getType());
        assertFalse(map.findLocationById("missing").isPresent());
    }

    @Test(expected = IllegalArgumentException.class)
    public void mapRejectsWrongTileCount() {
        ExplorationMap source = ExplorationWorldFactory.createMap();
        new ExplorationMap(
                source.getWidth(),
                source.getHeight(),
                new ArrayList<>(),
                source.getRegions(),
                source.getLocations()
        );
    }

    @Test(expected = UnsupportedOperationException.class)
    public void exposedLocationsCannotBeChanged() {
        ExplorationMap map = ExplorationWorldFactory.createMap();
        map.getLocations().clear();
    }
}

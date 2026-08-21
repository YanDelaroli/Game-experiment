package com.yandelaroli.rpgsolo.core.model;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

public final class WorldCollisionMapTest {
    @Test
    public void openCardinalCellAcceptsMovement() {
        WorldCollisionMap.MoveResult result = map().move(new WorldPosition(1, 1), 0, 1);
        assertTrue(result.isAccepted());
        assertEquals(new WorldPosition(1, 2), result.getPosition());
        assertFalse(result.getObstacle().isPresent());
    }

    @Test
    public void treeBlocksMovementWithoutChangingPosition() {
        assertBlocked(WorldObstacle.Type.TREE, new WorldPosition(1, 1), 1, 0);
    }

    @Test
    public void campfireBlocksMovementWithoutChangingPosition() {
        assertBlocked(WorldObstacle.Type.CAMPFIRE, new WorldPosition(0, 1), 0, -1);
    }

    @Test
    public void pillarBlocksMovementWithoutChangingPosition() {
        assertBlocked(WorldObstacle.Type.PILLAR, new WorldPosition(2, 2), 1, 0);
    }

    @Test
    public void wallBlocksMovementWithoutChangingPosition() {
        assertBlocked(WorldObstacle.Type.WALL, new WorldPosition(2, 3), 0, -1);
    }

    @Test
    public void ruinBlocksMovementWithoutChangingPosition() {
        assertBlocked(WorldObstacle.Type.RUIN, new WorldPosition(0, 2), 0, 1);
    }

    @Test
    public void rockBlocksMovementWithoutChangingPosition() {
        assertBlocked(WorldObstacle.Type.ROCK, new WorldPosition(3, 1), 0, -1);
    }

    @Test
    public void boundaryBlocksMovementWithoutChangingPosition() {
        WorldPosition origin = new WorldPosition(0, 2);
        WorldCollisionMap.MoveResult result = map().move(origin, -1, 0);
        assertFalse(result.isAccepted());
        assertEquals(origin, result.getPosition());
        assertTrue(result.getMessage().contains("limite"));
    }

    @Test
    public void diagonalAndLongMovesAreRejected() {
        WorldPosition origin = new WorldPosition(1, 1);
        assertFalse(map().move(origin, 1, 1).isAccepted());
        assertFalse(map().move(origin, 2, 0).isAccepted());
        assertFalse(map().move(origin, 0, 0).isAccepted());
    }

    @Test
    public void blockedPositionFromOldSaveFindsNearestOpenNeighbor() {
        WorldPosition relocated = map().nearestWalkable(new WorldPosition(2, 1));
        assertEquals(new WorldPosition(3, 1), relocated);
    }

    @Test
    public void openPositionFromOldSaveIsPreserved() {
        WorldPosition position = new WorldPosition(1, 1);
        assertEquals(position, map().nearestWalkable(position));
    }

    @Test
    public void entirelyBlockedMapRejectsRelocation() {
        WorldCollisionMap full = new WorldCollisionMap(1, 1, Collections.singletonList(
                obstacle(WorldObstacle.Type.WALL, 0, 0)
        ));
        assertThrows(IllegalStateException.class, () -> full.nearestWalkable(new WorldPosition(0, 0)));
    }

    @Test
    public void duplicateAndOutsideObstaclesAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> new WorldCollisionMap(2, 2, Arrays.asList(
                obstacle(WorldObstacle.Type.TREE, 1, 1), obstacle(WorldObstacle.Type.WALL, 1, 1)
        )));
        assertThrows(IllegalArgumentException.class, () -> new WorldCollisionMap(2, 2,
                Collections.singletonList(obstacle(WorldObstacle.Type.TREE, 2, 1))));
    }

    @Test
    public void returnedObstaclesCannotMutatePhysicalMap() {
        WorldCollisionMap map = map();
        assertThrows(UnsupportedOperationException.class, () -> map.getObstacles().clear());
        assertTrue(map.isBlocked(new WorldPosition(2, 1)));
    }

    @Test
    public void inputObstacleListIsDefensivelyCopied() {
        ArrayList<WorldObstacle> original = new ArrayList<>();
        original.add(obstacle(WorldObstacle.Type.TREE, 1, 1));
        WorldCollisionMap map = new WorldCollisionMap(3, 3, original);
        original.clear();
        assertTrue(map.findObstacle(new WorldPosition(1, 1)).isPresent());
    }

    @Test
    public void invalidGridAndMissingValuesAreRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new WorldCollisionMap(0, 2, Collections.emptyList()));
        assertThrows(NullPointerException.class, () -> new WorldCollisionMap(2, 2, null));
        assertThrows(NullPointerException.class, () -> map().move(null, 1, 0));
        assertThrows(NullPointerException.class, () -> new WorldObstacle(null, new WorldPosition(0, 0)));
        assertThrows(NullPointerException.class, () -> new WorldObstacle(WorldObstacle.Type.TREE, null));
    }

    private static void assertBlocked(
            WorldObstacle.Type expected, WorldPosition origin, int deltaX, int deltaY
    ) {
        WorldCollisionMap.MoveResult result = map().move(origin, deltaX, deltaY);
        assertFalse(result.isAccepted());
        assertEquals(origin, result.getPosition());
        assertEquals(expected, result.getObstacle().get().getType());
        assertTrue(result.getMessage().contains(expected.getBlockerLabel()));
    }

    private static WorldCollisionMap map() {
        return new WorldCollisionMap(4, 4, Arrays.asList(
                obstacle(WorldObstacle.Type.TREE, 2, 1),
                obstacle(WorldObstacle.Type.CAMPFIRE, 0, 0),
                obstacle(WorldObstacle.Type.PILLAR, 3, 2),
                obstacle(WorldObstacle.Type.WALL, 2, 2),
                obstacle(WorldObstacle.Type.RUIN, 0, 3),
                obstacle(WorldObstacle.Type.ROCK, 3, 0)
        ));
    }

    private static WorldObstacle obstacle(WorldObstacle.Type type, int x, int y) {
        return new WorldObstacle(type, new WorldPosition(x, y));
    }
}

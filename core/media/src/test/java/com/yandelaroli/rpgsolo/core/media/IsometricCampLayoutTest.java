package com.yandelaroli.rpgsolo.core.media;

import com.yandelaroli.rpgsolo.core.model.WorldCollisionMap;
import com.yandelaroli.rpgsolo.core.model.WorldObstacle;
import com.yandelaroli.rpgsolo.core.model.WorldPosition;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public final class IsometricCampLayoutTest {
    @Test
    public void initialPositionAndExitToTheRightRemainFree() {
        WorldCollisionMap layout = IsometricCampLayout.createCollisionMap();
        assertFalse(layout.isBlocked(new WorldPosition(5, 4)));
        assertTrue(layout.move(new WorldPosition(5, 4), 1, 0).isAccepted());
    }

    @Test
    public void pillarImmediatelyAboveCampEntranceBlocksTravel() {
        WorldCollisionMap.MoveResult result = IsometricCampLayout.createCollisionMap()
                .move(new WorldPosition(5, 4), 0, -1);
        assertFalse(result.isAccepted());
        assertEquals(WorldObstacle.Type.PILLAR, result.getObstacle().get().getType());
    }

    @Test
    public void everyExistingTreeHasPhysicalCollision() {
        WorldCollisionMap layout = IsometricCampLayout.createCollisionMap();
        assertType(layout, 1, 6, WorldObstacle.Type.TREE);
        assertType(layout, 3, 6, WorldObstacle.Type.TREE);
        assertType(layout, 8, 5, WorldObstacle.Type.TREE);
        assertType(layout, 10, 6, WorldObstacle.Type.TREE);
        assertType(layout, 11, 3, WorldObstacle.Type.TREE);
        assertType(layout, 6, 1, WorldObstacle.Type.TREE);
    }

    @Test
    public void campfireAndRuinCannotBeOccupied() {
        WorldCollisionMap layout = IsometricCampLayout.createCollisionMap();
        assertType(layout, 2, 2, WorldObstacle.Type.CAMPFIRE);
        assertType(layout, 9, 1, WorldObstacle.Type.RUIN);
    }

    @Test
    public void wallsPillarsAndRocksShareTheRenderedGrid() {
        WorldCollisionMap layout = IsometricCampLayout.createCollisionMap();
        assertType(layout, 0, 0, WorldObstacle.Type.WALL);
        assertType(layout, 11, 2, WorldObstacle.Type.WALL);
        assertType(layout, 7, 2, WorldObstacle.Type.PILLAR);
        assertType(layout, 7, 6, WorldObstacle.Type.ROCK);
        assertEquals(24, layout.getObstacles().size());
    }

    @Test
    public void legacySaveInsideTreeIsMovedToNearestFreeCell() {
        WorldCollisionMap layout = IsometricCampLayout.createCollisionMap();
        WorldPosition safe = layout.nearestWalkable(new WorldPosition(1, 6));
        assertEquals(new WorldPosition(2, 6), safe);
        assertFalse(layout.isBlocked(safe));
    }

    private static void assertType(
            WorldCollisionMap layout, int x, int y, WorldObstacle.Type type
    ) {
        assertEquals(type, layout.findObstacle(new WorldPosition(x, y)).get().getType());
    }
}

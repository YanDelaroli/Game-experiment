package com.yandelaroli.rpgsolo.core.media;

import com.yandelaroli.rpgsolo.core.model.WorldCollisionMap;
import com.yandelaroli.rpgsolo.core.model.WorldObstacle;
import com.yandelaroli.rpgsolo.core.model.WorldPosition;

import java.util.ArrayList;
import java.util.List;

/** Fonte única dos objetos visuais e físicos do acampamento da Fronteira. */
public final class IsometricCampLayout {
    public static final int COLUMNS = 12;
    public static final int ROWS = 8;

    private static final int[][] TREES = {
            {1, 6}, {3, 6}, {8, 5}, {10, 6}, {11, 3}, {6, 1}
    };
    private static final int[][] PILLARS = {{5, 3}, {7, 2}, {4, 6}};
    private static final int[][] ROCKS = {{7, 6}, {9, 5}};
    private static final int[][] WALLS = {
            {0, 0}, {1, 0}, {2, 0}, {3, 0}, {4, 0},
            {8, 0}, {9, 0}, {10, 0}, {11, 0}, {11, 1}, {11, 2}
    };

    private IsometricCampLayout() {}

    public static WorldCollisionMap createCollisionMap() {
        List<WorldObstacle> obstacles = new ArrayList<>();
        add(obstacles, WorldObstacle.Type.TREE, TREES);
        add(obstacles, WorldObstacle.Type.PILLAR, PILLARS);
        add(obstacles, WorldObstacle.Type.ROCK, ROCKS);
        add(obstacles, WorldObstacle.Type.WALL, WALLS);
        obstacles.add(new WorldObstacle(WorldObstacle.Type.CAMPFIRE, new WorldPosition(2, 2)));
        obstacles.add(new WorldObstacle(WorldObstacle.Type.RUIN, new WorldPosition(9, 1)));
        return new WorldCollisionMap(COLUMNS, ROWS, obstacles);
    }

    private static void add(List<WorldObstacle> output, WorldObstacle.Type type, int[][] positions) {
        for (int[] position : positions) {
            output.add(new WorldObstacle(type, new WorldPosition(position[0], position[1])));
        }
    }
}

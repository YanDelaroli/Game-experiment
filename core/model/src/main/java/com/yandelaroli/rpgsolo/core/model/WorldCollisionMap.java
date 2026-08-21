package com.yandelaroli.rpgsolo.core.model;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/** Grade física imutável: renderização e movimento consultam a mesma ocupação. */
public final class WorldCollisionMap {
    private static final int[][] NEIGHBORS = {{1, 0}, {0, 1}, {-1, 0}, {0, -1}};

    private final int columns;
    private final int rows;
    private final Map<WorldPosition, WorldObstacle> obstacles;

    public WorldCollisionMap(int columns, int rows, List<WorldObstacle> obstacles) {
        if (columns <= 0 || rows <= 0) {
            throw new IllegalArgumentException("A grade física precisa de linhas e colunas.");
        }
        this.columns = columns;
        this.rows = rows;
        Objects.requireNonNull(obstacles, "Os obstáculos são obrigatórios.");
        Map<WorldPosition, WorldObstacle> indexed = new LinkedHashMap<>();
        for (WorldObstacle obstacle : obstacles) {
            Objects.requireNonNull(obstacle, "Um obstáculo não pode ser nulo.");
            if (!isInside(obstacle.getPosition())) {
                throw new IllegalArgumentException("O obstáculo fica fora do cenário.");
            }
            if (indexed.put(obstacle.getPosition(), obstacle) != null) {
                throw new IllegalArgumentException("Dois obstáculos ocupam a mesma célula.");
            }
        }
        this.obstacles = Collections.unmodifiableMap(indexed);
    }

    public MoveResult move(WorldPosition origin, int deltaX, int deltaY) {
        Objects.requireNonNull(origin, "A posição atual é obrigatória.");
        if (!isInside(origin)) {
            throw new IllegalArgumentException("A posição atual fica fora do cenário.");
        }
        if (Math.abs(deltaX) + Math.abs(deltaY) != 1) {
            return MoveResult.blocked(
                    origin, null, "O movimento precisa avançar exatamente uma célula cardinal."
            );
        }

        WorldPosition destination = new WorldPosition(
                origin.getX() + deltaX, origin.getY() + deltaY
        );
        if (!isInside(destination)) {
            return MoveResult.blocked(origin, null, "Movimento bloqueado: limite do cenário.");
        }
        WorldObstacle obstacle = obstacles.get(destination);
        if (obstacle != null) {
            return MoveResult.blocked(
                    origin,
                    obstacle,
                    "Movimento bloqueado: " + obstacle.getType().getBlockerLabel() + "."
            );
        }
        return MoveResult.accepted(origin, destination);
    }

    public WorldPosition nearestWalkable(WorldPosition position) {
        Objects.requireNonNull(position, "A posição é obrigatória.");
        if (!isInside(position)) {
            throw new IllegalArgumentException("A posição salva fica fora do cenário.");
        }
        if (!obstacles.containsKey(position)) return position;

        ArrayDeque<WorldPosition> pending = new ArrayDeque<>();
        Set<WorldPosition> visited = new HashSet<>();
        pending.add(position);
        visited.add(position);
        while (!pending.isEmpty()) {
            WorldPosition current = pending.removeFirst();
            for (int[] direction : NEIGHBORS) {
                WorldPosition next = new WorldPosition(
                        current.getX() + direction[0], current.getY() + direction[1]
                );
                if (!isInside(next) || !visited.add(next)) continue;
                if (!obstacles.containsKey(next)) return next;
                pending.addLast(next);
            }
        }
        throw new IllegalStateException("O cenário não possui nenhuma célula livre.");
    }

    public boolean isInside(WorldPosition position) {
        return position != null && position.getX() >= 0 && position.getX() < columns
                && position.getY() >= 0 && position.getY() < rows;
    }

    public boolean isBlocked(WorldPosition position) {
        return !isInside(position) || obstacles.containsKey(position);
    }

    public Optional<WorldObstacle> findObstacle(WorldPosition position) {
        return Optional.ofNullable(obstacles.get(position));
    }

    public List<WorldObstacle> getObstacles() {
        return Collections.unmodifiableList(new ArrayList<>(obstacles.values()));
    }

    public int getColumns() { return columns; }
    public int getRows() { return rows; }

    public static final class MoveResult {
        private final boolean accepted;
        private final WorldPosition origin;
        private final WorldPosition position;
        private final WorldObstacle obstacle;
        private final String message;

        private MoveResult(
                boolean accepted,
                WorldPosition origin,
                WorldPosition position,
                WorldObstacle obstacle,
                String message
        ) {
            this.accepted = accepted;
            this.origin = origin;
            this.position = position;
            this.obstacle = obstacle;
            this.message = message;
        }

        private static MoveResult accepted(WorldPosition origin, WorldPosition destination) {
            return new MoveResult(true, origin, destination, null, "Movimento permitido.");
        }

        private static MoveResult blocked(
                WorldPosition origin, WorldObstacle obstacle, String message
        ) {
            return new MoveResult(false, origin, origin, obstacle, message);
        }

        public boolean isAccepted() { return accepted; }
        public WorldPosition getOrigin() { return origin; }
        public WorldPosition getPosition() { return position; }
        public Optional<WorldObstacle> getObstacle() { return Optional.ofNullable(obstacle); }
        public String getMessage() { return message; }
    }
}

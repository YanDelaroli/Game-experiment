package com.yandelaroli.rpgsolo.core.model;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

public final class ExplorationProgress {
    private final WorldPosition currentPosition;
    private final LinkedHashSet<String> visitedCellKeys;
    private final LinkedHashSet<String> discoveredLocationIds;
    private final int traveledHours;
    private final int eventCount;

    private ExplorationProgress(
            WorldPosition currentPosition,
            Set<String> visitedCellKeys,
            Set<String> discoveredLocationIds,
            int traveledHours,
            int eventCount
    ) {
        this.currentPosition = Objects.requireNonNull(currentPosition, "A posição de exploração é obrigatória.");
        this.visitedCellKeys = copyIdentifiers(visitedCellKeys, "As células visitadas são obrigatórias.");
        this.discoveredLocationIds = copyIdentifiers(
                discoveredLocationIds,
                "Os locais descobertos são obrigatórios."
        );
        if (traveledHours < 0 || eventCount < 0) {
            throw new IllegalArgumentException("Os contadores de exploração não podem ser negativos.");
        }
        this.traveledHours = traveledHours;
        this.eventCount = eventCount;
        this.visitedCellKeys.add(cellKey(currentPosition));
    }

    public static ExplorationProgress initial(WorldPosition startingPosition) {
        return new ExplorationProgress(
                startingPosition,
                Collections.singleton(cellKey(startingPosition)),
                Collections.emptySet(),
                0,
                0
        );
    }

    public static ExplorationProgress restore(
            WorldPosition currentPosition,
            Set<String> visitedCellKeys,
            Set<String> discoveredLocationIds,
            int traveledHours,
            int eventCount
    ) {
        return new ExplorationProgress(
                currentPosition,
                visitedCellKeys,
                discoveredLocationIds,
                traveledHours,
                eventCount
        );
    }

    public ExplorationProgress arriveAt(
            WorldPosition destination,
            String locationId,
            int travelHours,
            boolean eventOccurred
    ) {
        if (travelHours < 0) {
            throw new IllegalArgumentException("O tempo de viagem não pode ser negativo.");
        }
        LinkedHashSet<String> nextVisited = new LinkedHashSet<>(visitedCellKeys);
        nextVisited.add(cellKey(destination));
        LinkedHashSet<String> nextLocations = new LinkedHashSet<>(discoveredLocationIds);
        if (locationId != null) nextLocations.add(requireIdentifier(locationId));
        return new ExplorationProgress(
                destination,
                nextVisited,
                nextLocations,
                traveledHours + travelHours,
                eventCount + (eventOccurred ? 1 : 0)
        );
    }

    public ExplorationProgress discoverCurrentLocation(String locationId) {
        String validId = requireIdentifier(locationId);
        if (discoveredLocationIds.contains(validId)) return this;
        LinkedHashSet<String> nextLocations = new LinkedHashSet<>(discoveredLocationIds);
        nextLocations.add(validId);
        return new ExplorationProgress(
                currentPosition,
                visitedCellKeys,
                nextLocations,
                traveledHours,
                eventCount
        );
    }

    public boolean hasVisited(WorldPosition position) {
        return visitedCellKeys.contains(cellKey(position));
    }

    public boolean hasDiscoveredLocation(String locationId) {
        return locationId != null && discoveredLocationIds.contains(locationId);
    }

    public WorldPosition getCurrentPosition() { return currentPosition; }
    public Set<String> getVisitedCellKeys() { return Collections.unmodifiableSet(visitedCellKeys); }
    public Set<String> getDiscoveredLocationIds() { return Collections.unmodifiableSet(discoveredLocationIds); }
    public int getTraveledHours() { return traveledHours; }
    public int getEventCount() { return eventCount; }

    public static String cellKey(WorldPosition position) {
        Objects.requireNonNull(position, "A posição é obrigatória.");
        return position.getX() + ":" + position.getY();
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof ExplorationProgress)) return false;
        ExplorationProgress that = (ExplorationProgress) other;
        return traveledHours == that.traveledHours
                && eventCount == that.eventCount
                && currentPosition.equals(that.currentPosition)
                && visitedCellKeys.equals(that.visitedCellKeys)
                && discoveredLocationIds.equals(that.discoveredLocationIds);
    }

    @Override
    public int hashCode() {
        return Objects.hash(currentPosition, visitedCellKeys, discoveredLocationIds, traveledHours, eventCount);
    }

    private static LinkedHashSet<String> copyIdentifiers(Set<String> source, String message) {
        Objects.requireNonNull(source, message);
        LinkedHashSet<String> copy = new LinkedHashSet<>();
        for (String value : source) copy.add(requireIdentifier(value));
        return copy;
    }

    private static String requireIdentifier(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("O identificador de exploração não pode estar vazio.");
        }
        return value.trim();
    }
}

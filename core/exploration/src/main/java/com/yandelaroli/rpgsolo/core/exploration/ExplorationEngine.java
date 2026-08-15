package com.yandelaroli.rpgsolo.core.exploration;

import com.yandelaroli.rpgsolo.core.model.ExplorationProgress;
import com.yandelaroli.rpgsolo.core.model.WorldPosition;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public final class ExplorationEngine {
    private static final int MAX_LOG_ENTRIES = 16;

    private final ExplorationMap map;
    private final TravelEventTable eventTable;
    private final List<String> log = new ArrayList<>();
    private ExplorationProgress progress;

    public ExplorationEngine(
            ExplorationMap map,
            ExplorationProgress progress,
            TravelEventTable eventTable
    ) {
        this.map = Objects.requireNonNull(map, "O mapa é obrigatório.");
        this.progress = Objects.requireNonNull(progress, "O progresso é obrigatório.");
        this.eventTable = Objects.requireNonNull(eventTable, "A tabela de eventos é obrigatória.");
        if (!map.isInside(progress.getCurrentPosition())) {
            throw new IllegalArgumentException("A posição salva fica fora do mapa.");
        }
        Optional<ExplorationLocation> startingLocation = map.findLocationAt(progress.getCurrentPosition());
        if (startingLocation.isPresent()) {
            this.progress = progress.discoverCurrentLocation(startingLocation.get().getId());
        }
        addLog("Exploração retomada em " + describePosition(this.progress.getCurrentPosition()) + ".");
    }

    public TravelResult move(int deltaX, int deltaY) {
        if (Math.abs(deltaX) + Math.abs(deltaY) != 1) {
            return TravelResult.rejected("A viagem precisa avançar exatamente uma célula cardinal.");
        }
        WorldPosition current = progress.getCurrentPosition();
        WorldPosition destination = new WorldPosition(current.getX() + deltaX, current.getY() + deltaY);
        if (!map.isInside(destination)) {
            return TravelResult.rejected("Esse caminho termina fora do mapa conhecido.");
        }

        ExplorationTile tile = map.getTile(destination);
        if (!tile.getTerrain().isTraversable()) {
            return TravelResult.rejected("O terreno de " + tile.getTerrain().getDisplayName().toLowerCase()
                    + " bloqueia a passagem.");
        }

        RegionDefinition region = map.getRegionAt(destination);
        Optional<ExplorationLocation> location = map.findLocationAt(destination);
        boolean newlyDiscovered = location
                .map(value -> !progress.hasDiscoveredLocation(value.getId()))
                .orElse(false);
        Optional<TravelEvent> event = eventTable.rollFor(region.getId());
        progress = progress.arriveAt(
                destination,
                location.map(ExplorationLocation::getId).orElse(null),
                tile.getTerrain().getTravelHours(),
                event.isPresent()
        );

        String message = "Você viajou por " + tile.getTerrain().getDisplayName().toLowerCase()
                + " em " + region.getName() + " (" + tile.getTerrain().getTravelHours() + " h).";
        addLog(message);
        if (newlyDiscovered) addLog("Local descoberto: " + location.get().getName() + ".");
        if (event.isPresent()) addLog("Evento: " + event.get().getTitle() + ".");
        return TravelResult.accepted(
                message,
                location.orElse(null),
                event.orElse(null),
                newlyDiscovered
        );
    }

    public ExplorationMap getMap() { return map; }
    public ExplorationProgress getProgress() { return progress; }
    public List<String> getLog() { return Collections.unmodifiableList(new ArrayList<>(log)); }

    private String describePosition(WorldPosition position) {
        Optional<ExplorationLocation> location = map.findLocationAt(position);
        if (location.isPresent()) return location.get().getName();
        return map.getRegionAt(position).getName();
    }

    private void addLog(String message) {
        log.add(message);
        if (log.size() > MAX_LOG_ENTRIES) log.remove(0);
    }
}

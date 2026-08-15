package com.yandelaroli.rpgsolo.core.exploration;

import com.yandelaroli.rpgsolo.core.model.WorldPosition;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

public final class ExplorationMap {
    private final int width;
    private final int height;
    private final List<ExplorationTile> tiles;
    private final Map<String, RegionDefinition> regionsById;
    private final List<ExplorationLocation> locations;
    private final Map<WorldPosition, ExplorationLocation> locationsByPosition;

    public ExplorationMap(
            int width,
            int height,
            List<ExplorationTile> tiles,
            List<RegionDefinition> regions,
            List<ExplorationLocation> locations
    ) {
        if (width < 2 || height < 2) {
            throw new IllegalArgumentException("O mapa precisa ter ao menos 2 por 2 células.");
        }
        this.width = width;
        this.height = height;
        this.tiles = new ArrayList<>(Objects.requireNonNull(tiles, "As células são obrigatórias."));
        if (this.tiles.size() != width * height) {
            throw new IllegalArgumentException("A quantidade de células não corresponde às dimensões do mapa.");
        }

        Map<String, RegionDefinition> regionIndex = new LinkedHashMap<>();
        for (RegionDefinition region : Objects.requireNonNull(regions, "As regiões são obrigatórias.")) {
            if (regionIndex.put(region.getId(), region) != null) {
                throw new IllegalArgumentException("Identificador de região repetido.");
            }
        }
        if (regionIndex.isEmpty()) throw new IllegalArgumentException("O mapa precisa de regiões.");
        for (ExplorationTile tile : this.tiles) {
            if (!regionIndex.containsKey(tile.getRegionId())) {
                throw new IllegalArgumentException("Uma célula referencia uma região inexistente.");
            }
        }
        this.regionsById = Collections.unmodifiableMap(regionIndex);

        List<ExplorationLocation> locationCopy = new ArrayList<>();
        Map<WorldPosition, ExplorationLocation> positionIndex = new LinkedHashMap<>();
        Set<String> locationIds = new HashSet<>();
        for (ExplorationLocation location : Objects.requireNonNull(locations, "Os locais são obrigatórios.")) {
            if (!locationIds.add(location.getId())) {
                throw new IllegalArgumentException("Identificador de local repetido.");
            }
            if (!isInside(location.getPosition())) {
                throw new IllegalArgumentException("Local fora dos limites do mapa.");
            }
            ExplorationTile tile = getTile(location.getPosition());
            if (!tile.getTerrain().isTraversable()) {
                throw new IllegalArgumentException("Um local não pode ocupar terreno intransponível.");
            }
            if (!tile.getRegionId().equals(location.getRegionId())) {
                throw new IllegalArgumentException("A região do local diverge da célula.");
            }
            if (positionIndex.put(location.getPosition(), location) != null) {
                throw new IllegalArgumentException("Dois locais ocupam a mesma célula.");
            }
            locationCopy.add(location);
        }
        this.locations = Collections.unmodifiableList(locationCopy);
        this.locationsByPosition = Collections.unmodifiableMap(positionIndex);
    }

    public boolean isInside(WorldPosition position) {
        return position != null
                && position.getX() >= 0 && position.getX() < width
                && position.getY() >= 0 && position.getY() < height;
    }

    public ExplorationTile getTile(WorldPosition position) {
        if (!isInside(position)) throw new IllegalArgumentException("Posição fora dos limites do mapa.");
        return tiles.get(position.getY() * width + position.getX());
    }

    public RegionDefinition getRegionAt(WorldPosition position) {
        return regionsById.get(getTile(position).getRegionId());
    }

    public Optional<ExplorationLocation> findLocationAt(WorldPosition position) {
        return Optional.ofNullable(locationsByPosition.get(position));
    }

    public Optional<ExplorationLocation> findLocationById(String id) {
        if (id == null) return Optional.empty();
        for (ExplorationLocation location : locations) {
            if (location.getId().equals(id)) return Optional.of(location);
        }
        return Optional.empty();
    }

    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public List<ExplorationTile> getTiles() { return Collections.unmodifiableList(tiles); }
    public List<RegionDefinition> getRegions() { return Collections.unmodifiableList(new ArrayList<>(regionsById.values())); }
    public List<ExplorationLocation> getLocations() { return locations; }
}

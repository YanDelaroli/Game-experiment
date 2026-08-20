package com.yandelaroli.rpgsolo.core.campaign;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class CampaignCodex {
    private final String worldName;
    private final String premise;
    private final String centralConflict;
    private final String villainName;
    private final String villainGoal;
    private final ArrayList<CampaignRegion> regions;

    public CampaignCodex(
            String worldName,
            String premise,
            String centralConflict,
            String villainName,
            String villainGoal,
            List<CampaignRegion> regions
    ) {
        this.worldName = requireText(worldName, "O mundo é obrigatório.");
        this.premise = requireText(premise, "A premissa é obrigatória.");
        this.centralConflict = requireText(centralConflict, "O conflito é obrigatório.");
        this.villainName = requireText(villainName, "O antagonista é obrigatório.");
        this.villainGoal = requireText(villainGoal, "O objetivo do antagonista é obrigatório.");
        this.regions = new ArrayList<>(Objects.requireNonNull(regions, "As regiões são obrigatórias."));
        if (this.regions.size() < 4) {
            throw new IllegalArgumentException("A campanha precisa usar ao menos quatro regiões.");
        }
    }

    public String getWorldName() { return worldName; }
    public String getPremise() { return premise; }
    public String getCentralConflict() { return centralConflict; }
    public String getVillainName() { return villainName; }
    public String getVillainGoal() { return villainGoal; }
    public List<CampaignRegion> getRegions() { return Collections.unmodifiableList(regions); }

    private static String requireText(String value, String message) {
        String result = Objects.requireNonNull(value, message).trim();
        if (result.isEmpty()) throw new IllegalArgumentException(message);
        return result;
    }
}

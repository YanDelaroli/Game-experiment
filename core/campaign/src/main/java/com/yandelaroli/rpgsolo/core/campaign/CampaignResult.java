package com.yandelaroli.rpgsolo.core.campaign;

import com.yandelaroli.rpgsolo.core.model.SaveGame;
import com.yandelaroli.rpgsolo.core.narrative.NarrativeResult;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class CampaignResult {
    private final NarrativeResult narrativeResult;
    private final SaveGame saveGame;
    private final ArrayList<String> consequences;

    CampaignResult(NarrativeResult narrativeResult, SaveGame saveGame, List<String> consequences) {
        this.narrativeResult = Objects.requireNonNull(narrativeResult);
        this.saveGame = Objects.requireNonNull(saveGame);
        this.consequences = new ArrayList<>(Objects.requireNonNull(consequences));
    }

    public boolean isAccepted() { return narrativeResult.isAccepted(); }
    public NarrativeResult getNarrativeResult() { return narrativeResult; }
    public SaveGame getSaveGame() { return saveGame; }
    public List<String> getConsequences() { return Collections.unmodifiableList(consequences); }

    public String getFeedback() {
        StringBuilder text = new StringBuilder(narrativeResult.getMessage());
        if (!narrativeResult.getConsequenceSummary().isEmpty()) {
            text.append('\n').append(narrativeResult.getConsequenceSummary());
        }
        for (String consequence : consequences) text.append('\n').append("• ").append(consequence);
        return text.toString();
    }
}

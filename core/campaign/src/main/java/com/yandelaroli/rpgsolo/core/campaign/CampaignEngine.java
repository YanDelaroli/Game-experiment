package com.yandelaroli.rpgsolo.core.campaign;

import com.yandelaroli.rpgsolo.core.faction.FactionEngine;
import com.yandelaroli.rpgsolo.core.faction.FactionResult;
import com.yandelaroli.rpgsolo.core.faction.FactionDemoFactory;
import com.yandelaroli.rpgsolo.core.model.CityStatus;
import com.yandelaroli.rpgsolo.core.model.CompanionStatus;
import com.yandelaroli.rpgsolo.core.model.NarrativeProgress;
import com.yandelaroli.rpgsolo.core.model.NpcRosterProgress;
import com.yandelaroli.rpgsolo.core.model.NpcStatus;
import com.yandelaroli.rpgsolo.core.model.QuestProgress;
import com.yandelaroli.rpgsolo.core.model.SaveGame;
import com.yandelaroli.rpgsolo.core.model.WorldMemory;
import com.yandelaroli.rpgsolo.core.narrative.NarrativeChoice;
import com.yandelaroli.rpgsolo.core.narrative.NarrativeEngine;
import com.yandelaroli.rpgsolo.core.narrative.NarrativeResult;
import com.yandelaroli.rpgsolo.core.narrative.NarrativeScene;
import com.yandelaroli.rpgsolo.core.narrative.NarrativeStory;
import com.yandelaroli.rpgsolo.core.npc.NpcDemoFactory;
import com.yandelaroli.rpgsolo.core.npc.NpcRelationshipEngine;
import com.yandelaroli.rpgsolo.core.npc.NpcRelationshipResult;
import com.yandelaroli.rpgsolo.core.rules.DiceRoller;
import com.yandelaroli.rpgsolo.core.rules.RuleEngine;
import com.yandelaroli.rpgsolo.core.world.WorldMemoryEngine;
import com.yandelaroli.rpgsolo.core.world.WorldMemoryUpdate;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;

public final class CampaignEngine {
    private final CampaignCodex codex;
    private final NarrativeStory story;
    private final NarrativeEngine narrativeEngine;
    private final NpcRelationshipEngine npcEngine;
    private final FactionEngine factionEngine;
    private final boolean progressInitialized;
    private SaveGame saveGame;

    public CampaignEngine(SaveGame saveGame, DiceRoller diceRoller) {
        this.saveGame = Objects.requireNonNull(saveGame, "O save da campanha é obrigatório.");
        this.codex = OriginalCampaignFactory.createCodex();
        this.story = OriginalCampaignFactory.createStory();

        this.npcEngine = new NpcRelationshipEngine(
                NpcDemoFactory.createDefinitions(),
                this.saveGame.getNpcRosterProgress()
        );
        if (npcEngine.wasProgressReconciled()) {
            this.saveGame = this.saveGame.withNpcRosterProgress(npcEngine.getProgress());
        }

        this.factionEngine = new FactionEngine(
                OriginalCampaignFactory.createFactions(),
                OriginalCampaignFactory.createConflicts(),
                OriginalCampaignFactory.createFactionMissions(),
                OriginalCampaignFactory.createFactionActions(),
                this.saveGame.getFactionProgress()
        );
        if (factionEngine.wasProgressReconciled()) {
            this.saveGame = this.saveGame.withFactionProgress(factionEngine.getProgress());
        }

        NarrativeProgress savedProgress = this.saveGame.getCampaignProgress();
        this.progressInitialized = !savedProgress.isStarted();
        NarrativeProgress prepared = progressInitialized
                ? seedInitialProgress(this.saveGame)
                : savedProgress;
        this.narrativeEngine = new NarrativeEngine(
                story,
                this.saveGame.getCharacter(),
                new RuleEngine(Objects.requireNonNull(diceRoller, "O dado da campanha é obrigatório.")),
                prepared
        );
        if (progressInitialized) {
            this.saveGame = this.saveGame.withCampaignProgress(narrativeEngine.getProgress());
        }
    }

    public CampaignResult choose(String choiceId) {
        NarrativeResult narrative = narrativeEngine.choose(choiceId);
        if (!narrative.isAccepted()) {
            return new CampaignResult(narrative, saveGame, Collections.emptyList());
        }

        saveGame = saveGame.withCampaignProgress(narrative.getProgress());
        ArrayList<String> consequences = new ArrayList<>();
        applyConsequences(choiceId, narrative.isSuccessfulPath(), consequences);
        return new CampaignResult(narrative, saveGame, consequences);
    }

    public SaveGame getSaveGame() { return saveGame; }
    public CampaignCodex getCodex() { return codex; }
    public NarrativeStory getStory() { return story; }
    public NarrativeScene getCurrentScene() { return narrativeEngine.getCurrentScene(); }
    public String getCurrentText() { return narrativeEngine.getCurrentText(); }
    public NarrativeProgress getProgress() { return narrativeEngine.getProgress(); }
    public List<NarrativeChoice> getAvailableChoices() { return narrativeEngine.getAvailableChoices(); }
    public boolean wasProgressInitialized() { return progressInitialized; }

    public String getLegacyContextSummary() {
        ArrayList<String> context = new ArrayList<>();
        for (String flag : getProgress().getFlags()) {
            if (flag.startsWith("legacy-")) context.add(legacyLabel(flag));
        }
        return context.isEmpty()
                ? "Nenhum acontecimento anterior alterou o início desta campanha."
                : String.join("\n", context);
    }

    private void applyConsequences(String choiceId, boolean successfulPath, List<String> messages) {
        WorldMemoryEngine world = new WorldMemoryEngine(saveGame.getWorldMemory());

        switch (choiceId) {
            case OriginalCampaignFactory.RALLY_IARA_CHOICE_ID -> {
                collect(world.recordNpcStatus(
                        NpcDemoFactory.IARA_ID,
                        NpcStatus.ALIVE,
                        choiceId,
                        "Iara assumiu a evacuação e entregou a missão do Véu."
                ), messages);
                firstResponse(world, choiceId, "iara", messages);
            }
            case OriginalCampaignFactory.RESCUE_REFUGEES_CHOICE_ID -> {
                CityStatus existingVillage = world.getMemory()
                        .findCityStatus(OriginalCampaignFactory.VILLAGE_ID)
                        .orElse(null);
                CityStatus resultingVillage = successfulPath || existingVillage == CityStatus.SAVED
                        ? CityStatus.SAVED
                        : CityStatus.STANDING;
                collect(world.recordCityStatus(
                        OriginalCampaignFactory.VILLAGE_ID,
                        resultingVillage,
                        choiceId,
                        successfulPath
                                ? "Os refugiados cruzaram a ponte e a Vila do Marco foi salva."
                                : "A Vila do Marco permaneceu de pé, mas parte dos refugiados se dispersou."
                ), messages);
                firstResponse(world, choiceId, successfulPath ? "refugees-saved" : "refugees-scattered", messages);
            }
            case OriginalCampaignFactory.READ_CINDERS_CHOICE_ID -> {
                if (successfulPath) {
                    collect(world.recordItemFound(
                            "voss-ash-seal", choiceId,
                            "O selo de Voss foi identificado nas cinzas da vila."
                    ), messages);
                }
                firstResponse(world, choiceId, successfulPath ? "voss-proof" : "ash-marked", messages);
            }
            case OriginalCampaignFactory.FOLLOW_WHISPERS_CHOICE_ID -> {
                if (successfulPath) {
                    collect(world.recordItemFound(
                            "whispering-woods-route", choiceId,
                            "Uma rota clandestina pela Mata dos Sussurros foi registrada."
                    ), messages);
                }
                firstResponse(world, choiceId, successfulPath ? "secret-route" : "observed", messages);
            }
            case OriginalCampaignFactory.RECRUIT_BRANN_CHOICE_ID -> {
                recruitAndBond(NpcDemoFactory.BRANN_ID, messages);
                companionDecision(world, choiceId, NpcDemoFactory.BRANN_ID, messages);
            }
            case OriginalCampaignFactory.RECRUIT_MAELIS_CHOICE_ID -> {
                recruitAndBond(NpcDemoFactory.MAELIS_ID, messages);
                companionDecision(world, choiceId, NpcDemoFactory.MAELIS_ID, messages);
            }
            case OriginalCampaignFactory.RECRUIT_VESPER_CHOICE_ID -> {
                recruitAndBond(NpcDemoFactory.VESPER_ID, messages);
                companionDecision(world, choiceId, NpcDemoFactory.VESPER_ID, messages);
            }
            case OriginalCampaignFactory.TRAVEL_ALONE_CHOICE_ID ->
                    companionDecision(world, choiceId, "alone", messages);
            case OriginalCampaignFactory.SUPPORT_CONCORD_CHOICE_ID -> {
                chooseFaction(
                        OriginalCampaignFactory.CONCORD_ACTION_ID,
                        OriginalCampaignFactory.CONCORD_MISSION_ID,
                        messages
                );
                allianceDecision(world, choiceId, FactionDemoFactory.CONCORD_ID, messages);
            }
            case OriginalCampaignFactory.SUPPORT_LEAGUE_CHOICE_ID -> {
                chooseFaction(
                        OriginalCampaignFactory.LEAGUE_ACTION_ID,
                        OriginalCampaignFactory.LEAGUE_MISSION_ID,
                        messages
                );
                allianceDecision(world, choiceId, FactionDemoFactory.LEAGUE_ID, messages);
            }
            case OriginalCampaignFactory.SUPPORT_CIRCLE_CHOICE_ID -> {
                chooseFaction(
                        OriginalCampaignFactory.CIRCLE_ACTION_ID,
                        OriginalCampaignFactory.CIRCLE_MISSION_ID,
                        messages
                );
                allianceDecision(world, choiceId, FactionDemoFactory.CIRCLE_ID, messages);
            }
            case OriginalCampaignFactory.REMAIN_INDEPENDENT_CHOICE_ID ->
                    allianceDecision(world, choiceId, "independent", messages);
            case OriginalCampaignFactory.CONCORD_DEFEND_CHOICE_ID,
                    OriginalCampaignFactory.CONCORD_PARLEY_CHOICE_ID -> {
                completeFactionMission(OriginalCampaignFactory.CONCORD_MISSION_ID, messages);
                entryDecision(world, choiceId, successfulPath, messages);
            }
            case OriginalCampaignFactory.LEAGUE_MAP_CHOICE_ID,
                    OriginalCampaignFactory.LEAGUE_FREE_CHOICE_ID -> {
                completeFactionMission(OriginalCampaignFactory.LEAGUE_MISSION_ID, messages);
                entryDecision(world, choiceId, successfulPath, messages);
            }
            case OriginalCampaignFactory.CIRCLE_MASK_CHOICE_ID,
                    OriginalCampaignFactory.CIRCLE_DEBT_CHOICE_ID -> {
                completeFactionMission(OriginalCampaignFactory.CIRCLE_MISSION_ID, messages);
                entryDecision(world, choiceId, successfulPath, messages);
            }
            case OriginalCampaignFactory.ALONE_WARDS_CHOICE_ID,
                    OriginalCampaignFactory.ALONE_FORCE_CHOICE_ID ->
                    entryDecision(world, choiceId, successfulPath, messages);
            case OriginalCampaignFactory.END_GUARD_CHOICE_ID ->
                    finalDecision(world, choiceId, "guard", true, false, messages);
            case OriginalCampaignFactory.END_FREE_CHOICE_ID ->
                    finalDecision(world, choiceId, "free", true, false, messages);
            case OriginalCampaignFactory.END_ASH_CHOICE_ID ->
                    finalDecision(world, choiceId, "ash", true, false, messages);
            case OriginalCampaignFactory.END_DESTROY_CHOICE_ID ->
                    finalDecision(world, choiceId, "destroy", true, true, messages);
            case OriginalCampaignFactory.END_SURRENDER_CHOICE_ID ->
                    finalDecision(world, choiceId, "voss", false, false, messages);
            default -> { }
        }

        if (!world.getMemory().equals(saveGame.getWorldMemory())) {
            saveGame = saveGame.withWorldMemory(world.getMemory()).withCampaignProgress(narrativeEngine.getProgress());
        }
    }

    private void firstResponse(
            WorldMemoryEngine world,
            String sourceId,
            String outcome,
            List<String> messages
    ) {
        collect(world.recordImportantDecision(
                "campaign-first-response", outcome, sourceId,
                "A primeira resposta às cinzas definiu como a fronteira recordará o início da crise."
        ), messages);
    }

    private void companionDecision(
            WorldMemoryEngine world,
            String sourceId,
            String companionId,
            List<String> messages
    ) {
        collect(world.recordImportantDecision(
                "campaign-companion", companionId, sourceId,
                "A companhia escolhida para alcançar o Observatório Partido foi registrada."
        ), messages);
    }

    private void allianceDecision(
            WorldMemoryEngine world,
            String sourceId,
            String alliance,
            List<String> messages
    ) {
        collect(world.recordImportantDecision(
                "campaign-alliance", alliance, sourceId,
                "A posição política assumida durante a Crise do Véu foi registrada."
        ), messages);
    }

    private void entryDecision(
            WorldMemoryEngine world,
            String sourceId,
            boolean success,
            List<String> messages
    ) {
        collect(world.recordImportantDecision(
                "campaign-observatory-entry", sourceId + (success ? "-success" : "-cost"), sourceId,
                "A forma de entrada no Observatório Partido deixou consequências permanentes."
        ), messages);
    }

    private void finalDecision(
            WorldMemoryEngine world,
            String sourceId,
            String outcome,
            boolean frontierSaved,
            boolean vossDied,
            List<String> messages
    ) {
        collect(world.recordItemFound(
                OriginalCampaignFactory.HEART_ITEM_ID,
                sourceId,
                "O Coração do Véu foi encontrado no Observatório Partido."
        ), messages);
        collect(world.recordImportantDecision(
                OriginalCampaignFactory.FINAL_DECISION_ID,
                outcome,
                sourceId,
                "O destino final do Véu foi decidido: " + outcome + "."
        ), messages);
        if (frontierSaved) {
            collect(world.completeQuest(
                    OriginalCampaignFactory.WORLD_QUEST_ID,
                    outcome,
                    sourceId,
                    "A Crise do Véu foi encerrada."
            ), messages);
            if (world.getMemory().findCityStatus(OriginalCampaignFactory.VILLAGE_ID)
                    .orElse(null) == CityStatus.DESTROYED) {
                messages.add("A fronteira foi protegida, mas a Vila do Marco permanece destruída.");
            } else {
                collect(world.recordCityStatus(
                        OriginalCampaignFactory.VILLAGE_ID,
                        CityStatus.SAVED,
                        sourceId,
                        "A Vila do Marco sobreviveu ao desfecho do Véu."
                ), messages);
            }
            collect(world.markFactionEnemy(
                    "voss-regency",
                    sourceId,
                    "Os remanescentes da regência de Voss tornaram-se inimigos."
            ), messages);
        } else {
            collect(world.failQuest(
                    OriginalCampaignFactory.WORLD_QUEST_ID,
                    outcome,
                    sourceId,
                    "Voss venceu a Crise do Véu."
            ), messages);
            String betrayed = selectedCompanionId();
            if (!betrayed.isEmpty()) {
                collect(world.recordBetrayal(
                        betrayed,
                        sourceId,
                        "A rendição a Voss traiu a confiança do companheiro escolhido."
                ), messages);
            }
        }
        collect(world.recordNpcStatus(
                OriginalCampaignFactory.VOSS_ID,
                vossDied ? NpcStatus.DEAD : NpcStatus.ALIVE,
                sourceId,
                vossDied ? "Voss morreu com a destruição do Coração." : "Voss sobreviveu ao confronto final."
        ), messages);
    }

    private void recruitAndBond(String npcId, List<String> messages) {
        NpcRelationshipResult recruit = npcEngine.recruit(npcId);
        addSystemMessage(recruit.isAccepted(), recruit.isChanged(), recruit.getMessage(), messages);
        NpcRelationshipResult interaction = npcEngine.interact(
                npcId,
                OriginalCampaignFactory.companionInteraction(npcId)
        );
        addSystemMessage(interaction.isAccepted(), interaction.isChanged(), interaction.getMessage(), messages);
        saveGame = saveGame.withNpcRosterProgress(npcEngine.getProgress())
                .withCampaignProgress(narrativeEngine.getProgress());
    }

    private void chooseFaction(String actionId, String missionId, List<String> messages) {
        FactionResult action = factionEngine.resolveAction(actionId);
        addSystemMessage(action.isAccepted(), action.isChanged(), action.getMessage(), messages);
        FactionResult mission = factionEngine.acceptMission(missionId);
        addSystemMessage(mission.isAccepted(), mission.isChanged(), mission.getMessage(), messages);
        saveGame = saveGame.withFactionProgress(factionEngine.getProgress())
                .withCampaignProgress(narrativeEngine.getProgress());
    }

    private void completeFactionMission(String missionId, List<String> messages) {
        FactionResult result = factionEngine.completeMission(missionId);
        addSystemMessage(result.isAccepted(), result.isChanged(), result.getMessage(), messages);
        saveGame = saveGame.withFactionProgress(factionEngine.getProgress())
                .withCampaignProgress(narrativeEngine.getProgress());
    }

    private String selectedCompanionId() {
        if (getProgress().hasFlag(OriginalCampaignFactory.ALLY_BRANN_FLAG)) return NpcDemoFactory.BRANN_ID;
        if (getProgress().hasFlag(OriginalCampaignFactory.ALLY_MAELIS_FLAG)) return NpcDemoFactory.MAELIS_ID;
        if (getProgress().hasFlag(OriginalCampaignFactory.ALLY_VESPER_FLAG)) return NpcDemoFactory.VESPER_ID;
        return "";
    }

    private static void collect(WorldMemoryUpdate update, List<String> messages) {
        addSystemMessage(update.isAccepted(), update.isChanged(), update.getMessage(), messages);
    }

    private static void addSystemMessage(
            boolean accepted,
            boolean changed,
            String message,
            List<String> messages
    ) {
        if (changed) messages.add(message);
        else if (!accepted) messages.add("Conflito preservado: " + message);
    }

    private static NarrativeProgress seedInitialProgress(SaveGame save) {
        LinkedHashSet<String> flags = new LinkedHashSet<>();
        flags.add("campaign-started");
        if (save.getWorldMemory().findNpcStatus(NpcDemoFactory.IARA_ID).orElse(null) == NpcStatus.DEAD) {
            flags.add("legacy-iara-dead");
        }
        CityStatus village = save.getWorldMemory()
                .findCityStatus(OriginalCampaignFactory.VILLAGE_ID)
                .orElse(null);
        if (village == CityStatus.SAVED) flags.add("legacy-village-saved");
        if (village == CityStatus.DESTROYED) flags.add("legacy-village-destroyed");
        if (save.getFactionProgress().getReputation(FactionDemoFactory.CONCORD_ID) >= 30) {
            flags.add("legacy-concord-favored");
        }
        if (save.getFactionProgress().getReputation(FactionDemoFactory.LEAGUE_ID) >= 30) {
            flags.add("legacy-league-favored");
        }
        if (save.getFactionProgress().getReputation(FactionDemoFactory.CIRCLE_ID) >= 30) {
            flags.add("legacy-circle-favored");
        }
        addCompanionLegacyFlags(
                save.getWorldMemory(), save.getNpcRosterProgress(), NpcDemoFactory.BRANN_ID,
                "legacy-brann-active", "legacy-brann-unavailable", flags
        );
        addCompanionLegacyFlags(
                save.getWorldMemory(), save.getNpcRosterProgress(), NpcDemoFactory.MAELIS_ID,
                "legacy-maelis-active", "legacy-maelis-unavailable", flags
        );
        addCompanionLegacyFlags(
                save.getWorldMemory(), save.getNpcRosterProgress(), NpcDemoFactory.VESPER_ID,
                "legacy-vesper-active", "legacy-vesper-unavailable", flags
        );

        LinkedHashMap<String, QuestProgress> quests = new LinkedHashMap<>();
        quests.put(OriginalCampaignFactory.QUEST_EMBERS_ID, QuestProgress.active());
        return NarrativeProgress.restore(
                OriginalCampaignFactory.STORY_ID,
                OriginalCampaignFactory.VILLAGE_SCENE_ID,
                flags,
                Collections.emptyList(),
                quests,
                ""
        );
    }

    private static void addCompanionLegacyFlags(
            WorldMemory worldMemory,
            NpcRosterProgress roster,
            String npcId,
            String activeFlag,
            String unavailableFlag,
            LinkedHashSet<String> flags
    ) {
        if (worldMemory.findNpcStatus(npcId).orElse(null) == NpcStatus.DEAD) {
            flags.add(unavailableFlag);
            return;
        }
        roster.findRelationship(npcId).ifPresent(state -> {
            CompanionStatus status = state.getCompanionStatus();
            if (status == CompanionStatus.ACTIVE || status == CompanionStatus.HELPING) flags.add(activeFlag);
            if (status.isTerminal()) flags.add(unavailableFlag);
        });
    }

    private static String legacyLabel(String flag) {
        return switch (flag) {
            case "legacy-iara-dead" -> "Iara já estava morta; sua mensagem substitui o encontro.";
            case "legacy-village-saved" -> "A antiga salvação da Vila do Marco é reconhecida.";
            case "legacy-village-destroyed" -> "A destruição anterior da vila permanece irreversível.";
            case "legacy-concord-favored" -> "O Concordato reconhece sua reputação anterior.";
            case "legacy-league-favored" -> "A Liga reconhece sua reputação anterior.";
            case "legacy-circle-favored" -> "O Círculo reconhece sua reputação anterior.";
            case "legacy-brann-active" -> "Brann já viajava com o grupo.";
            case "legacy-maelis-active" -> "Maelis já viajava com o grupo.";
            case "legacy-vesper-active" -> "Vesper já viajava com o grupo.";
            case "legacy-brann-unavailable" -> "Brann não pode retornar depois do rompimento anterior.";
            case "legacy-maelis-unavailable" -> "Maelis não pode retornar depois do rompimento anterior.";
            case "legacy-vesper-unavailable" -> "Vesper não pode retornar depois do rompimento anterior.";
            default -> flag;
        };
    }
}

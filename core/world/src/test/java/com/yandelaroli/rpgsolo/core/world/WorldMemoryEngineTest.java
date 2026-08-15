package com.yandelaroli.rpgsolo.core.world;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertTrue;

import com.yandelaroli.rpgsolo.core.model.CityStatus;
import com.yandelaroli.rpgsolo.core.model.NpcStatus;
import com.yandelaroli.rpgsolo.core.model.QuestStatus;
import com.yandelaroli.rpgsolo.core.model.WorldMemory;
import com.yandelaroli.rpgsolo.core.model.WorldMemoryEvent;
import com.yandelaroli.rpgsolo.core.model.WorldMemoryEventType;

import org.junit.Test;

import java.util.List;

public class WorldMemoryEngineTest {
    private static final String SOURCE = "test-scene";

    @Test
    public void npcCanDieButCannotSilentlyReturnToLife() {
        WorldMemoryEngine engine = engine();

        assertTrue(engine.recordNpcStatus("npc", NpcStatus.ALIVE, SOURCE, "NPC visto vivo.").isChanged());
        assertTrue(engine.recordNpcStatus("npc", NpcStatus.DEAD, SOURCE, "NPC morreu.").isChanged());
        WorldMemoryUpdate resurrection = engine.recordNpcStatus(
                "npc", NpcStatus.ALIVE, SOURCE, "Tentativa de ressuscitar."
        );

        assertFalse(resurrection.isAccepted());
        assertFalse(resurrection.isChanged());
        assertEquals(NpcStatus.DEAD, engine.getMemory().findNpcStatus("npc").orElseThrow());
        assertEquals(2, engine.getMemory().getHistory().size());
    }

    @Test
    public void identicalNpcUpdateIsIdempotent() {
        WorldMemoryEngine engine = engine();
        engine.recordNpcStatus("npc", NpcStatus.ALIVE, SOURCE, "NPC visto vivo.");

        WorldMemoryUpdate duplicate = engine.recordNpcStatus(
                "npc", NpcStatus.ALIVE, SOURCE, "NPC ainda está vivo."
        );

        assertTrue(duplicate.isAccepted());
        assertFalse(duplicate.isChanged());
        assertFalse(duplicate.getEvent().isPresent());
        assertEquals(1, engine.getMemory().getHistory().size());
    }

    @Test
    public void savedCityMayLaterBeDestroyedButNotRestoredWithoutARebuildRule() {
        WorldMemoryEngine engine = engine();
        engine.recordCityStatus("city", CityStatus.SAVED, SOURCE, "Cidade salva.");
        assertTrue(engine.recordCityStatus(
                "city", CityStatus.DESTROYED, SOURCE, "Cidade destruída depois."
        ).isChanged());

        WorldMemoryUpdate contradiction = engine.recordCityStatus(
                "city", CityStatus.SAVED, SOURCE, "Cidade salva outra vez."
        );

        assertFalse(contradiction.isAccepted());
        assertEquals(CityStatus.DESTROYED, engine.getMemory().findCityStatus("city").orElseThrow());
    }

    @Test
    public void activeQuestCanCompleteOnlyOnce() {
        WorldMemoryEngine engine = engine();
        assertTrue(engine.startQuest("quest", SOURCE, "Missão iniciada.").isChanged());
        assertTrue(engine.completeQuest("quest", "peace", SOURCE, "Missão concluída.").isChanged());

        WorldMemoryUpdate otherEnding = engine.completeQuest(
                "quest", "violence", SOURCE, "Outro desfecho."
        );

        assertFalse(otherEnding.isAccepted());
        assertEquals(QuestStatus.COMPLETED, engine.getMemory().getQuestProgress("quest").getStatus());
        assertEquals("peace", engine.getMemory().getQuestProgress("quest").getOutcomeId());
    }

    @Test
    public void directQuestCompletionAndExactReplayAreSupported() {
        WorldMemoryEngine engine = engine();
        engine.completeQuest("quest", "evidence", SOURCE, "Missão concluída.");

        WorldMemoryUpdate replay = engine.completeQuest(
                "quest", "evidence", SOURCE, "O mesmo desfecho foi importado de novo."
        );

        assertTrue(replay.isAccepted());
        assertFalse(replay.isChanged());
        assertEquals(1, engine.getMemory().getHistory().size());
    }

    @Test
    public void failedQuestCannotLaterBeCompleted() {
        WorldMemoryEngine engine = engine();
        engine.failQuest("quest", "abandoned", SOURCE, "Missão falhou.");

        WorldMemoryUpdate completion = engine.completeQuest(
                "quest", "late-win", SOURCE, "Conclusão tardia."
        );

        assertFalse(completion.isAccepted());
        assertEquals(QuestStatus.FAILED, engine.getMemory().getQuestProgress("quest").getStatus());
    }

    @Test
    public void setFactsAreRecordedOnlyOnce() {
        WorldMemoryEngine engine = engine();
        assertTrue(engine.markFactionEnemy("faction", SOURCE, "Facção inimiga.").isChanged());
        assertTrue(engine.recordBetrayal("companion", SOURCE, "Companheiro traído.").isChanged());
        assertTrue(engine.recordItemFound("artifact", SOURCE, "Artefato encontrado.").isChanged());

        assertFalse(engine.markFactionEnemy("faction", SOURCE, "Repetição.").isChanged());
        assertFalse(engine.recordBetrayal("companion", SOURCE, "Repetição.").isChanged());
        assertFalse(engine.recordItemFound("artifact", SOURCE, "Repetição.").isChanged());
        assertTrue(engine.getMemory().isFactionEnemy("faction"));
        assertTrue(engine.getMemory().hasBetrayedCharacter("companion"));
        assertTrue(engine.getMemory().hasFoundItem("artifact"));
        assertEquals(3, engine.getMemory().getHistory().size());
    }

    @Test
    public void importantDecisionLocksItsOutcome() {
        WorldMemoryEngine engine = engine();
        engine.recordImportantDecision("verdict", "open", SOURCE, "A ponte abriu.");
        WorldMemoryUpdate replay = engine.recordImportantDecision(
                "verdict", "open", SOURCE, "Importado novamente."
        );
        WorldMemoryUpdate conflict = engine.recordImportantDecision(
                "verdict", "close", SOURCE, "A ponte fechou."
        );

        assertTrue(replay.isAccepted());
        assertFalse(replay.isChanged());
        assertFalse(conflict.isAccepted());
        assertEquals(
                "open",
                engine.getMemory().findImportantDecision("verdict").orElseThrow().getOutcomeId()
        );
    }

    @Test
    public void eventsKeepContinuousOrderAndAuditMetadata() {
        WorldMemoryEngine engine = engine();
        engine.recordItemFound("seal", SOURCE, "Selo encontrado.");
        engine.markFactionEnemy("order", SOURCE, "Ordem hostil.");

        List<WorldMemoryEvent> history = engine.getMemory().getHistory();
        assertEquals(1, history.get(0).getSequence());
        assertEquals(2, history.get(1).getSequence());
        assertEquals(WorldMemoryEventType.ITEM_FOUND, history.get(0).getType());
        assertEquals("seal", history.get(0).getSubjectId());
        assertEquals("FOUND", history.get(0).getNewValue());
        assertEquals(SOURCE, history.get(0).getSourceId());
    }

    @Test
    public void previousSnapshotsRemainUnchanged() {
        WorldMemoryEngine engine = engine();
        WorldMemory before = engine.getMemory();
        WorldMemoryUpdate update = engine.recordItemFound("seal", SOURCE, "Selo encontrado.");

        assertNotSame(before, update.getMemory());
        assertFalse(before.hasFoundItem("seal"));
        assertTrue(update.getMemory().hasFoundItem("seal"));
    }

    @Test
    public void demoCoversEveryRequiredMemoryCategoryAndCanBeReplayed() {
        WorldMemoryEngine engine = engine();
        List<WorldMemoryUpdate> first = WorldMemoryDemoFactory.populate(engine);
        List<WorldMemoryUpdate> replay = WorldMemoryDemoFactory.populate(engine);

        assertEquals(9, first.size());
        assertTrue(first.stream().allMatch(WorldMemoryUpdate::isChanged));
        assertTrue(replay.stream().allMatch(update -> update.isAccepted() && !update.isChanged()));
        assertEquals(NpcStatus.ALIVE, engine.getMemory().findNpcStatus(
                WorldMemoryDemoFactory.ALIVE_NPC_ID
        ).orElseThrow());
        assertEquals(NpcStatus.DEAD, engine.getMemory().findNpcStatus(
                WorldMemoryDemoFactory.DEAD_NPC_ID
        ).orElseThrow());
        assertEquals(CityStatus.SAVED, engine.getMemory().findCityStatus(
                WorldMemoryDemoFactory.SAVED_CITY_ID
        ).orElseThrow());
        assertEquals(CityStatus.DESTROYED, engine.getMemory().findCityStatus(
                WorldMemoryDemoFactory.DESTROYED_CITY_ID
        ).orElseThrow());
        assertEquals(QuestStatus.COMPLETED, engine.getMemory().getQuestProgress(
                WorldMemoryDemoFactory.QUEST_ID
        ).getStatus());
        assertTrue(engine.getMemory().isFactionEnemy(WorldMemoryDemoFactory.ENEMY_FACTION_ID));
        assertTrue(engine.getMemory().hasBetrayedCharacter(WorldMemoryDemoFactory.BETRAYED_CHARACTER_ID));
        assertTrue(engine.getMemory().hasFoundItem(WorldMemoryDemoFactory.FOUND_ITEM_ID));
        assertTrue(engine.getMemory().findImportantDecision(WorldMemoryDemoFactory.DECISION_ID).isPresent());
        assertEquals(9, engine.getMemory().getFactCount());
        assertEquals(9, engine.getMemory().getHistory().size());
    }

    @Test(expected = IllegalArgumentException.class)
    public void blankIdentifiersAreRejected() {
        engine().recordItemFound(" ", SOURCE, "Resumo.");
    }

    private WorldMemoryEngine engine() {
        return new WorldMemoryEngine(WorldMemory.empty());
    }
}

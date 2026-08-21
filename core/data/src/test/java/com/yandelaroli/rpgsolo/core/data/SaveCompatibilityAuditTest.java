package com.yandelaroli.rpgsolo.core.data;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.yandelaroli.rpgsolo.core.model.Attribute;
import com.yandelaroli.rpgsolo.core.model.CharacterBuilder;
import com.yandelaroli.rpgsolo.core.model.CharacterProfile;
import com.yandelaroli.rpgsolo.core.model.EquipmentSlot;
import com.yandelaroli.rpgsolo.core.model.ExplorationProgress;
import com.yandelaroli.rpgsolo.core.model.InventoryProgress;
import com.yandelaroli.rpgsolo.core.model.NarrativeProgress;
import com.yandelaroli.rpgsolo.core.model.ProceduralContentType;
import com.yandelaroli.rpgsolo.core.model.ProceduralProgress;
import com.yandelaroli.rpgsolo.core.model.ProceduralRecord;
import com.yandelaroli.rpgsolo.core.model.SaveGame;
import com.yandelaroli.rpgsolo.core.model.Skill;
import com.yandelaroli.rpgsolo.core.model.Specialization;
import com.yandelaroli.rpgsolo.core.model.Talent;
import com.yandelaroli.rpgsolo.core.model.WorldPosition;

import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;

import org.junit.Test;

public class SaveCompatibilityAuditTest {
    private final SaveCompatibilityAudit audit = new SaveCompatibilityAudit();

    @Test
    public void migratesAllHistoricalSchemasAndReopensEachCanonicalPayload() {
        SaveCompatibilityAudit.Report report = audit.inspect(richSave());

        assertTrue(report.getIssues().toString(), report.isSuccessful());
        assertEquals(10, report.getSuccessfulSchemaCount());
        assertEquals(Arrays.asList(1, 2, 3, 4, 5, 6, 7, 8, 9, 10),
                report.getCheckedSchemaVersions());
    }

    @Test
    public void freshSaveAlsoPassesTheCompleteCompatibilityMatrix() {
        SaveCompatibilityAudit.Report report = audit.inspect(SaveGame.newGame(character()));

        assertTrue(report.getIssues().toString(), report.isSuccessful());
        assertEquals(10, report.getSuccessfulSchemaCount());
    }

    @Test
    public void advancedCharacterDoesNotDuplicateRetroactiveProgressionPoints() {
        CharacterProfile advanced = character().gainExperience(700)
                .spendSkillPoint(Skill.MEDICINE)
                .spendTalentPoint(Talent.QUICK_LEARNER)
                .spendSpecializationPoint(Specialization.WAYFINDER);

        SaveCompatibilityAudit.Report report = audit.inspect(
                SaveGame.newGame(advanced).withCampaignProgress(
                        NarrativeProgress.started("campaign-veil-of-ashes", "campaign-village-mark")
                )
        );

        assertTrue(report.getIssues().toString(), report.isSuccessful());
    }

    @Test
    public void preservesProceduralHistoryAndIndependentCampaignScope() {
        SaveCompatibilityAudit.Report report = audit.inspect(richSave());

        assertTrue(report.getIssues().toString(), report.isSuccessful());
        assertTrue(report.getCheckedSchemaVersions().contains(9));
        assertTrue(report.getCheckedSchemaVersions().contains(10));
    }

    @Test
    public void compatibilityReportCollectionsRemainImmutable() {
        SaveCompatibilityAudit.Report report = audit.inspect(richSave());

        assertThrows(UnsupportedOperationException.class, () -> report.getCheckedSchemaVersions().clear());
        assertThrows(UnsupportedOperationException.class, () -> report.getIssues().clear());
    }

    @Test
    public void nullSaveIsRejectedBeforeMigration() {
        assertThrows(NullPointerException.class, () -> audit.inspect(null));
    }

    private static SaveGame richSave() {
        LinkedHashMap<String, Integer> items = new LinkedHashMap<>();
        items.put("iron-sword", 1);
        EnumMap<EquipmentSlot, String> equipped = new EnumMap<>(EquipmentSlot.class);
        equipped.put(EquipmentSlot.MAIN_HAND, "iron-sword");
        InventoryProgress inventory = InventoryProgress.restore(
                items,
                equipped,
                new LinkedHashSet<>(Collections.singletonList("iron-sword")),
                Collections.emptyList()
        );
        ProceduralProgress procedural = ProceduralProgress.initial(9942L).append(
                new ProceduralRecord(
                        1,
                        ProceduralContentType.ENEMY,
                        7001L,
                        "generated-raider",
                        "Saqueador",
                        "Inimigo secundário.",
                        Collections.singletonMap("Bioma", "Ruínas")
                )
        );
        ExplorationProgress exploration = ExplorationProgress.initial(new WorldPosition(5, 4))
                .arriveAt(new WorldPosition(6, 4), "lantern-bridge", 2, true);

        return SaveGame.newGame(character().gainExperience(700))
                .withExplorationProgress(exploration)
                .withNarrativeProgress(NarrativeProgress.started("bridge-demo", "closed-gate"))
                .withCampaignProgress(NarrativeProgress.started("campaign-veil-of-ashes", "campaign-village-mark"))
                .withInventoryProgress(inventory)
                .withProceduralProgress(procedural);
    }

    private static CharacterProfile character() {
        return new CharacterBuilder()
                .setName("Edda")
                .setAttribute(Attribute.STRENGTH, 3)
                .setAttribute(Attribute.AGILITY, 3)
                .setAttribute(Attribute.VIGOR, 3)
                .setAttribute(Attribute.INTELLECT, 2)
                .setAttribute(Attribute.PERCEPTION, 2)
                .setAttribute(Attribute.PRESENCE, 1)
                .setSkills(EnumSet.of(Skill.MELEE, Skill.RANGED, Skill.SURVIVAL))
                .build();
    }
}

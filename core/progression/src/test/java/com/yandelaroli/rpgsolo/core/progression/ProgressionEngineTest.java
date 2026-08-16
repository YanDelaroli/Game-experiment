package com.yandelaroli.rpgsolo.core.progression;

import com.yandelaroli.rpgsolo.core.model.Appearance;
import com.yandelaroli.rpgsolo.core.model.Attribute;
import com.yandelaroli.rpgsolo.core.model.CharacterBuilder;
import com.yandelaroli.rpgsolo.core.model.CharacterProfile;
import com.yandelaroli.rpgsolo.core.model.Flaw;
import com.yandelaroli.rpgsolo.core.model.Origin;
import com.yandelaroli.rpgsolo.core.model.Skill;
import com.yandelaroli.rpgsolo.core.model.Specialization;
import com.yandelaroli.rpgsolo.core.model.Talent;

import org.junit.Test;

import java.util.EnumMap;
import java.util.EnumSet;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ProgressionEngineTest {
    @Test
    public void awardsMultipleLevelsAndReportsEveryCurrency() {
        ProgressionEngine engine = new ProgressionEngine(character());

        ProgressionResult result = engine.awardExperience(700);

        assertTrue(result.isAccepted());
        assertTrue(result.isChanged());
        assertEquals(4, result.getLevelsGained());
        assertEquals(5, result.getCharacter().getLevel());
        assertEquals(4, result.getCharacter().getUnspentAttributePoints());
        assertEquals(2, result.getCharacter().getUnspentSkillPoints());
        assertEquals(1, result.getCharacter().getUnspentTalentPoints());
        assertEquals(1, result.getCharacter().getUnspentSpecializationPoints());
    }

    @Test
    public void rejectsSpendingWithoutPointsWithoutChangingProfile() {
        CharacterProfile initial = character();
        ProgressionEngine engine = new ProgressionEngine(initial);

        ProgressionResult result = engine.increaseAttribute(Attribute.STRENGTH);

        assertFalse(result.isAccepted());
        assertFalse(result.isChanged());
        assertTrue(initial == engine.getCharacter());
    }

    @Test
    public void trainsMedicineAndUnlocksFirstAid() {
        ProgressionEngine engine = levelFiveEngine();

        ProgressionResult result = engine.trainSkill(Skill.MEDICINE);

        assertTrue(result.isChanged());
        assertTrue(engine.getCharacter().getTrainedSkills().contains(Skill.MEDICINE));
        assertTrue(engine.getUnlockedAbilities().contains(ProgressionAbility.FIRST_AID));
    }

    @Test
    public void unlocksWayfinderOnlyAfterAttributeAndSkillRequirements() {
        ProgressionEngine engine = levelFiveEngine();

        ProgressionResult blocked = engine.unlockSpecialization(Specialization.WAYFINDER);
        engine.increaseAttribute(Attribute.PERCEPTION);
        engine.increaseAttribute(Attribute.PERCEPTION);
        ProgressionResult unlocked = engine.unlockSpecialization(Specialization.WAYFINDER);

        assertFalse(blocked.isAccepted());
        assertTrue(blocked.getMessage().contains("Percepção"));
        assertTrue(unlocked.isChanged());
        assertTrue(engine.getCharacter().getSpecializations().contains(Specialization.WAYFINDER));
        assertTrue(engine.getUnlockedAbilities().contains(ProgressionAbility.CONCUSSIVE_SHOT));
        assertEquals(1, engine.getBonuses().getRangedAttackBonus());
        assertEquals(1, engine.getBonuses().getActionCheckBonus());
    }

    @Test
    public void specializationCannotBeUnlockedTwice() {
        ProgressionEngine engine = levelFiveEngine();
        engine.increaseAttribute(Attribute.PERCEPTION);
        engine.increaseAttribute(Attribute.PERCEPTION);
        engine.unlockSpecialization(Specialization.WAYFINDER);

        ProgressionResult duplicate = engine.unlockSpecialization(Specialization.WAYFINDER);

        assertFalse(duplicate.isAccepted());
        assertEquals(0, engine.getCharacter().getUnspentSpecializationPoints());
    }

    @Test
    public void unlocksAdditionalTalentWithoutReplacingPrimaryTalent() {
        ProgressionEngine engine = levelFiveEngine();

        ProgressionResult result = engine.unlockTalent(Talent.QUICK_LEARNER);

        assertTrue(result.isChanged());
        assertEquals(Talent.TOUGH, engine.getCharacter().getTalent());
        assertEquals(2, engine.getCharacter().getTalents().size());
    }

    @Test
    public void quickLearnerUnlockedLaterAppliesToFutureExperience() {
        ProgressionEngine engine = levelFiveEngine();
        engine.unlockTalent(Talent.QUICK_LEARNER);

        engine.awardExperience(100);

        assertEquals(110, engine.getCharacter().getExperience());
    }

    @Test
    public void bonusesFromMultipleRestoredSpecializationsAreAccumulated() {
        CharacterProfile restored = restoredWithSpecializations(
                EnumSet.of(Specialization.VANGUARD, Specialization.RUNESAGE)
        );

        ProgressionBonuses bonuses = new ProgressionEngine(restored).getBonuses();

        assertEquals(5, bonuses.getMaxHealthBonus());
        assertEquals(5, bonuses.getMaxEnergyBonus());
        assertEquals(1, bonuses.getMeleeAttackBonus());
        assertEquals(1, bonuses.getDefenseBonus());
        assertEquals(1, bonuses.getActionCheckBonus());
    }

    @Test
    public void zeroExperienceIsAcceptedButDoesNotChangeState() {
        CharacterProfile initial = character();
        ProgressionResult result = new ProgressionEngine(initial).awardExperience(0);

        assertTrue(result.isAccepted());
        assertFalse(result.isChanged());
        assertTrue(initial == result.getCharacter());
    }

    @Test
    public void catalogDefinesEverySpecializationExactlyOnce() {
        assertEquals(Specialization.values().length, ProgressionCatalog.definitions().size());
        for (Specialization specialization : Specialization.values()) {
            assertEquals(specialization, ProgressionCatalog.require(specialization).getSpecialization());
        }
    }

    private ProgressionEngine levelFiveEngine() {
        ProgressionEngine engine = new ProgressionEngine(character());
        engine.awardExperience(700);
        return engine;
    }

    private CharacterProfile character() {
        return new CharacterBuilder()
                .setName("Nara")
                .setOrigin(Origin.WARDEN)
                .setAttribute(Attribute.STRENGTH, 3)
                .setAttribute(Attribute.AGILITY, 3)
                .setAttribute(Attribute.VIGOR, 3)
                .setAttribute(Attribute.INTELLECT, 2)
                .setAttribute(Attribute.PERCEPTION, 2)
                .setAttribute(Attribute.PRESENCE, 1)
                .setSkills(EnumSet.of(Skill.MELEE, Skill.RANGED, Skill.SURVIVAL))
                .setTalent(Talent.TOUGH)
                .build();
    }

    private CharacterProfile restoredWithSpecializations(EnumSet<Specialization> specializations) {
        EnumMap<Attribute, Integer> attributes = new EnumMap<>(Attribute.class);
        for (Attribute attribute : Attribute.values()) attributes.put(attribute, 4);
        return CharacterProfile.restore(
                "advanced", "Nara", Appearance.defaultAppearance(), Origin.WARDEN,
                attributes,
                EnumSet.of(Skill.MELEE, Skill.RANGED, Skill.SURVIVAL, Skill.LORE),
                Talent.TOUGH,
                EnumSet.of(Talent.TOUGH),
                specializations,
                Flaw.NAIVE,
                10, 0, 0, 0, 0, 0, 50, 20
        );
    }
}

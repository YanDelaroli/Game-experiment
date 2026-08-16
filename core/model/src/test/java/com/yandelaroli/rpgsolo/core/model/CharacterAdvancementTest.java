package com.yandelaroli.rpgsolo.core.model;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class CharacterAdvancementTest {
    @Test
    public void levelFiveAwardsEveryProgressionCurrencyOnItsSchedule() {
        CharacterProfile character = CharacterBuilderTest.validBuilder().build().gainExperience(700);

        assertEquals(5, character.getLevel());
        assertEquals(4, character.getUnspentAttributePoints());
        assertEquals(1, character.getUnspentTalentPoints());
        assertEquals(2, character.getUnspentSkillPoints());
        assertEquals(1, character.getUnspentSpecializationPoints());
    }

    @Test
    public void spendingVigorPreservesWoundsWhileIncreasingMaximumHealth() {
        CharacterProfile leveled = CharacterBuilderTest.validBuilder().build().gainExperience(100);
        CharacterProfile wounded = leveled.withResources(leveled.getMaxHealth() - 7, leveled.getMaxEnergy());
        int previousMaximum = wounded.getMaxHealth();

        CharacterProfile advanced = wounded.spendAttributePoint(Attribute.VIGOR);

        assertEquals(previousMaximum + 5, advanced.getMaxHealth());
        assertEquals(advanced.getMaxHealth() - 7, advanced.getCurrentHealth());
        assertEquals(0, advanced.getUnspentAttributePoints());
    }

    @Test
    public void learnedTalentsAccumulateInsteadOfReplacingTheStartingTalent() {
        CharacterProfile leveled = CharacterBuilderTest.validBuilder()
                .setTalent(Talent.TOUGH)
                .build()
                .gainExperience(250);
        int previousEnergy = leveled.getMaxEnergy();

        CharacterProfile advanced = leveled.spendTalentPoint(Talent.ENERGIZED);

        assertEquals(Talent.TOUGH, advanced.getTalent());
        assertTrue(advanced.getTalents().contains(Talent.TOUGH));
        assertTrue(advanced.getTalents().contains(Talent.ENERGIZED));
        assertEquals(previousEnergy + 5, advanced.getMaxEnergy());
        assertEquals(advanced.getMaxEnergy(), advanced.getCurrentEnergy());
    }

    @Test
    public void skillAndSpecializationSpendingProduceNewImmutableProfiles() {
        CharacterProfile leveled = CharacterBuilderTest.validBuilder().build().gainExperience(700);

        CharacterProfile trained = leveled.spendSkillPoint(Skill.MEDICINE);
        CharacterProfile specialized = trained.spendSpecializationPoint(Specialization.VANGUARD);

        assertTrue(trained.getTrainedSkills().contains(Skill.MEDICINE));
        assertTrue(specialized.getSpecializations().contains(Specialization.VANGUARD));
        assertEquals(2, leveled.getUnspentSkillPoints());
        assertEquals(1, trained.getUnspentSkillPoints());
        assertEquals(1, trained.getUnspentSpecializationPoints());
        assertEquals(0, specialized.getUnspentSpecializationPoints());
    }

    @Test(expected = UnsupportedOperationException.class)
    public void exposedTalentSetCannotMutateProfile() {
        CharacterBuilderTest.validBuilder().build().getTalents().add(Talent.ENERGIZED);
    }

    @Test(expected = IllegalStateException.class)
    public void cannotSpendTheSameSkillTwice() {
        CharacterProfile leveled = CharacterBuilderTest.validBuilder().build().gainExperience(700);
        leveled.spendSkillPoint(Skill.MEDICINE).spendSkillPoint(Skill.MEDICINE);
    }
}

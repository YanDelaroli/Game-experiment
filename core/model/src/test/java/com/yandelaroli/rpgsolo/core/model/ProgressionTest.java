package com.yandelaroli.rpgsolo.core.model;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class ProgressionTest {
    @Test
    public void levelsUpAndAwardsAttributePoint() {
        CharacterProfile levelOne = CharacterBuilderTest.validBuilder()
                .setTalent(Talent.TOUGH)
                .build();

        CharacterProfile levelTwo = levelOne.gainExperience(100);

        assertEquals(2, levelTwo.getLevel());
        assertEquals(0, levelTwo.getExperience());
        assertEquals(1, levelTwo.getUnspentAttributePoints());
        assertEquals(1, levelTwo.getUnspentSkillPoints());
        assertEquals(levelTwo.getMaxHealth(), levelTwo.getCurrentHealth());
    }

    @Test
    public void quickLearnerReceivesTenPercentBonus() {
        CharacterProfile levelOne = CharacterBuilderTest.validBuilder()
                .setTalent(Talent.QUICK_LEARNER)
                .build();

        CharacterProfile levelTwo = levelOne.gainExperience(100);

        assertEquals(2, levelTwo.getLevel());
        assertEquals(10, levelTwo.getExperience());
    }

    @Test
    public void handlesMultipleLevelUpsInOneReward() {
        CharacterProfile levelOne = CharacterBuilderTest.validBuilder().build();

        CharacterProfile levelThree = levelOne.gainExperience(250);

        assertEquals(3, levelThree.getLevel());
        assertEquals(0, levelThree.getExperience());
        assertEquals(2, levelThree.getUnspentAttributePoints());
        assertEquals(1, levelThree.getUnspentTalentPoints());
        assertEquals(1, levelThree.getUnspentSkillPoints());
        assertEquals(0, levelThree.getUnspentSpecializationPoints());
    }
}

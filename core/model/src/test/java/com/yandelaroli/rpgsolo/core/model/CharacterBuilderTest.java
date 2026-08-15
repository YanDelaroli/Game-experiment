package com.yandelaroli.rpgsolo.core.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.EnumSet;

import org.junit.Test;

public class CharacterBuilderTest {
    @Test
    public void createsCompleteCharacterAndAppliesOriginBonus() {
        CharacterProfile character = validBuilder()
                .setOrigin(Origin.WARDEN)
                .setTalent(Talent.TOUGH)
                .setFlaw(Flaw.FRAGILE)
                .build();

        assertEquals("Nara", character.getName());
        assertEquals(4, character.getEffectiveAttribute(Attribute.STRENGTH));
        assertEquals(3, character.getBaseAttribute(Attribute.STRENGTH));
        assertEquals(3, character.getTrainedSkills().size());
        assertEquals(40, character.getMaxHealth());
        assertEquals(character.getMaxHealth(), character.getCurrentHealth());
        assertEquals(character.getMaxEnergy(), character.getCurrentEnergy());
    }

    @Test(expected = CharacterValidationException.class)
    public void rejectsUnspentAttributePoints() {
        validBuilder()
                .setAttribute(Attribute.STRENGTH, 2)
                .build();
    }

    @Test(expected = CharacterValidationException.class)
    public void rejectsWrongSkillCount() {
        validBuilder()
                .setSkills(EnumSet.of(Skill.MELEE, Skill.SURVIVAL))
                .build();
    }

    @Test
    public void resourceValuesAreAlwaysClamped() {
        CharacterProfile character = validBuilder().build();
        CharacterProfile exhausted = character.withResources(-20, 999);

        assertEquals(0, exhausted.getCurrentHealth());
        assertEquals(exhausted.getMaxEnergy(), exhausted.getCurrentEnergy());
        assertTrue(exhausted.getMaxHealth() > 0);
    }

    static CharacterBuilder validBuilder() {
        return new CharacterBuilder()
                .setName("Nara")
                .setAttribute(Attribute.STRENGTH, 3)
                .setAttribute(Attribute.AGILITY, 3)
                .setAttribute(Attribute.VIGOR, 3)
                .setAttribute(Attribute.INTELLECT, 2)
                .setAttribute(Attribute.PERCEPTION, 2)
                .setAttribute(Attribute.PRESENCE, 1)
                .setSkills(EnumSet.of(Skill.MELEE, Skill.RANGED, Skill.SURVIVAL));
    }
}

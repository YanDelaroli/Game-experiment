package com.yandelaroli.rpgsolo.core.rules;

import com.yandelaroli.rpgsolo.core.model.CharacterBuilder;
import com.yandelaroli.rpgsolo.core.model.CharacterProfile;
import com.yandelaroli.rpgsolo.core.model.Attribute;
import com.yandelaroli.rpgsolo.core.model.Skill;

import org.junit.Test;

import java.util.EnumSet;

import static org.junit.Assert.assertEquals;

public class ActionCheckRequestTest {
    @Test
    public void copiesConditionsDefensively() {
        EnumSet<ActionCondition> conditions = EnumSet.of(ActionCondition.FOCUSED);
        ActionCheckRequest request = request(conditions);

        conditions.add(ActionCondition.EXHAUSTED);

        assertEquals(1, request.getConditions().size());
    }

    @Test(expected = UnsupportedOperationException.class)
    public void exposedConditionsCannotBeChanged() {
        request(EnumSet.of(ActionCondition.FOCUSED))
                .getConditions()
                .clear();
    }

    private ActionCheckRequest request(EnumSet<ActionCondition> conditions) {
        CharacterProfile character = new CharacterBuilder()
                .setName("Teste")
                .setAttribute(Attribute.STRENGTH, 3)
                .setAttribute(Attribute.AGILITY, 3)
                .setAttribute(Attribute.VIGOR, 3)
                .setAttribute(Attribute.INTELLECT, 2)
                .setAttribute(Attribute.PERCEPTION, 2)
                .setAttribute(Attribute.PRESENCE, 1)
                .setSkills(EnumSet.of(Skill.ATHLETICS, Skill.MELEE, Skill.SURVIVAL))
                .build();
        return new ActionCheckRequest(
                character,
                Skill.ATHLETICS,
                Difficulty.STANDARD,
                EquipmentQuality.NEUTRAL,
                conditions
        );
    }
}

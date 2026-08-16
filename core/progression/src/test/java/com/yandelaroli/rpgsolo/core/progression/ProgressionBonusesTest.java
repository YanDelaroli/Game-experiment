package com.yandelaroli.rpgsolo.core.progression;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ProgressionBonusesTest {
    @Test
    public void noneContainsNoModifier() {
        assertTrue(ProgressionBonuses.none().isEmpty());
    }

    @Test
    public void plusCombinesEveryModifier() {
        ProgressionBonuses first = new ProgressionBonuses(5, 0, 1, 0, 1, 0);
        ProgressionBonuses second = new ProgressionBonuses(0, 5, 0, 1, 0, 2);

        ProgressionBonuses total = first.plus(second);

        assertFalse(total.isEmpty());
        assertEquals(5, total.getMaxHealthBonus());
        assertEquals(5, total.getMaxEnergyBonus());
        assertEquals(1, total.getMeleeAttackBonus());
        assertEquals(1, total.getRangedAttackBonus());
        assertEquals(1, total.getDefenseBonus());
        assertEquals(2, total.getActionCheckBonus());
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsNegativeBonuses() {
        new ProgressionBonuses(0, 0, 0, 0, -1, 0);
    }
}

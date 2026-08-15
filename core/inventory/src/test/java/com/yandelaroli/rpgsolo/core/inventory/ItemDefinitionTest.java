package com.yandelaroli.rpgsolo.core.inventory;

import com.yandelaroli.rpgsolo.core.model.EquipmentSlot;

import org.junit.Test;

import java.util.EnumSet;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ItemDefinitionTest {
    @Test
    public void demoCatalogCoversEveryRequiredCategory() {
        List<ItemDefinition> definitions = InventoryDemoFactory.createDefinitions();
        EnumSet<ItemCategory> categories = EnumSet.noneOf(ItemCategory.class);
        definitions.forEach(definition -> categories.add(definition.getCategory()));

        assertEquals(9, definitions.size());
        assertEquals(EnumSet.allOf(ItemCategory.class), categories);
    }

    @Test
    public void demoCatalogIncludesRareGearArtifactAndTwoHandedWeapon() {
        List<ItemDefinition> definitions = InventoryDemoFactory.createDefinitions();
        ItemDefinition bow = find(definitions, InventoryDemoFactory.ASH_BOW_ID);
        ItemDefinition mail = find(definitions, InventoryDemoFactory.WARDEN_MAIL_ID);
        ItemDefinition artifact = find(definitions, InventoryDemoFactory.EMBER_COMPASS_ID);

        assertTrue(bow.isTwoHanded());
        assertEquals(EquipmentSlot.MAIN_HAND, bow.getEquipmentSlot().orElseThrow());
        assertEquals(ItemRarity.RARE, mail.getRarity());
        assertEquals(ItemRarity.EPIC, artifact.getRarity());
        assertFalse(artifact.getModifiers().isEmpty());
    }

    @Test
    public void questItemCannotBeDiscarded() {
        ItemDefinition item = find(
                InventoryDemoFactory.createDefinitions(),
                InventoryDemoFactory.SEALED_CHARTER_ID
        );

        assertFalse(item.canDiscard());
        assertFalse(item.isEquippable());
        assertFalse(item.isConsumable());
    }

    @Test(expected = UnsupportedOperationException.class)
    public void modifierListCannotBeChanged() {
        find(InventoryDemoFactory.createDefinitions(), InventoryDemoFactory.IRON_SWORD_ID)
                .getModifiers()
                .clear();
    }

    @Test(expected = IllegalArgumentException.class)
    public void weaponRequiresEquipmentSlot() {
        ItemDefinition.builder("weapon", "Arma", ItemCategory.WEAPON).build();
    }

    @Test(expected = IllegalArgumentException.class)
    public void weaponCannotUseBodySlot() {
        ItemDefinition.builder("weapon", "Arma", ItemCategory.WEAPON)
                .equipment(EquipmentSlot.BODY)
                .build();
    }

    @Test(expected = IllegalArgumentException.class)
    public void consumableRequiresEffect() {
        ItemDefinition.builder("potion", "Poção", ItemCategory.CONSUMABLE).build();
    }

    @Test(expected = IllegalArgumentException.class)
    public void questItemCannotDeclareConsumableEffect() {
        ItemDefinition.builder("quest", "Carta", ItemCategory.QUEST_ITEM)
                .restores(1, 0)
                .build();
    }

    @Test(expected = IllegalArgumentException.class)
    public void modifierRequiresEquipmentSlot() {
        ItemDefinition.builder("artifact", "Artefato", ItemCategory.ARTIFACT)
                .modifier(ItemModifierType.ACTION_CHECK, 1)
                .build();
    }

    @Test(expected = IllegalArgumentException.class)
    public void zeroModifierIsRejected() {
        new ItemModifier(ItemModifierType.DEFENSE, 0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void invalidStackLimitIsRejected() {
        ItemDefinition.builder("quest", "Carta", ItemCategory.QUEST_ITEM)
                .maxStack(0)
                .build();
    }

    @Test(expected = IllegalArgumentException.class)
    public void nonWeaponCannotClaimTwoHands() {
        ItemDefinition.builder("mail", "Armadura", ItemCategory.ARMOR)
                .twoHandedWeapon()
                .build();
    }

    @Test(expected = IllegalArgumentException.class)
    public void emptyConsumableEffectIsRejected() {
        new ConsumableEffect(0, 0);
    }

    private ItemDefinition find(List<ItemDefinition> definitions, String id) {
        return definitions.stream()
                .filter(definition -> definition.getId().equals(id))
                .findFirst()
                .orElseThrow();
    }
}

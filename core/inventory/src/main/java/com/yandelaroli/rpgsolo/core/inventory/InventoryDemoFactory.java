package com.yandelaroli.rpgsolo.core.inventory;

import com.yandelaroli.rpgsolo.core.model.CharacterProfile;
import com.yandelaroli.rpgsolo.core.model.EquipmentSlot;
import com.yandelaroli.rpgsolo.core.model.InventoryProgress;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class InventoryDemoFactory {
    public static final String IRON_SWORD_ID = "iron-longsword";
    public static final String ASH_BOW_ID = "ashwood-bow";
    public static final String LANTERN_SHIELD_ID = "lantern-shield";
    public static final String WARDEN_MAIL_ID = "warden-mail";
    public static final String PILGRIM_PACK_ID = "pilgrim-pack";
    public static final String HEALING_DRAUGHT_ID = "healing-draught";
    public static final String FOCUS_TONIC_ID = "focus-tonic";
    public static final String SEALED_CHARTER_ID = "sealed-charter";
    public static final String EMBER_COMPASS_ID = "ember-compass";
    public static final String DEMO_SOURCE_ID = "module-9-demo-kit";

    public static final int BASE_CARRY_WEIGHT_GRAMS = 18_000;
    public static final int MAX_DISTINCT_ITEMS = 12;

    private InventoryDemoFactory() {}

    public static List<ItemDefinition> createDefinitions() {
        return Arrays.asList(
                ItemDefinition.builder(IRON_SWORD_ID, "Espada longa de ferro", ItemCategory.WEAPON)
                        .description("Lâmina equilibrada para guardas de estrada e aventureiros iniciantes.")
                        .weightGrams(1_800)
                        .equipment(EquipmentSlot.MAIN_HAND)
                        .modifier(ItemModifierType.MELEE_ATTACK, 1)
                        .build(),
                ItemDefinition.builder(ASH_BOW_ID, "Arco longo de freixo", ItemCategory.WEAPON)
                        .description("Arco de duas mãos, lento de armar e preciso a longa distância.")
                        .rarity(ItemRarity.UNCOMMON)
                        .weightGrams(1_400)
                        .twoHandedWeapon()
                        .modifier(ItemModifierType.RANGED_ATTACK, 2)
                        .build(),
                ItemDefinition.builder(LANTERN_SHIELD_ID, "Escudo da Lanterna", ItemCategory.ARMOR)
                        .description("Escudo de madeira reforçada pintado com o símbolo de uma chama.")
                        .weightGrams(2_200)
                        .equipment(EquipmentSlot.OFF_HAND)
                        .modifier(ItemModifierType.DEFENSE, 2)
                        .build(),
                ItemDefinition.builder(WARDEN_MAIL_ID, "Cota dos guardiões", ItemCategory.ARMOR)
                        .description("Malha rara que protege as juntas sem impedir o movimento.")
                        .rarity(ItemRarity.RARE)
                        .weightGrams(6_500)
                        .equipment(EquipmentSlot.BODY)
                        .modifier(ItemModifierType.DEFENSE, 3)
                        .build(),
                ItemDefinition.builder(PILGRIM_PACK_ID, "Mochila do peregrino", ItemCategory.ARMOR)
                        .description("Mochila com armação interna e correias para distribuir o peso.")
                        .rarity(ItemRarity.UNCOMMON)
                        .weightGrams(900)
                        .equipment(EquipmentSlot.ACCESSORY)
                        .modifier(ItemModifierType.CARRY_CAPACITY, 8_000)
                        .build(),
                ItemDefinition.builder(HEALING_DRAUGHT_ID, "Tônico de cicatrização", ItemCategory.CONSUMABLE)
                        .description("Mistura amarga que fecha ferimentos recentes e restaura 12 de vida.")
                        .maxStack(5)
                        .weightGrams(250)
                        .restores(12, 0)
                        .build(),
                ItemDefinition.builder(FOCUS_TONIC_ID, "Essência de foco", ItemCategory.CONSUMABLE)
                        .description("Infusão aromática que restaura 6 de energia.")
                        .rarity(ItemRarity.UNCOMMON)
                        .maxStack(3)
                        .weightGrams(200)
                        .restores(0, 6)
                        .build(),
                ItemDefinition.builder(SEALED_CHARTER_ID, "Carta selada da fronteira", ItemCategory.QUEST_ITEM)
                        .description("Documento de missão. O selo intacto impede que seja descartado por engano.")
                        .weightGrams(100)
                        .build(),
                ItemDefinition.builder(EMBER_COMPASS_ID, "Bússola da brasa imóvel", ItemCategory.ARTIFACT)
                        .description("Artefato épico cuja agulha aponta para rupturas de magia antiga.")
                        .rarity(ItemRarity.EPIC)
                        .weightGrams(300)
                        .equipment(EquipmentSlot.ACCESSORY)
                        .modifier(ItemModifierType.ACTION_CHECK, 1)
                        .build()
        );
    }

    public static InventoryLimits createLimits() {
        return new InventoryLimits(MAX_DISTINCT_ITEMS, BASE_CARRY_WEIGHT_GRAMS);
    }

    public static InventoryEngine createEngine(
            InventoryProgress progress,
            CharacterProfile character
    ) {
        return new InventoryEngine(createDefinitions(), progress, character, createLimits());
    }

    public static List<InventoryResult> addDemoKit(InventoryEngine engine) {
        LinkedHashMap<String, Integer> targetQuantities = new LinkedHashMap<>();
        targetQuantities.put(IRON_SWORD_ID, 1);
        targetQuantities.put(ASH_BOW_ID, 1);
        targetQuantities.put(LANTERN_SHIELD_ID, 1);
        targetQuantities.put(WARDEN_MAIL_ID, 1);
        targetQuantities.put(PILGRIM_PACK_ID, 1);
        targetQuantities.put(HEALING_DRAUGHT_ID, 2);
        targetQuantities.put(FOCUS_TONIC_ID, 1);
        targetQuantities.put(SEALED_CHARTER_ID, 1);
        targetQuantities.put(EMBER_COMPASS_ID, 1);

        ArrayList<InventoryResult> results = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : targetQuantities.entrySet()) {
            int missing = entry.getValue() - engine.getProgress().getQuantity(entry.getKey());
            if (missing > 0) results.add(engine.addItem(entry.getKey(), missing, DEMO_SOURCE_ID));
        }
        return results;
    }
}

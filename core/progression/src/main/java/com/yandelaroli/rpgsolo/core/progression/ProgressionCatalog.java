package com.yandelaroli.rpgsolo.core.progression;

import com.yandelaroli.rpgsolo.core.model.Attribute;
import com.yandelaroli.rpgsolo.core.model.Skill;
import com.yandelaroli.rpgsolo.core.model.Specialization;

import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;

public final class ProgressionCatalog {
    private static final List<SpecializationDefinition> DEFINITIONS = Collections.unmodifiableList(Arrays.asList(
            new SpecializationDefinition(
                    Specialization.VANGUARD,
                    5,
                    Attribute.STRENGTH,
                    4,
                    Skill.MELEE,
                    new ProgressionBonuses(5, 0, 1, 0, 1, 0),
                    EnumSet.of(ProgressionAbility.RENDING_BLOW)
            ),
            new SpecializationDefinition(
                    Specialization.WAYFINDER,
                    5,
                    Attribute.PERCEPTION,
                    4,
                    Skill.SURVIVAL,
                    new ProgressionBonuses(0, 0, 0, 1, 0, 1),
                    EnumSet.of(ProgressionAbility.CONCUSSIVE_SHOT)
            ),
            new SpecializationDefinition(
                    Specialization.RUNESAGE,
                    5,
                    Attribute.INTELLECT,
                    4,
                    Skill.LORE,
                    new ProgressionBonuses(0, 5, 0, 0, 0, 1),
                    EnumSet.of(ProgressionAbility.ARCANE_SURGE)
            ),
            new SpecializationDefinition(
                    Specialization.ENVOY,
                    5,
                    Attribute.PRESENCE,
                    4,
                    Skill.INFLUENCE,
                    new ProgressionBonuses(0, 0, 0, 0, 0, 2),
                    EnumSet.of(ProgressionAbility.RALLYING_WORD)
            )
    ));
    private static final Map<Specialization, SpecializationDefinition> BY_ID;

    static {
        EnumMap<Specialization, SpecializationDefinition> index = new EnumMap<>(Specialization.class);
        for (SpecializationDefinition definition : DEFINITIONS) {
            if (index.put(definition.getSpecialization(), definition) != null) {
                throw new IllegalStateException("Especialização duplicada no catálogo.");
            }
        }
        if (index.size() != Specialization.values().length) {
            throw new IllegalStateException("Toda especialização precisa de uma definição.");
        }
        BY_ID = Collections.unmodifiableMap(index);
    }

    private ProgressionCatalog() {}

    public static List<SpecializationDefinition> definitions() { return DEFINITIONS; }

    public static SpecializationDefinition require(Specialization specialization) {
        SpecializationDefinition definition = BY_ID.get(specialization);
        if (definition == null) throw new IllegalArgumentException("Especialização desconhecida.");
        return definition;
    }
}

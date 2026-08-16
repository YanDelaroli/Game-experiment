package com.yandelaroli.rpgsolo.core.progression;

import com.yandelaroli.rpgsolo.core.model.Attribute;
import com.yandelaroli.rpgsolo.core.model.CharacterProfile;
import com.yandelaroli.rpgsolo.core.model.Skill;
import com.yandelaroli.rpgsolo.core.model.Specialization;
import com.yandelaroli.rpgsolo.core.model.Talent;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;

public final class ProgressionEngine {
    private CharacterProfile character;

    public ProgressionEngine(CharacterProfile character) {
        this.character = Objects.requireNonNull(character, "O personagem é obrigatório.");
    }

    public CharacterProfile getCharacter() { return character; }

    public ProgressionResult awardExperience(int amount) {
        if (amount < 0) return ProgressionResult.rejected("A experiência não pode ser negativa.", character);
        if (amount == 0) return ProgressionResult.unchanged("Nenhuma experiência foi recebida.", character);
        if (character.getLevel() == CharacterProfile.MAX_LEVEL) {
            return ProgressionResult.unchanged("O nível máximo já foi alcançado.", character);
        }
        int previousLevel = character.getLevel();
        character = character.gainExperience(amount);
        int gained = character.getLevel() - previousLevel;
        String message = gained == 0
                ? "+" + amount + " XP recebidos."
                : "+" + amount + " XP • " + gained + " nível(is) conquistado(s).";
        return ProgressionResult.changed(message, character, gained);
    }

    public ProgressionResult increaseAttribute(Attribute attribute) {
        if (attribute == null) return ProgressionResult.rejected("Escolha um atributo.", character);
        if (character.getUnspentAttributePoints() < 1) {
            return ProgressionResult.rejected("Não há pontos de atributo disponíveis.", character);
        }
        if (character.getBaseAttribute(attribute) >= CharacterProfile.MAX_ATTRIBUTE_VALUE) {
            return ProgressionResult.rejected(
                    attribute.getDisplayName() + " já alcançou o limite "
                            + CharacterProfile.MAX_ATTRIBUTE_VALUE + ".",
                    character
            );
        }
        character = character.spendAttributePoint(attribute);
        return ProgressionResult.changed(
                attribute.getDisplayName() + " aumentou para " + character.getBaseAttribute(attribute) + ".",
                character,
                0
        );
    }

    public ProgressionResult unlockTalent(Talent talent) {
        if (talent == null) return ProgressionResult.rejected("Escolha um talento.", character);
        if (character.getTalents().contains(talent)) {
            return ProgressionResult.rejected(talent.getDisplayName() + " já foi aprendido.", character);
        }
        if (character.getUnspentTalentPoints() < 1) {
            return ProgressionResult.rejected("Não há pontos de talento disponíveis.", character);
        }
        character = character.spendTalentPoint(talent);
        return ProgressionResult.changed("Talento aprendido: " + talent.getDisplayName() + ".", character, 0);
    }

    public ProgressionResult trainSkill(Skill skill) {
        if (skill == null) return ProgressionResult.rejected("Escolha uma habilidade.", character);
        if (character.getTrainedSkills().contains(skill)) {
            return ProgressionResult.rejected(skill.getDisplayName() + " já é treinada.", character);
        }
        if (character.getUnspentSkillPoints() < 1) {
            return ProgressionResult.rejected("Não há pontos de habilidade disponíveis.", character);
        }
        character = character.spendSkillPoint(skill);
        return ProgressionResult.changed("Habilidade treinada: " + skill.getDisplayName() + ".", character, 0);
    }

    public ProgressionResult unlockSpecialization(Specialization specialization) {
        if (specialization == null) return ProgressionResult.rejected("Escolha uma especialização.", character);
        String blockReason = getSpecializationBlockReason(specialization);
        if (!blockReason.isEmpty()) return ProgressionResult.rejected(blockReason, character);
        character = character.spendSpecializationPoint(specialization);
        return ProgressionResult.changed(
                "Especialização aprendida: " + specialization.getDisplayName() + ".",
                character,
                0
        );
    }

    public boolean canUnlockSpecialization(Specialization specialization) {
        return getSpecializationBlockReason(specialization).isEmpty();
    }

    public String getSpecializationBlockReason(Specialization specialization) {
        if (specialization == null) return "Especialização inválida.";
        if (character.getSpecializations().contains(specialization)) return "Especialização já aprendida.";
        if (character.getUnspentSpecializationPoints() < 1) {
            return "Sem pontos de especialização disponíveis.";
        }
        SpecializationDefinition definition = ProgressionCatalog.require(specialization);
        if (character.getLevel() < definition.getRequiredLevel()) {
            return "Exige nível " + definition.getRequiredLevel() + ".";
        }
        int actualAttribute = character.getEffectiveAttribute(definition.getRequiredAttribute());
        if (actualAttribute < definition.getRequiredAttributeValue()) {
            return "Exige " + definition.getRequiredAttribute().getDisplayName() + " "
                    + definition.getRequiredAttributeValue() + " (atual " + actualAttribute + ").";
        }
        if (!character.getTrainedSkills().contains(definition.getRequiredSkill())) {
            return "Exige " + definition.getRequiredSkill().getDisplayName() + " treinada.";
        }
        return "";
    }

    public ProgressionBonuses getBonuses() {
        ProgressionBonuses bonuses = ProgressionBonuses.none();
        for (Specialization specialization : character.getSpecializations()) {
            bonuses = bonuses.plus(ProgressionCatalog.require(specialization).getBonuses());
        }
        return bonuses;
    }

    public Set<ProgressionAbility> getUnlockedAbilities() {
        EnumSet<ProgressionAbility> abilities = EnumSet.of(
                ProgressionAbility.MELEE_STRIKE,
                ProgressionAbility.RANGED_SHOT
        );
        if (character.getTrainedSkills().contains(Skill.MEDICINE)) {
            abilities.add(ProgressionAbility.FIRST_AID);
        }
        for (Specialization specialization : character.getSpecializations()) {
            abilities.addAll(ProgressionCatalog.require(specialization).getAbilities());
        }
        return Collections.unmodifiableSet(abilities);
    }
}

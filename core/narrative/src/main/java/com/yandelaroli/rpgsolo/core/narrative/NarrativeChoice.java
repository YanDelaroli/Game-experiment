package com.yandelaroli.rpgsolo.core.narrative;

import com.yandelaroli.rpgsolo.core.model.CharacterProfile;
import com.yandelaroli.rpgsolo.core.model.NarrativeProgress;
import com.yandelaroli.rpgsolo.core.model.Skill;
import com.yandelaroli.rpgsolo.core.rules.Difficulty;

import java.util.Objects;
import java.util.Optional;

public final class NarrativeChoice {
    private final String id;
    private final String label;
    private final String successSceneId;
    private final String failureSceneId;
    private final Skill skill;
    private final Difficulty difficulty;
    private final boolean requiresTraining;
    private final NarrativeCondition condition;
    private final NarrativeEffect successEffect;
    private final NarrativeEffect failureEffect;

    private NarrativeChoice(Builder builder) {
        this.id = NarrativeValidation.requireIdentifier(builder.id, "A escolha precisa de identificador.");
        this.label = NarrativeValidation.requireText(builder.label, "A escolha precisa de texto.");
        this.successSceneId = NarrativeValidation.requireIdentifier(
                builder.successSceneId,
                "A escolha precisa de uma cena de sucesso."
        );
        this.failureSceneId = builder.failureSceneId == null
                ? successSceneId
                : NarrativeValidation.requireIdentifier(builder.failureSceneId, "A cena de falha é inválida.");
        this.skill = builder.skill;
        this.difficulty = builder.difficulty;
        this.requiresTraining = builder.requiresTraining;
        this.condition = Objects.requireNonNull(builder.condition);
        this.successEffect = Objects.requireNonNull(builder.successEffect);
        this.failureEffect = Objects.requireNonNull(builder.failureEffect);
        if ((skill == null) != (difficulty == null)) {
            throw new IllegalArgumentException("Habilidade e dificuldade precisam ser definidas juntas.");
        }
        if (requiresTraining && skill == null) {
            throw new IllegalArgumentException("Apenas escolhas com teste podem exigir treinamento.");
        }
    }

    public boolean isAvailable(CharacterProfile character, NarrativeProgress progress) {
        Objects.requireNonNull(character, "O personagem é obrigatório.");
        return condition.matches(progress)
                && (!requiresTraining || character.getTrainedSkills().contains(skill));
    }

    public boolean requiresCheck() {
        return skill != null;
    }

    public String getId() { return id; }
    public String getLabel() { return label; }
    public String getSuccessSceneId() { return successSceneId; }
    public String getFailureSceneId() { return failureSceneId; }
    public Optional<Skill> getSkill() { return Optional.ofNullable(skill); }
    public Optional<Difficulty> getDifficulty() { return Optional.ofNullable(difficulty); }
    public boolean isTrainingRequired() { return requiresTraining; }
    public NarrativeCondition getCondition() { return condition; }
    public NarrativeEffect getSuccessEffect() { return successEffect; }
    public NarrativeEffect getFailureEffect() { return failureEffect; }

    public static final class Builder {
        private final String id;
        private final String label;
        private String successSceneId;
        private String failureSceneId;
        private Skill skill;
        private Difficulty difficulty;
        private boolean requiresTraining;
        private NarrativeCondition condition = NarrativeCondition.always();
        private NarrativeEffect successEffect = NarrativeEffect.none();
        private NarrativeEffect failureEffect = NarrativeEffect.none();

        public Builder(String id, String label) {
            this.id = id;
            this.label = label;
        }

        public Builder leadsTo(String sceneId) {
            this.successSceneId = sceneId;
            this.failureSceneId = sceneId;
            return this;
        }

        public Builder test(Skill skill, Difficulty difficulty, String failureSceneId) {
            this.skill = Objects.requireNonNull(skill);
            this.difficulty = Objects.requireNonNull(difficulty);
            this.failureSceneId = failureSceneId;
            return this;
        }

        public Builder requireTraining() {
            this.requiresTraining = true;
            return this;
        }

        public Builder when(NarrativeCondition condition) {
            this.condition = Objects.requireNonNull(condition);
            return this;
        }

        public Builder onSuccess(NarrativeEffect effect) {
            this.successEffect = Objects.requireNonNull(effect);
            return this;
        }

        public Builder onFailure(NarrativeEffect effect) {
            this.failureEffect = Objects.requireNonNull(effect);
            return this;
        }

        public NarrativeChoice build() {
            return new NarrativeChoice(this);
        }
    }
}

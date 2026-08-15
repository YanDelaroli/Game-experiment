package com.yandelaroli.rpgsolo.core.narrative;

import com.yandelaroli.rpgsolo.core.model.NarrativeProgress;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public final class NarrativeScene {
    private final String id;
    private final int actNumber;
    private final String actTitle;
    private final String speaker;
    private final String text;
    private final ArrayList<NarrativeTextVariant> textVariants;
    private final ArrayList<NarrativeChoice> choices;
    private final NarrativeEffect onEnterEffect;
    private final String endingId;

    private NarrativeScene(Builder builder) {
        this.id = NarrativeValidation.requireIdentifier(builder.id, "A cena precisa de identificador.");
        if (builder.actNumber < 1) throw new IllegalArgumentException("O número do ato precisa ser positivo.");
        this.actNumber = builder.actNumber;
        this.actTitle = NarrativeValidation.requireText(builder.actTitle, "O ato precisa de título.");
        this.speaker = NarrativeValidation.requireText(builder.speaker, "A cena precisa de interlocutor.");
        this.text = NarrativeValidation.requireText(builder.text, "A cena precisa de texto.");
        this.textVariants = new ArrayList<>(builder.textVariants);
        this.choices = new ArrayList<>(builder.choices);
        this.onEnterEffect = builder.onEnterEffect;
        this.endingId = builder.endingId == null ? "" : builder.endingId.trim();
        if (!endingId.isEmpty() && !choices.isEmpty()) {
            throw new IllegalArgumentException("Uma cena final não pode oferecer novas escolhas.");
        }
        if (endingId.isEmpty() && choices.isEmpty()) {
            throw new IllegalArgumentException("Uma cena não final precisa oferecer ao menos uma escolha.");
        }
    }

    public String resolveText(NarrativeProgress progress) {
        for (NarrativeTextVariant variant : textVariants) {
            if (variant.getCondition().matches(progress)) return variant.getText();
        }
        return text;
    }

    public boolean isEndingScene() { return !endingId.isEmpty(); }
    public String getId() { return id; }
    public int getActNumber() { return actNumber; }
    public String getActTitle() { return actTitle; }
    public String getSpeaker() { return speaker; }
    public String getText() { return text; }
    public List<NarrativeTextVariant> getTextVariants() { return Collections.unmodifiableList(textVariants); }
    public List<NarrativeChoice> getChoices() { return Collections.unmodifiableList(choices); }
    public NarrativeEffect getOnEnterEffect() { return onEnterEffect; }
    public Optional<String> getEndingId() { return endingId.isEmpty() ? Optional.empty() : Optional.of(endingId); }

    public static final class Builder {
        private final String id;
        private final int actNumber;
        private final String actTitle;
        private final String speaker;
        private final String text;
        private final ArrayList<NarrativeTextVariant> textVariants = new ArrayList<>();
        private final ArrayList<NarrativeChoice> choices = new ArrayList<>();
        private NarrativeEffect onEnterEffect = NarrativeEffect.none();
        private String endingId;

        public Builder(String id, int actNumber, String actTitle, String speaker, String text) {
            this.id = id;
            this.actNumber = actNumber;
            this.actTitle = actTitle;
            this.speaker = speaker;
            this.text = text;
        }

        public Builder variant(NarrativeTextVariant variant) {
            textVariants.add(variant);
            return this;
        }

        public Builder choice(NarrativeChoice choice) {
            choices.add(choice);
            return this;
        }

        public Builder onEnter(NarrativeEffect effect) {
            this.onEnterEffect = effect;
            return this;
        }

        public Builder ending(String endingId) {
            this.endingId = NarrativeValidation.requireIdentifier(endingId, "O final precisa de identificador.");
            return this;
        }

        public NarrativeScene build() {
            return new NarrativeScene(this);
        }
    }
}

package com.yandelaroli.rpgsolo.feature.progression;

import android.content.Context;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.yandelaroli.rpgsolo.core.model.Attribute;
import com.yandelaroli.rpgsolo.core.model.CharacterProfile;
import com.yandelaroli.rpgsolo.core.model.Skill;
import com.yandelaroli.rpgsolo.core.model.Specialization;
import com.yandelaroli.rpgsolo.core.model.Talent;
import com.yandelaroli.rpgsolo.core.progression.ProgressionAbility;
import com.yandelaroli.rpgsolo.core.progression.ProgressionBonuses;
import com.yandelaroli.rpgsolo.core.progression.ProgressionCatalog;
import com.yandelaroli.rpgsolo.core.progression.ProgressionEngine;
import com.yandelaroli.rpgsolo.core.progression.ProgressionResult;
import com.yandelaroli.rpgsolo.core.progression.SpecializationDefinition;
import com.yandelaroli.rpgsolo.core.ui.UiKit;

import java.util.Objects;

public final class ProgressionScreen {
    public interface Listener {
        void onCharacterChanged(CharacterProfile character);
        void onBackToGame();
        void onBackToMenu();
    }

    private final Context context;
    private final Listener listener;
    private final ProgressionEngine engine;
    private TextView levelText;
    private TextView pointsText;
    private TextView bonusText;
    private TextView abilityText;
    private TextView feedbackText;
    private LinearLayout attributesContainer;
    private LinearLayout skillsContainer;
    private LinearLayout talentsContainer;
    private LinearLayout specializationsContainer;

    private ProgressionScreen(Context context, CharacterProfile character, Listener listener) {
        this.context = Objects.requireNonNull(context);
        this.listener = Objects.requireNonNull(listener);
        this.engine = new ProgressionEngine(Objects.requireNonNull(character));
    }

    public static View create(
            Context context,
            CharacterProfile character,
            Listener listener
    ) {
        return new ProgressionScreen(context, character, listener).create();
    }

    private View create() {
        ScrollView scroll = UiKit.scrollScreen(context);
        LinearLayout root = UiKit.verticalContainer(context);
        root.setPadding(
                UiKit.dp(context, 12), UiKit.dp(context, 12),
                UiKit.dp(context, 12), UiKit.dp(context, 24)
        );
        root.addView(UiKit.title(context, "Progressão do personagem"));
        root.addView(UiKit.subtitle(
                context,
                "Experiência, pontos, talentos, especializações e habilidades • Módulo 10"
        ));
        addOverview(root);
        addAttributes(root);
        addSkills(root);
        addTalents(root);
        addSpecializations(root);
        addAbilities(root);
        addFeedback(root);
        addNavigation(root);
        scroll.addView(root);
        refresh();
        return scroll;
    }

    private void addOverview(LinearLayout root) {
        LinearLayout card = UiKit.card(context);
        card.addView(UiKit.sectionTitle(context, "Nível e recompensas"));
        levelText = UiKit.body(context, "");
        pointsText = UiKit.body(context, "");
        bonusText = UiKit.body(context, "");
        card.addView(levelText);
        card.addView(pointsText);
        card.addView(UiKit.label(context, "Bônus das especializações"));
        card.addView(bonusText);

        Button smallReward = UiKit.secondaryButton(context, "Receber 100 XP de teste");
        smallReward.setOnClickListener(view -> apply(engine.awardExperience(100)));
        card.addView(smallReward);
        Button milestoneReward = UiKit.primaryButton(context, "Receber 700 XP de teste");
        milestoneReward.setOnClickListener(view -> apply(engine.awardExperience(700)));
        card.addView(milestoneReward);
        card.addView(UiKit.muted(
                context,
                "Os botões simulam recompensas até a campanha conectar missões e combates à experiência."
        ));
        root.addView(card);
    }

    private void addAttributes(LinearLayout root) {
        LinearLayout card = UiKit.card(context);
        card.addView(UiKit.sectionTitle(context, "Pontos de atributo"));
        card.addView(UiKit.muted(
                context,
                "Cada nível concede 1 ponto. O valor base máximo é "
                        + CharacterProfile.MAX_ATTRIBUTE_VALUE + "."
        ));
        attributesContainer = dynamicContainer();
        card.addView(attributesContainer);
        root.addView(card);
    }

    private void addSkills(LinearLayout root) {
        LinearLayout card = UiKit.card(context);
        card.addView(UiKit.sectionTitle(context, "Novos treinamentos"));
        card.addView(UiKit.muted(context, "Níveis pares concedem 1 ponto de habilidade."));
        skillsContainer = dynamicContainer();
        card.addView(skillsContainer);
        root.addView(card);
    }

    private void addTalents(LinearLayout root) {
        LinearLayout card = UiKit.card(context);
        card.addView(UiKit.sectionTitle(context, "Talentos"));
        card.addView(UiKit.muted(context, "Níveis múltiplos de 3 concedem 1 ponto de talento."));
        talentsContainer = dynamicContainer();
        card.addView(talentsContainer);
        root.addView(card);
    }

    private void addSpecializations(LinearLayout root) {
        LinearLayout card = UiKit.card(context);
        card.addView(UiKit.sectionTitle(context, "Especializações"));
        card.addView(UiKit.muted(
                context,
                "Níveis 5, 10, 15 e 20 concedem pontos. Requisitos usam o atributo efetivo, incluindo a origem."
        ));
        specializationsContainer = dynamicContainer();
        card.addView(specializationsContainer);
        root.addView(card);
    }

    private void addAbilities(LinearLayout root) {
        LinearLayout card = UiKit.card(context);
        card.addView(UiKit.sectionTitle(context, "Habilidades liberadas"));
        abilityText = UiKit.body(context, "");
        card.addView(abilityText);
        root.addView(card);
    }

    private void addFeedback(LinearLayout root) {
        LinearLayout card = UiKit.card(context);
        card.addView(UiKit.sectionTitle(context, "Último resultado"));
        feedbackText = UiKit.body(
                context,
                "Receba experiência e distribua os pontos na ordem exigida pela especialização desejada."
        );
        card.addView(feedbackText);
        root.addView(card);
    }

    private void addNavigation(LinearLayout root) {
        Button game = UiKit.primaryButton(context, "Voltar ao acampamento");
        game.setOnClickListener(view -> listener.onBackToGame());
        root.addView(game);
        Button menu = UiKit.secondaryButton(context, "Salvar e voltar ao menu");
        menu.setOnClickListener(view -> listener.onBackToMenu());
        root.addView(menu);
    }

    private void refresh() {
        CharacterProfile character = engine.getCharacter();
        levelText.setText(
                character.getLevel() == CharacterProfile.MAX_LEVEL
                        ? "Nível 20 • nível máximo"
                        : "Nível " + character.getLevel() + " • XP " + character.getExperience()
                            + "/" + character.getExperienceForNextLevel()
        );
        pointsText.setText(
                "Atributo: " + character.getUnspentAttributePoints()
                        + " • Talento: " + character.getUnspentTalentPoints()
                        + " • Habilidade: " + character.getUnspentSkillPoints()
                        + " • Especialização: " + character.getUnspentSpecializationPoints()
        );
        refreshBonuses();
        refreshAttributes();
        refreshSkills();
        refreshTalents();
        refreshSpecializations();
        refreshAbilities();
    }

    private void refreshBonuses() {
        ProgressionBonuses bonuses = engine.getBonuses();
        bonusText.setText(
                bonuses.isEmpty()
                        ? "Nenhum bônus de especialização ativo."
                        : "Vida " + signed(bonuses.getMaxHealthBonus())
                            + " • Energia " + signed(bonuses.getMaxEnergyBonus())
                            + " • Corpo a corpo " + signed(bonuses.getMeleeAttackBonus())
                            + " • Distância " + signed(bonuses.getRangedAttackBonus())
                            + " • Defesa " + signed(bonuses.getDefenseBonus())
                            + " • Testes " + signed(bonuses.getActionCheckBonus())
        );
    }

    private void refreshAttributes() {
        attributesContainer.removeAllViews();
        CharacterProfile character = engine.getCharacter();
        for (Attribute attribute : Attribute.values()) {
            int base = character.getBaseAttribute(attribute);
            int effective = character.getEffectiveAttribute(attribute);
            String origin = effective > base ? " • efetivo " + effective : "";
            Button button = UiKit.secondaryButton(
                    context,
                    attribute.getDisplayName() + " " + base + origin + " • aumentar"
            );
            button.setEnabled(
                    character.getUnspentAttributePoints() > 0
                            && base < CharacterProfile.MAX_ATTRIBUTE_VALUE
            );
            button.setOnClickListener(view -> apply(engine.increaseAttribute(attribute)));
            attributesContainer.addView(button);
        }
    }

    private void refreshSkills() {
        skillsContainer.removeAllViews();
        CharacterProfile character = engine.getCharacter();
        for (Skill skill : Skill.values()) {
            boolean learned = character.getTrainedSkills().contains(skill);
            Button button = learned
                    ? UiKit.primaryButton(context, "◆ " + skill.getDisplayName() + " • treinada")
                    : UiKit.secondaryButton(context, skill.getDisplayName() + " • treinar");
            button.setEnabled(!learned && character.getUnspentSkillPoints() > 0);
            button.setOnClickListener(view -> apply(engine.trainSkill(skill)));
            skillsContainer.addView(button);
        }
    }

    private void refreshTalents() {
        talentsContainer.removeAllViews();
        CharacterProfile character = engine.getCharacter();
        for (Talent talent : Talent.values()) {
            boolean learned = character.getTalents().contains(talent);
            TextView description = UiKit.muted(
                    context,
                    (learned ? "◆ " : "") + talent.getDisplayName() + " — " + talent.getDescription()
            );
            talentsContainer.addView(description);
            Button button = learned
                    ? UiKit.primaryButton(context, "Aprendido")
                    : UiKit.secondaryButton(context, "Aprender " + talent.getDisplayName());
            button.setEnabled(!learned && character.getUnspentTalentPoints() > 0);
            button.setOnClickListener(view -> apply(engine.unlockTalent(talent)));
            talentsContainer.addView(button);
        }
    }

    private void refreshSpecializations() {
        specializationsContainer.removeAllViews();
        CharacterProfile character = engine.getCharacter();
        for (SpecializationDefinition definition : ProgressionCatalog.definitions()) {
            Specialization specialization = definition.getSpecialization();
            boolean learned = character.getSpecializations().contains(specialization);
            specializationsContainer.addView(UiKit.body(
                    context,
                    (learned ? "◆ " : "") + specialization.getDisplayName()
                            + " — " + specialization.getDescription()
            ));
            specializationsContainer.addView(UiKit.muted(
                    context,
                    definition.requirementSummary()
            ));
            String blockReason = engine.getSpecializationBlockReason(specialization);
            Button button = learned
                    ? UiKit.primaryButton(context, "Especialização aprendida")
                    : UiKit.secondaryButton(
                            context,
                            blockReason.isEmpty() ? "Aprender especialização" : blockReason
                    );
            button.setEnabled(!learned && blockReason.isEmpty());
            button.setOnClickListener(view -> apply(engine.unlockSpecialization(specialization)));
            specializationsContainer.addView(button);
            specializationsContainer.addView(UiKit.spacer(context, 8));
        }
    }

    private void refreshAbilities() {
        StringBuilder text = new StringBuilder();
        for (ProgressionAbility ability : ProgressionAbility.values()) {
            if (text.length() > 0) text.append('\n');
            boolean unlocked = engine.getUnlockedAbilities().contains(ability);
            text.append(unlocked ? "◆ " : "◇ ")
                    .append(ability.getDisplayName())
                    .append(" — ")
                    .append(unlocked ? ability.getDescription() : "bloqueada");
        }
        abilityText.setText(text.toString());
    }

    private void apply(ProgressionResult result) {
        feedbackText.setText(result.getMessage());
        feedbackText.setTextColor(
                !result.isAccepted() ? UiKit.dangerColor(context)
                        : result.isChanged() ? UiKit.successColor(context) : UiKit.primaryColor(context)
        );
        if (result.isChanged()) listener.onCharacterChanged(result.getCharacter());
        refresh();
    }

    private LinearLayout dynamicContainer() {
        LinearLayout container = new LinearLayout(context);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setLayoutParams(UiKit.matchWrap());
        return container;
    }

    private static String signed(int value) {
        return value > 0 ? "+" + value : Integer.toString(value);
    }
}

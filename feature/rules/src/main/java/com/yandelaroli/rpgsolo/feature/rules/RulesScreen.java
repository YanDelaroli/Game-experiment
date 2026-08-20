package com.yandelaroli.rpgsolo.feature.rules;

import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;

import com.yandelaroli.rpgsolo.core.model.Attribute;
import com.yandelaroli.rpgsolo.core.model.CharacterProfile;
import com.yandelaroli.rpgsolo.core.model.Skill;
import com.yandelaroli.rpgsolo.core.rules.ActionCheckRequest;
import com.yandelaroli.rpgsolo.core.rules.ActionCheckResult;
import com.yandelaroli.rpgsolo.core.rules.ActionCondition;
import com.yandelaroli.rpgsolo.core.rules.DieType;
import com.yandelaroli.rpgsolo.core.rules.Difficulty;
import com.yandelaroli.rpgsolo.core.rules.EquipmentQuality;
import com.yandelaroli.rpgsolo.core.rules.RandomDiceRoller;
import com.yandelaroli.rpgsolo.core.rules.RuleEngine;
import com.yandelaroli.rpgsolo.core.rules.RuleModifier;
import com.yandelaroli.rpgsolo.core.ui.LabelSpinnerAdapter;
import com.yandelaroli.rpgsolo.core.ui.UiKit;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.EnumSet;

public final class RulesScreen {
    public interface Listener {
        void onBackToGame();
        void onBackToMenu();
    }

    private final Context context;
    private final CharacterProfile character;
    private final int equippedItemBonus;
    private final int progressionBonus;
    private final RuleEngine ruleEngine;
    private final EnumMap<ActionCondition, CheckBox> conditionInputs = new EnumMap<>(ActionCondition.class);

    private Spinner skillSpinner;
    private Spinner difficultySpinner;
    private Spinner equipmentSpinner;
    private TextView previewText;
    private TextView resultTitle;
    private TextView resultBody;

    public RulesScreen(Context context, CharacterProfile character) {
        this(context, character, 0, 0);
    }

    public RulesScreen(Context context, CharacterProfile character, int equippedItemBonus) {
        this(context, character, equippedItemBonus, 0);
    }

    public RulesScreen(
            Context context,
            CharacterProfile character,
            int equippedItemBonus,
            int progressionBonus
    ) {
        this.context = context;
        this.character = character;
        this.equippedItemBonus = equippedItemBonus;
        this.progressionBonus = progressionBonus;
        this.ruleEngine = new RuleEngine(new RandomDiceRoller());
    }

    public View create(Listener listener) {
        ScrollView scroll = UiKit.scrollScreen(context);
        LinearLayout root = UiKit.verticalContainer(context);
        root.addView(UiKit.title(context, "Teste de ações"));
        root.addView(UiKit.subtitle(
                context,
                character.getName() + " • itens " + signed(equippedItemBonus)
                        + " • progressão " + signed(progressionBonus)
        ));

        addRulesSummary(root);
        addActionConfiguration(root);
        addActionResult(root);
        addFreeDice(root);
        addNavigation(root, listener);

        scroll.addView(root);
        refreshPreview();
        return scroll;
    }

    private void addRulesSummary(LinearLayout root) {
        LinearLayout card = UiKit.card(context);
        card.addView(UiKit.sectionTitle(context, "Como o teste funciona"));
        card.addView(UiKit.body(
                context,
                "Resultado = 1d20 + atributo + treinamento + equipamento + progressão + condições. "
                        + "Se o total alcançar o alvo, há sucesso. Um 20 natural sempre é sucesso crítico; "
                        + "um 1 natural sempre é falha crítica."
        ));
        root.addView(card);
    }

    private void addActionConfiguration(LinearLayout root) {
        LinearLayout card = UiKit.card(context);
        card.addView(UiKit.sectionTitle(context, "Preparar tentativa"));

        card.addView(UiKit.label(context, "Habilidade"));
        skillSpinner = spinner(Skill.values());
        card.addView(skillSpinner);

        card.addView(UiKit.label(context, "Dificuldade"));
        difficultySpinner = spinner(Difficulty.values());
        difficultySpinner.setSelection(Difficulty.STANDARD.ordinal());
        card.addView(difficultySpinner);

        card.addView(UiKit.label(context, "Equipamento"));
        equipmentSpinner = spinner(EquipmentQuality.values());
        equipmentSpinner.setSelection(EquipmentQuality.NEUTRAL.ordinal());
        card.addView(equipmentSpinner);

        card.addView(UiKit.label(context, "Condições acumuláveis"));
        for (ActionCondition condition : ActionCondition.values()) {
            CheckBox input = new CheckBox(context);
            input.setText(condition + " — " + condition.getDescription());
            input.setTextColor(UiKit.textColor(context));
            input.setTextSize(UiKit.scaledSp(context, 14));
            input.setMinHeight(UiKit.dp(context, 48));
            input.setPadding(0, UiKit.dp(context, 3), 0, UiKit.dp(context, 3));
            input.setOnCheckedChangeListener((button, checked) -> refreshPreview());
            conditionInputs.put(condition, input);
            card.addView(input);
        }

        previewText = UiKit.body(context, "");
        previewText.setBackground(UiKit.tintedBackground(
                context,
                UiKit.surfaceAltColor(context),
                UiKit.primaryDarkColor(context),
                8
        ));
        int padding = UiKit.dp(context, 12);
        previewText.setPadding(padding, padding, padding, padding);
        LinearLayout.LayoutParams previewParams = UiKit.matchWrap();
        previewParams.setMargins(0, UiKit.dp(context, 10), 0, UiKit.dp(context, 6));
        previewText.setLayoutParams(previewParams);
        card.addView(previewText);

        AdapterView.OnItemSelectedListener refreshListener = new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                refreshPreview();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                refreshPreview();
            }
        };
        skillSpinner.setOnItemSelectedListener(refreshListener);
        difficultySpinner.setOnItemSelectedListener(refreshListener);
        equipmentSpinner.setOnItemSelectedListener(refreshListener);

        Button rollButton = UiKit.primaryButton(context, "Rolar teste de ação");
        rollButton.setOnClickListener(view -> rollAction());
        card.addView(rollButton);
        root.addView(card);
    }

    private void addActionResult(LinearLayout root) {
        LinearLayout card = UiKit.card(context);
        resultTitle = UiKit.sectionTitle(context, "Aguardando rolagem");
        resultBody = UiKit.body(context, "Configure a tentativa acima e role o d20.");
        card.addView(resultTitle);
        card.addView(resultBody);
        root.addView(card);
    }

    private void addFreeDice(LinearLayout root) {
        LinearLayout card = UiKit.card(context);
        card.addView(UiKit.sectionTitle(context, "Rolador livre"));
        card.addView(UiKit.body(context, "Dados auxiliares para dano, cura e futuros eventos."));

        Spinner dieSpinner = spinner(DieType.values());
        dieSpinner.setSelection(DieType.D6.ordinal());
        card.addView(dieSpinner);

        TextView output = UiKit.title(context, "—");
        output.setTextColor(UiKit.primaryColor(context));
        card.addView(output);

        Button rollDieButton = UiKit.secondaryButton(context, "Rolar dado livre");
        rollDieButton.setOnClickListener(view -> {
            DieType die = (DieType) dieSpinner.getSelectedItem();
            output.setText(die + " → " + ruleEngine.rollDie(die));
        });
        card.addView(rollDieButton);
        root.addView(card);
    }

    private void addNavigation(LinearLayout root, Listener listener) {
        Button gameButton = UiKit.primaryButton(context, "Voltar à cena");
        gameButton.setOnClickListener(view -> listener.onBackToGame());
        root.addView(gameButton);

        Button menuButton = UiKit.secondaryButton(context, "Salvar e voltar ao menu");
        menuButton.setOnClickListener(view -> listener.onBackToMenu());
        root.addView(menuButton);
    }

    private void rollAction() {
        ActionCheckRequest request = new ActionCheckRequest(
                character,
                selectedSkill(),
                selectedDifficulty(),
                selectedEquipment(),
                equippedItemBonus,
                progressionBonus,
                selectedConditions()
        );
        ActionCheckResult result = ruleEngine.resolve(request);
        resultTitle.setText(result.getOutcome().getDisplayName());
        resultTitle.setTextColor(
                result.getOutcome().isSuccess()
                        ? UiKit.successColor(context)
                        : UiKit.dangerColor(context)
        );

        StringBuilder detail = new StringBuilder();
        detail.append("d20: ").append(result.getNaturalRoll()).append('\n');
        for (RuleModifier modifier : result.getModifiers()) {
            detail.append(modifier.getSource().getDisplayName())
                    .append(" — ")
                    .append(modifier.getLabel())
                    .append(": ")
                    .append(signed(modifier.getValue()))
                    .append('\n');
        }
        detail.append("Total: ").append(result.getTotal())
                .append(" • Alvo: ").append(result.getRequest().getDifficulty().getTargetNumber())
                .append(" • Margem: ").append(signed(result.getMargin()))
                .append("\n\n")
                .append(result.getOutcome().getDescription());
        resultBody.setText(detail.toString());
    }

    private void refreshPreview() {
        if (skillSpinner == null || difficultySpinner == null || equipmentSpinner == null || previewText == null) {
            return;
        }
        Skill skill = selectedSkill();
        Attribute attribute = skill.getGoverningAttribute();
        int effectiveAttribute = character.getEffectiveAttribute(attribute);
        int attributeModifier = RuleEngine.attributeModifierFor(effectiveAttribute);
        boolean trained = character.getTrainedSkills().contains(skill);
        int trainingModifier = trained ? RuleEngine.TRAINED_SKILL_BONUS : 0;
        int conditionModifier = 0;
        for (ActionCondition condition : selectedConditions()) {
            conditionModifier += condition.getModifier();
        }
        int totalModifier = attributeModifier + trainingModifier
                + selectedEquipment().getModifier() + equippedItemBonus
                + progressionBonus + conditionModifier;
        Difficulty difficulty = selectedDifficulty();

        previewText.setText(
                skill.getDisplayName() + " usa " + attribute.getDisplayName() + " " + effectiveAttribute
                        + " (" + signed(attributeModifier) + ")\n"
                        + "Treinamento: " + (trained ? "+2" : "+0")
                        + " • Progressão: " + signed(progressionBonus)
                        + " • Modificador final: " + signed(totalModifier) + "\n"
                        + difficulty.getDescription()
        );
    }

    private Skill selectedSkill() {
        return (Skill) skillSpinner.getSelectedItem();
    }

    private Difficulty selectedDifficulty() {
        return (Difficulty) difficultySpinner.getSelectedItem();
    }

    private EquipmentQuality selectedEquipment() {
        return (EquipmentQuality) equipmentSpinner.getSelectedItem();
    }

    private EnumSet<ActionCondition> selectedConditions() {
        EnumSet<ActionCondition> selected = EnumSet.noneOf(ActionCondition.class);
        for (ActionCondition condition : ActionCondition.values()) {
            CheckBox input = conditionInputs.get(condition);
            if (input != null && input.isChecked()) {
                selected.add(condition);
            }
        }
        return selected;
    }

    private <T> Spinner spinner(T[] values) {
        Spinner spinner = new Spinner(context);
        spinner.setAdapter(new LabelSpinnerAdapter<>(context, Arrays.asList(values)));
        spinner.setLayoutParams(UiKit.matchWrap());
        return spinner;
    }

    private static String signed(int value) {
        return value >= 0 ? "+" + value : String.valueOf(value);
    }
}

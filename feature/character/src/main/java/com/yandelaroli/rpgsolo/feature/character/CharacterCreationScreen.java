package com.yandelaroli.rpgsolo.feature.character;

import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.yandelaroli.rpgsolo.core.model.Appearance;
import com.yandelaroli.rpgsolo.core.model.Attribute;
import com.yandelaroli.rpgsolo.core.model.CharacterBuilder;
import com.yandelaroli.rpgsolo.core.model.CharacterProfile;
import com.yandelaroli.rpgsolo.core.model.CharacterValidationException;
import com.yandelaroli.rpgsolo.core.model.Flaw;
import com.yandelaroli.rpgsolo.core.model.Origin;
import com.yandelaroli.rpgsolo.core.model.Skill;
import com.yandelaroli.rpgsolo.core.model.Talent;
import com.yandelaroli.rpgsolo.core.ui.CharacterAvatarView;
import com.yandelaroli.rpgsolo.core.ui.LabelSpinnerAdapter;
import com.yandelaroli.rpgsolo.core.ui.UiKit;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;

public final class CharacterCreationScreen {
    public interface Listener {
        void onCharacterCreated(CharacterProfile character);
        void onCancel();
    }

    private final Context context;
    private final EnumMap<Attribute, Integer> attributes = new EnumMap<>(Attribute.class);
    private final EnumMap<Attribute, TextView> attributeValues = new EnumMap<>(Attribute.class);
    private final EnumSet<Skill> selectedSkills = EnumSet.noneOf(Skill.class);
    private final Map<Integer, Talent> talentById = new HashMap<>();
    private final Map<Integer, Flaw> flawById = new HashMap<>();

    private EditText nameInput;
    private Spinner bodySpinner;
    private Spinner skinSpinner;
    private Spinner hairStyleSpinner;
    private Spinner hairColorSpinner;
    private Spinner originSpinner;
    private TextView originDescription;
    private TextView remainingPoints;
    private CharacterAvatarView avatarView;
    private RadioGroup talentGroup;
    private RadioGroup flawGroup;

    public CharacterCreationScreen(Context context) {
        this.context = context;
        for (Attribute attribute : Attribute.values()) {
            attributes.put(attribute, CharacterBuilder.STARTING_ATTRIBUTE_VALUE);
        }
    }

    public View create(Listener listener) {
        ScrollView scroll = UiKit.scrollScreen(context);
        LinearLayout root = UiKit.verticalContainer(context);
        root.addView(UiKit.title(context, "Criar personagem"));
        root.addView(UiKit.subtitle(context, "Monte o protagonista antes de iniciar a jornada."));

        addIdentity(root);
        addAppearance(root);
        addOrigin(root);
        addAttributes(root);
        addSkills(root);
        addTalentAndFlaw(root);

        Button createButton = UiKit.primaryButton(context, "Criar e iniciar");
        createButton.setOnClickListener(view -> buildCharacter(listener));
        root.addView(createButton);

        Button cancelButton = UiKit.secondaryButton(context, "Voltar ao menu");
        cancelButton.setOnClickListener(view -> listener.onCancel());
        root.addView(cancelButton);

        scroll.addView(root);
        return scroll;
    }

    private void addIdentity(LinearLayout root) {
        LinearLayout card = UiKit.card(context);
        card.addView(UiKit.sectionTitle(context, "1. Identidade"));
        nameInput = UiKit.textInput(context, "Nome do personagem");
        card.addView(nameInput);
        root.addView(card);
    }

    private void addAppearance(LinearLayout root) {
        LinearLayout card = UiKit.card(context);
        card.addView(UiKit.sectionTitle(context, "2. Aparência isométrica 2.5D"));
        card.addView(UiKit.muted(
                context,
                "O modelo acompanha corpo, pele, penteado e cor em toda a aventura."
        ));

        avatarView = new CharacterAvatarView(context);
        LinearLayout.LayoutParams avatarParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                UiKit.dp(context, 260)
        );
        avatarParams.setMargins(0, UiKit.dp(context, 4), 0, UiKit.dp(context, 12));
        avatarView.setLayoutParams(avatarParams);
        card.addView(avatarView);

        bodySpinner = addSpinner(card, "Corpo", Appearance.BodyType.values());
        skinSpinner = addSpinner(card, "Tom de pele", Appearance.SkinTone.values());
        hairStyleSpinner = addSpinner(card, "Cabelo", Appearance.HairStyle.values());
        hairColorSpinner = addSpinner(card, "Cor do cabelo", Appearance.HairColor.values());

        AdapterView.OnItemSelectedListener appearanceListener = new SimpleSelectionListener(this::refreshAvatar);
        bodySpinner.setOnItemSelectedListener(appearanceListener);
        skinSpinner.setOnItemSelectedListener(appearanceListener);
        hairStyleSpinner.setOnItemSelectedListener(appearanceListener);
        hairColorSpinner.setOnItemSelectedListener(appearanceListener);
        root.addView(card);
    }

    private void addOrigin(LinearLayout root) {
        LinearLayout card = UiKit.card(context);
        card.addView(UiKit.sectionTitle(context, "3. Origem"));
        originSpinner = addSpinner(card, "Passado", Origin.values());
        originDescription = UiKit.muted(context, "");
        originDescription.setPadding(0, UiKit.dp(context, 8), 0, 0);
        card.addView(originDescription);
        originSpinner.setOnItemSelectedListener(new SimpleSelectionListener(this::refreshOrigin));
        refreshOrigin();
        root.addView(card);
    }

    private void addAttributes(LinearLayout root) {
        LinearLayout card = UiKit.card(context);
        card.addView(UiKit.sectionTitle(context, "4. Atributos"));
        remainingPoints = UiKit.body(context, "");
        card.addView(remainingPoints);

        for (Attribute attribute : Attribute.values()) {
            LinearLayout row = new LinearLayout(context);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(0, UiKit.dp(context, 4), 0, UiKit.dp(context, 4));

            TextView label = UiKit.body(context, attribute.getDisplayName());
            label.setLayoutParams(UiKit.weighted());
            row.addView(label);

            Button minus = smallButton("−");
            minus.setContentDescription("Diminuir " + attribute.getDisplayName());
            TextView value = UiKit.body(context, "1");
            value.setGravity(Gravity.CENTER);
            value.setTextSize(UiKit.scaledSp(context, 18));
            value.setLayoutParams(new LinearLayout.LayoutParams(UiKit.dp(context, 42), ViewGroup.LayoutParams.WRAP_CONTENT));
            Button plus = smallButton("+");
            plus.setContentDescription("Aumentar " + attribute.getDisplayName());

            minus.setOnClickListener(view -> changeAttribute(attribute, -1));
            plus.setOnClickListener(view -> changeAttribute(attribute, 1));
            attributeValues.put(attribute, value);
            row.addView(minus);
            row.addView(value);
            row.addView(plus);
            card.addView(row);
        }

        Button autoButton = UiKit.secondaryButton(context, "Distribuição sugerida");
        autoButton.setOnClickListener(view -> applySuggestedAttributes());
        card.addView(autoButton);
        refreshAttributes();
        root.addView(card);
    }

    private void addSkills(LinearLayout root) {
        LinearLayout card = UiKit.card(context);
        card.addView(UiKit.sectionTitle(context, "5. Habilidades"));
        TextView hint = UiKit.muted(context, "Escolha exatamente 3 habilidades treinadas.");
        card.addView(hint);

        for (Skill skill : Skill.values()) {
            CheckBox checkBox = new CheckBox(context);
            checkBox.setText(skill.getDisplayName() + "  •  " + skill.getGoverningAttribute().getDisplayName());
            checkBox.setTextColor(UiKit.textColor(context));
            checkBox.setTextSize(UiKit.scaledSp(context, 15));
            checkBox.setMinHeight(UiKit.dp(context, 48));
            checkBox.setPadding(0, UiKit.dp(context, 3), 0, UiKit.dp(context, 3));
            checkBox.setOnCheckedChangeListener((button, checked) -> {
                if (checked && selectedSkills.size() >= CharacterBuilder.TRAINED_SKILL_COUNT) {
                    button.setChecked(false);
                    Toast.makeText(context, "Você já escolheu 3 habilidades.", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (checked) selectedSkills.add(skill); else selectedSkills.remove(skill);
                hint.setText("Selecionadas: " + selectedSkills.size() + "/" + CharacterBuilder.TRAINED_SKILL_COUNT);
            });
            card.addView(checkBox);
        }
        root.addView(card);
    }

    private void addTalentAndFlaw(LinearLayout root) {
        LinearLayout card = UiKit.card(context);
        card.addView(UiKit.sectionTitle(context, "6. Talento"));
        talentGroup = new RadioGroup(context);
        for (Talent talent : Talent.values()) {
            RadioButton button = radioButton(talent.getDisplayName() + " — " + talent.getDescription());
            talentById.put(button.getId(), talent);
            talentGroup.addView(button);
        }
        talentGroup.check(talentGroup.getChildAt(0).getId());
        card.addView(talentGroup);

        card.addView(UiKit.sectionTitle(context, "7. Defeito"));
        flawGroup = new RadioGroup(context);
        for (Flaw flaw : Flaw.values()) {
            RadioButton button = radioButton(flaw.getDisplayName() + " — " + flaw.getDescription());
            flawById.put(button.getId(), flaw);
            flawGroup.addView(button);
        }
        flawGroup.check(flawGroup.getChildAt(0).getId());
        card.addView(flawGroup);
        root.addView(card);
    }

    private void buildCharacter(Listener listener) {
        try {
            CharacterProfile character = new CharacterBuilder()
                    .setName(nameInput.getText().toString())
                    .setAppearance(currentAppearance())
                    .setOrigin((Origin) originSpinner.getSelectedItem())
                    .setAttributes(attributes)
                    .setSkills(selectedSkills)
                    .setTalent(talentById.get(talentGroup.getCheckedRadioButtonId()))
                    .setFlaw(flawById.get(flawGroup.getCheckedRadioButtonId()))
                    .build();
            listener.onCharacterCreated(character);
        } catch (CharacterValidationException error) {
            Toast.makeText(context, error.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void changeAttribute(Attribute attribute, int delta) {
        int current = attributes.get(attribute);
        int next = current + delta;
        if (next < CharacterBuilder.STARTING_ATTRIBUTE_VALUE || next > CharacterBuilder.MAX_STARTING_ATTRIBUTE) {
            return;
        }
        if (delta > 0 && pointsRemaining() == 0) {
            Toast.makeText(context, "Todos os pontos já foram usados.", Toast.LENGTH_SHORT).show();
            return;
        }
        attributes.put(attribute, next);
        refreshAttributes();
    }

    private void applySuggestedAttributes() {
        attributes.put(Attribute.STRENGTH, 3);
        attributes.put(Attribute.AGILITY, 3);
        attributes.put(Attribute.VIGOR, 3);
        attributes.put(Attribute.INTELLECT, 2);
        attributes.put(Attribute.PERCEPTION, 2);
        attributes.put(Attribute.PRESENCE, 1);
        refreshAttributes();
    }

    private void refreshAttributes() {
        for (Attribute attribute : Attribute.values()) {
            attributeValues.get(attribute).setText(String.valueOf(attributes.get(attribute)));
        }
        int remaining = pointsRemaining();
        remainingPoints.setText("Pontos restantes: " + remaining + " de " + CharacterBuilder.ATTRIBUTE_POINTS_TO_SPEND);
        remainingPoints.setTextColor(
                remaining == 0 ? UiKit.successColor(context) : UiKit.textColor(context)
        );
    }

    private int pointsRemaining() {
        int spent = 0;
        for (int value : attributes.values()) {
            spent += value - CharacterBuilder.STARTING_ATTRIBUTE_VALUE;
        }
        return CharacterBuilder.ATTRIBUTE_POINTS_TO_SPEND - spent;
    }

    private Appearance currentAppearance() {
        return new Appearance(
                (Appearance.BodyType) bodySpinner.getSelectedItem(),
                (Appearance.SkinTone) skinSpinner.getSelectedItem(),
                (Appearance.HairStyle) hairStyleSpinner.getSelectedItem(),
                (Appearance.HairColor) hairColorSpinner.getSelectedItem()
        );
    }

    private void refreshAvatar() {
        if (avatarView != null && bodySpinner.getSelectedItem() != null) {
            avatarView.setAppearance(currentAppearance());
        }
    }

    private void refreshOrigin() {
        Origin origin = (Origin) originSpinner.getSelectedItem();
        if (origin != null) {
            originDescription.setText(origin.getDescription() + "\nBônus: +1 " + origin.getBonusAttribute().getDisplayName());
        }
    }

    private <T> Spinner addSpinner(LinearLayout parent, String label, T[] values) {
        parent.addView(UiKit.label(context, label));
        Spinner spinner = new Spinner(context);
        spinner.setAdapter(new LabelSpinnerAdapter<>(context, Arrays.asList(values)));
        spinner.setBackground(UiKit.tintedBackground(
                context,
                UiKit.surfaceAltColor(context),
                UiKit.primaryDarkColor(context),
                8
        ));
        spinner.setContentDescription(label);
        spinner.setMinimumHeight(UiKit.dp(context, 48));
        spinner.setLayoutParams(UiKit.matchWrap());
        parent.addView(spinner);
        return spinner;
    }

    private Button smallButton(String text) {
        Button button = UiKit.secondaryButton(context, text);
        button.setTextSize(UiKit.scaledSp(context, 20));
        button.setLayoutParams(new LinearLayout.LayoutParams(UiKit.dp(context, 48), UiKit.dp(context, 48)));
        return button;
    }

    private RadioButton radioButton(String text) {
        RadioButton button = new RadioButton(context);
        button.setId(View.generateViewId());
        button.setText(text);
        button.setTextColor(UiKit.textColor(context));
        button.setTextSize(UiKit.scaledSp(context, 14));
        button.setMinHeight(UiKit.dp(context, 48));
        button.setPadding(0, UiKit.dp(context, 5), 0, UiKit.dp(context, 5));
        return button;
    }

    private static final class SimpleSelectionListener implements AdapterView.OnItemSelectedListener {
        private final Runnable callback;

        private SimpleSelectionListener(Runnable callback) {
            this.callback = callback;
        }

        @Override
        public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
            callback.run();
        }

        @Override
        public void onNothingSelected(AdapterView<?> parent) {
            // Os spinners sempre mantêm uma opção válida.
        }
    }
}

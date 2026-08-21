package com.yandelaroli.rpgsolo.feature.character;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;

import com.yandelaroli.rpgsolo.core.model.Attribute;
import com.yandelaroli.rpgsolo.core.model.CharacterProfile;
import com.yandelaroli.rpgsolo.core.model.Skill;
import com.yandelaroli.rpgsolo.core.model.Specialization;
import com.yandelaroli.rpgsolo.core.model.Talent;
import com.yandelaroli.rpgsolo.core.progression.ProgressionAbility;
import com.yandelaroli.rpgsolo.core.progression.ProgressionEngine;
import com.yandelaroli.rpgsolo.core.ui.CharacterAvatarView;
import com.yandelaroli.rpgsolo.core.ui.UiKit;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class CharacterSheetScreen {
    public interface Listener {
        void onBackToGame();
        void onBackToMenu();
    }

    private CharacterSheetScreen() {}

    public static View create(Context context, CharacterProfile character, Listener listener) {
        ScrollView scroll = UiKit.scrollScreen(context);
        LinearLayout root = UiKit.verticalContainer(context);
        root.addView(UiKit.title(context, character.getName()));
        root.addView(UiKit.subtitle(context, character.getOrigin().getDisplayName() + " • Nível " + character.getLevel()));

        CharacterAvatarView avatar = new CharacterAvatarView(context);
        avatar.setAppearance(character.getAppearance());
        avatar.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                UiKit.dp(context, 245)
        ));
        root.addView(avatar);

        LinearLayout resources = UiKit.card(context);
        resources.addView(UiKit.sectionTitle(context, "Recursos"));
        resources.addView(resourceRow(context, "Vida", character.getCurrentHealth(), character.getMaxHealth(), 0xFFB94F4F));
        resources.addView(resourceRow(context, "Energia", character.getCurrentEnergy(), character.getMaxEnergy(), 0xFF4E8DC4));
        root.addView(resources);

        LinearLayout progression = UiKit.card(context);
        progression.addView(UiKit.sectionTitle(context, "Progressão"));
        if (character.getLevel() == CharacterProfile.MAX_LEVEL) {
            progression.addView(UiKit.body(context, "Nível máximo alcançado."));
        } else {
            progression.addView(resourceRow(
                    context,
                    "Experiência",
                    character.getExperience(),
                    character.getExperienceForNextLevel(),
                    UiKit.primaryColor(context)
            ));
        }
        progression.addView(UiKit.muted(
                context,
                "Pontos de atributo disponíveis: " + character.getUnspentAttributePoints()
                        + "\nPontos de talento disponíveis: " + character.getUnspentTalentPoints()
                        + "\nPontos de habilidade disponíveis: " + character.getUnspentSkillPoints()
                        + "\nPontos de especialização disponíveis: "
                        + character.getUnspentSpecializationPoints()
        ));
        root.addView(progression);

        LinearLayout attributes = UiKit.card(context);
        attributes.addView(UiKit.sectionTitle(context, "Atributos"));
        for (Attribute attribute : Attribute.values()) {
            int base = character.getBaseAttribute(attribute);
            int effective = character.getEffectiveAttribute(attribute);
            String bonus = effective > base ? "  (" + base + " + origem)" : "";
            TextView row = UiKit.body(context, attribute.getDisplayName() + ":  " + effective + bonus);
            row.setPadding(0, UiKit.dp(context, 4), 0, UiKit.dp(context, 4));
            attributes.addView(row);
        }
        root.addView(attributes);

        LinearLayout traits = UiKit.card(context);
        traits.addView(UiKit.sectionTitle(context, "Habilidades treinadas"));
        List<Skill> sortedSkills = new ArrayList<>(character.getTrainedSkills());
        sortedSkills.sort(Comparator.comparing(Skill::getDisplayName));
        for (Skill skill : sortedSkills) {
            traits.addView(UiKit.body(context, "• " + skill.getDisplayName()));
        }
        traits.addView(UiKit.sectionTitle(context, "Talentos"));
        for (Talent talent : character.getTalents()) {
            traits.addView(UiKit.body(context, "• " + talent.getDisplayName()));
            traits.addView(UiKit.muted(context, talent.getDescription()));
        }
        traits.addView(UiKit.sectionTitle(context, "Especializações"));
        if (character.getSpecializations().isEmpty()) {
            traits.addView(UiKit.muted(context, "Nenhuma especialização aprendida."));
        } else {
            for (Specialization specialization : character.getSpecializations()) {
                traits.addView(UiKit.body(context, "• " + specialization.getDisplayName()));
                traits.addView(UiKit.muted(context, specialization.getDescription()));
            }
        }
        traits.addView(UiKit.sectionTitle(context, "Habilidades liberadas"));
        for (ProgressionAbility ability : new ProgressionEngine(character).getUnlockedAbilities()) {
            traits.addView(UiKit.body(context, "• " + ability.getDisplayName()));
        }
        traits.addView(UiKit.sectionTitle(context, "Defeito"));
        traits.addView(UiKit.body(context, character.getFlaw().getDisplayName()));
        traits.addView(UiKit.muted(context, character.getFlaw().getDescription()));
        root.addView(traits);

        Button gameButton = UiKit.primaryButton(context, "Voltar ao acampamento");
        gameButton.setOnClickListener(view -> listener.onBackToGame());
        root.addView(gameButton);
        Button menuButton = UiKit.secondaryButton(context, "Salvar e voltar ao menu");
        menuButton.setOnClickListener(view -> listener.onBackToMenu());
        root.addView(menuButton);

        scroll.addView(root);
        return scroll;
    }

    private static View resourceRow(Context context, String label, int current, int maximum, int color) {
        LinearLayout wrapper = new LinearLayout(context);
        wrapper.setOrientation(LinearLayout.VERTICAL);
        wrapper.setPadding(0, UiKit.dp(context, 4), 0, UiKit.dp(context, 8));

        TextView text = UiKit.body(context, label + ": " + current + "/" + maximum);
        text.setGravity(Gravity.START);
        wrapper.addView(text);

        ProgressBar bar = new ProgressBar(context, null, android.R.attr.progressBarStyleHorizontal);
        bar.setMax(Math.max(1, maximum));
        bar.setProgress(Math.max(0, current));
        bar.setProgressTintList(ColorStateList.valueOf(color));
        bar.setProgressBackgroundTintList(ColorStateList.valueOf(UiKit.surfaceAltColor(context)));
        bar.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, UiKit.dp(context, 10)));
        wrapper.addView(bar);
        return wrapper;
    }
}

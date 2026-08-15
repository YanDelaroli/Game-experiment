package com.yandelaroli.rpgsolo.core.npc;

import com.yandelaroli.rpgsolo.core.model.CompanionStatus;
import com.yandelaroli.rpgsolo.core.model.NpcRelationshipState;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

public final class NpcDefinition {
    private final String id;
    private final String name;
    private final NpcRole role;
    private final String title;
    private final String history;
    private final String personalitySummary;
    private final EnumSet<PersonalityTrait> personalityTraits;
    private final ArrayList<NpcObjectiveDefinition> objectives;
    private final LinkedHashMap<String, NpcObjectiveDefinition> objectivesById;
    private final EnumSet<BehaviorTag> approvedBehaviors;
    private final EnumSet<BehaviorTag> disapprovedBehaviors;

    public NpcDefinition(
            String id,
            String name,
            NpcRole role,
            String title,
            String history,
            String personalitySummary,
            Set<PersonalityTrait> personalityTraits,
            List<NpcObjectiveDefinition> objectives,
            Set<BehaviorTag> approvedBehaviors,
            Set<BehaviorTag> disapprovedBehaviors
    ) {
        this.id = requireText(id, "O identificador do NPC é obrigatório.");
        this.name = requireText(name, "O nome do NPC é obrigatório.");
        this.role = Objects.requireNonNull(role, "O papel do NPC é obrigatório.");
        this.title = requireText(title, "O título do NPC é obrigatório.");
        this.history = requireText(history, "A história do NPC é obrigatória.");
        this.personalitySummary = requireText(
                personalitySummary,
                "O resumo da personalidade é obrigatório."
        );
        this.personalityTraits = copyTraits(personalityTraits);
        if (this.personalityTraits.isEmpty()) {
            throw new IllegalArgumentException("O NPC precisa ter ao menos um traço de personalidade.");
        }
        this.objectives = copyObjectives(objectives);
        if (this.objectives.isEmpty()) {
            throw new IllegalArgumentException("O NPC precisa ter ao menos um objetivo próprio.");
        }
        this.objectivesById = indexObjectives(this.objectives);
        this.approvedBehaviors = copyBehaviors(approvedBehaviors, "As preferências do NPC são obrigatórias.");
        this.disapprovedBehaviors = copyBehaviors(
                disapprovedBehaviors,
                "As aversões do NPC são obrigatórias."
        );
        EnumSet<BehaviorTag> overlap = EnumSet.copyOf(this.approvedBehaviors);
        overlap.retainAll(this.disapprovedBehaviors);
        if (!overlap.isEmpty()) {
            throw new IllegalArgumentException("Um comportamento não pode ser aprovado e reprovado pelo mesmo NPC.");
        }
    }

    public NpcRelationshipState createInitialRelationship() {
        return NpcRelationshipState.initial(
                id,
                role == NpcRole.COMPANION ? CompanionStatus.AVAILABLE : CompanionStatus.NPC_ONLY,
                new LinkedHashSet<>(objectivesById.keySet())
        );
    }

    public Optional<NpcObjectiveDefinition> findObjective(String objectiveId) {
        if (objectiveId == null) return Optional.empty();
        return Optional.ofNullable(objectivesById.get(objectiveId.trim()));
    }

    public boolean approves(BehaviorTag behavior) {
        return approvedBehaviors.contains(behavior);
    }

    public boolean disapproves(BehaviorTag behavior) {
        return disapprovedBehaviors.contains(behavior);
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public NpcRole getRole() { return role; }
    public String getTitle() { return title; }
    public String getHistory() { return history; }
    public String getPersonalitySummary() { return personalitySummary; }
    public Set<PersonalityTrait> getPersonalityTraits() {
        return Collections.unmodifiableSet(personalityTraits);
    }
    public List<NpcObjectiveDefinition> getObjectives() {
        return Collections.unmodifiableList(objectives);
    }
    public Set<BehaviorTag> getApprovedBehaviors() {
        return Collections.unmodifiableSet(approvedBehaviors);
    }
    public Set<BehaviorTag> getDisapprovedBehaviors() {
        return Collections.unmodifiableSet(disapprovedBehaviors);
    }

    private static EnumSet<PersonalityTrait> copyTraits(Set<PersonalityTrait> source) {
        Objects.requireNonNull(source, "Os traços de personalidade são obrigatórios.");
        return source.isEmpty()
                ? EnumSet.noneOf(PersonalityTrait.class)
                : EnumSet.copyOf(source);
    }

    private static EnumSet<BehaviorTag> copyBehaviors(Set<BehaviorTag> source, String message) {
        Objects.requireNonNull(source, message);
        return source.isEmpty() ? EnumSet.noneOf(BehaviorTag.class) : EnumSet.copyOf(source);
    }

    private static ArrayList<NpcObjectiveDefinition> copyObjectives(List<NpcObjectiveDefinition> source) {
        Objects.requireNonNull(source, "Os objetivos do NPC são obrigatórios.");
        ArrayList<NpcObjectiveDefinition> copy = new ArrayList<>();
        for (NpcObjectiveDefinition objective : source) copy.add(Objects.requireNonNull(objective));
        return copy;
    }

    private static LinkedHashMap<String, NpcObjectiveDefinition> indexObjectives(
            List<NpcObjectiveDefinition> objectives
    ) {
        LinkedHashMap<String, NpcObjectiveDefinition> index = new LinkedHashMap<>();
        for (NpcObjectiveDefinition objective : objectives) {
            if (index.put(objective.getId(), objective) != null) {
                throw new IllegalArgumentException("Objetivo duplicado no NPC: " + objective.getId());
            }
        }
        return index;
    }

    private static String requireText(String value, String message) {
        String result = value == null ? "" : value.trim();
        if (result.isEmpty()) throw new IllegalArgumentException(message);
        return result;
    }
}

package com.yandelaroli.rpgsolo.core.npc;

import com.yandelaroli.rpgsolo.core.model.CompanionStatus;
import com.yandelaroli.rpgsolo.core.model.NpcObjectiveStatus;
import com.yandelaroli.rpgsolo.core.model.NpcRelationshipEvent;
import com.yandelaroli.rpgsolo.core.model.NpcRelationshipEventType;
import com.yandelaroli.rpgsolo.core.model.NpcRelationshipState;
import com.yandelaroli.rpgsolo.core.model.NpcRosterProgress;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public final class NpcRelationshipEngine {
    public static final int REACTION_PER_BEHAVIOR = 15;
    public static final int HELP_THRESHOLD = 40;
    public static final int LEAVE_THRESHOLD = -40;
    public static final int BETRAY_THRESHOLD = -70;

    private final ArrayList<NpcDefinition> definitions;
    private final LinkedHashMap<String, NpcDefinition> definitionsById;
    private final boolean progressReconciled;
    private NpcRosterProgress progress;

    public NpcRelationshipEngine(List<NpcDefinition> definitions, NpcRosterProgress savedProgress) {
        this.definitions = copyDefinitions(definitions);
        this.definitionsById = indexDefinitions(this.definitions);
        Reconciliation reconciliation = reconcile(
                Objects.requireNonNull(savedProgress, "O progresso de NPCs é obrigatório.")
        );
        this.progress = reconciliation.progress;
        this.progressReconciled = reconciliation.changed;
        validateRoleStates();
    }

    public NpcRosterProgress getProgress() { return progress; }
    public List<NpcDefinition> getDefinitions() { return Collections.unmodifiableList(definitions); }
    public boolean wasProgressReconciled() { return progressReconciled; }

    public Optional<NpcDefinition> findDefinition(String npcId) {
        if (npcId == null) return Optional.empty();
        return Optional.ofNullable(definitionsById.get(npcId.trim()));
    }

    public NpcRelationshipResult recruit(String npcId) {
        NpcDefinition definition = requireDefinition(npcId);
        NpcRelationshipState state = progress.requireRelationship(definition.getId());
        if (definition.getRole() != NpcRole.COMPANION) {
            return NpcRelationshipResult.rejected(
                    definition.getName() + " é um NPC importante, mas não é recrutável.",
                    progress
            );
        }
        if (state.getCompanionStatus() == CompanionStatus.ACTIVE
                || state.getCompanionStatus() == CompanionStatus.HELPING) {
            return NpcRelationshipResult.unchanged(
                    definition.getName() + " já faz parte do grupo.",
                    progress
            );
        }
        if (state.getCompanionStatus().isTerminal()) {
            return NpcRelationshipResult.rejected(
                    definition.getName() + " não pode ser recrutado depois de "
                            + state.getCompanionStatus().getDisplayName().toLowerCase() + ".",
                    progress
            );
        }

        NpcRelationshipState updated = NpcRelationshipState.restore(
                state.getNpcId(),
                state.getApproval(),
                CompanionStatus.ACTIVE,
                state.getObjectives(),
                state.getResolvedInteractionIds()
        );
        String summary = definition.getName() + " aceitou acompanhar o jogador.";
        return commit(
                definition,
                state,
                updated,
                NpcRelationshipEventType.RECRUITED,
                "recruit-" + definition.getId(),
                summary
        );
    }

    public NpcRelationshipResult interact(String npcId, NpcInteraction interaction) {
        NpcDefinition definition = requireDefinition(npcId);
        Objects.requireNonNull(interaction, "A interação é obrigatória.");
        NpcRelationshipState state = progress.requireRelationship(definition.getId());
        if (state.hasResolvedInteraction(interaction.getId())) {
            return NpcRelationshipResult.unchanged(
                    "Essa interação com " + definition.getName() + " já foi registrada.",
                    progress
            );
        }
        if (state.getCompanionStatus() == CompanionStatus.AVAILABLE) {
            return NpcRelationshipResult.rejected(
                    "Recrute " + definition.getName() + " antes de resolver essa situação.",
                    progress
            );
        }
        if (state.getCompanionStatus().isTerminal()) {
            return NpcRelationshipResult.rejected(
                    definition.getName() + " já não está disponível para novas interações.",
                    progress
            );
        }

        LinkedHashMap<String, NpcObjectiveStatus> objectives = new LinkedHashMap<>(state.getObjectives());
        if (interaction.getObjectiveId().isPresent()) {
            String objectiveId = interaction.getObjectiveId().orElseThrow();
            if (!definition.findObjective(objectiveId).isPresent()) {
                throw new IllegalArgumentException(
                        "A interação referencia um objetivo que não pertence ao NPC: " + objectiveId
                );
            }
            NpcObjectiveStatus previous = objectives.get(objectiveId);
            NpcObjectiveStatus target = interaction.getObjectiveStatus().orElseThrow();
            if (previous != null && previous.isResolved() && previous != target) {
                return NpcRelationshipResult.rejected(
                        "O objetivo de " + definition.getName() + " já possui outro desfecho.",
                        progress
                );
            }
            objectives.put(objectiveId, target);
        }

        int delta = calculateApprovalDelta(definition, interaction);
        int approval = clamp(state.getApproval() + delta);
        CompanionStatus status = resolveStatus(state.getCompanionStatus(), approval);
        LinkedHashSet<String> resolved = new LinkedHashSet<>(state.getResolvedInteractionIds());
        resolved.add(interaction.getId());
        NpcRelationshipState updated = NpcRelationshipState.restore(
                state.getNpcId(),
                approval,
                status,
                objectives,
                resolved
        );
        NpcRelationshipEventType eventType = resolveEventType(state.getCompanionStatus(), status);
        String message = reactionMessage(definition, delta, status, interaction.getSummary());
        return commit(definition, state, updated, eventType, interaction.getId(), message);
    }

    public int calculateApprovalDelta(NpcDefinition definition, NpcInteraction interaction) {
        int delta = 0;
        for (BehaviorTag behavior : interaction.getBehaviors()) {
            if (definition.approves(behavior)) delta += REACTION_PER_BEHAVIOR;
            if (definition.disapproves(behavior)) delta -= REACTION_PER_BEHAVIOR;
        }
        return delta;
    }

    private NpcRelationshipResult commit(
            NpcDefinition definition,
            NpcRelationshipState previous,
            NpcRelationshipState updated,
            NpcRelationshipEventType type,
            String actionId,
            String summary
    ) {
        NpcRelationshipEvent event = new NpcRelationshipEvent(
                progress.getNextSequence(),
                type,
                definition.getId(),
                actionId,
                previous.getApproval(),
                updated.getApproval(),
                previous.getCompanionStatus(),
                updated.getCompanionStatus(),
                summary
        );
        LinkedHashMap<String, NpcRelationshipState> relationships = new LinkedHashMap<>(
                progress.getRelationships()
        );
        relationships.put(definition.getId(), updated);
        ArrayList<NpcRelationshipEvent> history = new ArrayList<>(progress.getHistory());
        history.add(event);
        progress = NpcRosterProgress.restore(relationships, history);
        return NpcRelationshipResult.changed(event.getApprovalDelta(), summary, progress, event);
    }

    private Reconciliation reconcile(NpcRosterProgress savedProgress) {
        LinkedHashMap<String, NpcRelationshipState> relationships = new LinkedHashMap<>(
                savedProgress.getRelationships()
        );
        boolean changed = false;
        for (NpcDefinition definition : definitions) {
            NpcRelationshipState existing = relationships.get(definition.getId());
            if (existing == null) {
                relationships.put(definition.getId(), definition.createInitialRelationship());
                changed = true;
                continue;
            }
            LinkedHashMap<String, NpcObjectiveStatus> objectives = new LinkedHashMap<>(
                    existing.getObjectives()
            );
            boolean addedObjective = false;
            for (NpcObjectiveDefinition objective : definition.getObjectives()) {
                if (!objectives.containsKey(objective.getId())) {
                    objectives.put(objective.getId(), NpcObjectiveStatus.ACTIVE);
                    addedObjective = true;
                }
            }
            if (addedObjective) {
                relationships.put(
                        definition.getId(),
                        NpcRelationshipState.restore(
                                existing.getNpcId(),
                                existing.getApproval(),
                                existing.getCompanionStatus(),
                                objectives,
                                existing.getResolvedInteractionIds()
                        )
                );
                changed = true;
            }
        }
        return new Reconciliation(
                changed ? NpcRosterProgress.restore(relationships, savedProgress.getHistory()) : savedProgress,
                changed
        );
    }

    private void validateRoleStates() {
        for (NpcDefinition definition : definitions) {
            CompanionStatus status = progress.requireRelationship(definition.getId()).getCompanionStatus();
            if (definition.getRole() == NpcRole.NPC && status != CompanionStatus.NPC_ONLY) {
                throw new IllegalArgumentException("Um NPC não recrutável não pode ter estado de companheiro.");
            }
            if (definition.getRole() == NpcRole.COMPANION && status == CompanionStatus.NPC_ONLY) {
                throw new IllegalArgumentException("Um companheiro não pode ter estado exclusivo de NPC.");
            }
        }
    }

    private NpcDefinition requireDefinition(String npcId) {
        String id = npcId == null ? "" : npcId.trim();
        return findDefinition(id).orElseThrow(
                () -> new IllegalArgumentException("Definição de NPC desconhecida: " + id)
        );
    }

    private static CompanionStatus resolveStatus(CompanionStatus current, int approval) {
        if (current == CompanionStatus.NPC_ONLY || current == CompanionStatus.AVAILABLE) return current;
        if (approval <= BETRAY_THRESHOLD) return CompanionStatus.BETRAYED;
        if (approval <= LEAVE_THRESHOLD) return CompanionStatus.LEFT;
        if (approval >= HELP_THRESHOLD) return CompanionStatus.HELPING;
        return CompanionStatus.ACTIVE;
    }

    private static NpcRelationshipEventType resolveEventType(
            CompanionStatus before,
            CompanionStatus after
    ) {
        if (after == CompanionStatus.BETRAYED && before != after) {
            return NpcRelationshipEventType.BETRAYED_PLAYER;
        }
        if (after == CompanionStatus.LEFT && before != after) {
            return NpcRelationshipEventType.LEFT_GROUP;
        }
        if (after == CompanionStatus.HELPING && before != after) {
            return NpcRelationshipEventType.HELP_OFFERED;
        }
        return NpcRelationshipEventType.INTERACTION;
    }

    private static String reactionMessage(
            NpcDefinition definition,
            int delta,
            CompanionStatus status,
            String summary
    ) {
        String reaction;
        if (delta > 0) reaction = definition.getName() + " aprovou (" + signed(delta) + ").";
        else if (delta < 0) reaction = definition.getName() + " desaprovou (" + signed(delta) + ").";
        else reaction = definition.getName() + " permaneceu neutro.";

        String consequence = "";
        if (status == CompanionStatus.HELPING) {
            consequence = " Agora ajudará ativamente o jogador.";
        } else if (status == CompanionStatus.LEFT) {
            consequence = " O companheiro abandonou o grupo.";
        } else if (status == CompanionStatus.BETRAYED) {
            consequence = " O companheiro rompeu com o grupo e traiu o jogador.";
        }
        return summary + "\n" + reaction + consequence;
    }

    private static String signed(int value) {
        return value > 0 ? "+" + value : Integer.toString(value);
    }

    private static int clamp(int value) {
        return Math.max(-100, Math.min(100, value));
    }

    private static ArrayList<NpcDefinition> copyDefinitions(List<NpcDefinition> source) {
        Objects.requireNonNull(source, "As definições de NPC são obrigatórias.");
        ArrayList<NpcDefinition> copy = new ArrayList<>();
        for (NpcDefinition definition : source) copy.add(Objects.requireNonNull(definition));
        if (copy.isEmpty()) throw new IllegalArgumentException("Ao menos um NPC precisa ser definido.");
        return copy;
    }

    private static LinkedHashMap<String, NpcDefinition> indexDefinitions(List<NpcDefinition> source) {
        LinkedHashMap<String, NpcDefinition> index = new LinkedHashMap<>();
        for (NpcDefinition definition : source) {
            if (index.put(definition.getId(), definition) != null) {
                throw new IllegalArgumentException("NPC duplicado: " + definition.getId());
            }
        }
        return index;
    }

    private static final class Reconciliation {
        final NpcRosterProgress progress;
        final boolean changed;

        Reconciliation(NpcRosterProgress progress, boolean changed) {
            this.progress = progress;
            this.changed = changed;
        }
    }
}

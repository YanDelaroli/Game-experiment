package com.yandelaroli.rpgsolo.core.model;

import java.util.Objects;

public final class NpcRelationshipEvent {
    private final int sequence;
    private final NpcRelationshipEventType type;
    private final String npcId;
    private final String actionId;
    private final int approvalBefore;
    private final int approvalAfter;
    private final CompanionStatus statusBefore;
    private final CompanionStatus statusAfter;
    private final String summary;

    public NpcRelationshipEvent(
            int sequence,
            NpcRelationshipEventType type,
            String npcId,
            String actionId,
            int approvalBefore,
            int approvalAfter,
            CompanionStatus statusBefore,
            CompanionStatus statusAfter,
            String summary
    ) {
        if (sequence < 1) {
            throw new IllegalArgumentException("A sequência do relacionamento precisa ser positiva.");
        }
        validateApproval(approvalBefore);
        validateApproval(approvalAfter);
        this.sequence = sequence;
        this.type = Objects.requireNonNull(type, "O tipo do acontecimento é obrigatório.");
        this.npcId = requireIdentifier(npcId, "O NPC do acontecimento é obrigatório.");
        this.actionId = requireIdentifier(actionId, "A ação do acontecimento é obrigatória.");
        this.approvalBefore = approvalBefore;
        this.approvalAfter = approvalAfter;
        this.statusBefore = Objects.requireNonNull(statusBefore, "O estado anterior é obrigatório.");
        this.statusAfter = Objects.requireNonNull(statusAfter, "O estado novo é obrigatório.");
        this.summary = requireText(summary, "O resumo do relacionamento é obrigatório.");
    }

    public int getSequence() { return sequence; }
    public NpcRelationshipEventType getType() { return type; }
    public String getNpcId() { return npcId; }
    public String getActionId() { return actionId; }
    public int getApprovalBefore() { return approvalBefore; }
    public int getApprovalAfter() { return approvalAfter; }
    public int getApprovalDelta() { return approvalAfter - approvalBefore; }
    public CompanionStatus getStatusBefore() { return statusBefore; }
    public CompanionStatus getStatusAfter() { return statusAfter; }
    public String getSummary() { return summary; }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof NpcRelationshipEvent)) return false;
        NpcRelationshipEvent that = (NpcRelationshipEvent) other;
        return sequence == that.sequence
                && approvalBefore == that.approvalBefore
                && approvalAfter == that.approvalAfter
                && type == that.type
                && npcId.equals(that.npcId)
                && actionId.equals(that.actionId)
                && statusBefore == that.statusBefore
                && statusAfter == that.statusAfter
                && summary.equals(that.summary);
    }

    @Override
    public int hashCode() {
        return Objects.hash(
                sequence,
                type,
                npcId,
                actionId,
                approvalBefore,
                approvalAfter,
                statusBefore,
                statusAfter,
                summary
        );
    }

    private static void validateApproval(int approval) {
        if (approval < -100 || approval > 100) {
            throw new IllegalArgumentException("A aprovação precisa ficar entre -100 e 100.");
        }
    }

    private static String requireIdentifier(String value, String message) {
        String result = value == null ? "" : value.trim();
        if (result.isEmpty()) throw new IllegalArgumentException(message);
        return result;
    }

    private static String requireText(String value, String message) {
        String result = value == null ? "" : value.trim();
        if (result.isEmpty()) throw new IllegalArgumentException(message);
        return result;
    }
}

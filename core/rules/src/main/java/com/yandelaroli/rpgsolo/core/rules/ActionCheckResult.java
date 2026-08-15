package com.yandelaroli.rpgsolo.core.rules;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class ActionCheckResult {
    private final ActionCheckRequest request;
    private final int naturalRoll;
    private final List<RuleModifier> modifiers;
    private final int total;
    private final ActionOutcome outcome;

    ActionCheckResult(
            ActionCheckRequest request,
            int naturalRoll,
            List<RuleModifier> modifiers,
            int total,
            ActionOutcome outcome
    ) {
        this.request = Objects.requireNonNull(request, "A tentativa é obrigatória.");
        this.naturalRoll = naturalRoll;
        this.modifiers = Collections.unmodifiableList(new ArrayList<>(modifiers));
        this.total = total;
        this.outcome = Objects.requireNonNull(outcome, "O resultado é obrigatório.");
    }

    public ActionCheckRequest getRequest() {
        return request;
    }

    public int getNaturalRoll() {
        return naturalRoll;
    }

    public List<RuleModifier> getModifiers() {
        return modifiers;
    }

    public int getTotalModifier() {
        int totalModifier = 0;
        for (RuleModifier modifier : modifiers) {
            totalModifier += modifier.getValue();
        }
        return totalModifier;
    }

    public int getTotal() {
        return total;
    }

    public int getMargin() {
        return total - request.getDifficulty().getTargetNumber();
    }

    public ActionOutcome getOutcome() {
        return outcome;
    }
}

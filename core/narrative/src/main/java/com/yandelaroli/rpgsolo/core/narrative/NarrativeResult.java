package com.yandelaroli.rpgsolo.core.narrative;

import com.yandelaroli.rpgsolo.core.model.NarrativeProgress;
import com.yandelaroli.rpgsolo.core.rules.ActionCheckResult;

import java.util.Objects;
import java.util.Optional;

public final class NarrativeResult {
    private final boolean accepted;
    private final String message;
    private final NarrativeProgress progress;
    private final NarrativeScene scene;
    private final NarrativeChoice choice;
    private final ActionCheckResult actionCheck;
    private final boolean successfulPath;
    private final String consequenceSummary;

    private NarrativeResult(
            boolean accepted,
            String message,
            NarrativeProgress progress,
            NarrativeScene scene,
            NarrativeChoice choice,
            ActionCheckResult actionCheck,
            boolean successfulPath,
            String consequenceSummary
    ) {
        this.accepted = accepted;
        this.message = NarrativeValidation.requireText(message, "O resultado precisa de mensagem.");
        this.progress = Objects.requireNonNull(progress);
        this.scene = Objects.requireNonNull(scene);
        this.choice = choice;
        this.actionCheck = actionCheck;
        this.successfulPath = successfulPath;
        this.consequenceSummary = consequenceSummary == null ? "" : consequenceSummary.trim();
    }

    static NarrativeResult rejected(String message, NarrativeProgress progress, NarrativeScene scene) {
        return new NarrativeResult(false, message, progress, scene, null, null, false, "");
    }

    static NarrativeResult accepted(
            String message,
            NarrativeProgress progress,
            NarrativeScene scene,
            NarrativeChoice choice,
            ActionCheckResult actionCheck,
            boolean successfulPath,
            String consequenceSummary
    ) {
        return new NarrativeResult(
                true, message, progress, scene, choice, actionCheck, successfulPath, consequenceSummary
        );
    }

    public boolean isAccepted() { return accepted; }
    public String getMessage() { return message; }
    public NarrativeProgress getProgress() { return progress; }
    public NarrativeScene getScene() { return scene; }
    public Optional<NarrativeChoice> getChoice() { return Optional.ofNullable(choice); }
    public Optional<ActionCheckResult> getActionCheck() { return Optional.ofNullable(actionCheck); }
    public boolean isSuccessfulPath() { return successfulPath; }
    public String getConsequenceSummary() { return consequenceSummary; }
}

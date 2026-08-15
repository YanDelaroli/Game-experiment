package com.yandelaroli.rpgsolo.core.rules;

public enum Difficulty {
    ROUTINE("Rotineira", 6, "Quase qualquer pessoa preparada consegue."),
    FAVORABLE("Favorável", 9, "Há risco baixo e condições ajudam."),
    STANDARD("Comum", 12, "Exige competência ou alguma vantagem."),
    DEMANDING("Exigente", 15, "Uma tarefa para alguém bem preparado."),
    EXTREME("Extrema", 18, "Mesmo especialistas podem falhar."),
    LEGENDARY("Lendária", 22, "Só grandes vantagens tornam a tentativa provável.");

    private final String displayName;
    private final int targetNumber;
    private final String description;

    Difficulty(String displayName, int targetNumber, String description) {
        this.displayName = displayName;
        this.targetNumber = targetNumber;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getTargetNumber() {
        return targetNumber;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        return displayName + " • alvo " + targetNumber;
    }
}

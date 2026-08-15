package com.yandelaroli.rpgsolo.core.exploration;

import com.yandelaroli.rpgsolo.core.rules.DiceRoller;
import com.yandelaroli.rpgsolo.core.rules.DieType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.HashSet;
import java.util.Set;

public final class TravelEventTable {
    public static final int EVENT_TRIGGER_MAX = 2;

    private final Map<String, List<TravelEvent>> eventsByRegion;
    private final DiceRoller diceRoller;

    public TravelEventTable(Map<String, List<TravelEvent>> eventsByRegion, DiceRoller diceRoller) {
        Objects.requireNonNull(eventsByRegion, "As tabelas regionais são obrigatórias.");
        this.diceRoller = Objects.requireNonNull(diceRoller, "A fonte de dados é obrigatória.");
        if (eventsByRegion.isEmpty()) {
            throw new IllegalArgumentException("Ao menos uma região precisa de eventos.");
        }
        Set<String> eventIds = new HashSet<>();
        Map<String, List<TravelEvent>> copy = new LinkedHashMap<>();
        for (Map.Entry<String, List<TravelEvent>> entry : eventsByRegion.entrySet()) {
            String regionId = requireText(entry.getKey());
            List<TravelEvent> events = new ArrayList<>(Objects.requireNonNull(entry.getValue()));
            if (events.size() < 2) {
                throw new IllegalArgumentException("Cada região precisa de ao menos dois eventos.");
            }
            for (TravelEvent event : events) {
                if (!regionId.equals(event.getRegionId())) {
                    throw new IllegalArgumentException("Evento associado à região incorreta.");
                }
                if (!eventIds.add(event.getId())) {
                    throw new IllegalArgumentException("Identificador de evento repetido.");
                }
            }
            copy.put(regionId, Collections.unmodifiableList(events));
        }
        this.eventsByRegion = Collections.unmodifiableMap(copy);
    }

    public Optional<TravelEvent> rollFor(String regionId) {
        List<TravelEvent> events = eventsByRegion.get(regionId);
        if (events == null) return Optional.empty();
        int trigger = checkedRoll(DieType.D6.getSides());
        if (trigger > EVENT_TRIGGER_MAX) return Optional.empty();
        int index = checkedRoll(events.size()) - 1;
        return Optional.of(events.get(index));
    }

    public List<TravelEvent> getEventsForRegion(String regionId) {
        List<TravelEvent> events = eventsByRegion.get(regionId);
        return events == null ? Collections.emptyList() : events;
    }

    private int checkedRoll(int sides) {
        int value = diceRoller.roll(sides);
        if (value < 1 || value > sides) {
            throw new IllegalStateException("A fonte de eventos produziu um valor fora do dado.");
        }
        return value;
    }

    private static String requireText(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("A região da tabela de eventos é obrigatória.");
        }
        return value.trim();
    }
}

package com.yandelaroli.rpgsolo.core.exploration;

import java.util.Optional;

public final class TravelResult {
    private final boolean accepted;
    private final String message;
    private final ExplorationLocation location;
    private final TravelEvent event;
    private final boolean newlyDiscoveredLocation;

    private TravelResult(
            boolean accepted,
            String message,
            ExplorationLocation location,
            TravelEvent event,
            boolean newlyDiscoveredLocation
    ) {
        this.accepted = accepted;
        this.message = message;
        this.location = location;
        this.event = event;
        this.newlyDiscoveredLocation = newlyDiscoveredLocation;
    }

    public static TravelResult rejected(String message) {
        return new TravelResult(false, message, null, null, false);
    }

    public static TravelResult accepted(
            String message,
            ExplorationLocation location,
            TravelEvent event,
            boolean newlyDiscoveredLocation
    ) {
        return new TravelResult(true, message, location, event, newlyDiscoveredLocation);
    }

    public boolean isAccepted() { return accepted; }
    public String getMessage() { return message; }
    public Optional<ExplorationLocation> getLocation() { return Optional.ofNullable(location); }
    public Optional<TravelEvent> getEvent() { return Optional.ofNullable(event); }
    public boolean isNewlyDiscoveredLocation() { return newlyDiscoveredLocation; }
}

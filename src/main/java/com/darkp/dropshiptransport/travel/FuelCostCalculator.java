package com.darkp.dropshiptransport.travel;

import net.minecraft.resources.ResourceLocation;

import java.util.Map;
import java.util.Optional;

public final class FuelCostCalculator {
    public static final int PLANET_MOON_COST = 1;
    public static final int MIN_SYSTEM_COST = 24;
    public static final int MAX_SYSTEM_COST = 64;
    public static final float LOCAL_ORBIT_SCALE = 40.0F;
    public static final float SYSTEM_DISTANCE_SCALE = 10.0F;

    private FuelCostCalculator() {}

    public static int uraniumCost(BodyInfo originLocation, BodyInfo destinationLocation, Map<ResourceLocation, BodyInfo> bodies, Map<ResourceLocation, SystemInfo> systems) {
        BodyInfo originBody = resolveFuelBody(originLocation, bodies);
        BodyInfo destinationBody = resolveFuelBody(destinationLocation, bodies);

        if (originBody.id().equals(destinationBody.id())) {
            return 0;
        }

        if (isPlanetMoonPair(originBody, destinationBody)) {
            return PLANET_MOON_COST;
        }

        if (originBody.systemId().equals(destinationBody.systemId())) {
            int distance = Math.abs(originBody.orbitDistance() - destinationBody.orbitDistance());
            return Math.max(1, Math.round(distance / LOCAL_ORBIT_SCALE));
        }

        SystemInfo fromSystem = systems.get(originBody.systemId());
        SystemInfo toSystem = systems.get(destinationBody.systemId());
        if (fromSystem == null || toSystem == null) {
            return MAX_SYSTEM_COST;
        }

        int distance = Math.abs(fromSystem.galacticDistance() - toSystem.galacticDistance());
        return clamp(Math.round(distance / SYSTEM_DISTANCE_SCALE), MIN_SYSTEM_COST, MAX_SYSTEM_COST);
    }

    public static int eitrBucketCost() {
        return 1;
    }

    private static BodyInfo resolveFuelBody(BodyInfo location, Map<ResourceLocation, BodyInfo> bodies) {
        if (location.type() == BodyType.LOCAL_SPACE) {
            Optional<ResourceLocation> parent = location.parentBodyId();
            if (parent.isPresent() && bodies.containsKey(parent.get())) {
                return bodies.get(parent.get());
            }
        }
        return location;
    }

    private static boolean isPlanetMoonPair(BodyInfo a, BodyInfo b) {
        return a.parentBodyId().map(parent -> parent.equals(b.id())).orElse(false)
                || b.parentBodyId().map(parent -> parent.equals(a.id())).orElse(false);
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}

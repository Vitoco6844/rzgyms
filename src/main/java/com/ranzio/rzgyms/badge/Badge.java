package com.ranzio.rzgyms.badge;

import net.minecraft.util.Identifier;

public class Badge {

    private final String id;
    private final String name;
    private final BadgeType type;
    private final int order;
    private final String requiredTrainerId;
    private final String requiredBadgeId;

    public Badge(String id, String name, BadgeType type, int order, String requiredTrainerId, String requiredBadgeId) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.order = order;
        this.requiredTrainerId = requiredTrainerId;
        this.requiredBadgeId = requiredBadgeId;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public BadgeType getType() {
        return type;
    }

    public int getOrder() {
        return order;
    }

    public String getRequiredBadgeId() {
        return requiredBadgeId;
    }

    public String getRequiredTrainerId() {
        return requiredTrainerId;
    }

    public Identifier getIdentifier() {
        return Identifier.of("rzgyms", "badges/" + id);
    }
}

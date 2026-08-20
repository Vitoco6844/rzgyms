package com.ranzio.rzgyms.item;

import net.minecraft.item.Item;

public class BadgeItem extends Item {
    private final String badgeId;

    public BadgeItem(String badgeId, Settings settings) {
        super(settings);
        this.badgeId = badgeId;
    }

    public String getBadgeId() {
        return badgeId;
    }
}

package com.ranzio.rzgyms.badge;

import com.ranzio.rzgyms.RZGyms;
import com.ranzio.rzgyms.item.BadgeItem;
import com.ranzio.rzgyms.notification.ProgressNotifier;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class BadgeManager {

    private static final Map<String, Badge> ALL_BADGES = new LinkedHashMap<>();
    private static final Map<BadgeType, List<Badge>> BADGES_BY_TYPE = new EnumMap<>(BadgeType.class);

    public static void init() {
        RZGyms.LOGGER.info("Registering badges...");

        ALL_BADGES.clear();
        BADGES_BY_TYPE.clear();

        registerBadge(new Badge("gym_1", "Primera Medalla", BadgeType.GYM, 1, "gym_leader_1", null));
        registerBadge(new Badge("gym_2", "Segunda Medalla", BadgeType.GYM, 2, "gym_leader_2", "gym_1"));
        registerBadge(new Badge("gym_3", "Tercera Medalla", BadgeType.GYM, 3, "gym_leader_3", "gym_2"));
        registerBadge(new Badge("gym_4", "Cuarta Medalla", BadgeType.GYM, 4, "gym_leader_4", "gym_3"));

        registerBadge(new Badge("nether_champion", "Campeón Nether", BadgeType.LEAGUE_NETHER, 1, "elite_four_nether", "gym_4"));
        registerBadge(new Badge("end_champion", "Campeón End", BadgeType.LEAGUE_END, 1, "elite_four_end", "nether_champion"));
        registerBadge(new Badge("distortion_champion", "Campeón Distorsión", BadgeType.LEAGUE_DISTORTION, 2, "elite_four_distortion", "end_champion"));

        RZGyms.LOGGER.info("Registered {} badges", ALL_BADGES.size());
    }

    private static void registerBadge(Badge badge) {
        ALL_BADGES.put(badge.getId(), badge);
        BADGES_BY_TYPE.computeIfAbsent(badge.getType(), type -> new ArrayList<>()).add(badge);
    }

    public static Badge getBadge(String id) {
        return ALL_BADGES.get(id);
    }

    public static Collection<Badge> getAllBadges() {
        return Collections.unmodifiableCollection(ALL_BADGES.values());
    }

    public static List<Badge> getBadgesByType(BadgeType type) {
        return BADGES_BY_TYPE.getOrDefault(type, Collections.emptyList());
    }

    public static boolean canObtainBadge(ServerPlayerEntity player, Badge badge) {
        BadgeStorage storage = BadgeStorage.get(player.getServerWorld());

        if (storage.hasBadge(player.getUuid(), badge.getId())) {
            return false;
        }

        if (badge.getRequiredBadgeId() != null) {
            return storage.hasBadge(player.getUuid(), badge.getRequiredBadgeId());
        }

        return true;
    }

    public static boolean awardBadge(ServerPlayerEntity player, Badge badge) {
        if (!canObtainBadge(player, badge)) {
            return false;
        }

        BadgeStorage storage = BadgeStorage.get(player.getServerWorld());

        storage.addBadge(player.getUuid(), badge.getId());
        giveBadgeItem(player, badge);

        player.sendMessage(
                Text.literal("§6Has obtenido la medalla: §f" + badge.getName()),
                false
        );

        RZGyms.LOGGER.info("{} consiguio la medalla: {}", player.getName().getString(), badge.getName());

        ProgressNotifier.announceBadgeAwarded(player, badge);
        return true;
    }

    private static void giveBadgeItem(ServerPlayerEntity player, Badge badge) {
        BadgeItem badgeItem = RZGyms.getBadgeItem(badge.getId());

        if (badgeItem == null) {
            RZGyms.LOGGER.warn("No item registered for badge '{}'", badge.getId());
            return;
        }

        ItemStack badgeStack = new ItemStack(badgeItem);

        if (!player.giveItemStack(badgeStack)) {
            player.dropItem(badgeStack, false);
        }
    }

    public static Badge getNextBadge(ServerPlayerEntity player) {
        BadgeStorage storage = BadgeStorage.get(player.getServerWorld());

        for (Badge badge : ALL_BADGES.values()) {
            if (!storage.hasBadge(player.getUuid(), badge.getId()) && canObtainBadge(player, badge)) {
                return badge;
            }
        }

        return null;
    }
}

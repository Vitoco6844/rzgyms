package com.ranzio.rzgyms.badge;

import com.ranzio.rzgyms.RZGyms;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentState;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class BadgeStorage extends PersistentState {

    private static final String DATA_NAME = "rzgyms_badges";

    private final Map<UUID, Set<String>> playerBadges = new HashMap<>();

    public BadgeStorage() {
    }

    public static BadgeStorage load(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        BadgeStorage storage = new BadgeStorage();

        NbtCompound playersTag = nbt.getCompound("players");

        for (String playerIdStr : playersTag.getKeys()) {
            try {
                UUID playerId = UUID.fromString(playerIdStr);
                NbtCompound badgesTag = playersTag.getCompound(playerIdStr);

                Set<String> badges = new HashSet<>();

                for (String badgeId : badgesTag.getKeys()) {
                    if (badgesTag.getBoolean(badgeId)) {
                        badges.add(badgeId);
                    }
                }

                storage.playerBadges.put(playerId, badges);
            } catch (Exception e) {
                RZGyms.LOGGER.warn("Failed to load badge data for player id '{}'", playerIdStr, e);
            }
        }

        return storage;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        NbtCompound playersTag = new NbtCompound();

        for (Map.Entry<UUID, Set<String>> entry : playerBadges.entrySet()) {
            NbtCompound badgesTag = new NbtCompound();

            for (String badgeId : entry.getValue()) {
                badgesTag.putBoolean(badgeId, true);
            }

            playersTag.put(entry.getKey().toString(), badgesTag);
        }

        nbt.put("players", playersTag);
        return nbt;
    }

    private static final Type<BadgeStorage> TYPE = new Type<>(
            BadgeStorage::new,
            BadgeStorage::load,
            null
    );

    public static BadgeStorage get(ServerWorld world) {
        ServerWorld overworld = world.getServer().getOverworld();
        return overworld.getPersistentStateManager().getOrCreate(TYPE, DATA_NAME);
    }

    public void awardBadge(UUID playerId, String badgeId) {
        playerBadges.computeIfAbsent(playerId, id -> new HashSet<>()).add(badgeId);
        markDirty();
    }

    public void addBadge(UUID playerId, String badgeId) {
        awardBadge(playerId, badgeId);
    }

    public boolean hasBadge(UUID playerId, String badgeId) {
        return playerBadges.getOrDefault(playerId, Set.of()).contains(badgeId);
    }

    public int getBadgeCount(UUID playerId) {
        return playerBadges.getOrDefault(playerId, Set.of()).size();
    }

    public Set<String> getBadges(UUID playerId) {
        return Collections.unmodifiableSet(playerBadges.getOrDefault(playerId, Set.of()));
    }

    public void resetBadges(UUID playerId) {
        playerBadges.remove(playerId);
        markDirty();
    }

    public void save(ServerWorld world) {
        markDirty();
    }
}

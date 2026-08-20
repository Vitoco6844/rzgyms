package com.ranzio.rzgyms.league;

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

public class LeagueProgressStorage extends PersistentState {
    private static final String DATA_NAME = "rzgyms_league_progress";

    private final Map<UUID, Map<String, Set<String>>> playerLeagueProgress = new HashMap<>();

    public static LeagueProgressStorage load(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        LeagueProgressStorage storage = new LeagueProgressStorage();
        NbtCompound playersTag = nbt.getCompound("players");

        for (String playerIdString : playersTag.getKeys()) {
            try {
                UUID playerId = UUID.fromString(playerIdString);
                NbtCompound leaguesTag = playersTag.getCompound(playerIdString);
                Map<String, Set<String>> leagues = new HashMap<>();

                for (String leagueId : leaguesTag.getKeys()) {
                    NbtCompound trainersTag = leaguesTag.getCompound(leagueId);
                    Set<String> defeatedTrainers = new HashSet<>();

                    for (String trainerId : trainersTag.getKeys()) {
                        if (trainersTag.getBoolean(trainerId)) {
                            defeatedTrainers.add(trainerId);
                        }
                    }

                    leagues.put(leagueId, defeatedTrainers);
                }

                storage.playerLeagueProgress.put(playerId, leagues);
            } catch (Exception e) {
                RZGyms.LOGGER.warn("Failed to load league progress for player id '{}'", playerIdString, e);
            }
        }

        return storage;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        NbtCompound playersTag = new NbtCompound();

        for (Map.Entry<UUID, Map<String, Set<String>>> playerEntry : playerLeagueProgress.entrySet()) {
            NbtCompound leaguesTag = new NbtCompound();

            for (Map.Entry<String, Set<String>> leagueEntry : playerEntry.getValue().entrySet()) {
                NbtCompound trainersTag = new NbtCompound();

                for (String trainerId : leagueEntry.getValue()) {
                    trainersTag.putBoolean(trainerId, true);
                }

                leaguesTag.put(leagueEntry.getKey(), trainersTag);
            }

            playersTag.put(playerEntry.getKey().toString(), leaguesTag);
        }

        nbt.put("players", playersTag);
        return nbt;
    }

    private static final Type<LeagueProgressStorage> TYPE = new Type<>(
            LeagueProgressStorage::new,
            LeagueProgressStorage::load,
            null
    );

    public static LeagueProgressStorage get(ServerWorld world) {
        ServerWorld overworld = world.getServer().getOverworld();
        return overworld.getPersistentStateManager().getOrCreate(TYPE, DATA_NAME);
    }

    public boolean markTrainerDefeated(UUID playerId, String leagueId, String trainerId) {
        Set<String> defeatedTrainers = playerLeagueProgress
                .computeIfAbsent(playerId, id -> new HashMap<>())
                .computeIfAbsent(leagueId, id -> new HashSet<>());

        boolean changed = defeatedTrainers.add(trainerId);

        if (changed) {
            markDirty();
        }

        return changed;
    }

    public void resetLeague(UUID playerId, String leagueId) {
        Map<String, Set<String>> leagues = playerLeagueProgress.get(playerId);

        if (leagues == null || !leagues.containsKey(leagueId)) {
            return;
        }

        leagues.remove(leagueId);

        if (leagues.isEmpty()) {
            playerLeagueProgress.remove(playerId);
        }

        markDirty();
    }

    public Set<String> getDefeatedTrainers(UUID playerId, String leagueId) {
        Map<String, Set<String>> leagues = playerLeagueProgress.getOrDefault(playerId, Collections.emptyMap());
        return Collections.unmodifiableSet(leagues.getOrDefault(leagueId, Collections.emptySet()));
    }
}

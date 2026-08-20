package com.ranzio.rzgyms.league;

import com.ranzio.rzgyms.RZGyms;
import com.ranzio.rzgyms.badge.Badge;
import com.ranzio.rzgyms.badge.BadgeManager;
import com.ranzio.rzgyms.badge.BadgeStorage;
import com.ranzio.rzgyms.integration.RCTProgressBridge;
import com.ranzio.rzgyms.notification.ProgressNotifier;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

public class LeagueProgressManager {
    private static final Map<String, LeagueDefinition> LEAGUES_BY_ID = new LinkedHashMap<>();
    private static final Map<String, LeagueDefinition> LEAGUES_BY_TRAINER_ID = new LinkedHashMap<>();

    static {
        registerLeague(new LeagueDefinition(
                "nether",
                "Liga Nether",
                "nether_champion",
                Set.of("nether_rock", "nether_fire", "nether_ground", "nether_poison")
        ));
        registerLeague(new LeagueDefinition(
                "end",
                "Liga End",
                "end_champion",
                Set.of("end_steel", "end_dark", "end_bug", "end_ice")
        ));
        registerLeague(new LeagueDefinition(
                "distortion",
                "Liga Distorsión",
                "distortion_champion",
                Set.of("distortion_fairy", "distortion_psychic", "distortion_ghost", "distortion_dragon")
        ));
    }

    public static void onTrainerDefeated(ServerPlayerEntity player, String trainerId) {
        LeagueDefinition league = LEAGUES_BY_TRAINER_ID.get(trainerId);

        if (league == null) {
            return;
        }

        BadgeStorage badgeStorage = BadgeStorage.get(player.getServerWorld());

        if (badgeStorage.hasBadge(player.getUuid(), league.championBadgeId())) {
            return;
        }

        LeagueProgressStorage storage = LeagueProgressStorage.get(player.getServerWorld());
        boolean changed = storage.markTrainerDefeated(player.getUuid(), league.id(), trainerId);

        int defeatedCount = storage.getDefeatedTrainers(player.getUuid(), league.id()).size();
        int requiredCount = league.trainerIds().size();

        if (changed) {
            player.sendMessage(
                    Text.literal("§6" + league.displayName() + ": §f" + defeatedCount + "/" + requiredCount + " miembros derrotados."),
                    false
            );
        }

        if (defeatedCount >= requiredCount) {
            awardLeagueBadge(player, league, storage);
        }
    }

    public static void onPlayerDefeated(ServerPlayerEntity player, String trainerId) {
        LeagueDefinition league = LEAGUES_BY_TRAINER_ID.get(trainerId);

        if (league == null) {
            return;
        }

        BadgeStorage badgeStorage = BadgeStorage.get(player.getServerWorld());

        if (badgeStorage.hasBadge(player.getUuid(), league.championBadgeId())) {
            return;
        }

        LeagueProgressStorage storage = LeagueProgressStorage.get(player.getServerWorld());

        RCTProgressBridge.removeTrainerDefeats(player, league.trainerIds());

        if (storage.getDefeatedTrainers(player.getUuid(), league.id()).isEmpty()) {
            return;
        }

        storage.resetLeague(player.getUuid(), league.id());
        player.sendMessage(
                Text.literal("§cHas perdido el intento actual de " + league.displayName() + ". El progreso de esta liga se reinicio."),
                false
        );
    }

    public static boolean isLeagueTrainer(String trainerId) {
        return LEAGUES_BY_TRAINER_ID.containsKey(trainerId);
    }

    public static Collection<LeagueDefinition> getLeagues() {
        return LEAGUES_BY_ID.values();
    }

    private static void awardLeagueBadge(ServerPlayerEntity player, LeagueDefinition league, LeagueProgressStorage storage) {
        Badge badge = BadgeManager.getBadge(league.championBadgeId());

        if (badge == null) {
            RZGyms.LOGGER.warn("No badge registered for completed league '{}'", league.id());
            return;
        }

        if (BadgeManager.awardBadge(player, badge)) {
            storage.resetLeague(player.getUuid(), league.id());
            ProgressNotifier.announceLeagueCompleted(player, league);
            player.sendMessage(
                    Text.literal("§6Completaste " + league.displayName() + "."),
                    false
            );
        }
    }

    private static void registerLeague(LeagueDefinition league) {
        LEAGUES_BY_ID.put(league.id(), league);

        for (String trainerId : league.trainerIds()) {
            LEAGUES_BY_TRAINER_ID.put(trainerId, league);
        }
    }

    public record LeagueDefinition(String id, String displayName, String championBadgeId, Set<String> trainerIds) {
    }
}

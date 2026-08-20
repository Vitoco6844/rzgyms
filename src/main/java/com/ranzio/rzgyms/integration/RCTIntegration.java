package com.ranzio.rzgyms.integration;

import com.gitlab.srcmc.rctapi.api.RCTApi;
import com.gitlab.srcmc.rctapi.api.battle.BattleState;
import com.gitlab.srcmc.rctapi.api.events.Events;
import com.gitlab.srcmc.rctapi.api.trainer.Trainer;
import com.gitlab.srcmc.rctapi.api.trainer.TrainerNPC;
import com.gitlab.srcmc.rctapi.api.trainer.TrainerPlayer;
import com.gitlab.srcmc.rctapi.api.trainer.TrainerRegistry;
import com.ranzio.rzgyms.RZGyms;
import com.ranzio.rzgyms.badge.Badge;
import com.ranzio.rzgyms.badge.BadgeManager;
import com.ranzio.rzgyms.badge.BadgeStorage;
import com.ranzio.rzgyms.badge.BadgeType;
import com.ranzio.rzgyms.league.LeagueProgressManager;

import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class RCTIntegration {
    private static final Set<String> REGISTERED_API_IDS = new HashSet<>();

    public static void init() {
        RCTApi.getInstances().forEach(RCTIntegration::registerApi);
    }

    private static void registerApi(Map.Entry<String, RCTApi> apiEntry) {
        String apiId = apiEntry.getKey();

        if (!REGISTERED_API_IDS.add(apiId)) {
            return;
        }

        RCTApi api = apiEntry.getValue();
        api.getEventContext().register(Events.BATTLE_ENDED, event -> onBattleEnded(apiId, api, event.getValue()));
        RZGyms.LOGGER.info("RCTAPI integration registered for '{}'", apiId);
    }

    private static void onBattleEnded(String apiId, RCTApi api, BattleState battleState) {
        if (battleState.isEndForced()) {
            return;
        }

        for (Trainer winner : battleState.getWinners()) {
            if (!(winner instanceof TrainerPlayer trainerPlayer)) {
                continue;
            }

            ServerPlayerEntity player = trainerPlayer.getPlayer();

            for (Trainer loser : battleState.getLosers()) {
                if (loser instanceof TrainerNPC trainerNpc) {
                    String trainerId = getTrainerId(api.getTrainerRegistry(), trainerNpc);

                    if (trainerId != null) {
                        onTrainerDefeated(player, trainerId);
                    } else {
                        RZGyms.LOGGER.warn("Could not resolve defeated RCT trainer id for API '{}'", apiId);
                    }
                }
            }
        }

        for (Trainer loser : battleState.getLosers()) {
            if (!(loser instanceof TrainerPlayer trainerPlayer)) {
                continue;
            }

            ServerPlayerEntity player = trainerPlayer.getPlayer();

            for (Trainer winner : battleState.getWinners()) {
                if (winner instanceof TrainerNPC trainerNpc) {
                    String trainerId = getTrainerId(api.getTrainerRegistry(), trainerNpc);

                    if (trainerId != null) {
                        onPlayerDefeated(player, trainerId);
                    } else {
                        RZGyms.LOGGER.warn("Could not resolve winning RCT trainer id for API '{}'", apiId);
                    }
                }
            }
        }
    }

    private static String getTrainerId(TrainerRegistry registry, TrainerNPC trainerNpc) {
        for (String trainerId : registry.getIds()) {
            if (registry.getById(trainerId) == trainerNpc) {
                return trainerId;
            }
        }

        if (trainerNpc.getEntity() != null) {
            return registry.getId(trainerNpc.getEntity());
        }

        return null;
    }

    public static void onTrainerDefeated(ServerPlayerEntity player, String trainerId) {
        RZGyms.LOGGER.info("Trainer defeated: {} by player: {}",
                trainerId, player.getName().getString());

        RCTProgressBridge.recordTrainerDefeat(player, trainerId);
        LeagueProgressManager.onTrainerDefeated(player, trainerId);

        for (Badge badge : BadgeManager.getAllBadges()) {
            if (trainerId.equals(badge.getRequiredTrainerId())) {

                if (BadgeManager.canObtainBadge(player, badge)) {
                    boolean awarded = BadgeManager.awardBadge(player, badge);

                    if (awarded) {
                        BadgeStorage storage = BadgeStorage.get(player.getServerWorld());
                        storage.save(player.getServerWorld());
                    }
                }

                break;
            }
        }
    }

    public static void onPlayerDefeated(ServerPlayerEntity player, String trainerId) {
        RZGyms.LOGGER.info("Player defeated: {} by trainer: {}",
                player.getName().getString(), trainerId);

        LeagueProgressManager.onPlayerDefeated(player, trainerId);
    }

    public static boolean isGymLeader(String trainerId) {
        for (Badge badge : BadgeManager.getBadgesByType(BadgeType.GYM)) {
            if (trainerId.equals(badge.getRequiredTrainerId())) {
                return true;
            }
        }

        return false;
    }

    public static boolean isLeagueMember(String trainerId) {
        if (LeagueProgressManager.isLeagueTrainer(trainerId)) {
            return true;
        }

        for (Badge badge : BadgeManager.getAllBadges()) {
            if (badge.getType() != BadgeType.GYM) {
                if (trainerId.equals(badge.getRequiredTrainerId())) {
                    return true;
                }
            }
        }

        return false;
    }
}

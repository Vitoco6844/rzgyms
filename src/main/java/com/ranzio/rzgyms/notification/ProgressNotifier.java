package com.ranzio.rzgyms.notification;

import com.ranzio.rzgyms.badge.Badge;
import com.ranzio.rzgyms.badge.BadgeType;
import com.ranzio.rzgyms.league.LeagueProgressManager;
import net.minecraft.network.packet.s2c.play.SubtitleS2CPacket;
import net.minecraft.network.packet.s2c.play.TitleFadeS2CPacket;
import net.minecraft.network.packet.s2c.play.TitleS2CPacket;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public class ProgressNotifier {
    public static void announceBadgeAwarded(ServerPlayerEntity player, Badge badge) {
        if (badge.getType() == BadgeType.GYM) {
            announceGymLeaderDefeated(player, getGymLeaderName(badge.getId()));
        }
    }

    public static void announceLeagueCompleted(ServerPlayerEntity player, LeagueProgressManager.LeagueDefinition league) {
        String leagueName = league.displayName();

        sendTitle(
                player,
                Text.literal("Liga completada").formatted(Formatting.GOLD, Formatting.BOLD),
                Text.literal("Venciste a los 4 Altos Mandos de " + leagueName).formatted(Formatting.AQUA)
        );

        broadcast(player, Text.literal("[RZGyms] " + player.getName().getString()
                + " completo " + leagueName + ".").formatted(Formatting.GRAY));
    }

    private static void announceGymLeaderDefeated(ServerPlayerEntity player, String leaderName) {
        sendTitle(
                player,
                Text.literal("Felicidades").formatted(Formatting.GOLD, Formatting.BOLD),
                Text.literal("Venciste a " + leaderName).formatted(Formatting.AQUA)
        );

        broadcast(player, Text.literal("[RZGyms] " + player.getName().getString()
                + " vencio a " + leaderName + ".").formatted(Formatting.GRAY));
    }

    private static void sendTitle(ServerPlayerEntity player, Text title, Text subtitle) {
        player.networkHandler.sendPacket(new TitleFadeS2CPacket(10, 70, 20));
        player.networkHandler.sendPacket(new SubtitleS2CPacket(subtitle));
        player.networkHandler.sendPacket(new TitleS2CPacket(title));
    }

    private static void broadcast(ServerPlayerEntity player, Text message) {
        player.getServer().getPlayerManager().getPlayerList().forEach(serverPlayer ->
                serverPlayer.sendMessage(message, false)
        );
    }

    private static String getGymLeaderName(String badgeId) {
        return switch (badgeId) {
            case "gym_1" -> "el Lider de Gimnasio Lucha";
            case "gym_2" -> "el Lider de Gimnasio Volador";
            case "gym_3" -> "el Lider de Gimnasio Agua";
            case "gym_4" -> "el Lider de Gimnasio Normal";
            default -> "un Lider de Gimnasio";
        };
    }
}

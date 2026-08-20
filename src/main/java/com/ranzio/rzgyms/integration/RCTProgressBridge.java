package com.ranzio.rzgyms.integration;

import com.ranzio.rzgyms.RZGyms;
import net.minecraft.server.network.ServerPlayerEntity;

import java.lang.reflect.Method;
import java.util.Collection;

public final class RCTProgressBridge {
    public static final String SERIES_ID = "rzgyms";

    private RCTProgressBridge() {
    }

    public static void ensureSeries(ServerPlayerEntity player) {
        try {
            Object data = getPlayerData(player);
            Method getCurrentSeries = data.getClass().getMethod("getCurrentSeries");
            String currentSeries = (String) getCurrentSeries.invoke(data);

            if (currentSeries == null || currentSeries.isBlank() || "empty".equals(currentSeries)) {
                Method setCurrentSeries = data.getClass().getMethod("setCurrentSeries", String.class);
                setCurrentSeries.invoke(data, SERIES_ID);
                sync(data);
            }
        } catch (ReflectiveOperationException | LinkageError e) {
            RZGyms.LOGGER.debug("RCT player data is not ready for '{}': {}", player.getName().getString(), e.getMessage());
        }
    }

    public static void recordTrainerDefeat(ServerPlayerEntity player, String trainerId) {
        try {
            Object data = getPlayerData(player);
            ensureSeries(player);

            Method addProgressDefeat = data.getClass().getMethod("addProgressDefeat", String.class);
            addProgressDefeat.invoke(data, trainerId);
            sync(data);
        } catch (ReflectiveOperationException | LinkageError e) {
            RZGyms.LOGGER.warn("Could not record RCT defeat '{}' for '{}': {}",
                    trainerId, player.getName().getString(), e.getMessage());
        }
    }

    public static void removeTrainerDefeats(ServerPlayerEntity player, Collection<String> trainerIds) {
        try {
            Object data = getPlayerData(player);
            Method removeProgressDefeat = data.getClass().getMethod("removeProgressDefeat", String.class);
            boolean changed = false;

            for (String trainerId : trainerIds) {
                changed |= (boolean) removeProgressDefeat.invoke(data, trainerId);
            }

            if (changed) {
                sync(data);
            }
        } catch (ReflectiveOperationException | LinkageError e) {
            RZGyms.LOGGER.warn("Could not remove RCT defeats for '{}': {}",
                    player.getName().getString(), e.getMessage());
        }
    }

    public static void resetProgress(ServerPlayerEntity player) {
        try {
            Object data = getPlayerData(player);
            Method removeProgressDefeats = data.getClass().getMethod("removeProgressDefeats");
            removeProgressDefeats.invoke(data);

            Method setCurrentSeries = data.getClass().getMethod("setCurrentSeries", String.class);
            setCurrentSeries.invoke(data, SERIES_ID);
            sync(data);
        } catch (ReflectiveOperationException | LinkageError e) {
            RZGyms.LOGGER.warn("Could not reset RCT progress for '{}': {}", player.getName().getString(), e.getMessage());
        }
    }

    public static int getLevelCap(ServerPlayerEntity player) {
        try {
            Object data = getPlayerData(player);
            Method getLevelCap = data.getClass().getMethod("getLevelCap");
            return (int) getLevelCap.invoke(data);
        } catch (ReflectiveOperationException | LinkageError e) {
            RZGyms.LOGGER.warn("Could not read RCT level cap for '{}': {}", player.getName().getString(), e.getMessage());
            return -1;
        }
    }

    private static Object getPlayerData(ServerPlayerEntity player) throws ReflectiveOperationException {
        Class<?> rctModClass = Class.forName("com.gitlab.srcmc.rctmod.api.RCTMod");
        Object rctMod = rctModClass.getMethod("getInstance").invoke(null);
        Object trainerManager = rctModClass.getMethod("getTrainerManager").invoke(rctMod);

        for (Method method : trainerManager.getClass().getMethods()) {
            if (method.getName().equals("getData") && method.getParameterCount() == 1) {
                Class<?> parameterType = method.getParameterTypes()[0];
                if (parameterType.isAssignableFrom(player.getClass())) {
                    return method.invoke(trainerManager, player);
                }
            }
        }

        throw new NoSuchMethodException("TrainerManager#getData(ServerPlayerEntity)");
    }

    private static void sync(Object data) throws ReflectiveOperationException {
        data.getClass().getMethod("sync").invoke(data);
    }
}

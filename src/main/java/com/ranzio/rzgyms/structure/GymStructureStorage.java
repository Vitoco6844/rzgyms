package com.ranzio.rzgyms.structure;

import com.ranzio.rzgyms.RZGyms;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.PersistentState;

import java.util.HashMap;
import java.util.Map;

public class GymStructureStorage extends PersistentState {
    private static final String DATA_NAME = "rzgyms_structures";

    private final Map<String, BlockPos> generatedGyms = new HashMap<>();

    public static GymStructureStorage load(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        GymStructureStorage storage = new GymStructureStorage();
        NbtCompound gymsTag = nbt.getCompound("gyms");

        for (String gymId : gymsTag.getKeys()) {
            try {
                NbtCompound posTag = gymsTag.getCompound(gymId);
                BlockPos pos = new BlockPos(
                        posTag.getInt("x"),
                        posTag.getInt("y"),
                        posTag.getInt("z")
                );

                storage.generatedGyms.put(gymId, pos);
            } catch (Exception e) {
                RZGyms.LOGGER.warn("Failed to load generated gym '{}'", gymId, e);
            }
        }

        return storage;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        NbtCompound gymsTag = new NbtCompound();

        for (Map.Entry<String, BlockPos> entry : generatedGyms.entrySet()) {
            BlockPos pos = entry.getValue();
            NbtCompound posTag = new NbtCompound();
            posTag.putInt("x", pos.getX());
            posTag.putInt("y", pos.getY());
            posTag.putInt("z", pos.getZ());
            gymsTag.put(entry.getKey(), posTag);
        }

        nbt.put("gyms", gymsTag);
        return nbt;
    }

    private static final Type<GymStructureStorage> TYPE = new Type<>(
            GymStructureStorage::new,
            GymStructureStorage::load,
            null
    );

    public static GymStructureStorage get(ServerWorld world) {
        ServerWorld overworld = world.getServer().getOverworld();
        return overworld.getPersistentStateManager().getOrCreate(TYPE, DATA_NAME);
    }

    public boolean hasGenerated(String gymId) {
        return generatedGyms.containsKey(gymId);
    }

    public BlockPos getGeneratedPos(String gymId) {
        return generatedGyms.get(gymId);
    }

    public void markGenerated(String gymId, BlockPos pos) {
        generatedGyms.put(gymId, pos.toImmutable());
        markDirty();
    }

    public boolean reset(String gymId) {
        boolean changed = generatedGyms.remove(gymId) != null;

        if (changed) {
            markDirty();
        }

        return changed;
    }
}

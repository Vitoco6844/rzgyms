package com.ranzio.rzgyms.structure;

import com.ranzio.rzgyms.RZGyms;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.structure.StructureLiquidSettings;
import net.minecraft.structure.StructurePlacementData;
import net.minecraft.structure.StructureTemplate;
import net.minecraft.util.BlockMirror;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Heightmap;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class GymStructureManager {
    public static final String FIGHTING_GYM_ID = "fighting";
    public static final String FIGHTING_LEADER_TRAINER_ID = "gym_leader_1";
    public static final String FLYING_GYM_ID = "flying";
    public static final String WATER_GYM_ID = "water";
    public static final String NORMAL_GYM_ID = "normal";
    public static final String NORMAL_LEADER_TRAINER_ID = "gym_leader_4";
    public static final String NETHER_LEAGUE_ID = "nether_league";
    public static final String END_LEAGUE_ID = "end_league";
    public static final String DISTORTION_LEAGUE_ID = "distortion_league";
    public static final String CASINO_ID = "casino";
    public static final String BATTLE_ARENA_ID = "battle_arena";
    private static final int SEARCH_MIN = -750;
    private static final int SEARCH_MAX = 750;
    private static final int FIGHTING_GYM_WIDTH_X = 48;
    private static final int FIGHTING_GYM_LENGTH_Z = 33;
    private static final int SEARCH_STEP = 16;
    private static final int MAX_HEIGHT_SPREAD = 4;
    private static final int FOOTPRINT_SAMPLE_STEP = 16;
    private static final BlockPos FIGHTING_GYM_CENTER_OFFSET = new BlockPos(-24, 0, 16);
    private static final BlockPos FLYING_GYM_CENTER_OFFSET = new BlockPos(64, 0, 96);
    private static final BlockPos WATER_GYM_CENTER_OFFSET = new BlockPos(120, 0, 120);
    private static final BlockPos NORMAL_GYM_CENTER_OFFSET = new BlockPos(60, 0, 92);
    private static final BlockPos NETHER_LEAGUE_CENTER_OFFSET = new BlockPos(46, 0, 46);
    private static final BlockPos END_LEAGUE_CENTER_OFFSET = new BlockPos(50, 0, 96);
    private static final BlockPos DISTORTION_LEAGUE_CENTER_OFFSET = new BlockPos(72, 0, 96);
    private static final BlockPos CASINO_CENTER_OFFSET = new BlockPos(30, 0, 24);
    private static final BlockPos BATTLE_ARENA_CENTER_OFFSET = new BlockPos(24, 0, 23);

    private static final List<GymPiece> FIGHTING_GYM_PIECES = List.of(
            new GymPiece("gyms/fighting/fighting_1", new BlockPos(-48, 0, 0))
    );
    private static final BlockPos FIGHTING_LEADER_OFFSET = new BlockPos(-27, 7, 27);
    private static final BlockPos NORMAL_LEADER_OFFSET = new BlockPos(59, 13, 27);
    private static final List<GymPiece> FLYING_GYM_PIECES = List.of(
            new GymPiece("gyms/flying/gym_flying_7", new BlockPos(0, 0, 0)),
            new GymPiece("gyms/flying/gym_flying_8", new BlockPos(48, 0, 0)),
            new GymPiece("gyms/flying/gym_flying_9", new BlockPos(96, 0, 0)),

            new GymPiece("gyms/flying/gym_flying_6", new BlockPos(0, 0, 48)),
            new GymPiece("gyms/flying/gym_flying_13", new BlockPos(48, 0, 48)),
            new GymPiece("gyms/flying/gym_flying_10", new BlockPos(81, 0, 48)),

            new GymPiece("gyms/flying/gym_flying_5", new BlockPos(0, 0, 96)),
            new GymPiece("gyms/flying/gym_flying_12", new BlockPos(48, 0, 96)),
            new GymPiece("gyms/flying/gym_flying_11", new BlockPos(81, 0, 96)),

            new GymPiece("gyms/flying/gym_flying_4", new BlockPos(0, 0, 144)),
            new GymPiece("gyms/flying/gym_flying_2", new BlockPos(33, 0, 144)),
            new GymPiece("gyms/flying/gym_flying_1", new BlockPos(81, 0, 144)),
            new GymPiece("gyms/flying/gym_flying_3", new BlockPos(33, 48, 144)),

            new GymPiece("gyms/flying/gym_flying_14", new BlockPos(39, -26, 58)),
            new GymPiece("gyms/flying/gym_flying_15", new BlockPos(74, -20, 106)),
            new GymPiece("gyms/flying/gym_flying_17", new BlockPos(8, -26, 71)),
            new GymPiece("gyms/flying/gym_flying_16", new BlockPos(39, -26, 106))
    );
    private static final List<GymPiece> WATER_GYM_PIECES = List.of(
            new GymPiece("gyms/water/gym_agua_1", new BlockPos(0, 0, 0)),
            new GymPiece("gyms/water/gym_agua_10", new BlockPos(48, 0, 0)),
            new GymPiece("gyms/water/gym_agua_11", new BlockPos(96, 0, 0)),
            new GymPiece("gyms/water/gym_agua_20", new BlockPos(144, 0, 0)),
            new GymPiece("gyms/water/gym_agua_21", new BlockPos(192, 0, 0)),

            new GymPiece("gyms/water/gym_agua_2", new BlockPos(0, 0, 48)),
            new GymPiece("gyms/water/gym_agua_9", new BlockPos(48, 0, 48)),
            new GymPiece("gyms/water/gym_agua_12", new BlockPos(96, 0, 48)),
            new GymPiece("gyms/water/gym_agua_19", new BlockPos(144, 0, 48)),
            new GymPiece("gyms/water/gym_agua_22", new BlockPos(192, 0, 48)),

            new GymPiece("gyms/water/gym_agua_3", new BlockPos(0, 0, 96)),
            new GymPiece("gyms/water/gym_agua_8", new BlockPos(48, 0, 96)),
            new GymPiece("gyms/water/gym_agua_13", new BlockPos(96, 0, 96)),
            new GymPiece("gyms/water/gym_agua_26", new BlockPos(92, 48, 106)),
            new GymPiece("gyms/water/gym_agua_18", new BlockPos(144, 0, 96)),
            new GymPiece("gyms/water/gym_agua_23", new BlockPos(192, 0, 96)),

            new GymPiece("gyms/water/gym_agua_4", new BlockPos(0, 0, 144)),
            new GymPiece("gyms/water/gym_agua_7", new BlockPos(48, 0, 144)),
            new GymPiece("gyms/water/gym_agua_14", new BlockPos(96, 0, 144)),
            new GymPiece("gyms/water/gym_agua_17", new BlockPos(144, 0, 144)),
            new GymPiece("gyms/water/gym_agua_24", new BlockPos(192, 0, 144)),

            new GymPiece("gyms/water/gym_agua_5", new BlockPos(0, 0, 192)),
            new GymPiece("gyms/water/gym_agua_6", new BlockPos(48, 0, 192)),
            new GymPiece("gyms/water/gym_agua_15", new BlockPos(96, 0, 192)),
            new GymPiece("gyms/water/gym_agua_16", new BlockPos(144, 0, 192)),
            new GymPiece("gyms/water/gym_agua_25", new BlockPos(192, 0, 192))
    );
    private static final List<GymPiece> NORMAL_GYM_PIECES = List.of(
            new GymPiece("gyms/normal/gym_normal_6", new BlockPos(55, 0, 15)),
            new GymPiece("gyms/normal/gym_normal_5", new BlockPos(27, 0, 15)),

            new GymPiece("gyms/normal/gym_normal_4", new BlockPos(15, 0, 41)),
            new GymPiece("gyms/normal/gym_normal_7", new BlockPos(60, 0, 41)),

            new GymPiece("gyms/normal/gym_normal_2", new BlockPos(8, 0, 74)),
            new GymPiece("gyms/normal/gym_normal_3", new BlockPos(15, 0, 74)),
            new GymPiece("gyms/normal/gym_normal_8", new BlockPos(60, 0, 89)),

            new GymPiece("gyms/normal/gym_normal_1", new BlockPos(15, 0, 122)),
            new GymPiece("gyms/normal/gym_normal_9", new BlockPos(63, 0, 122))
    );
    private static final List<GymPiece> NETHER_LEAGUE_PIECES = List.of(
            new GymPiece("leagues/nether/nether_league_1", new BlockPos(0, 0, 0)),
            new GymPiece("leagues/nether/nether_league_2", new BlockPos(0, 0, 48)),
            new GymPiece("leagues/nether/nether_league_4", new BlockPos(48, 0, 0)),
            new GymPiece("leagues/nether/nether_league_3", new BlockPos(48, 0, 45))
    );
    private static final List<GymPiece> END_LEAGUE_PIECES = List.of(
            new GymPiece("leagues/end/end_league_1", new BlockPos(42, 0, 0)),

            new GymPiece("leagues/end/end_league_3v2", new BlockPos(14, 0, 45)),
            new GymPiece("leagues/end/end_league_2v2", new BlockPos(50, 0, 45)),

            new GymPiece("leagues/end/end_league_5", new BlockPos(-20, 0, 57)),
            new GymPiece("leagues/end/end_league_4", new BlockPos(86, 0, 57)),

            new GymPiece("leagues/end/end_league_8", new BlockPos(14, 0, 93)),
            new GymPiece("leagues/end/end_league_7", new BlockPos(50, 0, 93)),

            new GymPiece("leagues/end/end_league_9", new BlockPos(-20, 0, 105)),
            new GymPiece("leagues/end/end_league_6", new BlockPos(86, 0, 105)),

            new GymPiece("leagues/end/end_league_12", new BlockPos(14, 0, 141)),
            new GymPiece("leagues/end/end_league_11", new BlockPos(50, 0, 141)),

            new GymPiece("leagues/end/end_league_13", new BlockPos(-20, 0, 153)),
            new GymPiece("leagues/end/end_league_10", new BlockPos(86, 0, 153)),

            new GymPiece("leagues/end/end_league_16", new BlockPos(14, 0, 165)),
            new GymPiece("leagues/end/end_league_15", new BlockPos(50, 0, 165))
    );
    private static final List<GymPiece> DISTORTION_LEAGUE_PIECES = List.of(
            new GymPiece("leagues/distortion/distorion_league_1", new BlockPos(48, 0, 17)),

            new GymPiece("leagues/distortion/distorion_league_2", new BlockPos(0, 0, 48)),
            new GymPiece("leagues/distortion/distorion_league_2-1", new BlockPos(0, 48, 48)),
            new GymPiece("leagues/distortion/distorion_league_6", new BlockPos(48, 0, 65)),
            new GymPiece("leagues/distortion/distorion_league_3", new BlockPos(96, 0, 48)),
            new GymPiece("leagues/distortion/distorion_league_3-1", new BlockPos(96, 48, 48)),

            new GymPiece("leagues/distortion/distorion_league_5", new BlockPos(0, 0, 96)),
            new GymPiece("leagues/distortion/distorion_league_5-1", new BlockPos(0, 48, 96)),
            new GymPiece("leagues/distortion/distorion_league_5-2", new BlockPos(0, 96, 96)),
            new GymPiece("leagues/distortion/distorion_league_7", new BlockPos(48, 0, 96)),
            new GymPiece("leagues/distortion/distorion_league_7-1", new BlockPos(48, 48, 96)),
            new GymPiece("leagues/distortion/distorion_league_4", new BlockPos(96, 0, 96)),
            new GymPiece("leagues/distortion/distorion_league_4-1", new BlockPos(96, 48, 96)),
            new GymPiece("leagues/distortion/distorion_league_4-2", new BlockPos(96, 96, 96))
    );
    private static final List<GymPiece> CASINO_PIECES = List.of(
            new GymPiece("extras/casino/casino_1", new BlockPos(0, 0, 0), true),
            new GymPiece("extras/casino/casino_2", new BlockPos(33, 0, 0), true)
    );
    private static final List<GymPiece> BATTLE_ARENA_PIECES = List.of(
            new GymPiece("extras/arena/garena_freefire", new BlockPos(0, 0, 0))
    );

    private GymStructureManager() {
    }

    public static PlacementResult generateFightingGym(ServerCommandSource source, boolean force) {
        PlacementSearchResult searchResult = findFightingGymBase(source.getWorld());

        if (searchResult.basePos() == null) {
            return PlacementResult.failed(searchResult.message());
        }

        return placeFightingGym(source, searchResult.basePos(), force);
    }

    public static PlacementResult placeFightingGym(ServerCommandSource source, BlockPos basePos, boolean force) {
        ServerWorld world = source.getWorld();
        GymStructureStorage storage = GymStructureStorage.get(world);

        if (storage.hasGenerated(FIGHTING_GYM_ID) && !force) {
            BlockPos existingPos = storage.getGeneratedPos(FIGHTING_GYM_ID);
            return PlacementResult.failed("El gimnasio de lucha ya fue colocado en " + formatPos(existingPos) + ".");
        }

        List<LoadedPiece> loadedPieces = new ArrayList<>();

        for (GymPiece piece : FIGHTING_GYM_PIECES) {
            Optional<StructureTemplate> template = world.getStructureTemplateManager().getTemplate(piece.templateId());

            if (template.isEmpty()) {
                return PlacementResult.failed("No pude cargar la pieza " + piece.templateId() + ".");
            }

            loadedPieces.add(new LoadedPiece(piece, template.get()));
        }

        for (LoadedPiece loadedPiece : loadedPieces) {
            BlockPos piecePos = basePos.add(loadedPiece.piece().offset());
            boolean placed = placeTemplate(world, loadedPiece.template(), piecePos, loadedPiece.piece().placeEntities());

            if (!placed) {
                return PlacementResult.failed("Fallo al colocar la pieza " + loadedPiece.piece().templateId() + ".");
            }
        }

        storage.markGenerated(FIGHTING_GYM_ID, basePos);
        summonFightingLeader(source, basePos);

        RZGyms.LOGGER.info("Placed fighting gym at {}", formatPos(basePos));
        return PlacementResult.success("Gimnasio de lucha colocado en " + formatPos(basePos) + ".");
    }

    public static PlacementResult placeFightingGymCentered(ServerCommandSource source, BlockPos centerPos, boolean force) {
        BlockPos basePos = centerPos.subtract(FIGHTING_GYM_CENTER_OFFSET);
        PlacementResult result = placeFightingGym(source, basePos, force);

        if (!result.success()) {
            return result;
        }

        return PlacementResult.success("Gimnasio de lucha centrado en " + formatPos(centerPos)
                + " con origen en " + formatPos(basePos) + ".");
    }

    public static PlacementResult placeWaterGym(ServerCommandSource source, BlockPos basePos, boolean force) {
        ServerWorld world = source.getWorld();
        GymStructureStorage storage = GymStructureStorage.get(world);

        if (storage.hasGenerated(WATER_GYM_ID) && !force) {
            BlockPos existingPos = storage.getGeneratedPos(WATER_GYM_ID);
            return PlacementResult.failed("El gimnasio de agua ya fue colocado en " + formatPos(existingPos) + ".");
        }

        List<LoadedPiece> loadedPieces = new ArrayList<>();

        for (GymPiece piece : WATER_GYM_PIECES) {
            Optional<StructureTemplate> template = world.getStructureTemplateManager().getTemplate(piece.templateId());

            if (template.isEmpty()) {
                return PlacementResult.failed("No pude cargar la pieza " + piece.templateId() + ".");
            }

            loadedPieces.add(new LoadedPiece(piece, template.get()));
        }

        for (LoadedPiece loadedPiece : loadedPieces) {
            BlockPos piecePos = basePos.add(loadedPiece.piece().offset());
            boolean placed = placeTemplate(world, loadedPiece.template(), piecePos, loadedPiece.piece().placeEntities());

            if (!placed) {
                return PlacementResult.failed("Fallo al colocar la pieza " + loadedPiece.piece().templateId() + ".");
            }
        }

        storage.markGenerated(WATER_GYM_ID, basePos);

        RZGyms.LOGGER.info("Placed water gym at {}", formatPos(basePos));
        return PlacementResult.success("Gimnasio de agua colocado en " + formatPos(basePos) + ".");
    }

    public static PlacementResult placeWaterGymCentered(ServerCommandSource source, BlockPos centerPos, boolean force) {
        BlockPos basePos = centerPos.subtract(WATER_GYM_CENTER_OFFSET);
        PlacementResult result = placeWaterGym(source, basePos, force);

        if (!result.success()) {
            return result;
        }

        return PlacementResult.success("Gimnasio de agua centrado en " + formatPos(centerPos)
                + " con origen en " + formatPos(basePos) + ".");
    }

    public static PlacementResult placeFlyingGym(ServerCommandSource source, BlockPos basePos, boolean force) {
        ServerWorld world = source.getWorld();
        GymStructureStorage storage = GymStructureStorage.get(world);

        if (storage.hasGenerated(FLYING_GYM_ID) && !force) {
            BlockPos existingPos = storage.getGeneratedPos(FLYING_GYM_ID);
            return PlacementResult.failed("El gimnasio volador ya fue colocado en " + formatPos(existingPos) + ".");
        }

        List<LoadedPiece> loadedPieces = new ArrayList<>();

        for (GymPiece piece : FLYING_GYM_PIECES) {
            Optional<StructureTemplate> template = world.getStructureTemplateManager().getTemplate(piece.templateId());

            if (template.isEmpty()) {
                return PlacementResult.failed("No pude cargar la pieza " + piece.templateId() + ".");
            }

            loadedPieces.add(new LoadedPiece(piece, template.get()));
        }

        for (LoadedPiece loadedPiece : loadedPieces) {
            BlockPos piecePos = basePos.add(loadedPiece.piece().offset());
            boolean placed = placeTemplate(world, loadedPiece.template(), piecePos, loadedPiece.piece().placeEntities());

            if (!placed) {
                return PlacementResult.failed("Fallo al colocar la pieza " + loadedPiece.piece().templateId() + ".");
            }
        }

        storage.markGenerated(FLYING_GYM_ID, basePos);

        RZGyms.LOGGER.info("Placed flying gym at {}", formatPos(basePos));
        return PlacementResult.success("Gimnasio volador colocado en " + formatPos(basePos) + ".");
    }

    public static PlacementResult placeFlyingGymCentered(ServerCommandSource source, BlockPos centerPos, boolean force) {
        BlockPos basePos = centerPos.subtract(FLYING_GYM_CENTER_OFFSET);
        PlacementResult result = placeFlyingGym(source, basePos, force);

        if (!result.success()) {
            return result;
        }

        return PlacementResult.success("Gimnasio volador centrado en " + formatPos(centerPos)
                + " con origen en " + formatPos(basePos) + ".");
    }

    public static PlacementResult placeNormalGym(ServerCommandSource source, BlockPos basePos, boolean force) {
        ServerWorld world = source.getWorld();
        GymStructureStorage storage = GymStructureStorage.get(world);

        if (storage.hasGenerated(NORMAL_GYM_ID) && !force) {
            BlockPos existingPos = storage.getGeneratedPos(NORMAL_GYM_ID);
            return PlacementResult.failed("El gimnasio normal ya fue colocado en " + formatPos(existingPos) + ".");
        }

        List<LoadedPiece> loadedPieces = new ArrayList<>();

        for (GymPiece piece : NORMAL_GYM_PIECES) {
            Optional<StructureTemplate> template = world.getStructureTemplateManager().getTemplate(piece.templateId());

            if (template.isEmpty()) {
                return PlacementResult.failed("No pude cargar la pieza " + piece.templateId() + ".");
            }

            loadedPieces.add(new LoadedPiece(piece, template.get()));
        }

        for (LoadedPiece loadedPiece : loadedPieces) {
            BlockPos piecePos = basePos.add(loadedPiece.piece().offset());
            boolean placed = placeTemplate(world, loadedPiece.template(), piecePos, loadedPiece.piece().placeEntities());

            if (!placed) {
                return PlacementResult.failed("Fallo al colocar la pieza " + loadedPiece.piece().templateId() + ".");
            }
        }

        storage.markGenerated(NORMAL_GYM_ID, basePos);
        summonNormalLeader(source, basePos);

        RZGyms.LOGGER.info("Placed normal gym at {}", formatPos(basePos));
        return PlacementResult.success("Gimnasio normal colocado en " + formatPos(basePos) + ".");
    }

    public static PlacementResult placeNormalGymCentered(ServerCommandSource source, BlockPos centerPos, boolean force) {
        BlockPos basePos = centerPos.subtract(NORMAL_GYM_CENTER_OFFSET);
        PlacementResult result = placeNormalGym(source, basePos, force);

        if (!result.success()) {
            return result;
        }

        return PlacementResult.success("Gimnasio normal centrado en " + formatPos(centerPos)
                + " con origen en " + formatPos(basePos) + ".");
    }

    public static PlacementResult placeNetherLeague(ServerCommandSource source, BlockPos basePos, boolean force) {
        ServerWorld world = source.getWorld();
        GymStructureStorage storage = GymStructureStorage.get(world);

        if (storage.hasGenerated(NETHER_LEAGUE_ID) && !force) {
            BlockPos existingPos = storage.getGeneratedPos(NETHER_LEAGUE_ID);
            return PlacementResult.failed("La liga Nether ya fue colocada en " + formatPos(existingPos) + ".");
        }

        List<LoadedPiece> loadedPieces = new ArrayList<>();

        for (GymPiece piece : NETHER_LEAGUE_PIECES) {
            Optional<StructureTemplate> template = world.getStructureTemplateManager().getTemplate(piece.templateId());

            if (template.isEmpty()) {
                return PlacementResult.failed("No pude cargar la pieza " + piece.templateId() + ".");
            }

            loadedPieces.add(new LoadedPiece(piece, template.get()));
        }

        for (LoadedPiece loadedPiece : loadedPieces) {
            BlockPos piecePos = basePos.add(loadedPiece.piece().offset());
            boolean placed = placeTemplate(world, loadedPiece.template(), piecePos, loadedPiece.piece().placeEntities());

            if (!placed) {
                return PlacementResult.failed("Fallo al colocar la pieza " + loadedPiece.piece().templateId() + ".");
            }
        }

        storage.markGenerated(NETHER_LEAGUE_ID, basePos);

        RZGyms.LOGGER.info("Placed nether league at {}", formatPos(basePos));
        return PlacementResult.success("Liga Nether colocada en " + formatPos(basePos) + ".");
    }

    public static PlacementResult placeNetherLeagueCentered(ServerCommandSource source, BlockPos centerPos, boolean force) {
        BlockPos basePos = centerPos.subtract(NETHER_LEAGUE_CENTER_OFFSET);
        PlacementResult result = placeNetherLeague(source, basePos, force);

        if (!result.success()) {
            return result;
        }

        return PlacementResult.success("Liga Nether centrada en " + formatPos(centerPos)
                + " con origen en " + formatPos(basePos) + ".");
    }

    public static PlacementResult placeEndLeague(ServerCommandSource source, BlockPos basePos, boolean force) {
        ServerWorld world = source.getWorld();
        GymStructureStorage storage = GymStructureStorage.get(world);

        if (storage.hasGenerated(END_LEAGUE_ID) && !force) {
            BlockPos existingPos = storage.getGeneratedPos(END_LEAGUE_ID);
            return PlacementResult.failed("La liga End ya fue colocada en " + formatPos(existingPos) + ".");
        }

        List<LoadedPiece> loadedPieces = new ArrayList<>();

        for (GymPiece piece : END_LEAGUE_PIECES) {
            Optional<StructureTemplate> template = world.getStructureTemplateManager().getTemplate(piece.templateId());

            if (template.isEmpty()) {
                return PlacementResult.failed("No pude cargar la pieza " + piece.templateId() + ".");
            }

            loadedPieces.add(new LoadedPiece(piece, template.get()));
        }

        for (LoadedPiece loadedPiece : loadedPieces) {
            BlockPos piecePos = basePos.add(loadedPiece.piece().offset());
            boolean placed = placeTemplate(world, loadedPiece.template(), piecePos, loadedPiece.piece().placeEntities());

            if (!placed) {
                return PlacementResult.failed("Fallo al colocar la pieza " + loadedPiece.piece().templateId() + ".");
            }
        }

        storage.markGenerated(END_LEAGUE_ID, basePos);

        RZGyms.LOGGER.info("Placed end league at {}", formatPos(basePos));
        return PlacementResult.success("Liga End colocada en " + formatPos(basePos) + ".");
    }

    public static PlacementResult placeEndLeagueCentered(ServerCommandSource source, BlockPos centerPos, boolean force) {
        BlockPos basePos = centerPos.subtract(END_LEAGUE_CENTER_OFFSET);
        PlacementResult result = placeEndLeague(source, basePos, force);

        if (!result.success()) {
            return result;
        }

        return PlacementResult.success("Liga End centrada en " + formatPos(centerPos)
                + " con origen en " + formatPos(basePos) + ".");
    }

    public static PlacementResult placeDistortionLeague(ServerCommandSource source, BlockPos basePos, boolean force) {
        ServerWorld world = source.getWorld();
        GymStructureStorage storage = GymStructureStorage.get(world);

        if (storage.hasGenerated(DISTORTION_LEAGUE_ID) && !force) {
            BlockPos existingPos = storage.getGeneratedPos(DISTORTION_LEAGUE_ID);
            return PlacementResult.failed("La liga distorsion ya fue colocada en " + formatPos(existingPos) + ".");
        }

        List<LoadedPiece> loadedPieces = new ArrayList<>();

        for (GymPiece piece : DISTORTION_LEAGUE_PIECES) {
            Optional<StructureTemplate> template = world.getStructureTemplateManager().getTemplate(piece.templateId());

            if (template.isEmpty()) {
                return PlacementResult.failed("No pude cargar la pieza " + piece.templateId() + ".");
            }

            loadedPieces.add(new LoadedPiece(piece, template.get()));
        }

        for (LoadedPiece loadedPiece : loadedPieces) {
            BlockPos piecePos = basePos.add(loadedPiece.piece().offset());
            boolean placed = placeTemplate(world, loadedPiece.template(), piecePos, loadedPiece.piece().placeEntities());

            if (!placed) {
                return PlacementResult.failed("Fallo al colocar la pieza " + loadedPiece.piece().templateId() + ".");
            }
        }

        storage.markGenerated(DISTORTION_LEAGUE_ID, basePos);

        RZGyms.LOGGER.info("Placed distortion league at {}", formatPos(basePos));
        return PlacementResult.success("Liga distorsion colocada en " + formatPos(basePos) + ".");
    }

    public static PlacementResult placeDistortionLeagueCentered(ServerCommandSource source, BlockPos centerPos, boolean force) {
        BlockPos basePos = centerPos.subtract(DISTORTION_LEAGUE_CENTER_OFFSET);
        PlacementResult result = placeDistortionLeague(source, basePos, force);

        if (!result.success()) {
            return result;
        }

        return PlacementResult.success("Liga distorsion centrada en " + formatPos(centerPos)
                + " con origen en " + formatPos(basePos) + ".");
    }

    public static PlacementResult placeCasino(ServerCommandSource source, BlockPos basePos, boolean force) {
        return placePieceGroup(source, basePos, force, CASINO_ID, "El casino", "Casino colocado", CASINO_PIECES);
    }

    public static PlacementResult placeCasinoCentered(ServerCommandSource source, BlockPos centerPos, boolean force) {
        BlockPos basePos = centerPos.subtract(CASINO_CENTER_OFFSET);
        PlacementResult result = placeCasino(source, basePos, force);

        if (!result.success()) {
            return result;
        }

        return PlacementResult.success("Casino centrado en " + formatPos(centerPos)
                + " con origen en " + formatPos(basePos) + ".");
    }

    public static PlacementResult placeBattleArena(ServerCommandSource source, BlockPos basePos, boolean force) {
        return placePieceGroup(source, basePos, force, BATTLE_ARENA_ID, "La arena", "Arena colocada", BATTLE_ARENA_PIECES);
    }

    public static PlacementResult placeBattleArenaCentered(ServerCommandSource source, BlockPos centerPos, boolean force) {
        BlockPos basePos = centerPos.subtract(BATTLE_ARENA_CENTER_OFFSET);
        PlacementResult result = placeBattleArena(source, basePos, force);

        if (!result.success()) {
            return result;
        }

        return PlacementResult.success("Arena centrada en " + formatPos(centerPos)
                + " con origen en " + formatPos(basePos) + ".");
    }

    public static PlacementResult respawnFightingLeader(ServerCommandSource source) {
        PlacementStatus status = getFightingGymStatus(source.getWorld());

        if (!status.generated()) {
            return PlacementResult.failed("El gimnasio de lucha aun no tiene una base guardada.");
        }

        summonFightingLeader(source, status.pos());
        return PlacementResult.success("Korrina fue enviada a " + formatPos(getFightingLeaderPos(status.pos())) + ".");
    }

    public static PlacementResult respawnNormalLeader(ServerCommandSource source) {
        GymStructureStorage storage = GymStructureStorage.get(source.getWorld());

        if (!storage.hasGenerated(NORMAL_GYM_ID)) {
            return PlacementResult.failed("El gimnasio normal aun no tiene una base guardada.");
        }

        BlockPos basePos = storage.getGeneratedPos(NORMAL_GYM_ID);
        summonNormalLeader(source, basePos);
        return PlacementResult.success("Norman fue enviado a " + formatPos(getNormalLeaderPos(basePos)) + ".");
    }

    public static PlacementStatus getFightingGymStatus(ServerWorld world) {
        GymStructureStorage storage = GymStructureStorage.get(world);
        return new PlacementStatus(storage.hasGenerated(FIGHTING_GYM_ID), storage.getGeneratedPos(FIGHTING_GYM_ID));
    }

    public static boolean resetFightingGymFlag(ServerWorld world) {
        return GymStructureStorage.get(world).reset(FIGHTING_GYM_ID);
    }

    public static BlockPos getFightingLeaderPos(BlockPos basePos) {
        return basePos.add(FIGHTING_LEADER_OFFSET);
    }

    public static BlockPos getNormalLeaderPos(BlockPos basePos) {
        return basePos.add(NORMAL_LEADER_OFFSET);
    }

    private static PlacementSearchResult findFightingGymBase(ServerWorld world) {
        SearchCandidate bestCandidate = null;

        for (int baseX = SEARCH_MIN + FIGHTING_GYM_WIDTH_X; baseX <= SEARCH_MAX; baseX += SEARCH_STEP) {
            for (int baseZ = SEARCH_MIN; baseZ <= SEARCH_MAX - FIGHTING_GYM_LENGTH_Z; baseZ += SEARCH_STEP) {
                SearchCandidate candidate = evaluateFightingGymCandidate(world, baseX, baseZ);

                if (candidate == null) {
                    continue;
                }

                if (bestCandidate == null || candidate.score() < bestCandidate.score()) {
                    bestCandidate = candidate;
                }
            }
        }

        if (bestCandidate == null) {
            return new PlacementSearchResult(
                    null,
                    "No encontre una zona plana dentro de X/Z -750..750 para colocar el gimnasio de lucha."
            );
        }

        return new PlacementSearchResult(bestCandidate.basePos(), "Zona encontrada.");
    }

    private static SearchCandidate evaluateFightingGymCandidate(ServerWorld world, int baseX, int baseZ) {
        int minY = Integer.MAX_VALUE;
        int maxY = Integer.MIN_VALUE;

        int startX = baseX - FIGHTING_GYM_WIDTH_X;
        int endX = baseX - 1;
        int startZ = baseZ;
        int endZ = baseZ + FIGHTING_GYM_LENGTH_Z - 1;

        for (int x : sampleAxis(startX, endX)) {
            for (int z : sampleAxis(startZ, endZ)) {
                int topY = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);
                BlockPos groundPos = new BlockPos(x, topY - 1, z);

                if (world.getBlockState(groundPos).isAir() || !world.getFluidState(groundPos).isEmpty()) {
                    return null;
                }

                minY = Math.min(minY, topY);
                maxY = Math.max(maxY, topY);
            }
        }

        int spread = maxY - minY;

        if (spread > MAX_HEIGHT_SPREAD) {
            return null;
        }

        int centerX = startX + FIGHTING_GYM_WIDTH_X / 2;
        int centerZ = startZ + FIGHTING_GYM_LENGTH_Z / 2;
        long distanceScore = (long) centerX * centerX + (long) centerZ * centerZ;
        long score = (long) spread * 1_000_000L + distanceScore;

        return new SearchCandidate(new BlockPos(baseX, minY, baseZ), score);
    }

    private static List<Integer> sampleAxis(int start, int end) {
        List<Integer> samples = new ArrayList<>();

        for (int value = start; value <= end; value += FOOTPRINT_SAMPLE_STEP) {
            samples.add(value);
        }

        if (samples.isEmpty() || samples.get(samples.size() - 1) != end) {
            samples.add(end);
        }

        return samples;
    }

    private static void summonFightingLeader(ServerCommandSource source, BlockPos basePos) {
        BlockPos leaderPos = getFightingLeaderPos(basePos);
        summonPersistentTrainerFacingNorth(source, FIGHTING_LEADER_TRAINER_ID, leaderPos);
        RZGyms.LOGGER.info("Requested persistent fighting leader spawn at {}", formatPos(leaderPos));
    }

    private static void summonNormalLeader(ServerCommandSource source, BlockPos basePos) {
        BlockPos leaderPos = getNormalLeaderPos(basePos);
        summonPersistentTrainer(source, NORMAL_LEADER_TRAINER_ID, leaderPos);
        RZGyms.LOGGER.info("Requested persistent normal leader spawn at {}", formatPos(leaderPos));
    }

    private static void summonPersistentTrainer(ServerCommandSource source, String trainerId, BlockPos pos) {
        String command = "rctmod trainer summon_persistent " + trainerId
                + " at " + pos.getX() + " " + pos.getY() + " " + pos.getZ();
        source.getServer().getCommandManager().executeWithPrefix(source.withLevel(4).withSilent(), command);
    }

    private static void summonPersistentTrainerFacingNorth(ServerCommandSource source, String trainerId, BlockPos pos) {
        String command = "execute rotated 180 0 run rctmod trainer summon_persistent " + trainerId
                + " at " + pos.getX() + " " + pos.getY() + " " + pos.getZ();
        source.getServer().getCommandManager().executeWithPrefix(source.withLevel(4).withSilent(), command);
    }

    private static PlacementResult placePieceGroup(
            ServerCommandSource source,
            BlockPos basePos,
            boolean force,
            String structureId,
            String existingLabel,
            String successLabel,
            List<GymPiece> pieces
    ) {
        ServerWorld world = source.getWorld();
        GymStructureStorage storage = GymStructureStorage.get(world);

        if (storage.hasGenerated(structureId) && !force) {
            BlockPos existingPos = storage.getGeneratedPos(structureId);
            return PlacementResult.failed(existingLabel + " ya fue colocado en " + formatPos(existingPos) + ".");
        }

        List<LoadedPiece> loadedPieces = new ArrayList<>();

        for (GymPiece piece : pieces) {
            Optional<StructureTemplate> template = world.getStructureTemplateManager().getTemplate(piece.templateId());

            if (template.isEmpty()) {
                return PlacementResult.failed("No pude cargar la pieza " + piece.templateId() + ".");
            }

            loadedPieces.add(new LoadedPiece(piece, template.get()));
        }

        for (LoadedPiece loadedPiece : loadedPieces) {
            BlockPos piecePos = basePos.add(loadedPiece.piece().offset());
            boolean placed = placeTemplate(world, loadedPiece.template(), piecePos, loadedPiece.piece().placeEntities());

            if (!placed) {
                return PlacementResult.failed("Fallo al colocar la pieza " + loadedPiece.piece().templateId() + ".");
            }
        }

        storage.markGenerated(structureId, basePos);

        RZGyms.LOGGER.info("Placed {} at {}", structureId, formatPos(basePos));
        return PlacementResult.success(successLabel + " en " + formatPos(basePos) + ".");
    }

    private static boolean placeTemplate(ServerWorld world, StructureTemplate template, BlockPos pos, boolean placeEntities) {
        StructurePlacementData placementData = new StructurePlacementData()
                .setMirror(BlockMirror.NONE)
                .setRotation(BlockRotation.NONE)
                .setIgnoreEntities(!placeEntities)
                .setUpdateNeighbors(true)
                .setLiquidSettings(StructureLiquidSettings.IGNORE_WATERLOGGING);

        Random random = Random.create(world.getSeed() ^ pos.asLong());
        return template.place(world, pos, pos, placementData, random, 2);
    }

    private static Identifier createTemplateId(String path) {
        return Identifier.of(RZGyms.MOD_ID, path);
    }

    private static String formatPos(BlockPos pos) {
        if (pos == null) {
            return "desconocido";
        }

        return pos.getX() + " " + pos.getY() + " " + pos.getZ();
    }

    private record GymPiece(Identifier templateId, BlockPos offset, boolean placeEntities) {
        private GymPiece(String templatePath, BlockPos offset) {
            this(templatePath, offset, false);
        }

        private GymPiece(String templatePath, BlockPos offset, boolean placeEntities) {
            this(createTemplateId(templatePath), offset, placeEntities);
        }
    }

    private record LoadedPiece(GymPiece piece, StructureTemplate template) {
    }

    public record PlacementResult(boolean success, String message) {
        public static PlacementResult success(String message) {
            return new PlacementResult(true, message);
        }

        public static PlacementResult failed(String message) {
            return new PlacementResult(false, message);
        }
    }

    public record PlacementStatus(boolean generated, BlockPos pos) {
    }

    private record PlacementSearchResult(BlockPos basePos, String message) {
    }

    private record SearchCandidate(BlockPos basePos, long score) {
    }
}

package com.ranzio.rzgyms;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;

import com.ranzio.rzgyms.badge.BadgeManager;
import com.ranzio.rzgyms.badge.BadgeStorage;
import com.ranzio.rzgyms.integration.RCTIntegration;
import com.ranzio.rzgyms.integration.RCTProgressBridge;
import com.ranzio.rzgyms.item.BadgeItem;
import com.ranzio.rzgyms.league.LeagueProgressManager;
import com.ranzio.rzgyms.league.LeagueProgressStorage;
import com.ranzio.rzgyms.structure.GymStructureManager;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;

import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.command.argument.BlockPosArgumentType;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

public class RZGyms implements ModInitializer {

	public static final String MOD_ID = "rzgyms";
	public static final String MOD_NAME = "RZGyms";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static final BadgeItem GYM_1_BADGE = new BadgeItem("gym_1", new Item.Settings().maxCount(1));
	public static final BadgeItem GYM_2_BADGE = new BadgeItem("gym_2", new Item.Settings().maxCount(1));
	public static final BadgeItem GYM_3_BADGE = new BadgeItem("gym_3", new Item.Settings().maxCount(1));
	public static final BadgeItem GYM_4_BADGE = new BadgeItem("gym_4", new Item.Settings().maxCount(1));
	public static final BadgeItem NETHER_CHAMPION_BADGE = new BadgeItem("nether_champion", new Item.Settings().maxCount(1));
	public static final BadgeItem END_CHAMPION_BADGE = new BadgeItem("end_champion", new Item.Settings().maxCount(1));
	public static final BadgeItem DISTORTION_CHAMPION_BADGE = new BadgeItem("distortion_champion", new Item.Settings().maxCount(1));

	private static final Map<String, BadgeItem> BADGE_ITEMS = new LinkedHashMap<>();

	@Override
	public void onInitialize() {
		LOGGER.info("[RZGyms] Loading RZGyms...");

		registerBadgeItem("gym_1_badge", GYM_1_BADGE);
		registerBadgeItem("gym_2_badge", GYM_2_BADGE);
		registerBadgeItem("gym_3_badge", GYM_3_BADGE);
		registerBadgeItem("gym_4_badge", GYM_4_BADGE);
		registerBadgeItem("nether_champion_badge", NETHER_CHAMPION_BADGE);
		registerBadgeItem("end_champion_badge", END_CHAMPION_BADGE);
		registerBadgeItem("distortion_champion_badge", DISTORTION_CHAMPION_BADGE);

		BadgeManager.init();
		RCTIntegration.init();

		CommandRegistrationCallback.EVENT.register(this::registerCommands);
		ServerLifecycleEvents.SERVER_STARTED.register(server -> RCTIntegration.init());

		LOGGER.info("Conectado correctamente a Cobblemon");

		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
			ServerPlayerEntity player = handler.getPlayer();
			server.execute(() -> RCTProgressBridge.ensureSeries(player));
			player.sendMessage(Text.literal("Bienvenido a RZGyms!"), false);
		});
	}

	public static BadgeItem getBadgeItem(String badgeId) {
		return BADGE_ITEMS.get(badgeId);
	}

	private static void registerBadgeItem(String id, BadgeItem item) {
		registerItem(id, item);
		BADGE_ITEMS.put(item.getBadgeId(), item);
	}

	private static void registerItem(String id, Item item) {
		Registry.register(Registries.ITEM, Identifier.of(MOD_ID, id), item);
	}

	private void registerCommands(
			CommandDispatcher<ServerCommandSource> dispatcher,
			CommandRegistryAccess registryAccess,
			CommandManager.RegistrationEnvironment environment
	) {
		dispatcher.register(CommandManager.literal("rzgyms")
				.requires(source -> source.hasPermissionLevel(2))

				.then(CommandManager.literal("award")
						.then(CommandManager.argument("trainerId", StringArgumentType.string())
								.executes(this::awardBadge)
						)
				)

				.then(CommandManager.literal("badges")
						.executes(this::showBadges)
				)

				.then(CommandManager.literal("levelcap")
						.executes(this::showLevelCap)
				)

				.then(CommandManager.literal("reset")
						.executes(this::resetBadges)
				)

				.then(CommandManager.literal("league")
						.then(CommandManager.literal("nether")
								.then(CommandManager.argument("pos", BlockPosArgumentType.blockPos())
										.executes(context -> placeNetherLeagueCentered(context, false))
										.then(CommandManager.literal("force")
												.executes(context -> placeNetherLeagueCentered(context, true))
										)
								)
						)
						.then(CommandManager.literal("end")
								.then(CommandManager.argument("pos", BlockPosArgumentType.blockPos())
										.executes(context -> placeEndLeagueCentered(context, false))
										.then(CommandManager.literal("force")
												.executes(context -> placeEndLeagueCentered(context, true))
										)
								)
						)
						.then(CommandManager.literal("distortion")
								.then(CommandManager.argument("pos", BlockPosArgumentType.blockPos())
										.executes(context -> placeDistortionLeagueCentered(context, false))
										.then(CommandManager.literal("force")
												.executes(context -> placeDistortionLeagueCentered(context, true))
										)
								)
						)
						.then(CommandManager.literal("progress")
								.executes(this::showLeagueProgress)
						)
						.then(CommandManager.literal("reset")
								.executes(this::resetLeagueProgress)
						)
						.then(CommandManager.literal("lose")
								.then(CommandManager.argument("trainerId", StringArgumentType.string())
										.executes(this::recordLeagueLoss)
								)
						)
				)

				.then(CommandManager.literal("structure")
						.then(CommandManager.literal("casino")
								.then(CommandManager.argument("pos", BlockPosArgumentType.blockPos())
										.executes(context -> placeCasinoCentered(context, false))
										.then(CommandManager.literal("force")
												.executes(context -> placeCasinoCentered(context, true))
										)
								)
						)
						.then(CommandManager.literal("arena")
								.then(CommandManager.argument("pos", BlockPosArgumentType.blockPos())
										.executes(context -> placeBattleArenaCentered(context, false))
										.then(CommandManager.literal("force")
												.executes(context -> placeBattleArenaCentered(context, true))
										)
								)
						)
				)

				.then(CommandManager.literal("gym")
						.then(CommandManager.literal("fighting")
								.then(CommandManager.argument("pos", BlockPosArgumentType.blockPos())
										.executes(context -> placeFightingGym(context, false))
										.then(CommandManager.literal("force")
												.executes(context -> placeFightingGym(context, true))
										)
								)
						)
						.then(CommandManager.literal("water")
								.then(CommandManager.argument("pos", BlockPosArgumentType.blockPos())
										.executes(context -> placeWaterGym(context, false))
										.then(CommandManager.literal("force")
												.executes(context -> placeWaterGym(context, true))
										)
								)
						)
						.then(CommandManager.literal("flying")
								.then(CommandManager.argument("pos", BlockPosArgumentType.blockPos())
										.executes(context -> placeFlyingGym(context, false))
										.then(CommandManager.literal("force")
												.executes(context -> placeFlyingGym(context, true))
										)
								)
						)
						.then(CommandManager.literal("normal")
								.then(CommandManager.argument("pos", BlockPosArgumentType.blockPos())
										.executes(context -> placeNormalGym(context, false))
										.then(CommandManager.literal("force")
												.executes(context -> placeNormalGym(context, true))
										)
								)
						)
						.then(CommandManager.literal("place")
								.then(CommandManager.literal("fighting")
										.then(CommandManager.argument("pos", BlockPosArgumentType.blockPos())
												.executes(context -> placeFightingGymCentered(context, false))
												.then(CommandManager.literal("force")
														.executes(context -> placeFightingGymCentered(context, true))
												)
										)
								)
								.then(CommandManager.literal("water")
										.then(CommandManager.argument("pos", BlockPosArgumentType.blockPos())
												.executes(context -> placeWaterGymCentered(context, false))
												.then(CommandManager.literal("force")
														.executes(context -> placeWaterGymCentered(context, true))
												)
										)
								)
								.then(CommandManager.literal("flying")
										.then(CommandManager.argument("pos", BlockPosArgumentType.blockPos())
												.executes(context -> placeFlyingGymCentered(context, false))
												.then(CommandManager.literal("force")
														.executes(context -> placeFlyingGymCentered(context, true))
												)
										)
								)
								.then(CommandManager.literal("normal")
										.then(CommandManager.argument("pos", BlockPosArgumentType.blockPos())
												.executes(context -> placeNormalGymCentered(context, false))
												.then(CommandManager.literal("force")
														.executes(context -> placeNormalGymCentered(context, true))
												)
										)
								)
						)
						.then(CommandManager.literal("generate")
								.then(CommandManager.literal("fighting")
										.executes(context -> generateFightingGym(context, false))
										.then(CommandManager.literal("force")
												.executes(context -> generateFightingGym(context, true))
										)
								)
						)
						.then(CommandManager.literal("status")
								.executes(this::showGymStatus)
						)
						.then(CommandManager.literal("reset")
								.then(CommandManager.literal("fighting")
										.executes(this::resetFightingGymFlag)
								)
						)
						.then(CommandManager.literal("respawn")
								.then(CommandManager.literal("fighting")
										.executes(this::respawnFightingLeader)
								)
								.then(CommandManager.literal("normal")
										.executes(this::respawnNormalLeader)
								)
						)
				)
		);
	}

	private int awardBadge(CommandContext<ServerCommandSource> context) {
		String trainerId = StringArgumentType.getString(context, "trainerId");

		try {
			ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
			RCTIntegration.onTrainerDefeated(player, trainerId);
			return 1;
		} catch (Exception e) {
			context.getSource().sendError(Text.literal("Error: " + e.getMessage()));
			return 0;
		}
	}

	private int showBadges(CommandContext<ServerCommandSource> context) {
		try {
			ServerPlayerEntity player = context.getSource().getPlayerOrThrow();

			BadgeStorage storage = BadgeStorage.get(player.getServerWorld());

			player.sendMessage(
					Text.literal("Tienes " + storage.getBadgeCount(player.getUuid()) + " medallas."),
					false
			);

			return 1;
		} catch (Exception e) {
			context.getSource().sendError(Text.literal("Error: " + e.getMessage()));
			return 0;
		}
	}

	private int showLevelCap(CommandContext<ServerCommandSource> context) {
		try {
			ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
			RCTProgressBridge.ensureSeries(player);
			int levelCap = RCTProgressBridge.getLevelCap(player);

			if (levelCap < 0) {
				player.sendMessage(Text.literal("No pude leer el level cap de RCT."), false);
			} else {
				player.sendMessage(Text.literal("Tu level cap actual es " + levelCap + "."), false);
			}

			return 1;
		} catch (Exception e) {
			context.getSource().sendError(Text.literal("Error: " + e.getMessage()));
			return 0;
		}
	}

	private int resetBadges(CommandContext<ServerCommandSource> context) {
		try {
			ServerPlayerEntity player = context.getSource().getPlayerOrThrow();

			BadgeStorage storage = BadgeStorage.get(player.getServerWorld());
			storage.resetBadges(player.getUuid());
			RCTProgressBridge.resetProgress(player);

			player.sendMessage(
					Text.literal("Tus medallas han sido reiniciadas."),
					false
			);

			return 1;
		} catch (Exception e) {
			context.getSource().sendError(Text.literal("Error: " + e.getMessage()));
			return 0;
		}
	}

	private int showLeagueProgress(CommandContext<ServerCommandSource> context) {
		try {
			ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
			LeagueProgressStorage storage = LeagueProgressStorage.get(player.getServerWorld());
			BadgeStorage badgeStorage = BadgeStorage.get(player.getServerWorld());

			player.sendMessage(Text.literal("Progreso de ligas:"), false);

			for (LeagueProgressManager.LeagueDefinition league : LeagueProgressManager.getLeagues()) {
				Set<String> defeatedTrainers = storage.getDefeatedTrainers(player.getUuid(), league.id());
				boolean completed = badgeStorage.hasBadge(player.getUuid(), league.championBadgeId());
				String status = completed
						? "completada"
						: defeatedTrainers.size() + "/" + league.trainerIds().size();

				player.sendMessage(
						Text.literal("- " + league.displayName() + ": " + status),
						false
				);
			}

			return 1;
		} catch (Exception e) {
			context.getSource().sendError(Text.literal("Error: " + e.getMessage()));
			return 0;
		}
	}

	private int resetLeagueProgress(CommandContext<ServerCommandSource> context) {
		try {
			ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
			LeagueProgressStorage storage = LeagueProgressStorage.get(player.getServerWorld());

			for (LeagueProgressManager.LeagueDefinition league : LeagueProgressManager.getLeagues()) {
				storage.resetLeague(player.getUuid(), league.id());
			}

			player.sendMessage(
					Text.literal("Tu progreso temporal de ligas fue reiniciado."),
					false
			);

			return 1;
		} catch (Exception e) {
			context.getSource().sendError(Text.literal("Error: " + e.getMessage()));
			return 0;
		}
	}

	private int recordLeagueLoss(CommandContext<ServerCommandSource> context) {
		String trainerId = StringArgumentType.getString(context, "trainerId");

		try {
			ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
			RCTIntegration.onPlayerDefeated(player, trainerId);
			return 1;
		} catch (Exception e) {
			context.getSource().sendError(Text.literal("Error: " + e.getMessage()));
			return 0;
		}
	}

	private int placeFightingGym(CommandContext<ServerCommandSource> context, boolean force) {
		try {
			ServerCommandSource source = context.getSource();
			GymStructureManager.PlacementResult result = GymStructureManager.placeFightingGym(
					source,
					BlockPosArgumentType.getLoadedBlockPos(context, "pos"),
					force
			);

			if (!result.success()) {
				source.sendError(Text.literal(result.message()));
				return 0;
			}

			source.sendFeedback(() -> Text.literal(result.message()), true);
			return 1;
		} catch (Exception e) {
			context.getSource().sendError(Text.literal("Error: " + e.getMessage()));
			return 0;
		}
	}

	private int placeWaterGym(CommandContext<ServerCommandSource> context, boolean force) {
		try {
			ServerCommandSource source = context.getSource();
			GymStructureManager.PlacementResult result = GymStructureManager.placeWaterGym(
					source,
					BlockPosArgumentType.getLoadedBlockPos(context, "pos"),
					force
			);

			if (!result.success()) {
				source.sendError(Text.literal(result.message()));
				return 0;
			}

			source.sendFeedback(() -> Text.literal(result.message()), true);
			return 1;
		} catch (Exception e) {
			context.getSource().sendError(Text.literal("Error: " + e.getMessage()));
			return 0;
		}
	}

	private int placeFightingGymCentered(CommandContext<ServerCommandSource> context, boolean force) {
		try {
			ServerCommandSource source = context.getSource();
			GymStructureManager.PlacementResult result = GymStructureManager.placeFightingGymCentered(
					source,
					BlockPosArgumentType.getLoadedBlockPos(context, "pos"),
					force
			);

			if (!result.success()) {
				source.sendError(Text.literal(result.message()));
				return 0;
			}

			source.sendFeedback(() -> Text.literal(result.message()), true);
			return 1;
		} catch (Exception e) {
			context.getSource().sendError(Text.literal("Error: " + e.getMessage()));
			return 0;
		}
	}

	private int placeWaterGymCentered(CommandContext<ServerCommandSource> context, boolean force) {
		try {
			ServerCommandSource source = context.getSource();
			GymStructureManager.PlacementResult result = GymStructureManager.placeWaterGymCentered(
					source,
					BlockPosArgumentType.getLoadedBlockPos(context, "pos"),
					force
			);

			if (!result.success()) {
				source.sendError(Text.literal(result.message()));
				return 0;
			}

			source.sendFeedback(() -> Text.literal(result.message()), true);
			return 1;
		} catch (Exception e) {
			context.getSource().sendError(Text.literal("Error: " + e.getMessage()));
			return 0;
		}
	}

	private int placeFlyingGym(CommandContext<ServerCommandSource> context, boolean force) {
		try {
			ServerCommandSource source = context.getSource();
			GymStructureManager.PlacementResult result = GymStructureManager.placeFlyingGym(
					source,
					BlockPosArgumentType.getLoadedBlockPos(context, "pos"),
					force
			);

			if (!result.success()) {
				source.sendError(Text.literal(result.message()));
				return 0;
			}

			source.sendFeedback(() -> Text.literal(result.message()), true);
			return 1;
		} catch (Exception e) {
			context.getSource().sendError(Text.literal("Error: " + e.getMessage()));
			return 0;
		}
	}

	private int placeFlyingGymCentered(CommandContext<ServerCommandSource> context, boolean force) {
		try {
			ServerCommandSource source = context.getSource();
			GymStructureManager.PlacementResult result = GymStructureManager.placeFlyingGymCentered(
					source,
					BlockPosArgumentType.getLoadedBlockPos(context, "pos"),
					force
			);

			if (!result.success()) {
				source.sendError(Text.literal(result.message()));
				return 0;
			}

			source.sendFeedback(() -> Text.literal(result.message()), true);
			return 1;
		} catch (Exception e) {
			context.getSource().sendError(Text.literal("Error: " + e.getMessage()));
			return 0;
		}
	}

	private int placeNormalGymCentered(CommandContext<ServerCommandSource> context, boolean force) {
		try {
			ServerCommandSource source = context.getSource();
			GymStructureManager.PlacementResult result = GymStructureManager.placeNormalGymCentered(
					source,
					BlockPosArgumentType.getLoadedBlockPos(context, "pos"),
					force
			);

			if (!result.success()) {
				source.sendError(Text.literal(result.message()));
				return 0;
			}

			source.sendFeedback(() -> Text.literal(result.message()), true);
			return 1;
		} catch (Exception e) {
			context.getSource().sendError(Text.literal("Error: " + e.getMessage()));
			return 0;
		}
	}

	private int placeNormalGym(CommandContext<ServerCommandSource> context, boolean force) {
		try {
			ServerCommandSource source = context.getSource();
			GymStructureManager.PlacementResult result = GymStructureManager.placeNormalGym(
					source,
					BlockPosArgumentType.getLoadedBlockPos(context, "pos"),
					force
			);

			if (!result.success()) {
				source.sendError(Text.literal(result.message()));
				return 0;
			}

			source.sendFeedback(() -> Text.literal(result.message()), true);
			return 1;
		} catch (Exception e) {
			context.getSource().sendError(Text.literal("Error: " + e.getMessage()));
			return 0;
		}
	}

	private int placeDistortionLeagueCentered(CommandContext<ServerCommandSource> context, boolean force) {
		try {
			ServerCommandSource source = context.getSource();
			GymStructureManager.PlacementResult result = GymStructureManager.placeDistortionLeagueCentered(
					source,
					BlockPosArgumentType.getLoadedBlockPos(context, "pos"),
					force
			);

			if (!result.success()) {
				source.sendError(Text.literal(result.message()));
				return 0;
			}

			source.sendFeedback(() -> Text.literal(result.message()), true);
			return 1;
		} catch (Exception e) {
			context.getSource().sendError(Text.literal("Error: " + e.getMessage()));
			return 0;
		}
	}

	private int placeNetherLeagueCentered(CommandContext<ServerCommandSource> context, boolean force) {
		try {
			ServerCommandSource source = context.getSource();
			GymStructureManager.PlacementResult result = GymStructureManager.placeNetherLeagueCentered(
					source,
					BlockPosArgumentType.getLoadedBlockPos(context, "pos"),
					force
			);

			if (!result.success()) {
				source.sendError(Text.literal(result.message()));
				return 0;
			}

			source.sendFeedback(() -> Text.literal(result.message()), true);
			return 1;
		} catch (Exception e) {
			context.getSource().sendError(Text.literal("Error: " + e.getMessage()));
			return 0;
		}
	}

	private int placeEndLeagueCentered(CommandContext<ServerCommandSource> context, boolean force) {
		try {
			ServerCommandSource source = context.getSource();
			GymStructureManager.PlacementResult result = GymStructureManager.placeEndLeagueCentered(
					source,
					BlockPosArgumentType.getLoadedBlockPos(context, "pos"),
					force
			);

			if (!result.success()) {
				source.sendError(Text.literal(result.message()));
				return 0;
			}

			source.sendFeedback(() -> Text.literal(result.message()), true);
			return 1;
		} catch (Exception e) {
			context.getSource().sendError(Text.literal("Error: " + e.getMessage()));
			return 0;
		}
	}

	private int placeCasinoCentered(CommandContext<ServerCommandSource> context, boolean force) {
		try {
			ServerCommandSource source = context.getSource();
			GymStructureManager.PlacementResult result = GymStructureManager.placeCasinoCentered(
					source,
					BlockPosArgumentType.getLoadedBlockPos(context, "pos"),
					force
			);

			if (!result.success()) {
				source.sendError(Text.literal(result.message()));
				return 0;
			}

			source.sendFeedback(() -> Text.literal(result.message()), true);
			return 1;
		} catch (Exception e) {
			context.getSource().sendError(Text.literal("Error: " + e.getMessage()));
			return 0;
		}
	}

	private int placeBattleArenaCentered(CommandContext<ServerCommandSource> context, boolean force) {
		try {
			ServerCommandSource source = context.getSource();
			GymStructureManager.PlacementResult result = GymStructureManager.placeBattleArenaCentered(
					source,
					BlockPosArgumentType.getLoadedBlockPos(context, "pos"),
					force
			);

			if (!result.success()) {
				source.sendError(Text.literal(result.message()));
				return 0;
			}

			source.sendFeedback(() -> Text.literal(result.message()), true);
			return 1;
		} catch (Exception e) {
			context.getSource().sendError(Text.literal("Error: " + e.getMessage()));
			return 0;
		}
	}

	private int generateFightingGym(CommandContext<ServerCommandSource> context, boolean force) {
		try {
			ServerCommandSource source = context.getSource();
			GymStructureManager.PlacementResult result = GymStructureManager.generateFightingGym(source, force);

			if (!result.success()) {
				source.sendError(Text.literal(result.message()));
				return 0;
			}

			source.sendFeedback(() -> Text.literal(result.message()), true);
			return 1;
		} catch (Exception e) {
			context.getSource().sendError(Text.literal("Error: " + e.getMessage()));
			return 0;
		}
	}

	private int showGymStatus(CommandContext<ServerCommandSource> context) {
		try {
			GymStructureManager.PlacementStatus status = GymStructureManager.getFightingGymStatus(context.getSource().getWorld());

			if (status.generated()) {
				context.getSource().sendFeedback(
						() -> Text.literal("Gimnasio de lucha colocado en "
								+ status.pos().getX() + " " + status.pos().getY() + " " + status.pos().getZ() + "."),
						false
				);
			} else {
				context.getSource().sendFeedback(
						() -> Text.literal("Gimnasio de lucha aun no colocado."),
						false
				);
			}

			return 1;
		} catch (Exception e) {
			context.getSource().sendError(Text.literal("Error: " + e.getMessage()));
			return 0;
		}
	}

	private int resetFightingGymFlag(CommandContext<ServerCommandSource> context) {
		try {
			boolean changed = GymStructureManager.resetFightingGymFlag(context.getSource().getWorld());

			if (changed) {
				context.getSource().sendFeedback(
						() -> Text.literal("Marca del gimnasio de lucha reiniciada. Los bloques colocados no fueron eliminados."),
						true
				);
			} else {
				context.getSource().sendFeedback(
						() -> Text.literal("El gimnasio de lucha no tenia marca guardada."),
						false
				);
			}

			return 1;
		} catch (Exception e) {
			context.getSource().sendError(Text.literal("Error: " + e.getMessage()));
			return 0;
		}
	}

	private int respawnFightingLeader(CommandContext<ServerCommandSource> context) {
		try {
			GymStructureManager.PlacementResult result = GymStructureManager.respawnFightingLeader(context.getSource());

			if (!result.success()) {
				context.getSource().sendError(Text.literal(result.message()));
				return 0;
			}

			context.getSource().sendFeedback(() -> Text.literal(result.message()), true);
			return 1;
		} catch (Exception e) {
			context.getSource().sendError(Text.literal("Error: " + e.getMessage()));
			return 0;
		}
	}

	private int respawnNormalLeader(CommandContext<ServerCommandSource> context) {
		try {
			GymStructureManager.PlacementResult result = GymStructureManager.respawnNormalLeader(context.getSource());

			if (!result.success()) {
				context.getSource().sendError(Text.literal(result.message()));
				return 0;
			}

			context.getSource().sendFeedback(() -> Text.literal(result.message()), true);
			return 1;
		} catch (Exception e) {
			context.getSource().sendError(Text.literal("Error: " + e.getMessage()));
			return 0;
		}
	}
}

package micheal65536.fountain;

import com.github.steveice10.mc.protocol.codec.MinecraftCodecHelper;
import com.github.steveice10.mc.protocol.codec.MinecraftPacket;
import com.github.steveice10.mc.protocol.data.game.ClientCommand;
import com.github.steveice10.mc.protocol.data.game.PlayerListEntry;
import com.github.steveice10.mc.protocol.data.game.PlayerListEntryAction;
import com.github.steveice10.mc.protocol.data.game.entity.EntityEvent;
import com.github.steveice10.mc.protocol.data.game.entity.attribute.Attribute;
import com.github.steveice10.mc.protocol.data.game.entity.metadata.EntityMetadata;
import com.github.steveice10.mc.protocol.data.game.entity.metadata.Equipment;
import com.github.steveice10.mc.protocol.data.game.entity.metadata.ItemStack;
import com.github.steveice10.mc.protocol.data.game.entity.object.Direction;
import com.github.steveice10.mc.protocol.data.game.entity.type.EntityType;
import com.github.steveice10.mc.protocol.data.game.entity.player.Animation;
import com.github.steveice10.mc.protocol.data.game.entity.player.BlockBreakStage;
import com.github.steveice10.mc.protocol.data.game.entity.player.GameMode;
import com.github.steveice10.mc.protocol.data.game.entity.player.Hand;
import com.github.steveice10.mc.protocol.data.game.entity.player.HandPreference;
import com.github.steveice10.mc.protocol.data.game.entity.player.PlayerAction;
import com.github.steveice10.mc.protocol.data.game.level.block.BlockChangeEntry;
import com.github.steveice10.mc.protocol.data.game.level.event.LevelEvent;
import com.github.steveice10.mc.protocol.data.game.level.event.LevelEventData;
import com.github.steveice10.mc.protocol.data.game.level.event.LevelEventType;
import com.github.steveice10.mc.protocol.data.game.level.particle.Particle;
import com.github.steveice10.mc.protocol.data.game.level.sound.Sound;
import com.github.steveice10.mc.protocol.data.game.setting.ChatVisibility;
import com.github.steveice10.mc.protocol.data.game.setting.Difficulty;
import com.github.steveice10.mc.protocol.data.game.setting.SkinPart;
import com.github.steveice10.mc.protocol.packet.common.serverbound.ServerboundClientInformationPacket;
import com.github.steveice10.mc.protocol.packet.common.serverbound.ServerboundCustomPayloadPacket;
import com.github.steveice10.mc.protocol.packet.ingame.clientbound.ClientboundLoginPacket;
import com.github.steveice10.mc.protocol.packet.ingame.clientbound.ClientboundRespawnPacket;
import com.github.steveice10.mc.protocol.packet.ingame.clientbound.entity.ClientboundDamageEventPacket;
import com.github.steveice10.mc.protocol.packet.ingame.clientbound.entity.ClientboundTakeItemEntityPacket;
import com.github.steveice10.mc.protocol.packet.ingame.clientbound.inventory.ClientboundContainerSetContentPacket;
import com.github.steveice10.mc.protocol.packet.ingame.clientbound.inventory.ClientboundContainerSetSlotPacket;
import com.github.steveice10.mc.protocol.packet.ingame.clientbound.level.ClientboundBlockEntityDataPacket;
import com.github.steveice10.mc.protocol.packet.ingame.clientbound.level.ClientboundBlockEventPacket;
import com.github.steveice10.mc.protocol.packet.ingame.clientbound.level.ClientboundLevelChunkWithLightPacket;
import com.github.steveice10.mc.protocol.packet.ingame.serverbound.ServerboundClientCommandPacket;
import com.github.steveice10.mc.protocol.packet.ingame.serverbound.player.ServerboundPlayerActionPacket;
import com.github.steveice10.mc.protocol.packet.ingame.serverbound.player.ServerboundSetCarriedItemPacket;
import com.github.steveice10.mc.protocol.packet.ingame.serverbound.player.ServerboundSwingPacket;
import com.github.steveice10.mc.protocol.packet.ingame.serverbound.player.ServerboundUseItemOnPacket;
import com.github.steveice10.mc.protocol.packet.ingame.serverbound.player.ServerboundUseItemPacket;
import com.github.steveice10.opennbt.tag.builtin.CompoundTag;
import com.github.steveice10.opennbt.tag.builtin.IntTag;
import com.github.steveice10.opennbt.tag.builtin.ListTag;
import com.github.steveice10.opennbt.tag.builtin.StringTag;
import com.github.steveice10.opennbt.tag.builtin.Tag;
import com.github.steveice10.packetlib.tcp.TcpClientSession;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import org.apache.logging.log4j.LogManager;
import org.cloudburstmc.math.vector.Vector2f;
import org.cloudburstmc.math.vector.Vector3d;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.math.vector.Vector3i;
import org.cloudburstmc.math.vector.Vector4f;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.nbt.NbtType;
import org.cloudburstmc.protocol.bedrock.BedrockSession;
import org.cloudburstmc.protocol.bedrock.data.GamePublishSetting;
import org.cloudburstmc.protocol.bedrock.data.GameRuleData;
import org.cloudburstmc.protocol.bedrock.data.GameType;
import org.cloudburstmc.protocol.bedrock.data.GenoaDisconnectItem1;
import org.cloudburstmc.protocol.bedrock.data.GenoaDisconnectItem3;
import org.cloudburstmc.protocol.bedrock.data.GenoaItemAwardedNotification;
import org.cloudburstmc.protocol.bedrock.data.PlayerPermission;
import org.cloudburstmc.protocol.bedrock.data.inventory.ItemData;
import org.cloudburstmc.protocol.bedrock.data.inventory.transaction.InventoryTransactionType;
import org.cloudburstmc.protocol.bedrock.packet.AnimatePacket;
import org.cloudburstmc.protocol.bedrock.packet.AvailableEntityIdentifiersPacket;
import org.cloudburstmc.protocol.bedrock.packet.BedrockPacket;
import org.cloudburstmc.protocol.bedrock.packet.ChunkRadiusUpdatedPacket;
import org.cloudburstmc.protocol.bedrock.packet.GameRulesChangedPacket;
import org.cloudburstmc.protocol.bedrock.packet.GenoaBlockDestroyPacket;
import org.cloudburstmc.protocol.bedrock.packet.GenoaItemAwardedNotificationPacket;
import org.cloudburstmc.protocol.bedrock.packet.GenoaUpdateBlockPacket;
import org.cloudburstmc.protocol.bedrock.packet.GenoaDisconnectIdPacket;
import org.cloudburstmc.protocol.bedrock.packet.GenoaDisconnectStartPacket;
import org.cloudburstmc.protocol.bedrock.packet.GenoaEventFlatbufferPacket;
import org.cloudburstmc.protocol.bedrock.packet.GenoaGameplaySettingsPacket;
import org.cloudburstmc.protocol.bedrock.packet.GenoaInventoryDataPacket;
import org.cloudburstmc.protocol.bedrock.packet.GenoaItemParticlePacket;
import org.cloudburstmc.protocol.bedrock.packet.GenoaPlayerHurtPacket;
import org.cloudburstmc.protocol.bedrock.packet.InventoryTransactionPacket;
import org.cloudburstmc.protocol.bedrock.packet.LevelChunkPacket;
import org.cloudburstmc.protocol.bedrock.packet.MobEquipmentPacket;
import org.cloudburstmc.protocol.bedrock.packet.NetworkChunkPublisherUpdatePacket;
import org.cloudburstmc.protocol.bedrock.packet.PlayStatusPacket;
import org.cloudburstmc.protocol.bedrock.packet.SetDifficultyPacket;
import org.cloudburstmc.protocol.bedrock.packet.SetPlayerGameTypePacket;
import org.cloudburstmc.protocol.bedrock.packet.SetTimePacket;
import org.cloudburstmc.protocol.bedrock.packet.SpawnExperienceOrbPacket;
import org.cloudburstmc.protocol.bedrock.packet.StartGamePacket;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import micheal65536.fountain.connector.PlayerConnectorPluginWrapper;
import micheal65536.fountain.connector.plugin.ConnectorPlugin;
import micheal65536.fountain.connector.plugin.DisconnectResponse;
import micheal65536.fountain.connector.plugin.ResourceLocation;
import micheal65536.fountain.registry.BedrockBlocks;
import micheal65536.fountain.registry.BlockCatalog;
import micheal65536.fountain.registry.BlockBreakingHealth;
import micheal65536.fountain.registry.EarthEntitiesRegistry;
import micheal65536.fountain.registry.EarthItemCatalog;
import micheal65536.fountain.registry.JavaItems;
import micheal65536.fountain.utils.AdventureChestLoot;
import micheal65536.fountain.utils.AdventureChestLootSubscription;
import micheal65536.fountain.utils.AdventureExperienceUpdate;
import micheal65536.fountain.utils.ChunkManager;
import micheal65536.fountain.utils.EffectManager;
import micheal65536.fountain.utils.EntityManager;
import micheal65536.fountain.utils.EntityTranslator;
import micheal65536.fountain.utils.FabricRegistryManager;
import micheal65536.fountain.utils.GenoaEvents;
import micheal65536.fountain.utils.InventoryManager;
import micheal65536.fountain.utils.ItemTranslator;
import micheal65536.fountain.utils.LoginUtils;
import micheal65536.fountain.utils.entities.ItemJavaEntityInstance;
import micheal65536.fountain.utils.entities.LivingJavaEntityInstance;
import micheal65536.fountain.utils.entities.LocalPlayerJavaEntityInstance;
import micheal65536.fountain.utils.entities.MinecartJavaEntityInstance;
import micheal65536.fountain.utils.entities.RemotePlayerJavaEntityInstance;

import java.io.Closeable;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Consumer;
import java.util.stream.Collectors;

public final class PlayerSession
{
	private static final int MAX_NONEMPTY_CHUNK_RADIUS = 2;
	private static final int HARDCODED_CHUNK_RADIUS = 20;
	private static final Vector3i HARDCODED_CHUNK_CENTER = Vector3i.from(0, 128, 0);

	private static final int JAVA_MAIN_INVENTORY_OFFSET = 9;
	private static final int JAVA_HOTBAR_OFFSET = JAVA_MAIN_INVENTORY_OFFSET + 27;

	private final FabricRegistryManager fabricRegistryManager;
	private final InventoryManager inventoryManager;
	private final ChunkManager chunkManager;
	private final EntityManager entityManager;
	private final EffectManager effectManager;

	private final Thread tickThread;

	private final BedrockSession bedrock;
	private boolean bedrockDoDaylightCycle = true;
	private int bedrockSelectedHotbarSlot = 0;

	private final TcpClientSession java;
	private final HashMap<Integer, String> javaBiomes = new HashMap<>();
	private final HashMap<Integer, String> javaDamageTypes = new HashMap<>();
	private LocalPlayerJavaEntityInstance javaPlayerEntityInstance;
	private final HashMap<UUID, String> remotePlayerNames = new HashMap<>();
	private final HashMap<Integer, UUID> remotePlayerEntityIds = new HashMap<>();
	private volatile Set<String> visibleRemotePlayers = Set.of();
	private volatile String javaWorldName;

	private final PlayerConnectorPluginWrapper playerConnectorPluginWrapper;
	private final Consumer<PlayerSession> disconnectCallback;
	private boolean disconnected = false;
	private boolean disconnecting = false;
	private boolean disconnectIdSent = false;
	private int adventureChestRarity = 6;
	private int adventureExperience;
	private String adventureInstanceId;
	private volatile Vector3i lastBrokenBlock;
	private boolean adventureChestDestroySent;
	private volatile String usedItemUuid;
	private Map<String, Integer> adventureChestLoot;
	private Closeable adventureChestLootSubscription;
	private final Set<Vector3i> damagedBlocks = ConcurrentHashMap.newKeySet();

	// V2 instance/dimension routing
	private String instanceId;
	private int assignedDimensionId = 0;
	private ResourceLocation dimensionKey;

	final ReentrantLock mutex = new ReentrantLock(true);

	public PlayerSession(@NotNull BedrockSession bedrockSession, @NotNull TcpClientSession javaSession, @NotNull PlayerConnectorPluginWrapper playerConnectorPluginWrapper, @NotNull Consumer<PlayerSession> disconnectCallback)
	{
		this.bedrock = bedrockSession;
		this.java = javaSession;
		this.playerConnectorPluginWrapper = playerConnectorPluginWrapper;
		this.disconnectCallback = disconnectCallback;

		this.fabricRegistryManager = new FabricRegistryManager(this, (MinecraftCodecHelper) this.java.getCodecHelper());
		this.inventoryManager = new InventoryManager(this, this.fabricRegistryManager, (MinecraftCodecHelper) this.java.getCodecHelper(), this.playerConnectorPluginWrapper);
		this.chunkManager = new ChunkManager(MAX_NONEMPTY_CHUNK_RADIUS, this, this.fabricRegistryManager);
		this.entityManager = new EntityManager(this);
		this.effectManager = new EffectManager(this);

		this.tickThread = new Thread(() ->
		{
			final long tickInterval = 50;
			long nextTickTime = System.nanoTime() / 1000000l + tickInterval;
			while (!Thread.interrupted())
			{
				long sleepTime = nextTickTime - System.nanoTime() / 1000000l;
				if (sleepTime > 0)
				{
					try
					{
						Thread.sleep(sleepTime);
					}
					catch (InterruptedException exception)
					{
						break;
					}
				}

				this.tick();

				nextTickTime += tickInterval;
			}
		});
		this.tickThread.start();
	}

	/**
	 * V2 API: Assigns the player to a specific instance/dimension.
	 * Must be called before the Java login flow completes (before StartGamePacket is sent).
	 *
	 * @param dimensionKey the {@link ResourceLocation} of the dimension (e.g., {@code fountain:instance_abc123})
	 * @param dimensionId  the numeric dimension ID used in the Java protocol
	 */
	public void setAssignedDimension(@NotNull ResourceLocation dimensionKey, int dimensionId)
	{
		this.dimensionKey = dimensionKey;
		this.assignedDimensionId = dimensionId;
		this.instanceId = dimensionKey.path;
		LogManager.getLogger().info("PlayerSession assigned to dimension {} (id={})", dimensionKey, dimensionId);
	}

	/**
	 * V2 API: Returns the instance ID this player is assigned to, or null if unassigned.
	 */
	@Nullable
	public String getInstanceId()
	{
		return this.instanceId;
	}

	/**
	 * V2 API: Returns the numeric dimension ID this player is assigned to.
	 */
	public int getAssignedDimensionId()
	{
		return this.assignedDimensionId;
	}

	@Nullable
	public String getJavaWorldName()
	{
		return this.javaWorldName;
	}

	public boolean isDisconnecting()
	{
		return this.disconnecting || this.disconnected;
	}

	public void disconnect(boolean fromServer)
	{
		if (this.disconnected)
		{
			return;
		}
		this.disconnected = true;

		this.tickThread.interrupt();
		while (this.tickThread.isAlive())
		{
			try
			{
				this.tickThread.join();
			}
			catch (InterruptedException exception)
			{
				// empty
			}
		}

		boolean hasDied = this.javaPlayerEntityInstance != null && this.javaPlayerEntityInstance.getHealth() <= 0.0f;

		DisconnectResponse disconnectResponse;
		try
		{
			disconnectResponse = this.playerConnectorPluginWrapper.onPlayerDisconnected(this.javaPlayerEntityInstance != null ? this.javaPlayerEntityInstance.getHealth() : 0.0f);
		}
		catch (ConnectorPlugin.ConnectorPluginException exception)
		{
			LogManager.getLogger().error("Connector plugin threw exception when handling player disconnect", exception);
			disconnectResponse = null;
		}

		if (this.bedrock.isConnected())
		{
			if (!this.disconnecting)
			{
				this.sendDisconnectStart((byte) (fromServer ? 0 : 3));
			}
			if (!this.disconnectIdSent)
			{
				this.sendDisconnectId(hasDied);
			}
		}

		if (this.adventureChestLootSubscription != null)
		{
			try
			{
				this.adventureChestLootSubscription.close();
			}
			catch (IOException exception)
			{
				// empty
			}
		}

		this.java.disconnect("");

		this.disconnectCallback.accept(this);
	}

	public void onDisconnectRequest()
	{
		LogManager.getLogger().info("Client disconnect request");

		this.beginDisconnect((byte) 3, false);
	}

	private void beginDisconnect(byte reason, boolean hasDied)
	{
		if (this.disconnecting || this.disconnected)
		{
			return;
		}
		this.disconnecting = true;

		if (!this.bedrock.isConnected())
		{
			return;
		}

		this.sendDisconnectStart(reason);

		try
		{
			this.bedrock.getPeer().getChannel().eventLoop().schedule(() ->
			{
				try
				{
					this.mutex.lock();
					if (this.disconnected || !this.bedrock.isConnected())
					{
						return;
					}

					this.sendDisconnectId(hasDied);

					this.bedrock.getPeer().getChannel().eventLoop().schedule(() ->
					{
						try
						{
							this.mutex.lock();
							if (!this.disconnected)
							{
								LogManager.getLogger().warn("Client did not disconnect within timeout after GenoaDisconnectIdPacket, forcing disconnect");
								this.disconnect(false);
							}
						}
						finally
						{
							this.mutex.unlock();
						}
					}, 10, TimeUnit.SECONDS);
				}
				finally
				{
					this.mutex.unlock();
				}
			}, 5, TimeUnit.SECONDS);
		}
		catch (Exception exception)
		{
			LogManager.getLogger().warn("Failed to schedule disconnect packet", exception);
			this.disconnect(false);
		}
	}

	private void sendDisconnectStart(byte reason)
	{
		GenoaDisconnectStartPacket genoaDisconnectStartPacket = new GenoaDisconnectStartPacket();
		genoaDisconnectStartPacket.setByte1(reason);
		this.sendBedrockPacketImmediately(genoaDisconnectStartPacket);
	}

	private void sendDisconnectId(boolean hasDied)
	{
		GenoaDisconnectIdPacket genoaDisconnectIdPacket = new GenoaDisconnectIdPacket();
		if (this.javaPlayerEntityInstance != null && this.javaPlayerEntityInstance.bedrockEntityInstance != null)
		{
			genoaDisconnectIdPacket.setPlayerRuntimeId(this.javaPlayerEntityInstance.bedrockEntityInstance.getInstanceId());
		}
		this.inventoryManager.getCollectedItems().forEach((uuid, count) -> genoaDisconnectIdPacket.getKilledMobs().add(new GenoaDisconnectItem1(2, count, UUID.fromString(uuid))));
		int adventureXp;
		synchronized (this)
		{
			adventureXp = this.adventureExperience;
			if (adventureXp >= 1)
			{
				genoaDisconnectIdPacket.getKilledMobs().add(new GenoaDisconnectItem1(1, adventureXp, new UUID(0L, 0L)));
			}
			if (this.adventureChestLoot != null)
			{
				this.adventureChestLoot.forEach((uuid, count) -> genoaDisconnectIdPacket.getDisconnectItems3().add(new GenoaDisconnectItem3(UUID.fromString(uuid), count)));
			}
		}
		genoaDisconnectIdPacket.setSInt1(this.adventureChestRarity);
		genoaDisconnectIdPacket.setHasDied(hasDied);
		LogManager.getLogger().info("End screen: collected {}, xp {}, chest rarity {} with {}, died {}", this.inventoryManager.getCollectedItems().size(), adventureXp, this.adventureChestRarity, genoaDisconnectIdPacket.getDisconnectItems3(), hasDied);
		this.sendBedrockPacketImmediately(genoaDisconnectIdPacket);
		this.disconnectIdSent = true;
	}

	private void tick()
	{
		if (this.disconnecting || this.disconnected)
		{
			return;
		}
		this.chunkManager.tick();
	}

	public void onJavaLogin(@NotNull ClientboundLoginPacket clientboundLoginPacket)
	{
		int javaPlayerEntityId = clientboundLoginPacket.getEntityId();
		this.javaPlayerEntityInstance = this.entityManager.registerLocalPlayerEntity(javaPlayerEntityId, this::handlePlayerDead);
		this.setJavaWorldName(clientboundLoginPacket.getCommonPlayerSpawnInfo().getWorldName());

		PlayStatusPacket playStatusPacket = new PlayStatusPacket();
		playStatusPacket.setStatus(PlayStatusPacket.Status.LOGIN_SUCCESS);
		this.sendBedrockPacket(playStatusPacket);

		StartGamePacket startGamePacket = new StartGamePacket();
		//startGamePacket.getGamerules().add(new GameRuleData<>("dodaylightcycle", false));
		startGamePacket.setUniqueEntityId(this.javaPlayerEntityInstance.bedrockEntityInstance.getInstanceId());
		startGamePacket.setRuntimeEntityId(this.javaPlayerEntityInstance.bedrockEntityInstance.getInstanceId());
		startGamePacket.setPlayerGameType(GameType.valueOf(clientboundLoginPacket.getCommonPlayerSpawnInfo().getGameMode().name()));
		startGamePacket.setPlayerPosition(Vector3f.from(0.0f, 69.0f, 0.0f));
		startGamePacket.setRotation(Vector2f.from(1.0f, 1.0f));
		startGamePacket.setSeed(0);
		startGamePacket.setDimensionId(this.assignedDimensionId);
		startGamePacket.setGeneratorId(1);
		startGamePacket.setLevelGameType(GameType.valueOf(clientboundLoginPacket.getCommonPlayerSpawnInfo().getGameMode().name()));
		startGamePacket.setDifficulty(1);
		startGamePacket.setDefaultSpawn(Vector3i.ZERO);
		startGamePacket.setAchievementsDisabled(true);
		//startGamePacket.setDayCycleStopTime(6000);    // TODO: set according to buildplate day/night mode
		startGamePacket.setDayCycleStopTime(0);
		startGamePacket.setEduEditionOffers(0);
		startGamePacket.setEduFeaturesEnabled(false);
		startGamePacket.setRainLevel(0.0f);
		startGamePacket.setLightningLevel(0.0f);
		startGamePacket.setPlatformLockedContentConfirmed(false);
		startGamePacket.setMultiplayerGame(true);
		startGamePacket.setBroadcastingToLan(true);
		startGamePacket.setXblBroadcastMode(GamePublishSetting.PUBLIC);
		startGamePacket.setPlatformBroadcastMode(GamePublishSetting.PUBLIC);
		startGamePacket.setCommandsEnabled(true);
		startGamePacket.setTexturePacksRequired(false);
		startGamePacket.setBonusChestEnabled(false);
		startGamePacket.setStartingWithMap(false);
		startGamePacket.setTrustingPlayers(true);
		startGamePacket.setDefaultPlayerPermission(PlayerPermission.MEMBER);
		startGamePacket.setServerChunkTickRange(clientboundLoginPacket.getSimulationDistance());
		startGamePacket.setBehaviorPackLocked(false);
		startGamePacket.setResourcePackLocked(false);
		startGamePacket.setFromWorldTemplate(false);
		startGamePacket.setUsingMsaGamertagsOnly(false);
		startGamePacket.setFromWorldTemplate(false);
		startGamePacket.setWorldTemplateOptionLocked(false);
		startGamePacket.setLevelId("");
		startGamePacket.setLevelName("");
		startGamePacket.setPremiumWorldTemplateId("");
		startGamePacket.setTrial(false);
		startGamePacket.setCurrentTick(0); // TODO
		startGamePacket.setEnchantmentSeed(0);
		startGamePacket.setMultiplayerCorrelationId("");
		this.sendBedrockPacket(startGamePacket);
		LogManager.getLogger().info("StartGamePacket sent for player {} (dimension {}, pos {}, {}, {})", this.playerConnectorPluginWrapper.getPlayerId(), this.assignedDimensionId, startGamePacket.getPlayerPosition().getX(), startGamePacket.getPlayerPosition().getY(), startGamePacket.getPlayerPosition().getZ());

		GenoaGameplaySettingsPacket genoaGameplaySettingsPacket = new GenoaGameplaySettingsPacket();
		genoaGameplaySettingsPacket.setMultiplePlayersOnline(false);
		genoaGameplaySettingsPacket.setOwnerRuntimeId(this.javaPlayerEntityInstance.bedrockEntityInstance.getInstanceId());
		this.sendBedrockPacket(genoaGameplaySettingsPacket);

		AvailableEntityIdentifiersPacket availableEntityIdentifiersPacket = new AvailableEntityIdentifiersPacket();
		availableEntityIdentifiersPacket.setIdentifiers(NbtMap.builder().putList("idlist", NbtType.COMPOUND, Arrays.stream(EarthEntitiesRegistry.getEntities()).map(entityInfo -> NbtMap.builder()
				.putInt("rid", entityInfo.rid)
				.putString("id", entityInfo.id)
				.putString("bid", entityInfo.bid)
				.putBoolean("summonable", entityInfo.summonable)
				.putBoolean("hasspawnegg", entityInfo.hasSpawnEgg)
				.putBoolean("experimental", false)
				.build()
		).toList()).build());
		this.sendBedrockPacket(availableEntityIdentifiersPacket);

		playStatusPacket = new PlayStatusPacket();
		playStatusPacket.setStatus(PlayStatusPacket.Status.PLAYER_SPAWN);
		this.sendBedrockPacket(playStatusPacket);

		ChunkRadiusUpdatedPacket chunkRadiusUpdatedPacket = new ChunkRadiusUpdatedPacket();
		chunkRadiusUpdatedPacket.setRadius(HARDCODED_CHUNK_RADIUS);
		this.sendBedrockPacket(chunkRadiusUpdatedPacket);

		NetworkChunkPublisherUpdatePacket networkChunkPublisherUpdatePacket = new NetworkChunkPublisherUpdatePacket();
		networkChunkPublisherUpdatePacket.setPosition(HARDCODED_CHUNK_CENTER);
		networkChunkPublisherUpdatePacket.setRadius(HARDCODED_CHUNK_RADIUS * 16);
		this.sendBedrockPacket(networkChunkPublisherUpdatePacket);

		LogManager.getLogger().info("Prefilling {} empty chunks for player {} (chunk radius {})", 4 * HARDCODED_CHUNK_RADIUS * HARDCODED_CHUNK_RADIUS, this.playerConnectorPluginWrapper.getPlayerId(), HARDCODED_CHUNK_RADIUS);
		for (int chunkX = -HARDCODED_CHUNK_RADIUS; chunkX < HARDCODED_CHUNK_RADIUS; chunkX++)
		{
			for (int chunkZ = -HARDCODED_CHUNK_RADIUS; chunkZ < HARDCODED_CHUNK_RADIUS; chunkZ++)
			{
				LevelChunkPacket levelChunkPacket = new LevelChunkPacket();
				levelChunkPacket.setChunkX(chunkX);
				levelChunkPacket.setChunkZ(chunkZ);
				levelChunkPacket.setData(Unpooled.wrappedBuffer(new byte[0]));
				this.sendBedrockPacket(levelChunkPacket);
			}
		}

		ServerboundClientInformationPacket serverboundClientInformationPacket = new ServerboundClientInformationPacket("en_GB", HARDCODED_CHUNK_RADIUS, ChatVisibility.FULL, true, Arrays.asList(SkinPart.values()), HandPreference.RIGHT_HAND, false, true);
		this.sendJavaPacket(serverboundClientInformationPacket);

		ByteBuf byteBuf = Unpooled.buffer();
		byteBuf.writeBoolean(true);
		byte[] data = new byte[byteBuf.readableBytes()];
		byteBuf.readBytes(data);
		ServerboundCustomPayloadPacket serverboundCustomPayloadPacket = new ServerboundCustomPayloadPacket("fountain:earth_mode", data);
		this.sendJavaPacket(serverboundCustomPayloadPacket);

		this.inventoryManager.initialiseServerInventory();

		ServerboundSetCarriedItemPacket serverboundSetCarriedItemPacket = new ServerboundSetCarriedItemPacket(this.bedrockSelectedHotbarSlot);
		this.sendJavaPacket(serverboundSetCarriedItemPacket);
	}

	public void onJavaChannelRegister(@NotNull String channel)
	{
		if (channel.equals("fabric:registry/sync/complete"))
		{
			this.fabricRegistryManager.enableRegistrySyncChannel();
		}
	}

	public void updateTime(long javaTime)
	{
		int bedrockTime = (int) (Math.abs(javaTime) % (24000 * 8));
		boolean doDaylightCycle = javaTime >= 0;

		if (doDaylightCycle != this.bedrockDoDaylightCycle)
		{
			GameRulesChangedPacket gameRulesChangedPacket = new GameRulesChangedPacket();
			gameRulesChangedPacket.getGameRules().add(new GameRuleData<>("dodaylightcycle", doDaylightCycle));
			this.sendBedrockPacket(gameRulesChangedPacket);

			this.bedrockDoDaylightCycle = doDaylightCycle;
		}

		SetTimePacket setTimePacket = new SetTimePacket();
		setTimePacket.setTime(bedrockTime);
		this.sendBedrockPacket(setTimePacket);
	}

	public void onJavaDifficultyChanged(@NotNull Difficulty difficulty)
	{
		SetDifficultyPacket setDifficultyPacket = new SetDifficultyPacket();
		setDifficultyPacket.setDifficulty(difficulty.ordinal());
		this.sendBedrockPacket(setDifficultyPacket);
	}

	public void onJavaRespawn(@NotNull ClientboundRespawnPacket clientboundRespawnPacket)
	{
		this.setJavaWorldName(clientboundRespawnPacket.getCommonPlayerSpawnInfo().getWorldName());
	}

	private void setJavaWorldName(@Nullable String worldName)
	{
		LogManager.getLogger().info("Java world for {} changed from {} to {}", this.playerConnectorPluginWrapper.getPlayerId(), this.javaWorldName, worldName);
		this.javaWorldName = worldName;
	}

	public void onJavaGameModeChanged(@NotNull GameMode gameMode)
	{
		SetPlayerGameTypePacket setPlayerGameTypePacket = new SetPlayerGameTypePacket();
		setPlayerGameTypePacket.setGamemode(GameType.valueOf(gameMode.name()).ordinal());
		this.sendBedrockPacket(setPlayerGameTypePacket);
	}

	public void loadJavaBiomes(ListTag biomesListTag)
	{
		this.javaBiomes.clear();
		for (Tag tag : biomesListTag)
		{
			CompoundTag compoundTag = (CompoundTag) tag;
			int id = ((IntTag) compoundTag.get("id")).getValue();
			String name = ((StringTag) compoundTag.get("name")).getValue();
			this.javaBiomes.put(id, name);
		}
	}

	public void loadJavaDamageTypes(ListTag damageTypesListTag)
	{
		this.javaDamageTypes.clear();
		for (Tag tag : damageTypesListTag)
		{
			CompoundTag compoundTag = (CompoundTag) tag;
			int id = ((IntTag) compoundTag.get("id")).getValue();
			String name = ((StringTag) compoundTag.get("name")).getValue();
			this.javaDamageTypes.put(id, name);
		}
		LogManager.getLogger().info("Loaded {} Java damage types", this.javaDamageTypes.size());
	}

	public void handleFabricRegistrySyncData(byte[] data)
	{
		this.fabricRegistryManager.handleRegistrySyncData(data);
	}

	public void onJavaLevelChunk(@NotNull ClientboundLevelChunkWithLightPacket clientboundLevelChunkWithLightPacket)
	{
		this.chunkManager.onJavaLevelChunk(clientboundLevelChunkWithLightPacket, this.javaBiomes, (MinecraftCodecHelper) this.java.getCodecHelper());
	}

	public void onJavaBlockUpdate(@NotNull BlockChangeEntry blockChangeEntry)
	{
		this.chunkManager.onJavaBlockUpdate(blockChangeEntry);
	}

	public void onJavaBlockEntityUpdate(@NotNull ClientboundBlockEntityDataPacket clientboundBlockEntityDataPacket)
	{
		this.chunkManager.onJavaBlockEntityUpdate(clientboundBlockEntityDataPacket);
	}

	public void onJavaBlockEvent(@NotNull ClientboundBlockEventPacket clientboundBlockEventPacket)
	{
		this.chunkManager.onJavaBlockEvent(clientboundBlockEventPacket);
	}

	public void onJavaPlayerInfoUpdate(@NotNull EnumSet<PlayerListEntryAction> actions, @NotNull PlayerListEntry[] entries)
	{
		if (!actions.contains(PlayerListEntryAction.ADD_PLAYER))
		{
			return;
		}
		for (PlayerListEntry entry : entries)
		{
			if (entry.getProfile() == null || entry.getProfile().getName() == null)
			{
				continue;
			}
			if (this.remotePlayerNames.put(entry.getProfileId(), entry.getProfile().getName()) == null)
			{
				LogManager.getLogger().info("Remote player seen: {} ({})", entry.getProfile().getName(), entry.getProfileId());
			}
		}
	}

	public void onJavaPlayerInfoRemove(@NotNull List<UUID> profileIds)
	{
		for (UUID profileId : profileIds)
		{
			String name = this.remotePlayerNames.get(profileId);
			Integer[] entityIds = this.remotePlayerEntityIds.entrySet().stream().filter(entry -> entry.getValue().equals(profileId)).map(Map.Entry::getKey).toArray(Integer[]::new);
			for (int entityId : entityIds)
			{
				this.onJavaEntityRemove(entityId);
			}
			this.remotePlayerNames.remove(profileId);
			if (name != null && entityIds.length == 0)
			{
				LogManager.getLogger().info("Remote player removed: {} ({})", name, profileId);
			}
		}
	}

	private void onJavaRemotePlayerAdd(@NotNull ClientboundAddEntityCustomPacket clientboundAddEntityPacket)
	{
		UUID profileId = clientboundAddEntityPacket.getUuid();
		String name = this.remotePlayerNames.get(profileId);
		if (name == null)
		{
			LogManager.getLogger().warn("Remote player entity {} has no player info for {}", clientboundAddEntityPacket.getEntityId(), profileId);
			name = "Player";
		}
		name = LoginUtils.getDisplayName(name);
		this.remotePlayerEntityIds.put(clientboundAddEntityPacket.getEntityId(), profileId);
		this.updateVisibleRemotePlayers();
		RemotePlayerJavaEntityInstance entityInstance = new RemotePlayerJavaEntityInstance(profileId, name);
		entityInstance.setInitialPosition(
				Vector3f.from(clientboundAddEntityPacket.getX(), clientboundAddEntityPacket.getY(), clientboundAddEntityPacket.getZ()),
				Vector3f.ZERO,
				true,
				clientboundAddEntityPacket.getYaw(),
				clientboundAddEntityPacket.getPitch(),
				clientboundAddEntityPacket.getHeadYaw()
		);
		this.entityManager.registerJavaEntity(clientboundAddEntityPacket.getEntityId(), entityInstance);
		LogManager.getLogger().info("Remote player added: {} ({}) entity {} at {}, {}, {}", name, profileId, clientboundAddEntityPacket.getEntityId(), clientboundAddEntityPacket.getX(), clientboundAddEntityPacket.getY(), clientboundAddEntityPacket.getZ());
	}

	private void updateVisibleRemotePlayers()
	{
		this.visibleRemotePlayers = this.remotePlayerEntityIds.values().stream().map(this.remotePlayerNames::get).filter(Objects::nonNull).collect(Collectors.toUnmodifiableSet());
	}

	public boolean seesRemotePlayer(@NotNull String name)
	{
		return this.visibleRemotePlayers.contains(name);
	}

	public void onJavaEntityAdd(@NotNull ClientboundAddEntityCustomPacket clientboundAddEntityPacket)
	{
		if (clientboundAddEntityPacket.getType() == EntityType.PLAYER)
		{
			this.onJavaRemotePlayerAdd(clientboundAddEntityPacket);
			return;
		}

		EntityManager.JavaEntityInstance entityInstance;
		if (clientboundAddEntityPacket.getType() != null)
		{
			entityInstance = EntityTranslator.createEntityInstance(clientboundAddEntityPacket.getType(), clientboundAddEntityPacket.getData(), this.fabricRegistryManager);
			if (entityInstance == null)
			{
				LogManager.getLogger().warn("Ignoring Java entity with type {}", clientboundAddEntityPacket.getType().name());
				return;
			}
		}
		else
		{
			String name = this.fabricRegistryManager.getEntityName(clientboundAddEntityPacket.typeId);
			if (name == null)
			{
				LogManager.getLogger().warn("Add entity packet with unknown type ID");
				return;
			}
			entityInstance = EntityTranslator.createEntityInstance(name, clientboundAddEntityPacket.getData(), this.fabricRegistryManager);
			if (entityInstance == null)
			{
				LogManager.getLogger().warn("Ignoring Java entity with type {}", name);
				return;
			}
		}

		entityInstance.setInitialPosition(
				Vector3f.from(clientboundAddEntityPacket.getX(), clientboundAddEntityPacket.getY(), clientboundAddEntityPacket.getZ()),
				Vector3f.from(clientboundAddEntityPacket.getMotionX(), clientboundAddEntityPacket.getMotionY(), clientboundAddEntityPacket.getMotionZ()),
				true,
				clientboundAddEntityPacket.getYaw(),
				clientboundAddEntityPacket.getPitch(),
				clientboundAddEntityPacket.getHeadYaw()
		);
		this.entityManager.registerJavaEntity(clientboundAddEntityPacket.getEntityId(), entityInstance);
	}

	public void onJavaEntityRemove(int javaEntityInstanceId)
	{
		if (javaEntityInstanceId == this.javaPlayerEntityInstance.getInstanceId())
		{
			LogManager.getLogger().debug("Ignoring entity remove for local player entity");
			return;
		}
		UUID remotePlayerId = this.remotePlayerEntityIds.remove(javaEntityInstanceId);
		if (remotePlayerId != null)
		{
			this.updateVisibleRemotePlayers();
			LogManager.getLogger().info("Remote player removed: {} ({}) entity {}", this.remotePlayerNames.getOrDefault(remotePlayerId, "Player"), remotePlayerId, javaEntityInstanceId);
		}
		EntityManager.JavaEntityInstance entityInstance = this.entityManager.getJavaEntity(javaEntityInstanceId);
		if (entityInstance != null)
		{
			entityInstance.remove();
		}
	}

	public void onJavaEntityMove(int javaEntityInstanceId, @Nullable Vector3f pos, @Nullable Vector2f rot, boolean onGround, boolean relative)
	{
		if (javaEntityInstanceId == this.javaPlayerEntityInstance.getInstanceId())
		{
			LogManager.getLogger().debug("Ignoring entity move for local player entity");
			return;
		}
		EntityManager.JavaEntityInstance entityInstance = this.entityManager.getJavaEntity(javaEntityInstanceId);
		if (entityInstance != null)
		{
			Vector3f newPos;
			if (pos != null)
			{
				newPos = relative ? entityInstance.getPos().add(pos) : pos;
			}
			else
			{
				newPos = entityInstance.getPos();
			}

			float newYaw;
			float newPitch;
			if (rot != null)
			{
				newYaw = rot.getY();
				newPitch = rot.getX();
			}
			else
			{
				newYaw = entityInstance.getYaw();
				newPitch = entityInstance.getPitch();
			}

			entityInstance.setPosition(newPos, onGround, newYaw, newPitch);
		}
	}

	public void onJavaEntitySetVelocity(int javaEntityInstanceId, @NotNull Vector3f velocity)
	{
		if (javaEntityInstanceId == this.javaPlayerEntityInstance.getInstanceId())
		{
			LogManager.getLogger().debug("Ignoring entity set velocity for local player entity");
			return;
		}
		EntityManager.JavaEntityInstance entityInstance = this.entityManager.getJavaEntity(javaEntityInstanceId);
		if (entityInstance != null)
		{
			entityInstance.setVelocity(velocity);
		}
	}

	public void onJavaEntityRotateHead(int javaEntityInstanceId, float headYaw)
	{
		if (javaEntityInstanceId == this.javaPlayerEntityInstance.getInstanceId())
		{
			LogManager.getLogger().debug("Ignoring entity rotate head for local player entity");
			return;
		}
		EntityManager.JavaEntityInstance entityInstance = this.entityManager.getJavaEntity(javaEntityInstanceId);
		if (entityInstance != null)
		{
			entityInstance.setHeadYaw(headYaw);
		}
	}

	public void onJavaEntitySetEquipment(int javaEntityInstanceId, Equipment[] equipments)
	{
		if (javaEntityInstanceId == this.javaPlayerEntityInstance.getInstanceId())
		{
			LogManager.getLogger().debug("Ignoring entity set equipment for local player entity");
			return;
		}
		EntityManager.JavaEntityInstance entityInstance = this.entityManager.getJavaEntity(javaEntityInstanceId);
		if (entityInstance != null)
		{
			ItemData handMain = entityInstance.getHandMain();
			ItemData handSecondary = entityInstance.getHandSecondary();
			ItemData armorHead = entityInstance.getArmorHead();
			ItemData armorChest = entityInstance.getArmorChest();
			ItemData armorLegs = entityInstance.getArmorLegs();
			ItemData armorFeet = entityInstance.getArmorFeet();
			for (Equipment equipment : equipments)
			{
				ItemData itemData = ItemTranslator.translateJavaToBedrock(equipment.getItem(), this.fabricRegistryManager);
				switch (equipment.getSlot())
				{
					case MAIN_HAND -> handMain = itemData;
					case OFF_HAND -> handSecondary = itemData;
					case HELMET -> armorHead = itemData;
					case CHESTPLATE -> armorChest = itemData;
					case LEGGINGS -> armorLegs = itemData;
					case BOOTS -> armorFeet = itemData;
				}
			}
			entityInstance.setEquipment(handMain, handSecondary, armorHead, armorChest, armorLegs, armorFeet);
		}
	}

	public void onJavaEntityUpdateData(int javaEntityInstanceId, @NotNull EntityMetadata<?, ?>[] entityMetadata)
	{
		EntityManager.JavaEntityInstance entityInstance = this.entityManager.getJavaEntity(javaEntityInstanceId);
		if (entityInstance != null)
		{
			entityInstance.metadataChanged(Arrays.copyOf(entityMetadata, entityMetadata.length));
		}
	}

	public void onJavaEntityUpdateAttributes(int javaEntityInstanceId, @NotNull List<Attribute> attributes)
	{
		EntityManager.JavaEntityInstance entityInstance = this.entityManager.getJavaEntity(javaEntityInstanceId);
		if (entityInstance != null)
		{
			entityInstance.attributesChanged(attributes.toArray(new Attribute[0]));
		}
	}

	public void onJavaPlayerHealth(float health)
	{
		this.javaPlayerEntityInstance.setHealth(health);
	}

	public void onJavaPlayerKilled(int javaEntityInstanceId)
	{
		if (javaEntityInstanceId != this.javaPlayerEntityInstance.getInstanceId())
		{
			LogManager.getLogger().warn("Server sent player killed for entity ID {} that is not the local player", javaEntityInstanceId);
			return;
		}
		LogManager.getLogger().info("Local player was killed");
		this.javaPlayerEntityInstance.killed();
	}

	public void onJavaEntityHurt(@NotNull ClientboundDamageEventPacket clientboundDamageEventPacket)
	{
		int javaEntityInstanceId = clientboundDamageEventPacket.getEntityId();
		EntityManager.JavaEntityInstance entityInstance = this.entityManager.getJavaEntity(javaEntityInstanceId);
		if (entityInstance != null)
		{
			entityInstance.hurt();
		}

		if (this.javaPlayerEntityInstance != null && javaEntityInstanceId == this.javaPlayerEntityInstance.getInstanceId())
		{
			this.sendPlayerHurt(clientboundDamageEventPacket);
		}
	}

	private void sendPlayerHurt(@NotNull ClientboundDamageEventPacket clientboundDamageEventPacket)
	{
		int causeId = clientboundDamageEventPacket.getSourceCauseId();
		EntityManager.JavaEntityInstance causeEntity = causeId >= 0 ? this.entityManager.getJavaEntity(causeId) : null;
		String damageType = this.javaDamageTypes.get(clientboundDamageEventPacket.getSourceTypeId());

		Vector3f causePos;
		if (causeEntity instanceof RemotePlayerJavaEntityInstance)
		{
			causePos = causeEntity.getPos().add(0.0f, RemotePlayerJavaEntityInstance.EYE_HEIGHT, 0.0f);
		}
		else if (causeEntity instanceof MinecartJavaEntityInstance)
		{
			causePos = causeEntity.getPos().add(0.0f, 0.35f, 0.0f);
		}
		else if (causeEntity != null && causeEntity != this.javaPlayerEntityInstance)
		{
			causePos = causeEntity.getPos();
		}
		else
		{
			causePos = Vector3f.ZERO;
		}

		GenoaPlayerHurtPacket genoaPlayerHurtPacket = new GenoaPlayerHurtPacket();
		genoaPlayerHurtPacket.setInt1(causeEntity instanceof RemotePlayerJavaEntityInstance || causeEntity == this.javaPlayerEntityInstance ? 0x13F : 1);
		genoaPlayerHurtPacket.setInt2(getActorDamageCause(damageType, causeId >= 0));
		genoaPlayerHurtPacket.setFloat1(1.0f);
		genoaPlayerHurtPacket.setFloat2(causePos.getX());
		genoaPlayerHurtPacket.setFloat3(causePos.getY());
		genoaPlayerHurtPacket.setFloat4(causePos.getZ());
		this.sendBedrockPacket(genoaPlayerHurtPacket);

		LogManager.getLogger().info("Player hurt: damage type {} ({}) cause {} direct {} source position {}, sent 144 with actor type 0x{} cause {} damage {} position {}", damageType, clientboundDamageEventPacket.getSourceTypeId(), causeId, clientboundDamageEventPacket.getSourceDirectId(), clientboundDamageEventPacket.getSourcePosition(), Integer.toHexString(genoaPlayerHurtPacket.getInt1()), genoaPlayerHurtPacket.getInt2(), genoaPlayerHurtPacket.getFloat1(), causePos);
	}

	private static int getActorDamageCause(@Nullable String damageType, boolean hasCauseEntity)
	{
		if (damageType == null)
		{
			return 0;
		}
		if (damageType.startsWith("minecraft:"))
		{
			damageType = damageType.substring("minecraft:".length());
		}
		return switch (damageType)
		{
			case "cactus", "sweet_berry_bush" -> 1;
			case "mob_attack", "mob_attack_no_aggro", "player_attack", "sting" -> 2;
			case "arrow", "trident", "mob_projectile", "fireball", "unattributed_fireball", "wither_skull", "thrown" -> 3;
			case "in_wall", "cramming" -> 4;
			case "fall", "stalagmite" -> 5;
			case "in_fire" -> 6;
			case "on_fire" -> 7;
			case "lava" -> 8;
			case "drown" -> 9;
			case "explosion" -> hasCauseEntity ? 11 : 10;
			case "bad_respawn_point" -> 10;
			case "player_explosion" -> 11;
			case "out_of_world", "outside_border" -> 12;
			case "magic", "indirect_magic", "dragon_breath" -> 14;
			case "wither" -> 15;
			case "starve" -> 16;
			case "falling_anvil" -> 17;
			case "thorns" -> 18;
			case "falling_block", "falling_stalactite" -> 19;
			case "fly_into_wall" -> 21;
			case "hot_floor" -> 22;
			case "fireworks" -> 23;
			case "lightning_bolt" -> 24;
			default -> 0;
		};
	}

	public void onJavaEntityEvent(int javaEntityInstanceId, @NotNull EntityEvent entityEvent)
	{
		if (javaEntityInstanceId == this.javaPlayerEntityInstance.getInstanceId()
			&& (entityEvent == EntityEvent.LIVING_EQUIPMENT_BREAK_MAIN_HAND || entityEvent == EntityEvent.LIVING_EQUIPMENT_BREAK_OFF_HAND))
		{
			this.effectManager.sendItemBreakSound(this.javaPlayerEntityInstance.getPos());
			return;
		}

		if (javaEntityInstanceId == this.javaPlayerEntityInstance.getInstanceId() && entityEvent == EntityEvent.PLAYER_FINISH_USING_ITEM)
		{
			this.onPlayerFinishedUsingItem();
		}

		EntityManager.JavaEntityInstance entityInstance = this.entityManager.getJavaEntity(javaEntityInstanceId);
		if (entityInstance != null)
		{
			if (!entityInstance.handleEvent(entityEvent))
			{
				LogManager.getLogger().debug("Entity event with type {} ignored by entity ID {}", entityEvent.name(), javaEntityInstanceId);
			}
			if (entityEvent == EntityEvent.LIVING_DEATH && entityInstance instanceof LivingJavaEntityInstance<?>)
			{
				this.onMobDied(javaEntityInstanceId, ((LivingJavaEntityInstance<?>) entityInstance).getEntityIdentifier());
			}
		}
	}

	private void onMobDied(int javaEntityInstanceId, @NotNull String entityIdentifier)
	{
		int rid = EarthEntitiesRegistry.getRid(entityIdentifier);
		String catalogId = rid >= 0 ? EarthItemCatalog.getUUID("minecraft:spawn_egg", rid) : null;
		if (catalogId == null)
		{
			LogManager.getLogger().debug("No catalog item for killed mob {}", entityIdentifier);
			return;
		}
		this.sendGameplayEvent(GenoaEvents.mobKilled(this.playerConnectorPluginWrapper.getPlayerId(), catalogId, GenoaEvents.DAMAGE_CAUSE_NONE), "mob killed " + entityIdentifier + " " + catalogId + " entity " + javaEntityInstanceId);
	}

	private void onPlayerFinishedUsingItem()
	{
		String catalogId = this.usedItemUuid;
		this.usedItemUuid = null;
		if (catalogId == null)
		{
			catalogId = this.inventoryManager.getHotbarItemUuid(this.bedrockSelectedHotbarSlot);
		}
		if (catalogId == null)
		{
			LogManager.getLogger().warn("Player finished using an item but the hotbar slot {} is empty", this.bedrockSelectedHotbarSlot);
			return;
		}
		this.sendGameplayEvent(GenoaEvents.itemConsumed(this.playerConnectorPluginWrapper.getPlayerId(), catalogId), "item consumed " + catalogId);
	}

	private void sendGameplayEvent(@NotNull byte[] event, @NotNull String description)
	{
		GenoaEventFlatbufferPacket genoaEventFlatbufferPacket = new GenoaEventFlatbufferPacket();
		genoaEventFlatbufferPacket.setByteArr(event);
		this.sendBedrockPacket(genoaEventFlatbufferPacket);
		LogManager.getLogger().debug("Gameplay event: {}", description);
	}

	public void onJavaEntityAnimation(int javaEntityInstanceId, @NotNull Animation animation)
	{
		if (javaEntityInstanceId == this.javaPlayerEntityInstance.getInstanceId())
		{
			LogManager.getLogger().debug("Ignoring entity animation for local player entity");
			return;
		}
		EntityManager.JavaEntityInstance entityInstance = this.entityManager.getJavaEntity(javaEntityInstanceId);
		if (entityInstance != null)
		{
			if (!entityInstance.handleAnimation(animation))
			{
				LogManager.getLogger().debug("Entity animation with type {} ignored by entity ID {}", animation.name(), javaEntityInstanceId);
			}
		}
	}

	public void onJavaEntitySetPassengers(int parentJavaEntityInstanceId, int[] passengerJavaEntityInstanceIds)
	{
		if (parentJavaEntityInstanceId == this.javaPlayerEntityInstance.getInstanceId())
		{
			LogManager.getLogger().debug("Ignoring entity set passengers for local player entity");
			return;
		}

		EntityManager.JavaEntityInstance[] passengerEntityInstances = Arrays.stream(passengerJavaEntityInstanceIds).mapToObj(entityId ->
		{
			if (entityId == this.javaPlayerEntityInstance.getInstanceId())
			{
				LogManager.getLogger().debug("Ignoring entity set passengers for local player entity");
				return null;
			}
			else
			{
				return this.entityManager.getJavaEntity(entityId);
			}
		}).filter(entityInstance -> entityInstance != null).toArray(EntityManager.JavaEntityInstance[]::new);

		EntityManager.JavaEntityInstance entityInstance = this.entityManager.getJavaEntity(parentJavaEntityInstanceId);
		if (entityInstance != null)
		{
			entityInstance.setPassengers(passengerEntityInstances);
		}
	}

	public void onJavaEntityTaken(@NotNull ClientboundTakeItemEntityPacket clientboundTakeItemEntityPacket)
	{
		int collectorJavaEntityId = clientboundTakeItemEntityPacket.getCollectorEntityId();
		int collectedJavaEntityId = clientboundTakeItemEntityPacket.getCollectedEntityId();
		EntityManager.JavaEntityInstance collectedJavaEntityInstance = this.entityManager.getJavaEntity(collectedJavaEntityId);
		if (collectedJavaEntityInstance == null)
		{
			LogManager.getLogger().warn("Server sent entity taken for entity that does not exist");
			return;
		}
		if (!(collectedJavaEntityInstance instanceof ItemJavaEntityInstance))
		{
			LogManager.getLogger().debug("Ignoring entity taken for non-item entity");
			return;
		}
		if (collectorJavaEntityId == this.javaPlayerEntityInstance.getInstanceId())    // TODO: handle items taken by other players
		{
			ItemData item = ((ItemJavaEntityInstance) collectedJavaEntityInstance).getItem();
			if (item != null)
			{
				this.sendItemParticle(item.getDefinition().getRuntimeId(), item.getDamage(), collectedJavaEntityInstance.getPos(), this.javaPlayerEntityInstance.bedrockEntityInstance.getInstanceId());
			}
			this.effectManager.sendItemPickupSound(collectedJavaEntityInstance.getPos());
		}
		else
		{
			LogManager.getLogger().debug("Ignoring entity taken by non-player entity");
		}
	}

	public void onJavaBlockDestruction(@NotNull Vector3i position, @NotNull BlockBreakStage stage)
	{
		if (stage == BlockBreakStage.RESET)
		{
			return;
		}
		int bedrockBlockId = this.chunkManager.getBedrockBlock(position);
		if (bedrockBlockId == BedrockBlocks.AIR)
		{
			return;
		}
		int breakingHealth = BlockBreakingHealth.get(BedrockBlocks.getName(bedrockBlockId));
		if (breakingHealth <= 0)
		{
			return;
		}
		float damage = Math.min((stage.ordinal() + 1) / 10.0f, 0.95f) * breakingHealth;
		this.sendBlockDamage(position, bedrockBlockId, damage);
		this.damagedBlocks.add(position);
	}

	public void onBlockChanging(@NotNull Vector3i position, int previousBedrockBlockId, int bedrockBlockId)
	{
		if (bedrockBlockId == BedrockBlocks.AIR)
		{
			if (previousBedrockBlockId != BedrockBlocks.AIR && this.damagedBlocks.contains(position))
			{
				this.sendBlockDamage(position, BedrockBlocks.AIR, 0.0f);
			}
			return;
		}
		if (previousBedrockBlockId == BedrockBlocks.AIR || this.damagedBlocks.contains(position))
		{
			this.sendBlockDamage(position, bedrockBlockId, 0.0f);
			this.damagedBlocks.remove(position);
		}
	}

	public void onBlockChanged(@NotNull Vector3i position, int previousBedrockBlockId, int bedrockBlockId)
	{
		if (previousBedrockBlockId != BedrockBlocks.AIR && bedrockBlockId == BedrockBlocks.AIR && position.equals(this.lastBrokenBlock))
		{
			this.onPlayerDestroyedBlock(previousBedrockBlockId);
		}
	}

	public void onBlockChangeHandled(@NotNull Vector3i position, int bedrockBlockId)
	{
		if (bedrockBlockId == BedrockBlocks.AIR && position.equals(this.lastBrokenBlock))
		{
			this.lastBrokenBlock = null;
		}
	}

	private void onPlayerDestroyedBlock(int bedrockBlockId)
	{
		String catalogId = BlockCatalog.getCatalogId(bedrockBlockId);
		if (catalogId == null)
		{
			LogManager.getLogger().debug("No catalog item for destroyed block {}", BedrockBlocks.getName(bedrockBlockId));
			return;
		}
		this.sendGameplayEvent(GenoaEvents.blockDestroyed(this.playerConnectorPluginWrapper.getPlayerId(), catalogId), "block destroyed " + BedrockBlocks.getName(bedrockBlockId) + " " + catalogId);
	}

	private void sendBlockDamage(@NotNull Vector3i position, int bedrockBlockId, float damage)
	{
		GenoaUpdateBlockPacket genoaUpdateBlockPacket = new GenoaUpdateBlockPacket();
		genoaUpdateBlockPacket.setBlockPosition(position);
		genoaUpdateBlockPacket.setRuntimeId(bedrockBlockId);
		genoaUpdateBlockPacket.getFlags().addAll(GenoaUpdateBlockPacket.FLAG_ALL);
		genoaUpdateBlockPacket.setDataLayer(0);
		genoaUpdateBlockPacket.setFloat1(damage);
		genoaUpdateBlockPacket.setCheckForFloat(true);
		this.sendBedrockPacket(genoaUpdateBlockPacket);
	}

	public void onJavaLevelEvent(@NotNull Vector3i position, @NotNull LevelEvent event, @NotNull LevelEventData eventData)
	{
		if (!this.effectManager.handleLevelEvent(position, event, eventData))
		{
			LogManager.getLogger().debug("Unhandled level event {}", event instanceof LevelEventType ? ((LevelEventType) event).name() : event.getId());
		}
	}

	public void onJavaParticleEvent(@NotNull Particle particle, @NotNull Vector3f position, @NotNull Vector4f offset, int amount, boolean longDistance)
	{
		if (!this.effectManager.handleParticleEvent(particle, position, offset, amount, longDistance))
		{
			LogManager.getLogger().debug("Unhandled particle event {}", particle.getType().name());
		}
	}

	@Nullable
	public String getJavaEntityIdentifierNear(@NotNull Vector3f position, float maxDistance)
	{
		return this.entityManager.getJavaEntityIdentifierNear(position, maxDistance);
	}

	public void onJavaSoundEvent(@NotNull Sound sound, @NotNull Vector3f position, float pitch, float volume)
	{
		if (!this.effectManager.handleSoundEvent(sound, position, pitch, volume))
		{
			LogManager.getLogger().debug("Unhandled sound event {}", sound.getName());
		}
	}

	public void clientPlayerAnimation(@NotNull AnimatePacket animatePacket)
	{
		if (animatePacket.getRuntimeEntityId() != this.javaPlayerEntityInstance.bedrockEntityInstance.getInstanceId())
		{
			LogManager.getLogger().warn("Unrecognised client AnimatePacket (entity ID does not match player)");
			return;
		}

		if (animatePacket.getAction() == AnimatePacket.Action.SWING_ARM)
		{
			this.sendJavaPacket(new ServerboundSwingPacket(Hand.MAIN_HAND));
		}
		else
		{
			LogManager.getLogger().debug("Ignoring AnimatePacket with action {}", animatePacket.getAction().name());
		}
	}

	private void handlePlayerDead()
	{
		boolean respawn;
		try
		{
			respawn = this.playerConnectorPluginWrapper.onPlayerDead();
		}
		catch (ConnectorPlugin.ConnectorPluginException exception)
		{
			LogManager.getLogger().error("Connector plugin threw exception when handling player dead", exception);
			respawn = false;
		}
		LogManager.getLogger().info("Player dead, respawn {}", respawn);

		if (respawn)
		{
			ServerboundClientCommandPacket serverboundClientCommandPacket = new ServerboundClientCommandPacket(ClientCommand.RESPAWN);
			this.sendJavaPacket(serverboundClientCommandPacket);

			// TODO: immediately move the player back to the last client-sent position rather than waiting for the client to send the next position update
		}
		else
		{
			this.beginDisconnect((byte) 2, true);
		}
	}

	public void playerInteraction(@NotNull InventoryTransactionPacket packet)
	{
		if (packet.getTransactionType() == InventoryTransactionType.ITEM_USE)
		{
			if (packet.getActionType() == 0 || packet.getActionType() == 1)
			{
				this.usedItemUuid = this.inventoryManager.getHotbarItemUuid(this.bedrockSelectedHotbarSlot);
			}
			if (packet.getActionType() == 0) // place/use item on block
			{
				ServerboundUseItemOnPacket serverboundUseItemOnPacket = new ServerboundUseItemOnPacket(packet.getBlockPosition(), Direction.VALUES[packet.getBlockFace()], Hand.MAIN_HAND, packet.getClickPosition().getX(), packet.getClickPosition().getY(), packet.getClickPosition().getZ(), false, 0);
				this.sendJavaPacket(serverboundUseItemOnPacket);
			}
			else if (packet.getActionType() == 1) // use item
			{
				ServerboundUseItemPacket serverboundUseItemPacket = new ServerboundUseItemPacket(Hand.MAIN_HAND, 0);
				this.sendJavaPacket(serverboundUseItemPacket);
			}
			else if (packet.getActionType() == 2) // dig
			{
				int bedrockBlockId = this.chunkManager.getBedrockBlock(packet.getBlockPosition());
				if (bedrockBlockId != BedrockBlocks.AIR)
				{
					this.effectManager.sendBlockHit(packet.getBlockPosition(), bedrockBlockId, packet.getBlockFace());
				}
				this.lastBrokenBlock = packet.getBlockPosition();
				ServerboundPlayerActionPacket serverboundPlayerActionPacket = new ServerboundPlayerActionPacket(PlayerAction.START_DIGGING, packet.getBlockPosition(), Direction.VALUES[packet.getBlockFace()], 0);
				this.sendJavaPacket(serverboundPlayerActionPacket);
			}
		}
		else if (packet.getTransactionType() == InventoryTransactionType.ITEM_USE_ON_ENTITY)
		{
			EntityManager.BedrockEntityInstance entityInstance = this.entityManager.getBedrockEntity(packet.getRuntimeEntityId());
			if (entityInstance == null)
			{
				LogManager.getLogger().warn("Client tried to interact with entity ID {} that does not exist", packet.getRuntimeEntityId());
				return;
			}
			if (packet.getActionType() == 0) // use item
			{
				entityInstance.onInteract();
			}
			else if (packet.getActionType() == 1) // attack
			{
				entityInstance.onAttack();
			}
		}
	}

	public void playerBreakBlock(@NotNull Vector3i position, int face)
	{
		this.lastBrokenBlock = position;
		ServerboundPlayerActionPacket serverboundPlayerActionPacket = new ServerboundPlayerActionPacket(PlayerAction.START_DIGGING, position, Direction.VALUES[face], 0);
		this.sendJavaPacket(serverboundPlayerActionPacket);
	}

	public void playerItemPickup(long itemEntityId)
	{
		EntityManager.BedrockEntityInstance bedrockEntityInstance = this.entityManager.getBedrockEntity(itemEntityId);
		if (bedrockEntityInstance == null || !(bedrockEntityInstance instanceof ItemJavaEntityInstance.ItemBedrockEntityInstance))
		{
			LogManager.getLogger().warn("Client sent item pickup with entity ID {} that does not exist or is not an item entity", itemEntityId);
			return;
		}
		ItemJavaEntityInstance javaEntityInstance = ((ItemJavaEntityInstance.ItemBedrockEntityInstance) bedrockEntityInstance).getJavaEntityInstance();
		javaEntityInstance.sendPickup();
	}

	public void updateSelectedHotbarItem(@NotNull MobEquipmentPacket mobEquipmentPacket)
	{
		if (mobEquipmentPacket.getRuntimeEntityId() != this.javaPlayerEntityInstance.bedrockEntityInstance.getInstanceId())
		{
			LogManager.getLogger().warn("Unrecognised client MobEquipmentPacket (entity ID does not match player)");
			return;
		}
		else if (!(mobEquipmentPacket.getContainerId() == 0 || mobEquipmentPacket.getContainerId() == 125))
		{
			LogManager.getLogger().warn("Unrecognised MobEquipmentPacket (unrecognised container ID {})", mobEquipmentPacket.getContainerId());
			return;
		}

		if (mobEquipmentPacket.getContainerId() == 0)
		{
			this.bedrockSelectedHotbarSlot = mobEquipmentPacket.getHotbarSlot();

			ServerboundSetCarriedItemPacket serverboundSetCarriedItemPacket = new ServerboundSetCarriedItemPacket(this.bedrockSelectedHotbarSlot);
			this.sendJavaPacket(serverboundSetCarriedItemPacket);

			this.inventoryManager.sendClientHotbar();    // required because otherwise the client sometimes displays an old item in the selected slot
		}
		else if (mobEquipmentPacket.getContainerId() == 125)
		{
			// switch between interact and break/pickup mode
			// we use the last two hotbar slots to represent these on the Java server, as they should usually be empty

			int itemId = mobEquipmentPacket.getItem().getDefinition().getRuntimeId();
			if (itemId == 2258 || itemId == 2261) // pickup/punch
			{
				this.bedrockSelectedHotbarSlot = 7;
			}
			else if (itemId == 2259) // interact
			{
				this.bedrockSelectedHotbarSlot = 8;
			}

			ServerboundSetCarriedItemPacket serverboundSetCarriedItemPacket = new ServerboundSetCarriedItemPacket(this.bedrockSelectedHotbarSlot);
			this.sendJavaPacket(serverboundSetCarriedItemPacket);
		}
	}

	public void onGenoaInventoryOpen()
	{
		this.inventoryManager.sendClientGenoaInventory();
	}

	public void onGenoaInventoryChange(@NotNull GenoaInventoryDataPacket genoaInventoryDataPacket)
	{
		this.inventoryManager.onGenoaHotbarChange(genoaInventoryDataPacket.json);
	}

	public void onJavaItemPickupParticle(byte[] data)
	{
		try
		{
			ByteBuf buf = Unpooled.wrappedBuffer(data);
			MinecraftCodecHelper minecraftCodecHelper = (MinecraftCodecHelper) this.java.getCodecHelper();
			ItemStack itemStack = minecraftCodecHelper.readItemStack(buf);
			Vector3d pos = Vector3d.from(buf.readDouble(), buf.readDouble(), buf.readDouble());

			int javaId = itemStack.getId();
			JavaItems.BedrockMapping bedrockMapping = JavaItems.getBedrockMapping(javaId, this.fabricRegistryManager);
			if (bedrockMapping == null)
			{
				LogManager.getLogger().warn("Item pickup particle for item with no mapping {}", JavaItems.getName(javaId, this.fabricRegistryManager));
				return;
			}

			this.sendItemParticle(bedrockMapping.id, bedrockMapping.aux, pos.toFloat(), this.javaPlayerEntityInstance.bedrockEntityInstance.getInstanceId());
		}
		catch (IOException | NullPointerException exception)
		{
			LogManager.getLogger().warn("Server sent bad item pickup particle data", exception);
		}
	}

	public void onJavaSetCarriedItem(int slot)
	{
		if (slot != this.bedrockSelectedHotbarSlot)
		{
			LogManager.getLogger().warn("Server set selected hotbar slot to {}, client has requested {}", slot, this.bedrockSelectedHotbarSlot);

			ServerboundSetCarriedItemPacket serverboundSetCarriedItemPacket = new ServerboundSetCarriedItemPacket(this.bedrockSelectedHotbarSlot);
			this.sendJavaPacket(serverboundSetCarriedItemPacket);
		}
	}

	public void followAdventureChestLoot(@NotNull String eventBusAddress, @NotNull String instanceId, @NotNull String playerId)
	{
		this.adventureChestLootSubscription = new AdventureChestLootSubscription(eventBusAddress, instanceId, loot ->
		{
			if (AdventureChestLoot.samePlayer(loot.playerId, playerId))
			{
				this.onAdventureChestLoot(loot);
			}
		}, update ->
		{
			if (AdventureChestLoot.samePlayer(update.playerId, playerId))
			{
				this.onAdventureExperience(update);
			}
		});
	}

	public void onAdventureExperience(@NotNull AdventureExperienceUpdate update)
	{
		int gained = this.raiseAdventureExperience(update.instanceId, update.total);
		LogManager.getLogger().info("Adventure experience +{} (total {}, instance {}, new here {})", update.amount, update.total, update.instanceId, gained);
		if (gained > 0 && update.amount > 0)
		{
			this.sendAdventureExperienceSignal(Math.min(gained, update.amount));
		}
	}

	private void sendAdventureExperienceSignal(int amount)
	{
		LocalPlayerJavaEntityInstance playerEntity = this.javaPlayerEntityInstance;
		if (playerEntity == null)
		{
			return;
		}
		SpawnExperienceOrbPacket spawnExperienceOrbPacket = new SpawnExperienceOrbPacket();
		spawnExperienceOrbPacket.setPosition(playerEntity.getPos());
		spawnExperienceOrbPacket.setAmount(amount);
		this.sendBedrockPacket(spawnExperienceOrbPacket);
	}

	private synchronized int raiseAdventureExperience(@NotNull String instanceId, int total)
	{
		if (!instanceId.equals(this.adventureInstanceId))
		{
			this.adventureInstanceId = instanceId;
			this.adventureExperience = 0;
		}
		if (total <= this.adventureExperience)
		{
			return 0;
		}
		int gained = total - this.adventureExperience;
		this.adventureExperience = total;
		return gained;
	}

	public void onAdventureChestLoot(@NotNull AdventureChestLoot loot)
	{
		LogManager.getLogger().info("Adventure chest ({}) gave {}", loot.rarity, loot.items);
		synchronized (this)
		{
			if (this.adventureChestLoot == null)
			{
				this.adventureChestLoot = new LinkedHashMap<>();
			}
			loot.items.forEach((uuid, count) -> this.adventureChestLoot.merge(uuid, count, Integer::sum));
		}
		boolean destroySent;
		synchronized (this)
		{
			destroySent = this.adventureChestDestroySent;
			this.adventureChestDestroySent = false;
		}
		if (!destroySent)
		{
			this.sendAdventureChestDestroy(loot.rarity);
		}
		this.onAdventureChestRemoved(loot.rarity);
		this.sendAdventureChestAward(loot);
	}

	private void sendAdventureChestAward(@NotNull AdventureChestLoot loot)
	{
		if (!Arrays.asList("common", "uncommon", "rare", "epic", "legendary").contains(loot.rarity))
		{
			return;
		}

		GenoaItemAwardedNotificationPacket packet = new GenoaItemAwardedNotificationPacket();
		packet.setString1("ar.award.adventure_complete");
		packet.setString2("textures/ui/icons/graphic_icons/adventure_chest_" + loot.rarity);
		packet.setString3("adventure.cue.chest." + loot.rarity + ".break");
		packet.setArr(loot.items.entrySet().stream()
				.map(entry -> new GenoaItemAwardedNotification(2, entry.getValue(), UUID.fromString(entry.getKey())))
				.toArray(GenoaItemAwardedNotification[]::new));
		this.sendBedrockPacket(packet);
		LogManager.getLogger().info("Sent the adventure chest award ({}) with {} items", loot.rarity, packet.getArr().length);
	}

	public void onAdventureChestBlockRemoved(@NotNull String rarity, @NotNull Vector3i position)
	{
		if (position.equals(this.lastBrokenBlock) && this.sendAdventureChestDestroy(rarity))
		{
			synchronized (this)
			{
				this.adventureChestDestroySent = true;
			}
			LogManager.getLogger().info("Player broke the adventure chest ({}) at {}", rarity, position);
		}
		this.onAdventureChestRemoved(rarity);
	}

	private boolean sendAdventureChestDestroy(@NotNull String rarity)
	{
		LocalPlayerJavaEntityInstance playerEntity = this.javaPlayerEntityInstance;
		if (playerEntity == null || playerEntity.bedrockEntityInstance == null)
		{
			return false;
		}
		String catalogUuid = EarthItemCatalog.getUUID("minecraft:adventure_chest_" + rarity, 0);
		if (catalogUuid == null)
		{
			LogManager.getLogger().warn("No catalog item for adventure chest {}", rarity);
			return false;
		}
		GenoaBlockDestroyPacket genoaBlockDestroyPacket = new GenoaBlockDestroyPacket();
		genoaBlockDestroyPacket.setRuntimeEntityId(playerEntity.bedrockEntityInstance.getInstanceId());
		genoaBlockDestroyPacket.setItemCatalogUuid(UUID.fromString(catalogUuid));
		this.sendBedrockPacket(genoaBlockDestroyPacket);
		LogManager.getLogger().info("Sent the adventure chest ({}) as destroyed by this player", rarity);
		return true;
	}

	public void onAdventureChestRemoved(@NotNull String rarity)
	{
		int rarityIndex = Arrays.asList("common", "uncommon", "rare", "epic", "legendary").indexOf(rarity);
		if (rarityIndex >= 0)
		{
			this.adventureChestRarity = rarityIndex;
		}
	}

	public void onJavaContainerSetContent(@NotNull ClientboundContainerSetContentPacket clientboundContainerSetContentPacket)
	{
		if (clientboundContainerSetContentPacket.getContainerId() == 0)
		{
			this.inventoryManager.syncInventoryFromServer();
		}
	}

	public void onJavaContainerSetSlot(@NotNull ClientboundContainerSetSlotPacket clientboundContainerSetSlotPacket)
	{
		if (clientboundContainerSetSlotPacket.getContainerId() == 0)
		{
			this.inventoryManager.syncInventoryFromServer();
		}
	}

	public void onJavaInventorySyncResponse(byte[] data)
	{
		try
		{
			ByteBuf buf = Unpooled.wrappedBuffer(data);
			MinecraftCodecHelper minecraftCodecHelper = (MinecraftCodecHelper) this.java.getCodecHelper();

			int count = buf.readInt();
			ItemStack[] itemStacks = new ItemStack[count];
			for (int index = 0; index < count; index++)
			{
				ItemStack itemStack = minecraftCodecHelper.readItemStack(buf);
				if (itemStack == null)
				{
					LogManager.getLogger().warn("Server sent bad inventory sync response data (null item stack)");
					return;
				}
				itemStacks[index] = itemStack;
			}

			ItemStack[] hotbar = new ItemStack[7];
			for (int index = 0; index < 7; index++)
			{
				ItemStack itemStack = minecraftCodecHelper.readItemStack(buf);
				hotbar[index] = itemStack;
			}

			this.inventoryManager.onInventorySyncResponse(itemStacks, hotbar);
		}
		catch (IOException exception)
		{
			LogManager.getLogger().warn("Server sent bad inventory sync response data", exception);
		}
	}

	public void onJavaSetHotbarResponse(byte[] data)
	{
		ByteBuf buf = Unpooled.wrappedBuffer(data);
		MinecraftCodecHelper minecraftCodecHelper = (MinecraftCodecHelper) this.java.getCodecHelper();
		boolean success = buf.readBoolean();
		this.inventoryManager.onSetHotbarResponse(success);
	}

	public void sendItemParticle(int bedrockItemId, int bedrockItemDataValue, @NotNull Vector3f fromPosition, long pickedUpByRuntimeEntityId)
	{
		GenoaItemParticlePacket genoaItemParticlePacket = new GenoaItemParticlePacket();
		genoaItemParticlePacket.setRuntimeEntityId(pickedUpByRuntimeEntityId);
		genoaItemParticlePacket.setItemId(bedrockItemId);
		genoaItemParticlePacket.setItemDataValue(bedrockItemDataValue);
		genoaItemParticlePacket.setPosition(fromPosition);
		this.sendBedrockPacket(genoaItemParticlePacket);
	}

	public void sendBedrockPacket(@NotNull BedrockPacket packet)
	{
		if (this.disconnecting || this.disconnected)
		{
			return;
		}
		this.bedrock.sendPacket(packet);
	}

	public void sendBedrockPacketImmediately(@NotNull BedrockPacket packet)
	{
		this.bedrock.sendPacketImmediately(packet);
	}

	public void sendJavaPacket(@NotNull MinecraftPacket packet)
	{
		this.java.send(packet);
	}
}
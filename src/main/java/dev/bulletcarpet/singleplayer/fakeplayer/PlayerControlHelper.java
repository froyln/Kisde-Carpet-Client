package dev.bulletcarpet.singleplayer.fakeplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.command.CommandException;
import net.minecraft.entity.ai.attributes.AttributeMap;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.NetHandlerPlayServer;
import net.minecraft.network.play.server.SPacketCombatEvent;
import net.minecraft.network.play.server.SPacketEntityEffect;
import net.minecraft.network.play.server.SPacketEntityMetadata;
import net.minecraft.network.play.server.SPacketEntityProperties;
import net.minecraft.network.play.server.SPacketJoinGame;
import net.minecraft.network.play.server.SPacketPlayerAbilities;
import net.minecraft.network.play.server.SPacketRespawn;
import net.minecraft.network.play.server.SPacketServerDifficulty;
import net.minecraft.network.play.server.SPacketSetExperience;
import net.minecraft.network.play.server.SPacketUpdateHealth;
import net.minecraft.potion.PotionEffect;
import net.minecraft.scoreboard.ServerScoreboard;
import net.minecraft.server.management.PlayerList;
import net.minecraft.world.WorldServer;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.Map;

public final class PlayerControlHelper {
    private static final Map<EntityPlayerMP, Session> SESSIONS = new IdentityHashMap<>();

    private static final class Session {
        final EntityPlayerMP owner;
        final EntityPlayerMPFake bot;
        final NetHandlerPlayServer connection;
        final NetHandlerPlayServer dummy;

        Session(EntityPlayerMP owner, EntityPlayerMPFake bot) {
            this.owner = owner;
            this.bot = bot;
            this.connection = owner.connection;
            this.dummy = bot.connection;
        }

        void attach() {
            connection.player = bot;
            bot.connection = connection;
            dummy.player = owner;
            owner.connection = dummy;
        }

        void detach() {
            connection.player = owner;
            owner.connection = connection;
            dummy.player = bot;
            bot.connection = dummy;
        }
    }

    private PlayerControlHelper() {
    }

    public static boolean active(EntityPlayerMP player) {
        return SESSIONS.containsKey(player);
    }

    public static void start(EntityPlayerMP owner, EntityPlayerMP target) throws CommandException {
        if (!SingleplayerCarpetSettings.commandControlPlayer) {
            throw new CommandException("Player control is disabled (/carpet commandControlPlayer true)");
        }
        if (owner instanceof EntityPlayerMPFake || !owner.canUseCommand(2, "controlplayer")) {
            throw new CommandException("commands.generic.permission");
        }
        if (!(target instanceof EntityPlayerMPFake)) {
            throw new CommandException("Only fake players can be controlled");
        }
        if (active(owner) || active(target)) {
            throw new CommandException("Player is already in a control session");
        }
        if (!owner.isEntityAlive() || !target.isEntityAlive() || owner.isPlayerSleeping() || target.isPlayerSleeping()) {
            throw new CommandException("Players must be alive and awake");
        }
        owner.closeScreen();
        target.closeScreen();
        owner.dismountRidingEntity();
        target.dismountRidingEntity();
        owner.interactionManager.cancelDestroyingBlock();
        target.interactionManager.cancelDestroyingBlock();
        owner.stopActiveHand();
        target.stopActiveHand();
        owner.setSneaking(false);
        owner.setSprinting(false);
        target.setSneaking(false);
        target.setSprinting(false);
        owner.setSpectatingEntity(owner);
        target.setSpectatingEntity(target);
        ActionPackAccess.of(owner).stop();
        ActionPackAccess.of(target).stop();
        Session session = new Session(owner, (EntityPlayerMPFake) target);
        SESSIONS.put(owner, session);
        SESSIONS.put(target, session);
        session.attach();
        try {
            synchronize(target, owner.dimension);
        } catch (RuntimeException failure) {
            stop(target, false);
            throw failure;
        }
    }

    public static boolean stop(EntityPlayerMP player, boolean synchronize) {
        Session session = SESSIONS.get(player);
        if (session == null) {
            return false;
        }
        SESSIONS.remove(session.owner);
        SESSIONS.remove(session.bot);
        session.detach();
        session.bot.closeScreen();
        session.bot.dismountRidingEntity();
        ActionPackAccess.of(session.bot).stop();
        session.bot.stopActiveHand();
        session.bot.interactionManager.cancelDestroyingBlock();
        session.bot.setSneaking(false);
        session.bot.setSprinting(false);
        if (synchronize) {
            synchronize(session.owner, session.bot.dimension);
        }
        return true;
    }

    public static void stopAll() {
        for (Session session : new ArrayList<>(SESSIONS.values())) {
            stop(session.owner, false);
        }
        SESSIONS.clear();
    }

    public static void tick(NetHandlerPlayServer connection) {
        Session session = SESSIONS.get(connection.player);
        if (session == null || session.connection != connection) {
            return;
        }
        if (!SingleplayerCarpetSettings.commandControlPlayer || !session.owner.isEntityAlive()
                || !session.bot.isEntityAlive() || !session.owner.canUseCommand(2, "controlplayer")) {
            stop(session.owner, true);
            return;
        }
        session.owner.onUpdateEntity();
        if (!session.owner.isEntityAlive()) {
            stop(session.owner, true);
        }
    }

    private static void synchronize(EntityPlayerMP player, int previousDimension) {
        WorldServer world = player.getServerWorld();
        PlayerList list = player.getServer().getPlayerList();
        NetHandlerPlayServer connection = player.connection;
        world.getEntityTracker().removePlayerFromTrackers(player);
        world.getPlayerChunkMap().removePlayer(player);
        player.markPlayerActive();
        connection.sendPacket(new SPacketRespawn(previousDimension == 0 ? -1 : 0, world.getDifficulty(),
                world.getWorldInfo().getTerrainType(), player.interactionManager.getGameType()));
        connection.sendPacket(new SPacketJoinGame(player.getEntityId(), player.interactionManager.getGameType(),
                world.getWorldInfo().isHardcoreModeEnabled(), player.dimension, world.getDifficulty(), list.getMaxPlayers(),
                world.getWorldInfo().getTerrainType(), world.getGameRules().getBoolean("reducedDebugInfo")));
        ((dev.bulletcarpet.mixin.singleplayer.PlayerListInvoker) list).kisde$sendScoreboard((ServerScoreboard) world.getScoreboard(), player);
        list.updateTimeAndWeatherForPlayer(player, world);
        connection.sendPacket(new SPacketServerDifficulty(world.getDifficulty(), world.getWorldInfo().isDifficultyLocked()));
        connection.sendPacket(new SPacketPlayerAbilities(player.capabilities));
        connection.sendPacket(new SPacketUpdateHealth(player.getHealth(), player.getFoodStats().getFoodLevel(), player.getFoodStats().getSaturationLevel()));
        if (!player.isEntityAlive()) {
            connection.sendPacket(new SPacketCombatEvent(player.getCombatTracker(), SPacketCombatEvent.Event.ENTITY_DIED));
        }
        connection.sendPacket(new SPacketEntityMetadata(player.getEntityId(), player.getDataManager(), true));
        connection.sendPacket(new SPacketEntityProperties(player.getEntityId(), ((AttributeMap) player.getAttributeMap()).getWatchedAttributes()));
        connection.sendPacket(new SPacketSetExperience(player.experience, player.experienceTotal, player.experienceLevel));
        list.syncPlayerInventory(player);
        list.updatePermissionLevel(player);
        player.getRecipeBook().init(player);
        player.getStatFile().markAllDirty();
        for (PotionEffect effect : player.getActivePotionEffects()) {
            connection.sendPacket(new SPacketEntityEffect(player.getEntityId(), effect));
        }
        connection.setPlayerLocation(player.posX, player.posY, player.posZ, player.rotationYaw, player.rotationPitch);
        world.getPlayerChunkMap().addPlayer(player);
        world.getEntityTracker().updateVisibility(player);
    }
}

package dev.bulletcarpet.singleplayer.fakeplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.entity.living.attribute.EntityAttributeContainer;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.network.packet.s2c.play.DifficultyS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityAttributesS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityDataS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityStatusEffectS2CPacket;
import net.minecraft.network.packet.s2c.play.LoginS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerAbilitiesS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerCombatS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerHealthS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerRespawnS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerXpS2CPacket;
import net.minecraft.server.PlayerManager;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.network.handler.ServerPlayNetworkHandler;
import net.minecraft.server.scoreboard.ServerScoreboard;
import net.minecraft.server.world.ServerWorld;

public final class PlayerControlHelper {
    private static final Map<ServerPlayerEntity, Session> SESSIONS = new IdentityHashMap<>();

    private static final class Session {
        final ServerPlayerEntity owner;
        final EntityPlayerMPFake bot;
        final ServerPlayNetworkHandler connection;
        final ServerPlayNetworkHandler dummy;

        Session(ServerPlayerEntity owner, EntityPlayerMPFake bot) {
            this.owner = owner;
            this.bot = bot;
            this.connection = owner.networkHandler;
            this.dummy = bot.networkHandler;
        }

        void attach() {
            connection.player = bot;
            bot.networkHandler = connection;
            dummy.player = owner;
            owner.networkHandler = dummy;
        }

        void detach() {
            connection.player = owner;
            owner.networkHandler = connection;
            dummy.player = bot;
            bot.networkHandler = dummy;
        }
    }

    private PlayerControlHelper() {
    }

    public static boolean active(ServerPlayerEntity player) {
        return SESSIONS.containsKey(player);
    }

    public static void start(ServerPlayerEntity owner, ServerPlayerEntity target) throws CommandException {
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
        if (!owner.isAlive() || !target.isAlive() || owner.isSleeping() || target.isSleeping()) {
            throw new CommandException("Players must be alive and awake");
        }
        owner.closeMenu();
        target.closeMenu();
        owner.stopRiding();
        target.stopRiding();
        owner.interactionManager.stopMiningBlock();
        target.interactionManager.stopMiningBlock();
        owner.stopUsingItem();
        target.stopUsingItem();
        owner.setSneaking(false);
        owner.setSprinting(false);
        target.setSneaking(false);
        target.setSprinting(false);
        owner.setCamera(owner);
        target.setCamera(target);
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

    public static boolean stop(ServerPlayerEntity player, boolean synchronize) {
        Session session = SESSIONS.get(player);
        if (session == null) {
            return false;
        }
        SESSIONS.remove(session.owner);
        SESSIONS.remove(session.bot);
        session.detach();
        session.bot.closeMenu();
        session.bot.stopRiding();
        ActionPackAccess.of(session.bot).stop();
        session.bot.stopUsingItem();
        session.bot.interactionManager.stopMiningBlock();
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

    public static void tick(ServerPlayNetworkHandler connection) {
        Session session = SESSIONS.get(connection.player);
        if (session == null || session.connection != connection) {
            return;
        }
        if (!SingleplayerCarpetSettings.commandControlPlayer || !session.owner.isAlive()
                || !session.bot.isAlive() || !session.owner.canUseCommand(2, "controlplayer")) {
            stop(session.owner, true);
            return;
        }
        session.owner.tickPlayer();
        if (!session.owner.isAlive()) {
            stop(session.owner, true);
        }
    }

    private static void synchronize(ServerPlayerEntity player, int previousDimension) {
        ServerWorld world = player.getServerWorld();
        PlayerManager list = player.getServer().getPlayerManager();
        ServerPlayNetworkHandler connection = player.networkHandler;
        world.getEntityMap().onPlayerRespawn(player);
        world.getChunkMap().removePlayer(player);
        player.updateLastActionTime();
        connection.sendPacket(new PlayerRespawnS2CPacket(previousDimension == 0 ? -1 : 0, world.getDifficulty(),
                world.getData().getGeneratorType(), player.interactionManager.getGameMode()));
        connection.sendPacket(new LoginS2CPacket(player.getNetworkId(), player.interactionManager.getGameMode(),
                world.getData().isHardcore(), player.dimension, world.getDifficulty(), list.getMaxCount(),
                world.getData().getGeneratorType(), world.getGameRules().getBoolean("reducedDebugInfo")));
        ((dev.bulletcarpet.mixin.singleplayer.PlayerListInvoker) list).kisde$sendScoreboard((ServerScoreboard) world.getScoreboard(), player);
        list.sendWorldInfo(player, world);
        connection.sendPacket(new DifficultyS2CPacket(world.getDifficulty(), world.getData().isDifficultyLocked()));
        connection.sendPacket(new PlayerAbilitiesS2CPacket(player.abilities));
        connection.sendPacket(new PlayerHealthS2CPacket(player.getHealth(), player.getHungerManager().getFoodLevel(), player.getHungerManager().getSaturationLevel()));
        if (!player.isAlive()) {
            connection.sendPacket(new PlayerCombatS2CPacket(player.getDamageTracker(), PlayerCombatS2CPacket.Event.ENTITY_DIED));
        }
        connection.sendPacket(new EntityDataS2CPacket(player.getNetworkId(), player.getSyncedData(), true));
        connection.sendPacket(new EntityAttributesS2CPacket(player.getNetworkId(), ((EntityAttributeContainer) player.getAttributes()).getTrackable()));
        connection.sendPacket(new PlayerXpS2CPacket(player.xpProgress, player.xp, player.xpLevel));
        list.sendPlayerInfo(player);
        list.updatePermissions(player);
        player.getRecipeBook().sendInitRecipes(player);
        player.getStats().markAllDirty();
        for (StatusEffectInstance effect : player.getStatusEffects()) {
            connection.sendPacket(new EntityStatusEffectS2CPacket(player.getNetworkId(), effect));
        }
        connection.teleport(player.x, player.y, player.z, player.yaw, player.pitch);
        world.getChunkMap().addPlayer(player);
        world.getEntityMap().updateVisibility(player);
    }
}

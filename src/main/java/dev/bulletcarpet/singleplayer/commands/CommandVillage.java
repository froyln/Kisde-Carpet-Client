package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.LiteralText;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.village.Village;
import java.util.List;

public class CommandVillage extends AbstractCommand {
    @Override
    public String getName() {
        return "village";
    }

    @Override
    public String getUsage(CommandSource sender) {
        return "/village [list]";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean canUse(MinecraftServer server, CommandSource sender) {
        return SingleplayerCarpetSettings.commandVillage;
    }

    @Override
    public void run(MinecraftServer server, CommandSource sender, String[] args) throws CommandException {
        if (!SingleplayerCarpetSettings.commandVillage) {
            throw new CommandException("/village is disabled (/carpet commandVillage true)");
        }
        ServerWorld world = (ServerWorld) sender.getCommandSourceWorld();
        List<Village> villages = world.getVillages().getVillages();
        if (villages.isEmpty()) {
            sender.sendMessage(new LiteralText("No villages in current dimension."));
            return;
        }
        sender.sendMessage(new LiteralText("Villages (" + villages.size() + "):"));
        int idx = 1;
        for (Village v : villages) {
            BlockPos c = v.getCenter();
            sender.sendMessage(new LiteralText(String.format(
                    " #%d center=(%d, %d, %d) r=%d doors=%d villagers=%d",
                    idx++, c.getX(), c.getY(), c.getZ(),
                    v.getRadius(), v.getDoorCount(), v.getPopulationSize())));
        }
    }
}

package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.text.LiteralText;
import java.util.List;

public class CommandRemoveEntity extends AbstractCommand {
    @Override
    public String getName() {
        return "removeentity";
    }

    @Override
    public String getUsage(CommandSource sender) {
        return "/removeentity <selector>";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public boolean canUse(MinecraftServer server, CommandSource sender) {
        return SingleplayerCarpetSettings.commandRemoveEntity && super.canUse(server, sender);
    }

    @Override
    public void run(MinecraftServer server, CommandSource sender, String[] args) throws CommandException {
        if (!SingleplayerCarpetSettings.commandRemoveEntity) {
            throw new CommandException("/removeentity is disabled (/carpet commandRemoveEntity true)");
        }
        if (args.length != 1) {
            throw new IncorrectUsageException(getUsage(sender));
        }
        List<Entity> targets = parseEntities(server, sender, args[0]);
        int removed = 0;
        for (Entity entity : targets) {
            if (!(entity instanceof PlayerEntity)) {
                entity.remove();
                removed++;
            }
        }
        sender.sendMessage(new LiteralText("Removed " + removed + " non-player entities."));
    }
}

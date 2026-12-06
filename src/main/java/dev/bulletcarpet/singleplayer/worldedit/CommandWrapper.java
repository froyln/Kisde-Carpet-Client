package dev.bulletcarpet.singleplayer.worldedit;

import java.util.Arrays;
import java.util.List;

import com.sk89q.worldedit.util.command.CommandMapping;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;

import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommand;
import net.minecraft.command.ICommandSender;
import net.minecraft.server.MinecraftServer;

class CommandWrapper extends CommandBase {
    private CommandMapping command;

    protected CommandWrapper(CommandMapping command) {
        this.command = command;
    }

    @Override
    public String getName() {
        return command.getPrimaryAlias();
    }

    @Override
    public List<String> getAliases() {
        return Arrays.asList(command.getAllAliases());
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) {
        WorldEditBridge.onCommand(this, sender, args);
    }

    @Override
    public String getUsage(ICommandSender icommandsender) {
        return "/" + command.getPrimaryAlias() + " " + command.getDescription().getUsage();
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean checkPermission(MinecraftServer server, ICommandSender sender) {
        return SingleplayerCarpetSettings.worldEdit && sender.canUseCommand(2, getName());
    }

    @Override
    public int compareTo(ICommand o) {
        return super.compareTo((ICommand) o);
    }
}

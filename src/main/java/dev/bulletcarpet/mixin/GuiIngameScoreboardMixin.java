package dev.bulletcarpet.mixin;

import dev.bulletcarpet.SidebarScoreOrder;
import java.util.Collection;
import net.minecraft.client.gui.GameGui;
import net.minecraft.client.render.Window;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.ScoreboardScore;
import net.minecraft.scoreboard.team.AbstractTeam;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(GameGui.class)
public abstract class GuiIngameScoreboardMixin {
    @Redirect(method = "renderScoreboardObjective", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/scoreboard/team/Team;getMemberDisplayName(Lnet/minecraft/scoreboard/team/AbstractTeam;Ljava/lang/String;)Ljava/lang/String;"), require = 2)
    private String kisde$boldTotal(AbstractTeam team, String name, ScoreboardObjective objective, Window resolution) {
        return SidebarScoreOrder.formatName(objective, team, name);
    }

    @Redirect(method = "renderScoreboardObjective", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/scoreboard/Scoreboard;getScores(Lnet/minecraft/scoreboard/ScoreboardObjective;)Ljava/util/Collection;"))
    private Collection<ScoreboardScore> kisde$totalOnTop(Scoreboard scoreboard, ScoreboardObjective objective) {
        return SidebarScoreOrder.totalOnTop(objective, scoreboard.getScores(objective));
    }
}

package dev.bulletcarpet;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.ScoreboardScore;
import net.minecraft.scoreboard.team.AbstractTeam;
import net.minecraft.scoreboard.team.Team;
import net.minecraft.text.Formatting;

public final class SidebarScoreOrder {
    public static String formatName(ScoreboardObjective objective, AbstractTeam team, String name) {
        if (objective.getName().startsWith("st.") && "Total".equals(name)) {
            name = Formatting.BOLD + name + Formatting.RESET;
        }
        return Team.getMemberDisplayName(team, name);
    }

    public static Collection<ScoreboardScore> totalOnTop(ScoreboardObjective objective, Collection<ScoreboardScore> scores) {
        if (!objective.getName().startsWith("st.")) return scores;
        List<ScoreboardScore> ordered = new ArrayList<>(scores);
        ordered.sort(Comparator.comparing(score -> "Total".equals(score.getOwner())));
        return ordered;
    }
}

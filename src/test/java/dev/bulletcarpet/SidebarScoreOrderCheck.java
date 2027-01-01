package dev.bulletcarpet;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.ScoreboardScore;
import net.minecraft.scoreboard.criterion.ScoreboardCriterion;
import net.minecraft.scoreboard.team.Team;

public final class SidebarScoreOrderCheck {
    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    public static void main(String[] args) {
        for (String playerName : new String[] {"Alice", "Zulu"}) {
            for (int totalPoints : new int[] {0, 10, 20}) {
                Scoreboard board = new Scoreboard();
                ScoreboardObjective objective = board.createObjective("st.jump", ScoreboardCriterion.DUMMY);
                ScoreboardScore player = board.getScore(playerName, objective);
                player.set(10);
                ScoreboardScore total = board.getScore("Total", objective);
                total.set(totalPoints);
                List<ScoreboardScore> original = new ArrayList<>(board.getScores(objective));
                List<ScoreboardScore> ordered = new ArrayList<>(SidebarScoreOrder.totalOnTop(objective, original));
                check(ordered.get(ordered.size() - 1) == total, "Total moved below " + playerName);
                check(original.equals(new ArrayList<>(board.getScores(objective))), "Original scoreboard order changed");
                check(total.get() == totalPoints && player.get() == 10, "Score values changed");
                check(total.getOwner().equals("Total"), "Total renamed");
            }
        }
        Scoreboard board = new Scoreboard();
        ScoreboardObjective objective = board.createObjective("st.jump", ScoreboardCriterion.DUMMY);
        check(SidebarScoreOrder.formatName(objective, null, "Total").equals("\u00a7lTotal\u00a7r"), "Total name is not bold");
        check(SidebarScoreOrder.formatName(objective, null, "Alice").equals("Alice"), "Player name formatting changed");
        Team team = board.addTeam("labels");
        team.setPrefix("\u00a7a[");
        team.setSuffix("]");
        check(SidebarScoreOrder.formatName(objective, team, "Total").equals("\u00a7a[\u00a7lTotal\u00a7r]"), "Team decoration lost");
        for (int i = 0; i < 20; i++) board.getScore("Player" + i, objective).set(i);
        ScoreboardScore total = board.getScore("Total", objective);
        List<ScoreboardScore> original = new ArrayList<>(board.getScores(objective));
        List<ScoreboardScore> ordered = new ArrayList<>(SidebarScoreOrder.totalOnTop(objective, original));
        check(ordered.subList(ordered.size() - 15, ordered.size()).get(14) == total, "Total lost at sidebar cutoff");
        original.remove(total); ordered.remove(total);
        check(original.equals(ordered), "Player ordering changed");
        ScoreboardObjective ordinary = board.createObjective("ordinary", ScoreboardCriterion.DUMMY);
        check(SidebarScoreOrder.formatName(ordinary, null, "Total").equals("Total"), "Ordinary Total formatting changed");
        board.getScore("Total", ordinary).set(0);
        board.getScore("Alice", ordinary).set(10);
        java.util.Collection<ScoreboardScore> ordinaryScores = board.getScores(ordinary);
        check(SidebarScoreOrder.totalOnTop(ordinary, ordinaryScores) == ordinaryScores, "Ordinary scoreboard changed");
        System.out.println("Sidebar Total priority, bold name, cutoff and unchanged score checks passed");
    }
}

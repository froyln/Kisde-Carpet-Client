package dev.bulletcarpet.singleplayer.helpers;

import com.mojang.authlib.GameProfile;
import dev.bulletcarpet.mixin.singleplayer.ScoreCriteriaStatAccessor;
import dev.bulletcarpet.singleplayer.fakeplayer.EntityPlayerMPFake;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.scoreboard.IScoreCriteria;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreCriteriaReadOnly;
import net.minecraft.scoreboard.ScoreCriteriaStat;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.server.MinecraftServer;
import net.minecraft.stats.StatBase;
import net.minecraft.stats.StatList;
import net.minecraft.stats.StatisticsManager;
import net.minecraft.stats.StatisticsManagerServer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.io.FilenameFilter;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class StatHelper {
    public static final IScoreCriteria DIG_ALL = new ScoreCriteriaReadOnly("stat.mineBlock.all");
    private static final Logger LOGGER = LogManager.getLogger("Kisde-Carpet");

    private StatHelper() {
    }

    public static File[] getStatFiles(MinecraftServer server) {
        File statsDir = new File(server.getWorld(0).getSaveHandler().getWorldDirectory(), "stats");
        File[] files = statsDir.listFiles(new FilenameFilter() {
            @Override
            public boolean accept(File dir, String name) {
                return name.endsWith(".json");
            }
        });
        return files == null ? new File[0] : files;
    }

    public static void initialize(Scoreboard scoreboard, MinecraftServer server, ScoreObjective objective) {
        initializeWithDividerWithDifferentCriteria(scoreboard, server, objective, 1, objective.getCriteria());
    }

    public static void initializeWithDividerWithDifferentCriteria(
            Scoreboard scoreboard, MinecraftServer server,
            ScoreObjective objective, int divider, IScoreCriteria criteria) {
        if (objective == null || scoreboard.getObjective(objective.getName()) != objective) {
            return;
        }
        if (divider <= 0) {
            throw new IllegalArgumentException("Score divider must be positive");
        }
        if (criteria != DIG_ALL && !(criteria instanceof ScoreCriteriaStat)) {
            for (EntityPlayerMP player : server.getPlayerList().getPlayers()) {
                if ("health".equals(criteria.getName())) {
                    scoreboard.getOrCreateScore(player.getName(), objective)
                            .setScorePoints((int) Math.ceil(player.getHealth()));
                }
            }
            return;
        }

        Map<UUID, Integer> values = new HashMap<>();
        Map<UUID, String> names = new HashMap<>();

        for (File file : getStatFiles(server)) {
            try {
                String filename = file.getName();
                UUID uuid = UUID.fromString(filename.substring(0, filename.length() - 5));
                EntityPlayerMP online = server.getPlayerList().getPlayerByUUID(uuid);
                if (online != null) {
                    values.put(uuid, statisticValue(online.getStatFile(), criteria));
                    names.put(uuid, online.getName());
                } else {
                    StatisticsManagerServer stats = new StatisticsManagerServer(server, file);
                    stats.readStatFile();
                    values.put(uuid, statisticValue(stats, criteria));
                    GameProfile profile = server.getPlayerProfileCache().getProfileByUUID(uuid);
                    if (profile != null && profile.getName() != null) {
                        names.put(uuid, profile.getName());
                    }
                }
            } catch (Exception e) {
                LOGGER.debug("Skipping stat file {}", file.getName(), e);
            }
        }

        for (EntityPlayerMP player : server.getPlayerList().getPlayers()) {
            values.put(player.getUniqueID(), statisticValue(player.getStatFile(), criteria));
            names.put(player.getUniqueID(), player.getName());
        }

        int total = 0;
        for (Map.Entry<UUID, Integer> entry : values.entrySet()) {
            EntityPlayerMP player = server.getPlayerList().getPlayerByUUID(entry.getKey());
            if (criteria == DIG_ALL && !SingleplayerCarpetSettings.fakePlayerStats && player instanceof EntityPlayerMPFake) {
                continue;
            }
            int value = entry.getValue() / divider;
            String name = player == null ? names.get(entry.getKey()) : player.getName();
            if (name == null) {
                continue;
            }
            if (value != 0 || player != null) {
                scoreboard.getOrCreateScore(name, objective).setScorePoints(value);
                total += value;
            }
        }
        if (criteria == DIG_ALL) {
            updateDigTotal(scoreboard, objective);
        } else {
            scoreboard.getOrCreateScore("Total", objective).setScorePoints(total);
        }
    }

    public static int countMinedBlocks(StatisticsManager statistics) {
        long total = 0L;
        for (StatBase stat : StatList.MINE_BLOCK_STATS) {
            if (stat != null) {
                total += Math.max(0, statistics.readStat(stat));
            }
        }
        return (int) Math.min(Integer.MAX_VALUE, total);
    }

    public static void onPlayerStatAdded(EntityPlayerMP player, StatBase stat, int amount) {
        if (player == null || stat == null || amount == 0) {
            return;
        }
        if (!SingleplayerCarpetSettings.fakePlayerStats && player instanceof EntityPlayerMPFake) {
            return;
        }
        Scoreboard scoreboard = player.getWorldScoreboard();
        if (isMiningStat(stat)) {
            for (ScoreObjective objective : scoreboard.getObjectivesFromCriteria(DIG_ALL)) {
                scoreboard.getOrCreateScore(player.getName(), objective)
                        .setScorePoints(countMinedBlocks(player.getStatFile()));
                updateDigTotal(scoreboard, objective);
            }
        }
        IScoreCriteria statCriteria = stat.getCriteria();
        if (statCriteria != null) {
            for (ScoreObjective objective : scoreboard.getObjectivesFromCriteria(statCriteria)) {
                if (objective.getName().startsWith("st.")) {
                    updateTotalForObjective(scoreboard, objective);
                }
            }
        }
    }

    private static boolean isMiningStat(StatBase stat) {
        return stat.statId != null && stat.statId.startsWith("stat.mineBlock.");
    }

    private static int statisticValue(StatisticsManager statistics, IScoreCriteria criteria) {
        if (criteria == DIG_ALL) {
            return countMinedBlocks(statistics);
        }
        StatBase stat = ((ScoreCriteriaStatAccessor) criteria).kisde$getStat();
        return stat == null ? 0 : statistics.readStat(stat);
    }

    private static void updateDigTotal(Scoreboard scoreboard, ScoreObjective objective) {
        updateTotalForObjective(scoreboard, objective);
    }

    private static void updateTotalForObjective(Scoreboard scoreboard, ScoreObjective objective) {
        long total = 0L;
        for (Score score : scoreboard.getSortedScores(objective)) {
            if (!"Total".equals(score.getPlayerName())) {
                total += Math.max(0, score.getScorePoints());
            }
        }
        scoreboard.getOrCreateScore("Total", objective).setScorePoints((int) Math.min(Integer.MAX_VALUE, total));
    }
}

package dev.bulletcarpet.singleplayer.helpers;

import com.mojang.authlib.GameProfile;
import dev.bulletcarpet.mixin.singleplayer.ScoreCriteriaStatAccessor;
import dev.bulletcarpet.singleplayer.fakeplayer.EntityPlayerMPFake;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.ScoreboardScore;
import net.minecraft.scoreboard.criterion.ReadOnlyCriterion;
import net.minecraft.scoreboard.criterion.ScoreboardCriterion;
import net.minecraft.scoreboard.criterion.StatCriterion;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.stat.ServerPlayerStats;
import net.minecraft.stat.PlayerStats;
import net.minecraft.stat.Stat;
import net.minecraft.stat.Stats;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.io.FilenameFilter;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class StatHelper {
    public static final ScoreboardCriterion DIG_ALL = new ReadOnlyCriterion("stat.mineBlock.all");
    private static final Logger LOGGER = LogManager.getLogger("Kisde-Carpet");

    private StatHelper() {
    }

    public static File[] getStatFiles(MinecraftServer server) {
        File statsDir = new File(server.getWorld(0).getStorage().getDirectory(), "stats");
        File[] files = statsDir.listFiles(new FilenameFilter() {
            @Override
            public boolean accept(File dir, String name) {
                return name.endsWith(".json");
            }
        });
        return files == null ? new File[0] : files;
    }

    public static void initialize(Scoreboard scoreboard, MinecraftServer server, ScoreboardObjective objective) {
        initializeWithDividerWithDifferentCriteria(scoreboard, server, objective, 1, objective.getCriterion());
    }

    public static void initializeWithDividerWithDifferentCriteria(
            Scoreboard scoreboard, MinecraftServer server,
            ScoreboardObjective objective, int divider, ScoreboardCriterion criteria) {
        if (objective == null || scoreboard.getObjective(objective.getName()) != objective) {
            return;
        }
        if (divider <= 0) {
            throw new IllegalArgumentException("Score divider must be positive");
        }
        if (criteria != DIG_ALL && !(criteria instanceof StatCriterion)) {
            for (ServerPlayerEntity player : server.getPlayerManager().getAll()) {
                if ("health".equals(criteria.getName())) {
                    scoreboard.getScore(player.getName(), objective)
                            .set((int) Math.ceil(player.getHealth()));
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
                ServerPlayerEntity online = server.getPlayerManager().get(uuid);
                if (online != null) {
                    values.put(uuid, statisticValue(online.getStats(), criteria));
                    names.put(uuid, online.getName());
                } else {
                    ServerPlayerStats stats = new ServerPlayerStats(server, file);
                    stats.load();
                    values.put(uuid, statisticValue(stats, criteria));
                    GameProfile profile = server.getGameProfileCache().get(uuid);
                    if (profile != null && profile.getName() != null) {
                        names.put(uuid, profile.getName());
                    }
                }
            } catch (Exception e) {
                LOGGER.debug("Skipping stat file {}", file.getName(), e);
            }
        }

        for (ServerPlayerEntity player : server.getPlayerManager().getAll()) {
            values.put(player.getUuid(), statisticValue(player.getStats(), criteria));
            names.put(player.getUuid(), player.getName());
        }

        int total = 0;
        for (Map.Entry<UUID, Integer> entry : values.entrySet()) {
            ServerPlayerEntity player = server.getPlayerManager().get(entry.getKey());
            if (criteria == DIG_ALL && !SingleplayerCarpetSettings.fakePlayerStats && player instanceof EntityPlayerMPFake) {
                continue;
            }
            int value = entry.getValue() / divider;
            String name = player == null ? names.get(entry.getKey()) : player.getName();
            if (name == null) {
                continue;
            }
            if (value != 0 || player != null) {
                scoreboard.getScore(name, objective).set(value);
                total += value;
            }
        }
        if (criteria == DIG_ALL) {
            updateDigTotal(scoreboard, objective);
        } else {
            scoreboard.getScore("Total", objective).set(total);
        }
    }

    public static int countMinedBlocks(PlayerStats statistics) {
        long total = 0L;
        for (Stat stat : Stats.MINED) {
            if (stat != null) {
                total += Math.max(0, statistics.get(stat));
            }
        }
        return (int) Math.min(Integer.MAX_VALUE, total);
    }

    public static void onPlayerStatAdded(ServerPlayerEntity player, Stat stat, int amount) {
        if (player == null || stat == null || amount == 0) {
            return;
        }
        if (!SingleplayerCarpetSettings.fakePlayerStats && player instanceof EntityPlayerMPFake) {
            return;
        }
        Scoreboard scoreboard = player.getScoreboard();
        if (isMiningStat(stat)) {
            for (ScoreboardObjective objective : scoreboard.getObjectives(DIG_ALL)) {
                scoreboard.getScore(player.getName(), objective)
                        .set(countMinedBlocks(player.getStats()));
                updateDigTotal(scoreboard, objective);
            }
        }
        ScoreboardCriterion statCriteria = stat.getCriterion();
        if (statCriteria != null) {
            for (ScoreboardObjective objective : scoreboard.getObjectives(statCriteria)) {
                if (objective.getName().startsWith("st.")) {
                    updateTotalForObjective(scoreboard, objective);
                }
            }
        }
    }

    private static boolean isMiningStat(Stat stat) {
        return stat.key != null && stat.key.startsWith("stat.mineBlock.");
    }

    private static int statisticValue(PlayerStats statistics, ScoreboardCriterion criteria) {
        if (criteria == DIG_ALL) {
            return countMinedBlocks(statistics);
        }
        Stat stat = ((ScoreCriteriaStatAccessor) criteria).kisde$getStat();
        return stat == null ? 0 : statistics.get(stat);
    }

    private static void updateDigTotal(Scoreboard scoreboard, ScoreboardObjective objective) {
        updateTotalForObjective(scoreboard, objective);
    }

    private static void updateTotalForObjective(Scoreboard scoreboard, ScoreboardObjective objective) {
        long total = 0L;
        for (ScoreboardScore score : scoreboard.getScores(objective)) {
            if (!"Total".equals(score.getOwner())) {
                total += Math.max(0, score.get());
            }
        }
        scoreboard.getScore("Total", objective).set((int) Math.min(Integer.MAX_VALUE, total));
    }
}

package dev.bulletcarpet.singleplayer.rules;

import dev.bulletcarpet.mixin.singleplayer.BlockPropertiesInvoker;
import dev.bulletcarpet.mixin.singleplayer.WorldScheduleAccessor;
import dev.bulletcarpet.singleplayer.SingleplayerCarpetServer;
import dev.bulletcarpet.singleplayer.helpers.CarpetClientConfigBridge;
import net.minecraft.Bootstrap;
import net.minecraft.block.Blocks;
import net.minecraft.block.FallingBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;
import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import static dev.bulletcarpet.singleplayer.rules.RuleCategory.BUGFIX;
import static dev.bulletcarpet.singleplayer.rules.RuleCategory.COMMANDS;
import static dev.bulletcarpet.singleplayer.rules.RuleCategory.CREATIVE;
import static dev.bulletcarpet.singleplayer.rules.RuleCategory.EXPERIMENTAL;
import static dev.bulletcarpet.singleplayer.rules.RuleCategory.FEATURE;
import static dev.bulletcarpet.singleplayer.rules.RuleCategory.OPTIMIZATIONS;
import static dev.bulletcarpet.singleplayer.rules.RuleCategory.KISDE;
import static dev.bulletcarpet.singleplayer.rules.RuleCategory.SURVIVAL;
import static dev.bulletcarpet.singleplayer.rules.RuleCategory.TNT;
import static dev.bulletcarpet.singleplayer.rules.RuleCategory.VASTECH;

public final class SingleplayerCarpetSettings {
    public static final String VERSION = "Kisde-Carpet 1.12.2 (Singleplayer)";

    @CarpetRule(
            desc = "Right-clicking a nearby bed sets your respawn point even during the day or near monsters",
            category = {SURVIVAL, KISDE}
    )
    public static boolean bedSetSpawn = false;

    @CarpetRule(
            desc = "Prevents flying creative players from entering Nether and End portals.",
            category = {CREATIVE, KISDE}
    )
    public static boolean creativeNoClipNoPortals = false;

    @CarpetRule(
            desc = "Disables entity collision for flying creative players.",
            category = {CREATIVE, KISDE}
    )
    public static boolean creativeNoClipNoEntityCollision = false;

    @CarpetRule(
            desc = "Creative players kill only the attacked entity in one hit.",
            category = {CREATIVE, KISDE}
    )
    public static boolean creativeOneHitKill = false;

    @CarpetRule(
            desc = "Creative players kill entities in one hit; sneaking also kills nearby entities.",
            category = {CREATIVE, KISDE}
    )
    public static boolean creativeOneHitKillArea = false;

    @CarpetRule(
            desc = "Creative players can place blocks inside entities.",
            category = {CREATIVE, KISDE}
    )
    public static boolean blockPlacementIgnoreEntity = false;

    @CarpetRule(
            desc = "Creative players can open physically blocked containers.",
            category = {CREATIVE, KISDE}
    )
    public static boolean creativeOpenContainerForcibly = false;

    @CarpetRule(
            desc = "Sit after three quick sneaks while on the ground.",
            category = {CREATIVE, KISDE}
    )
    public static boolean playerSit = false;

    @CarpetRule(
            desc = "Toggle for end gateway cooldown",
            category = {SURVIVAL, KISDE}
    )
    public static boolean endGatewayCooldown = true;

    @CarpetRule(
            desc = "Allows anvil operations costing 40 or more levels; still charges the full XP cost",
            category = {SURVIVAL, KISDE}
    )
    public static boolean disableAnvilXpLimit = false;

    @CarpetRule(
            desc = "Allows /enchant and anvil combining above normal enchantment levels, up to 32767",
            category = {CREATIVE, KISDE}
    )
    public static boolean disableEnchantmentCap = false;

    @CarpetRule(
            desc = "Blocks OP players from using gamemode, tp, teleport, give, setblock and summon",
            category = {COMMANDS, KISDE}
    )
    public static boolean opPlayerNoCheat = false;

    @CarpetRule(
            desc = "Enables self-only /gmc, /gms, /gma and /gmsp gamemode shortcuts",
            category = {COMMANDS, CREATIVE, KISDE},
            options = {"true", "false", "ops", "0", "1", "2", "3", "4"},
            validator = "validateCommandPermission"
    )
    public static String commandGM = "false";

    @CarpetRule(
            desc = "Enables /hat to equip one held item on your head",
            category = {COMMANDS, CREATIVE, KISDE},
            options = {"true", "false", "ops", "0", "1", "2", "3", "4"},
            validator = "validateCommandPermission"
    )
    public static String commandHat = "false";

    @CarpetRule(
            desc = "Enables /more to fill your held item to its maximum stack size",
            category = {COMMANDS, CREATIVE, KISDE},
            options = {"true", "false", "ops", "0", "1", "2", "3", "4"},
            validator = "validateCommandPermission"
    )
    public static String commandMore = "false";

    @CarpetRule(
            desc = "Empty shulker boxes can stack when dropped or broken",
            category = {SURVIVAL, FEATURE}
    )
    public static boolean stackableEmptyShulkerBoxes = false;

    @CarpetRule(
            desc = "Hoppers pointing to wool will count items passing through them",
            category = {COMMANDS, CREATIVE, FEATURE},
            options = {"off", "wool", "all"}
    )
    public static String hopperCounters = "off";

    @CarpetRule(
            desc = "Wool counter hoppers transfer without normal cooldown.",
            category = {CREATIVE, KISDE}
    )
    public static boolean hopperCountersUnlimitedSpeed = false;

    @CarpetRule(
            desc = "Wool above a hopper lets it supply items without consuming them.",
            category = {CREATIVE, SURVIVAL, KISDE}
    )
    public static boolean hopperNoItemCost = false;

    @CarpetRule(
            desc = "Killing entities while sneaking sends drops to your inventory; requires /subscribe carefulDrop",
            category = {FEATURE, SURVIVAL, KISDE}
    )
    public static boolean carefulDrop = false;

    @CarpetRule(
            desc = "TNT doesn't update when placed against a power source",
            category = {CREATIVE, TNT}
    )
    public static boolean TNTDoNotUpdate = false;

    @CarpetRule(
            desc = "Prevents existing TNT from priming on redstone neighbor updates",
            category = {CREATIVE, TNT, VASTECH}
    )
    public static boolean TNTdoesNotPrime = false;

    @CarpetRule(
            desc = "Removes random TNT momentum when primed",
            category = {CREATIVE, TNT}
    )
    public static boolean tntPrimerMomentumRemoved = false;

    @CarpetRule(
            desc = "Customizable piston push limit",
            category = {CREATIVE},
            options = {"10", "12", "14", "100"},
            strict = false,
            validator = "validateNonNegativeInt"
    )
    public static int pushLimit = 12;

    @CarpetRule(
            desc = "Customizable powered rail power range",
            category = {CREATIVE},
            options = {"9", "15", "30"},
            strict = false,
            validator = "validatePositiveInt"
    )
    public static int railPowerLimit = 9;

    @CarpetRule(
            desc = "Players absorb XP instantly, without delay",
            category = {CREATIVE}
    )
    public static boolean xpNoCooldown = false;

    @CarpetRule(
            desc = "Skips light propagation checks for technical testing",
            category = {CREATIVE, VASTECH}
    )
    public static boolean disableLightUpdates = false;

    @CarpetRule(
            desc = "Enables village and village siege ticking",
            category = {CREATIVE, VASTECH}
    )
    public static boolean tickVillages = true;

    @CarpetRule(
            desc = "Customizable fill/clone volume limit",
            category = {CREATIVE},
            options = {"32768", "250000", "1000000"},
            strict = false,
            validator = "validatePositiveInt"
    )
    public static int fillLimit = 32768;

    @CarpetRule(
            desc = "fill/clone commands cause block updates",
            category = {CREATIVE}
    )
    public static boolean fillUpdates = true;

    @CarpetRule(
            desc = "Enables /tick command to control game speed, freeze, step, and warp",
            category = {COMMANDS}
    )
    public static boolean commandTick = true;

    @CarpetRule(
            desc = "Freezes queued block events during tick freeze",
            category = {CREATIVE, VASTECH}
    )
    public static boolean freezeBlockEventsOnTickFreeze = true;

    @CarpetRule(
            desc = "Creative players can fly through blocks",
            category = {CREATIVE}
    )
    public static boolean creativeNoClip = false;

    @CarpetRule(
            desc = "Players can flip and rotate blocks when holding a cactus",
            category = {CREATIVE, SURVIVAL}
    )
    public static boolean flippinCactus = false;

    @CarpetRule(
            desc = "Pistons, droppers and dispensers react if block above them is powered",
            category = {CREATIVE}
    )
    public static boolean quasiConnectivity = true;

    @CarpetRule(
            desc = "Prevents players from rubberbanding when moving too fast",
            category = {CREATIVE, SURVIVAL}
    )
    public static boolean antiCheatSpeed = false;

    @CarpetRule(
            desc = "Enables /distance command to measure in-game distance between coordinates",
            category = {COMMANDS}
    )
    public static boolean commandDistance = true;

    @CarpetRule(
            desc = "Enables /ping for players to get their ping",
            category = {COMMANDS}
    )
    public static boolean commandPing = true;

    @CarpetRule(
            desc = "Enables /gmc command to switch into creative mode",
            category = {COMMANDS, CREATIVE}
    )
    public static boolean commandGMC = false;

    @CarpetRule(
            desc = "Enables /gms command to switch into survival mode",
            category = {COMMANDS, CREATIVE}
    )
    public static boolean commandGMS = false;

    @CarpetRule(
            desc = "Explosions won't destroy blocks",
            category = {TNT}
    )
    public static boolean explosionNoBlockDamage = false;

    @CarpetRule(
            desc = "Customizable TNT fuse length in ticks",
            category = {CREATIVE, TNT},
            options = {"80", "40", "20", "1"},
            strict = false,
            validator = "validateNonNegativeInt"
    )
    public static int tntFuseLength = 80;

    @CarpetRule(
            desc = "Removes all initial velocity from primed TNT",
            category = {CREATIVE, TNT}
    )
    public static boolean removeTNTVelocity = false;

    @CarpetRule(
            desc = "Sets the horizontal random angle on TNT for debugging of TNT contraptions",
            category = {TNT},
            options = {"-1", "0", "90", "180", "270"},
            strict = false
    )
    public static double hardcodeTNTangle = -1.0D;

    @CarpetRule(
            desc = "Players can always eat cake even when full",
            category = {CREATIVE}
    )
    public static boolean cakeAlwaysEat = false;

    @CarpetRule(
            desc = "Silverfish drop a gravel item when breaking out of a block",
            category = {EXPERIMENTAL, SURVIVAL}
    )
    public static boolean silverFishDropGravel = false;

    @CarpetRule(
            desc = "Falling anvils crush stacked ice blocks into packed ice",
            category = {EXPERIMENTAL, SURVIVAL}
    )
    public static boolean renewablePackedIce = false;

    @CarpetRule(
            desc = "Saplings turn into dead shrubs in hot biomes when no water is nearby",
            category = {FEATURE, SURVIVAL}
    )
    public static boolean desertShrubs = false;

    @CarpetRule(
            desc = "Guardians struck by lightning turn into Elder Guardians",
            category = {EXPERIMENTAL, FEATURE}
    )
    public static boolean renewableElderGuardians = false;

    @CarpetRule(
            desc = "Disables entity-to-player pushing collisions",
            category = {CREATIVE, EXPERIMENTAL}
    )
    public static boolean disablePlayerCollision = false;

    @CarpetRule(
            desc = "Potions are consumed instantly",
            category = {FEATURE, CREATIVE}
    )
    public static boolean instantDrinkPotion = false;

    @CarpetRule(
            desc = "Prevents players from placing bedrock blocks",
            category = {FEATURE}
    )
    public static boolean disableBedrockPlacement = false;

    @CarpetRule(
            desc = "Bedrock drops as an item when broken",
            category = {EXPERIMENTAL}
    )
    public static boolean bedrockDropsAsItem = false;

    @CarpetRule(
            desc = "Customizable scheduled tile tick limit per tick",
            category = {SURVIVAL, CREATIVE},
            options = {"1000", "65536", "1000000"},
            strict = false,
            validator = "validatePositiveInt"
    )
    public static int tileTickLimit = 65536;

    @CarpetRule(
            desc = "Customizable structure block size limit",
            category = {CREATIVE},
            options = {"32", "64", "96", "127"},
            strict = false,
            validator = "validatePositiveInt"
    )
    public static int structureBlockLimit = 32;

    @CarpetRule(
            desc = "Suppresses block neighbor, observer and comparator notifications",
            category = {EXPERIMENTAL, CREATIVE, VASTECH}
    )
    public static boolean totallyNoBlockUpdates = false;

    @CarpetRule(
            desc = "Observers do not cause block updates when pulsing",
            category = {CREATIVE}
    )
    public static boolean observersDoNonUpdate = false;

    @CarpetRule(
            desc = "Prevents spawn chunks from staying loaded",
            category = {CREATIVE}
    )
    public static boolean disableSpawnChunks = false;

    @CarpetRule(
            desc = "Spectators do not load or generate chunks",
            category = {CREATIVE, EXPERIMENTAL}
    )
    public static boolean spectatorsDontLoadChunks = false;

    @CarpetRule(
            desc = "Percentage of players required to sleep to skip the night",
            category = {SURVIVAL},
            options = {"0", "50", "100"},
            strict = false,
            validator = "validateNonNegativeInt"
    )
    public static int sleepingThreshold = 100;

    @CarpetRule(
            desc = "Nearby XP orbs combine into larger orbs",
            category = {CREATIVE, SURVIVAL}
    )
    public static boolean combineXPOrbs = false;

    @CarpetRule(
            desc = "Prevents StackOverflowError update suppressors from crashing the game",
            category = {BUGFIX}
    )
    public static boolean updateSuppressionCrashFix = false;

    @CarpetRule(
            desc = "Logs update suppression tasks as one line instead of a stack trace",
            category = {BUGFIX, VASTECH}
    )
    public static boolean disableUpdateSuppressionLogging = false;

    @CarpetRule(
            desc = "Always sets joining players into survival mode",
            category = {EXPERIMENTAL}
    )
    public static boolean alwaysSetPlayerIntoSurvival = false;

    @CarpetRule(
            desc = "Disables passive mob wandering AI",
            category = {CREATIVE}
    )
    public static boolean disableWandering = false;

    @CarpetRule(
            desc = "Prevents falling entities from trampling farmland",
            category = {EXPERIMENTAL}
    )
    public static boolean farmlandBug = false;

    @CarpetRule(
            desc = "Players killed by charged creepers drop their skull",
            category = {FEATURE, SURVIVAL}
    )
    public static boolean playerSkullsByChargedCreeper = false;

    @CarpetRule(
            desc = "Signs with a number 0-15 on the first line emit comparator signal strength",
            category = {CREATIVE, VASTECH}
    )
    public static boolean signComparatorOutput = false;

    @CarpetRule(
            desc = "Enables /blockinfo command to inspect block state, light, power and tile entities",
            category = {COMMANDS}
    )
    public static boolean commandBlockInfo = true;

    @CarpetRule(
            desc = "Enables /entityinfo command to inspect entities",
            category = {COMMANDS}
    )
    public static boolean commandEntityInfo = true;

    @CarpetRule(
            desc = "Enables /loadedchunks command to report loaded chunk counts",
            category = {COMMANDS}
    )
    public static boolean commandLoadedChunks = true;

    @CarpetRule(
            desc = "Enables /autosave command to check ticks until the next autosave",
            category = {COMMANDS}
    )
    public static boolean commandAutosave = true;

    @CarpetRule(
            desc = "Enables /ticktimes command to inspect recent server MSPT and TPS",
            category = {COMMANDS}
    )
    public static boolean commandTicktimes = true;

    @CarpetRule(
            desc = "Enables /fillbiome command to change biomes in an area",
            category = {COMMANDS, CREATIVE}
    )
    public static boolean commandFillBiome = true;

    @CarpetRule(
            desc = "Enables /grow command to apply growth/bonemeal ticks to a block",
            category = {COMMANDS, CREATIVE}
    )
    public static boolean commandGrow = true;

    @CarpetRule(
            desc = "Enables /enderchest command to open your ender chest anywhere",
            category = {COMMANDS, EXPERIMENTAL}
    )
    public static boolean commandEnderchest = false;

    @CarpetRule(
            desc = "Enables /waypoint command to save and teleport to named locations",
            category = {COMMANDS}
    )
    public static boolean commandWaypoint = true;

    @CarpetRule(
            desc = "Enables /spawn command to inspect mobcaps and spawned entities",
            category = {COMMANDS}
    )
    public static boolean commandSpawn = true;

    @CarpetRule(
            desc = "Enables /lifetime entity lifetime tracking and statistics",
            category = {COMMANDS, KISDE},
            options = {"true", "false", "ops", "0", "1", "2", "3", "4"},
            validator = "validateCommandPermission"
    )
    public static String commandLifeTime = "true";

    @CarpetRule(
            desc = "Enables WorldEdit commands (//wand, //set, //copy, //paste, //undo, etc.) in singleplayer",
            category = {COMMANDS, CREATIVE}
    )
    public static boolean worldEdit = false;

    @CarpetRule(
            desc = "Preserves item frame attachments when WorldEdit copies or moves entities.",
            category = {CREATIVE, BUGFIX, KISDE}
    )
    public static boolean worldEditItemFrameFix = false;

    @CarpetRule(
            desc = "Enables /unload command to inspect or queue chunk unloads",
            category = {COMMANDS}
    )
    public static boolean commandUnload = true;

    @CarpetRule(
            desc = "Enables /perimeterinfo command to scan for spawnable spots around a position",
            category = {COMMANDS}
    )
    public static boolean commandPerimeterInfo = true;

    @CarpetRule(
            desc = "Enables /c and /s camera mode shortcuts",
            category = {COMMANDS}
    )
    public static boolean commandCameramode = true;

    @CarpetRule(
            desc = "Restores player position when returning from /c camera mode with /s",
            category = {COMMANDS, SURVIVAL}
    )
    public static boolean cameraModeRestoreLocation = true;

    @CarpetRule(
            desc = "Enables /removeentity command to remove matched non-player entities",
            category = {COMMANDS, CREATIVE}
    )
    public static boolean commandRemoveEntity = true;

    @CarpetRule(
            name = "commandDig-All",
            desc = "Enables /dig-all to display total recorded blocks mined",
            category = {COMMANDS, KISDE}
    )
    public static boolean commandDigAll = false;

    @CarpetRule(
            desc = "Ctrl+Q on crafting output drops the entire crafted stack",
            category = {BUGFIX, SURVIVAL}
    )
    public static boolean ctrlQCraftingFix = false;

    @CarpetRule(
            desc = "Sneaking while breaking blocks sends drops to your inventory; requires /subscribe carefulBreak",
            category = {FEATURE, SURVIVAL}
    )
    public static boolean carefulBreak = false;

    @CarpetRule(
            desc = "Respawned Ender Dragons drop a new Dragon Egg on death",
            category = {EXPERIMENTAL, FEATURE}
    )
    public static boolean renewableDragonEggs = false;

    @CarpetRule(
            desc = "Arrows and projectiles break Chorus Flowers on impact",
            category = {FEATURE, SURVIVAL}
    )
    public static boolean chorusFruitShootable = false;

    @CarpetRule(
            desc = "Customizable village door deregistration time in ticks",
            category = {CREATIVE},
            options = {"1200", "600", "2400"},
            strict = false,
            validator = "validatePositiveInt"
    )
    public static int doorDeregistrationTime = 1200;

    @CarpetRule(
            desc = "Allows placing blocks inside entities in any gamemode",
            category = {CREATIVE}
    )
    public static boolean ignoreEntityWhenPlacing = false;

    @CarpetRule(
            desc = "Shulkers can respawn inside End Cities",
            category = {FEATURE, EXPERIMENTAL}
    )
    public static boolean shulkerSpawningInEndCities = false;

    @CarpetRule(
            desc = "Husks spawn inside Desert Temples",
            category = {FEATURE, EXPERIMENTAL}
    )
    public static boolean huskSpawningInTemples = false;

    @CarpetRule(
            desc = "Sets scheduledUpdatesAreImmediate to true on all worlds so repeaters, comparators, observers and similar components update instantly",
            category = {CREATIVE},
            validator = "validateInstantScheduling"
    )
    public static boolean instantScheduling = false;

    @CarpetRule(
            desc = "Enables iron golem population cap in villages",
            category = {CREATIVE}
    )
    public static boolean golemCap = true;

    @CarpetRule(
            desc = "Allows summoning natural lightning bolts with /summon lightning_bolt",
            category = {CREATIVE}
    )
    public static boolean summonNaturalLightning = false;

    @CarpetRule(
            desc = "Prevents suffocation when teleporting through Nether portals",
            category = {BUGFIX}
    )
    public static boolean portalSuffocationFix = false;

    @CarpetRule(
            desc = "Disables village golem swimming AI bug",
            category = {CREATIVE, BUGFIX}
    )
    public static boolean golemSwimFix = false;

    @CarpetRule(
            desc = "Enables /player command to spawn and control fake players",
            category = {COMMANDS}
    )
    public static boolean commandPlayer = true;

    @CarpetRule(
            desc = "Toggle whether fake players take fall damage",
            category = {CREATIVE, KISDE}
    )
    public static boolean fakePlayerFallDamage = true;

    @CarpetRule(
            desc = "Drops fake player inventories on /player kill or /kill, even with keepInventory",
            category = {FEATURE, KISDE}
    )
    public static boolean fakePlayerDropInventoryOnKill = false;

    @CarpetRule(
            desc = "Removes skins from fake players to avoid Mojang API lookups",
            category = {FEATURE}
    )
    public static boolean removeFakePlayerSkins = false;

    @CarpetRule(
            desc = "Enables /chunk command to inspect and manage chunks",
            category = {COMMANDS}
    )
    public static boolean commandChunk = true;

    @CarpetRule(
            desc = "Enables /lagspike command for manually induced lag spikes",
            category = {COMMANDS}
    )
    public static boolean commandLagspike = false;

    @CarpetRule(
            desc = "Enables /light command to inspect and refresh block/sky light",
            category = {COMMANDS}
    )
    public static boolean commandLight = true;

    @CarpetRule(
            desc = "Enables /profile command to profile server tick performance",
            category = {COMMANDS}
    )
    public static boolean commandProfile = true;

    @CarpetRule(
            desc = "Enables /log command to display TPS, MSPT and mobcaps in the HUD",
            category = {COMMANDS}
    )
    public static boolean commandLog = true;

    @CarpetRule(
            desc = "Enables /view <inv|echest> <player> to inspect inventories",
            category = {COMMANDS, EXPERIMENTAL}
    )
    public static boolean commandInventory = false;

    @CarpetRule(
            desc = "Enables /village command to query village information",
            category = {COMMANDS}
    )
    public static boolean commandVillage = true;

    @CarpetRule(
            desc = "Enables /golem command to query iron golem counts",
            category = {COMMANDS, CREATIVE}
    )
    public static boolean golemCounter = true;

    @CarpetRule(
            desc = "Enables /repopulate command to repopulate chunks",
            category = {COMMANDS}
    )
    public static boolean commandRepopulate = false;

    @CarpetRule(
            desc = "Enables /rng command to inspect world seed and chunk RNG",
            category = {COMMANDS}
    )
    public static boolean commandRNG = true;

    @CarpetRule(
            desc = "Enables /structure command to inspect nearby structures",
            category = {COMMANDS}
    )
    public static boolean commandStructure = true;

    @CarpetRule(
            desc = "Enables /tickingarea command to keep chunks loaded",
            category = {COMMANDS, CREATIVE, EXPERIMENTAL}
    )
    public static boolean tickingAreas = false;

    @CarpetRule(
            desc = "Enables /scoreboardPublic for non-OP scoreboard display toggling",
            category = {COMMANDS}
    )
    public static boolean commandPublicScoreboard = true;

    @CarpetRule(
            desc = "Enables /sb command to display scoreboard statistics",
            category = {COMMANDS, SURVIVAL}
    )
    public static boolean scoreboardStats = false;

    @CarpetRule(
            desc = "Enables /cluster command for hash-cluster calculations",
            category = {COMMANDS, CREATIVE, VASTECH}
    )
    public static boolean commandCluster = false;

    @CarpetRule(
            desc = "Enables /lazychunkbehavior command",
            category = {COMMANDS}
    )
    public static boolean commandLazyChunkBehavior = false;

    @CarpetRule(
            desc = "Enables OP-only /controlplayer <name|stop> for fake players",
            category = {COMMANDS, KISDE}
    )
    public static boolean commandControlPlayer = false;

    @CarpetRule(
            desc = "Sets BlockFalling.fallInstantly to true, making falling blocks fall instantly",
            category = {CREATIVE},
            validator = "validateInstantFallingFlag"
    )
    public static boolean instantFallingFlag = false;

    @CarpetRule(
            desc = "Emerald ore receiving a block update throws a StackOverflowError, simulating an update suppressor",
            category = {CREATIVE}
    )
    public static boolean oreUpdateSuppressor = false;

    @CarpetRule(
            desc = "Disables players in /c spectator mode from spectating other players",
            category = {COMMANDS}
    )
    public static boolean cameraModeDisableSpectatePlayers = false;

    @CarpetRule(
            desc = "Restricts using /c in survival mode while falling, burning, or in danger",
            category = {COMMANDS, SURVIVAL}
    )
    public static boolean cameraModeSurvivalRestrictions = false;

    @CarpetRule(
            desc = "Allows /tp to teleport players across dimensions",
            category = {CREATIVE}
    )
    public static boolean tpAcrossDimensions = true;

    @CarpetRule(
            desc = "Sets the TNT explosion raycast random value (-1 for vanilla random)",
            category = {TNT},
            options = {"-1", "0", "0.5", "1"},
            strict = false
    )
    public static double tntRandomRange = -1.0D;

    @CarpetRule(
            desc = "Enables adjustable random angle behavior for primed TNT",
            category = {TNT}
    )
    public static boolean TNTAdjustableRandomAngle = false;

    @CarpetRule(
            desc = "Merges stationary primed TNT entities with the same fuse",
            category = {TNT}
    )
    public static boolean mergeTNT = false;

    @CarpetRule(
            desc = "Limits entity-to-entity collisions per tick (0 = vanilla unlimited)",
            category = {EXPERIMENTAL},
            options = {"0", "1", "8", "20"},
            strict = false,
            validator = "validateNonNegativeInt"
    )
    public static int maxEntityCollisions = 0;

    @CarpetRule(
            desc = "Disables the NBT packet size limit that causes book banning",
            category = {BUGFIX}
    )
    public static boolean disableBookBan = false;

    @CarpetRule(
            desc = "Removes the 30-second keep-alive connection timeout on LAN",
            category = {BUGFIX}
    )
    public static boolean removeConnectionTimeout = false;

    @CarpetRule(
            desc = "Keeps Nether and End dimensions ticking even when no players are inside",
            category = {FEATURE}
    )
    public static boolean dimensionLoading = false;

    @CarpetRule(
            desc = "Freezes village door and structure updates",
            category = {CREATIVE}
    )
    public static boolean freezeVillageChanges = false;

    @CarpetRule(
            desc = "Suppresses block added and break callbacks during block replacement",
            category = {EXPERIMENTAL, CREATIVE, VASTECH}
    )
    public static boolean disableBlockSelfChecks = false;

    @CarpetRule(
            desc = "Converts ClassCastException in suppression-guarded block updates into suppression exceptions",
            category = {BUGFIX, VASTECH}
    )
    public static boolean castSuppressorCrashFix = false;

    @CarpetRule(
            desc = "Permanent fires on netherrack/magma do not schedule random updates",
            category = {EXPERIMENTAL}
    )
    public static boolean calmNetherFires = false;

    @CarpetRule(
            desc = "Prevents mounting animals when holding their breeding food",
            category = {BUGFIX}
    )
    public static boolean breedingMountingDisabled = false;

    @CarpetRule(
            desc = "Redstone dust visually and functionally connects to redstone ore",
            category = {EXPERIMENTAL, FEATURE}
    )
    public static boolean redstoneOreRedirectsDust = false;

    @CarpetRule(
            desc = "Restores 1.8 piston double retraction behavior",
            category = {EXPERIMENTAL}
    )
    public static boolean doubleRetraction = false;

    @CarpetRule(
            desc = "Extends quasi-connectivity range for pistons and dispensers",
            category = {EXPERIMENTAL}
    )
    public static boolean extendedConnectivity = false;

    @CarpetRule(
            desc = "Glazed terracotta behind a repeater multiplies its delay",
            category = {EXPERIMENTAL, CREATIVE}
    )
    public static boolean repeaterPoweredTerracotta = false;

    @CarpetRule(
            desc = "Displays active mob AI tasks in their custom nametag",
            category = {CREATIVE}
    )
    public static boolean displayMobAI = false;

    @CarpetRule(
            desc = "Combines potion durations when drinking multiple potions, capped in gameticks (0 = off)",
            category = {FEATURE},
            options = {"0", "12000", "72000"},
            strict = false,
            validator = "validateNonNegativeInt"
    )
    public static int combinePotionDuration = 0;

    @CarpetRule(
            desc = "Fixes elytra deployment check on the server",
            category = {BUGFIX}
    )
    public static boolean elytraCheckFix = false;

    @CarpetRule(
            desc = "Villagers drop their inventory items when killed",
            category = {BUGFIX}
    )
    public static boolean villagerInventoryDropFix = false;

    @CarpetRule(
            desc = "Fixes dismount behavior that leads to ghost riders",
            category = {BUGFIX}
    )
    public static boolean dismountFix = false;

    @CarpetRule(
            desc = "Updates the /log HUD tab footer every gametick instead of every second",
            category = {EXPERIMENTAL}
    )
    public static boolean updateTabEveryGametick = false;

    @CarpetRule(
            desc = "Saves and reloads active fake players across singleplayer world restarts",
            category = {FEATURE}
    )
    public static boolean reloadFakePlayers = false;

    @CarpetRule(
            desc = "Fake players record statistics in the world",
            category = {FEATURE}
    )
    public static boolean fakePlayerStats = false;

    @CarpetRule(
            desc = "Prevents item frame duplication when broken by pistons/explosions",
            category = {BUGFIX}
    )
    public static boolean duplicationFixItemFrame = false;

    @CarpetRule(
            desc = "Prevents moving TNT duplication with pistons",
            category = {BUGFIX}
    )
    public static boolean duplicationFixMovingTNT = false;

    @CarpetRule(
            desc = "Prevents moving rail duplication with pistons",
            category = {BUGFIX}
    )
    public static boolean duplicationFixMovingRail = false;

    @CarpetRule(
            desc = "Pumpkins and fence gates can be placed in mid air",
            category = {CREATIVE, SURVIVAL}
    )
    public static boolean relaxedBlockPlacement = false;

    @CarpetRule(
            desc = "Transparent observers, TNT and redstone blocks. May cause lighting artifacts",
            category = {CREATIVE},
            validator = "validateFlyingMachineTransparent"
    )
    public static boolean flyingMachineTransparent = false;

    @CarpetRule(
            desc = "Observer delays depend on stained hardened clay aka terracotta on which they are placed",
            category = {EXPERIMENTAL, FEATURE}
    )
    public static boolean observerPoweredTerracotta = false;

    @CarpetRule(
            desc = "Preserves the powered metadata bit when placing observers with commands",
            category = {CREATIVE}
    )
    public static boolean setBlockCanPlaceLitObservers = false;

    @CarpetRule(
            desc = "Standing signs on emerald blocks display received redstone power",
            category = {CREATIVE, FEATURE}
    )
    public static boolean signComparatorDisplay = false;

    @CarpetRule(
            desc = "Sponge responds to random ticks (dries in sunlight, wets near water/rain)",
            category = {EXPERIMENTAL, FEATURE},
            validator = "validateSpongeRandom"
    )
    public static boolean spongeRandom = false;

    @CarpetRule(
            name = "noteBlockImitationOf1.13",
            desc = "Note blocks have update capabilities behaviour from 1.13",
            category = {EXPERIMENTAL}
    )
    public static boolean noteBlockImitationOf1_13 = false;

    @CarpetRule(
            desc = "Fixes block states in F3 debug mode not updating for hoppers, droppers and dispensers",
            category = {BUGFIX}
    )
    public static boolean blockStateSyncing = false;

    @CarpetRule(
            name = "1.8Spawning",
            desc = "Using old 1.8 spawning rules: always 4 mobs per pack and honoring entity collisions while spawning",
            category = {EXPERIMENTAL}
    )
    public static boolean _1_8Spawning = false;

    @CarpetRule(
            desc = "Skips spawning in worlds with no eligible chunks and immediately removes mobs that would despawn",
            category = {OPTIMIZATIONS}
    )
    public static boolean optimizedDespawnRange = false;

    @CarpetRule(
            desc = "Structure blocks remove entities in the bounding box when load entity option is enabled",
            category = {CREATIVE}
    )
    public static boolean structuresReplaceEntities = false;

    @CarpetRule(
            desc = "Disables snow, ice and lightning in nether and end for stable LCG",
            category = {EXPERIMENTAL}
    )
    public static boolean enableStableLCGNetherEnd = false;

    @CarpetRule(
            desc = "Sends invisible duplicate UUID entities to clients",
            category = {EXPERIMENTAL}
    )
    public static boolean sendDuplicateEntitiesToClients = false;

    @CarpetRule(
            desc = "Fixes item desynchs when transferring items",
            category = {BUGFIX}
    )
    public static boolean itemDesynchFix = false;

    @CarpetRule(
            desc = "Fixes the speed loss on entities after reload",
            category = {BUGFIX}
    )
    public static boolean reloadEntitySpeedlossFix = false;

    @CarpetRule(
            desc = "Fixes duplication of items when using gravity blocks through portals",
            category = {BUGFIX}
    )
    public static boolean duplicationFixGravityBlocks = false;

    @CarpetRule(
            desc = "Fixes duplication of carpets when pushed by pistons",
            category = {BUGFIX}
    )
    public static boolean duplicationFixMovingCarpets = false;

    @CarpetRule(
            desc = "Fixes duplication of blocks when using update suppression",
            category = {BUGFIX}
    )
    public static boolean duplicationFixUpdateSuppression = false;

    @CarpetRule(
            desc = "Fixes duplication of items when entities enter end portals and die the same time",
            category = {BUGFIX}
    )
    public static boolean duplicationFixPortalEntitys = false;

    @CarpetRule(
            desc = "Changes villager ticking rate. Set 0 for default 70-119 rate",
            category = {EXPERIMENTAL},
            options = {"0", "70", "120"},
            strict = false,
            validator = "validateNonNegativeInt"
    )
    public static int villagerTickingRate = 0;

    @CarpetRule(
            desc = "Delays the first door check of villagers instead of running instantly",
            category = {OPTIMIZATIONS}
    )
    public static boolean villagersRandomStart = false;

    @CarpetRule(
            desc = "Use alternate RNG to prevent RNG manipulation of golem spawns",
            category = {EXPERIMENTAL}
    )
    public static boolean golemRNG = false;

    @CarpetRule(
            desc = "Elytras can be traded by Leatherworker villagers",
            category = {FEATURE, SURVIVAL}
    )
    public static boolean elytraTradable = false;

    @CarpetRule(
            desc = "Fixes player position truncation causing chunks to load with one block offset to chunk borders",
            category = {BUGFIX}
    )
    public static boolean playerChunkLoadingFix = false;

    @CarpetRule(
            desc = "Cactus in dispensers rotates blocks",
            category = {EXPERIMENTAL, FEATURE}
    )
    public static boolean rotatorBlock = false;

    @CarpetRule(
            desc = "Water bottles in dispensers fill with water when dispensed with water in front",
            category = {EXPERIMENTAL, FEATURE}
    )
    public static boolean dispenserWaterBottle = false;

    @CarpetRule(
            desc = "Minecarts can be filled with hoppers, chests, TNT and furnaces by dispensers",
            category = {EXPERIMENTAL, FEATURE}
    )
    public static boolean dispenserMinecartFiller = false;

    @CarpetRule(
            desc = "Allows empty shulker boxes to stack in the player inventory",
            category = {FEATURE, SURVIVAL}
    )
    public static boolean stackableShulkersPlayerInventory = false;

    @CarpetRule(
            desc = "Fixes duplication of items when players drop items on the ground and log out at the same time",
            category = {BUGFIX}
    )
    public static boolean duplicationFixLogout = false;

    @CarpetRule(
            desc = "Fixes duplication of entities when players log out riding entities in unloaded chunks",
            category = {BUGFIX}
    )
    public static boolean duplicationFixRidingEntitys = false;

    @CarpetRule(
            desc = "A limiter for updates happening on the main thread to prevent crashes on instant tile tick (0 = off)",
            category = {BUGFIX},
            options = {"0", "1000", "10000"},
            strict = false,
            validator = "validateNonNegativeInt"
    )
    public static int limitITTupdates = 0;

    @CarpetRule(
            desc = "Fixes players turning invisible when dying or using portals (MC-92916)",
            category = {BUGFIX}
    )
    public static boolean playersTurningInvisibleFix = false;

    @CarpetRule(
            desc = "Fixes minecarts and boats not tracking properly when players ride them",
            category = {BUGFIX}
    )
    public static boolean entityTrackerFix = false;

    @CarpetRule(
            desc = "Sets the length of the villager door-check queue (default 64)",
            category = {EXPERIMENTAL},
            options = {"64", "256", "1024"},
            strict = false,
            validator = "validateNonNegativeInt"
    )
    public static int villagerQueueLength = 64;

    @CarpetRule(
            desc = "Disables the village door ticking queue so all queued villager positions process every tick",
            category = {EXPERIMENTAL}
    )
    public static boolean disableVillagerQueue = false;

    @CarpetRule(
            desc = "Fixes double tile tick scheduling",
            category = {BUGFIX}
    )
    public static boolean doubleTileTickSchedulingFix = false;

    @CarpetRule(
            desc = "Optimizes tile entity removal from the world using identity set lookups",
            category = {OPTIMIZATIONS}
    )
    public static boolean optimizedTileEntityRemoval = false;

    @CarpetRule(
            desc = "Beacons send out async block updates when powered",
            category = {EXPERIMENTAL}
    )
    public static boolean asyncBeaconUpdates = false;

    @CarpetRule(
            desc = "Fixes ender pearl bugs removing them when players relog, similar to 1.15",
            category = {BUGFIX}
    )
    public static boolean fixedPearlBugs = false;

    @CarpetRule(
            desc = "When true, the game acts as if a permaloader is running and keeps loaded chunks from unloading",
            category = {CREATIVE, EXPERIMENTAL}
    )
    public static boolean simulatePermaloader = false;

    @CarpetRule(
            desc = "Structure bounding boxes (i.e. witch huts) will generate and serialize accurately",
            category = {BUGFIX}
    )
    public static boolean boundingBoxFix = false;

    @CarpetRule(
            desc = "Turning nether fortress RNG manipulation on or off",
            category = {EXPERIMENTAL}
    )
    public static boolean netherRNG = false;

    @CarpetRule(
            desc = "Turning end city RNG manipulation on or off",
            category = {EXPERIMENTAL}
    )
    public static boolean endRNG = false;

    @CarpetRule(
            desc = "Optimizes TNT movement when using cannons by caching identical consecutive movement",
            category = {OPTIMIZATIONS, TNT}
    )
    public static boolean TNTmovementOptimization = false;

    @CarpetRule(
            desc = "Optimizes falling block entity movement when using cannons by caching identical consecutive movement",
            category = {OPTIMIZATIONS}
    )
    public static boolean fallingMovementOptimization = false;

    @CarpetRule(
            desc = "Droppers pointing into a crafting table auto-craft recipes from their 3x3 inventory",
            category = {EXPERIMENTAL, FEATURE}
    )
    public static boolean autoCraftingDropper = false;

    @CarpetRule(
            desc = "Changes the view distance of the integrated server (0 = use client setting, 2-32)",
            category = {CREATIVE},
            options = {"0", "12", "16", "32"},
            strict = false,
            validator = "validateViewDistance"
    )
    public static int viewDistance = 0;

    @CarpetRule(
            desc = "Edge cases are as frequent as common cases, for testing only",
            category = {EXPERIMENTAL}
    )
    public static boolean extremeBehaviours = false;

    private static final Map<String, ParsedRule> RULES_BY_LOWER = new LinkedHashMap<>();
    private static volatile boolean locked = false;
    private static volatile Path activeConfFile = null;

    static {
        for (Field field : SingleplayerCarpetSettings.class.getDeclaredFields()) {
            CarpetRule annotation = field.getAnnotation(CarpetRule.class);
            if (annotation != null) {
                ParsedRule rule = new ParsedRule(field, annotation);
                RULES_BY_LOWER.put(rule.name.toLowerCase(Locale.ENGLISH), rule);
            }
        }
    }

    private SingleplayerCarpetSettings() {
    }

    @SuppressWarnings("unused")
    private static boolean validateCommandPermission(String value) {
        if (value == null) {
            return false;
        }
        String lower = value.toLowerCase(Locale.ENGLISH);
        return "true".equals(lower) || "false".equals(lower) || "ops".equals(lower)
                || "0".equals(lower) || "1".equals(lower) || "2".equals(lower)
                || "3".equals(lower) || "4".equals(lower);
    }

    @SuppressWarnings("unused")
    private static boolean validateNonNegativeInt(String value) {
        try {
            return Integer.parseInt(value) >= 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    @SuppressWarnings("unused")
    private static boolean validatePositiveInt(String value) {
        try {
            return Integer.parseInt(value) >= 1;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    @SuppressWarnings("unused")
    private static boolean validateInstantFallingFlag(String value) {
        if (!"true".equalsIgnoreCase(value) && !"false".equalsIgnoreCase(value)) {
            return false;
        }
        FallingBlock.fallImmediately = Boolean.parseBoolean(value);
        return true;
    }

    @SuppressWarnings("unused")
    private static boolean validateInstantScheduling(String value) {
        if (!"true".equalsIgnoreCase(value) && !"false".equalsIgnoreCase(value)) {
            return false;
        }
        applyInstantScheduling(Boolean.parseBoolean(value));
        return true;
    }

    public static void applyInstantScheduling(boolean immediate) {
        MinecraftServer server = SingleplayerCarpetServer.getActiveServer();
        if (server == null || server.worlds == null) {
            return;
        }
        for (ServerWorld world : server.worlds) {
            if (world != null) {
                ((WorldScheduleAccessor) world).kisde$setScheduledUpdatesAreImmediate(immediate);
            }
        }
    }

    @SuppressWarnings("unused")
    private static boolean validateFlyingMachineTransparent(String value) {
        if (!"true".equalsIgnoreCase(value) && !"false".equalsIgnoreCase(value)) {
            return false;
        }
        applyFlyingMachineTransparent(Boolean.parseBoolean(value));
        return true;
    }

    @SuppressWarnings("unused")
    private static boolean validateSpongeRandom(String value) {
        if (!"true".equalsIgnoreCase(value) && !"false".equalsIgnoreCase(value)) {
            return false;
        }
        applySpongeRandom(Boolean.parseBoolean(value));
        return true;
    }

    @SuppressWarnings("unused")
    private static boolean validateViewDistance(String value) {
        try {
            int parsed = Integer.parseInt(value);
            if (parsed < 0 || parsed > 32) {
                return false;
            }
            if (parsed >= 2 && SingleplayerCarpetServer.getActiveServer() != null
                    && SingleplayerCarpetServer.getActiveServer().getPlayerManager() != null) {
                SingleplayerCarpetServer.getActiveServer().getPlayerManager().updateViewDistance(parsed);
            }
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private static void applyFlyingMachineTransparent(boolean transparent) {
        if (!Bootstrap.isInitialized()) {
            return;
        }
        int opacity = transparent ? 0 : 255;
        if (Blocks.OBSERVER != null) {
            ((BlockPropertiesInvoker) Blocks.OBSERVER).kisde$setLightOpacity(opacity);
        }
        if (Blocks.REDSTONE_BLOCK != null) {
            ((BlockPropertiesInvoker) Blocks.REDSTONE_BLOCK).kisde$setLightOpacity(opacity);
        }
        if (Blocks.TNT != null) {
            ((BlockPropertiesInvoker) Blocks.TNT).kisde$setLightOpacity(opacity);
        }
    }

    private static void applySpongeRandom(boolean randomTick) {
        if (!Bootstrap.isInitialized()) {
            return;
        }
        if (Blocks.SPONGE != null) {
            ((BlockPropertiesInvoker) Blocks.SPONGE).kisde$setTickRandomly(randomTick);
        }
    }

    public static boolean isLocked() {
        return locked;
    }

    public static Path getActiveConfFile() {
        return activeConfFile;
    }

    public static ParsedRule getRule(String name) {
        if (name == null) {
            return null;
        }
        return RULES_BY_LOWER.get(name.toLowerCase(Locale.ENGLISH));
    }

    public static boolean hasRule(String name) {
        return getRule(name) != null;
    }

    public static Collection<ParsedRule> getAllRules() {
        return Collections.unmodifiableCollection(RULES_BY_LOWER.values());
    }

    public static List<ParsedRule> findNonDefault() {
        List<ParsedRule> result = new ArrayList<>();
        for (ParsedRule rule : RULES_BY_LOWER.values()) {
            if (!rule.isDefault()) {
                result.add(rule);
            }
        }
        return result;
    }

    public static List<ParsedRule> findByCategory(String tag) {
        if (tag == null || tag.isEmpty()) {
            return new ArrayList<>(RULES_BY_LOWER.values());
        }
        List<ParsedRule> result = new ArrayList<>();
        for (ParsedRule rule : RULES_BY_LOWER.values()) {
            if (rule.hasCategory(tag)) {
                result.add(rule);
            }
        }
        return result;
    }

    public static List<ParsedRule> findStartupOverrides() throws IOException {
        if (activeConfFile == null) {
            return Collections.emptyList();
        }
        CarpetConfigFile.ConfData data = CarpetConfigFile.read(activeConfFile);
        List<ParsedRule> result = new ArrayList<>();
        for (String key : data.rules.keySet()) {
            ParsedRule rule = getRule(key);
            if (rule != null && !result.contains(rule)) {
                result.add(rule);
            }
        }
        return result;
    }

    public static boolean set(String name, String value) {
        ParsedRule rule = getRule(name);
        boolean ok = rule != null && rule.set(value);
        if (ok) {
            CarpetClientConfigBridge.syncAll();
        }
        return ok;
    }

    public static boolean setDefault(String name, String value) throws IOException {
        if (locked) {
            throw new IOException("carpet.conf is locked");
        }
        ParsedRule rule = getRule(name);
        if (rule == null || !rule.set(value)) {
            return false;
        }
        CarpetClientConfigBridge.syncAll();
        if (activeConfFile != null) {
            CarpetConfigFile.writeRule(activeConfFile, rule.name, rule.getAsString());
        }
        return true;
    }

    public static boolean removeDefault(String name) throws IOException {
        if (locked) {
            throw new IOException("carpet.conf is locked");
        }
        ParsedRule rule = getRule(name);
        if (rule == null) {
            return false;
        }
        rule.resetToDefault();
        CarpetClientConfigBridge.syncAll();
        if (activeConfFile != null) {
            CarpetConfigFile.writeRule(activeConfFile, rule.name, null);
        }
        return true;
    }

    public static void resetToVanilla() {
        for (ParsedRule rule : RULES_BY_LOWER.values()) {
            rule.resetToDefault();
        }
        FallingBlock.fallImmediately = false;
        applyInstantScheduling(false);
        applyFlyingMachineTransparent(false);
        applySpongeRandom(false);
        CarpetClientConfigBridge.resetDefaults();
    }

    public static void loadFromConf(Path confFile) throws IOException {
        resetToVanilla();
        activeConfFile = confFile;
        locked = false;
        if (confFile == null) {
            return;
        }
        CarpetConfigFile.ConfData data = CarpetConfigFile.read(confFile);
        locked = data.locked;
        for (Map.Entry<String, String> entry : data.rules.entrySet()) {
            ParsedRule rule = getRule(entry.getKey());
            if (rule != null) {
                rule.set(entry.getValue());
            }
        }
        CarpetClientConfigBridge.syncAll();
    }

    public static void resetAndClear() {
        resetToVanilla();
        locked = false;
        activeConfFile = null;
    }

    public static boolean isActiveForWorld(World world) {
        if (world == null) {
            return false;
        }
        if (!world.isClient) {
            return SingleplayerCarpetServer.isActiveFor(world.getServer());
        }
        return SingleplayerCarpetServer.isActiveForClient();
    }

    public static boolean isActiveForServerWorld(World world) {
        return world != null && !world.isClient && SingleplayerCarpetServer.isActiveFor(world.getServer());
    }

    public static boolean isActiveForClient() {
        return SingleplayerCarpetServer.isActiveForClient();
    }

    public static boolean commandPermitted(String ruleName, CommandSource sender) {
        ParsedRule rule = getRule(ruleName);
        if (rule == null) {
            return false;
        }
        String value = rule.getAsString().toLowerCase(Locale.ENGLISH);
        if ("false".equals(value)) {
            return false;
        }
        if ("true".equals(value)) {
            return true;
        }
        if ("ops".equals(value)) {
            return sender.canUseCommand(2, rule.name);
        }
        try {
            int level = Integer.parseInt(value);
            return sender.canUseCommand(level, rule.name);
        } catch (NumberFormatException ignored) {
            return false;
        }
    }

    public static boolean ignoresPortal(Entity entity) {
        if (!(entity instanceof PlayerEntity)) {
            return false;
        }
        PlayerEntity player = (PlayerEntity) entity;
        return isActiveForWorld(player.world)
                && creativeNoClipNoPortals
                && player.isCreative()
                && player.abilities.flying;
    }

    public static boolean hasCreativeNoClipNoEntityCollision(Entity entity) {
        if (!(entity instanceof PlayerEntity)) {
            return false;
        }
        PlayerEntity player = (PlayerEntity) entity;
        return isActiveForWorld(player.world)
                && creativeNoClipNoEntityCollision
                && player.isCreative()
                && player.abilities.flying;
    }
}

package pl.pitruk.ox.managers;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import pl.pitruk.ox.Ox;
import pl.pitruk.ox.configuration.ConfigManager;
import pl.pitruk.ox.configuration.QuestionManager;
import pl.pitruk.ox.utils.MessageUtils;

public class GameManager {

    private final Ox plugin;
    private final ConfigManager configManager;
    private final QuestionManager questionManager;
    private final OxRegionManager regionManager;
    private final ArenaBlockManager arenaBlockManager;
    private final RoundManager roundManager;

    private boolean isRunning = false;
    private World arenaWorld;
    private GameMode gameMode = GameMode.AUTO;

    public enum GameMode {
        AUTO, MANUAL
    }

    public GameManager(Ox plugin, ConfigManager configManager, QuestionManager questionManager,
            OxRegionManager regionManager, ArenaBlockManager arenaBlockManager) {
        this.plugin = plugin;
        this.configManager = configManager;
        this.questionManager = questionManager;
        this.regionManager = regionManager;
        this.arenaBlockManager = arenaBlockManager;
        this.roundManager = new RoundManager(plugin, this, configManager, questionManager, regionManager,
                arenaBlockManager);
    }

    public void startGame(Player starter, GameMode mode) {
        if (isRunning) {
            MessageUtils.sendMessage(starter, configManager.getMessage("game-already-running"));
            return;
        }

        Location spawn = configManager.getSpawnLocation();
        if (spawn == null) {
            MessageUtils.sendMessage(starter, configManager.getMessage("spawn-not-set"));
            return;
        }

        this.arenaWorld = spawn.getWorld();
        this.gameMode = mode;

        // Safe check for regions
        if (!checkRegionsExist()) {
            MessageUtils.sendMessage(starter,
                    "<red>Błąd: Nie znaleziono wymaganych regionów WorldGuard (" +
                            configManager.getRegionYes() + ", " +
                            configManager.getRegionNo() + ", " +
                            configManager.getRegionNone() + ", " +
                            configManager.getRegionFall() + ") w świecie spawnu!");
            return;
        }

        isRunning = true;
        questionManager.resetPool();

        Bukkit.broadcast(MessageUtils.parse(configManager.getMessage("game-started")));

        // Save schematics
        saveArenaSchematics();

        // Start first round
        roundManager.startRound();
    }

    public GameMode getGameMode() {
        return gameMode;
    }

    public void stopGame() {
        if (!isRunning)
            return;

        roundManager.stopRound();

        // Restore arena
        restoreArena();

        isRunning = false;
        Bukkit.broadcast(MessageUtils.parse(configManager.getMessage("game-stopped")));
    }

    public void forceNextRound() {
        if (!isRunning)
            return;

        roundManager.stopRound();
        restoreArena();
        roundManager.startRound();
    }

    private boolean checkRegionsExist() {
        if (arenaWorld == null)
            return false;
        return regionManager.getRegion(arenaWorld, configManager.getRegionYes()) != null &&
                regionManager.getRegion(arenaWorld, configManager.getRegionNo()) != null &&
                regionManager.getRegion(arenaWorld, configManager.getRegionNone()) != null &&
                regionManager.getRegion(arenaWorld, configManager.getRegionFall()) != null;
    }

    private void saveArenaSchematics() {
        arenaBlockManager.saveRegion(arenaWorld, regionManager.getRegion(arenaWorld, configManager.getRegionYes()));
        arenaBlockManager.saveRegion(arenaWorld, regionManager.getRegion(arenaWorld, configManager.getRegionNo()));
        arenaBlockManager.saveRegion(arenaWorld, regionManager.getRegion(arenaWorld, configManager.getRegionNone()));
    }

    private void restoreArena() {
        // Restore order as requested: OX_NONE -> OX_TAK -> OX_NIE
        arenaBlockManager.restoreRegion(arenaWorld, regionManager.getRegion(arenaWorld, configManager.getRegionNone()));
        arenaBlockManager.restoreRegion(arenaWorld, regionManager.getRegion(arenaWorld, configManager.getRegionYes()));
        arenaBlockManager.restoreRegion(arenaWorld, regionManager.getRegion(arenaWorld, configManager.getRegionNo()));
    }

    public int getActivePlayersCount() {
        if (!isRunning || arenaWorld == null)
            return 0;
        String arenaRegionName = configManager.getRegionArena();
        if (regionManager.getRegion(arenaWorld, arenaRegionName) == null)
            return 0;

        int count = 0;
        for (Player p : Bukkit.getOnlinePlayers()) {
            if (p.getWorld().equals(arenaWorld) && regionManager.isPlayerInRegion(p, arenaRegionName)) {
                count++;
            }
        }
        return count;
    }

    public boolean isRunning() {
        return isRunning;
    }

    public World getArenaWorld() {
        return arenaWorld;
    }
}

package pl.pitruk.ox;

import org.bukkit.plugin.java.JavaPlugin;
import pl.pitruk.ox.commands.OxCommand;
import pl.pitruk.ox.configuration.ConfigManager;
import pl.pitruk.ox.configuration.QuestionManager;
import pl.pitruk.ox.managers.ArenaBlockManager;
import pl.pitruk.ox.managers.GameManager;
import pl.pitruk.ox.managers.OxRegionManager;

public final class Ox extends JavaPlugin {

    private ConfigManager configManager;
    private QuestionManager questionManager;
    private OxRegionManager regionManager;
    private ArenaBlockManager arenaBlockManager;
    private GameManager gameManager;

    @Override
    public void onEnable() {
        // Initialize Configuration
        this.configManager = new ConfigManager(this);
        this.questionManager = new QuestionManager(this);

        // Initialize Managers
        this.regionManager = new OxRegionManager();
        this.arenaBlockManager = new ArenaBlockManager(this);
        this.gameManager = new GameManager(this, configManager, questionManager, regionManager, arenaBlockManager);

        // Register Commands
        getCommand("ox").setExecutor(new OxCommand(this, configManager, questionManager, gameManager));

        // Register Placeholders
        if (getServer().getPluginManager().getPlugin("PlaceholderAPI") != null) {
            new pl.pitruk.ox.placeholders.OxPlaceholderExpansion(gameManager).register();
        }

        getLogger().info("Ox Plugin has been enabled!");
    }

    @Override
    public void onDisable() {
        if (gameManager != null) {
            gameManager.stopGame();
        }
        getLogger().info("Ox Plugin has been disabled!");
    }
}

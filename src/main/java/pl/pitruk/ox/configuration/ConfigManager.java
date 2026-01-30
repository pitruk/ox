package pl.pitruk.ox.configuration;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.configuration.file.FileConfiguration;
import pl.pitruk.ox.Ox;
import pl.pitruk.ox.utils.MessageUtils;

public class ConfigManager {

    private final Ox plugin;
    private FileConfiguration config;

    public ConfigManager(Ox plugin) {
        this.plugin = plugin;
        loadConfig();
    }

    public void loadConfig() {
        plugin.saveDefaultConfig();
        plugin.reloadConfig();
        this.config = plugin.getConfig();
    }

    public int getAnswerTime() {
        return config.getInt("times.answer-time", 30);
    }

    public int getWaitAfterNeutralTime() {
        return config.getInt("times.wait-after-neutral", 15);
    }

    public String getBossBarColor() {
        return config.getString("bossbar.color", "BLUE");
    }

    public String getBossBarStyle() {
        return config.getString("bossbar.style", "SOLID");
    }

    public String getBossBarFormat() {
        return config.getString("bossbar.format", "<gradient:blue:cyan>Question: <yellow><message>");
    }

    public String getActionBarFormat() {
        return config.getString("actionbar.format", "<gray>Time left: <green>{time}s");
    }

    public String getActionBarPlayersRemaining() {
        return config.getString("actionbar.players-remaining", "<gray>Players left: <green>{count}");
    }

    public String getTitleYes() {
        return config.getString("title.yes.title", "<green>YES");
    }

    public String getSubtitleYes() {
        return config.getString("title.yes.subtitle", "<gray>Correct answer");
    }

    public String getTitleNo() {
        return config.getString("title.no.title", "<red>NO");
    }

    public String getSubtitleNo() {
        return config.getString("title.no.subtitle", "<gray>Correct answer");
    }

    public String getWinMessage() {
        return config.getString("messages.win", "<green>Player <yellow><player><green> wins! Congratulations!");
    }

    public String getNoWinnerMessage() {
        return config.getString("messages.no-winner", "<red>No one won. Game over.");
    }

    public String getAnswerRevealMessage() {
        return config.getString("messages.answer-reveal", "<green>Correct answer is: <yellow><answer>");
    }

    public String getMessage(String path) {
        return config.getString("messages." + path, "<red>Message not found: " + path);
    }

    public String getRegionYes() {
        return config.getString("regions.yes", "OX_YES");
    }

    public String getRegionNo() {
        return config.getString("regions.no", "OX_NO");
    }

    public String getRegionNone() {
        return config.getString("regions.none", "OX_NONE");
    }

    public String getRegionFall() {
        return config.getString("regions.fall", "OX_FALL");
    }

    public String getRegionArena() {
        return config.getString("regions.arena", "OX_ARENA");
    }

    public Location getSpawnLocation() {
        if (!config.isSet("spawn.world"))
            return null;
        String worldName = config.getString("spawn.world");
        if (worldName == null || Bukkit.getWorld(worldName) == null)
            return null;

        return new Location(
                Bukkit.getWorld(worldName),
                config.getDouble("spawn.x"),
                config.getDouble("spawn.y"),
                config.getDouble("spawn.z"),
                (float) config.getDouble("spawn.yaw"),
                (float) config.getDouble("spawn.pitch"));
    }

    public void setSpawnLocation(Location loc) {
        config.set("spawn.world", loc.getWorld().getName());
        config.set("spawn.x", loc.getX());
        config.set("spawn.y", loc.getY());
        config.set("spawn.z", loc.getZ());
        config.set("spawn.yaw", loc.getYaw());
        config.set("spawn.pitch", loc.getPitch());
        plugin.saveConfig();
    }
}

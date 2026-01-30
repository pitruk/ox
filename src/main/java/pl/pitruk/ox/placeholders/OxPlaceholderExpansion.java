package pl.pitruk.ox.placeholders;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;
import pl.pitruk.ox.managers.GameManager;
import org.jetbrains.annotations.NotNull;

public class OxPlaceholderExpansion extends PlaceholderExpansion {

    private final GameManager gameManager;

    public OxPlaceholderExpansion(GameManager gameManager) {
        this.gameManager = gameManager;
    }

    @Override
    public @NotNull String getIdentifier() {
        return "ox";
    }

    @Override
    public @NotNull String getAuthor() {
        return "Pitruk";
    }

    @Override
    public @NotNull String getVersion() {
        return "1.0";
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public String onRequest(OfflinePlayer player, @NotNull String params) {
        if (params.equalsIgnoreCase("alive")) {
            return String.valueOf(gameManager.getActivePlayersCount());
        }
        return null;
    }
}

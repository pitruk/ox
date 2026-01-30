package pl.pitruk.ox.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import pl.pitruk.ox.Ox;
import pl.pitruk.ox.configuration.ConfigManager;
import pl.pitruk.ox.configuration.QuestionManager;
import pl.pitruk.ox.managers.GameManager;
import pl.pitruk.ox.utils.MessageUtils;

public class OxCommand implements CommandExecutor {

    private final Ox plugin;
    private final ConfigManager configManager;
    private final QuestionManager questionManager;
    private final GameManager gameManager;

    public OxCommand(Ox plugin, ConfigManager configManager, QuestionManager questionManager, GameManager gameManager) {
        this.plugin = plugin;
        this.configManager = configManager;
        this.questionManager = questionManager;
        this.gameManager = gameManager;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label,
            @NotNull String[] args) {
        if (!sender.hasPermission("ox.admin")) {
            MessageUtils.sendMessage(sender, configManager.getMessage("no-permission"));
            return true;
        }

        if (args.length == 0) {
            MessageUtils.sendMessage(sender, "<yellow>Użycie: /ox <start|stop|next|reload|setspawn>");
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "start":
                if (!(sender instanceof Player)) {
                    MessageUtils.sendMessage(sender, configManager.getMessage("only-player"));
                    return true;
                }

                GameManager.GameMode mode = GameManager.GameMode.AUTO;
                if (args.length > 1) {
                    try {
                        mode = GameManager.GameMode.valueOf(args[1].toUpperCase());
                    } catch (IllegalArgumentException e) {
                        MessageUtils.sendMessage(sender, "<red>Niepoprawny tryb! Użyj: auto lub manual.");
                        return true;
                    }
                }

                gameManager.startGame((Player) sender, mode);
                break;
            case "stop":
                gameManager.stopGame();
                break;
            case "next":
                gameManager.forceNextRound();
                MessageUtils.sendMessage(sender, "<green>Wymuszono następną rundę.");
                break;
            case "reload":
                configManager.loadConfig();
                questionManager.loadQuestions();
                MessageUtils.sendMessage(sender, "<green>Przeładowano konfigurację i pytania.");
                break;
            case "setspawn":
                if (!(sender instanceof Player)) {
                    MessageUtils.sendMessage(sender, configManager.getMessage("only-player"));
                    return true;
                }
                configManager.setSpawnLocation(((Player) sender).getLocation());
                MessageUtils.sendMessage(sender, configManager.getMessage("spawn-set"));
                break;
            default:
                MessageUtils.sendMessage(sender,
                        "<yellow>Nieznana komenda. Użycie: /ox <start|stop|next|reload|setspawn>");
                break;
        }
        return true;
    }
}

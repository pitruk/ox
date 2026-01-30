package pl.pitruk.ox.utils;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.command.CommandSender;

import org.bukkit.entity.Player;

import java.util.List;

public class MessageUtils {

    private static final MiniMessage MM = MiniMessage.miniMessage();

    public static Component parse(String message) {
        return MM.deserialize(message);
    }

    public static Component parse(String message, String placeholder, String value) {
        // Clean the key for the tag name (remove < > { })
        String key = placeholder.replace("<", "").replace(">", "").replace("{", "").replace("}", "");

        // If the message uses {key} syntax, replace it with <key> so MiniMessage tag
        // resolver recognizes it
        // This supports both <key> and {key} in config
        String preparedMessage = message.replace(placeholder, "<" + key + ">");

        return MM.deserialize(preparedMessage, Placeholder.parsed(key, value));
    }

    public static void sendMessage(CommandSender sender, String message) {
        if (message != null && !message.isEmpty()) {
            sender.sendMessage(parse(message));
        }
    }

    public static void sendMessage(Player player, String message) {
        if (message != null && !message.isEmpty()) {
            player.sendMessage(parse(message));
        }
    }
}

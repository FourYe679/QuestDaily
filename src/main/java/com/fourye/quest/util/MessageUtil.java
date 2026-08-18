package com.fourye.quest.util;

import org.bukkit.ChatColor;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class MessageUtil {

    public static String colorize(String text) {
        return ChatColor.translateAlternateColorCodes('&', text);
    }

    public static List<String> colorizeList(List<String> lines) {
        List<String> result = new ArrayList<>();
        for (String line : lines) {
            result.add(colorize(line));
        }
        return result;
    }

    public static String replacePlaceholders(String text, Map<String, String> placeholders) {
        String result = text;
        for (Map.Entry<String, String> entry : placeholders.entrySet()) {
            result = result.replace("{" + entry.getKey() + "}", entry.getValue());
        }
        return result;
    }

    public static List<String> replacePlaceholdersInList(List<String> lines, Map<String, String> placeholders) {
        List<String> result = new ArrayList<>();
        for (String line : lines) {
            result.add(replacePlaceholders(line, placeholders));
        }
        return result;
    }
}

package com.fourye.quest.util;

public class TextCenterUtil {

    private static final int CHAT_WIDTH = 40;

    public static String center(String text) {
        int strippedLength = stripColorCodes(text).length();
        if (strippedLength >= CHAT_WIDTH) {
            return text;
        }
        int padding = (CHAT_WIDTH - strippedLength) / 2;
        return " ".repeat(padding) + text;
    }

    private static String stripColorCodes(String text) {
        return text.replaceAll("§[0-9a-fk-or]", "");
    }
}

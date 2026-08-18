package com.fourye.quest.util;

public class ProgressBarUtil {

    private static final char FILLED_CHAR = '█';
    private static final char EMPTY_CHAR = '░';
    private static final String FILLED_COLOR = "§a";
    private static final String EMPTY_COLOR = "§7";
    private static final String BORDER_COLOR = "§f";
    private static final boolean SHOW_BORDER = true;
    private static final boolean SHOW_NUMBERS = true;

    public static String render(int current, int required, int length) {
        if (required <= 0) {
            return buildBar(0, length) + (SHOW_NUMBERS ? " " + current + "/0" : "");
        }

        int filledCount;
        if (current >= required) {
            filledCount = length;
        } else {
            filledCount = (int) Math.ceil((double) current / required * length);
        }
        int emptyCount = length - filledCount;

        String bar = buildBar(filledCount, emptyCount);
        if (SHOW_NUMBERS) {
            bar += " " + current + "/" + required;
        }
        return bar;
    }

    private static String buildBar(int filledCount, int emptyCount) {
        StringBuilder sb = new StringBuilder();
        if (SHOW_BORDER) {
            sb.append(BORDER_COLOR).append("[");
        }
        sb.append(FILLED_COLOR);
        for (int i = 0; i < filledCount; i++) {
            sb.append(FILLED_CHAR);
        }
        sb.append(EMPTY_COLOR);
        for (int i = 0; i < emptyCount; i++) {
            sb.append(EMPTY_CHAR);
        }
        if (SHOW_BORDER) {
            sb.append(BORDER_COLOR).append("]");
        }
        sb.append("§r");
        return sb.toString();
    }
}

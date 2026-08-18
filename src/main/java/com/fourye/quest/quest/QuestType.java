package com.fourye.quest.quest;

public enum QuestType {
    KILL_MOBS("击杀怪物"),
    COLLECT_ITEMS("收集物品"),
    FISH_ITEMS("钓鱼"),
    BREAK_BLOCKS("破坏方块"),
    PLACE_BLOCKS("放置方块"),
    REACH_LOCATION("到达地点"),
    CRAFT_ITEMS("合成物品"),
    ENCHANT_ITEMS("附魔物品"),
    TRADE("与村民交易"),
    EAT_FOOD("进食"),
    TAME_ANIMALS("驯服动物"),
    BREED_ANIMALS("繁殖动物"),
    SMELT_ITEMS("炼制物品"),
    BREW_POTIONS("酿造药水"),
    PLANT_CROPS("种植开垦"),
    WALK_DISTANCE("行走格数");

    private final String displayName;

    QuestType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static QuestType fromString(String name) {
        try {
            return valueOf(name.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Unknown quest type: " + name);
        }
    }
}

package de.lmu.roborally.game.utils;

/**
 * Enum representing the different robots in the game.
 * Each robot has a resource path for its image and a name.
 */
public enum Robots {
    RED("robots/Hammer_Bot.png", "hammer"),
    BLUE("robots/Smash_Bot.png", "smash"),
    GREEN("robots/Spin_Bot.png", "spin"),
    YELLOW("robots/Tank_Bot.png", "tank"),
    PURPLE("robots/Twitch_Bot.png", "twitch"),
    ORANGE("robots/Zoom_Bot.png", "zoom");

    public final String resourcePath;
    public final String name;

    Robots(String resourcePath, String name) {
        this.resourcePath = resourcePath;
        this.name = name;
    }

    @Override
    public String toString() {
        return name;
    }
}

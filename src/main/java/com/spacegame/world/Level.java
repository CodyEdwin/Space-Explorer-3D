package com.spacegame.world;

/**
 * Level class representing a game level
 */
public class Level {
    private int levelNumber;
    
    public Level(int levelNumber) {
        this.levelNumber = levelNumber;
    }
    
    public int getLevelNumber() {
        return levelNumber;
    }
    
    public void setLevelNumber(int levelNumber) {
        this.levelNumber = levelNumber;
    }
}

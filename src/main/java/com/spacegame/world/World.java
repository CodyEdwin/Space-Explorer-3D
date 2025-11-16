package com.spacegame.world;

/**
 * World class representing a game world/universe
 */
public class World {
    private String name;
    private Level currentLevel;
    
    public World(String name) {
        this.name = name;
    }
    
    public void setCurrentLevel(Level level) {
        this.currentLevel = level;
    }
    
    public Level getCurrentLevel() {
        return currentLevel;
    }
    
    public String getName() {
        return name;
    }
}

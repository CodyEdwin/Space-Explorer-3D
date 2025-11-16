package com.spacegame.gameobjects;

import org.joml.Vector3f;

/**
 * Asteroid class representing a space rock
 */
public class Asteroid extends GameObject {
    private String name;
    private Vector3f position;
    private float size;
    private int health;
    private int maxHealth;
    private int damage;
    
    public Asteroid() {
        super("Asteroid");
        this.name = "Asteroid";
        this.position = new Vector3f();
        this.size = 1.0f;
        this.health = 100;
        this.maxHealth = 100;
        this.damage = 50;
    }
    
    public Asteroid(String name) {
        super(name);
        this.name = name;
        this.position = new Vector3f();
        this.size = 1.0f;
        this.health = 100;
        this.maxHealth = 100;
        this.damage = 50;
    }
    
    public void setPosition(Vector3f position) {
        this.position = position;
        super.setPosition(position);
    }
    
    public void setSize(float size) {
        this.size = Math.max(0.1f, size);
    }
    
    public float getSize() {
        return size;
    }
    
    public void setHealth(int health) {
        this.health = Math.max(0, health);
    }
    
    public int getHealth() {
        return health;
    }
    
    public int getMaxHealth() {
        return maxHealth;
    }
    
    public void setMaxHealth(int maxHealth) {
        this.maxHealth = Math.max(1, maxHealth);
    }
    
    public void setDamage(int damage) {
        this.damage = Math.max(0, damage);
    }
    
    public int getDamage() {
        return damage;
    }
    
    public Vector3f getPosition() {
        return position;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
}

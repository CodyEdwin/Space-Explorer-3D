package com.spacegame.gameobjects;

import org.joml.Vector3f;

/**
 * Planet class representing a planetary body
 */
public class Planet extends GameObject {
    private String name;
    private Vector3f position;
    private float radius;
    
    public Planet() {
        super("Planet");
        this.name = "Unnamed Planet";
        this.position = new Vector3f();
        this.radius = 10.0f;
    }
    
    public Planet(String name) {
        super(name);
        this.name = name;
        this.position = new Vector3f();
        this.radius = 10.0f;
    }
    
    public void setPosition(Vector3f position) {
        this.position = position;
        super.setPosition(position);
    }
    
    public void setRadius(float radius) {
        this.radius = radius;
    }
    
    public Vector3f getPosition() {
        return position;
    }
    
    public float getRadius() {
        return radius;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
}

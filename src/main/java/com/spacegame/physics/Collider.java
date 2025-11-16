package com.spacegame.physics;

/**
 * Basic Collider component for collision detection
 */
public class Collider {
    public enum ColliderType {
        SPHERE,
        BOX,
        CAPSULE,
        MESH
    }
    
    private ColliderType type = ColliderType.BOX;
    private float radius = 1.0f;
    private float[] size = {1.0f, 1.0f, 1.0f}; // x, y, z dimensions
    
    public Collider() {}
    
    public Collider(ColliderType type) {
        this.type = type;
    }
    
    public ColliderType getType() { return type; }
    public void setType(ColliderType type) { this.type = type; }
    
    public float getRadius() { return radius; }
    public void setRadius(float radius) { this.radius = radius; }
    
    public float[] getSize() { return size; }
    public void setSize(float[] size) { this.size = size; }
    public void setSize(float x, float y, float z) { 
        this.size[0] = x; this.size[1] = y; this.size[2] = z; 
    }
}

package com.spacegame.physics;

import com.spacegame.util.Logger;
import org.joml.Vector3f;

/**
 * Basic RigidBody component for physics simulation
 */
public class RigidBody {
    private float mass = 1.0f;
    private boolean isStatic = false;
    private float friction = 0.5f;
    private float restitution = 0.5f;
    private Vector3f position = new Vector3f(0, 0, 0);
    private Vector3f rotation = new Vector3f(0, 0, 0);
    private boolean initialized = false;
    
    private static final String LOG_CATEGORY = "RigidBody";
    
    public RigidBody() {}
    
    public RigidBody(float mass) {
        this.mass = mass;
    }
    
    public void initialize() {
        Logger.debug(LOG_CATEGORY, "Initializing rigid body with mass: " + mass);
        initialized = true;
    }
    
    public void update(double deltaTime) {
        if (!initialized) return;
        // TODO: Update physics simulation
    }
    
    public void cleanup() {
        Logger.debug(LOG_CATEGORY, "Cleaning up rigid body");
        initialized = false;
    }
    
    public float getMass() { return mass; }
    public void setMass(float mass) { this.mass = mass; }
    
    public boolean isStatic() { return isStatic; }
    public void setStatic(boolean isStatic) { this.isStatic = isStatic; }
    
    public float getFriction() { return friction; }
    public void setFriction(float friction) { this.friction = friction; }
    
    public float getRestitution() { return restitution; }
    public void setRestitution(float restitution) { this.restitution = restitution; }
    
    public Vector3f getPosition() {
        return position;
    }
    
    public void setPosition(Vector3f position) {
        this.position = position;
    }
    
    public Vector3f getRotation() {
        return rotation;
    }
    
    public void setRotation(Vector3f rotation) {
        this.rotation = rotation;
    }
    
    public boolean isInitialized() {
        return initialized;
    }
}

package com.spacegame.physics;

import com.spacegame.util.Logger;
import com.spacegame.gameobjects.GameObject;
import org.joml.Vector3f;
import java.util.ArrayList;
import java.util.List;

/**
 * Basic PhysicsEngine class
 */
public class PhysicsEngine {
    private Vector3f gravity = new Vector3f(0, -9.81f, 0);
    private float friction = 0.8f;
    private float restitution = 0.3f;
    private List<RigidBody> rigidBodies = new ArrayList<>();
    private boolean initialized = false;
    
    private static final String LOG_CATEGORY = "PhysicsEngine";
    
    public PhysicsEngine() {}
    
    public void initialize() {
        Logger.info(LOG_CATEGORY, "Initializing physics engine");
        initialized = true;
    }
    
    public void setGravity(Vector3f gravity) {
        this.gravity = gravity;
        Logger.debug(LOG_CATEGORY, "Gravity set to: " + gravity);
    }
    
    public void setFriction(float friction) {
        this.friction = friction;
        Logger.debug(LOG_CATEGORY, "Friction set to: " + friction);
    }
    
    public void setRestitution(float restitution) {
        this.restitution = restitution;
        Logger.debug(LOG_CATEGORY, "Restitution set to: " + restitution);
    }
    
    public void addRigidBody(RigidBody rigidBody) {
        if (initialized) {
            rigidBodies.add(rigidBody);
            Logger.debug(LOG_CATEGORY, "Added rigid body to physics engine");
        }
    }
    
    public void removeRigidBody(RigidBody rigidBody) {
        if (initialized) {
            rigidBodies.remove(rigidBody);
            Logger.debug(LOG_CATEGORY, "Removed rigid body from physics engine");
        }
    }
    
    public void applyToGameObject(GameObject gameObject) {
        if (initialized && gameObject.getRigidBody() != null) {
            addRigidBody(gameObject.getRigidBody());
        }
    }
    
    public void update(float deltaTime) {
        if (!initialized) return;
        
        // TODO: Implement physics simulation
        // - Apply gravity
        // - Handle collisions
        // - Update rigid body positions
        // - Apply friction and restitution
    }
    
    public void cleanup() {
        Logger.info(LOG_CATEGORY, "Cleaning up physics engine");
        rigidBodies.clear();
        initialized = false;
    }
    
    public Vector3f getGravity() {
        return gravity;
    }
    
    public float getFriction() {
        return friction;
    }
    
    public float getRestitution() {
        return restitution;
    }
}

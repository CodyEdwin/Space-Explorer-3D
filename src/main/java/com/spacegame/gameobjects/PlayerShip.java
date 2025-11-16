package com.spacegame.gameobjects;

import com.spacegame.graphics.Camera;
import com.spacegame.input.InputManager;
import com.spacegame.util.Logger;
import org.joml.Vector3f;

/**
 * PlayerShip - Player-controlled spaceship for Phase 5
 * Features:
 * - 3D physics (position, velocity, acceleration)
 * - Keyboard controls (WASD + thrust, Space/C for up/down)
 * - Mouse controls (rotation, camera following)
 * - Camera integration for first-person or third-person view
 * - Momentum-based movement system
 */
public class PlayerShip extends GameObject {
    
    // Physics properties
    private Vector3f velocity;
    private Vector3f acceleration;
    private Vector3f rotation; // pitch, yaw, roll
    private float mass;
    private float thrustForce;
    private float rotationSpeed;
    private float dragCoefficient;
    private float maxSpeed;
    private float maxAcceleration;
    
    // Camera system
    private Camera camera;
    private boolean cameraFirstPerson;
    private Vector3f cameraOffset;
    private Vector3f cameraTarget;
    private float cameraLerpSpeed;
    
    // Input handling
    private InputManager inputManager;
    private boolean inputEnabled;
    private float mouseSensitivity;
    
    // Ship state
    private boolean thrustForward;
    private boolean thrustBackward;
    private boolean thrustLeft;
    private boolean thrustRight;
    private boolean thrustUp;
    private boolean thrustDown;
    private boolean boostActive;
    private float boostForce;
    private float boostTimer;
    private float boostDuration;
    private float boostCooldown;
    
    // Debug and status
    private boolean debugMode;
    private boolean physicsEnabled;
    private Vector3f lastVelocity;
    private float speed;
    
    public PlayerShip(String name, Vector3f startPosition, Camera camera, InputManager inputManager) {
        super(name);
        
        // Initialize physics properties
        this.velocity = new Vector3f(0, 0, 0);
        this.acceleration = new Vector3f(0, 0, 0);
        this.rotation = new Vector3f(0, 0, 0); // pitch, yaw, roll
        this.mass = 1000.0f; // 1000 kg ship
        this.thrustForce = 50000.0f; // 50kN thrust
        this.rotationSpeed = 2.0f; // radians per second
        this.dragCoefficient = 0.02f; // very low drag in space
        this.maxSpeed = 200.0f; // m/s
        this.maxAcceleration = 50.0f; // m/s²
        
        // Initialize camera system
        this.camera = camera;
        this.cameraFirstPerson = true;
        this.cameraOffset = new Vector3f(0, 0, 10); // third-person offset
        this.cameraTarget = new Vector3f(0, 0, 0);
        this.cameraLerpSpeed = 5.0f; // smooth camera transitions
        
        // Initialize input
        this.inputManager = inputManager;
        this.inputEnabled = true;
        this.mouseSensitivity = 0.1f;
        
        // Initialize ship state
        this.thrustForward = false;
        this.thrustBackward = false;
        this.thrustLeft = false;
        this.thrustRight = false;
        this.thrustUp = false;
        this.thrustDown = false;
        this.boostActive = false;
        this.boostForce = thrustForce * 2.0f; // 100kN boost
        this.boostTimer = 0.0f;
        this.boostDuration = 3.0f;
        this.boostCooldown = 8.0f;
        
        // Initialize position
        this.position = new Vector3f(startPosition);
        
        // Initialize debug and status
        this.debugMode = false;
        this.physicsEnabled = true;
        this.lastVelocity = new Vector3f(0, 0, 0);
        this.speed = 0.0f;
        
        Logger.info("PlayerShip", "Created player ship: " + name);
    }
    
    @Override
    public void update(double deltaTime) {
        super.update(deltaTime);
        
        float deltaTimeFloat = (float) deltaTime;
        
        // Handle input
        if (inputEnabled && inputManager != null) {
            handleInput(deltaTimeFloat);
        }
        
        // Update physics
        if (physicsEnabled) {
            updatePhysics(deltaTimeFloat);
        }
        
        // Update camera
        updateCamera(deltaTimeFloat);
        
        // Update debug information
        updateDebugInfo();
    }
    
    private void handleInput(float deltaTime) {
        // Use InputManager's action-based system
        thrustForward = inputManager.isActionPressed("move_forward");
        thrustBackward = inputManager.isActionPressed("move_backward");
        thrustLeft = inputManager.isActionPressed("move_left");
        thrustRight = inputManager.isActionPressed("move_right");
        thrustUp = inputManager.isActionPressed("move_up");
        thrustDown = inputManager.isActionPressed("move_down");
        
        // Boost input
        if (inputManager.isActionJustPressed("boost") || inputManager.isActionJustPressed("boost_alt")) {
            if (boostTimer <= 0 && boostCooldown <= 0) {
                activateBoost();
            }
        }
        
        // Camera toggle (V key) - using direct key check since no action mapped
        if (inputManager.isKeyJustPressed(GLFW_KEY_V)) {
            cameraFirstPerson = !cameraFirstPerson;
            Logger.info("PlayerShip", "Camera mode: " + (cameraFirstPerson ? "First Person" : "Third Person"));
        }
        
        // Mouse rotation
        float mouseDeltaX = inputManager.getMouseDeltaX() * mouseSensitivity;
        float mouseDeltaY = inputManager.getMouseDeltaY() * mouseSensitivity;
        
        // Apply rotation (yaw: horizontal, pitch: vertical)
        rotation.y += mouseDeltaX * deltaTime; // yaw
        rotation.x -= mouseDeltaY * deltaTime; // pitch (inverted for natural feel)
        
        // Clamp pitch to prevent flipping
        rotation.x = Math.max(-(float) Math.PI/2 + 0.1f, 
                             Math.min((float) Math.PI/2 - 0.1f, rotation.x));
        
        // Roll input (Q/E keys)
        if (inputManager.isKeyPressed(GLFW_KEY_Q)) {
            rotation.z += rotationSpeed * deltaTime;
        } else if (inputManager.isKeyPressed(GLFW_KEY_E)) {
            rotation.z -= rotationSpeed * deltaTime;
        }
        
        // Debug mode toggle
        if (inputManager.isKeyJustPressed(GLFW_KEY_F3)) {
            debugMode = !debugMode;
            Logger.info("PlayerShip", "Debug mode: " + debugMode);
        }
        
        // Reset position (R key)
        if (inputManager.isKeyJustPressed(GLFW_KEY_R)) {
            resetPosition();
        }
        
        // Update boost cooldown
        if (boostCooldown > 0) {
            boostCooldown -= deltaTime;
        }
        
        // Update boost timer
        if (boostTimer > 0) {
            boostTimer -= deltaTime;
            if (boostTimer <= 0) {
                boostActive = false;
                Logger.info("PlayerShip", "Boost deactivated");
            }
        }
    }
    
    private void updatePhysics(float deltaTime) {
        // Reset acceleration
        acceleration.set(0, 0, 0);
        
        // Calculate thrust forces based on ship orientation
        Vector3f thrustDirection = calculateThrustDirection();
        float currentThrustForce = boostActive ? boostForce : thrustForce;
        
        if (thrustForward) {
            acceleration.add(thrustDirection.mul(currentThrustForce / mass));
        }
        if (thrustBackward) {
            acceleration.add(thrustDirection.mul(-currentThrustForce / mass));
        }
        if (thrustLeft) {
            // Left thrust (strafe left)
            Vector3f leftThrust = new Vector3f(-thrustDirection.z, 0, thrustDirection.x);
            leftThrust.normalize().mul(currentThrustForce / mass);
            acceleration.add(leftThrust);
        }
        if (thrustRight) {
            // Right thrust (strafe right)
            Vector3f rightThrust = new Vector3f(thrustDirection.z, 0, -thrustDirection.x);
            rightThrust.normalize().mul(currentThrustForce / mass);
            acceleration.add(rightThrust);
        }
        if (thrustUp) {
            acceleration.y += currentThrustForce / mass;
        }
        if (thrustDown) {
            acceleration.y -= currentThrustForce / mass;
        }
        
        // Apply drag (very low in space)
        if (velocity.length() > 0) {
            Vector3f dragForce = velocity.normalize().mul(-velocity.length() * dragCoefficient);
            acceleration.add(dragForce);
        }
        
        // Limit acceleration
        if (acceleration.length() > maxAcceleration) {
            acceleration.normalize().mul(maxAcceleration);
        }
        
        // Update velocity
        velocity.add(acceleration.mul(deltaTime));
        
        // Limit speed
        if (velocity.length() > maxSpeed) {
            velocity.normalize().mul(maxSpeed);
        }
        
        // Update position
        position.add(velocity.mul(deltaTime));
        
        // Calculate current speed
        speed = velocity.length();
    }
    
    private Vector3f calculateThrustDirection() {
        // Calculate forward direction based on ship rotation
        float yaw = rotation.y;   // horizontal rotation
        float pitch = rotation.x; // vertical rotation
        
        Vector3f forward = new Vector3f();
        forward.x = (float) (Math.sin(yaw) * Math.cos(pitch));
        forward.y = (float) Math.sin(pitch);
        forward.z = (float) (Math.cos(yaw) * Math.cos(pitch));
        
        return forward.normalize();
    }
    
    private void updateCamera(float deltaTime) {
        if (camera == null) return;
        
        Vector3f targetPosition;
        Vector3f lookAtTarget;
        
        if (cameraFirstPerson) {
            // First-person: camera at ship position
            targetPosition = new Vector3f(position);
            lookAtTarget = position.add(calculateThrustDirection());
        } else {
            // Third-person: camera behind and above ship
            Vector3f backward = calculateThrustDirection().mul(-1);
            targetPosition = position.add(backward.mul(cameraOffset.z))
                               .add(new Vector3f(0, cameraOffset.y, 0));
            lookAtTarget = position;
        }
        
        // Smooth camera movement
        Vector3f currentPos = camera.getPosition();
        Vector3f lerpPos = currentPos.lerp(targetPosition, cameraLerpSpeed * deltaTime);
        camera.setPosition(lerpPos);
        
        // Update camera rotation to look at target
        Vector3f direction = lookAtTarget.sub(lerpPos).normalize();
        Vector3f rotation = calculateRotationFromDirection(direction);
        camera.setRotation(rotation);
        
        camera.update(deltaTime); // Use actual delta time instead of hardcoded frame rate
    }
    
    private Vector3f calculateRotationFromDirection(Vector3f direction) {
        // Convert direction vector to Euler angles
        float yaw = (float) Math.atan2(direction.x, direction.z);
        float pitch = (float) Math.asin(direction.y);
        float roll = 0; // For now, no roll in camera follow
        
        return new Vector3f(pitch, yaw, roll);
    }
    
    private void updateDebugInfo() {
        if (debugMode) {
            speed = velocity.length();
            
            // Log every 5 seconds to avoid spam
            if (System.currentTimeMillis() % 5000 == 0) {
                Logger.debug("PlayerShip", "=== DEBUG INFO ===");
                Logger.debug("PlayerShip", "Position: " + position);
                Logger.debug("PlayerShip", "Velocity: " + velocity + " (Speed: " + String.format("%.2f", speed) + " m/s)");
                Logger.debug("PlayerShip", "Rotation: Pitch=" + Math.toDegrees(rotation.x) + 
                           "°, Yaw=" + Math.toDegrees(rotation.y) + 
                           "°, Roll=" + Math.toDegrees(rotation.z) + "°");
                Logger.debug("PlayerShip", "Acceleration: " + acceleration);
                Logger.debug("PlayerShip", "Camera Mode: " + (cameraFirstPerson ? "First Person" : "Third Person"));
                Logger.debug("PlayerShip", "Boost: " + (boostActive ? "ACTIVE" : "Ready") + 
                           " (Cooldown: " + String.format("%.1f", boostCooldown) + "s)");
                Logger.debug("PlayerShip", "==================");
            }
        }
    }
    
    // Public methods for external control
    public void resetPosition() {
        position.set(0, 0, 0);
        velocity.set(0, 0, 0);
        acceleration.set(0, 0, 0);
        rotation.set(0, 0, 0);
        Logger.info("PlayerShip", "Ship position reset to origin");
    }
    
    public void activateBoost() {
        if (boostTimer <= 0 && boostCooldown <= 0) {
            boostActive = true;
            boostTimer = boostDuration;
            boostCooldown = boostDuration + 3.0f; // 3 second cooldown after boost ends
            Logger.info("PlayerShip", "Boost activated!");
        }
    }
    
    public void setPosition(Vector3f newPosition) {
        this.position.set(newPosition);
    }
    
    public void setVelocity(Vector3f newVelocity) {
        this.velocity.set(newVelocity);
    }
    
    public void applyImpulse(Vector3f impulse) {
        // Apply instant velocity change
        velocity.add(impulse);
        
        // Limit speed after impulse
        if (velocity.length() > maxSpeed) {
            velocity.normalize().mul(maxSpeed);
        }
        
        Logger.debug("PlayerShip", "Applied impulse: " + impulse + ", new velocity: " + velocity);
    }
    
    public void applyForce(Vector3f force) {
        // Apply force to acceleration
        acceleration.add(force.div(mass));
        
        // Limit acceleration
        if (acceleration.length() > maxAcceleration) {
            acceleration.normalize().mul(maxAcceleration);
        }
        
        Logger.debug("PlayerShip", "Applied force: " + force + ", new acceleration: " + acceleration);
    }
    
    // Getters
    public Vector3f getVelocity() { return new Vector3f(velocity); }
    public Vector3f getAcceleration() { return new Vector3f(acceleration); }
    public Vector3f getRotation() { return new Vector3f(rotation); }
    public Vector3f getForwardDirection() { return calculateThrustDirection(); }
    public float getSpeed() { return speed; }
    public boolean isThrusting() { 
        return thrustForward || thrustBackward || thrustLeft || thrustRight || thrustUp || thrustDown; 
    }
    public boolean isBoostActive() { return boostActive; }
    public Camera getCamera() { return camera; }
    public boolean isFirstPersonCamera() { return cameraFirstPerson; }
    public float getMass() { return mass; }
    public float getThrustForce() { return thrustForce; }
    public float getMaxSpeed() { return maxSpeed; }
    
    // Setters
    public void setInputEnabled(boolean enabled) { this.inputEnabled = enabled; }
    public void setMouseSensitivity(float sensitivity) { 
        this.mouseSensitivity = Math.max(0.01f, Math.min(2.0f, sensitivity)); 
    }
    public void setDebugMode(boolean debugMode) { this.debugMode = debugMode; }
    public void setPhysicsEnabled(boolean enabled) { this.physicsEnabled = enabled; }
    public void setCameraFirstPerson(boolean firstPerson) { this.cameraFirstPerson = firstPerson; }
    public void setCameraOffset(Vector3f offset) { this.cameraOffset.set(offset); }
    
    // Utility methods
    public void printShipInfo() {
        System.out.println("=== PLAYER SHIP INFO ===");
        System.out.println("Name: " + name);
        System.out.println("Position: " + position);
        System.out.println("Velocity: " + velocity);
        System.out.println("Speed: " + String.format("%.2f", speed) + " m/s");
        System.out.println("Rotation: Pitch=" + Math.toDegrees(rotation.x) + 
                          "°, Yaw=" + Math.toDegrees(rotation.y) + 
                          "°, Roll=" + Math.toDegrees(rotation.z) + "°");
        System.out.println("Mass: " + mass + " kg");
        System.out.println("Max Speed: " + maxSpeed + " m/s");
        System.out.println("Thrust Force: " + thrustForce + " N");
        System.out.println("Camera Mode: " + (cameraFirstPerson ? "First Person" : "Third Person"));
        System.out.println("Boost: " + (boostActive ? "ACTIVE" : "Ready"));
        System.out.println("========================");
    }
    
    // Static utility for GLFW key constants (needed for input handling)
    private static final int GLFW_KEY_W = 87;
    private static final int GLFW_KEY_A = 65;
    private static final int GLFW_KEY_S = 83;
    private static final int GLFW_KEY_D = 68;
    private static final int GLFW_KEY_SPACE = 32;
    private static final int GLFW_KEY_C = 67;
    private static final int GLFW_KEY_Q = 81;
    private static final int GLFW_KEY_E = 69;
    private static final int GLFW_KEY_V = 86;
    private static final int GLFW_KEY_R = 82;
    private static final int GLFW_KEY_LEFT_SHIFT = 340;
    private static final int GLFW_KEY_RIGHT_SHIFT = 344;
    private static final int GLFW_KEY_F3 = 294;
}
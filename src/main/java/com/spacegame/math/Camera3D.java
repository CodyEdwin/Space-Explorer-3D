package com.spacegame.math;

/**
 * Camera3D - 3D Camera System for Space Game
 * Part of Phase 3: 3D Rendering Implementation
 * Handles camera position, rotation, and projection matrices
 */
public class Camera3D {
    private float[] position = {0.0f, 0.0f, -5.0f};
    private float[] target = {0.0f, 0.0f, 0.0f};
    private float[] up = {0.0f, 1.0f, 0.0f};
    
    // Camera rotation angles (in radians)
    private float yaw = 0.0f;    // Horizontal rotation
    private float pitch = 0.0f;  // Vertical rotation
    
    // Camera properties
    private float fov = 60.0f;   // Field of view
    private float aspect = 800.0f / 600.0f; // Aspect ratio (default)
    private float near = 0.1f;   // Near clipping plane
    private float far = 100.0f;  // Far clipping plane
    
    // Movement speed
    private float movementSpeed = 5.0f;
    private float rotationSpeed = 2.0f;
    
    public Camera3D() {
        updateTarget();
    }
    
    public Camera3D(float x, float y, float z) {
        this.position[0] = x;
        this.position[1] = y;
        this.position[2] = z;
        updateTarget();
    }
    
    /**
     * Get the view matrix (camera transformation)
     */
    public float[] getViewMatrix() {
        return MatrixMath.createLookAtMatrix(position, target, up);
    }
    
    /**
     * Get the projection matrix
     */
    public float[] getProjectionMatrix() {
        return MatrixMath.createPerspectiveMatrix(fov, aspect, near, far);
    }
    
    /**
     * Move camera forward
     */
    public void moveForward(float deltaTime) {
        float[] forward = getForwardDirection();
        position[0] += forward[0] * movementSpeed * deltaTime;
        position[1] += forward[1] * movementSpeed * deltaTime;
        position[2] += forward[2] * movementSpeed * deltaTime;
        updateTarget();
    }
    
    /**
     * Move camera backward
     */
    public void moveBackward(float deltaTime) {
        float[] forward = getForwardDirection();
        position[0] -= forward[0] * movementSpeed * deltaTime;
        position[1] -= forward[1] * movementSpeed * deltaTime;
        position[2] -= forward[2] * movementSpeed * deltaTime;
        updateTarget();
    }
    
    /**
     * Move camera left (strafe)
     */
    public void moveLeft(float deltaTime) {
        float[] right = getRightDirection();
        position[0] -= right[0] * movementSpeed * deltaTime;
        position[1] -= right[1] * movementSpeed * deltaTime;
        position[2] -= right[2] * movementSpeed * deltaTime;
        updateTarget();
    }
    
    /**
     * Move camera right (strafe)
     */
    public void moveRight(float deltaTime) {
        float[] right = getRightDirection();
        position[0] += right[0] * movementSpeed * deltaTime;
        position[1] += right[1] * movementSpeed * deltaTime;
        position[2] += right[2] * movementSpeed * deltaTime;
        updateTarget();
    }
    
    /**
     * Move camera up
     */
    public void moveUp(float deltaTime) {
        position[1] += movementSpeed * deltaTime;
        updateTarget();
    }
    
    /**
     * Move camera down
     */
    public void moveDown(float deltaTime) {
        position[1] -= movementSpeed * deltaTime;
        updateTarget();
    }
    
    /**
     * Rotate camera horizontally (yaw)
     */
    public void rotateYaw(float deltaYaw) {
        yaw += deltaYaw * rotationSpeed;
        updateTarget();
    }
    
    /**
     * Rotate camera vertically (pitch)
     */
    public void rotatePitch(float deltaPitch) {
        pitch += deltaPitch * rotationSpeed;
        // Clamp pitch to prevent camera flipping
        pitch = Math.max(-(float)Math.PI/2 + 0.1f, Math.min((float)Math.PI/2 - 0.1f, pitch));
        updateTarget();
    }
    
    /**
     * Get camera position
     */
    public float[] getPosition() {
        return position.clone();
    }
    
    /**
     * Get camera target (what camera is looking at)
     */
    public float[] getTarget() {
        return target.clone();
    }
    
    /**
     * Set camera position
     */
    public void setPosition(float x, float y, float z) {
        position[0] = x;
        position[1] = y;
        position[2] = z;
        updateTarget();
    }
    
    /**
     * Set aspect ratio for projection matrix
     */
    public void setAspectRatio(float width, float height) {
        this.aspect = width / height;
    }
    
    /**
     * Set field of view
     */
    public void setFov(float fov) {
        this.fov = fov;
    }
    
    /**
     * Set movement speed
     */
    public void setMovementSpeed(float speed) {
        this.movementSpeed = speed;
    }
    
    /**
     * Set rotation speed
     */
    public void setRotationSpeed(float speed) {
        this.rotationSpeed = speed;
    }
    
    /**
     * Get forward direction vector
     */
    public float[] getForwardDirection() {
        return new float[] {
            (float) Math.cos(pitch) * (float) Math.sin(yaw),
            (float) Math.sin(pitch),
            (float) Math.cos(pitch) * (float) Math.cos(yaw)
        };
    }
    
    /**
     * Get right direction vector
     */
    public float[] getRightDirection() {
        float[] forward = getForwardDirection();
        return normalize(cross(forward, up));
    }
    
    /**
     * Update camera target based on position and rotation
     */
    private void updateTarget() {
        target[0] = position[0] + (float) Math.cos(pitch) * (float) Math.sin(yaw);
        target[1] = position[1] + (float) Math.sin(pitch);
        target[2] = position[2] + (float) Math.cos(pitch) * (float) Math.cos(yaw);
    }
    
    // Utility methods
    private float[] cross(float[] a, float[] b) {
        return new float[] {
            a[1] * b[2] - a[2] * b[1],
            a[2] * b[0] - a[0] * b[2],
            a[0] * b[1] - a[1] * b[0]
        };
    }
    
    private float[] normalize(float[] v) {
        float length = (float) Math.sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2]);
        if (length > 0) {
            return new float[] { v[0] / length, v[1] / length, v[2] / length };
        }
        return new float[] { 0, 0, 0 };
    }
    
    /**
     * Get the camera movement speed
     */
    public float getMovementSpeed() {
        return movementSpeed;
    }

    /**
     * Print camera information for debugging
     */
    public void printInfo() {
        System.out.println("=== Camera3D Info ===");
        System.out.println("Position: [" + position[0] + ", " + position[1] + ", " + position[2] + "]");
        System.out.println("Target: [" + target[0] + ", " + target[1] + ", " + target[2] + "]");
        System.out.println("Yaw: " + Math.toDegrees(yaw) + "°");
        System.out.println("Pitch: " + Math.toDegrees(pitch) + "°");
        System.out.println("FOV: " + fov + "°");
        System.out.println("Aspect: " + aspect);
        System.out.println("Movement Speed: " + movementSpeed);
        System.out.println("====================");
    }
}
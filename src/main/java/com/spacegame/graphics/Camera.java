package com.spacegame.graphics;

import com.spacegame.util.Logger;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

/**
 * Advanced Camera system supporting multiple camera modes
 * Features first-person, third-person, and cinematic camera controls
 */
public class Camera {
    
    // Camera modes
    public enum CameraMode {
        FIRST_PERSON,    // First-person view (FPS style)
        THIRD_PERSON,    // Third-person view (behind player)
        CINEMATIC,       // Cinematic camera with smooth transitions
        FREE_CAMERA      // Free-fly camera for editing/debugging
    }
    
    // Position and rotation
    private Vector3f position;
    private Vector3f rotation; // Euler angles: pitch, yaw, roll
    private Vector3f forward;
    private Vector3f up;
    private Vector3f right;
    
    // Camera settings
    private float fov;         // Field of view in degrees
    private float aspectRatio;
    private float nearPlane;
    private float farPlane;
    
    // Camera mode and behavior
    private CameraMode mode;
    private boolean isActive;
    
    // First-person settings
    private float mouseSensitivity = 0.1f;
    private boolean invertY = false;
    private boolean lockCursor = true;
    private float maxPitch = 89.0f;
    
    // Third-person settings
    private Vector3f targetPosition;      // What the camera is looking at
    private float distance = 5.0f;        // Distance from target
    private float minDistance = 1.0f;
    private float maxDistance = 20.0f;
    private float height = 2.0f;          // Height above target
    private float orbitSpeed = 0.5f;
    private Vector3f cameraOffset;        // Additional offset
    
    // Cinematic settings
    private boolean isTransitioning = false;
    private float transitionTime = 0.0f;
    private float transitionDuration = 1.0f;
    private Vector3f startPosition;
    private Vector3f targetCamPosition;
    private Vector3f startTarget;
    private Vector3f targetCamTarget;
    
    // Smoothing and damping
    private boolean useSmoothing = false; // DISABLED: Causing "wings flying" effect
    private float smoothFactor = 0.1f;
    private Vector3f smoothPosition;
    private Vector3f smoothRotation;
    
    // Camera shake
    private boolean enableShake = true;
    private float shakeIntensity = 0.0f;
    private float shakeDuration = 0.0f;
    private float shakeTimer = 0.0f;
    private Vector3f shakeOffset;
    private float shakeFrequency = 10.0f;
    
    // Matrices
    private Matrix4f viewMatrix;
    private Matrix4f projectionMatrix;
    private Matrix4f viewProjectionMatrix;
    
    // Utility vectors
    private final Vector3f tempVec3f1 = new Vector3f();
    private final Vector3f tempVec3f2 = new Vector3f();
    private final Vector3f tempVec3f3 = new Vector3f();
    private final Matrix4f tempMatrix4f = new Matrix4f();
    
    /**
     * Default constructor
     */
    public Camera() {
        initializeDefault();
    }
    
    /**
     * Constructor with position and rotation
     */
    public Camera(Vector3f position, Vector3f rotation) {
        this.position = new Vector3f(position);
        this.rotation = new Vector3f(rotation);
        initializeDefault();
    }
    
    /**
     * Initialize default camera settings
     */
    private void initializeDefault() {
        // Default position and rotation
        this.position = new Vector3f(0, 0, 5);
        this.rotation = new Vector3f(0, 0, 0);
        this.targetPosition = new Vector3f(0, 0, 0);
        this.cameraOffset = new Vector3f(0, 2, 0);
        
        // Default forward direction (looking down -Z)
        this.forward = new Vector3f(0, 0, -1);
        this.up = new Vector3f(0, 1, 0);
        this.right = new Vector3f(1, 0, 0);
        
        // Camera settings
        this.fov = 60.0f;
        this.aspectRatio = 16.0f / 9.0f;
        this.nearPlane = 0.1f;
        this.farPlane = 1000.0f;
        
        // Mode settings
        this.mode = CameraMode.FIRST_PERSON;
        this.isActive = true;
        
        // Smoothing
        this.smoothPosition = new Vector3f(this.position);
        this.smoothRotation = new Vector3f(this.rotation);
        
        // Camera shake
        this.shakeOffset = new Vector3f();
        
        // Matrices
        this.viewMatrix = new Matrix4f();
        this.projectionMatrix = new Matrix4f();
        this.viewProjectionMatrix = new Matrix4f();
        
        updateCameraVectors();
        updateMatrices();
    }
    
    /**
     * Update camera for this frame
     */
    public void update(float deltaTime) {
        if (!isActive) return;
        
        // Update camera shake
        updateShake(deltaTime);
        
        // Update transition animation
        if (isTransitioning) {
            updateTransition(deltaTime);
        }
        
        // Update smoothing
        if (useSmoothing) {
            updateSmoothing(deltaTime);
        }
        
        // Update camera vectors based on mode
        updateCameraVectors();
        
        // Update matrices
        updateMatrices();
    }
    
    /**
     * Update camera vectors (forward, right, up)
     */
    private void updateCameraVectors() {
        switch (mode) {
            case FIRST_PERSON:
                updateFirstPersonVectors();
                break;
            case THIRD_PERSON:
                updateThirdPersonVectors();
                break;
            case CINEMATIC:
                updateCinematicVectors();
                break;
            case FREE_CAMERA:
                updateFreeCameraVectors();
                break;
        }
    }
    
    /**
     * Update vectors for first-person mode
     */
    private void updateFirstPersonVectors() {
        // Calculate forward vector from rotation
        float pitchRad = (float) Math.toRadians(rotation.x);
        float yawRad = (float) Math.toRadians(rotation.y);
        
        forward.x = (float) (Math.sin(yawRad) * Math.cos(pitchRad));
        forward.y = (float) Math.sin(pitchRad);
        forward.z = (float) (Math.cos(yawRad) * Math.cos(pitchRad));
        forward.normalize();
        
        // Calculate right and up vectors
        right.cross(forward, new Vector3f(0, 1, 0)).normalize();
        up.cross(right, forward).normalize();
    }
    
    /**
     * Update vectors for third-person mode
     */
    private void updateThirdPersonVectors() {
        // Calculate camera position based on target, distance, and height
        Vector3f camDir = tempVec3f1.set(forward).negate().normalize();
        position.set(targetPosition).add(camDir.mul(distance));
        position.add(new Vector3f(0, height, 0));
        position.add(cameraOffset);
        
        // Look at target
        forward.set(tempVec3f2.set(targetPosition).sub(position).normalize());
        
        // Calculate right and up vectors
        right.cross(forward, new Vector3f(0, 1, 0)).normalize();
        up.cross(right, forward).normalize();
    }
    
    /**
     * Update vectors for cinematic mode
     */
    private void updateCinematicVectors() {
        // In cinematic mode, use the same logic as third-person but with potentially different behavior
        updateThirdPersonVectors();
    }
    
    /**
     * Update vectors for free camera mode
     */
    private void updateFreeCameraVectors() {
        // Same as first-person
        updateFirstPersonVectors();
    }
    
    /**
     * Update smoothing interpolation
     */
    private void updateSmoothing(float deltaTime) {
        // Smooth position
        smoothPosition.lerp(position, Math.min(smoothFactor * deltaTime * 60.0f, 1.0f));
        
        // Smooth rotation (handle wraparound)
        smoothRotation.x = lerpAngle(smoothRotation.x, rotation.x, Math.min(smoothFactor * deltaTime * 60.0f, 1.0f));
        smoothRotation.y = lerpAngle(smoothRotation.y, rotation.y, Math.min(smoothFactor * deltaTime * 60.0f, 1.0f));
        smoothRotation.z = lerpAngle(smoothRotation.z, rotation.z, Math.min(smoothFactor * deltaTime * 60.0f, 1.0f));
    }
    
    /**
     * Lerp with angle wraparound handling
     */
    private float lerpAngle(float current, float target, float factor) {
        float delta = ((target - current + 180.0f) % 360.0f) - 180.0f;
        return current + delta * factor;
    }
    
    /**
     * Update camera shake
     */
    private void updateShake(float deltaTime) {
        if (!enableShake || shakeIntensity <= 0.0f || shakeDuration <= 0.0f) {
            shakeOffset.set(0, 0, 0);
            return;
        }
        
        shakeTimer += deltaTime;
        
        if (shakeTimer >= shakeDuration) {
            shakeIntensity = 0.0f;
            shakeTimer = 0.0f;
            shakeOffset.set(0, 0, 0);
            return;
        }
        
        // Calculate shake offset using Perlin-like noise
        float time = shakeTimer * shakeFrequency;
        shakeOffset.x = (float) (Math.sin(time) + Math.sin(time * 0.7f)) * shakeIntensity * 0.5f;
        shakeOffset.y = (float) (Math.cos(time * 1.2f) + Math.cos(time * 0.9f)) * shakeIntensity * 0.5f;
        shakeOffset.z = (float) (Math.sin(time * 1.1f) * Math.sin(time * 0.8f)) * shakeIntensity * 0.5f;
    }
    
    /**
     * Update transition animation
     */
    private void updateTransition(float deltaTime) {
        transitionTime += deltaTime;
        float t = Math.min(transitionTime / transitionDuration, 1.0f);
        
        // Smooth interpolation (ease-in-out)
        t = t * t * (3.0f - 2.0f * t);
        
        // Interpolate position and target
        position.lerp(startPosition, t, targetCamPosition);
        targetPosition.lerp(startTarget, t, targetCamTarget);
        
        if (t >= 1.0f) {
            isTransitioning = false;
            transitionTime = 0.0f;
        }
    }
    
    /**
     * Update view and projection matrices
     */
    private void updateMatrices() {
        // Apply shake offset to position
        Vector3f finalPosition = useSmoothing ? 
            tempVec3f3.set(smoothPosition).add(shakeOffset) : 
            tempVec3f3.set(position).add(shakeOffset);
        
        // Update view matrix
        viewMatrix.lookAt(finalPosition, 
                         tempVec3f1.set(targetPosition), 
                         up);
        
        // Update projection matrix
        projectionMatrix.perspective((float) Math.toRadians(fov), aspectRatio, nearPlane, farPlane);
        
        // Update view-projection matrix
        viewProjectionMatrix.set(projectionMatrix).mul(viewMatrix);
    }
    
    // ==================== CAMERA CONTROLS ====================
    
    /**
     * Move camera forward
     */
    public void moveForward(float distance) {
        Vector3f movement = tempVec3f1.set(forward).normalize().mul(distance);
        position.add(movement);
    }
    
    /**
     * Move camera backward
     */
    public void moveBackward(float distance) {
        moveForward(-distance);
    }
    
    /**
     * Move camera left
     */
    public void moveLeft(float distance) {
        Vector3f movement = tempVec3f1.set(right).normalize().mul(-distance);
        position.add(movement);
    }
    
    /**
     * Move camera right
     */
    public void moveRight(float distance) {
        Vector3f movement = tempVec3f1.set(right).normalize().mul(distance);
        position.add(movement);
    }
    
    /**
     * Move camera up
     */
    public void moveUp(float distance) {
        Vector3f movement = tempVec3f1.set(up).normalize().mul(distance);
        position.add(movement);
    }
    
    /**
     * Move camera down
     */
    public void moveDown(float distance) {
        moveUp(-distance);
    }
    
    /**
     * Rotate camera based on mouse movement
     */
    public void rotate(float mouseX, float mouseY) {
        rotation.y += mouseX * mouseSensitivity;
        rotation.x += (invertY ? mouseY : -mouseY) * mouseSensitivity;
        
        // Clamp pitch
        rotation.x = Math.max(-maxPitch, Math.min(maxPitch, rotation.x));
    }
    
    /**
     * Set camera rotation from mouse delta
     */
    public void lookAt(Vector3f target) {
        targetPosition.set(target);
    }
    
    /**
     * Start camera transition to new position and target
     */
    public void transitionTo(Vector3f newPosition, Vector3f newTarget, float duration) {
        if (isTransitioning) return;
        
        startPosition.set(position);
        startTarget.set(targetPosition);
        targetCamPosition.set(newPosition);
        targetCamTarget.set(newTarget);
        transitionDuration = duration;
        transitionTime = 0.0f;
        isTransitioning = true;
    }
    
    /**
     * Trigger camera shake
     */
    public void shake(float intensity, float duration) {
        if (!enableShake) return;
        
        this.shakeIntensity = Math.max(this.shakeIntensity, intensity);
        this.shakeDuration = Math.max(this.shakeDuration, duration);
        this.shakeTimer = 0.0f;
    }
    
    // ==================== GETTERS AND SETTERS ====================
    
    public Vector3f getPosition() { return new Vector3f(position); }
    public void setPosition(Vector3f position) { this.position.set(position); }
    
    public Vector3f getRotation() { return new Vector3f(rotation); }
    public void setRotation(Vector3f rotation) { this.rotation.set(rotation); }
    
    public Vector3f getForward() { return new Vector3f(forward); }
    public Vector3f getUp() { return new Vector3f(up); }
    public Vector3f getRight() { return new Vector3f(right); }
    
    public Vector3f getTargetPosition() { return new Vector3f(targetPosition); }
    public void setTargetPosition(Vector3f target) { this.targetPosition.set(target); }
    
    public CameraMode getMode() { return mode; }
    public void setMode(CameraMode mode) { this.mode = mode; }
    
    public float getFov() { return fov; }
    public void setFov(float fov) { this.fov = fov; }
    
    public float getAspectRatio() { return aspectRatio; }
    public void setAspectRatio(float aspectRatio) { this.aspectRatio = aspectRatio; }
    
    public float getNearPlane() { return nearPlane; }
    public void setNearPlane(float nearPlane) { this.nearPlane = nearPlane; }
    
    public float getFarPlane() { return farPlane; }
    public void setFarPlane(float farPlane) { this.farPlane = farPlane; }
    
    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }
    
    // First-person settings
    public float getMouseSensitivity() { return mouseSensitivity; }
    public void setMouseSensitivity(float sensitivity) { this.mouseSensitivity = sensitivity; }
    
    public boolean isInvertedY() { return invertY; }
    public void setInvertedY(boolean inverted) { invertY = inverted; }
    
    public float getMaxPitch() { return maxPitch; }
    public void setMaxPitch(float maxPitch) { this.maxPitch = maxPitch; }
    
    // Third-person settings
    public float getDistance() { return distance; }
    public void setDistance(float distance) { this.distance = Math.max(minDistance, Math.min(maxDistance, distance)); }
    
    public float getMinDistance() { return minDistance; }
    public void setMinDistance(float minDistance) { this.minDistance = minDistance; }
    
    public float getMaxDistance() { return maxDistance; }
    public void setMaxDistance(float maxDistance) { this.maxDistance = maxDistance; }
    
    public float getHeight() { return height; }
    public void setHeight(float height) { this.height = height; }
    
    public float getOrbitSpeed() { return orbitSpeed; }
    public void setOrbitSpeed(float orbitSpeed) { this.orbitSpeed = orbitSpeed; }
    
    public Vector3f getCameraOffset() { return new Vector3f(cameraOffset); }
    public void setCameraOffset(Vector3f offset) { this.cameraOffset.set(offset); }
    
    // Matrices
    public Matrix4f getViewMatrix() { return new Matrix4f(viewMatrix); }
    public Matrix4f getProjectionMatrix() { return new Matrix4f(projectionMatrix); }
    public Matrix4f getViewProjectionMatrix() { return new Matrix4f(viewProjectionMatrix); }
    
    public Matrix4f getViewMatrixRef() { return viewMatrix; }
    public Matrix4f getProjectionMatrixRef() { return projectionMatrix; }
    public Matrix4f getViewProjectionMatrixRef() { return viewProjectionMatrix; }
    
    // Utility methods
    public void resize(float aspectRatio) {
        setAspectRatio(aspectRatio);
        updateMatrices();
    }
    
    public void setSmoothPosition(Vector3f pos) {
        smoothPosition.set(pos);
    }
    
    public void setSmoothRotation(Vector3f rot) {
        smoothRotation.set(rot);
    }
    
    public boolean isTransitioning() { return isTransitioning; }
    
    public boolean isShaking() { return shakeIntensity > 0.0f && shakeTimer < shakeDuration; }
    
    public float getShakeIntensity() { return shakeIntensity; }
    public float getShakeDuration() { return shakeDuration; }
    public float getShakeTimer() { return shakeTimer; }
    
    // ==================== UTILITY METHODS ====================
    
    /**
     * Convert world position to screen coordinates
     */
    public Vector3f worldToScreen(Vector3f worldPos) {
        Vector4f clip = tempMatrix4f.set(viewProjectionMatrix).transform(new Vector4f(worldPos, 1.0f));
        return new Vector3f(
            (clip.x / clip.w * 0.5f + 0.5f) * aspectRatio,
            (clip.y / clip.w * 0.5f + 0.5f),
            (clip.z / clip.w * 0.5f + 0.5f)
        );
    }
    
    /**
     * Check if position is in camera frustum
     */
    public boolean isInFrustum(Vector3f position, float radius) {
        // Simplified frustum culling - in a real implementation, you'd calculate proper planes
        Vector3f toCamera = tempVec3f1.set(position).sub(this.position);
        float distance = toCamera.length();
        
        // Simple distance check
        return distance <= (farPlane - radius);
    }
    
    /**
     * Get camera frustum corners
     */
    public Vector3f[] getFrustumCorners() {
        Vector3f[] corners = new Vector3f[8];
        float fovRad = (float) Math.toRadians(fov);
        float nearHalfHeight = (float) Math.tan(fovRad / 2.0f) * nearPlane;
        float nearHalfWidth = nearHalfHeight * aspectRatio;
        float farHalfHeight = (float) Math.tan(fovRad / 2.0f) * farPlane;
        float farHalfWidth = farHalfHeight * aspectRatio;
        
        // Near plane corners
        corners[0] = new Vector3f(-nearHalfWidth, -nearHalfHeight, -nearPlane);
        corners[1] = new Vector3f(nearHalfWidth, -nearHalfHeight, -nearPlane);
        corners[2] = new Vector3f(nearHalfWidth, nearHalfHeight, -nearPlane);
        corners[3] = new Vector3f(-nearHalfWidth, nearHalfHeight, -nearPlane);
        
        // Far plane corners
        corners[4] = new Vector3f(-farHalfWidth, -farHalfHeight, -farPlane);
        corners[5] = new Vector3f(farHalfWidth, -farHalfHeight, -farPlane);
        corners[6] = new Vector3f(farHalfWidth, farHalfHeight, -farPlane);
        corners[7] = new Vector3f(-farHalfWidth, farHalfHeight, -farPlane);
        
        return corners;
    }
    
    /**
     * Debug output
     */
    public void printDebugInfo() {
        Logger.debug("Camera", "Camera Debug Info:");
        Logger.debug("Camera", "  Position: " + position);
        Logger.debug("Camera", "  Rotation: " + rotation);
        Logger.debug("Camera", "  Mode: " + mode);
        Logger.debug("Camera", "  FOV: " + fov);
        Logger.debug("Camera", "  Distance: " + distance);
        Logger.debug("Camera", "  Target: " + targetPosition);
    }
}

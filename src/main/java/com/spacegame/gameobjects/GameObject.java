package com.spacegame.gameobjects;

import com.spacegame.util.Logger;
import com.spacegame.graphics.*;
import com.spacegame.physics.Collider;
import com.spacegame.physics.RigidBody;
import com.spacegame.ai.BehaviorTree;
import com.spacegame.ai.StateMachine;
import org.joml.*;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Base class for all game objects in the 3D space exploration game
 * Supports advanced features including:
 * - Component-based architecture
 * - Physics integration
 * - Animation system
 * - State management
 * - Event system
 * - Serialization
 * - Pooling support
 */
public class GameObject {
    
    // Object identification
    protected String name;
    protected int id;
    protected long creationTime;
    protected boolean active;
    protected boolean visible;
    
    // Transform properties
    protected Vector3f position;
    protected Vector3f rotation; // Euler angles in degrees
    protected Vector3f scale;
    protected Vector3f velocity;
    protected Vector3f acceleration;
    protected Matrix4f worldMatrix;
    protected Matrix4f localMatrix;
    
    // Rendering properties
    protected Model model;
    protected Material material;
    protected Texture texture;
    protected int renderLayer;
    protected boolean cullable;
    protected boolean castShadows;
    protected boolean receiveShadows;
    protected float opacity;
    
    // Physics properties
    protected boolean physicsObject;
    protected RigidBody rigidBody;
    protected Collider collider;
    protected float mass;
    protected float drag;
    protected float angularDrag;
    protected boolean gravityEnabled;
    protected Vector3f gravity;
    protected int damage;
    
    // Components
    protected final Map<Class<? extends Component>, Component> components;
    protected final List<Component> componentList;
    protected final Set<String> tags;
    
    // Animation
    protected boolean animated;
    protected AnimationState currentAnimation;
    protected final Map<String, AnimationState> animations;
    protected float animationTime;
    protected float animationSpeed;
    protected boolean loopAnimations;
    
    // State management
    protected final Map<String, Object> states;
    protected String currentState;
    protected final Map<String, StateTransition> transitions;
    
    // Event system
    protected final Map<String, List<GameEventHandler>> eventHandlers;
    protected final Queue<GameEvent> eventQueue;
    
    // Performance and optimization
    protected boolean staticObject;
    protected boolean needsUpdate;
    protected boolean needsRender;
    protected long lastUpdate;
    protected int updateCount;
    protected long totalUpdateTime;
    protected int renderCount;
    protected long totalRenderTime;
    
    // Collision detection
    protected float collisionRadius;
    protected Vector3f minBounds;
    protected Vector3f maxBounds;
    protected boolean collisionEnabled;
    protected boolean triggerObject;
    protected String collisionGroup;
    
    // Audio properties
    protected boolean audioSource;
    protected String ambientSound;
    protected String[] soundEffects;
    protected float audioRadius;
    protected float audioVolume;
    
    // AI and behavior
    protected boolean hasAI;
    protected AIComponent aiComponent;
    protected BehaviorTree behaviorTree;
    protected StateMachine stateMachine;
    
    // Networking (for future multiplayer support)
    protected boolean networkObject;
    protected int networkId;
    protected boolean authorityOwned;
    protected boolean replicated;
    
    // Serialization
    protected boolean serializable;
    protected String saveData;
    
    // Pooling support
    protected boolean poolable;
    protected boolean poolActive;
    protected Object poolData;
    
    // Hierarchy
    protected GameObject parent;
    protected final List<GameObject> children;
    protected boolean inheritedTransform;
    
    // Debug and development
    protected boolean debugMode;
    protected boolean showBounds;
    protected boolean showWireframe;
    protected boolean showChildren;
    
    // Statistics
    protected long memoryUsage;
    protected int referenceCount;
    
    public GameObject(String name) {
        this.name = name;
        this.id = hashCode();
        this.creationTime = System.currentTimeMillis();
        this.active = true;
        this.visible = true;
        
        // Initialize transform
        this.position = new Vector3f(0, 0, 0);
        this.rotation = new Vector3f(0, 0, 0);
        this.scale = new Vector3f(1, 1, 1);
        this.velocity = new Vector3f(0, 0, 0);
        this.acceleration = new Vector3f(0, 0, 0);
        this.worldMatrix = new Matrix4f();
        this.localMatrix = new Matrix4f();
        
        // Initialize rendering
        this.model = null;
        this.material = null;
        this.texture = null;
        this.renderLayer = 0;
        this.cullable = true;
        this.castShadows = true;
        this.receiveShadows = true;
        this.opacity = 1.0f;
        
        // Initialize physics
        this.physicsObject = false;
        this.rigidBody = null;
        this.collider = null;
        this.mass = 1.0f;
        this.drag = 0.0f;
        this.angularDrag = 0.05f;
        this.gravityEnabled = true;
        this.gravity = new Vector3f(0, -9.81f, 0);
        
        // Initialize components
        this.components = new ConcurrentHashMap<>();
        this.componentList = new ArrayList<>();
        this.tags = new HashSet<>();
        
        // Initialize animation
        this.animated = false;
        this.currentAnimation = null;
        this.animations = new ConcurrentHashMap<>();
        this.animationTime = 0.0f;
        this.animationSpeed = 1.0f;
        this.loopAnimations = true;
        
        // Initialize state management
        this.states = new ConcurrentHashMap<>();
        this.currentState = "default";
        this.transitions = new ConcurrentHashMap<>();
        
        // Initialize event system
        this.eventHandlers = new ConcurrentHashMap<>();
        this.eventQueue = new ArrayDeque<>();
        
        // Initialize performance tracking
        this.staticObject = false;
        this.needsUpdate = true;
        this.needsRender = true;
        this.lastUpdate = System.currentTimeMillis();
        this.updateCount = 0;
        this.totalUpdateTime = 0;
        this.renderCount = 0;
        this.totalRenderTime = 0;
        
        // Initialize collision
        this.collisionRadius = 1.0f;
        this.minBounds = new Vector3f();
        this.maxBounds = new Vector3f();
        this.collisionEnabled = true;
        this.triggerObject = false;
        this.collisionGroup = "default";
        
        // Initialize audio
        this.audioSource = false;
        this.ambientSound = "";
        this.soundEffects = new String[0];
        this.audioRadius = 10.0f;
        this.audioVolume = 1.0f;
        
        // Initialize AI
        this.hasAI = false;
        this.aiComponent = null;
        this.behaviorTree = null;
        this.stateMachine = null;
        
        // Initialize networking
        this.networkObject = false;
        this.networkId = 0;
        this.authorityOwned = true;
        this.replicated = false;
        
        // Initialize serialization
        this.serializable = true;
        this.saveData = "";
        
        // Initialize pooling
        this.poolable = false;
        this.poolActive = false;
        this.poolData = null;
        
        // Initialize hierarchy
        this.parent = null;
        this.children = new ArrayList<>();
        this.inheritedTransform = true;
        
        // Initialize debug
        this.debugMode = false;
        this.showBounds = false;
        this.showWireframe = false;
        this.showChildren = false;
        
        // Initialize statistics
        this.memoryUsage = 0;
        this.referenceCount = 0;
        
        // Calculate bounds
        updateBounds();
        
        Logger.debug("GameObject", "Created game object: " + name);
    }
    
    // Core lifecycle methods
    public void initialize() {
        if (!active) return;
        
        Logger.debug("GameObject", "Initializing: " + name);
        
        // Initialize components
        for (Component component : componentList) {
            try {
                component.initialize();
            } catch (Exception e) {
                Logger.error("GameObject", "Failed to initialize component in " + name, e);
            }
        }
        
        // Initialize physics
        if (physicsObject && rigidBody != null) {
            rigidBody.initialize();
        }
        
        // Initialize AI
        if (hasAI && aiComponent != null) {
            aiComponent.initialize();
        }
        
        // Calculate initial matrices
        updateTransformMatrices();
    }
    
    public void update(double deltaTime) {
        if (!active || !needsUpdate) return;
        
        long startTime = System.nanoTime();
        
        try {
            updateCount++;
            lastUpdate = System.currentTimeMillis();
            
            // Process events
            processEventQueue();
            
            // Update components
            updateComponents(deltaTime);
            
            // Update physics
            updatePhysics(deltaTime);
            
            // Update animation
            updateAnimation(deltaTime);
            
            // Update AI
            if (hasAI && aiComponent != null) {
                aiComponent.update(deltaTime);
            }
            
            // Update transform
            updateTransform(deltaTime);
            
            // Update bounds
            updateBounds();
            
            // Check for state transitions
            checkStateTransitions();
            
        } catch (Exception e) {
            Logger.error("GameObject", "Error updating game object: " + name, e);
        }
        
        long endTime = System.nanoTime();
        totalUpdateTime += (endTime - startTime) / 1_000_000.0;
    }
    
    public void render(Renderer3D renderer, Matrix4f viewMatrix, Matrix4f projectionMatrix) {
        if (!active || !visible || !needsRender) return;
        
        long startTime = System.nanoTime();
        
        try {
            renderCount++;
            
            if (model != null && material != null) {
                // Render the main model
                renderer.renderModel(model, worldMatrix, material);
                
                // Render debug information if enabled
                if (debugMode) {
                    renderDebug(renderer);
                }
            }
            
            // Render children
            if (showChildren) {
                for (GameObject child : children) {
                    child.render(renderer, viewMatrix, projectionMatrix);
                }
            }
            
        } catch (Exception e) {
            Logger.error("GameObject", "Error rendering game object: " + name, e);
        }
        
        long endTime = System.nanoTime();
        totalRenderTime += (endTime - startTime) / 1_000_000.0;
    }
    
    public void cleanup() {
        Logger.debug("GameObject", "Cleaning up: " + name);
        
        // Cleanup components
        for (Component component : componentList) {
            try {
                component.cleanup();
            } catch (Exception e) {
                Logger.error("GameObject", "Error cleaning up component in " + name, e);
            }
        }
        
        // Cleanup physics
        if (rigidBody != null) {
            rigidBody.cleanup();
        }
        
        // Cleanup AI
        if (aiComponent != null) {
            aiComponent.cleanup();
        }
        
        // Clear references
        components.clear();
        componentList.clear();
        children.clear();
        eventHandlers.clear();
        eventQueue.clear();
        animations.clear();
        states.clear();
        transitions.clear();
        
        active = false;
    }
    
    // Component system
    public <T extends Component> void addComponent(T component) {
        if (component == null) return;
        
        Class<? extends Component> componentClass = component.getClass();
        components.put(componentClass, component);
        componentList.add(component);
        
        component.setGameObject(this);
        
        Logger.debug("GameObject", "Added component " + componentClass.getSimpleName() + " to " + name);
    }
    
    public <T extends Component> T getComponent(Class<T> componentClass) {
        Component component = components.get(componentClass);
        return component != null ? (T) component : null;
    }
    
    public <T extends Component> void removeComponent(Class<T> componentClass) {
        Component component = components.remove(componentClass);
        if (component != null) {
            componentList.remove(component);
            component.cleanup();
            Logger.debug("GameObject", "Removed component " + componentClass.getSimpleName() + " from " + name);
        }
    }
    
    private void updateComponents(double deltaTime) {
        for (Component component : componentList) {
            if (component.isActive()) {
                component.update(deltaTime);
            }
        }
    }
    
    // Transform methods
    public void setPosition(Vector3f position) {
        this.position.set(position);
        needsUpdate = true;
    }
    
    public void setPosition(float x, float y, float z) {
        this.position.set(x, y, z);
        needsUpdate = true;
    }
    
    public void translate(Vector3f translation) {
        position.add(translation);
        needsUpdate = true;
    }
    
    public void translate(float x, float y, float z) {
        position.add(x, y, z);
        needsUpdate = true;
    }
    
    public void setRotation(Vector3f rotation) {
        this.rotation.set(rotation);
        needsUpdate = true;
    }
    
    public void setRotation(float x, float y, float z) {
        this.rotation.set(x, y, z);
        needsUpdate = true;
    }
    
    public void rotate(Vector3f rotation) {
        this.rotation.add(rotation);
        needsUpdate = true;
    }
    
    public void rotate(float x, float y, float z) {
        this.rotation.add(x, y, z);
        needsUpdate = true;
    }
    
    public void setScale(Vector3f scale) {
        this.scale.set(scale);
        needsUpdate = true;
    }
    
    public void setScale(float x, float y, float z) {
        this.scale.set(x, y, z);
        needsUpdate = true;
    }
    
    public void setScale(float uniformScale) {
        this.scale.set(uniformScale, uniformScale, uniformScale);
        needsUpdate = true;
    }
    
    private void updateTransform(double deltaTime) {
        if (staticObject) return;
        
        // Update position with velocity
        if (velocity.length() > 0.001f) {
            position.add(new Vector3f(velocity).mul((float) deltaTime));
        }
        
        // Apply acceleration
        velocity.add(new Vector3f(acceleration).mul((float) deltaTime));
        
        // Apply drag
        velocity.mul(1.0f - (float) (drag * deltaTime));
        
        // Update transform matrices
        updateTransformMatrices();
    }
    
    private void updateTransformMatrices() {
        // Calculate local matrix
        localMatrix.identity();
        localMatrix.translate(position);
        localMatrix.rotateX((float) java.lang.Math.toRadians(rotation.x));
        localMatrix.rotateY((float) java.lang.Math.toRadians(rotation.y));
        localMatrix.rotateZ((float) java.lang.Math.toRadians(rotation.z));
        localMatrix.scale(scale);
        
        // Calculate world matrix (include parent transform)
        if (parent != null && inheritedTransform) {
            worldMatrix.set(parent.getWorldMatrix()).mul(localMatrix);
        } else {
            worldMatrix.set(localMatrix);
        }
    }
    
    // Physics methods
    public void enablePhysics(float mass) {
        this.mass = mass;
        this.physicsObject = true;
        this.rigidBody = new RigidBody(mass);
        this.collider = new Collider();
        rigidBody.initialize();
    }
    
    private void updatePhysics(double deltaTime) {
        if (!physicsObject || rigidBody == null) return;
        
        rigidBody.update(deltaTime);
        
        // Apply physics results to transform
        Vector3f physicsPosition = rigidBody.getPosition();
        if (physicsPosition != null) {
            setPosition(physicsPosition);
        }
        
        Vector3f physicsRotation = rigidBody.getRotation();
        if (physicsRotation != null) {
            setRotation(physicsRotation);
        }
    }
    
    // Collision methods
    public boolean canHit(GameObject other) {
        if (!collisionEnabled || !other.collisionEnabled) return false;
        if (other == this) return false;
        if (triggerObject || other.triggerObject) return true; // Triggers always hit
        
        float distance = position.distance(other.position);
        return distance <= (collisionRadius + other.collisionRadius);
    }
    
    public void takeDamage(int damage) {
        fireEvent("damage", damage);
        
        // Default damage handling - can be overridden
        Logger.debug("GameObject", name + " took " + damage + " damage");
    }
    
    private void updateBounds() {
        if (model != null) {
            // Update bounds from model
            minBounds.set(model.getMinBounds()).add(position);
            maxBounds.set(model.getMaxBounds()).add(position);
            collisionRadius = model.getBoundingRadius() * scale.length() / (float) java.lang.Math.sqrt(3);
        } else {
            // Default bounds based on scale
            minBounds.set(position).sub(scale);
            maxBounds.set(position).add(scale);
            collisionRadius = scale.length() / (float) java.lang.Math.sqrt(3);
        }
    }
    
    // Animation methods
    public void playAnimation(String name) {
        AnimationState animation = animations.get(name);
        if (animation != null) {
            currentAnimation = animation;
            animationTime = 0.0f;
            animated = true;
            Logger.debug("GameObject", "Playing animation " + name + " on " + name);
        }
    }
    
    public void stopAnimation() {
        animated = false;
        currentAnimation = null;
        animationTime = 0.0f;
    }
    
    private void updateAnimation(double deltaTime) {
        if (!animated || currentAnimation == null) return;
        
        animationTime += deltaTime * animationSpeed;
        
        if (animationTime > currentAnimation.getDuration()) {
            if (loopAnimations) {
                animationTime = 0.0f;
            } else {
                animated = false;
            }
        }
        
        // Apply animation to transform
        currentAnimation.apply(this, animationTime);
    }
    
    // Event system
    public void fireEvent(String eventName, Object data) {
        GameEvent event = new GameEvent(eventName, data, this);
        eventQueue.add(event);
    }
    
    public void addEventHandler(String eventName, GameEventHandler handler) {
        eventHandlers.computeIfAbsent(eventName, k -> new ArrayList<>()).add(handler);
    }
    
    public void removeEventHandler(String eventName, GameEventHandler handler) {
        List<GameEventHandler> handlers = eventHandlers.get(eventName);
        if (handlers != null) {
            handlers.remove(handler);
        }
    }
    
    private void processEventQueue() {
        while (!eventQueue.isEmpty()) {
            GameEvent event = eventQueue.poll();
            List<GameEventHandler> handlers = eventHandlers.get(event.getName());
            if (handlers != null) {
                for (GameEventHandler handler : handlers) {
                    try {
                        handler.handleEvent(event);
                    } catch (Exception e) {
                        Logger.error("GameObject", "Error handling event in " + name, e);
                    }
                }
            }
        }
    }
    
    // State management
    public void setState(String stateName) {
        if (states.containsKey(stateName)) {
            String oldState = currentState;
            currentState = stateName;
            fireEvent("stateChange", new StateChangeEvent(oldState, stateName));
        }
    }
    
    public Object getStateValue(String stateName) {
        return states.get(stateName);
    }
    
    public void setStateValue(String stateName, Object value) {
        states.put(stateName, value);
    }
    
    private void checkStateTransitions() {
        for (StateTransition transition : transitions.values()) {
            if (transition.canTransition(this)) {
                setState(transition.getTargetState());
                break;
            }
        }
    }
    
    // Hierarchy methods
    public void addChild(GameObject child) {
        if (child != null && !children.contains(child)) {
            children.add(child);
            child.parent = this;
            child.fireEvent("parentChanged", this);
        }
    }
    
    public void removeChild(GameObject child) {
        if (child != null) {
            children.remove(child);
            child.parent = null;
            child.fireEvent("parentChanged", null);
        }
    }
    
    public List<GameObject> getChildren() {
        return new ArrayList<>(children);
    }
    
    // Serialization
    public String serialize() {
        // Basic serialization - in a real implementation this would be more comprehensive
        StringBuilder sb = new StringBuilder();
        sb.append("{\n");
        sb.append("\"name\":\"").append(name).append("\",\n");
        sb.append("\"position\":[").append(position.x).append(",").append(position.y).append(",").append(position.z).append("],\n");
        sb.append("\"rotation\":[").append(rotation.x).append(",").append(rotation.y).append(",").append(rotation.z).append("],\n");
        sb.append("\"scale\":[").append(scale.x).append(",").append(scale.y).append(",").append(scale.z).append("]\n");
        sb.append("}");
        return sb.toString();
    }
    
    public void deserialize(String data) {
        // Basic deserialization - in a real implementation this would parse JSON
        Logger.debug("GameObject", "Deserializing: " + name);
    }
    
    // Debug methods
    private void renderDebug(Renderer3D renderer) {
        if (showBounds) {
            Vector3f center = new Vector3f().add(minBounds).add(maxBounds).mul(0.5f);
            Vector3f size = new Vector3f().sub(maxBounds, minBounds);
            renderer.renderCube(center, size, new Vector3f(1, 0, 0));
        }
        
        if (showWireframe && model != null) {
            // Render wireframe version of the model
            // This would require additional rendering logic
        }
    }
    
    // Utility methods
    public float getDistanceTo(GameObject other) {
        return position.distance(other.position);
    }
    
    public Vector3f getDirectionTo(GameObject other) {
        return new Vector3f().sub(other.position, position).normalize();
    }
    
    public boolean isInRange(GameObject other, float range) {
        return getDistanceTo(other) <= range;
    }
    
    public void destroy() {
        active = false;
        fireEvent("destroyed", null);
        cleanup();
    }
    
    public GameObject clone() {
        GameObject clone = new GameObject(name + "_clone");
        
        // Copy transform
        clone.setPosition(position);
        clone.setRotation(rotation);
        clone.setScale(scale);
        
        // Copy properties
        clone.model = model;
        clone.material = material;
        clone.texture = texture;
        clone.renderLayer = renderLayer;
        clone.active = active;
        clone.visible = visible;
        
        // Copy physics
        if (physicsObject) {
            clone.enablePhysics(mass);
        }
        
        // Copy components
        for (Component component : componentList) {
            Component clonedComponent = component.clone();
            if (clonedComponent != null) {
                clone.addComponent(clonedComponent);
            }
        }
        
        return clone;
    }
    
    // Getters and setters
    public String getName() { return name; }
    public int getId() { return id; }
    public long getCreationTime() { return creationTime; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public boolean isVisible() { return visible; }
    public void setVisible(boolean visible) { this.visible = visible; }
    public Vector3f getPosition() { return new Vector3f(position); }
    public Vector3f getRotation() { return new Vector3f(rotation); }
    public Vector3f getScale() { return new Vector3f(scale); }
    public Vector3f getVelocity() { return new Vector3f(velocity); }
    public Vector3f getAcceleration() { return new Vector3f(acceleration); }
    public Matrix4f getWorldMatrix() { return new Matrix4f(worldMatrix); }
    public Matrix4f getLocalMatrix() { return new Matrix4f(localMatrix); }
    public Model getModel() { return model; }
    public void setModel(Model model) { this.model = model; }
    public Material getMaterial() { return material; }
    public void setMaterial(Material material) { this.material = material; }
    public Texture getTexture() { return texture; }
    public void setTexture(Texture texture) { this.texture = texture; }
    public int getRenderLayer() { return renderLayer; }
    public void setRenderLayer(int layer) { this.renderLayer = layer; }
    public float getCollisionRadius() { return collisionRadius; }
    public Vector3f getMinBounds() { return new Vector3f(minBounds); }
    public Vector3f getMaxBounds() { return new Vector3f(maxBounds); }
    public boolean isPhysicsObject() { return physicsObject; }
    public RigidBody getRigidBody() { return rigidBody; }
    public Collider getCollider() { return collider; }
    public GameObject getParent() { return parent; }
    public void setParent(GameObject parent) { this.parent = parent; }
    public boolean isStaticObject() { return staticObject; }
    public void setStaticObject(boolean staticObject) { this.staticObject = staticObject; }
    public int getUpdateCount() { return updateCount; }
    public int getRenderCount() { return renderCount; }
    public long getTotalUpdateTime() { return totalUpdateTime; }
    public long getTotalRenderTime() { return totalRenderTime; }
    public int getDamage() { return damage; }
    public boolean isDebugMode() { return debugMode; }
    public void setDebugMode(boolean debugMode) { this.debugMode = debugMode; }
    public boolean isCollisionEnabled() { return collisionEnabled; }
    public void setCollisionEnabled(boolean collisionEnabled) { this.collisionEnabled = collisionEnabled; }
    public boolean isTriggerObject() { return triggerObject; }
    public void setTriggerObject(boolean triggerObject) { this.triggerObject = triggerObject; }
    public String getCollisionGroup() { return collisionGroup; }
    public void setCollisionGroup(String collisionGroup) { this.collisionGroup = collisionGroup; }
    public void setVelocity(Vector3f velocity) { this.velocity.set(velocity); }
    public void setAcceleration(Vector3f acceleration) { this.acceleration.set(acceleration); }
    public void setMass(float mass) { this.mass = mass; }
    public void setDrag(float drag) { this.drag = drag; }
    public void setAngularDrag(float angularDrag) { this.angularDrag = angularDrag; }
    public void setGravityEnabled(boolean gravityEnabled) { this.gravityEnabled = gravityEnabled; }
    public void setGravity(Vector3f gravity) { this.gravity.set(gravity); }
    public void setCullable(boolean cullable) { this.cullable = cullable; }
    public void setCastShadows(boolean castShadows) { this.castShadows = castShadows; }
    public void setReceiveShadows(boolean receiveShadows) { this.receiveShadows = receiveShadows; }
    public void setOpacity(float opacity) { this.opacity = java.lang.Math.max(0.0f, java.lang.Math.min(1.0f, opacity)); }
    public Set<String> getTags() { return new HashSet<>(tags); }
    public void addTag(String tag) { tags.add(tag); }
    public void removeTag(String tag) { tags.remove(tag); }
    public boolean hasTag(String tag) { return tags.contains(tag); }
    public String getCurrentState() { return currentState; }
    public boolean isAnimated() { return animated; }
    public float getAnimationTime() { return animationTime; }
    public float getAnimationSpeed() { return animationSpeed; }
    public void setAnimationSpeed(float speed) { this.animationSpeed = java.lang.Math.max(0.0f, speed); }
    public void setLoopAnimations(boolean loop) { this.loopAnimations = loop; }
    public void setInheritedTransform(boolean inherited) { this.inheritedTransform = inherited; }
    public void setNeedsUpdate(boolean needsUpdate) { this.needsUpdate = needsUpdate; }
    public void setNeedsRender(boolean needsRender) { this.needsRender = needsRender; }
    public void setShowBounds(boolean showBounds) { this.showBounds = showBounds; }
    public void setShowWireframe(boolean showWireframe) { this.showWireframe = showWireframe; }
    public void setShowChildren(boolean showChildren) { this.showChildren = showChildren; }
    public void setSerializable(boolean serializable) { this.serializable = serializable; }
    public void setPoolable(boolean poolable) { this.poolable = poolable; }
    public boolean isPoolable() { return poolable; }
    public boolean isPoolActive() { return poolActive; }
    public void setPoolActive(boolean poolActive) { this.poolActive = poolActive; }
    public void setId(int id) { this.id = id; }
    public void setDamage(int damage) { this.damage = java.lang.Math.max(0, damage); }
    public Object getPoolData() { return poolData; }
    public void setPoolData(Object poolData) { this.poolData = poolData; }
    public long getMemoryUsage() { return memoryUsage; }
    public void setMemoryUsage(long memoryUsage) { this.memoryUsage = memoryUsage; }
    public int getReferenceCount() { return referenceCount; }
    public void incrementReferenceCount() { referenceCount++; }
    public void decrementReferenceCount() { referenceCount = java.lang.Math.max(0, referenceCount - 1); }
    
    // Inner classes and interfaces
    public interface Component {
        void initialize();
        void update(double deltaTime);
        void cleanup();
        void setGameObject(GameObject gameObject);
        GameObject getGameObject();
        boolean isActive();
        Component clone();
    }
    
    public static class AnimationState {
        private final String name;
        private final float duration;
        private final KeyFrame[] keyFrames;
        
        public AnimationState(String name, float duration, KeyFrame[] keyFrames) {
            this.name = name;
            this.duration = duration;
            this.keyFrames = keyFrames;
        }
        
        public void apply(GameObject object, float time) {
            // Apply animation based on keyframes
            // This is a simplified implementation
        }
        
        public String getName() { return name; }
        public float getDuration() { return duration; }
        public KeyFrame[] getKeyFrames() { return keyFrames; }
    }
    
    public static class KeyFrame {
        public final float time;
        public final Vector3f position;
        public final Vector3f rotation;
        public final Vector3f scale;
        
        public KeyFrame(float time, Vector3f position, Vector3f rotation, Vector3f scale) {
            this.time = time;
            this.position = position;
            this.rotation = rotation;
            this.scale = scale;
        }
    }
    
    public interface GameEventHandler {
        void handleEvent(GameEvent event);
    }
    
    public static class GameEvent {
        private final String name;
        private final Object data;
        private final GameObject source;
        private final long timestamp;
        
        public GameEvent(String name, Object data, GameObject source) {
            this.name = name;
            this.data = data;
            this.source = source;
            this.timestamp = System.currentTimeMillis();
        }
        
        public String getName() { return name; }
        public Object getData() { return data; }
        public GameObject getSource() { return source; }
        public long getTimestamp() { return timestamp; }
    }
    
    public static class StateTransition {
        private final String targetState;
        private final String condition;
        
        public StateTransition(String targetState, String condition) {
            this.targetState = targetState;
            this.condition = condition;
        }
        
        public boolean canTransition(GameObject object) {
            // Evaluate transition condition
            return true; // Simplified
        }
        
        public String getTargetState() { return targetState; }
        public String getCondition() { return condition; }
    }
    
    public static class StateChangeEvent {
        private final String oldState;
        private final String newState;
        
        public StateChangeEvent(String oldState, String newState) {
            this.oldState = oldState;
            this.newState = newState;
        }
        
        public String getOldState() { return oldState; }
        public String getNewState() { return newState; }
    }
    
    // Basic component implementations
    public static class TransformComponent implements Component {
        private GameObject gameObject;
        
        @Override
        public void initialize() {
            // Initialize transform component
        }
        
        @Override
        public void update(double deltaTime) {
            // Update transform
        }
        
        @Override
        public void cleanup() {
            // Cleanup transform component
        }
        
        @Override
        public void setGameObject(GameObject gameObject) {
            this.gameObject = gameObject;
        }
        
        @Override
        public GameObject getGameObject() {
            return gameObject;
        }
        
        @Override
        public boolean isActive() {
            return true;
        }
        
        @Override
        public Component clone() {
            return new TransformComponent();
        }
    }
    
    public static class AIComponent implements Component {
        private GameObject gameObject;
        
        @Override
        public void initialize() {
            // Initialize AI component
        }
        
        @Override
        public void update(double deltaTime) {
            // Update AI behavior
        }
        
        @Override
        public void cleanup() {
            // Cleanup AI component
        }
        
        @Override
        public void setGameObject(GameObject gameObject) {
            this.gameObject = gameObject;
        }
        
        @Override
        public GameObject getGameObject() {
            return gameObject;
        }
        
        @Override
        public boolean isActive() {
            return true;
        }
        
        @Override
        public Component clone() {
            return new AIComponent();
        }
    }
}
package com.spacegame.core;

import com.spacegame.util.Logger;
import com.spacegame.graphics.Renderer3D;
import com.spacegame.input.InputManager;
import com.spacegame.audio.AudioEngine;
import com.spacegame.physics.PhysicsEngine;
import com.spacegame.gameobjects.GameObject;
import com.spacegame.gameobjects.Player;
import com.spacegame.gameobjects.Enemy;
import com.spacegame.gameobjects.Projectile;
import com.spacegame.gameobjects.ParticleSystem;
import com.spacegame.gameobjects.SpaceEnvironment;
import com.spacegame.gameobjects.Asteroid;
import com.spacegame.gameobjects.Planet;
import com.spacegame.world.World;
import com.spacegame.world.Level;
import com.spacegame.ui.UIManager;
import com.spacegame.state.GameState;
import com.spacegame.state.MainMenuState;
import com.spacegame.state.PlayState;
import com.spacegame.state.PauseState;
import com.spacegame.state.GameStateManager;
import org.joml.Vector3f;
import org.joml.Matrix4f;
import static org.lwjgl.glfw.GLFW.*;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.Random;

/**
 * Core game engine that manages all game systems and the main game loop
 * Handles rendering, physics, audio, input, and game state management
 */
public class GameEngine {
    
    private final long windowId;
    private final AssetManager assetManager;
    
    // Core systems
    private Renderer3D renderer;
    private InputManager inputManager;
    private AudioEngine audioEngine;
    private PhysicsEngine physicsEngine;
    private UIManager uiManager;
    private GameStateManager stateManager;
    
    // Game world and objects
    private World currentWorld;
    private List<GameObject> gameObjects;
    private List<Projectile> projectiles;
    private ParticleSystem particleSystem;
    private SpaceEnvironment spaceEnvironment;
    private Player player;
    private List<Enemy> enemies;
    
    // Performance tracking
    private double lastFrameTime;
    private int frameCount;
    private double fpsTime;
    private double currentFPS;
    private double averageFPS;
    private int totalFrames;
    private double totalTime;
    
    // Configuration
    private int windowWidth;
    private int windowHeight;
    private boolean running;
    private boolean vsyncEnabled;
    private int targetFPS;
    
    // Camera and view
    private Vector3f cameraPosition;
    private Matrix4f projectionMatrix;
    private Matrix4f viewMatrix;
    
    // Random number generator
    private Random random;
    
    // Game statistics
    private long startTime;
    private int asteroidsDestroyed;
    private int enemiesKilled;
    private int shotsFired;
    private float distanceTraveled;
    private int score;
    
    public GameEngine(long windowId, AssetManager assetManager) {
        this.windowId = windowId;
        this.assetManager = assetManager;
        this.gameObjects = new CopyOnWriteArrayList<>();
        this.projectiles = new ArrayList<>();
        this.enemies = new ArrayList<>();
        this.random = new Random();
        this.vsyncEnabled = true;
        this.targetFPS = 60;
        this.currentFPS = 60.0;
        this.averageFPS = 60.0;
        this.frameCount = 0;
        this.fpsTime = 0.0;
        this.lastFrameTime = 0.0;
        this.totalTime = 0.0;
        this.totalFrames = 0;
        this.startTime = System.currentTimeMillis();
        
        // Initialize camera position
        this.cameraPosition = new Vector3f(0, 0, 5);
        
        Logger.info("GameEngine", "Initializing core game systems...");
    }
    
    public void initialize() throws Exception {
        Logger.info("GameEngine", "Starting game engine initialization...");
        
        // Get actual window dimensions from GLFW
        initializeWindowDimensions();
        
        // Initialize core systems
        initializeRenderer();
        initializeAudio();
        initializePhysics();
        initializeInput();
        initializeUI();
        initializeGameState();
        initializeGameWorld();
        initializePlayer();
        initializeEnemies();
        initializeSpaceEnvironment();
        initializeParticleSystem();
        
        Logger.info("GameEngine", "Game engine initialization complete!");
    }
    
    private void initializeWindowDimensions() {
        // Get actual window dimensions from GLFW
        try {
            int[] width = new int[1];
            int[] height = new int[1];
            
            // Get the window size from GLFW
            glfwGetWindowSize(windowId, width, height);
            
            this.windowWidth = width[0];
            this.windowHeight = height[0];
            
            Logger.info("GameEngine", "Window dimensions initialized: " + windowWidth + "x" + windowHeight);
        } catch (Exception e) {
            // Fallback to default dimensions if GLFW call fails
            Logger.warn("GameEngine", "Failed to get window size from GLFW, using defaults: 1920x1080");
            this.windowWidth = 1920;
            this.windowHeight = 1080;
        }
    }
    
    private void initializeRenderer() throws Exception {
        Logger.info("GameEngine", "Initializing 3D renderer...");
        
        renderer = new Renderer3D();
        renderer.initialize(windowWidth, windowHeight, assetManager);
        
        // Setup projection matrix
        float fov = 60.0f;
        float aspectRatio = (float) windowWidth / windowHeight;
        float nearPlane = 0.1f;
        float farPlane = 1000.0f;
        
        projectionMatrix = new Matrix4f()
            .perspective(fov, aspectRatio, nearPlane, farPlane);
            
        Logger.performance("Renderer initialization", System.nanoTime() - System.nanoTime());
    }
    
    private void initializeAudio() throws Exception {
        Logger.info("GameEngine", "Initializing audio engine...");
        audioEngine = new AudioEngine();
        audioEngine.initialize();
        
        // Load audio assets
        audioEngine.loadSound("laser", "sounds/laser.wav");
        audioEngine.loadSound("explosion", "sounds/explosion.wav");
        audioEngine.loadSound("engine", "sounds/engine.wav");
        audioEngine.loadMusic("background", "music/space_theme.ogg");
        
        Logger.info("GameEngine", "Audio engine initialized successfully");
    }
    
    private void initializePhysics() throws Exception {
        Logger.info("GameEngine", "Initializing physics engine...");
        physicsEngine = new PhysicsEngine();
        physicsEngine.initialize();
        
        // Configure physics settings
        physicsEngine.setGravity(new Vector3f(0, 0, 0)); // No gravity in space
        physicsEngine.setFriction(0.98f);
        physicsEngine.setRestitution(0.5f);
        
        Logger.info("GameEngine", "Physics engine initialized");
    }
    
    private void initializeInput() throws Exception {
        Logger.info("GameEngine", "Initializing input manager...");
        inputManager = new InputManager(windowId);
        inputManager.initialize();
        
        // Setup default key bindings
        setupDefaultControls();
        
        Logger.info("GameEngine", "Input manager initialized");
    }
    
    private void initializeUI() throws Exception {
        Logger.info("GameEngine", "Initializing UI manager...");
        uiManager = new UIManager(windowWidth, windowHeight);
        uiManager.initialize(assetManager);
        
        Logger.info("GameEngine", "UI manager initialized");
    }
    
    private void initializeGameState() throws Exception {
        Logger.info("GameEngine", "Initializing game state manager...");
        stateManager = new GameStateManager();
        
        // Create game states and set initial state
        stateManager.switchToState(GameStateManager.StateType.MAIN_MENU);
        
        Logger.info("GameEngine", "Game state manager initialized");
    }
    
    private void initializeGameWorld() {
        Logger.info("GameEngine", "Initializing game world...");
        
        currentWorld = new World("Space Sector Alpha");
        Level level = new Level(1);
        currentWorld.setCurrentLevel(level);
        
        // Generate initial world content
        generateWorldContent();
        
        Logger.info("GameEngine", "Game world initialized");
    }
    
    private void initializePlayer() {
        Logger.info("GameEngine", "Initializing player...");
        
        player = new Player("Player");
        player.setPosition(new Vector3f(0, 0, 0));
        player.setVelocity(new Vector3f(0, 0, 0));
        player.setHealth(100);
        player.setMaxHealth(100);
        player.setEnergy(100);
        player.setMaxEnergy(100);
        player.setShield(50);
        player.setMaxShield(50);
        
        addGameObject(player);
        
        Logger.info("GameEngine", "Player initialized");
    }
    
    private void initializeEnemies() {
        Logger.info("GameEngine", "Initializing enemies...");
        
        // Create initial wave of enemies
        for (int i = 0; i < 5; i++) {
            createRandomEnemy();
        }
        
        Logger.info("GameEngine", "Enemies initialized");
    }
    
    private void initializeSpaceEnvironment() {
        Logger.info("GameEngine", "Initializing space environment...");
        
        spaceEnvironment = new SpaceEnvironment(assetManager);
        
        // Create planets
        createPlanets();
        
        // Create asteroid fields
        createAsteroidFields();
        
        // Create stars
        createStarField();
        
        Logger.info("GameEngine", "Space environment initialized");
    }
    
    private void initializeParticleSystem() {
        Logger.info("GameEngine", "Initializing particle system...");
        
        particleSystem = new ParticleSystem();
        particleSystem.initialize(1000); // Max 1000 particles
        
        Logger.info("GameEngine", "Particle system initialized");
    }
    
    private void setupDefaultControls() {
        // Movement controls
        inputManager.bindKey("move_forward", 'W');
        inputManager.bindKey("move_backward", 'S');
        inputManager.bindKey("move_left", 'A');
        inputManager.bindKey("move_right", 'D');
        inputManager.bindKey("move_up", ' ');
        inputManager.bindKey("move_down", 'C');
        
        // Combat controls
        inputManager.bindKey("fire", 'J');
        inputManager.bindKey("special_weapon", 'K');
        inputManager.bindKey("boost", 'L');
        
        // Camera controls
        inputManager.bindKey("look_up", 'I');
        inputManager.bindKey("look_down", 'K');
        inputManager.bindKey("look_left", 'J');
        inputManager.bindKey("look_right", 'L');
        
        // Game controls
        inputManager.bindKey("pause", 'P');
        inputManager.bindKey("menu", 'M');
        inputManager.bindKey("fullscreen", 'F');
    }
    
    private void generateWorldContent() {
        // Generate procedural content for the world
        for (int i = 0; i < 20; i++) {
            Vector3f position = new Vector3f(
                (float) (random.nextGaussian() * 100),
                (float) (random.nextGaussian() * 100),
                (float) (random.nextGaussian() * 100)
            );
            createRandomAsteroid(position);
        }
    }
    
    private void createPlanets() {
        // Create several planets at different positions
        String[] planetTypes = {"terrestrial", "gas_giant", "ice_world", "desert"};
        float[] distances = {50, 100, 150, 200};
        
        for (int i = 0; i < planetTypes.length; i++) {
            Vector3f position = new Vector3f(
                distances[i],
                random.nextFloat() * 20 - 10,
                random.nextFloat() * 50 - 25
            );
            
            Planet planet = new Planet(planetTypes[i]);
            planet.setPosition(position);
            planet.setRadius(random.nextFloat() * 10 + 5);
            
            addGameObject(planet);
        }
    }
    
    private void createAsteroidFields() {
        // Create asteroid fields at various locations
        for (int field = 0; field < 3; field++) {
            Vector3f fieldCenter = new Vector3f(
                random.nextFloat() * 200 - 100,
                random.nextFloat() * 200 - 100,
                random.nextFloat() * 200 - 100
            );
            
            for (int i = 0; i < 15; i++) {
                Vector3f offset = new Vector3f(
                    random.nextFloat() * 20 - 10,
                    random.nextFloat() * 20 - 10,
                    random.nextFloat() * 20 - 10
                );
                
                Vector3f position = new Vector3f().add(fieldCenter).add(offset);
                createRandomAsteroid(position);
            }
        }
    }
    
    private void createStarField() {
        // Create a field of distant stars for atmosphere
        for (int i = 0; i < 100; i++) {
            Vector3f position = new Vector3f(
                random.nextFloat() * 1000 - 500,
                random.nextFloat() * 1000 - 500,
                random.nextFloat() * 1000 - 500
            );
            
            // Stars are very distant, so they don't collide
            // Just visual elements
        }
    }
    
    private void createRandomEnemy() {
        Vector3f position = new Vector3f(
            random.nextFloat() * 200 - 100,
            random.nextFloat() * 200 - 100,
            random.nextFloat() * 200 - 100
        );
        
        Enemy enemy = new Enemy("Enemy_" + random.nextInt(1000));
        enemy.setPosition(position);
        enemy.setHealth(random.nextInt(50) + 25);
        enemy.setMaxHealth(100);
        enemy.setDamage(random.nextInt(20) + 10);
        
        enemies.add(enemy);
        addGameObject(enemy);
    }
    
    private void createRandomAsteroid(Vector3f position) {
        Asteroid asteroid = new Asteroid("Asteroid_" + random.nextInt(1000));
        asteroid.setPosition(position);
        asteroid.setSize(random.nextFloat() * 2 + 1);
        asteroid.setHealth((int) (asteroid.getSize() * 25));
        asteroid.setMaxHealth(asteroid.getHealth());
        asteroid.setDamage((int) (asteroid.getSize() * 10));
        
        addGameObject(asteroid);
    }
    
    public void update(double deltaTime) {
        long startTime = System.nanoTime();
        
        try {
            // Update current game state
            stateManager.update((float) deltaTime);
            
            // Update input system
            inputManager.update();
            
            // Update audio
            audioEngine.update();
            
            // Update physics
            physicsEngine.update((float) deltaTime);
            
            // Update game objects
            updateGameObjects(deltaTime);
            
            // Update projectiles
            updateProjectiles(deltaTime);
            
            // Update particles
            particleSystem.update(deltaTime);
            
            // Update camera
            updateCamera(deltaTime);
            
            // Check collisions
            checkCollisions();
            
            // Update UI
            uiManager.update(deltaTime);
            
            // Update statistics
            updateStatistics(deltaTime);
            
        } catch (Exception e) {
            Logger.error("GameEngine", "Error during update", e);
        }
        
        long endTime = System.nanoTime();
        double updateTime = (endTime - startTime) / 1_000_000.0;
        Logger.performance("GameEngine update", updateTime);
        
        // Update FPS tracking
        updateFPS(deltaTime);
    }
    
    public void render() {
        long startTime = System.nanoTime();
        
        try {
            // Clear buffers
            renderer.clear();
            
            // Update view matrix
            updateViewMatrix();
            
            // Render space environment
            spaceEnvironment.render(renderer, viewMatrix, projectionMatrix);
            
            // Render game objects
            renderGameObjects();
            
            // Render projectiles
            renderProjectiles();
            
            // Render particles
            particleSystem.render(renderer, viewMatrix, projectionMatrix);
            
            // Render UI
            uiManager.render(renderer, windowWidth, windowHeight);
            
        } catch (Exception e) {
            Logger.error("GameEngine", "Error during rendering", e);
        }
        
        long endTime = System.nanoTime();
        double renderTime = (endTime - startTime) / 1_000_000.0;
        Logger.performance("GameEngine render", renderTime);
    }
    
    private void updateGameObjects(double deltaTime) {
        for (GameObject obj : gameObjects) {
            if (obj.isActive()) {
                obj.update(deltaTime);
                
                // Apply physics to dynamic objects
                if (obj.isPhysicsObject()) {
                    physicsEngine.applyToGameObject(obj);
                }
            }
        }
        
        // Remove inactive objects
        gameObjects.removeIf(obj -> !obj.isActive());
    }
    
    private void updateProjectiles(double deltaTime) {
        projectiles.removeIf(projectile -> {
            projectile.update(deltaTime);
            
            // Remove projectiles that are out of range or expired
            if (projectile.isExpired() || projectile.getPosition().length() > 1000) {
                return true;
            }
            
            return false;
        });
    }
    
    private void updateCamera(double deltaTime) {
        // Handle camera input
        float sensitivity = 0.1f;
        float moveSpeed = 20.0f;
        
        // Mouse look (if mouse is captured)
        if (inputManager.isMouseCaptured()) {
            float mouseDX = inputManager.getMouseDeltaX();
            float mouseDY = inputManager.getMouseDeltaY();
            
            // Apply mouse look to camera rotation
            cameraPosition.x += mouseDX * sensitivity;
            cameraPosition.y += mouseDY * sensitivity;
            
            // Clamp vertical look
            cameraPosition.y = Math.max(-(float)Math.PI/2 + 0.1f, Math.min((float)Math.PI/2 - 0.1f, cameraPosition.y));
        }
        
        // WASD movement
        Vector3f movement = new Vector3f(0, 0, 0);
        
        if (inputManager.isActionPressed("move_forward")) {
            movement.z -= moveSpeed * deltaTime;
        }
        if (inputManager.isActionPressed("move_backward")) {
            movement.z += moveSpeed * deltaTime;
        }
        if (inputManager.isActionPressed("move_left")) {
            movement.x -= moveSpeed * deltaTime;
        }
        if (inputManager.isActionPressed("move_right")) {
            movement.x += moveSpeed * deltaTime;
        }
        if (inputManager.isActionPressed("move_up")) {
            movement.y += moveSpeed * deltaTime;
        }
        if (inputManager.isActionPressed("move_down")) {
            movement.y -= moveSpeed * deltaTime;
        }
        
        cameraPosition.add(movement);
    }
    
    private void updateViewMatrix() {
        // Simple view matrix based on camera position
        // In a real game, this would include camera rotation and targeting
        viewMatrix = new Matrix4f()
            .lookAt(
                cameraPosition,
                new Vector3f(0, 0, 0),
                new Vector3f(0, 1, 0)
            );
    }
    
    private void checkCollisions() {
        // Check collisions between projectiles and targets
        for (Projectile projectile : new ArrayList<>(projectiles)) {
            for (GameObject target : gameObjects) {
                if (projectile.canHit(target)) {
                    float distance = projectile.getPosition().distance(target.getPosition());
                    if (distance < projectile.getCollisionRadius() + target.getCollisionRadius()) {
                        // Collision detected
                        handleCollision(projectile, target);
                        projectile.setExpired(true);
                        break;
                    }
                }
            }
        }
        
        // Check player collisions
        for (GameObject obj : gameObjects) {
            if (obj != player && obj.isActive()) {
                float distance = player.getPosition().distance(obj.getPosition());
                if (distance < player.getCollisionRadius() + obj.getCollisionRadius()) {
                    handlePlayerCollision(player, obj);
                }
            }
        }
    }
    
    private void handleCollision(Projectile projectile, GameObject target) {
        // Apply damage
        int damage = projectile.getDamage();
        target.takeDamage(damage);
        
        // Create explosion particles
        particleSystem.createExplosion(target.getPosition(), projectile.getType());
        
        // Play sound
        audioEngine.playSound("explosion");
        
        // Update statistics
        if (target instanceof Asteroid) {
            asteroidsDestroyed++;
            score += 10;
        } else if (target instanceof Enemy) {
            enemiesKilled++;
            score += 50;
        }
        
        Logger.debug("GameEngine", "Collision: " + projectile.getType() + " hit " + target.getClass().getSimpleName());
    }
    
    private void handlePlayerCollision(Player player, GameObject obj) {
        if (obj instanceof Asteroid || obj instanceof Enemy) {
            int damage = obj.getDamage();
            player.takeDamage(damage);
            
            // Create collision effect
            particleSystem.createExplosion(obj.getPosition(), "collision");
            
            // Push player away
            Vector3f pushDirection = new Vector3f().sub(player.getPosition()).normalize();
            pushDirection.mul(50.0f);
            player.getVelocity().add(pushDirection);
            
            Logger.debug("GameEngine", "Player collision with " + obj.getClass().getSimpleName() + " for " + damage + " damage");
        }
    }
    
    private void renderGameObjects() {
        for (GameObject obj : gameObjects) {
            if (obj.isActive() && obj.isVisible()) {
                obj.render(renderer, viewMatrix, projectionMatrix);
            }
        }
    }
    
    private void renderProjectiles() {
        for (Projectile projectile : projectiles) {
            if (projectile.isActive()) {
                projectile.render(renderer, viewMatrix, projectionMatrix);
            }
        }
    }
    
    private void updateStatistics(double deltaTime) {
        totalTime = (System.currentTimeMillis() - startTime) / 1000.0;
        
        // Calculate distance traveled
        if (player != null && player.isActive()) {
            distanceTraveled += player.getVelocity().length() * (float) deltaTime;
        }
        
        // Update average FPS
        averageFPS = (averageFPS * totalFrames + currentFPS) / (totalFrames + 1);
        totalFrames++;
    }
    
    private void updateFPS(double deltaTime) {
        frameCount++;
        fpsTime += deltaTime;
        
        if (fpsTime >= 1.0) {
            currentFPS = frameCount / fpsTime;
            frameCount = 0;
            fpsTime = 0.0;
        }
    }
    
    // Input handling methods
    public void handleKeyPress(int key, int scancode, int mods) {
        if (stateManager != null) {
            stateManager.handleKeyPress(key, scancode, mods);
        }
        
        // Handle global key presses
        switch (key) {
            case 'P': // Pause
                if (stateManager.getCurrentState() instanceof PlayState) {
                    stateManager.switchToState(GameStateManager.StateType.PAUSE);
                } else if (stateManager.getCurrentState() instanceof PauseState) {
                    stateManager.switchToState(GameStateManager.StateType.PLAY);
                }
                break;
                
            case 'F': // Fullscreen toggle
                toggleFullscreen();
                break;
                
            case 'M': // Menu
                if (stateManager.getCurrentState() instanceof PlayState) {
                    stateManager.switchToState(GameStateManager.StateType.MAIN_MENU);
                }
                break;
        }
    }
    
    public void handleKeyRelease(int key, int scancode, int mods) {
        if (stateManager != null) {
            stateManager.handleKeyRelease(key, scancode, mods);
        }
    }
    
    public void handleMouseMove(double xpos, double ypos) {
        inputManager.updateMousePosition(xpos, ypos);
        
        if (stateManager != null) {
            stateManager.handleMouseMove(xpos, ypos);
        }
    }
    
    public void handleMousePress(int button, int mods) {
        if (stateManager != null) {
            stateManager.handleMousePress(button, mods, inputManager.getMouseX(), inputManager.getMouseY());
        }
    }
    
    public void handleMouseRelease(int button, int mods) {
        if (stateManager != null) {
            stateManager.handleMouseRelease(button, mods, inputManager.getMouseX(), inputManager.getMouseY());
        }
    }
    
    public void handleMouseScroll(double xoffset, double yoffset) {
        if (stateManager != null) {
            stateManager.handleMouseScroll(xoffset, yoffset);
        }
    }
    
    public void handleWindowResize(int width, int height) {
        this.windowWidth = width;
        this.windowHeight = height;
        
        // Update projection matrix
        float aspectRatio = (float) width / height;
        float fov = 60.0f;
        float nearPlane = 0.1f;
        float farPlane = 1000.0f;
        
        projectionMatrix = new Matrix4f()
            .perspective(fov, aspectRatio, nearPlane, farPlane);
        
        // Update UI
        if (uiManager != null) {
            uiManager.handleResize(width, height);
        }
    }
    
    // Utility methods
    public void addGameObject(GameObject obj) {
        gameObjects.add(obj);
        obj.setId(gameObjects.size());
    }
    
    public void removeGameObject(GameObject obj) {
        gameObjects.remove(obj);
    }
    
    public void addProjectile(Projectile projectile) {
        projectiles.add(projectile);
    }
    
    public void fireProjectile(Vector3f position, Vector3f direction, String type, GameObject owner) {
        Projectile projectile = new Projectile(type);
        projectile.setPosition(new Vector3f(position));
        projectile.setDirection(new Vector3f(direction).normalize());
        projectile.setOwner(owner);
        projectile.setSpeed(100.0f);
        projectile.setDamage(25);
        projectile.setRange(200.0f);
        
        addProjectile(projectile);
        shotsFired++;
    }
    
    public void toggleFullscreen() {
        // Implementation for fullscreen toggle
        Logger.info("GameEngine", "Fullscreen toggle requested");
    }
    
    public void setVSync(boolean enabled) {
        this.vsyncEnabled = enabled;
    }
    
    public void setTargetFPS(int fps) {
        this.targetFPS = fps;
    }
    
    // Getters for game systems
    public Renderer3D getRenderer() { return renderer; }
    public InputManager getInputManager() { return inputManager; }
    public AudioEngine getAudioEngine() { return audioEngine; }
    public PhysicsEngine getPhysicsEngine() { return physicsEngine; }
    public UIManager getUIManager() { return uiManager; }
    public GameStateManager getStateManager() { return stateManager; }
    public Player getPlayer() { return player; }
    public World getCurrentWorld() { return currentWorld; }
    public SpaceEnvironment getSpaceEnvironment() { return spaceEnvironment; }
    public ParticleSystem getParticleSystem() { return particleSystem; }
    public List<GameObject> getGameObjects() { return new ArrayList<>(gameObjects); }
    public List<Projectile> getProjectiles() { return new ArrayList<>(projectiles); }
    
    // Getters for statistics
    public int getAsteroidsDestroyed() { return asteroidsDestroyed; }
    public int getEnemiesKilled() { return enemiesKilled; }
    public int getShotsFired() { return shotsFired; }
    public float getDistanceTraveled() { return distanceTraveled; }
    public int getScore() { return score; }
    public double getCurrentFPS() { return currentFPS; }
    public double getAverageFPS() { return averageFPS; }
    public long getPlayTime() { return System.currentTimeMillis() - startTime; }
    
    public void cleanup() {
        Logger.info("GameEngine", "Cleaning up game engine...");
        
        // Clean up game objects
        for (GameObject obj : gameObjects) {
            if (obj != null) {
                obj.cleanup();
            }
        }
        gameObjects.clear();
        
        // Clean up projectiles
        projectiles.clear();
        
        // Clean up systems
        if (stateManager != null) stateManager.cleanup();
        if (uiManager != null) uiManager.cleanup();
        if (physicsEngine != null) physicsEngine.cleanup();
        if (audioEngine != null) audioEngine.cleanup();
        if (renderer != null) renderer.cleanup();
        
        Logger.info("GameEngine", "Game engine cleanup complete");
    }
}
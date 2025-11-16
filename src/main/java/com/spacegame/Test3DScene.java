package com.spacegame;

import com.spacegame.graphics.CubeRenderer3D;
import com.spacegame.math.Camera3D;
import com.spacegame.graphics.StarfieldRenderer2D;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWKeyCallback;
import org.lwjgl.glfw.GLFWMouseButtonCallback;
import org.lwjgl.opengl.GL;

import static org.lwjgl.opengl.GL11.*;

/**
 * Test3DScene - 3D Scene with Camera Controls and Rotating Cubes
 * Part of Phase 3: 3D Rendering Implementation
 * Demonstrates full 3D capabilities with camera movement and lighting
 */
public class Test3DScene {
    private long window;
    private Camera3D camera;
    private CubeRenderer3D cubeRenderer;
    private StarfieldRenderer2D starfieldBackground;
    
    private GLFWKeyCallback keyCallback;
    private GLFWMouseButtonCallback mouseCallback;
    
    // Input state
    private boolean[] keys = new boolean[1024];
    private boolean mouseCaptured = false;
    private float mouseSensitivity = 0.1f;
    private float lastMouseX = 0;
    private float lastMouseY = 0;
    
    // Timing
    private long lastTime = 0;
    private float[] deltaTime = {0};
    
    // Scene objects
    private float time = 0.0f;
    private final int ASTEROID_COUNT = 20;
    private float[][] asteroidPositions = new float[ASTEROID_COUNT][3];
    private float[] asteroidRotations = new float[ASTEROID_COUNT];
    private float[] asteroidScales = new float[ASTEROID_COUNT];
    
    // Light position
    private float[] lightPos = {5.0f, 5.0f, 2.0f};
    
    public void run() {
        System.out.println("========================================");
        System.out.println("TEST 3D SCENE - 3D SPACE GAME");
        System.out.println("========================================");
        System.out.println("WASD - Move camera");
        System.out.println("Arrow Keys - Rotate camera");
        System.out.println("SHIFT - Move faster");
        System.out.println("SPACE - Move up");
        System.out.println("CTRL - Move down");
        System.out.println("ESC - Exit");
        System.out.println("");
        System.out.println("Features:");
        System.out.println("- 3D rotating cubes (asteroids)");
        System.out.println("- Dynamic camera controls");
        System.out.println("- Realistic lighting");
        System.out.println("- 2D starfield background");
        System.out.println("- 60 FPS smooth animation");
        System.out.println("========================================");
        System.out.println("");
        
        init();
        loop();
        cleanup();
    }
    
    private void init() {
        System.out.println("Initializing 3D scene...");
        
        // Initialize GLFW
        if (!GLFW.glfwInit()) {
            throw new IllegalStateException("Unable to initialize GLFW");
        }

        // Configure GLFW
        GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MAJOR, 3);
        GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MINOR, 3);
        GLFW.glfwWindowHint(GLFW.GLFW_OPENGL_PROFILE, GLFW.GLFW_OPENGL_CORE_PROFILE);
        
        String currentOS = getCurrentOS();
        if (currentOS.equals("macosx")) {
            GLFW.glfwWindowHint(GLFW.GLFW_OPENGL_FORWARD_COMPAT, GLFW.GLFW_TRUE);
        }

        // Create window
        window = GLFW.glfwCreateWindow(800, 600, "3D Scene Test - Space Explorer", 0, 0);
        if (window == 0) {
            throw new RuntimeException("Failed to create window");
        }

        // Make OpenGL context current
        GLFW.glfwMakeContextCurrent(window);
        GL.createCapabilities();

        // Configure OpenGL
        glEnable(GL_DEPTH_TEST);
        glEnable(GL_CULL_FACE);
        glCullFace(GL_BACK);
        glClearColor(0.05f, 0.05f, 0.1f, 1.0f); // Deep space blue
        
        // Initialize camera
        camera = new Camera3D(0, 0, -5);
        camera.setMovementSpeed(3.0f);
        camera.setRotationSpeed(1.5f);
        
        // Initialize cube renderer
        cubeRenderer = new CubeRenderer3D();
        
        // Initialize starfield background
        starfieldBackground = new StarfieldRenderer2D(1000);
        
        // Create asteroid field
        generateAsteroids();
        
        // Setup input callbacks
        setupCallbacks();
        
        // Calculate timing
        lastTime = System.nanoTime();
        
        System.out.println("3D scene initialized successfully");
    }
    
    private void setupCallbacks() {
        // Keyboard callback
        keyCallback = new GLFWKeyCallback() {
            @Override
            public void invoke(long window, int key, int scancode, int action, int mods) {
                if (key == GLFW.GLFW_KEY_ESCAPE && action == GLFW.GLFW_PRESS) {
                    GLFW.glfwSetWindowShouldClose(window, true);
                    return;
                }
                
                if (action == GLFW.GLFW_PRESS) {
                    keys[key] = true;
                } else if (action == GLFW.GLFW_RELEASE) {
                    keys[key] = false;
                }
            }
        };
        
        // Mouse button callback
        mouseCallback = new GLFWMouseButtonCallback() {
            @Override
            public void invoke(long window, int button, int action, int mods) {
                if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT && action == GLFW.GLFW_PRESS) {
                    mouseCaptured = !mouseCaptured;
                    GLFW.glfwSetInputMode(window, GLFW.GLFW_CURSOR, 
                        mouseCaptured ? GLFW.GLFW_CURSOR_DISABLED : GLFW.GLFW_CURSOR_NORMAL);
                }
            }
        };
        
        GLFW.glfwSetKeyCallback(window, keyCallback);
        GLFW.glfwSetMouseButtonCallback(window, mouseCallback);
        
        // Disable cursor initially
        GLFW.glfwSetInputMode(window, GLFW.GLFW_CURSOR, GLFW.GLFW_CURSOR_DISABLED);
        mouseCaptured = true;
    }
    
    private void generateAsteroids() {
        System.out.println("Generating asteroid field...");
        
        java.util.Random random = new java.util.Random();
        
        for (int i = 0; i < ASTEROID_COUNT; i++) {
            // Random position in 3D space around origin
            asteroidPositions[i][0] = (random.nextFloat() - 0.5f) * 20.0f; // -10 to 10
            asteroidPositions[i][1] = (random.nextFloat() - 0.5f) * 20.0f;
            asteroidPositions[i][2] = (random.nextFloat() - 0.5f) * 20.0f;
            
            // Random scale (0.1 to 2.0)
            asteroidScales[i] = 0.1f + random.nextFloat() * 1.9f;
            
            // Random rotation speed
            asteroidRotations[i] = random.nextFloat() * 6.28f;
        }
        
        System.out.println("Generated " + ASTEROID_COUNT + " asteroids");
    }
    
    private void loop() {
        System.out.println("Starting 3D rendering loop...");
        
        while (!GLFW.glfwWindowShouldClose(window)) {
            // Calculate delta time
            long currentTime = System.nanoTime();
            deltaTime[0] = (currentTime - lastTime) / 1_000_000_000.0f;
            lastTime = currentTime;
            
            // Update camera
            updateCamera(deltaTime[0]);
            
            // Update asteroids
            time += deltaTime[0];
            for (int i = 0; i < ASTEROID_COUNT; i++) {
                asteroidRotations[i] += deltaTime[0];
            }
            
            // Render frame
            render();
            
            // Swap buffers and poll events
            GLFW.glfwSwapBuffers(window);
            GLFW.glfwPollEvents();
        }
        
        System.out.println("3D rendering loop ended");
    }
    
    private void updateCamera(float deltaTime) {
        float speed = camera.getMovementSpeed();
        if (keys[GLFW.GLFW_KEY_LEFT_SHIFT] || keys[GLFW.GLFW_KEY_RIGHT_SHIFT]) {
            speed *= 2.0f; // Boost speed with shift
        }
        
        // Movement
        if (keys[GLFW.GLFW_KEY_W]) camera.moveForward(deltaTime * speed);
        if (keys[GLFW.GLFW_KEY_S]) camera.moveBackward(deltaTime * speed);
        if (keys[GLFW.GLFW_KEY_A]) camera.moveLeft(deltaTime * speed);
        if (keys[GLFW.GLFW_KEY_D]) camera.moveRight(deltaTime * speed);
        if (keys[GLFW.GLFW_KEY_SPACE]) camera.moveUp(deltaTime * speed);
        if (keys[GLFW.GLFW_KEY_LEFT_CONTROL] || keys[GLFW.GLFW_KEY_RIGHT_CONTROL]) {
            camera.moveDown(deltaTime * speed);
        }
        
        // Rotation with arrow keys
        if (keys[GLFW.GLFW_KEY_LEFT]) camera.rotateYaw(-deltaTime * 0.1f);
        if (keys[GLFW.GLFW_KEY_RIGHT]) camera.rotateYaw(deltaTime * 0.1f);
        if (keys[GLFW.GLFW_KEY_UP]) camera.rotatePitch(deltaTime * 0.1f);
        if (keys[GLFW.GLFW_KEY_DOWN]) camera.rotatePitch(-deltaTime * 0.1f);
    }
    
    private void render() {
        // Clear color and depth buffers
        glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);
        
        // Get camera matrices
        float[] viewMatrix = camera.getViewMatrix();
        float[] projectionMatrix = camera.getProjectionMatrix();
        float[] cameraPos = camera.getPosition();
        
        // Render 2D starfield background first
        starfieldBackground.render(0.02f, 0.02f, 0.05f, 1.0f); // Deep space blue background
        
        // Render asteroids
        for (int i = 0; i < ASTEROID_COUNT; i++) {
            float[] rotation = { 
                asteroidRotations[i] * 0.7f,
                asteroidRotations[i] * 0.5f,
                asteroidRotations[i] * 0.3f
            };
            
            cubeRenderer.renderCube(
                asteroidPositions[i],
                rotation,
                asteroidScales[i],
                viewMatrix,
                projectionMatrix,
                cameraPos,
                lightPos
            );
        }
    }
    
    private void cleanup() {
        System.out.println("Cleaning up 3D scene...");
        
        // Cleanup cube renderer
        if (cubeRenderer != null) {
            cubeRenderer.cleanup();
        }
        
        // Cleanup callbacks
        if (keyCallback != null) keyCallback.free();
        if (mouseCallback != null) mouseCallback.free();
        
        // Terminate GLFW
        GLFW.glfwTerminate();
        
        System.out.println("3D scene cleanup complete");
    }
    
    private String getCurrentOS() {
        String os = System.getProperty("os.name").toLowerCase();
        if (os.contains("win")) return "windows";
        if (os.contains("nix") || os.contains("nux")) return "linux";
        if (os.contains("mac")) return "macosx";
        return "unknown";
    }
}
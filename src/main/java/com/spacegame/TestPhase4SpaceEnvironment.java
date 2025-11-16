package com.spacegame;

import com.spacegame.math.Camera3D;
import com.spacegame.math.MatrixMath;
import com.spacegame.graphics.CubeRenderer3D;
import com.spacegame.graphics.StarfieldRenderer2D;

import org.lwjgl.glfw.*;
import org.lwjgl.opengl.GL;
import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL20.*;
import static org.lwjgl.glfw.GLFW.*;

import java.util.ArrayList;
import java.util.Random;

/**
 * Ultimate 3D Space Environment Test - Showcasing Planets, Nebulae, and Star Systems
 * This test demonstrates the full Phase 4 3D space environment with multiple star systems
 */
public class TestPhase4SpaceEnvironment {
    
    private long window;
    private Camera3D camera;
    private CubeRenderer3D cubeRenderer;
    private StarfieldRenderer2D starfieldBackground;
    
    // Phase 4 enhancements
    private ArrayList<StarSystem> starSystems;
    private Random random;
    private float elapsedTime;
    private float deltaTime;
    private long lastFrameTime;
    
    // Scene configuration
    private static final int INITIAL_SYSTEM_COUNT = 5;
    private static final float SYSTEM_SPACING = 2500.0f; // Distance between star systems
    private static final float CAMERA_START_X = 0.0f;
    private static final float CAMERA_START_Y = 0.0f;
    private static final float CAMERA_START_Z = 0.0f;
    
    // Performance tracking
    private int fps;
    private long fpsCounter;
    private float fpsTimer;
    
    public TestPhase4SpaceEnvironment() {
        random = new Random();
        elapsedTime = 0.0f;
        deltaTime = 0.0f;
        lastFrameTime = System.currentTimeMillis();
        fpsCounter = 0;
        fps = 0;
        fpsTimer = 0.0f;
        
        starSystems = new ArrayList<>();
    }
    
    public void run() {
        System.out.println("=== Phase 4: Ultimate 3D Space Environment ===");
        System.out.println("Initializing enhanced 3D scene with planets, nebulae, and star systems...");
        
        // Initialize GLFW
        if (!glfwInit()) {
            throw new RuntimeException("Failed to initialize GLFW");
        }
        
        // Configure GLFW
        glfwWindowHint(GLFW_CONTEXT_VERSION_MAJOR, 3);
        glfwWindowHint(GLFW_CONTEXT_VERSION_MINOR, 3);
        glfwWindowHint(GLFW_OPENGL_PROFILE, GLFW_OPENGL_CORE_PROFILE);
        glfwWindowHint(GLFW_VISIBLE, GLFW_FALSE);
        
        // Create window
        window = glfwCreateWindow(1920, 1080, "Phase 4: Ultimate 3D Space Environment", 0, 0);
        if (window == 0) {
            throw new RuntimeException("Failed to create GLFW window");
        }
        
        // Set window position
        GLFWVidMode videoMode = glfwGetVideoMode(glfwGetPrimaryMonitor());
        glfwSetWindowPos(window, 
            (videoMode.width() - 1920) / 2, 
            (videoMode.height() - 1080) / 2
        );
        
        // Show window
        glfwShowWindow(window);
        
        // Make current context
        glfwMakeContextCurrent(window);
        glfwSwapInterval(1); // VSync
        
        // Create input callbacks
        setupInputCallbacks();
        
        // Initialize OpenGL
        GL.createCapabilities();
        glEnable(GL_DEPTH_TEST);
        glDepthFunc(GL_LEQUAL);
        glEnable(GL_BLEND);
        glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);
        glClearColor(0.02f, 0.02f, 0.1f, 1.0f); // Deep space blue
        
        // Initialize components
        initializeCamera();
        initializeStarfield();
        initializeCubeRenderer();
        generateStarSystems();
        
        System.out.println("Phase 4 initialization complete!");
        System.out.println("Generated " + starSystems.size() + " star systems");
        System.out.println("Controls: WASD=move, Arrow keys=rotate, Space/Ctrl=up/down, Shift=boost, ESC=quit");
        
        // Main loop
        mainLoop();
        
        // Cleanup
        cleanup();
    }
    
    private void initializeCamera() {
        camera = new Camera3D(
            CAMERA_START_X, 
            CAMERA_START_Y, 
            CAMERA_START_Z
        );
        camera.setMovementSpeed(50.0f); // Faster for exploration
    }
    
    private void initializeStarfield() {
        starfieldBackground = new StarfieldRenderer2D(300); // More stars for better atmosphere
    }
    
    private void initializeCubeRenderer() {
        cubeRenderer = new CubeRenderer3D();
    }
    
    private void generateStarSystems() {
        System.out.println("Generating multiple star systems...");
        
        for (int i = 0; i < INITIAL_SYSTEM_COUNT; i++) {
            // Position systems in a rough galaxy pattern
            float angle = (float)(i * Math.PI * 2 / INITIAL_SYSTEM_COUNT);
            float distance = 800.0f + (float)(i * SYSTEM_SPACING);
            
            float x = (float)Math.cos(angle) * distance;
            float z = (float)Math.sin(angle) * distance;
            float y = (float)((random.nextDouble() - 0.5) * 600.0f);
            
            // Choose system type with variety
            String[] systemTypes = {"single_star", "binary_system", "nebula_birth", "young_system"};
            String systemType = systemTypes[random.nextInt(systemTypes.length)];
            
            String systemName = "System-" + String.format("%02d", i + 1);
            StarSystem system = new StarSystem(systemName, x, y, z, systemType);
            starSystems.add(system);
            
            System.out.println("Generated " + systemType + ": " + systemName + 
                " at (" + String.format("%.0f", x) + ", " + String.format("%.0f", y) + ", " + String.format("%.0f", z) + ")");
        }
        
        // Add some scattered systems for exploration
        for (int i = 0; i < 3; i++) {
            float x = (float)((random.nextDouble() - 0.5) * 8000.0f);
            float y = (float)((random.nextDouble() - 0.5) * 2000.0f);
            float z = (float)((random.nextDouble() - 0.5) * 8000.0f);
            
            // Make sure they're not too close to existing systems
            boolean tooClose = false;
            for (StarSystem existing : starSystems) {
                float dx = x - existing.systemCenterX;
                float dy = y - existing.systemCenterY;
                float dz = z - existing.systemCenterZ;
                float distance = (float)Math.sqrt(dx*dx + dy*dy + dz*dz);
                if (distance < 1500.0f) {
                    tooClose = true;
                    break;
                }
            }
            
            if (!tooClose) {
                String systemType = StarSystem.SYSTEM_TYPES[random.nextInt(StarSystem.SYSTEM_TYPES.length)];
                String systemName = "Remote-" + String.format("%02d", i + 1);
                StarSystem system = new StarSystem(systemName, x, y, z, systemType);
                starSystems.add(system);
                
                System.out.println("Generated remote " + systemType + ": " + systemName);
            }
        }
    }
    
    private void setupInputCallbacks() {
        glfwSetFramebufferSizeCallback(window, (window, width, height) -> {
            glViewport(0, 0, width, height);
        });
        
        glfwSetKeyCallback(window, (window, key, scancode, action, mods) -> {
            if (key == GLFW_KEY_ESCAPE && action == GLFW_PRESS) {
                glfwSetWindowShouldClose(window, true);
            }
        });
    }
    
    private void mainLoop() {
        System.out.println("Starting Phase 4 rendering loop...");
        
        while (!glfwWindowShouldClose(window)) {
            // Calculate delta time
            long currentTime = System.currentTimeMillis();
            deltaTime = (currentTime - lastFrameTime) / 1000.0f;
            lastFrameTime = currentTime;
            elapsedTime += deltaTime;
            fpsTimer += deltaTime;
            fpsCounter++;
            
            if (fpsTimer >= 1.0f) {
                fps = (int)(fpsCounter / fpsTimer);
                fpsCounter = 0;
                fpsTimer = 0.0f;
            }
            
            // Handle input
            handleInput();
            
            // Update
            update(deltaTime);
            
            // Render
            render();
            
            // Swap buffers
            glfwSwapBuffers(window);
            glfwPollEvents();
        }
    }
    
    private void handleInput() {
        float speed = camera.getMovementSpeed();
        
        if (glfwGetKey(window, GLFW_KEY_LEFT_SHIFT) == GLFW_PRESS) {
            speed *= 2.0f; // Boost
        }
        
        // Movement
        if (glfwGetKey(window, GLFW_KEY_W) == GLFW_PRESS) {
            camera.moveForward(speed * deltaTime);
        }
        if (glfwGetKey(window, GLFW_KEY_S) == GLFW_PRESS) {
            camera.moveBackward(speed * deltaTime);
        }
        if (glfwGetKey(window, GLFW_KEY_A) == GLFW_PRESS) {
            camera.moveLeft(speed * deltaTime);
        }
        if (glfwGetKey(window, GLFW_KEY_D) == GLFW_PRESS) {
            camera.moveRight(speed * deltaTime);
        }
        if (glfwGetKey(window, GLFW_KEY_SPACE) == GLFW_PRESS) {
            camera.moveUp(speed * deltaTime);
        }
        if (glfwGetKey(window, GLFW_KEY_LEFT_CONTROL) == GLFW_PRESS) {
            camera.moveDown(speed * deltaTime);
        }
        
        // Rotation with arrow keys
        if (glfwGetKey(window, GLFW_KEY_UP) == GLFW_PRESS) {
            camera.rotatePitch(deltaTime * 50.0f);
        }
        if (glfwGetKey(window, GLFW_KEY_DOWN) == GLFW_PRESS) {
            camera.rotatePitch(-deltaTime * 50.0f);
        }
        if (glfwGetKey(window, GLFW_KEY_LEFT) == GLFW_PRESS) {
            camera.rotateYaw(-deltaTime * 50.0f);
        }
        if (glfwGetKey(window, GLFW_KEY_RIGHT) == GLFW_PRESS) {
            camera.rotateYaw(deltaTime * 50.0f);
        }
    }
    
    private void update(float deltaTime) {
        // Update all star systems
        for (StarSystem system : starSystems) {
            system.update(deltaTime);
        }
    }
    
    private void render() {
        glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);
        
        // Render 2D starfield background first (furthest back)
        starfieldBackground.render(0.02f, 0.02f, 0.1f, 1.0f);
        
        // Render 3D star systems
        int visibleSystems = 0;
        int totalStars = 0;
        int totalPlanets = 0;
        int totalNebulae = 0;
        
        // Calculate projection matrix
        float[] projectionMatrix = camera.getProjectionMatrix();
        
        for (StarSystem system : starSystems) {
            if (system.isInView(camera)) {
                system.render(camera, projectionMatrix, elapsedTime);
                visibleSystems++;
                totalStars += system.getStars().size();
                totalPlanets += system.getPlanets().size();
                totalNebulae += system.getNebulae().size();
            }
        }
        
        // Debug info (optional - can be disabled)
        if ((int)(elapsedTime * 2) % 2 == 0) { // Show every 0.5 seconds
            float[] cameraPos = camera.getPosition();
            System.out.printf("FPS: %d | Camera: (%.0f, %.0f, %.0f) | Systems: %d/%d | Stars: %d | Planets: %d | Nebulae: %d%n",
                fps, cameraPos[0], cameraPos[1], cameraPos[2],
                visibleSystems, starSystems.size(), totalStars, totalPlanets, totalNebulae);
        }
    }
    
    private void cleanup() {
        System.out.println("Cleaning up Phase 4 resources...");
        
        // Clean up all star systems
        for (StarSystem system : starSystems) {
            system.cleanup();
        }
        
        // Clean up other components
        if (cubeRenderer != null) {
            cubeRenderer.cleanup();
        }
        
        if (starfieldBackground != null) {
            starfieldBackground.cleanup();
        }
        
        // Terminate GLFW
        glfwDestroyWindow(window);
        glfwTerminate();
        
        System.out.println("Phase 4 cleanup complete!");
    }
    
    public static void main(String[] args) {
        System.out.println("=== Phase 4: Ultimate 3D Space Environment Test ===");
        System.out.println("Features:");
        System.out.println("- Multiple interconnected star systems");
        System.out.println("- Realistic planets with different types and atmospheres");
        System.out.println("- Beautiful nebulae with animated particle effects");
        System.out.println("- Various star types (yellow dwarfs, red giants, blue giants, etc.)");
        System.out.println("- Enhanced lighting and atmospheric effects");
        System.out.println("- Real-time scene updates and animations");
        System.out.println("- System discovery and exploration gameplay");
        System.out.println();
        
        try {
            TestPhase4SpaceEnvironment test = new TestPhase4SpaceEnvironment();
            test.run();
        } catch (Exception e) {
            System.err.println("Error running Phase 4 test: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

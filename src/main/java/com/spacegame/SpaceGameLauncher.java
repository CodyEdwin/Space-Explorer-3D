package com.spacegame;

import com.spacegame.core.GameEngine;
import com.spacegame.core.AssetManager;
import com.spacegame.util.Logger;
import org.lwjgl.glfw.GLFWErrorCallback;
import org.lwjgl.opengl.GL;

import static org.lwjgl.glfw.GLFW.*;
import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.system.MemoryUtil.NULL;

/**
 * Main entry point for the 3D Space Exploration Game
 * Initializes the game engine and starts the main game loop
 */
public class SpaceGameLauncher {
    
    private static final int WINDOW_WIDTH = 1920;
    private static final int WINDOW_HEIGHT = 1080;
    private static final String WINDOW_TITLE = "3D Space Explorer - Ultimate Edition";
    
    private long windowId;
    private GameEngine gameEngine;
    private AssetManager assetManager;
    private static String nativeLibraryPath;
    
    /**
     * Extract and load LWJGL native libraries from the shaded JAR
     */
    private void extractAndLoadNatives() throws Exception {
        try {
            // Create temporary directory for native libraries
            java.io.File tempDir = new java.io.File(System.getProperty("java.io.tmpdir"), "lwjgl-natives-" + System.currentTimeMillis());
            tempDir.mkdirs();
            nativeLibraryPath = tempDir.getAbsolutePath();
            
            // Detect operating system and extract appropriate native libraries
            String os = System.getProperty("os.name").toLowerCase();
            String platform;
            
            if (os.contains("win")) {
                platform = "windows";
                Logger.info("LWJGL", "Detected Windows - extracting Windows native libraries");
            } else if (os.contains("mac") || os.contains("darwin")) {
                platform = "macos";
                Logger.info("LWJGL", "Detected macOS - extracting macOS native libraries");
            } else {
                platform = "linux";
                Logger.info("LWJGL", "Detected Linux - extracting Linux native libraries");
            }
            
            // Extract native libraries for the detected platform
            if ("windows".equals(platform)) {
                extractNativeLibrary("windows/x64/org/lwjgl/lwjgl.dll", tempDir, "lwjgl.dll");
                extractNativeLibrary("windows/x64/org/lwjgl/glfw/glfw.dll", tempDir, "glfw.dll");
                extractNativeLibrary("windows/x64/org/lwjgl/openal/OpenAL.dll", tempDir, "OpenAL.dll");
                extractNativeLibrary("windows/x64/org/lwjgl/opengl/lwjgl_opengl.dll", tempDir, "lwjgl_opengl.dll");
                extractNativeLibrary("windows/x64/org/lwjgl/stb/lwjgl_stb.dll", tempDir, "lwjgl_stb.dll");
            } else if ("macos".equals(platform)) {
                extractNativeLibrary("macos/x64/org/lwjgl/liblwjgl.dylib", tempDir, "liblwjgl.dylib");
                extractNativeLibrary("macos/x64/org/lwjgl/glfw/libglfw.dylib", tempDir, "libglfw.dylib");
                extractNativeLibrary("macos/x64/org/lwjgl/openal/libopenal.dylib", tempDir, "libopenal.dylib");
                extractNativeLibrary("macos/x64/org/lwjgl/opengl/liblwjgl_opengl.dylib", tempDir, "liblwjgl_opengl.dylib");
                extractNativeLibrary("macos/x64/org/lwjgl/stb/liblwjgl_stb.dylib", tempDir, "liblwjgl_stb.dylib");
            } else { // linux
                extractNativeLibrary("linux/x64/org/lwjgl/liblwjgl.so", tempDir, "liblwjgl.so");
                extractNativeLibrary("linux/x64/org/lwjgl/glfw/libglfw.so", tempDir, "libglfw.so");
                extractNativeLibrary("linux/x64/org/lwjgl/openal/libopenal.so", tempDir, "libopenal.so");
                extractNativeLibrary("linux/x64/org/lwjgl/opengl/liblwjgl_opengl.so", tempDir, "liblwjgl_opengl.so");
                extractNativeLibrary("linux/x64/org/lwjgl/stb/liblwjgl_stb.so", tempDir, "liblwjgl_stb.so");
            }
            
            // Set the library path for LWJGL
            System.setProperty("org.lwjgl.librarypath", nativeLibraryPath);
            System.setProperty("java.library.path", nativeLibraryPath + ":" + System.getProperty("java.library.path"));
            
            Logger.info("LWJGL", "Native libraries extracted to: " + nativeLibraryPath);
            
        } catch (Exception e) {
            Logger.error("LWJGL", "Failed to extract native libraries: " + e.getMessage());
            // Don't throw the exception - let LWJGL try its default loading mechanism
            Logger.warn("LWJGL", "Continuing with default LWJGL library loading...");
        }
    }
    
    /**
     * Extract a native library from the JAR to the temp directory
     */
    private void extractNativeLibrary(String resourcePath, java.io.File targetDir, String fileName) throws Exception {
        java.io.InputStream inputStream = getClass().getClassLoader().getResourceAsStream(resourcePath);
        if (inputStream == null) {
            throw new Exception("Native library not found: " + resourcePath);
        }
        
        java.io.File targetFile = new java.io.File(targetDir, fileName);
        try (java.io.FileOutputStream outputStream = new java.io.FileOutputStream(targetFile)) {
            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }
        }
        inputStream.close();
        
        // Make the library executable on Unix systems
        if (!System.getProperty("os.name").toLowerCase().contains("windows")) {
            targetFile.setExecutable(true);
        }
    }
    
    /**
     * Clean up extracted native libraries
     */
    private void cleanupNatives() {
        if (nativeLibraryPath != null) {
            try {
                java.io.File nativeDir = new java.io.File(nativeLibraryPath);
                if (nativeDir.exists()) {
                    deleteDirectory(nativeDir);
                    Logger.info("LWJGL", "Cleaned up native libraries from: " + nativeLibraryPath);
                }
            } catch (Exception e) {
                Logger.warn("LWJGL", "Failed to clean up native libraries: " + e.getMessage());
            }
        }
    }
    
    /**
     * Recursively delete a directory
     */
    private void deleteDirectory(java.io.File directory) {
        if (directory.isDirectory()) {
            java.io.File[] files = directory.listFiles();
            if (files != null) {
                for (java.io.File file : files) {
                    if (file.isDirectory()) {
                        deleteDirectory(file);
                    } else {
                        file.delete();
                    }
                }
            }
        }
        directory.delete();
    }

    public static void main(String[] args) {
        Logger.info("=== 3D SPACE EXPLORATION GAME LAUNCHER ===");
        Logger.info("Initializing game engine...");
        
        SpaceGameLauncher launcher = new SpaceGameLauncher();
        
        try {
            launcher.init();
            launcher.run();
        } catch (Exception e) {
            Logger.error("SpaceGameLauncher", "Critical error during game execution: " + e.getMessage());
            e.printStackTrace();
        } finally {
            launcher.cleanup();
        }
    }
    
    private void init() throws Exception {
        Logger.info("Setting up GLFW window...");
        
        // Configure LWJGL with debug output
        System.setProperty("org.lwjgl.util.Debug", "true");
        System.setProperty("org.lwjgl.util.DebugLoader", "true");
        
        // Extract and load LWJGL native libraries from the shaded JAR
        extractAndLoadNatives();
        
        // Set error callback
        GLFWErrorCallback.createPrint(System.err).set();
        
        // Initialize GLFW
        if (!glfwInit()) {
            throw new IllegalStateException("Unable to initialize GLFW");
        }
        
        // Configure GLFW
        glfwDefaultWindowHints();
        glfwWindowHint(GLFW_CONTEXT_VERSION_MAJOR, 4);
        glfwWindowHint(GLFW_CONTEXT_VERSION_MINOR, 1);
        glfwWindowHint(GLFW_OPENGL_PROFILE, GLFW_OPENGL_CORE_PROFILE);
        glfwWindowHint(GLFW_OPENGL_FORWARD_COMPAT, GLFW_TRUE);
        glfwWindowHint(GLFW_RESIZABLE, GLFW_TRUE);
        glfwWindowHint(GLFW_SAMPLES, 4); // 4x MSAA
        
        // Create window
        windowId = glfwCreateWindow(WINDOW_WIDTH, WINDOW_HEIGHT, WINDOW_TITLE, NULL, NULL);
        if (windowId == NULL) {
            throw new RuntimeException("Failed to create the GLFW window");
        }
        
        // Make OpenGL context current
        glfwMakeContextCurrent(windowId);
        
        // Enable v-sync
        glfwSwapInterval(1);
        
        // Create OpenGL capabilities
        GL.createCapabilities();
        
        // Enable depth testing
        glEnable(GL_DEPTH_TEST);
        glEnable(GL_CULL_FACE);
        glCullFace(GL_BACK);
        
        // Enable blending for transparency
        glEnable(GL_BLEND);
        glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);
        
        // Set clear color (space black)
        glClearColor(0.0f, 0.0f, 0.02f, 1.0f);
        
        Logger.info("OpenGL version: " + glGetString(GL_VERSION));
        Logger.info("GPU: " + glGetString(GL_RENDERER));
        Logger.info("Vendor: " + glGetString(GL_VENDOR));
        
        // Initialize asset manager
        assetManager = new AssetManager();
        assetManager.loadAssets();
        
        // Initialize game engine
        gameEngine = new GameEngine(windowId, assetManager);
        gameEngine.initialize();
        
        // Set window callbacks
        setupCallbacks();
        
        Logger.info("Game initialization complete!");
    }
    
    private void setupCallbacks() {
        // Window size callback
        glfwSetWindowSizeCallback(windowId, (window, width, height) -> {
            Logger.info("Window resized to: " + width + "x" + height);
            if (gameEngine != null) {
                gameEngine.handleWindowResize(width, height);
            }
        });
        
        // Key callback
        glfwSetKeyCallback(windowId, (window, key, scancode, action, mods) -> {
            if (action == GLFW_PRESS) {
                gameEngine.handleKeyPress(key, scancode, mods);
            } else if (action == GLFW_RELEASE) {
                gameEngine.handleKeyRelease(key, scancode, mods);
            }
            
            // ESC to close - TEMPORARILY DISABLED FOR TESTING
            // if (key == GLFW_KEY_ESCAPE && action == GLFW_PRESS) {
            //     glfwSetWindowShouldClose(windowId, true);
            // }
            
            // Debug: Log key presses to help identify what's closing the window
            if (action == GLFW_PRESS) {
                Logger.debug("KeyInput", "Key pressed: " + key + " (ESC=" + GLFW_KEY_ESCAPE + ")");
                if (key == GLFW_KEY_ESCAPE) {
                    Logger.info("KeyInput", "ESC key detected - would close window");
                }
            }
        });
        
        // Mouse callback
        glfwSetCursorPosCallback(windowId, (window, xpos, ypos) -> {
            gameEngine.handleMouseMove(xpos, ypos);
        });
        
        glfwSetMouseButtonCallback(windowId, (window, button, action, mods) -> {
            if (action == GLFW_PRESS) {
                gameEngine.handleMousePress(button, mods);
            } else if (action == GLFW_RELEASE) {
                gameEngine.handleMouseRelease(button, mods);
            }
        });
        
        // Mouse scroll callback
        glfwSetScrollCallback(windowId, (window, xoffset, yoffset) -> {
            gameEngine.handleMouseScroll(xoffset, yoffset);
        });
    }
    
    private void run() {
        Logger.info("Starting main game loop...");
        
        double lastTime = glfwGetTime();
        int frameCount = 0;
        double fpsTime = 0;
        
        while (!glfwWindowShouldClose(windowId)) {
            double currentTime = glfwGetTime();
            double deltaTime = currentTime - lastTime;
            lastTime = currentTime;
            
            // Update FPS counter
            frameCount++;
            fpsTime += deltaTime;
            if (fpsTime >= 1.0) {
                Logger.info("FPS: " + frameCount);
                frameCount = 0;
                fpsTime = 0;
            }
            
            // Update game
            gameEngine.update(deltaTime);
            
            // Render game
            gameEngine.render();
            
            // Swap buffers
            glfwSwapBuffers(windowId);
            
            // Poll events
            glfwPollEvents();
        }
        
        Logger.info("Main game loop ended");
    }
    
    private void cleanup() {
        Logger.info("Cleaning up resources...");
        
        if (gameEngine != null) {
            gameEngine.cleanup();
        }
        
        if (assetManager != null) {
            assetManager.cleanup();
        }
        
        if (windowId != NULL) {
            glfwDestroyWindow(windowId);
        }
        
        glfwTerminate();
        glfwSetErrorCallback(null).free();
        
        // Clean up extracted native libraries
        cleanupNatives();
        
        Logger.info("Cleanup complete. Game ended successfully.");
    }

}
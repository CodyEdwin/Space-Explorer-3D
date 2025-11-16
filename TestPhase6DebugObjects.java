package com.spacegame;

import org.lwjgl.*;
import org.lwjgl.glfw.*;
import org.joml.*;
import java.nio.*;

import static org.lwjgl.opengl.GL.*;
import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.glfw.GLFW.*;

/**
 * Simple test to verify debug 3D objects render correctly
 */
public class TestPhase6DebugObjects {
    private long window;
    private int width = 1200;
    private int height = 800;
    
    public static void main(String[] args) {
        System.out.println("🚀 Testing Debug 3D Objects...");
        new TestPhase6DebugObjects().run();
    }
    
    public void run() {
        System.out.println("Initializing GLFW...");
        if (!glfwInit()) {
            throw new RuntimeException("Failed to initialize GLFW");
        }
        
        // Create window
        glfwWindowHint(GLFW_SAMPLES, 4);
        glfwWindowHint(GLFW_CONTEXT_VERSION_MAJOR, 3);
        glfwWindowHint(GLFW_CONTEXT_VERSION_MINOR, 3);
        glfwWindowHint(GLFW_OPENGL_PROFILE, GLFW_OPENGL_COMPAT_PROFILE); // Use compatibility profile
        
        window = glfwCreateWindow(width, height, "Debug 3D Objects Test", 0, 0);
        if (window == 0) {
            throw new RuntimeException("Failed to create GLFW window");
        }
        
        glfwMakeContextCurrent(window);
        glfwSwapInterval(1);
        
        // Create OpenGL context
        createCapabilities();
        System.out.println("OpenGL Version: " + glGetString(GL_VERSION));
        System.out.println("OpenGL Renderer: " + glGetString(GL_RENDERER));
        
        // Enable depth testing
        glEnable(GL_DEPTH_TEST);
        glDepthFunc(GL_LESS);
        
        System.out.println("Starting render loop...");
        
        long lastTime = System.currentTimeMillis();
        int frameCount = 0;
        
        // Main loop
        while (!glfwWindowShouldClose(window)) {
            float time = (float) (System.currentTimeMillis() * 0.001);
            
            // Clear screen with bright blue
            glClearColor(0.1f, 0.3f, 0.8f, 1.0f);
            glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);
            
            // Setup 2D projection
            glMatrixMode(GL_PROJECTION);
            glLoadIdentity();
            glOrtho(-10, 10, -7.5, 7.5, -100, 100);
            
            glMatrixMode(GL_MODELVIEW);
            glLoadIdentity();
            
            // Render debug objects
            renderDebugObjects(time);
            
            glfwSwapBuffers(window);
            glfwPollEvents();
            
            frameCount++;
            if (frameCount % 60 == 0) {
                long currentTime = System.currentTimeMillis();
                double fps = 1000.0 * frameCount / (currentTime - lastTime);
                System.out.println("FPS: " + fps);
                frameCount = 0;
                lastTime = currentTime;
            }
        }
        
        glfwTerminate();
        System.out.println("Test completed successfully!");
    }
    
    private void renderDebugObjects(float time) {
        System.out.println("DEBUG: Rendering 3D objects at time: " + time);
        
        // 1. Yellow cube on the RIGHT
        glPushMatrix();
        glTranslatef(5.0f, 0.0f, -10.0f);
        glRotatef(time * 50, 1, 1, 0);
        glScalef(3.0f, 3.0f, 3.0f);
        
        glColor3f(1.0f, 1.0f, 0.0f); // Bright yellow
        glBegin(GL_QUADS);
        
        // Front face
        glVertex3f(-1.0f, -1.0f, 1.0f);
        glVertex3f(1.0f, -1.0f, 1.0f);
        glVertex3f(1.0f, 1.0f, 1.0f);
        glVertex3f(-1.0f, 1.0f, 1.0f);
        
        // Back face
        glVertex3f(-1.0f, -1.0f, -1.0f);
        glVertex3f(-1.0f, 1.0f, -1.0f);
        glVertex3f(1.0f, 1.0f, -1.0f);
        glVertex3f(1.0f, -1.0f, -1.0f);
        
        // Top face
        glVertex3f(-1.0f, 1.0f, -1.0f);
        glVertex3f(-1.0f, 1.0f, 1.0f);
        glVertex3f(1.0f, 1.0f, 1.0f);
        glVertex3f(1.0f, 1.0f, -1.0f);
        
        // Bottom face
        glVertex3f(-1.0f, -1.0f, -1.0f);
        glVertex3f(1.0f, -1.0f, -1.0f);
        glVertex3f(1.0f, -1.0f, 1.0f);
        glVertex3f(-1.0f, -1.0f, 1.0f);
        
        // Right face
        glVertex3f(1.0f, -1.0f, -1.0f);
        glVertex3f(1.0f, 1.0f, -1.0f);
        glVertex3f(1.0f, 1.0f, 1.0f);
        glVertex3f(1.0f, -1.0f, 1.0f);
        
        // Left face
        glVertex3f(-1.0f, -1.0f, -1.0f);
        glVertex3f(-1.0f, -1.0f, 1.0f);
        glVertex3f(-1.0f, 1.0f, 1.0f);
        glVertex3f(-1.0f, 1.0f, -1.0f);
        
        glEnd();
        glPopMatrix();
        
        // 2. Red sphere on the LEFT
        glPushMatrix();
        glTranslatef(-5.0f, 0.0f, -10.0f);
        glRotatef(time * 30, 0, 1, 0);
        
        glColor3f(1.0f, 0.0f, 0.0f); // Bright red
        glBegin(GL_TRIANGLE_FAN);
        glVertex3f(0.0f, 0.0f, 0.0f); // Center
        
        int segments = 20;
        for (int i = 0; i <= segments; i++) {
            float angle = (float) (i * Math.PI * 2 / segments);
            float x = (float) Math.cos(angle) * 2.5f;
            float y = (float) Math.sin(angle) * 2.5f;
            glVertex3f(x, y, 0.0f);
        }
        glEnd();
        glPopMatrix();
        
        // 3. Green pyramid in center
        glPushMatrix();
        glTranslatef(0.0f, -2.0f, -15.0f);
        glRotatef(time * 25, 0, 1, 0);
        glScalef(4.0f, 4.0f, 4.0f);
        
        glColor3f(0.0f, 1.0f, 0.0f); // Bright green
        glBegin(GL_TRIANGLES);
        
        // Pyramid base
        glVertex3f(-2.0f, 0.0f, -2.0f);
        glVertex3f(2.0f, 0.0f, -2.0f);
        glVertex3f(0.0f, 0.0f, 2.0f);
        
        glVertex3f(-2.0f, 0.0f, 2.0f);
        glVertex3f(2.0f, 0.0f, 2.0f);
        glVertex3f(0.0f, 0.0f, -2.0f);
        
        // Pyramid sides
        glVertex3f(0.0f, 3.0f, 0.0f); // Peak
        glVertex3f(-2.0f, 0.0f, -2.0f);
        glVertex3f(2.0f, 0.0f, -2.0f);
        
        glVertex3f(0.0f, 3.0f, 0.0f); // Peak
        glVertex3f(2.0f, 0.0f, -2.0f);
        glVertex3f(2.0f, 0.0f, 2.0f);
        
        glVertex3f(0.0f, 3.0f, 0.0f); // Peak
        glVertex3f(2.0f, 0.0f, 2.0f);
        glVertex3f(-2.0f, 0.0f, 2.0f);
        
        glVertex3f(0.0f, 3.0f, 0.0f); // Peak
        glVertex3f(-2.0f, 0.0f, 2.0f);
        glVertex3f(-2.0f, 0.0f, -2.0f);
        
        glEnd();
        glPopMatrix();
        
        System.out.println("✅ Debug objects rendered successfully!");
    }
}
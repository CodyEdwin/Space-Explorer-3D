package com.spacegame.graphics;

import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GLCapabilities;
import org.lwjgl.opengl.GLUtil;
import org.lwjgl.system.Callback;

import java.nio.FloatBuffer;
import java.util.Random;

import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL15.*;
import static org.lwjgl.opengl.GL20.*;
import static org.lwjgl.opengl.GL30.*;

public class StarfieldRenderer2D {
    private int shaderProgram;
    private int starVAO;
    private int starVBO;
    private int numberOfStars;
    private Random random;
    
    // Vertex shader for 2D stars
    private static final String VERTEX_SHADER = 
        "#version 330 core\n" +
        "layout (location = 0) in vec2 aPos;\n" +
        "void main()\n" +
        "{\n" +
        "    gl_Position = vec4(aPos, 0.0, 1.0);\n" +
        "}\n";
    
    // Fragment shader for stars - creates different colors
    private static final String FRAGMENT_SHADER = 
        "#version 330 core\n" +
        "out vec4 FragColor;\n" +
        "uniform vec3 starColor;\n" +
        "void main()\n" +
        "{\n" +
        "    FragColor = vec4(starColor, 1.0);\n" +
        "}\n";

    public StarfieldRenderer2D(int numberOfStars) {
        this.numberOfStars = numberOfStars;
        this.random = new Random();
    }

    public void initialize() {
        System.out.println("Initializing 2D starfield renderer with " + numberOfStars + " stars");
        
        setupShaders();
        generateStarGeometry();
    }

    private void setupShaders() {
        // Compile vertex shader
        int vertexShader = glCreateShader(GL_VERTEX_SHADER);
        glShaderSource(vertexShader, VERTEX_SHADER);
        glCompileShader(vertexShader);
        
        if (glGetShaderi(vertexShader, GL_COMPILE_STATUS) == GL_FALSE) {
            System.err.println("Vertex shader compilation failed:");
            System.err.println(glGetShaderInfoLog(vertexShader));
            throw new RuntimeException("Vertex shader compilation failed");
        }

        // Compile fragment shader  
        int fragmentShader = glCreateShader(GL_FRAGMENT_SHADER);
        glShaderSource(fragmentShader, FRAGMENT_SHADER);
        glCompileShader(fragmentShader);
        
        if (glGetShaderi(fragmentShader, GL_COMPILE_STATUS) == GL_FALSE) {
            System.err.println("Fragment shader compilation failed:");
            System.err.println(glGetShaderInfoLog(fragmentShader));
            throw new RuntimeException("Fragment shader compilation failed");
        }

        // Link shaders into shader program
        shaderProgram = glCreateProgram();
        glAttachShader(shaderProgram, vertexShader);
        glAttachShader(shaderProgram, fragmentShader);
        glLinkProgram(shaderProgram);
        
        if (glGetProgrami(shaderProgram, GL_LINK_STATUS) == GL_FALSE) {
            System.err.println("Shader program linking failed:");
            System.err.println(glGetProgramInfoLog(shaderProgram));
            throw new RuntimeException("Shader program linking failed");
        }

        // Clean up shaders (they're linked into shaderProgram)
        glDeleteShader(vertexShader);
        glDeleteShader(fragmentShader);
        
        System.out.println("Star shaders compiled and linked successfully");
    }

    private void generateStarGeometry() {
        // Create Vertex Array Object
        starVAO = glGenVertexArrays();
        glBindVertexArray(starVAO);

        // Create Vertex Buffer Object
        starVBO = glGenBuffers();
        glBindBuffer(GL_ARRAY_BUFFER, starVBO);

        // Generate star positions
        float[] starPositions = new float[numberOfStars * 2]; // x, y for each star
        
        for (int i = 0; i < numberOfStars; i++) {
            // Random positions in normalized device coordinates
            // Range: -1.0 to 1.0
            float x = (float)(random.nextDouble() * 2.0 - 1.0);
            float y = (float)(random.nextDouble() * 2.0 - 1.0);
            
            starPositions[i * 2] = x;
            starPositions[i * 2 + 1] = y;
        }

        // Convert to FloatBuffer
        FloatBuffer starBuffer = java.nio.ByteBuffer
            .allocateDirect(starPositions.length * 4)
            .order(java.nio.ByteOrder.nativeOrder())
            .asFloatBuffer();
        starBuffer.put(starPositions);
        starBuffer.flip();

        // Upload star data to GPU
        glBufferData(GL_ARRAY_BUFFER, starBuffer, GL_STATIC_DRAW);

        // Position attribute
        glVertexAttribPointer(0, 2, GL_FLOAT, false, 2 * 4, 0);
        glEnableVertexAttribArray(0);

        // Unbind VAO and VBO
        glBindBuffer(GL_ARRAY_BUFFER, 0);
        glBindVertexArray(0);
        
        System.out.println("Generated " + numberOfStars + " star positions");
    }

    public void render(float clearR, float clearG, float clearB, float clearA) {
        // Clear the screen with space color
        glClearColor(clearR, clearG, clearB, clearA);
        glClear(GL_COLOR_BUFFER_BIT);

        // Draw stars
        glUseProgram(shaderProgram);
        glBindVertexArray(starVAO);
        
        // Draw white stars
        int colorLocation = glGetUniformLocation(shaderProgram, "starColor");
        glUniform3f(colorLocation, 1.0f, 1.0f, 1.0f); // White color
        glDrawArrays(GL_POINTS, 0, numberOfStars);
        
        // Draw some golden stars
        glUniform3f(colorLocation, 1.0f, 0.8f, 0.3f); // Golden color
        glDrawArrays(GL_POINTS, numberOfStars / 4, numberOfStars / 4);
        
        // Draw some blue stars
        glUniform3f(colorLocation, 0.5f, 0.7f, 1.0f); // Blue color
        glDrawArrays(GL_POINTS, numberOfStars / 2, numberOfStars / 4);
    }

    public void cleanup() {
        // Delete OpenGL resources
        glDeleteBuffers(starVBO);
        glDeleteVertexArrays(starVAO);
        glDeleteProgram(shaderProgram);
    }
}
package com.spacegame.graphics;

import com.spacegame.math.MatrixMath;
import org.lwjgl.opengl.GL;

import static org.lwjgl.opengl.GL20.*;
import static org.lwjgl.opengl.GL30.*;

/**
 * CubeRenderer3D - 3D Cube Rendering with Lighting
 * Part of Phase 3: 3D Rendering Implementation
 * Renders 3D cubes with simple lighting effects
 */
public class CubeRenderer3D {
    private int shaderProgram;
    private int vao;
    private int vbo;
    private int ebo;
    
    // Shader locations
    private int modelLoc;
    private int viewLoc;
    private int projectionLoc;
    private int lightPosLoc;
    private int viewPosLoc;
    
    // Cube vertex data (positions and normals)
    private static final float[] CUBE_VERTS = {
        // Front face
        -0.5f, -0.5f,  0.5f,  0.0f,  0.0f,  1.0f,
         0.5f, -0.5f,  0.5f,  0.0f,  0.0f,  1.0f,
         0.5f,  0.5f,  0.5f,  0.0f,  0.0f,  1.0f,
        -0.5f,  0.5f,  0.5f,  0.0f,  0.0f,  1.0f,
        
        // Back face
        -0.5f, -0.5f, -0.5f,  0.0f,  0.0f, -1.0f,
        -0.5f,  0.5f, -0.5f,  0.0f,  0.0f, -1.0f,
         0.5f,  0.5f, -0.5f,  0.0f,  0.0f, -1.0f,
         0.5f, -0.5f, -0.5f,  0.0f,  0.0f, -1.0f,
        
        // Top face
        -0.5f,  0.5f, -0.5f,  0.0f,  1.0f,  0.0f,
        -0.5f,  0.5f,  0.5f,  0.0f,  1.0f,  0.0f,
         0.5f,  0.5f,  0.5f,  0.0f,  1.0f,  0.0f,
         0.5f,  0.5f, -0.5f,  0.0f,  1.0f,  0.0f,
        
        // Bottom face
        -0.5f, -0.5f, -0.5f,  0.0f, -1.0f,  0.0f,
         0.5f, -0.5f, -0.5f,  0.0f, -1.0f,  0.0f,
         0.5f, -0.5f,  0.5f,  0.0f, -1.0f,  0.0f,
        -0.5f, -0.5f,  0.5f,  0.0f, -1.0f,  0.0f,
        
        // Right face
         0.5f, -0.5f, -0.5f,  1.0f,  0.0f,  0.0f,
         0.5f,  0.5f, -0.5f,  1.0f,  0.0f,  0.0f,
         0.5f,  0.5f,  0.5f,  1.0f,  0.0f,  0.0f,
         0.5f, -0.5f,  0.5f,  1.0f,  0.0f,  0.0f,
        
        // Left face
        -0.5f, -0.5f, -0.5f, -1.0f,  0.0f,  0.0f,
        -0.5f, -0.5f,  0.5f, -1.0f,  0.0f,  0.0f,
        -0.5f,  0.5f,  0.5f, -1.0f,  0.0f,  0.0f,
        -0.5f,  0.5f, -0.5f, -1.0f,  0.0f,  0.0f
    };
    
    // Cube indices for proper face culling
    private static final int[] CUBE_INDICES = {
        0, 1, 2,  2, 3, 0,     // Front
        4, 5, 6,  6, 7, 4,     // Back
        8, 9, 10, 10, 11, 8,   // Top
        12, 13, 14, 14, 15, 12, // Bottom
        16, 17, 18, 18, 19, 16, // Right
        20, 21, 22, 22, 23, 20  // Left
    };
    
    public CubeRenderer3D() {
        init();
    }
    
    private void init() {
        System.out.println("Initializing 3D Cube Renderer...");
        
        // Create shaders
        createShaderProgram();
        
        // Create geometry
        createGeometry();
        
        System.out.println("3D Cube Renderer initialized successfully");
    }
    
    private void createShaderProgram() {
        // Vertex shader with lighting
        String vertexShader = 
            "#version 330 core\n" +
            "layout(location = 0) in vec3 position;\n" +
            "layout(location = 1) in vec3 normal;\n" +
            "\n" +
            "uniform mat4 model;\n" +
            "uniform mat4 view;\n" +
            "uniform mat4 projection;\n" +
            "\n" +
            "out vec3 Normal;\n" +
            "out vec3 FragPos;\n" +
            "\n" +
            "void main() {\n" +
            "    FragPos = vec3(model * vec4(position, 1.0));\n" +
            "    Normal = mat3(transpose(inverse(model))) * normal;\n" +
            "    gl_Position = projection * view * vec4(FragPos, 1.0);\n" +
            "}";
        
        // Fragment shader with lighting calculations
        String fragmentShader = 
            "#version 330 core\n" +
            "in vec3 Normal;\n" +
            "in vec3 FragPos;\n" +
            "\n" +
            "uniform vec3 lightPos;\n" +
            "uniform vec3 viewPos;\n" +
            "uniform vec3 lightColor;\n" +
            "uniform vec3 objectColor;\n" +
            "\n" +
            "out vec4 fragColor;\n" +
            "\n" +
            "void main() {\n" +
            "    // Ambient lighting\n" +
            "    float ambientStrength = 0.3;\n" +
            "    vec3 ambient = ambientStrength * lightColor;\n" +
            "\n" +
            "    // Diffuse lighting\n" +
            "    vec3 norm = normalize(Normal);\n" +
            "    vec3 lightDir = normalize(lightPos - FragPos);\n" +
            "    float diff = max(dot(norm, lightDir), 0.0);\n" +
            "    vec3 diffuse = diff * lightColor;\n" +
            "\n" +
            "    // Specular lighting\n" +
            "    float specularStrength = 0.5;\n" +
            "    vec3 viewDir = normalize(viewPos - FragPos);\n" +
            "    vec3 reflectDir = reflect(-lightDir, norm);\n" +
            "    float spec = pow(max(dot(viewDir, reflectDir), 0.0), 32);\n" +
            "    vec3 specular = specularStrength * spec * lightColor;\n" +
            "\n" +
            "    // Final color\n" +
            "    vec3 result = (ambient + diffuse + specular) * objectColor;\n" +
            "    fragColor = vec4(result, 1.0);\n" +
            "}";
        
        // Compile shaders
        int vertexShaderId = glCreateShader(GL_VERTEX_SHADER);
        glShaderSource(vertexShaderId, vertexShader);
        glCompileShader(vertexShaderId);
        
        int fragmentShaderId = glCreateShader(GL_FRAGMENT_SHADER);
        glShaderSource(fragmentShaderId, fragmentShader);
        glCompileShader(fragmentShaderId);
        
        // Link shader program
        shaderProgram = glCreateProgram();
        glAttachShader(shaderProgram, vertexShaderId);
        glAttachShader(shaderProgram, fragmentShaderId);
        glLinkProgram(shaderProgram);
        
        // Clean up
        glDeleteShader(vertexShaderId);
        glDeleteShader(fragmentShaderId);
        
        // Get uniform locations
        modelLoc = glGetUniformLocation(shaderProgram, "model");
        viewLoc = glGetUniformLocation(shaderProgram, "view");
        projectionLoc = glGetUniformLocation(shaderProgram, "projection");
        lightPosLoc = glGetUniformLocation(shaderProgram, "lightPos");
        viewPosLoc = glGetUniformLocation(shaderProgram, "viewPos");
        int lightColorLoc = glGetUniformLocation(shaderProgram, "lightColor");
        int objectColorLoc = glGetUniformLocation(shaderProgram, "objectColor");
        
        // Set default colors
        glUseProgram(shaderProgram);
        glUniform3f(lightColorLoc, 1.0f, 1.0f, 1.0f); // White light
        glUniform3f(objectColorLoc, 0.8f, 0.8f, 0.8f); // Light gray object
        glUseProgram(0);
        
        System.out.println("3D shader program created successfully");
    }
    
    private void createGeometry() {
        // Create VAO
        vao = glGenVertexArrays();
        glBindVertexArray(vao);
        
        // Create VBO
        vbo = glGenBuffers();
        glBindBuffer(GL_ARRAY_BUFFER, vbo);
        glBufferData(GL_ARRAY_BUFFER, CUBE_VERTS, GL_STATIC_DRAW);
        
        // Create EBO
        ebo = glGenBuffers();
        glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, ebo);
        glBufferData(GL_ELEMENT_ARRAY_BUFFER, CUBE_INDICES, GL_STATIC_DRAW);
        
        // Position attribute
        glEnableVertexAttribArray(0);
        glVertexAttribPointer(0, 3, GL_FLOAT, false, 6 * 4, 0);
        
        // Normal attribute
        glEnableVertexAttribArray(1);
        glVertexAttribPointer(1, 3, GL_FLOAT, false, 6 * 4, 3 * 4);
        
        glBindVertexArray(0);
        
        System.out.println("3D cube geometry created successfully");
    }
    
    /**
     * Render a cube at given position with rotation
     */
    public void renderCube(float[] position, float[] rotation, float scale, 
                          float[] viewMatrix, float[] projectionMatrix,
                          float[] cameraPos, float[] lightPos) {
        
        // Create model matrix
        float[] scaleMatrix = MatrixMath.createScaleMatrix(scale, scale, scale);
        float[] rotationMatrix = MatrixMath.createRotationXMatrix(rotation[0]);
        rotationMatrix = MatrixMath.multiplyMatrices(rotationMatrix, 
                MatrixMath.createRotationYMatrix(rotation[1]));
        rotationMatrix = MatrixMath.multiplyMatrices(rotationMatrix,
                MatrixMath.createRotationZMatrix(rotation[2]));
        float[] translationMatrix = MatrixMath.createTranslationMatrix(position[0], position[1], position[2]);
        
        float[] modelMatrix = MatrixMath.multiplyMatrices(translationMatrix, rotationMatrix);
        modelMatrix = MatrixMath.multiplyMatrices(modelMatrix, scaleMatrix);
        
        // Use shader program
        glUseProgram(shaderProgram);
        
        // Set uniforms
        glUniformMatrix4fv(modelLoc, false, modelMatrix);
        glUniformMatrix4fv(viewLoc, false, viewMatrix);
        glUniformMatrix4fv(projectionLoc, false, projectionMatrix);
        glUniform3f(lightPosLoc, lightPos[0], lightPos[1], lightPos[2]);
        glUniform3f(viewPosLoc, cameraPos[0], cameraPos[1], cameraPos[2]);
        
        // Draw cube
        glBindVertexArray(vao);
        glDrawElements(GL_TRIANGLES, CUBE_INDICES.length, GL_UNSIGNED_INT, 0);
        glBindVertexArray(0);
        
        glUseProgram(0);
    }
    
    /**
     * Render a cube with auto-rotation based on time
     */
    public void renderRotatingCube(float[] position, float time, float scale,
                                  float[] viewMatrix, float[] projectionMatrix,
                                  float[] cameraPos, float[] lightPos) {
        
        float[] rotation = { time * 0.5f, time * 0.3f, time * 0.2f };
        renderCube(position, rotation, scale, viewMatrix, projectionMatrix, cameraPos, lightPos);
    }
    
    /**
     * Cleanup OpenGL resources
     */
    public void cleanup() {
        glDeleteVertexArrays(vao);
        glDeleteBuffers(vbo);
        glDeleteBuffers(ebo);
        glDeleteProgram(shaderProgram);
        System.out.println("3D Cube Renderer cleaned up");
    }
}
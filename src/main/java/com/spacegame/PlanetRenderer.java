package com.spacegame;

import com.spacegame.math.Camera3D;
import com.spacegame.math.MatrixMath;

import org.lwjgl.opengl.GL;
import static org.lwjgl.opengl.GL15.*;
import static org.lwjgl.opengl.GL20.*;
import static org.lwjgl.opengl.GL30.*;

import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.Random;

/**
 * Realistic 3D Planet renderer with textures, rotation, and atmospheric effects
 */
public class PlanetRenderer {
    private int vaoId;
    private int vboId;
    private int eboId;
    private int shaderProgramId;
    private int uniformModelMatrix;
    private int uniformViewMatrix;
    private int uniformProjectionMatrix;
    private int uniformNormalMatrix;
    private int uniformLightPosition;
    private int uniformCameraPosition;
    private int uniformAmbientLight;
    private int uniformDiffuseLight;
    private int uniformSpecularLight;
    private int uniformShininess;
    private int uniformHasTexture;
    private int uniformBaseColor;
    private int uniformAtmosphereColor;
    private int uniformAtmosphereStrength;
    private int uniformPlanetRadius;
    
    private int textureId;
    private boolean hasTexture;
    private float[] baseColor;
    private float atmosphereStrength;
    private float[] atmosphereColor;
    private float planetRadius;
    
    // Planet properties
    public float positionX, positionY, positionZ;
    public float rotationX, rotationY, rotationZ;
    public float rotationSpeed;
    public String planetType; // rocky, gas_giant, ice_world, desert, ocean, etc.
    
    // Planet texture types
    private static final int[] EARTH_LIKE = { // Blue and green
        0x2D4A6E, 0x3A7CA5, 0x81C784, 0x8BC34A, 0x4CAF50
    };
    
    private static final int[] DESERT = { // Sandy colors
        0xD7CCC8, 0xBCAAA4, 0xA1887F, 0x8D6E63, 0x795548
    };
    
    private static final int[] GAS_GIANT = { // Banded colors
        0xFFF8E1, 0xFFECB3, 0xFFE082, 0xFFD54F, 0xFFB74D
    };
    
    private static final int[] ICE_WORLD = { // Cold blues and whites
        0xE1F5FE, 0xB3E5FC, 0x81D4FA, 0x4FC3F7, 0x29B6F6
    };
    
    private static final int[] LAVA_WORLD = { // Hot reds and oranges
        0xFFCDD2, 0xEF9A9A, 0xE57373, 0xEF5350, 0xF44336
    };

    public PlanetRenderer(float x, float y, float z, float radius, String type) {
        this.positionX = x;
        this.positionY = y;
        this.positionZ = z;
        this.planetRadius = radius;
        this.planetType = type;
        this.rotationSpeed = 0.01f + (float)(Math.random() * 0.02); // Random rotation speed
        
        // Set planet-specific properties
        setupPlanetProperties(type);
        
        initializeOpenGL();
        generateSphereGeometry();
        createShaderProgram();
    }
    
    private void setupPlanetProperties(String type) {
        Random rand = new Random();
        
        switch(type.toLowerCase()) {
            case "rocky":
            case "earth_like":
                baseColor = new float[]{0.2f, 0.5f, 0.2f}; // Greenish
                atmosphereColor = new float[]{0.5f, 0.7f, 1.0f}; // Blue atmosphere
                atmosphereStrength = 0.1f;
                break;
                
            case "desert":
                baseColor = new float[]{0.8f, 0.7f, 0.4f}; // Sandy
                atmosphereColor = new float[]{1.0f, 0.9f, 0.7f}; // Dusty atmosphere
                atmosphereStrength = 0.05f;
                break;
                
            case "gas_giant":
                baseColor = new float[]{0.9f, 0.8f, 0.6f}; // Pale
                atmosphereColor = new float[]{1.0f, 0.8f, 0.5f}; // Warm atmosphere
                atmosphereStrength = 0.15f;
                break;
                
            case "ice_world":
                baseColor = new float[]{0.7f, 0.9f, 1.0f}; // Icy blue
                atmosphereColor = new float[]{0.8f, 0.9f, 1.0f}; // Cold blue atmosphere
                atmosphereStrength = 0.08f;
                break;
                
            case "lava_world":
                baseColor = new float[]{0.8f, 0.3f, 0.1f}; // Volcanic red
                atmosphereColor = new float[]{1.0f, 0.4f, 0.2f}; // Hot atmosphere
                atmosphereStrength = 0.12f;
                break;
                
            default:
                baseColor = new float[]{0.5f, 0.5f, 0.5f}; // Gray default
                atmosphereColor = new float[]{0.3f, 0.3f, 0.5f}; // Default atmosphere
                atmosphereStrength = 0.08f;
                break;
        }
    }
    
    private void initializeOpenGL() {
        GL.createCapabilities(); // Initialize LWJGL capabilities
        
        // Create VAO and VBO
        vaoId = glGenVertexArrays();
        vboId = glGenBuffers();
        eboId = glGenBuffers();
    }
    
    private void generateSphereGeometry() {
        // Generate a sphere with latitude and longitude segments
        int latitudeSegments = 32;
        int longitudeSegments = 32;
        int vertexCount = (latitudeSegments + 1) * (longitudeSegments + 1);
        
        float[] vertices = new float[vertexCount * 8]; // position(3) + normal(3) + uv(2)
        int[] indices = new int[latitudeSegments * longitudeSegments * 6];
        
        int vertexIndex = 0;
        
        // Generate vertices
        for (int lat = 0; lat <= latitudeSegments; lat++) {
            float latAngle = (float)(Math.PI * lat / latitudeSegments) - (float)(Math.PI / 2);
            float cosLat = (float)Math.cos(latAngle);
            float sinLat = (float)Math.sin(latAngle);
            
            for (int lon = 0; lon <= longitudeSegments; lon++) {
                float lonAngle = (float)(2 * Math.PI * lon / longitudeSegments);
                float cosLon = (float)Math.cos(lonAngle);
                float sinLon = (float)Math.sin(lonAngle);
                
                float x = cosLat * cosLon * planetRadius;
                float y = sinLat * planetRadius;
                float z = cosLat * sinLon * planetRadius;
                
                // Position
                vertices[vertexIndex++] = x;
                vertices[vertexIndex++] = y;
                vertices[vertexIndex++] = z;
                
                // Normal (normalized position)
                float length = (float)Math.sqrt(x*x + y*y + z*z);
                vertices[vertexIndex++] = x / length;
                vertices[vertexIndex++] = y / length;
                vertices[vertexIndex++] = z / length;
                
                // UV coordinates
                vertices[vertexIndex++] = (float)lon / longitudeSegments;
                vertices[vertexIndex++] = (float)lat / latitudeSegments;
            }
        }
        
        // Generate indices
        int indexIndex = 0;
        for (int lat = 0; lat < latitudeSegments; lat++) {
            for (int lon = 0; lon < longitudeSegments; lon++) {
                int current = lat * (longitudeSegments + 1) + lon;
                int next = current + longitudeSegments + 1;
                
                // First triangle
                indices[indexIndex++] = current;
                indices[indexIndex++] = next;
                indices[indexIndex++] = current + 1;
                
                // Second triangle
                indices[indexIndex++] = current + 1;
                indices[indexIndex++] = next;
                indices[indexIndex++] = next + 1;
            }
        }
        
        // Upload to GPU
        glBindVertexArray(vaoId);
        
        // Upload vertices
        glBindBuffer(GL_ARRAY_BUFFER, vboId);
        FloatBuffer vertexBuffer = org.lwjgl.BufferUtils.createFloatBuffer(vertices.length);
        vertexBuffer.put(vertices).flip();
        glBufferData(GL_ARRAY_BUFFER, vertexBuffer, GL_STATIC_DRAW);
        
        // Upload indices
        glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, eboId);
        IntBuffer indexBuffer = org.lwjgl.BufferUtils.createIntBuffer(indices.length);
        indexBuffer.put(indices).flip();
        glBufferData(GL_ELEMENT_ARRAY_BUFFER, indexBuffer, GL_STATIC_DRAW);
        
        glBindVertexArray(0);
    }
    
    private void createShaderProgram() {
        String vertexShaderSource = """
            #version 330 core
            
            layout (location = 0) in vec3 position;
            layout (location = 1) in vec3 normal;
            layout (location = 2) in vec2 texCoord;
            
            uniform mat4 modelMatrix;
            uniform mat4 viewMatrix;
            uniform mat4 projectionMatrix;
            uniform mat4 normalMatrix;
            
            out vec3 FragPos;
            out vec3 Normal;
            out vec2 TexCoord;
            
            void main() {
                FragPos = vec3(modelMatrix * vec4(position, 1.0));
                Normal = normalize(mat3(normalMatrix) * normal);
                TexCoord = texCoord;
                gl_Position = projectionMatrix * viewMatrix * vec4(FragPos, 1.0);
            }
        """;
        
        String fragmentShaderSource = """
            #version 330 core
            
            in vec3 FragPos;
            in vec3 Normal;
            in vec2 TexCoord;
            
            out vec4 FragColor;
            
            uniform vec3 lightPosition;
            uniform vec3 cameraPosition;
            uniform vec3 ambientLight;
            uniform vec3 diffuseLight;
            uniform vec3 specularLight;
            uniform float shininess;
            uniform bool hasTexture;
            uniform vec3 baseColor;
            uniform vec3 atmosphereColor;
            uniform float atmosphereStrength;
            uniform float planetRadius;
            
            void main() {
                // Basic lighting calculations
                vec3 normal = normalize(Normal);
                vec3 lightDir = normalize(lightPosition - FragPos);
                vec3 viewDir = normalize(cameraPosition - FragPos);
                vec3 halfDir = normalize(lightDir + viewDir);
                
                // Calculate lighting
                float diff = max(dot(normal, lightDir), 0.0);
                float spec = pow(max(dot(normal, halfDir), 0.0), shininess);
                
                // Combine lighting
                vec3 ambient = ambientLight * baseColor;
                vec3 diffuse = diffuseLight * baseColor * diff;
                vec3 specular = specularLight * spec * 0.5;
                
                vec3 lighting = ambient + diffuse + specular;
                
                // Atmospheric scattering (rim lighting effect)
                float rim = 1.0 - max(dot(viewDir, normal), 0.0);
                vec3 atmospheric = atmosphereColor * pow(rim, 2.0) * atmosphereStrength;
                
                // Final color
                vec3 finalColor = lighting + atmospheric;
                
                // Add some atmospheric glow
                float atmosphericGlow = pow(rim, 3.0) * atmosphereStrength * 2.0;
                finalColor += atmosphereColor * atmosphericGlow;
                
                FragColor = vec4(finalColor, 1.0);
            }
        """;
        
        int vertexShader = glCreateShader(GL_VERTEX_SHADER);
        glShaderSource(vertexShader, vertexShaderSource);
        glCompileShader(vertexShader);
        
        int fragmentShader = glCreateShader(GL_FRAGMENT_SHADER);
        glShaderSource(fragmentShader, fragmentShaderSource);
        glCompileShader(fragmentShader);
        
        shaderProgramId = glCreateProgram();
        glAttachShader(shaderProgramId, vertexShader);
        glAttachShader(shaderProgramId, fragmentShader);
        glLinkProgram(shaderProgramId);
        
        glDeleteShader(vertexShader);
        glDeleteShader(fragmentShader);
        
        // Get uniform locations
        uniformModelMatrix = glGetUniformLocation(shaderProgramId, "modelMatrix");
        uniformViewMatrix = glGetUniformLocation(shaderProgramId, "viewMatrix");
        uniformProjectionMatrix = glGetUniformLocation(shaderProgramId, "projectionMatrix");
        uniformNormalMatrix = glGetUniformLocation(shaderProgramId, "normalMatrix");
        uniformLightPosition = glGetUniformLocation(shaderProgramId, "lightPosition");
        uniformCameraPosition = glGetUniformLocation(shaderProgramId, "cameraPosition");
        uniformAmbientLight = glGetUniformLocation(shaderProgramId, "ambientLight");
        uniformDiffuseLight = glGetUniformLocation(shaderProgramId, "diffuseLight");
        uniformSpecularLight = glGetUniformLocation(shaderProgramId, "specularLight");
        uniformShininess = glGetUniformLocation(shaderProgramId, "shininess");
        uniformHasTexture = glGetUniformLocation(shaderProgramId, "hasTexture");
        uniformBaseColor = glGetUniformLocation(shaderProgramId, "baseColor");
        uniformAtmosphereColor = glGetUniformLocation(shaderProgramId, "atmosphereColor");
        uniformAtmosphereStrength = glGetUniformLocation(shaderProgramId, "atmosphereStrength");
        uniformPlanetRadius = glGetUniformLocation(shaderProgramId, "planetRadius");
    }
    
    public void update(float deltaTime) {
        // Update planet rotation
        rotationY += rotationSpeed * deltaTime * 60; // 60 FPS base
    }
    
    public void render(Camera3D camera, float[] projectionMatrix) {
        glUseProgram(shaderProgramId);
        glBindVertexArray(vaoId);
        
        // Create model matrix
        float[] modelMatrix = createModelMatrix();
        
        // Create normal matrix (inverse transpose of model matrix)
        float[] normalMatrix = createNormalMatrix(modelMatrix);
        
        // Set uniforms
        FloatBuffer modelBuffer = org.lwjgl.BufferUtils.createFloatBuffer(modelMatrix.length);
        modelBuffer.put(modelMatrix).flip();
        glUniformMatrix4fv(uniformModelMatrix, false, modelBuffer);
        
        FloatBuffer viewBuffer = org.lwjgl.BufferUtils.createFloatBuffer(camera.getViewMatrix().length);
        viewBuffer.put(camera.getViewMatrix()).flip();
        glUniformMatrix4fv(uniformViewMatrix, false, viewBuffer);
        
        FloatBuffer projectionBuffer = org.lwjgl.BufferUtils.createFloatBuffer(projectionMatrix.length);
        projectionBuffer.put(projectionMatrix).flip();
        glUniformMatrix4fv(uniformProjectionMatrix, false, projectionBuffer);
        
        FloatBuffer normalBuffer = org.lwjgl.BufferUtils.createFloatBuffer(normalMatrix.length);
        normalBuffer.put(normalMatrix).flip();
        glUniformMatrix4fv(uniformNormalMatrix, false, normalBuffer);
        
        // Set lighting uniforms
        glUniform3f(uniformLightPosition, 0.0f, 0.0f, 0.0f); // Sun-like lighting from origin
        float[] cameraPos = camera.getPosition();
        glUniform3f(uniformCameraPosition, cameraPos[0], cameraPos[1], cameraPos[2]);
        glUniform3f(uniformAmbientLight, 0.15f, 0.15f, 0.15f);
        glUniform3f(uniformDiffuseLight, 0.8f, 0.8f, 0.8f);
        glUniform3f(uniformSpecularLight, 0.5f, 0.5f, 0.5f);
        glUniform1f(uniformShininess, 32.0f);
        
        // Set planet properties
        glUniform1i(uniformHasTexture, hasTexture ? 1 : 0);
        glUniform3f(uniformBaseColor, baseColor[0], baseColor[1], baseColor[2]);
        glUniform3f(uniformAtmosphereColor, atmosphereColor[0], atmosphereColor[1], atmosphereColor[2]);
        glUniform1f(uniformAtmosphereStrength, atmosphereStrength);
        glUniform1f(uniformPlanetRadius, planetRadius);
        
        // Draw
        glDrawElements(GL_TRIANGLES, 32 * 32 * 6, GL_UNSIGNED_INT, 0);
        
        glBindVertexArray(0);
        glUseProgram(0);
    }
    
    private float[] createModelMatrix() {
        // Create translation matrix
        float[] translationMatrix = {
            1, 0, 0, 0,
            0, 1, 0, 0,
            0, 0, 1, 0,
            positionX, positionY, positionZ, 1
        };
        
        // Create rotation matrices
        float cosY = (float)Math.cos(rotationY);
        float sinY = (float)Math.sin(rotationY);
        float[] rotationMatrixY = {
            cosY, 0, sinY, 0,
            0, 1, 0, 0,
            -sinY, 0, cosY, 0,
            0, 0, 0, 1
        };
        
        // Combine matrices (translation * rotation)
        return MatrixMath.multiplyMatrices(translationMatrix, rotationMatrixY);
    }
    
    private float[] createNormalMatrix(float[] modelMatrix) {
        // For a simple rotation, normal matrix is just the 3x3 rotation part
        return new float[]{
            modelMatrix[0], modelMatrix[1], modelMatrix[2],
            modelMatrix[4], modelMatrix[5], modelMatrix[6],
            modelMatrix[8], modelMatrix[9], modelMatrix[10]
        };
    }
    
    public void cleanup() {
        glDeleteBuffers(vboId);
        glDeleteBuffers(eboId);
        glDeleteVertexArrays(vaoId);
        glDeleteProgram(shaderProgramId);
    }
    
    // Getters
    public float getDistanceToCamera(Camera3D camera) {
        float[] cameraPos = camera.getPosition();
        float dx = positionX - cameraPos[0];
        float dy = positionY - cameraPos[1];
        float dz = positionZ - cameraPos[2];
        return (float)Math.sqrt(dx*dx + dy*dy + dz*dz);
    }
    
    public String getPlanetType() {
        return planetType;
    }
    
    public float getPlanetRadius() {
        return planetRadius;
    }
    
    public boolean isInView(Camera3D camera) {
        // Simple frustum culling - check if planet is within reasonable distance
        float distance = getDistanceToCamera(camera);
        return distance < 2000.0f; // Max visible distance
    }
}

package com.spacegame.graphics;

import com.spacegame.util.Logger;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL;

import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL20.*;
import static org.lwjgl.opengl.GL30.*;

/**
 * Procedural 3D Ship Model for Space Explorer 3D
 * Creates a detailed spaceship using triangle strips and proper lighting
 */
public class ShipModel {
    
    // OpenGL buffers
    private int vaoId;
    private int vboId;
    private int eboId;
    private int shaderProgramId;
    
    // Model properties
    private float scale = 1.0f;
    private Vector3f color;
    private boolean useLighting = true;
    
    // Geometry data
    private float[] vertices;
    private int[] indices;
    private int vertexCount;
    private int indexCount;
    
    public ShipModel(Vector3f color) {
        this.color = new Vector3f(color);
        createShipGeometry();
        initializeOpenGLBuffers();
        initializeShader();
        
        Logger.info("ShipModel", "3D ship model created successfully");
    }
    
    /**
     * Create procedural spaceship geometry
     */
    private void createShipGeometry() {
        // Ship design: Fighter-style spaceship with wings, cockpit, and engine
        // Multiple vertices with positions, normals, and UVs
        
        vertices = new float[] {
            // Nose (front point)
            0.0f, 0.0f, -2.0f,    0.0f, 0.0f, -1.0f,   0.5f, 0.5f,  // position, normal, uv
            
            // Cockpit section
            -0.8f, 0.3f, -1.2f,   -0.3f, 0.8f, -0.5f,  0.2f, 0.7f,  // left cockpit
             0.8f, 0.3f, -1.2f,    0.3f, 0.8f, -0.5f,   0.8f, 0.7f,  // right cockpit
             0.0f, 0.4f, -1.2f,    0.0f, 1.0f, 0.0f,    0.5f, 0.8f,  // top cockpit
            
            // Main body section
            -1.2f, 0.0f, 0.0f,     -1.0f, 0.0f, 0.0f,   0.0f, 0.5f,  // left body
             1.2f, 0.0f, 0.0f,      1.0f, 0.0f, 0.0f,   1.0f, 0.5f,  // right body
             0.0f, -0.5f, 0.0f,     0.0f, -1.0f, 0.0f,  0.5f, 0.3f,  // bottom
             0.0f, 0.5f, 0.0f,      0.0f, 1.0f, 0.0f,   0.5f, 0.7f,  // top
            
            // Engine section
            -0.6f, 0.2f, 1.5f,     -0.5f, 0.3f, 0.8f,   0.2f, 0.6f,  // left engine
             0.6f, 0.2f, 1.5f,      0.5f, 0.3f, 0.8f,   0.8f, 0.6f,  // right engine
             0.0f, 0.0f, 1.5f,      0.0f, 0.0f, 1.0f,   0.5f, 0.5f,  // center engine
             0.0f, -0.6f, 1.5f,     0.0f, -0.8f, 0.6f,  0.5f, 0.2f,  // engine bottom
            
            // Wings
            -2.5f, 0.0f, -0.5f,    -1.0f, 0.0f, -0.2f,  0.0f, 0.4f,  // left wing tip
            -1.8f, 0.2f, 0.0f,     -0.8f, 0.2f, 0.0f,   0.1f, 0.5f,  // left wing base
             2.5f, 0.0f, -0.5f,     1.0f, 0.0f, -0.2f,  1.0f, 0.4f,  // right wing tip
             1.8f, 0.2f, 0.0f,      0.8f, 0.2f, 0.0f,   0.9f, 0.5f,  // right wing base
            
            // Landing gear details
            -0.8f, -0.8f, 0.8f,    0.0f, -1.0f, 0.0f,   0.2f, 0.1f,  // left gear
             0.8f, -0.8f, 0.8f,     0.0f, -1.0f, 0.0f,   0.8f, 0.1f,  // right gear
             0.0f, -0.9f, 0.5f,     0.0f, -1.0f, 0.2f,   0.5f, 0.0f,  // center gear
        };
        
        indices = new int[] {
            // Nose to cockpit
            0, 1, 2,
            0, 2, 3,
            
            // Cockpit to body
            1, 4, 3,
            2, 3, 5,
            3, 5, 6,
            1, 4, 6,
            
            // Body connections
            4, 7, 6,
            5, 6, 8,
            7, 4, 6,
            5, 6, 8,
            
            // Body sides
            4, 1, 7,
            5, 2, 8,
            4, 7, 8,
            5, 8, 2,
            
            // Engine section
            9, 10, 11,
            9, 11, 12,
            10, 11, 12,
            
            // Wings
            13, 14, 1,
            15, 16, 2,
            
            // Landing gear
            17, 18, 11,
            18, 19, 11
        };
        
        vertexCount = vertices.length / 9; // 9 floats per vertex (pos, normal, uv)
        indexCount = indices.length;
        
        Logger.debug("ShipModel", "Generated " + vertexCount + " vertices, " + indexCount + " indices");
    }
    
    /**
     * Initialize OpenGL buffers for the ship model
     */
    private void initializeOpenGLBuffers() {
        // Create Vertex Array Object
        vaoId = glGenVertexArrays();
        glBindVertexArray(vaoId);
        
        // Create Vertex Buffer Object
        vboId = glGenBuffers();
        glBindBuffer(GL_ARRAY_BUFFER, vboId);
        glBufferData(GL_ARRAY_BUFFER, vertices, GL_STATIC_DRAW);
        
        // Create Element Buffer Object
        eboId = glGenBuffers();
        glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, eboId);
        glBufferData(GL_ELEMENT_ARRAY_BUFFER, indices, GL_STATIC_DRAW);
        
        // Set vertex attribute pointers
        // Position (3 floats)
        glVertexAttribPointer(0, 3, GL_FLOAT, false, 9 * 4, 0);
        glEnableVertexAttribArray(0);
        
        // Normal (3 floats)
        glVertexAttribPointer(1, 3, GL_FLOAT, false, 9 * 4, 3 * 4);
        glEnableVertexAttribArray(1);
        
        // UV coordinates (2 floats)
        glVertexAttribPointer(2, 2, GL_FLOAT, false, 9 * 4, 6 * 4);
        glEnableVertexAttribArray(2);
        
        // Unbind
        glBindVertexArray(0);
        glBindBuffer(GL_ARRAY_BUFFER, 0);
        glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, 0);
    }
    
    /**
     * Initialize shader program for the ship
     */
    private void initializeShader() {
        String vertexShaderSource = 
            "#version 330 core\n" +
            "layout (location = 0) in vec3 aPos;\n" +
            "layout (location = 1) in vec3 aNormal;\n" +
            "layout (location = 2) in vec2 aTexCoord;\n" +
            "\n" +
            "out vec3 FragPos;\n" +
            "out vec3 Normal;\n" +
            "out vec2 TexCoord;\n" +
            "\n" +
            "uniform mat4 model;\n" +
            "uniform mat4 view;\n" +
            "uniform mat4 projection;\n" +
            "\n" +
            "void main() {\n" +
            "    FragPos = vec3(model * vec4(aPos, 1.0));\n" +
            "    Normal = mat3(transpose(inverse(model))) * aNormal;\n" +
            "    TexCoord = aTexCoord;\n" +
            "    gl_Position = projection * view * vec4(FragPos, 1.0);\n" +
            "}\n";
            
        String fragmentShaderSource = 
            "#version 330 core\n" +
            "out vec4 FragColor;\n" +
            "\n" +
            "in vec3 FragPos;\n" +
            "in vec3 Normal;\n" +
            "in vec2 TexCoord;\n" +
            "\n" +
            "uniform vec3 objectColor;\n" +
            "uniform vec3 lightColor;\n" +
            "uniform vec3 lightPos;\n" +
            "uniform vec3 viewPos;\n" +
            "uniform bool useLighting;\n" +
            "\n" +
            "void main() {\n" +
            "    vec3 color = objectColor;\n" +
            "    \n" +
            "    if (useLighting) {\n" +
            "        // Ambient lighting\n" +
            "        float ambientStrength = 0.1;\n" +
            "        vec3 ambient = ambientStrength * lightColor;\n" +
            "        \n" +
            "        // Diffuse lighting\n" +
            "        vec3 norm = normalize(Normal);\n" +
            "        vec3 lightDir = normalize(lightPos - FragPos);\n" +
            "        float diff = max(dot(norm, lightDir), 0.0);\n" +
            "        vec3 diffuse = diff * lightColor;\n" +
            "            \n" +
            "        // Specular lighting\n" +
            "        float specularStrength = 0.5;\n" +
            "        vec3 viewDir = normalize(viewPos - FragPos);\n" +
            "        vec3 reflectDir = reflect(-lightDir, norm);\n" +
            "        float spec = pow(max(dot(viewDir, reflectDir), 0.0), 32);\n" +
            "        vec3 specular = specularStrength * spec * lightColor;\n" +
            "            \n" +
            "        // Combine lighting\n" +
            "        color = (ambient + diffuse + specular) * objectColor;\n" +
            "    }\n" +
            "    \n" +
            "    FragColor = vec4(color, 1.0);\n" +
            "}\n";
        
        // Compile shaders
        int vertexShader = glCreateShader(GL_VERTEX_SHADER);
        glShaderSource(vertexShader, vertexShaderSource);
        glCompileShader(vertexShader);
        
        if (glGetShaderi(vertexShader, GL_COMPILE_STATUS) == 0) {
            Logger.error("ShipModel", "Vertex shader compilation failed: " + glGetShaderInfoLog(vertexShader));
        }
        
        int fragmentShader = glCreateShader(GL_FRAGMENT_SHADER);
        glShaderSource(fragmentShader, fragmentShaderSource);
        glCompileShader(fragmentShader);
        
        if (glGetShaderi(fragmentShader, GL_COMPILE_STATUS) == 0) {
            Logger.error("ShipModel", "Fragment shader compilation failed: " + glGetShaderInfoLog(fragmentShader));
        }
        
        // Create shader program
        shaderProgramId = glCreateProgram();
        glAttachShader(shaderProgramId, vertexShader);
        glAttachShader(shaderProgramId, fragmentShader);
        glLinkProgram(shaderProgramId);
        
        if (glGetProgrami(shaderProgramId, GL_LINK_STATUS) == 0) {
            Logger.error("ShipModel", "Shader program linking failed: " + glGetProgramInfoLog(shaderProgramId));
        }
        
        // Clean up shaders
        glDeleteShader(vertexShader);
        glDeleteShader(fragmentShader);
    }
    
    /**
     * Render the ship model
     */
    public void render(Matrix4f modelMatrix, Matrix4f viewMatrix, Matrix4f projectionMatrix, 
                      Vector3f lightPos, Vector3f viewPos) {
        glUseProgram(shaderProgramId);
        glBindVertexArray(vaoId);
        
        // Set uniform matrices
        int modelLoc = glGetUniformLocation(shaderProgramId, "model");
        int viewLoc = glGetUniformLocation(shaderProgramId, "view");
        int projLoc = glGetUniformLocation(shaderProgramId, "projection");
        int lightPosLoc = glGetUniformLocation(shaderProgramId, "lightPos");
        int viewPosLoc = glGetUniformLocation(shaderProgramId, "viewPos");
        int objectColorLoc = glGetUniformLocation(shaderProgramId, "objectColor");
        int lightColorLoc = glGetUniformLocation(shaderProgramId, "lightColor");
        int useLightingLoc = glGetUniformLocation(shaderProgramId, "useLighting");
        
        glUniformMatrix4fv(modelLoc, false, modelMatrix.get(new float[16]));
        glUniformMatrix4fv(viewLoc, false, viewMatrix.get(new float[16]));
        glUniformMatrix4fv(projLoc, false, projectionMatrix.get(new float[16]));
        glUniform3f(lightPosLoc, lightPos.x, lightPos.y, lightPos.z);
        glUniform3f(viewPosLoc, viewPos.x, viewPos.y, viewPos.z);
        glUniform3f(objectColorLoc, color.x, color.y, color.z);
        glUniform3f(lightColorLoc, 1.0f, 1.0f, 1.0f); // White light
        glUniform1i(useLightingLoc, useLighting ? 1 : 0);
        
        // Draw the ship
        glDrawElements(GL_TRIANGLES, indexCount, GL_UNSIGNED_INT, 0);
        
        // Clean up
        glBindVertexArray(0);
        glUseProgram(0);
    }
    
    /**
     * Set ship color
     */
    public void setColor(Vector3f color) {
        this.color.set(color);
    }
    
    /**
     * Set ship scale
     */
    public void setScale(float scale) {
        this.scale = scale;
    }
    
    /**
     * Enable/disable lighting
     */
    public void setUseLighting(boolean useLighting) {
        this.useLighting = useLighting;
    }
    
    /**
     * Get model matrix for this ship
     */
    public Matrix4f getModelMatrix(Vector3f position, Vector3f rotation, Vector3f scaleVec) {
        Matrix4f model = new Matrix4f();
        model.translate(position);
        
        // Apply rotation
        model.rotate((float) Math.toRadians(rotation.x), 1, 0, 0);
        model.rotate((float) Math.toRadians(rotation.y), 0, 1, 0);
        model.rotate((float) Math.toRadians(rotation.z), 0, 0, 1);
        
        // Apply scale
        model.scale(scaleVec);
        
        return model;
    }
    
    /**
     * Clean up OpenGL resources
     */
    public void cleanup() {
        glDeleteVertexArrays(vaoId);
        glDeleteBuffers(vboId);
        glDeleteBuffers(eboId);
        glDeleteProgram(shaderProgramId);
    }
}
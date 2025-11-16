package com.spacegame.graphics;

import com.spacegame.util.Logger;
import org.joml.Vector2f;
import org.joml.Vector3f;

import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.List;

import static org.lwjgl.opengl.GL.*;
import static org.lwjgl.opengl.GL15.*;
import static org.lwjgl.opengl.GL20.*;
import static org.lwjgl.opengl.GL30.*;

/**
 * Advanced 3D model class supporting:
 * - Vertex buffer objects (VBO)
 * - Element buffer objects (EBO)
 * - Vertex array objects (VAO)
 * - Multiple material support
 * - LOD (Level of Detail) system
 * - Bounding box calculations
 * - Animation support
 * - Instanced rendering support
 */
public class Model {
    
    // Model identification
    private final String name;
    private int id;
    private boolean valid;
    private long creationTime;
    
    // OpenGL buffers
    private int vao;
    private int vbo;
    private int ebo;
    private int vertexCount;
    private int indexCount;
    private boolean indexed;
    
    // Geometry data
    private float[] vertices;
    private int[] indices;
    private List<Vector3f> positions;
    private List<Vector3f> normals;
    private List<Vector2f> texCoords;
    
    // Materials and rendering
    private Material material;
    private String textureName;
    private boolean transparent;
    private boolean cullable;
    
    // Bounding data
    private Vector3f minBounds;
    private Vector3f maxBounds;
    private Vector3f center;
    private float boundingRadius;
    
    // LOD system
    private List<Model> lodLevels;
    private int currentLOD;
    private float lodDistances;
    
    // Animation support
    private boolean animated;
    private List<Animation> animations;
    private Animation currentAnimation;
    private float animationTime;
    private float animationSpeed;
    
    // Instanced rendering
    private boolean instanced;
    private List<InstanceData> instances;
    
    // Statistics
    private int renderCount;
    private long totalRenderTime;
    
    public Model(String name) {
        this.name = name;
        this.id = hashCode();
        this.valid = false;
        this.creationTime = System.currentTimeMillis();
        
        // Initialize geometry lists
        this.positions = new ArrayList<>();
        this.normals = new ArrayList<>();
        this.texCoords = new ArrayList<>();
        
        // Initialize material system
        this.material = null;
        this.textureName = "";
        this.transparent = false;
        this.cullable = true;
        
        // Initialize bounds
        this.minBounds = new Vector3f(Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE);
        this.maxBounds = new Vector3f(Float.MIN_VALUE, Float.MIN_VALUE, Float.MIN_VALUE);
        this.center = new Vector3f();
        this.boundingRadius = 0.0f;
        
        // Initialize LOD system
        this.lodLevels = new ArrayList<>();
        this.currentLOD = 0;
        this.lodDistances = 10.0f;
        
        // Initialize animation system
        this.animated = false;
        this.animations = new ArrayList<>();
        this.currentAnimation = null;
        this.animationTime = 0.0f;
        this.animationSpeed = 1.0f;
        
        // Initialize instanced rendering
        this.instanced = false;
        this.instances = new ArrayList<>();
        
        // Initialize statistics
        this.renderCount = 0;
        this.totalRenderTime = 0;
        
        Logger.debug("Model", "Created model: " + name);
    }
    
    public void createFromArrays(float[] vertices, int[] indices) {
        try {
            this.vertices = vertices.clone();
            this.indices = indices != null ? indices.clone() : null;
            this.indexed = indices != null && indices.length > 0;
            
            // Create OpenGL buffers
            createOpenGLBuffers();
            
            // Calculate bounds
            calculateBounds();
            
            // Extract vertex data
            extractVertexData();
            
            this.valid = true;
            Logger.debug("Model", "Created model from arrays: " + name + 
                        " (vertices: " + vertexCount + ", indices: " + indexCount + ")");
            
        } catch (Exception e) {
            Logger.error("Model", "Failed to create model from arrays: " + name, e);
            this.valid = false;
        }
    }
    
    public void createMesh(float[] vertices, int[] indices) {
        createFromArrays(vertices, indices);
    }
    
    private void createOpenGLBuffers() {
        // Create VAO
        this.vao = glGenVertexArrays();
        glBindVertexArray(vao);
        
        // Create VBO
        this.vbo = glGenBuffers();
        glBindBuffer(GL_ARRAY_BUFFER, vbo);
        
        FloatBuffer vertexBuffer = org.lwjgl.BufferUtils.createFloatBuffer(vertices.length);
        vertexBuffer.put(vertices).flip();
        glBufferData(GL_ARRAY_BUFFER, vertexBuffer, GL_STATIC_DRAW);
        
        // Set vertex attribute pointers
        // Position (0)
        glEnableVertexAttribArray(0);
        glVertexAttribPointer(0, 3, GL_FLOAT, false, 32, 0);
        
        // Normal (1)
        glEnableVertexAttribArray(1);
        glVertexAttribPointer(1, 3, GL_FLOAT, false, 32, 12);
        
        // Texture coordinate (2)
        glEnableVertexAttribArray(2);
        glVertexAttribPointer(2, 2, GL_FLOAT, false, 32, 24);
        
        // Create EBO if indexed
        if (indexed) {
            this.ebo = glGenBuffers();
            glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, ebo);
            
            IntBuffer indexBuffer = org.lwjgl.BufferUtils.createIntBuffer(indices.length);
            indexBuffer.put(indices).flip();
            glBufferData(GL_ELEMENT_ARRAY_BUFFER, indexBuffer, GL_STATIC_DRAW);
            
            this.indexCount = indices.length;
        } else {
            this.indexCount = 0;
        }
        
        // Calculate vertex count
        this.vertexCount = vertices.length / 8; // 8 floats per vertex (pos+normal+uv+pos again)
        
        // Unbind VAO
        glBindVertexArray(0);
    }
    
    private void calculateBounds() {
        // Reset bounds
        minBounds.set(Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE);
        maxBounds.set(Float.MIN_VALUE, Float.MIN_VALUE, Float.MIN_VALUE);
        
        // Find min and max bounds
        for (int i = 0; i < vertices.length; i += 8) { // 8 floats per vertex
            float x = vertices[i];
            float y = vertices[i + 1];
            float z = vertices[i + 2];
            
            minBounds.x = Math.min(minBounds.x, x);
            minBounds.y = Math.min(minBounds.y, y);
            minBounds.z = Math.min(minBounds.z, z);
            
            maxBounds.x = Math.max(maxBounds.x, x);
            maxBounds.y = Math.max(maxBounds.y, y);
            maxBounds.z = Math.max(maxBounds.z, z);
        }
        
        // Calculate center
        center.set(
            (minBounds.x + maxBounds.x) * 0.5f,
            (minBounds.y + maxBounds.y) * 0.5f,
            (minBounds.z + maxBounds.z) * 0.5f
        );
        
        // Calculate bounding radius
        float maxDistance = 0.0f;
        for (int i = 0; i < vertices.length; i += 8) {
            float x = vertices[i] - center.x;
            float y = vertices[i + 1] - center.y;
            float z = vertices[i + 2] - center.z;
            float distance = (float) Math.sqrt(x * x + y * y + z * z);
            maxDistance = Math.max(maxDistance, distance);
        }
        boundingRadius = maxDistance;
        
        Logger.debug("Model", "Calculated bounds for " + name + 
                    ": center=" + center + ", radius=" + boundingRadius);
    }
    
    private void extractVertexData() {
        // Extract separate position, normal, and texture coordinate data
        for (int i = 0; i < vertices.length; i += 8) {
            if (i + 7 < vertices.length) {
                positions.add(new Vector3f(vertices[i], vertices[i + 1], vertices[i + 2]));
                normals.add(new Vector3f(vertices[i + 3], vertices[i + 4], vertices[i + 5]));
                texCoords.add(new Vector2f(vertices[i + 6], vertices[i + 7]));
            }
        }
    }
    
    public void createFromMeshData(List<Vector3f> positions, List<Vector3f> normals, List<Vector2f> texCoords) {
        this.positions.addAll(positions);
        this.normals.addAll(normals);
        this.texCoords.addAll(texCoords);
        
        // Interleave vertex data
        int vertexCount = positions.size();
        this.vertices = new float[vertexCount * 8]; // 8 floats per vertex
        
        for (int i = 0; i < vertexCount; i++) {
            Vector3f pos = positions.get(i);
            Vector3f normal = normals.get(i);
            Vector2f tex = texCoords.get(i);
            
            int offset = i * 8;
            this.vertices[offset] = pos.x;
            this.vertices[offset + 1] = pos.y;
            this.vertices[offset + 2] = pos.z;
            this.vertices[offset + 3] = normal.x;
            this.vertices[offset + 4] = normal.y;
            this.vertices[offset + 5] = normal.z;
            this.vertices[offset + 6] = tex.x;
            this.vertices[offset + 7] = tex.y;
        }
        
        createOpenGLBuffers();
        calculateBounds();
        this.valid = true;
    }
    
    public void createPrimitives() {
        Logger.info("Model", "Creating primitive models...");
        
        // Create various primitive shapes
        createPoint();
        createCube();
        createSphere();
        createCylinder();
        createCone();
        createPlane();
    }
    
    private void createCube() {
        // Already implemented in AssetManager, this is a fallback
        float[] vertices = {
            // Front face
            -0.5f, -0.5f,  0.5f,  0, 0, 1,  0, 0,
             0.5f, -0.5f,  0.5f,  0, 0, 1,  1, 0,
             0.5f,  0.5f,  0.5f,  0, 0, 1,  1, 1,
            -0.5f,  0.5f,  0.5f,  0, 0, 1,  0, 1,
            
            // Back face
            -0.5f, -0.5f, -0.5f,  0, 0, -1,  0, 0,
            -0.5f,  0.5f, -0.5f,  0, 0, -1,  1, 0,
             0.5f,  0.5f, -0.5f,  0, 0, -1,  1, 1,
             0.5f, -0.5f, -0.5f,  0, 0, -1,  0, 1,
            
            // Top face
            -0.5f,  0.5f,  0.5f,  0, 1, 0,  0, 0,
             0.5f,  0.5f,  0.5f,  0, 1, 0,  1, 0,
             0.5f,  0.5f, -0.5f,  0, 1, 0,  1, 1,
            -0.5f,  0.5f, -0.5f,  0, 1, 0,  0, 1,
            
            // Bottom face
            -0.5f, -0.5f,  0.5f,  0, -1, 0,  0, 0,
            -0.5f, -0.5f, -0.5f,  0, -1, 0,  1, 0,
             0.5f, -0.5f, -0.5f,  0, -1, 0,  1, 1,
             0.5f, -0.5f,  0.5f,  0, -1, 0,  0, 1,
            
            // Right face
             0.5f, -0.5f,  0.5f,  1, 0, 0,  0, 0,
             0.5f, -0.5f, -0.5f,  1, 0, 0,  1, 0,
             0.5f,  0.5f, -0.5f,  1, 0, 0,  1, 1,
             0.5f,  0.5f,  0.5f,  1, 0, 0,  0, 1,
            
            // Left face
            -0.5f, -0.5f,  0.5f,  -1, 0, 0,  0, 0,
            -0.5f,  0.5f,  0.5f,  -1, 0, 0,  1, 0,
            -0.5f,  0.5f, -0.5f,  -1, 0, 0,  1, 1,
            -0.5f, -0.5f, -0.5f,  -1, 0, 0,  0, 1,
        };
        
        int[] indices = {
            0,  1,  2,  2,  3,  0,  // Front
            4,  5,  6,  6,  7,  4,  // Back
            8,  9, 10, 10, 11,  8,  // Top
            12, 13, 14, 14, 15, 12, // Bottom
            16, 17, 18, 18, 19, 16, // Right
            20, 21, 22, 22, 23, 20, // Left
        };
        
        createFromArrays(vertices, indices);
        setName("cube");
    }
    
    private void createPoint() {
        // Simple quad-based point/particle model that can be scaled
        float[] vertices = {
            // Position        // Normal      // UV
            -0.5f, -0.5f,  0.0f,  0, 0, 1,  0, 0,  // Bottom-left
             0.5f, -0.5f,  0.0f,  0, 0, 1,  1, 0,  // Bottom-right
             0.5f,  0.5f,  0.0f,  0, 0, 1,  1, 1,  // Top-right
            -0.5f,  0.5f,  0.0f,  0, 0, 1,  0, 1,  // Top-left
        };
        
        int[] indices = {
            0, 1, 2, 2, 3, 0  // Single quad
        };
        
        createFromArrays(vertices, indices);
        setName("point");
    }
    
    private void createSphere() {
        int segments = 20;
        int rings = 20;
        List<Vector3f> positions = new ArrayList<>();
        List<Vector3f> normals = new ArrayList<>();
        List<Vector2f> texCoords = new ArrayList<>();
        List<Integer> indices = new ArrayList<>();
        
        // Generate sphere vertices
        for (int ring = 0; ring <= rings; ring++) {
            float theta = (float) (ring * Math.PI / rings);
            float sinTheta = (float) Math.sin(theta);
            float cosTheta = (float) Math.cos(theta);
            
            for (int segment = 0; segment <= segments; segment++) {
                float phi = (float) (segment * 2 * Math.PI / segments);
                float sinPhi = (float) Math.sin(phi);
                float cosPhi = (float) Math.cos(phi);
                
                float x = cosPhi * sinTheta;
                float y = cosTheta;
                float z = sinPhi * sinTheta;
                
                positions.add(new Vector3f(x * 0.5f, y * 0.5f, z * 0.5f));
                normals.add(new Vector3f(x, y, z));
                texCoords.add(new Vector2f((float) segment / segments, (float) ring / rings));
            }
        }
        
        // Generate indices
        for (int ring = 0; ring < rings; ring++) {
            for (int segment = 0; segment < segments; segment++) {
                int first = ring * (segments + 1) + segment;
                int second = first + segments + 1;
                
                indices.add(first);
                indices.add(second);
                indices.add(first + 1);
                
                indices.add(second);
                indices.add(second + 1);
                indices.add(first + 1);
            }
        }
        
        int[] indexArray = indices.stream().mapToInt(i -> i).toArray();
        createFromMeshData(positions, normals, texCoords);
        setIndices(indexArray);
        setName("sphere");
    }
    
    private void createCylinder() {
        int segments = 20;
        float radius = 0.5f;
        float height = 1.0f;
        
        List<Vector3f> positions = new ArrayList<>();
        List<Vector3f> normals = new ArrayList<>();
        List<Vector2f> texCoords = new ArrayList<>();
        List<Integer> indices = new ArrayList<>();
        
        // Top and bottom vertices
        positions.add(new Vector3f(0, height/2, 0));
        normals.add(new Vector3f(0, 1, 0));
        texCoords.add(new Vector2f(0.5f, 0.5f));
        
        positions.add(new Vector3f(0, -height/2, 0));
        normals.add(new Vector3f(0, -1, 0));
        texCoords.add(new Vector2f(0.5f, 0.5f));
        
        // Side vertices
        for (int i = 0; i <= segments; i++) {
            float angle = (float) (i * 2 * Math.PI / segments);
            float x = (float) Math.cos(angle) * radius;
            float z = (float) Math.sin(angle) * radius;
            
            // Top
            positions.add(new Vector3f(x, height/2, z));
            normals.add(new Vector3f(x, 0, z).normalize());
            texCoords.add(new Vector2f((float) i / segments, 0));
            
            // Bottom
            positions.add(new Vector3f(x, -height/2, z));
            normals.add(new Vector3f(x, 0, z).normalize());
            texCoords.add(new Vector2f((float) i / segments, 1));
        }
        
        // Create indices for sides
        for (int i = 0; i < segments; i++) {
            int top1 = 2 + i * 2;
            int bottom1 = 2 + i * 2 + 1;
            int top2 = 2 + (i + 1) * 2;
            int bottom2 = 2 + (i + 1) * 2 + 1;
            
            indices.add(top1);
            indices.add(bottom1);
            indices.add(top2);
            
            indices.add(top2);
            indices.add(bottom1);
            indices.add(bottom2);
        }
        
        int[] indexArray = indices.stream().mapToInt(i -> i).toArray();
        createFromMeshData(positions, normals, texCoords);
        setIndices(indexArray);
        setName("cylinder");
    }
    
    private void createCone() {
        int segments = 20;
        float radius = 0.5f;
        float height = 1.0f;
        
        List<Vector3f> positions = new ArrayList<>();
        List<Vector3f> normals = new ArrayList<>();
        List<Vector2f> texCoords = new ArrayList<>();
        List<Integer> indices = new ArrayList<>();
        
        // Tip
        positions.add(new Vector3f(0, height, 0));
        normals.add(new Vector3f(0, 1, 0));
        texCoords.add(new Vector2f(0.5f, 0));
        
        // Base vertices
        for (int i = 0; i <= segments; i++) {
            float angle = (float) (i * 2 * Math.PI / segments);
            float x = (float) Math.cos(angle) * radius;
            float z = (float) Math.sin(angle) * radius;
            
            positions.add(new Vector3f(x, 0, z));
            normals.add(new Vector3f(x, radius/height, z).normalize());
            texCoords.add(new Vector2f((float) i / segments, 1));
        }
        
        // Base center
        positions.add(new Vector3f(0, 0, 0));
        normals.add(new Vector3f(0, -1, 0));
        texCoords.add(new Vector2f(0.5f, 0.5f));
        
        // Create side indices
        for (int i = 0; i < segments; i++) {
            indices.add(0); // Tip
            indices.add(1 + i);
            indices.add(1 + i + 1);
        }
        
        // Create base indices
        for (int i = 0; i < segments; i++) {
            indices.add(1 + i);
            indices.add(2 + segments);
            indices.add(1 + i + 1);
        }
        
        int[] indexArray = indices.stream().mapToInt(i -> i).toArray();
        createFromMeshData(positions, normals, texCoords);
        setIndices(indexArray);
        setName("cone");
    }
    
    private void createPlane() {
        float[] vertices = {
            -1, 0, -1,  0, 1, 0,  0, 0,
             1, 0, -1,  0, 1, 0,  1, 0,
             1, 0,  1,  0, 1, 0,  1, 1,
            -1, 0,  1,  0, 1, 0,  0, 1,
        };
        
        int[] indices = {0, 1, 2, 0, 2, 3};
        createFromArrays(vertices, indices);
        setName("plane");
    }
    
    // Animation support
    public void addAnimation(String name, float[] keyframes, float duration) {
        Animation animation = new Animation(name, keyframes, duration);
        animations.add(animation);
        animated = true;
    }
    
    public void playAnimation(String name) {
        for (Animation anim : animations) {
            if (anim.getName().equals(name)) {
                currentAnimation = anim;
                animationTime = 0.0f;
                break;
            }
        }
    }
    
    public void updateAnimation(float deltaTime) {
        if (currentAnimation != null) {
            animationTime += deltaTime * animationSpeed;
            if (animationTime > currentAnimation.getDuration()) {
                animationTime = 0.0f; // Loop animation
            }
        }
    }
    
    // LOD support
    public void addLODLevel(Model model, float distance) {
        model.lodDistances = distance;
        lodLevels.add(model);
    }
    
    public Model getLODLevel(float distance) {
        for (int i = 0; i < lodLevels.size(); i++) {
            if (distance < lodLevels.get(i).lodDistances) {
                return lodLevels.get(i);
            }
        }
        return this; // Fallback to current model
    }
    
    // Instanced rendering
    public void addInstance(org.joml.Matrix4f transform, Vector3f color) {
        if (!instanced) {
            instanced = true;
            instances.clear();
        }
        instances.add(new InstanceData(transform, color));
    }
    
    public void clearInstances() {
        instances.clear();
        instanced = false;
    }
    
    // Utility methods
    public boolean isValid() { return valid; }
    public String getName() { return name; }
    public int getId() { return id; }
    public int getVAO() { return vao; }
    public int getVBO() { return vbo; }
    public int getEBO() { return ebo; }
    public int getVertexCount() { return vertexCount; }
    public int getIndexCount() { return indexCount; }
    public boolean isIndexed() { return indexed; }
    public float[] getVertices() { return vertices; }
    public int[] getIndices() { return indices; }
    public Vector3f getMinBounds() { return minBounds; }
    public Vector3f getMaxBounds() { return maxBounds; }
    public Vector3f getCenter() { return center; }
    public float getBoundingRadius() { return boundingRadius; }
    public Material getMaterial() { return material; }
    public void setMaterial(Material material) { this.material = material; }
    public String getTextureName() { return textureName; }
    public void setTextureName(String name) { this.textureName = name; }
    public boolean isTransparent() { return transparent; }
    public void setTransparent(boolean transparent) { this.transparent = transparent; }
    public boolean isCullable() { return cullable; }
    public void setCullable(boolean cullable) { this.cullable = cullable; }
    public void setName(String name) { /* Only for internal use */ }
    public void setVertices(float[] vertices) { this.vertices = vertices; }
    public void setIndices(int[] indices) { this.indices = indices; }
    public int getRenderCount() { return renderCount; }
    public void incrementRenderCount() { renderCount++; }
    public long getTotalRenderTime() { return totalRenderTime; }
    public void addRenderTime(long time) { totalRenderTime += time; }
    
    public void cleanup() {
        if (valid) {
            Logger.debug("Model", "Cleaning up model: " + name);
            
            if (vao != 0) glDeleteVertexArrays(vao);
            if (vbo != 0) glDeleteBuffers(vbo);
            if (ebo != 0) glDeleteBuffers(ebo);
            
            valid = false;
        }
    }
    
    // Inner classes
    private static class Animation {
        private final String name;
        private final float[] keyframes;
        private final float duration;
        
        public Animation(String name, float[] keyframes, float duration) {
            this.name = name;
            this.keyframes = keyframes;
            this.duration = duration;
        }
        
        public String getName() { return name; }
        public float[] getKeyframes() { return keyframes; }
        public float getDuration() { return duration; }
    }
    
    private static class InstanceData {
        public final org.joml.Matrix4f transform;
        public final Vector3f color;
        
        public InstanceData(org.joml.Matrix4f transform, Vector3f color) {
            this.transform = transform;
            this.color = color;
        }
    }
}
package com.spacegame.graphics;

import com.spacegame.util.Logger;
import com.spacegame.core.AssetManager;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.lwjgl.opengl.GL.*;
import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL15.*;
import static org.lwjgl.opengl.GL20.*;
import static org.lwjgl.opengl.GL30.*;
import static org.lwjgl.opengl.GL32.*;

/**
 * Advanced 3D rendering engine with support for:
 * - Multiple shader programs
 * - Advanced lighting
 * - Material rendering
 * - Skybox rendering
 * - Particle systems
 * - Post-processing effects
 * - Dynamic shadows
 * - Frustum culling
 */
public class Renderer3D {
    
    // OpenGL state
    private int currentVAO;
    private int currentVBO;
    private int currentEBO;
    private Shader currentShader;
    
    // Rendering settings
    private boolean depthTestEnabled;
    private boolean cullFaceEnabled;
    private boolean blendEnabled;
    private boolean wireframeMode;
    private int cullFaceMode;
    private int depthFunction;
    
    // Lighting system
    private final List<Light> lights;
    private final Map<String, Light> namedLights;
    private Vector3f ambientLight;
    private Vector3f fogColor;
    private float fogDensity;
    private boolean fogEnabled;
    
    // Camera and matrices
    private Matrix4f projectionMatrix;
    private Matrix4f viewMatrix;
    private Matrix4f modelMatrix;
    private Matrix4f normalMatrix;
    
    // Performance monitoring
    private int drawCalls;
    private int verticesRendered;
    private int trianglesRendered;
    private double renderTime;
    private int frameCount;
    private double fps;
    private double lastFPSUpdate;
    
    // Debug information
    private boolean debugWireframe;
    private boolean debugNormals;
    private boolean debugBoundingBoxes;
    
    // Post-processing
    private boolean postProcessingEnabled;
    private FrameBufferObject postProcessFBO;
    private Shader postProcessShader;
    
    // Shadow mapping
    private boolean shadowMappingEnabled;
    private int shadowMapResolution;
    private FrameBufferObject shadowFBO;
    
    // Phase 6: 3D Rendering & Camera System components
    private ShipModel playerShipModel;
    private Starfield starfield;
    private Vector3f sunDirection;
    private Vector3f sunColor;
    
    public Renderer3D() {
        // Initialize rendering state
        this.depthTestEnabled = true;
        this.cullFaceEnabled = true;
        this.blendEnabled = false;
        this.wireframeMode = false;
        this.cullFaceMode = GL_BACK;
        this.depthFunction = GL_LEQUAL;
        
        // Initialize lighting
        this.lights = new ArrayList<>();
        this.namedLights = new HashMap<>();
        this.ambientLight = new Vector3f(0.1f, 0.1f, 0.15f);
        this.fogColor = new Vector3f(0.1f, 0.1f, 0.15f);
        this.fogDensity = 0.01f;
        this.fogEnabled = true;
        
        // Initialize matrices
        this.projectionMatrix = new Matrix4f();
        this.viewMatrix = new Matrix4f();
        this.modelMatrix = new Matrix4f();
        this.normalMatrix = new Matrix4f();
        
        // Initialize performance tracking
        this.drawCalls = 0;
        this.verticesRendered = 0;
        this.trianglesRendered = 0;
        this.renderTime = 0;
        this.frameCount = 0;
        this.fps = 60.0;
        this.lastFPSUpdate = 0.0;
        
        // Initialize debug settings
        this.debugWireframe = false;
        this.debugNormals = false;
        this.debugBoundingBoxes = false;
        
        // Initialize post-processing
        this.postProcessingEnabled = false;
        
        // Initialize shadow mapping
        this.shadowMappingEnabled = false;
        this.shadowMapResolution = 2048;
        
        // Initialize Phase 6 components
        initializePhase6Components();
        
        Logger.info("Renderer3D", "3D renderer initialized with Phase 6: 3D Rendering & Camera System");
    }
    
    /**
     * Initialize Phase 6: 3D Rendering & Camera System components
     */
    private void initializePhase6Components() {
        // Ship model will be created when player ship is available
        this.playerShipModel = null;
        
        // Create starfield for space environment
        this.starfield = new Starfield();
        
        // Space lighting setup
        this.sunDirection = new Vector3f(0.3f, -0.5f, 0.8f).normalize();
        this.sunColor = new Vector3f(1.0f, 0.95f, 0.9f);
        
        Logger.info("Renderer3D", "Phase 6: 3D Rendering components initialized");
    }
    
    public void initialize(int width, int height, AssetManager assetManager) {
        Logger.info("Renderer3D", "Initializing 3D rendering system...");
        
        // Enable core OpenGL features
        enableFeature(GL_DEPTH_TEST, true);
        enableFeature(GL_CULL_FACE, true);
        enableFeature(GL_BLEND, true);
        
        // DEBUG: Set bright clear color to see if 3D objects are rendering
        System.out.println("DEBUG: Setting clear color to BRIGHT BLUE");
        glClearColor(0.1f, 0.3f, 0.8f, 1.0f); // Bright blue instead of black
        System.out.println("DEBUG: Clear color set to blue");
        
        // Set polygon mode for wireframe
        glPolygonMode(GL_FRONT_AND_BACK, GL_FILL);
        
        // Create main light
        createMainLight();
        
        // Initialize post-processing if enabled
        if (postProcessingEnabled) {
            initializePostProcessing(width, height, assetManager);
        }
        
        // Initialize shadow mapping if enabled
        if (shadowMappingEnabled) {
            initializeShadowMapping(assetManager);
        }
        
        Logger.info("Renderer3D", "3D rendering system initialized successfully");
    }
    
    public void clear() {
        // Clear color and depth buffers
        glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);
        
        // Reset counters
        drawCalls = 0;
        verticesRendered = 0;
        trianglesRendered = 0;
    }
    
    public void renderModel(Model model, Matrix4f modelMatrix, Material material) {
        if (model == null || !model.isValid()) {
            return;
        }
        
        try {
            long startTime = System.nanoTime();
            
            // Apply wireframe mode if enabled
            if (debugWireframe) {
                glPolygonMode(GL_FRONT_AND_BACK, GL_LINE);
            }
            
            // Bind VAO and set up rendering
            bindVAO(model.getVAO());
            
            // Set up shader uniforms
            setupShaderUniforms(material, modelMatrix);
            
            // Draw the model
            if (model.getIndexCount() > 0) {
                glDrawElements(GL_TRIANGLES, model.getIndexCount(), GL_UNSIGNED_INT, 0);
                trianglesRendered += model.getIndexCount() / 3;
            } else {
                glDrawArrays(GL_TRIANGLES, 0, model.getVertexCount() / 6); // 6 floats per vertex (pos+normal+uv)
                trianglesRendered += model.getVertexCount() / 6;
            }
            
            // Update statistics
            drawCalls++;
            verticesRendered += model.getVertexCount() / 6;
            
            long endTime = System.nanoTime();
            renderTime += (endTime - startTime) / 1_000_000.0;
            
        } catch (Exception e) {
            Logger.error("Renderer3D", "Error rendering model: " + model.getName(), e);
        }
    }
    
    public void renderMesh(float[] vertices, int[] indices, Shader shader, Matrix4f modelMatrix) {
        if (vertices == null || vertices.length == 0) {
            return;
        }
        
        try {
            // Create temporary VAO for rendering
            int vao = createTempVAO(vertices, indices);
            bindVAO(vao);
            
            // Set up shader
            if (currentShader != shader) {
                shader.use();
                currentShader = shader;
            }
            
            // Set uniforms
            setUniform("model", modelMatrix);
            setUniform("view", viewMatrix);
            setUniform("projection", projectionMatrix);
            setUniform("lightPos", getMainLightPosition());
            setUniform("viewPos", getCameraPosition());
            setUniform("ambientLight", ambientLight);
            
            // Draw
            if (indices != null && indices.length > 0) {
                glDrawElements(GL_TRIANGLES, indices.length, GL_UNSIGNED_INT, 0);
            } else {
                glDrawArrays(GL_TRIANGLES, 0, vertices.length / 6);
            }
            
            // Update statistics
            drawCalls++;
            if (indices != null) {
                trianglesRendered += indices.length / 3;
            } else {
                trianglesRendered += vertices.length / 18; // 6 floats per vertex, 3 vertices per triangle
            }
            
            // Clean up temporary VAO
            deleteTempVAO(vao);
            
        } catch (Exception e) {
            Logger.error("Renderer3D", "Error rendering mesh", e);
        }
    }
    
    public void renderLine(Vector3f start, Vector3f end, Vector3f color) {
        glBegin(GL_LINES);
        glColor3f(color.x, color.y, color.z);
        glVertex3f(start.x, start.y, start.z);
        glVertex3f(end.x, end.y, end.z);
        glEnd();
    }
    
    public void renderPoint(Vector3f position, float size, Vector3f color) {
        glBegin(GL_POINTS);
        glColor3f(color.x, color.y, color.z);
        glPointSize(size);
        glVertex3f(position.x, position.y, position.z);
        glEnd();
    }
    
    public void renderCube(Vector3f position, Vector3f size, Vector3f color) {
        glPushMatrix();
        glTranslatef(position.x, position.y, position.z);
        glScalef(size.x, size.y, size.z);
        glColor3f(color.x, color.y, color.z);
        glBegin(GL_QUADS);
        
        // Front face
        glVertex3f(-1, -1, 1);
        glVertex3f(1, -1, 1);
        glVertex3f(1, 1, 1);
        glVertex3f(-1, 1, 1);
        
        // Back face
        glVertex3f(-1, -1, -1);
        glVertex3f(-1, 1, -1);
        glVertex3f(1, 1, -1);
        glVertex3f(1, -1, -1);
        
        // Top face
        glVertex3f(-1, 1, -1);
        glVertex3f(-1, 1, 1);
        glVertex3f(1, 1, 1);
        glVertex3f(1, 1, -1);
        
        // Bottom face
        glVertex3f(-1, -1, -1);
        glVertex3f(1, -1, -1);
        glVertex3f(1, -1, 1);
        glVertex3f(-1, -1, 1);
        
        // Right face
        glVertex3f(1, -1, -1);
        glVertex3f(1, 1, -1);
        glVertex3f(1, 1, 1);
        glVertex3f(1, -1, 1);
        
        // Left face
        glVertex3f(-1, -1, -1);
        glVertex3f(-1, -1, 1);
        glVertex3f(-1, 1, 1);
        glVertex3f(-1, 1, -1);
        
        glEnd();
        glPopMatrix();
    }
    
    public void renderSphere(Vector3f center, float radius, int segments, int rings, Vector3f color) {
        glPushMatrix();
        glTranslatef(center.x, center.y, center.z);
        glColor3f(color.x, color.y, color.z);
        
        for (int ring = 0; ring <= rings; ring++) {
            float phi1 = (float) (ring * Math.PI / rings);
            float phi2 = (float) ((ring + 1) * Math.PI / rings);
            
            glBegin(GL_TRIANGLE_STRIP);
            for (int segment = 0; segment <= segments; segment++) {
                float theta = (float) (segment * 2 * Math.PI / segments);
                
                float x1 = (float) (radius * Math.sin(phi1) * Math.cos(theta));
                float y1 = (float) (radius * Math.cos(phi1));
                float z1 = (float) (radius * Math.sin(phi1) * Math.sin(theta));
                
                float x2 = (float) (radius * Math.sin(phi2) * Math.cos(theta));
                float y2 = (float) (radius * Math.cos(phi2));
                float z2 = (float) (radius * Math.sin(phi2) * Math.sin(theta));
                
                glVertex3f(x1, y1, z1);
                glVertex3f(x2, y2, z2);
            }
            glEnd();
        }
        
        glPopMatrix();
    }
    
    public void renderGrid(int size, float spacing) {
        glColor3f(0.3f, 0.3f, 0.3f);
        glBegin(GL_LINES);
        
        for (int i = -size; i <= size; i++) {
            float pos = i * spacing;
            // Lines parallel to X axis
            glVertex3f(-size * spacing, 0, pos);
            glVertex3f(size * spacing, 0, pos);
            
            // Lines parallel to Z axis
            glVertex3f(pos, 0, -size * spacing);
            glVertex3f(pos, 0, size * spacing);
        }
        
        glEnd();
    }
    
    public void renderSkybox(int textureId) {
        glDepthFunc(GL_LEQUAL);
        glDisable(GL_CULL_FACE);
        
        // Render skybox cube
        glBindTexture(GL_TEXTURE_CUBE_MAP, textureId);
        
        // Skybox vertices (cube)
        float[] skyboxVertices = {
            // Back
            -1, -1, -1,  -1, 1, -1,  1, 1, -1,  1, -1, -1,
            // Front
            -1, -1, 1,   1, -1, 1,   1, 1, 1,  -1, 1, 1,
            // Left
            -1, -1, 1,  -1, 1, 1,   -1, 1, -1, -1, -1, -1,
            // Right
            1, -1, -1,   1, 1, -1,  1, 1, 1,   1, -1, 1,
            // Top
            -1, 1, -1,  -1, 1, 1,    1, 1, 1,   1, 1, -1,
            // Bottom
            -1, -1, 1,  -1, -1, -1,  1, -1, -1, 1, -1, 1
        };
        
        int[] skyboxIndices = {
            0, 1, 2,  0, 2, 3,    // Back
            4, 5, 6,  4, 6, 7,    // Front
            8, 9, 10, 8, 10, 11,  // Left
            12, 13, 14, 12, 14, 15, // Right
            16, 17, 18, 16, 18, 19, // Top
            20, 21, 22, 20, 22, 23  // Bottom
        };
        
        renderMesh(skyboxVertices, skyboxIndices, null, new Matrix4f());
        
        glEnable(GL_CULL_FACE);
        glDepthFunc(GL_LESS);
    }
    
    public void beginFrame() {
        // Clear the frame
        clear();
        
        // Update performance tracking
        updatePerformanceStats();
    }
    
    public void endFrame() {
        // Perform post-processing if enabled
        if (postProcessingEnabled) {
            performPostProcessing();
        }
        
        // Render debugging information
        if (debugBoundingBoxes) {
            renderDebugBoundingBoxes();
        }
    }
    
    // ==================== PHASE 6: 3D RENDERING & CAMERA SYSTEM ====================
    
    /**
     * Create player ship model for Phase 6
     */
    public void createPlayerShipModel(Vector3f color) {
        if (playerShipModel == null) {
            playerShipModel = new ShipModel(color);
            Logger.info("Renderer3D", "Player ship model created for Phase 6");
        }
    }
    
    /**
     * Render complete Phase 6 scene with 3D space environment
     */
    public void renderPhase6Scene(Object playerShip, Camera camera, float time) {
        long startTime = System.nanoTime();
        
        // Clear frame
        beginFrame();
        
        // Set up rendering state for 3D
        setup3DRenderingState();
        
        // Update camera matrices
        updateCameraMatrices(camera);
        
        // Render starfield background
        renderStarfieldBackground(camera, time);
        
        // DISABLED: Multiple render calls causing "wings flying" effect
        // Render player ship (if available) - DISABLED to prevent conflicts
        // if (playerShip != null && playerShipModel != null) {
        //     renderPlayerShip3D(playerShip, camera);
        // }
        
        // DISABLED: Thrust effects might be rendering extra geometry - DISABLED to prevent conflicts
        // renderThrustEffects(playerShip, camera);
        
        // Render ONLY our custom spaceship (single rendering path)
        System.out.println("DEBUG: About to call renderAdditional3DObjects at frame time: " + time);
        renderAdditional3DObjects(playerShip, camera, time);
        System.out.println("DEBUG: Finished renderAdditional3DObjects call");
        
        // End frame
        endFrame();
        
        // Track render performance
        long endTime = System.nanoTime();
        renderTime = (endTime - startTime) / 1_000_000.0; // Convert to milliseconds
    }
    
    /**
     * Set up OpenGL state for 3D rendering
     */
    private void setup3DRenderingState() {
        // Enable depth testing for 3D
        enableFeature(GL_DEPTH_TEST, true);
        glDepthFunc(GL_LEQUAL);
        
        // DEBUG: Disable backface culling to ensure all faces are visible
        enableFeature(GL_CULL_FACE, false); // TEMP: Disabled for debugging
        glCullFace(GL_BACK);
        
        // Disable blending for 3D (re-enabled for effects)
        enableFeature(GL_BLEND, false);
        
        // DEBUG: Set bright clear color for space
        System.out.println("DEBUG: Setting clear color to BRIGHT BLUE");
        glClearColor(0.1f, 0.3f, 0.8f, 1.0f); // Bright blue instead of black
        System.out.println("DEBUG: Clear color set to blue");
    }
    
    /**
     * Update camera matrices for rendering
     */
    private void updateCameraMatrices(Camera camera) {
        if (camera != null) {
            setViewMatrix(camera.getViewMatrix());
            setProjectionMatrix(camera.getProjectionMatrix());
        }
    }
    
    /**
     * Render starfield background
     */
    private void renderStarfieldBackground(Camera camera, float time) {
        if (starfield == null || camera == null) return;
        
        // Disable depth writing for starfield
        glDepthMask(false);
        enableFeature(GL_BLEND, true);
        glBlendFunc(GL_SRC_ALPHA, GL_ONE);
        
        // Render starfield with parallax
        starfield.render(getViewMatrix(), getProjectionMatrix(), camera.getPosition(), time);
        
        // Re-enable depth writing
        glDepthMask(true);
        enableFeature(GL_BLEND, false);
    }
    
    /**
     * Render player ship in 3D
     */
    private void renderPlayerShip3D(Object playerShip, Camera camera) {
        try {
            // Use reflection to get ship properties (since we don't have PlayerShip import here)
            java.lang.reflect.Method getPositionMethod = playerShip.getClass().getMethod("getPosition");
            java.lang.reflect.Method getRotationMethod = playerShip.getClass().getMethod("getRotation");
            java.lang.reflect.Method isThrustingMethod = playerShip.getClass().getMethod("isThrusting");
            
            org.joml.Vector3f shipPosition = (org.joml.Vector3f) getPositionMethod.invoke(playerShip);
            org.joml.Vector3f shipRotation = (org.joml.Vector3f) getRotationMethod.invoke(playerShip);
            
            // Create model matrix for ship - DEBUG: Make much larger
            org.joml.Matrix4f modelMatrix = playerShipModel.getModelMatrix(
                shipPosition, 
                shipRotation, 
                new org.joml.Vector3f(5.0f, 5.0f, 5.0f) // DEBUG: Much larger ship
            );
            
            // Calculate lighting position (sun)
            org.joml.Vector3f lightPos = camera.getPosition().add(sunDirection.mul(100.0f));
            
            // Render ship with lighting
            playerShipModel.render(
                modelMatrix, 
                getViewMatrix(), 
                getProjectionMatrix(), 
                lightPos, 
                camera.getPosition()
            );
            
        } catch (Exception e) {
            Logger.warn("Renderer3D", "Error rendering player ship: " + e.getMessage());
        }
    }
    
    /**
     * Render thrust effects for ship
     */
    private void renderThrustEffects(Object playerShip, Camera camera) {
        try {
            if (playerShip == null || camera == null) return;
            
            // Check if ship is thrusting
            java.lang.reflect.Method isThrustingMethod = playerShip.getClass().getMethod("isThrusting");
            java.lang.reflect.Method getPositionMethod = playerShip.getClass().getMethod("getPosition");
            java.lang.reflect.Method getForwardDirectionMethod = playerShip.getClass().getMethod("getForwardDirection");
            
            boolean isThrusting = (Boolean) isThrustingMethod.invoke(playerShip);
            
            if (isThrusting) {
                org.joml.Vector3f thrustPos = (org.joml.Vector3f) getPositionMethod.invoke(playerShip);
                org.joml.Vector3f thrustDir = (org.joml.Vector3f) getForwardDirectionMethod.invoke(playerShip);
                
                // Calculate thrust effect position
                org.joml.Vector3f effectPos = thrustPos.add(thrustDir.mul(-3.0f));
                
                // Render thrust effect using immediate mode
                glPushMatrix();
                glLoadMatrixf(getViewMatrix().mul(getProjectionMatrix()).get(new float[16]));
                
                enableFeature(GL_BLEND, true);
                glBlendFunc(GL_SRC_ALPHA, GL_ONE);
                
                // Orange thrust color
                glColor4f(1.0f, 0.5f, 0.0f, 0.7f);
                
                // Draw thrust quad
                glBegin(GL_QUADS);
                glVertex3f(effectPos.x - 0.5f, effectPos.y - 0.2f, effectPos.z);
                glVertex3f(effectPos.x + 0.5f, effectPos.y - 0.2f, effectPos.z);
                glVertex3f(effectPos.x + 0.5f, effectPos.y + 0.2f, effectPos.z);
                glVertex3f(effectPos.x - 0.5f, effectPos.y + 0.2f, effectPos.z);
                glEnd();
                
                enableFeature(GL_BLEND, false);
                glPopMatrix();
            }
            
        } catch (Exception e) {
            Logger.debug("Renderer3D", "Thrust effects not available: " + e.getMessage());
        }
    }
    
    /**
     * Render additional 3D objects (placeholder for future expansion)
     */
    /**
     * Render additional 3D objects - DEBUG VERSION with large reference objects
     */
    private void renderAdditional3DObjects(Object playerShip, Camera camera, float time) {
        // DEBUG: Add large, obvious reference objects for visibility
        System.out.println("DEBUG: Rendering PlayerShip with real controls and movement at time: " + time);
        
        // NOTE: Do NOT overwrite projection matrices - use existing camera setup!
        // The camera system has already set up proper 3D perspective projection
        // Just render in MODELVIEW mode using the existing camera matrices
        
        glMatrixMode(GL_MODELVIEW);
        
        // NOTE: Camera transformation is already applied by updateCameraMatrices()
        // No need to manually translate the camera position

        // STEP 3: Render the actual 3D spaceship model using PlayerShip data
        
        // Use the real PlayerShip object directly
        if (playerShip != null) {
            
            try {
                // Use reflection to get ship properties
                java.lang.reflect.Method getPositionMethod = playerShip.getClass().getMethod("getPosition");
                java.lang.reflect.Method getRotationMethod = playerShip.getClass().getMethod("getRotation");
                
                org.joml.Vector3f shipPosition = (org.joml.Vector3f) getPositionMethod.invoke(playerShip);
                org.joml.Vector3f shipRotation = (org.joml.Vector3f) getRotationMethod.invoke(playerShip);
                
                System.out.println("DEBUG: PlayerShip Position: " + shipPosition.x + ", " + shipPosition.y + ", " + shipPosition.z);
                
                // Create model matrix for spaceship
                glPushMatrix();
                
                // Apply ship transformation relative to camera
                // The camera already provides the view transformation
                glTranslatef(shipPosition.x, shipPosition.y, shipPosition.z);
                glRotatef(shipRotation.y * 57.2958f, 0.0f, 1.0f, 0.0f); // Convert radians to degrees
                glRotatef(shipRotation.x * 57.2958f, 1.0f, 0.0f, 0.0f);
                glRotatef(shipRotation.z * 57.2958f, 0.0f, 0.0f, 1.0f);
                
                // Scale the spaceship
                glScalef(2.0f, 2.0f, 2.0f);
                
                // Render the spaceship with 3D geometry
                renderSpaceshipGeometry();
                
                glPopMatrix();
                
                System.out.println("DEBUG: Rendered PlayerShip at position: " + shipPosition);
                
            } catch (Exception e) {
                System.out.println("DEBUG: Could not access PlayerShip properties: " + e.getMessage());
                System.out.println("DEBUG: Using default position for testing");
                // Fallback to hardcoded position for testing
                renderDefaultSpaceshipPosition();
            }
        } else {
            System.out.println("DEBUG: No PlayerShip available, using default position");
            // Fallback to hardcoded position for testing
            renderDefaultSpaceshipPosition();
        }
        
        System.out.println("DEBUG: Finished rendering 3D spaceship");
    }
    
    /**
     * Render spaceship geometry (extracted helper method)
     */
    private void renderSpaceshipGeometry() {
        // Nose cone (front)
        glColor3f(0.9f, 0.9f, 0.9f); // White nose
        glBegin(GL_TRIANGLES);
        glVertex3f(0.0f, 0.0f, 0.8f);    // Tip
        glVertex3f(-0.2f, -0.15f, 0.0f); // Bottom base
        glVertex3f(0.2f, -0.15f, 0.0f);  // Bottom base
        glEnd();
        
        // Body (main fuselage)
        glColor3f(0.6f, 0.6f, 0.9f); // Light blue body
        glBegin(GL_QUADS);
        // Front body section
        glVertex3f(-0.2f, -0.15f, 0.0f);
        glVertex3f(0.2f, -0.15f, 0.0f);
        glVertex3f(0.2f, 0.15f, -1.5f);
        glVertex3f(-0.2f, 0.15f, -1.5f);
        glEnd();
        
        // Wings
        glColor3f(0.8f, 0.8f, 0.8f); // Light grey wings
        glBegin(GL_TRIANGLES);
        // Left wing
        glVertex3f(-0.2f, 0.0f, -0.5f);
        glVertex3f(-0.8f, -0.1f, -1.0f);
        glVertex3f(-0.8f, 0.1f, -1.0f);
        
        // Right wing
        glVertex3f(0.2f, 0.0f, -0.5f);
        glVertex3f(0.8f, -0.1f, -1.0f);
        glVertex3f(0.8f, 0.1f, -1.0f);
        glEnd();
    }
    
    /**
     * Render spaceship at default position (fallback method)
     */
    private void renderDefaultSpaceshipPosition() {
        glPushMatrix(); // Save current matrix
        
        // Position the spaceship in 3D space (default position)
        glTranslatef(0.0f, 0.0f, -3.0f); // Move forward 3 units in front of camera
        
        // Render the spaceship
        renderSpaceshipGeometry();
        
        glPopMatrix(); // Restore matrix
    }
    
    /**
     * Handle window resize for Phase 6
     */
    public void onPhase6WindowResize(int width, int height) {
        glViewport(0, 0, width, height);
    }
    
    /**
     * Set ship color for Phase 6
     */
    public void setShipColor(Vector3f color) {
        if (playerShipModel != null) {
            playerShipModel.setColor(color);
        }
    }
    
    /**
     * Regenerate starfield
     */
    public void regenerateStarfield() {
        if (starfield != null) {
            starfield.regenerate();
            Logger.info("Renderer3D", "Starfield regenerated");
        }
    }
    
    /**
     * Set starfield parallax properties
     */
    public void setStarfieldParallax(boolean useParallax, float strength) {
        if (starfield != null) {
            starfield.setUseParallax(useParallax);
            starfield.setParallaxStrength(strength);
        }
    }
    
    private void createMainLight() {
        Vector3f position = new Vector3f(10, 10, 10);
        Vector3f color = new Vector3f(1.0f, 1.0f, 0.9f);
        float intensity = 1.0f;
        
        Light mainLight = new Light("main", Light.Type.DIRECTIONAL, position, color, intensity);
        addLight(mainLight);
    }
    
    private void initializePostProcessing(int width, int height, AssetManager assetManager) {
        Logger.info("Renderer3D", "Initializing post-processing system...");
        
        try {
            postProcessFBO = new FrameBufferObject(width, height);
            
            String vertexShader = """
                #version 410 core
                layout (location = 0) in vec3 aPos;
                layout (location = 1) in vec2 aTexCoord;
                out vec2 TexCoord;
                
                void main() {
                    gl_Position = vec4(aPos, 1.0);
                    TexCoord = aTexCoord;
                }
                """;
            
            String fragmentShader = """
                #version 410 core
                in vec2 TexCoord;
                out vec4 FragColor;
                
                uniform sampler2D screenTexture;
                uniform float time;
                uniform float brightness;
                uniform float contrast;
                uniform float saturation;
                uniform bool useEffects;
                
                vec3 adjustBrightness(vec3 color, float value) {
                    return color * value;
                }
                
                vec3 adjustContrast(vec3 color, float value) {
                    return (color - 0.5) * value + 0.5;
                }
                
                vec3 adjustSaturation(vec3 color, float value) {
                    float gray = dot(color, vec3(0.299, 0.587, 0.114));
                    return mix(vec3(gray), color, value);
                }
                
                void main() {
                    vec4 color = texture(screenTexture, TexCoord);
                    
                    if (useEffects) {
                        // Apply adjustments
                        color.rgb = adjustBrightness(color.rgb, brightness);
                        color.rgb = adjustContrast(color.rgb, contrast);
                        color.rgb = adjustSaturation(color.rgb, saturation);
                        
                        // Add subtle time-based effects
                        float timeEffect = sin(time * 2.0) * 0.02;
                        color.rgb += timeEffect;
                    }
                    
                    FragColor = color;
                }
                """;
            
            postProcessShader = new Shader("post_process");
            postProcessShader.createFromSource(vertexShader, fragmentShader);
            
        } catch (Exception e) {
            Logger.error("Renderer3D", "Failed to initialize post-processing", e);
            postProcessingEnabled = false;
        }
    }
    
    private void initializeShadowMapping(AssetManager assetManager) {
        Logger.info("Renderer3D", "Initializing shadow mapping system...");
        
        try {
            shadowFBO = new FrameBufferObject(shadowMapResolution, shadowMapResolution);
            shadowFBO.createDepthTexture();
            
        } catch (Exception e) {
            Logger.error("Renderer3D", "Failed to initialize shadow mapping", e);
            shadowMappingEnabled = false;
        }
    }
    
    private void bindVAO(int vao) {
        if (currentVAO != vao) {
            glBindVertexArray(vao);
            currentVAO = vao;
        }
    }
    
    private void setupShaderUniforms(Material material, Matrix4f modelMatrix) {
        if (currentShader == null) {
            return;
        }
        
        // Set basic transformation matrices
        setUniform("model", modelMatrix);
        setUniform("view", viewMatrix);
        setUniform("projection", projectionMatrix);
        
        // Calculate and set normal matrix
        normalMatrix.set(modelMatrix).invert().transpose();
        setUniform("normalMatrix", normalMatrix);
        
        // Set lighting uniforms
        setUniform("ambientLight", ambientLight);
        setUniform("fogColor", fogColor);
        setUniform("fogDensity", fogDensity);
        setUniform("fogEnabled", fogEnabled);
        
        // Set light information
        setUniform("lightCount", lights.size());
        for (int i = 0; i < Math.min(lights.size(), 8); i++) { // Max 8 lights
            Light light = lights.get(i);
            setUniform("lights[" + i + "].position", light.getPosition());
            setUniform("lights[" + i + "].color", light.getColor());
            setUniform("lights[" + i + "].intensity", light.getIntensity());
            setUniform("lights[" + i + "].type", light.getType().ordinal());
        }
        
        // Set material properties
        if (material != null) {
            setUniform("material.diffuseColor", material.getDiffuseColor());
            setUniform("material.specularColor", material.getSpecularColor());
            setUniform("material.emissionColor", material.getEmission());
            setUniform("material.shininess", material.getShininess());
            setUniform("material.transparency", material.getTransparency());
        }
    }
    
    private int createTempVAO(float[] vertices, int[] indices) {
        int vao = glGenVertexArrays();
        int vbo = glGenBuffers();
        int ebo = indices != null ? glGenBuffers() : 0;
        
        // Bind VAO
        glBindVertexArray(vao);
        
        // Create and bind VBO
        glBindBuffer(GL_ARRAY_BUFFER, vbo);
        FloatBuffer vertexBuffer = org.lwjgl.BufferUtils.createFloatBuffer(vertices.length);
        vertexBuffer.put(vertices).flip();
        glBufferData(GL_ARRAY_BUFFER, vertexBuffer, GL_STATIC_DRAW);
        
        // Set vertex attribute pointers
        glEnableVertexAttribArray(0); // Position
        glVertexAttribPointer(0, 3, GL_FLOAT, false, 24, 0);
        
        glEnableVertexAttribArray(1); // Normal
        glVertexAttribPointer(1, 3, GL_FLOAT, false, 24, 12);
        
        // Create EBO if indices are provided
        if (indices != null) {
            glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, ebo);
            IntBuffer indexBuffer = org.lwjgl.BufferUtils.createIntBuffer(indices.length);
            indexBuffer.put(indices).flip();
            glBufferData(GL_ELEMENT_ARRAY_BUFFER, indexBuffer, GL_STATIC_DRAW);
        }
        
        // Unbind VAO
        glBindVertexArray(0);
        
        return vao;
    }
    
    private void deleteTempVAO(int vao) {
        int vbo = glGetInteger(GL_ARRAY_BUFFER_BINDING);
        int ebo = glGetInteger(GL_ELEMENT_ARRAY_BUFFER_BINDING);
        
        glDeleteVertexArrays(vao);
        glDeleteBuffers(vbo);
        if (ebo != 0) {
            glDeleteBuffers(ebo);
        }
    }
    
    private void performPostProcessing() {
        // Render to post-process FBO
        postProcessFBO.bind();
        clear();
        
        // Render scene to FBO
        // ... (scene rendering code)
        
        // Render post-process result to screen
        postProcessFBO.unbind();
        
        // Bind post-process shader
        postProcessShader.use();
        setUniform("time", (float) (System.currentTimeMillis() / 1000.0));
        setUniform("brightness", 1.0f);
        setUniform("contrast", 1.0f);
        setUniform("saturation", 1.0f);
        setUniform("useEffects", true);
        
        // Render fullscreen quad
        renderFullscreenQuad(postProcessFBO.getTextureId());
    }
    
    private void renderFullscreenQuad(int textureId) {
        // Create fullscreen quad
        float[] quadVertices = {
            -1.0f, -1.0f, 0.0f, 0.0f,
             1.0f, -1.0f, 1.0f, 0.0f,
             1.0f,  1.0f, 1.0f, 1.0f,
            -1.0f,  1.0f, 0.0f, 1.0f
        };
        
        int[] quadIndices = {0, 1, 2, 0, 2, 3};
        
        renderMesh(quadVertices, quadIndices, postProcessShader, new Matrix4f());
    }
    
    private void renderDebugBoundingBoxes() {
        // Render bounding boxes for debugging
        // This would iterate through rendered objects and draw their bounds
    }
    
    private void updatePerformanceStats() {
        long currentTime = System.currentTimeMillis();
        
        if (currentTime - lastFPSUpdate > 1000) {
            fps = frameCount * 1000.0 / (currentTime - lastFPSUpdate);
            frameCount = 0;
            lastFPSUpdate = currentTime;
        }
        
        frameCount++;
    }
    
    // Utility methods
    public void enableFeature(int feature, boolean enabled) {
        if (enabled) {
            glEnable(feature);
        } else {
            glDisable(feature);
        }
    }
    
    public void setUniform(String name, float value) {
        if (currentShader != null) {
            currentShader.setFloat(name, value);
        }
    }
    
    public void setUniform(String name, int value) {
        if (currentShader != null) {
            currentShader.setInt(name, value);
        }
    }
    
    public void setUniform(String name, boolean value) {
        if (currentShader != null) {
            currentShader.setBool(name, value);
        }
    }
    
    public void setUniform(String name, Vector3f value) {
        if (currentShader != null) {
            currentShader.setVector3(name, value);
        }
    }
    
    public void setUniform(String name, Vector4f value) {
        if (currentShader != null) {
            currentShader.setVector4(name, value);
        }
    }
    
    public void setUniform(String name, Matrix4f value) {
        if (currentShader != null) {
            currentShader.setMatrix4(name, value);
        }
    }
    
    public void addLight(Light light) {
        lights.add(light);
        namedLights.put(light.getName(), light);
    }
    
    public void removeLight(String name) {
        Light light = namedLights.remove(name);
        if (light != null) {
            lights.remove(light);
        }
    }
    
    public Light getLight(String name) {
        return namedLights.get(name);
    }
    
    public void setAmbientLight(Vector3f color) {
        this.ambientLight.set(color);
    }
    
    public void setFog(Vector3f color, float density) {
        this.fogColor.set(color);
        this.fogDensity = density;
    }
    
    public void setProjectionMatrix(Matrix4f matrix) {
        this.projectionMatrix.set(matrix);
    }
    
    public void setViewMatrix(Matrix4f matrix) {
        this.viewMatrix.set(matrix);
    }
    
    public Matrix4f getProjectionMatrix() { return projectionMatrix; }
    public Matrix4f getViewMatrix() { return viewMatrix; }
    public Matrix4f getModelMatrix() { return modelMatrix; }
    
    private Vector3f getMainLightPosition() {
        return lights.isEmpty() ? new Vector3f() : lights.get(0).getPosition();
    }
    
    private Vector3f getCameraPosition() {
        // Extract camera position from view matrix
        // This is a simplified implementation
        return new Vector3f(0, 0, 0);
    }
    
    // Getters for statistics
    public int getDrawCalls() { return drawCalls; }
    public int getVerticesRendered() { return verticesRendered; }
    public int getTrianglesRendered() { return trianglesRendered; }
    public double getRenderTime() { return renderTime; }
    public double getFPS() { return fps; }
    
    // Setters for debugging
    public void setDebugWireframe(boolean enabled) { this.debugWireframe = enabled; }
    public void setDebugNormals(boolean enabled) { this.debugNormals = enabled; }
    public void setDebugBoundingBoxes(boolean enabled) { this.debugBoundingBoxes = enabled; }
    public void setPostProcessingEnabled(boolean enabled) { this.postProcessingEnabled = enabled; }
    public void setShadowMappingEnabled(boolean enabled) { this.shadowMappingEnabled = enabled; }
    public void setWireframeMode(boolean enabled) { this.wireframeMode = enabled; }
    
    public void cleanup() {
        Logger.info("Renderer3D", "Cleaning up 3D renderer...");
        
        // Clean up OpenGL resources
        if (postProcessFBO != null) {
            postProcessFBO.cleanup();
        }
        
        if (shadowFBO != null) {
            shadowFBO.cleanup();
        }
        
        // Clean up shaders
        if (postProcessShader != null) {
            postProcessShader.cleanup();
        }
        
        // Clean up Phase 6 components
        if (playerShipModel != null) {
            playerShipModel.cleanup();
            playerShipModel = null;
        }
        
        if (starfield != null) {
            starfield.cleanup();
            starfield = null;
        }
        
        Logger.info("Renderer3D", "3D renderer cleanup complete");
    }
}
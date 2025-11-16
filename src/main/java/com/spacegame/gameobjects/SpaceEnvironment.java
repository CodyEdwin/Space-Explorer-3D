package com.spacegame.gameobjects;

import com.spacegame.core.AssetManager;
import com.spacegame.graphics.Material;
import com.spacegame.graphics.Model;
import com.spacegame.graphics.Renderer3D;
import com.spacegame.util.Logger;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import java.util.Random;

/**
 * SpaceEnvironment class for rendering space backgrounds and environment
 */
public class SpaceEnvironment {
    
    private final AssetManager assetManager;
    private Model pointModel;
    private Model cubeModel;
    private Model sphereModel;
    
    public SpaceEnvironment(AssetManager assetManager) {
        this.assetManager = assetManager;
        initializeModels();
    }
    
    private void initializeModels() {
        if (assetManager != null) {
            pointModel = assetManager.getModel("point");
            cubeModel = assetManager.getModel("cube");
            sphereModel = assetManager.getModel("sphere");
        }
    }
    
    public void render(Renderer3D renderer, Matrix4f viewMatrix, Matrix4f projectionMatrix) {
        if (renderer == null) {
            Logger.warn("SpaceEnvironment", "Renderer is null, cannot render space environment");
            return;
        }
        
        Logger.info("SpaceEnvironment", "Rendering space environment");
        
        // Render space environment (stars, nebulae, etc.)
        renderStars(renderer);
        renderNebula(renderer);
        renderDistantPlanets(renderer);
        
        Logger.info("SpaceEnvironment", "Space environment rendering complete");
    }
    
    private void renderStars(Renderer3D renderer) {
        if (renderer == null || pointModel == null) {
            Logger.warn("SpaceEnvironment", "Cannot render stars - renderer or point model is null");
            return;
        }
        
        Logger.info("SpaceEnvironment", "Starting to render " + 200 + " stars");
        
        Random random = new Random();
        int numStars = 200;
        
        for (int i = 0; i < numStars; i++) {
            // Random position in a large sphere around the origin
            float x = (random.nextFloat() - 0.5f) * 2000.0f;
            float y = (random.nextFloat() - 0.5f) * 2000.0f;
            float z = -random.nextFloat() * 1000.0f - 200.0f; // Mostly in front of camera
            
            // Random star size and brightness
            float size = random.nextFloat() * 0.5f + 0.1f;
            float brightness = random.nextFloat() * 0.7f + 0.3f;
            
            // Random color tint (white to slightly blue/yellow)
            float colorR = brightness * (0.9f + random.nextFloat() * 0.2f);
            float colorG = brightness * (0.9f + random.nextFloat() * 0.2f);
            float colorB = brightness * (0.8f + random.nextFloat() * 0.4f);
            
            // Create material for the star
            Material starMaterial = new Material("star");
            starMaterial.getAlbedoColor().set(colorR, colorG, colorB);
            
            // Debug first few stars
            if (i < 5) {
                Logger.info("SpaceEnvironment", String.format("Star %d: pos(%.1f, %.1f, %.1f) size=%.2f color(%.2f, %.2f, %.2f)", 
                    i, x, y, z, size, colorR, colorG, colorB));
            }
            
            // Create transformation matrix
            Matrix4f modelMatrix = new Matrix4f();
            modelMatrix.translate(x, y, z);
            modelMatrix.scale(size, size, size);
            
            // Render star using modern renderModel
            renderer.renderModel(pointModel, modelMatrix, starMaterial);
        }
        
        Logger.info("SpaceEnvironment", "Rendered " + numStars + " stars");
    }
    
    private void renderNebula(Renderer3D renderer) {
        if (renderer == null || cubeModel == null) {
            Logger.warn("SpaceEnvironment", "Cannot render nebula - renderer or cube model is null");
            return;
        }
        
        Logger.info("SpaceEnvironment", "Rendering nebula clouds");
        
        // Create large translucent cubes to simulate nebula clouds
        float[][] nebulaData = {
            {0.0f, 0.0f, -800.0f, 300.0f, 0.2f, 0.05f, 0.3f},   // Purple cloud
            {-400.0f, 200.0f, -600.0f, 250.0f, 0.05f, 0.2f, 0.4f}, // Blue cloud
            {500.0f, -300.0f, -500.0f, 280.0f, 0.3f, 0.1f, 0.05f}, // Red cloud
            {-600.0f, -200.0f, -700.0f, 200.0f, 0.15f, 0.25f, 0.15f} // Green cloud
        };
        
        int cloudIndex = 0;
        for (float[] data : nebulaData) {
            float x = data[0];
            float y = data[1];
            float z = data[2];
            float size = data[3];
            float r = data[4];
            float g = data[5];
            float b = data[6];
            
            Logger.info("SpaceEnvironment", String.format("Nebula cloud %d: pos(%.1f, %.1f, %.1f) size=%.1f color(%.2f, %.2f, %.2f)", 
                cloudIndex, x, y, z, size, r, g, b));
            
            // Create material for the nebula (translucent)
            Material nebulaMaterial = new Material("nebula");
            nebulaMaterial.getAlbedoColor().set(r, g, b);
            
            // Create transformation matrix
            Matrix4f modelMatrix = new Matrix4f();
            modelMatrix.translate(x, y, z);
            modelMatrix.scale(size, size, size);
            
            // Render nebula using modern renderModel
            renderer.renderModel(cubeModel, modelMatrix, nebulaMaterial);
            cloudIndex++;
        }
        
        Logger.info("SpaceEnvironment", "Rendered " + nebulaData.length + " nebula clouds");
    }
    
    private void renderDistantPlanets(Renderer3D renderer) {
        if (renderer == null || sphereModel == null) {
            Logger.warn("SpaceEnvironment", "Cannot render planets - renderer or sphere model is null");
            return;
        }
        
        Logger.info("SpaceEnvironment", "Rendering distant planets");
        
        // Render a few distant planets as spheres
        float[][] planetData = {
            {800.0f, 0.0f, -1200.0f, 50.0f, 0.4f, 0.3f, 0.2f},   // Brown planet
            {-900.0f, 400.0f, -1000.0f, 80.0f, 0.2f, 0.4f, 0.6f}, // Blue planet
            {300.0f, -600.0f, -1100.0f, 65.0f, 0.6f, 0.2f, 0.3f},  // Red planet
            {-400.0f, 300.0f, -1300.0f, 90.0f, 0.3f, 0.6f, 0.2f}   // Green planet
        };
        
        int planetIndex = 0;
        for (float[] data : planetData) {
            float x = data[0];
            float y = data[1];
            float z = data[2];
            float radius = data[3];
            float r = data[4];
            float g = data[5];
            float b = data[6];
            
            Logger.info("SpaceEnvironment", String.format("Planet %d: pos(%.1f, %.1f, %.1f) radius=%.1f color(%.2f, %.2f, %.2f)", 
                planetIndex, x, y, z, radius, r, g, b));
            
            // Create material for the planet
            Material planetMaterial = new Material("planet");
            planetMaterial.getAlbedoColor().set(r, g, b);
            
            // Create transformation matrix
            Matrix4f modelMatrix = new Matrix4f();
            modelMatrix.translate(x, y, z);
            modelMatrix.scale(radius, radius, radius);
            
            // Render planet using modern renderModel
            renderer.renderModel(sphereModel, modelMatrix, planetMaterial);
            planetIndex++;
        }
        
        Logger.info("SpaceEnvironment", "Rendered " + planetData.length + " distant planets");
    }
}

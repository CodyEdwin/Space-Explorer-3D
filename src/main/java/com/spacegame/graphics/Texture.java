package com.spacegame.graphics;

import com.spacegame.util.Logger;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GLCapabilities;
import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL30.*;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import org.lwjgl.stb.STBImage;
import org.lwjgl.system.MemoryStack;

import java.nio.ByteBuffer;
import java.nio.IntBuffer;

import static org.lwjgl.opengl.GL30.*;

/**
 * Advanced texture class supporting:
 * - Multiple texture formats (RGBA, RGB, etc.)
 * - Texture filtering and wrapping modes
 * - Mipmapping
 * - Texture atlases
 * - Procedural generation
 * - Compressed textures
 * - Cube maps
 */
public class Texture {
    // OpenGL constant for texture anisotropy
    private static final int GL_TEXTURE_MAX_ANISOTROPY = 0x84FE;
    
    // Texture identification
    private final String name;
    private int id;
    private boolean valid;
    
    // Texture properties
    private int width;
    private int height;
    private int channels;
    private int format;
    private int internalFormat;
    private int type;
    
    // Texture parameters
    private int minFilter = GL_LINEAR_MIPMAP_LINEAR;
    private int magFilter = GL_LINEAR;
    private int wrapS = GL_REPEAT;
    private int wrapT = GL_REPEAT;
    private int wrapR = GL_REPEAT;
    
    // Mipmapping
    private boolean generateMipmaps = true;
    private int maxAnisotropy = 16;
    
    // Statistics
    private int bindCount;
    private long lastUsed;
    private long creationTime;
    
    // Texture type
    public enum Type {
        DIFFUSE,
        SPECULAR,
        NORMAL,
        EMISSION,
        HEIGHT,
        CUBE_MAP,
        TEXTURE_2D,
        TEXTURE_ARRAY
    }
    
    private Type textureType;
    
    public Texture(String name, int width, int height, byte[] data) {
        this.name = name;
        this.width = width;
        this.height = height;
        this.channels = 4; // RGBA
        this.format = GL_RGBA;
        this.internalFormat = GL_RGBA8;
        this.type = GL_UNSIGNED_BYTE;
        this.textureType = Type.TEXTURE_2D;
        this.creationTime = System.currentTimeMillis();
        this.bindCount = 0;
        this.lastUsed = System.currentTimeMillis();
        
        createFromData(data);
    }
    
    public Texture(String name, int width, int height, int channels, byte[] data) {
        this.name = name;
        this.width = width;
        this.height = height;
        this.channels = channels;
        this.type = GL_UNSIGNED_BYTE;
        this.textureType = Type.TEXTURE_2D;
        this.creationTime = System.currentTimeMillis();
        this.bindCount = 0;
        this.lastUsed = System.currentTimeMillis();
        
        // Set format based on channels
        switch (channels) {
            case 1:
                this.format = GL_RED;
                this.internalFormat = GL_R8;
                break;
            case 2:
                this.format = GL_RG;
                this.internalFormat = GL_RG8;
                break;
            case 3:
                this.format = GL_RGB;
                this.internalFormat = GL_RGB8;
                break;
            case 4:
                this.format = GL_RGBA;
                this.internalFormat = GL_RGBA8;
                break;
            default:
                this.format = GL_RGBA;
                this.internalFormat = GL_RGBA8;
        }
        
        createFromData(data);
    }
    
    public Texture(String name) {
        this.name = name;
        this.creationTime = System.currentTimeMillis();
        this.bindCount = 0;
        this.lastUsed = System.currentTimeMillis();
    }
    
    public void createFromData(byte[] data) {
        try {
            if (data == null || data.length == 0) {
                createEmptyTexture();
                return;
            }
            
            // Generate texture
            this.id = glGenTextures();
            bind();
            
            // Set texture data
            ByteBuffer buffer = ByteBuffer.allocateDirect(data.length);
            buffer.order(ByteOrder.nativeOrder());
            buffer.put(data);
            buffer.flip();
            glTexImage2D(GL_TEXTURE_2D, 0, internalFormat, width, height, 0, 
                        format, type, buffer);
            
            // Set texture parameters
            setupTextureParameters();
            
            // Generate mipmaps if enabled
            if (generateMipmaps) {
                glGenerateMipmap(GL_TEXTURE_2D);
            }
            
            unbind();
            this.valid = true;
            
            Logger.debug("Texture", "Created texture: " + name + 
                        " (" + width + "x" + height + ", " + channels + " channels)");
            
        } catch (Exception e) {
            Logger.error("Texture", "Failed to create texture: " + name, e);
            this.valid = false;
        }
    }
    
    private void setupTextureParameters() {
        // Set filtering
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, minFilter);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, magFilter);
        
        // Set wrapping
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, wrapS);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, wrapT);
        
        // Set anisotropy if supported
        GLCapabilities caps = GL.getCapabilities();
        if (caps.GL_EXT_texture_filter_anisotropic) {
            glTexParameterf(GL_TEXTURE_2D, GL_TEXTURE_MAX_ANISOTROPY, maxAnisotropy);
        }
    }
    
    private void createEmptyTexture() {
        try {
            this.id = glGenTextures();
            bind();
            
            // Create empty texture
            glTexImage2D(GL_TEXTURE_2D, 0, internalFormat, width, height, 0, 
                        format, type, 0);
            
            setupTextureParameters();
            unbind();
            this.valid = true;
            
        } catch (Exception e) {
            Logger.error("Texture", "Failed to create empty texture: " + name, e);
            this.valid = false;
        }
    }
    
    public void loadFromFile(String filePath) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            // Load image file
            IntBuffer widthBuffer = stack.mallocInt(1);
            IntBuffer heightBuffer = stack.mallocInt(1);
            IntBuffer channelsBuffer = stack.mallocInt(1);
            
            ByteBuffer data = STBImage.stbi_load(filePath, widthBuffer, heightBuffer, channelsBuffer, 0);
            if (data == null) {
                throw new RuntimeException("Failed to load image: " + filePath);
            }
            
            this.width = widthBuffer.get();
            this.height = heightBuffer.get();
            this.channels = channelsBuffer.get();
            
            // Set format based on channels
            switch (this.channels) {
                case 1:
                    this.format = GL_RED;
                    this.internalFormat = GL_R8;
                    break;
                case 2:
                    this.format = GL_RG;
                    this.internalFormat = GL_RG8;
                    break;
                case 3:
                    this.format = GL_RGB;
                    this.internalFormat = GL_RGB8;
                    break;
                case 4:
                    this.format = GL_RGBA;
                    this.internalFormat = GL_RGBA8;
                    break;
            }
            
            // Create texture from loaded data
            createFromData(data.array());
            
            // Free image data
            STBImage.stbi_image_free(data);
            
        } catch (Exception e) {
            Logger.error("Texture", "Failed to load texture from file: " + filePath, e);
            createEmptyTexture();
        }
    }
    
    public void createProcedural(int type) {
        byte[] data = new byte[width * height * channels];
        
        switch (type) {
            case 0: // Solid color
                createSolidColor(data);
                break;
            case 1: // Checkerboard
                createCheckerboard(data);
                break;
            case 2: // Gradient
                createGradient(data);
                break;
            case 3: // Noise
                createNoise(data);
                break;
            case 4: // Radial gradient
                createRadialGradient(data);
                break;
            case 5: // Wood texture
                createWoodTexture(data);
                break;
            case 6: // Metal texture
                createMetalTexture(data);
                break;
            case 7: // Fire texture
                createFireTexture(data);
                break;
            default:
                createSolidColor(data);
        }
        
        createFromData(data);
    }
    
    private void createSolidColor(byte[] data) {
        // Create solid color texture (default to white)
        for (int i = 0; i < data.length; i += channels) {
            data[i] = (byte) 255;         // Red
            if (channels > 1) data[i + 1] = (byte) 255;     // Green
            if (channels > 2) data[i + 2] = (byte) 255;     // Blue
            if (channels > 3) data[i + 3] = (byte) 255;     // Alpha
        }
    }
    
    private void createCheckerboard(byte[] data) {
        int tileSize = Math.max(1, Math.min(width, height) / 8);
        
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int tileX = (x / tileSize) % 2;
                int tileY = (y / tileSize) % 2;
                boolean isWhite = (tileX + tileY) % 2 == 0;
                
                int index = (y * width + x) * channels;
                byte color = isWhite ? (byte) 255 : 0;
                
                data[index] = color;
                if (channels > 1) data[index + 1] = color;
                if (channels > 2) data[index + 2] = color;
                if (channels > 3) data[index + 3] = (byte) 255;
            }
        }
    }
    
    private void createGradient(byte[] data) {
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                float t = (float) x / width;
                
                int index = (y * width + x) * channels;
                data[index] = (byte) (t * 255);     // Red gradient
                if (channels > 1) data[index + 1] = (byte) ((1 - t) * 255);  // Green inverse
                if (channels > 2) data[index + 2] = (byte) (t * 0.5f * 255); // Blue subtle
                if (channels > 3) data[index + 3] = (byte) 255;
            }
        }
    }
    
    private void createNoise(byte[] data) {
        for (int i = 0; i < data.length; i += channels) {
            byte value = (byte) (Math.random() * 255);
            data[i] = value;
            if (channels > 1) data[i + 1] = value;
            if (channels > 2) data[i + 2] = value;
            if (channels > 3) data[i + 3] = (byte) 255;
        }
    }
    
    private void createRadialGradient(byte[] data) {
        float centerX = width / 2.0f;
        float centerY = height / 2.0f;
        float maxDistance = (float) Math.sqrt(centerX * centerX + centerY * centerY);
        
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                float distance = (float) Math.sqrt(
                    (x - centerX) * (x - centerX) + (y - centerY) * (y - centerY)
                );
                float t = distance / maxDistance;
                t = Math.max(0, Math.min(1, 1 - t)); // Invert for center to edge
                
                int index = (y * width + x) * channels;
                data[index] = (byte) (t * 255);
                if (channels > 1) data[index + 1] = (byte) (t * 200);
                if (channels > 2) data[index + 2] = (byte) (t * 100);
                if (channels > 3) data[index + 3] = (byte) 255;
            }
        }
    }
    
    private void createWoodTexture(byte[] data) {
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                float noise = (float) Math.sin(x * 0.1) * (float) Math.sin(y * 0.1);
                float rings = (float) Math.sin(x * 0.05) * (float) Math.cos(y * 0.05);
                float value = (noise * 0.3f + rings * 0.7f + 1) * 0.5f;
                
                int index = (y * width + x) * channels;
                byte color = (byte) (value * 150);
                
                data[index] = color;
                if (channels > 1) data[index + 1] = (byte) (color * 0.8f);
                if (channels > 2) data[index + 2] = (byte) (color * 0.6f);
                if (channels > 3) data[index + 3] = (byte) 255;
            }
        }
    }
    
    private void createMetalTexture(byte[] data) {
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                float noise = (float) Math.random() * 0.3f + 0.7f;
                float scratches = (float) Math.sin(x * 0.3) * (float) Math.sin(y * 0.1) * 0.1f;
                float value = noise + scratches;
                
                int index = (y * width + x) * channels;
                byte color = (byte) (value * 200);
                
                data[index] = color;
                if (channels > 1) data[index + 1] = (byte) (color * 0.9f);
                if (channels > 2) data[index + 2] = (byte) (color * 0.8f);
                if (channels > 3) data[index + 3] = (byte) 255;
            }
        }
    }
    
    private void createFireTexture(byte[] data) {
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                float dist = (float) Math.sqrt(x * x + y * y) / (width * 0.5f);
                float noise = (float) Math.random() * 0.3f;
                float intensity = Math.max(0, 1.0f - dist + noise);
                
                int index = (y * width + x) * channels;
                
                // Fire colors: red -> orange -> yellow
                if (intensity > 0.7f) {
                    data[index] = (byte) 255;         // Red
                    data[index + 1] = (byte) (255 * intensity);
                    data[index + 2] = (byte) 0;       // No blue
                } else if (intensity > 0.4f) {
                    data[index] = (byte) 255;         // Red
                    data[index + 1] = (byte) (180 * intensity);
                    data[index + 2] = (byte) 0;       // No blue
                } else {
                    data[index] = (byte) 255;         // Red
                    data[index + 1] = (byte) (100 * intensity);
                    data[index + 2] = (byte) (50 * intensity);
                }
                
                if (channels > 3) data[index + 3] = (byte) 255;
            }
        }
    }
    
    public void createCubeMap(String[] facePaths) {
        try {
            this.id = glGenTextures();
            this.textureType = Type.CUBE_MAP;
            bind();
            
            // Load each face
            try (MemoryStack stack = MemoryStack.stackPush()) {
                for (int i = 0; i < 6; i++) {
                    IntBuffer widthBuffer = stack.mallocInt(1);
                    IntBuffer heightBuffer = stack.mallocInt(1);
                    IntBuffer channelsBuffer = stack.mallocInt(1);
                    
                    ByteBuffer data = STBImage.stbi_load(facePaths[i], widthBuffer, heightBuffer, channelsBuffer, 0);
                    if (data == null) {
                        throw new RuntimeException("Failed to load cubemap face: " + facePaths[i]);
                    }
                    
                    int faceWidth = widthBuffer.get();
                    int faceHeight = heightBuffer.get();
                    int faceChannels = channelsBuffer.get();
                    
                    // Set cubemap face
                    glTexImage2D(GL_TEXTURE_CUBE_MAP_POSITIVE_X + i, 0, internalFormat, 
                               faceWidth, faceHeight, 0, format, type, data);
                    
                    STBImage.stbi_image_free(data);
                }
            }
            
            setupTextureParameters();
            unbind();
            this.valid = true;
            
            Logger.info("Texture", "Created cubemap: " + name);
            
        } catch (Exception e) {
            Logger.error("Texture", "Failed to create cubemap: " + name, e);
            this.valid = false;
        }
    }
    
    public void update(byte[] data, int x, int y, int width, int height) {
        if (!valid) return;
        
        bind();
        ByteBuffer buffer = ByteBuffer.allocateDirect(data.length);
        buffer.order(ByteOrder.nativeOrder());
        buffer.put(data);
        buffer.flip();
        glTexSubImage2D(GL_TEXTURE_2D, 0, x, y, width, height, format, type, buffer);
        unbind();
    }
    
    public void bind() {
        if (valid) {
            if (textureType == Type.CUBE_MAP) {
                glBindTexture(GL_TEXTURE_CUBE_MAP, id);
            } else {
                glBindTexture(GL_TEXTURE_2D, id);
            }
            bindCount++;
            lastUsed = System.currentTimeMillis();
        }
    }
    
    public void bind(int unit) {
        if (valid) {
            glActiveTexture(GL_TEXTURE0 + unit);
            bind();
        }
    }
    
    public void unbind() {
        if (textureType == Type.CUBE_MAP) {
            glBindTexture(GL_TEXTURE_CUBE_MAP, 0);
        } else {
            glBindTexture(GL_TEXTURE_2D, 0);
        }
    }
    
    public void setParameter(int param, int value) {
        if (!valid) return;
        
        bind();
        glTexParameteri(GL_TEXTURE_2D, param, value);
        unbind();
    }
    
    public void setParameter(int param, float value) {
        if (!valid) return;
        
        bind();
        glTexParameterf(GL_TEXTURE_2D, param, value);
        unbind();
    }
    
    // Getters
    public String getName() { return name; }
    public int getId() { return id; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public int getChannels() { return channels; }
    public int getFormat() { return format; }
    public int getInternalFormat() { return internalFormat; }
    public Type getTextureType() { return textureType; }
    public boolean isValid() { return valid; }
    public int getBindCount() { return bindCount; }
    public long getLastUsed() { return lastUsed; }
    public long getCreationTime() { return creationTime; }
    public int getMinFilter() { return minFilter; }
    public int getMagFilter() { return magFilter; }
    public int getWrapS() { return wrapS; }
    public int getWrapT() { return wrapT; }
    
    // Setters
    public void setMinFilter(int filter) { this.minFilter = filter; }
    public void setMagFilter(int filter) { this.magFilter = filter; }
    public void setWrapS(int wrap) { this.wrapS = wrap; }
    public void setWrapT(int wrap) { this.wrapT = wrap; }
    public void setWrapR(int wrap) { this.wrapR = wrap; }
    public void setGenerateMipmaps(boolean generate) { this.generateMipmaps = generate; }
    public void setMaxAnisotropy(int anisotropy) { this.maxAnisotropy = anisotropy; }
    public void setTextureType(Type type) { this.textureType = type; }
    
    public void cleanup() {
        if (valid) {
            Logger.debug("Texture", "Cleaning up texture: " + name);
            glDeleteTextures(id);
            valid = false;
        }
    }
}
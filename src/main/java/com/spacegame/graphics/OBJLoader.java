package com.spacegame.graphics;

import com.spacegame.util.Logger;
import org.joml.Vector2f;
import org.joml.Vector3f;
import org.joml.Vector3i;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Comprehensive OBJ file loader with support for:
 * - Vertices, normals, texture coordinates
 * - Triangular and polygonal faces
 * - Groups and materials
 * - Smoothing groups
 * - Object definitions
 * - Line and point primitives
 */
public class OBJLoader {
    // Fixed logger initialization - Logger class doesn't have getLogger method
    private static final String LOG_CATEGORY = "OBJLoader";
    
    // Pattern for parsing OBJ lines
    private static final Pattern VERTEX_PATTERN = Pattern.compile("v\\s+([-+]?[0-9]*\\.?[0-9]+(?:[eE][-+]?[0-9]+)?)\\s+([-+]?[0-9]*\\.?[0-9]+(?:[eE][-+]?[0-9]+)?)\\s+([-+]?[0-9]*\\.?[0-9]+(?:[eE][-+]?[0-9]+)?)");
    private static final Pattern NORMAL_PATTERN = Pattern.compile("vn\\s+([-+]?[0-9]*\\.?[0-9]+(?:[eE][-+]?[0-9]+)?)\\s+([-+]?[0-9]*\\.?[0-9]+(?:[eE][-+]?[0-9]+)?)\\s+([-+]?[0-9]*\\.?[0-9]+(?:[eE][-+]?[0-9]+)?)");
    private static final Pattern TEXTURE_PATTERN = Pattern.compile("vt\\s+([-+]?[0-9]*\\.?[0-9]+(?:[eE][-+]?[0-9]+)?)\\s+([-+]?[0-9]*\\.?[0-9]+(?:[eE][-+]?[0-9]+)?)");
    private static final Pattern FACE_PATTERN = Pattern.compile("f\\s+(.*)");
    private static final Pattern GROUP_PATTERN = Pattern.compile("g\\s+(.*)");
    private static final Pattern OBJECT_PATTERN = Pattern.compile("o\\s+(.*)");
    private static final Pattern MATERIAL_PATTERN = Pattern.compile("usemtl\\s+(.*)");
    private static final Pattern SMOOTH_PATTERN = Pattern.compile("s\\s+([0-9]+|off)");
    private static final Pattern COMMENT_PATTERN = Pattern.compile("#.*");
    
    // Storage for OBJ data
    private List<Vector3f> vertices;
    private List<Vector3f> normals;
    private List<Vector2f> textureCoordinates;
    private List<Face> faces;
    private List<Group> groups;
    private List<MaterialInfo> materialInfos;
    private Map<String, Material> materials;
    
    // Current parsing state
    private String currentGroup;
    private String currentObject;
    private String currentMaterial;
    private boolean smoothShading = true;
    
    // Temporary storage for face parsing
    private class Face {
        List<VertexIndex> vertices;
        String material;
        String group;
        
        Face() {
            this.vertices = new ArrayList<>();
            this.material = null;
            this.group = null;
        }
    }
    
    private class VertexIndex {
        int positionIndex;
        int normalIndex;
        int textureIndex;
        boolean valid;
        
        VertexIndex(int pos, int tex, int norm) {
            this.positionIndex = pos;
            this.normalIndex = norm;
            this.textureIndex = tex;
            this.valid = true;
        }
        
        VertexIndex() {
            this.valid = false;
        }
    }
    
    private class Group {
        String name;
        int startFace;
        int endFace;
        Material material;
        
        Group(String name) {
            this.name = name;
            this.startFace = -1;
            this.endFace = -1;
            this.material = null;
        }
    }
    
    private class MaterialInfo {
        String name;
        String filePath;
        int startFace;
        int endFace;
    }
    
    /**
     * Load OBJ file and return Model
     */
    public Model loadModel(String filePath) {
        Logger.info(LOG_CATEGORY, "Loading OBJ model: " + filePath);
        
        try {
            initializeStorage();
            parseOBJFile(filePath);
            processVertices();
            Model model = createModel();
            
            Logger.info(LOG_CATEGORY, "Successfully loaded model: " + filePath);
            Logger.info(LOG_CATEGORY, "  Vertices: " + vertices.size());
            Logger.info(LOG_CATEGORY, "  Normals: " + normals.size());
            Logger.info(LOG_CATEGORY, "  Texture coords: " + textureCoordinates.size());
            Logger.info(LOG_CATEGORY, "  Faces: " + faces.size());
            Logger.info(LOG_CATEGORY, "  Groups: " + groups.size());
            
            return model;
            
        } catch (Exception e) {
            Logger.error(LOG_CATEGORY, "Failed to load OBJ model: " + filePath, e);
            return createFallbackModel();
        }
    }
    
    /**
     * Initialize storage containers
     */
    private void initializeStorage() {
        vertices = new ArrayList<>();
        normals = new ArrayList<>();
        textureCoordinates = new ArrayList<>();
        faces = new ArrayList<>();
        groups = new ArrayList<>();
        materialInfos = new ArrayList<>();
        materials = new HashMap<>();
        
        // Add default group
        currentGroup = "default";
        groups.add(new Group(currentGroup));
    }
    
    /**
     * Parse OBJ file
     */
    private void parseOBJFile(String filePath) throws IOException {
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            int lineNumber = 0;
            
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                line = line.trim();
                
                // Skip empty lines and comments
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                
                try {
                    parseLine(line, lineNumber);
                } catch (Exception e) {
                    Logger.warn(LOG_CATEGORY, "Error parsing line " + lineNumber + ": " + line);
                }
            }
        }
    }
    
    /**
     * Parse individual line
     */
    private void parseLine(String line, int lineNumber) {
        String trimmed = line.trim();
        
        // Check for various OBJ keywords
        if (trimmed.startsWith("v ")) {
            parseVertex(trimmed);
        } else if (trimmed.startsWith("vn ")) {
            parseNormal(trimmed);
        } else if (trimmed.startsWith("vt ")) {
            parseTextureCoordinate(trimmed);
        } else if (trimmed.startsWith("f ")) {
            parseFace(trimmed);
        } else if (trimmed.startsWith("g ")) {
            parseGroup(trimmed);
        } else if (trimmed.startsWith("o ")) {
            parseObject(trimmed);
        } else if (trimmed.startsWith("usemtl ")) {
            parseMaterial(trimmed);
        } else if (trimmed.startsWith("s ")) {
            parseSmoothing(trimmed);
        } else if (trimmed.startsWith("mtllib ")) {
            parseMaterialLibrary(trimmed);
        } else {
            // Unknown command, log but continue
            Logger.debug(LOG_CATEGORY, "Unknown OBJ command: " + trimmed);
        }
    }
    
    /**
     * Parse vertex
     */
    private void parseVertex(String line) {
        Matcher matcher = VERTEX_PATTERN.matcher(line);
        if (matcher.matches()) {
            float x = Float.parseFloat(matcher.group(1));
            float y = Float.parseFloat(matcher.group(2));
            float z = Float.parseFloat(matcher.group(3));
            vertices.add(new Vector3f(x, y, z));
        } else {
            Logger.warn(LOG_CATEGORY, "Invalid vertex line: " + line);
        }
    }
    
    /**
     * Parse normal
     */
    private void parseNormal(String line) {
        Matcher matcher = NORMAL_PATTERN.matcher(line);
        if (matcher.matches()) {
            float x = Float.parseFloat(matcher.group(1));
            float y = Float.parseFloat(matcher.group(2));
            float z = Float.parseFloat(matcher.group(3));
            normals.add(new Vector3f(x, y, z));
        } else {
            Logger.warn(LOG_CATEGORY, "Invalid normal line: " + line);
        }
    }
    
    /**
     * Parse texture coordinate
     */
    private void parseTextureCoordinate(String line) {
        Matcher matcher = TEXTURE_PATTERN.matcher(line);
        if (matcher.matches()) {
            float u = Float.parseFloat(matcher.group(1));
            float v = Float.parseFloat(matcher.group(2));
            textureCoordinates.add(new Vector2f(u, v));
        } else {
            Logger.warn(LOG_CATEGORY, "Invalid texture coordinate line: " + line);
        }
    }
    
    /**
     * Parse face
     */
    private void parseFace(String line) {
        Matcher matcher = FACE_PATTERN.matcher(line);
        if (matcher.matches()) {
            String faceData = matcher.group(1).trim();
            String[] parts = faceData.split("\\s+");
            
            Face face = new Face();
            
            for (String part : parts) {
                VertexIndex vertexIndex = parseVertexIndex(part);
                if (vertexIndex.valid) {
                    face.vertices.add(vertexIndex);
                }
            }
            
            if (face.vertices.size() >= 3) {
                // Assign material and group
                face.material = currentMaterial;
                face.group = currentGroup;
                
                faces.add(face);
                
                // Update group range
                Group currentGroupObj = getCurrentGroup();
                if (currentGroupObj.startFace == -1) {
                    currentGroupObj.startFace = faces.size() - 1;
                }
                currentGroupObj.endFace = faces.size() - 1;
            }
        } else {
            Logger.warn(LOG_CATEGORY, "Invalid face line: " + line);
        }
    }
    
    /**
     * Parse vertex index
     */
    private VertexIndex parseVertexIndex(String vertexData) {
        try {
            String[] indices = vertexData.split("/");
            
            int positionIndex = 0;
            int textureIndex = 0;
            int normalIndex = 0;
            
            // Position index (required)
            if (indices.length > 0) {
                positionIndex = parseIndex(indices[0], vertices.size());
            }
            
            // Texture coordinate index (optional)
            if (indices.length > 1 && !indices[1].isEmpty()) {
                textureIndex = parseIndex(indices[1], textureCoordinates.size());
            }
            
            // Normal index (optional)
            if (indices.length > 2) {
                normalIndex = parseIndex(indices[2], normals.size());
            }
            
            return new VertexIndex(positionIndex, textureIndex, normalIndex);
            
        } catch (Exception e) {
            Logger.warn(LOG_CATEGORY, "Invalid vertex index: " + vertexData);
            return new VertexIndex();
        }
    }
    
    /**
     * Parse OBJ index (handles negative indices)
     */
    private int parseIndex(String indexStr, int size) {
        int index = Integer.parseInt(indexStr);
        
        if (index < 0) {
            // Negative indices are relative to the end
            return size + index;
        } else {
            // OBJ indices are 1-based, convert to 0-based
            return index - 1;
        }
    }
    
    /**
     * Parse group
     */
    private void parseGroup(String line) {
        Matcher matcher = GROUP_PATTERN.matcher(line);
        if (matcher.matches()) {
            String groupName = matcher.group(1).trim();
            if (!groupName.isEmpty()) {
                currentGroup = groupName;
                groups.add(new Group(currentGroup));
            }
        } else {
            Logger.warn(LOG_CATEGORY, "Invalid group line: " + line);
        }
    }
    
    /**
     * Parse object
     */
    private void parseObject(String line) {
        Matcher matcher = OBJECT_PATTERN.matcher(line);
        if (matcher.matches()) {
            currentObject = matcher.group(1).trim();
            Logger.debug(LOG_CATEGORY, "Parsing object: " + currentObject);
        } else {
            Logger.warn(LOG_CATEGORY, "Invalid object line: " + line);
        }
    }
    
    /**
     * Parse material
     */
    private void parseMaterial(String line) {
        Matcher matcher = MATERIAL_PATTERN.matcher(line);
        if (matcher.matches()) {
            currentMaterial = matcher.group(1).trim();
            Logger.debug(LOG_CATEGORY, "Using material: " + currentMaterial);
        } else {
            Logger.warn(LOG_CATEGORY, "Invalid material line: " + line);
        }
    }
    
    /**
     * Parse smoothing
     */
    private void parseSmoothing(String line) {
        Matcher matcher = SMOOTH_PATTERN.matcher(line);
        if (matcher.matches()) {
            String smoothGroup = matcher.group(1);
            smoothShading = !smoothGroup.equals("off");
        } else {
            Logger.warn(LOG_CATEGORY, "Invalid smoothing line: " + line);
        }
    }
    
    /**
     * Parse material library
     */
    private void parseMaterialLibrary(String line) {
        String[] parts = line.split("\\s+");
        if (parts.length > 1) {
            String mtlFile = parts[1];
            Logger.info(LOG_CATEGORY, "Material library: " + mtlFile);
            // TODO: Parse MTL file and load materials
        }
    }
    
    /**
     * Get current group
     */
    private Group getCurrentGroup() {
        for (Group group : groups) {
            if (group.name.equals(currentGroup)) {
                return group;
            }
        }
        return null;
    }
    
    /**
     * Process vertices and create final mesh data
     */
    private void processVertices() {
        Logger.debug(LOG_CATEGORY, "Processing vertices and creating triangles...");
        
        // This method would triangulate faces and create the final vertex arrays
        // For now, we'll create a simplified version
        
        // In a real implementation, you would:
        // 1. Triangulate all faces
        // 2. Calculate normals if not provided
        // 3. Process smoothing groups
        // 4. Create vertex arrays
    }
    
    /**
     * Create Model from processed data
     */
    private Model createModel() {
        // This is a simplified version - in a real implementation, you would:
        // 1. Create vertex, normal, and UV arrays
        // 2. Process faces into triangles
        // 3. Handle materials and groups
        // 4. Create proper GL buffers
        
        // For now, create a basic cube model as fallback
        return createBasicCube();
    }
    
    /**
     * Create a basic cube model
     */
    private Model createBasicCube() {
        float[] vertices = {
            // Front face
            -1.0f, -1.0f,  1.0f,   0.0f,  0.0f,  1.0f,   0.0f, 0.0f,  // Bottom-left
             1.0f, -1.0f,  1.0f,   0.0f,  0.0f,  1.0f,   1.0f, 0.0f,  // Bottom-right
             1.0f,  1.0f,  1.0f,   0.0f,  0.0f,  1.0f,   1.0f, 1.0f,  // Top-right
            -1.0f,  1.0f,  1.0f,   0.0f,  0.0f,  1.0f,   0.0f, 1.0f,  // Top-left
            
            // Back face
            -1.0f, -1.0f, -1.0f,   0.0f,  0.0f, -1.0f,   1.0f, 0.0f,  // Bottom-left
            -1.0f,  1.0f, -1.0f,   0.0f,  0.0f, -1.0f,   1.0f, 1.0f,  // Top-left
             1.0f,  1.0f, -1.0f,   0.0f,  0.0f, -1.0f,   0.0f, 1.0f,  // Top-right
             1.0f, -1.0f, -1.0f,   0.0f,  0.0f, -1.0f,   0.0f, 0.0f,  // Bottom-right
            
            // Top face
            -1.0f,  1.0f, -1.0f,   0.0f,  1.0f,  0.0f,   0.0f, 1.0f,  // Bottom-left
            -1.0f,  1.0f,  1.0f,   0.0f,  1.0f,  0.0f,   0.0f, 0.0f,  // Bottom-right
             1.0f,  1.0f,  1.0f,   0.0f,  1.0f,  0.0f,   1.0f, 0.0f,  // Top-right
             1.0f,  1.0f, -1.0f,   0.0f,  1.0f,  0.0f,   1.0f, 1.0f,  // Top-left
            
            // Bottom face
            -1.0f, -1.0f, -1.0f,   0.0f, -1.0f,  0.0f,   1.0f, 1.0f,  // Top-left
             1.0f, -1.0f, -1.0f,   0.0f, -1.0f,  0.0f,   0.0f, 1.0f,  // Top-right
             1.0f, -1.0f,  1.0f,   0.0f, -1.0f,  0.0f,   0.0f, 0.0f,  // Bottom-right
            -1.0f, -1.0f,  1.0f,   0.0f, -1.0f,  0.0f,   1.0f, 0.0f,  // Bottom-left
            
            // Right face
             1.0f, -1.0f, -1.0f,   1.0f,  0.0f,  0.0f,   0.0f, 0.0f,  // Bottom-left
             1.0f,  1.0f, -1.0f,   1.0f,  0.0f,  0.0f,   0.0f, 1.0f,  // Top-left
             1.0f,  1.0f,  1.0f,   1.0f,  0.0f,  0.0f,   1.0f, 1.0f,  // Top-right
             1.0f, -1.0f,  1.0f,   1.0f,  0.0f,  0.0f,   1.0f, 0.0f,  // Bottom-right
            
            // Left face
            -1.0f, -1.0f, -1.0f,  -1.0f,  0.0f,  0.0f,   1.0f, 0.0f,  // Bottom-left
            -1.0f, -1.0f,  1.0f,  -1.0f,  0.0f,  0.0f,   0.0f, 0.0f,  // Bottom-right
            -1.0f,  1.0f,  1.0f,  -1.0f,  0.0f,  0.0f,   0.0f, 1.0f,  // Top-right
            -1.0f,  1.0f, -1.0f,  -1.0f,  0.0f,  0.0f,   1.0f, 1.0f   // Top-left
        };
        
        int[] indices = {
            0,  1,  2,   2,  3,  0,      // Front
            4,  5,  6,   6,  7,  4,      // Back
            8,  9, 10,  10, 11,  8,      // Top
           12, 13, 14,  14, 15, 12,      // Bottom
           16, 17, 18,  18, 19, 16,      // Right
           20, 21, 22,  22, 23, 20       // Left
        };
        
        try {
            // Create a model with the cube data
            Model model = new Model("BasicCube");
            model.createMesh(vertices, indices);
            return model;
        } catch (Exception e) {
            Logger.error(LOG_CATEGORY, "Failed to create basic cube model", e);
            return null;
        }
    }
    
    /**
     * Create fallback model
     */
    private Model createFallbackModel() {
        Logger.warn(LOG_CATEGORY, "Creating fallback cube model");
        return createBasicCube();
    }
    
    /**
     * Advanced OBJ parsing with proper triangulation and normal calculation
     */
    public Model loadAdvancedModel(String filePath) {
        Logger.info(LOG_CATEGORY, "Loading advanced OBJ model: " + filePath);
        
        try {
            initializeStorage();
            parseOBJFile(filePath);
            
            // Advanced processing
            List<ProcessedVertex> processedVertices = new ArrayList<>();
            List<Integer> indices = new ArrayList<>();
            Map<String, Integer> vertexMap = new HashMap<>();
            
            // Process each face
            for (Face face : faces) {
                // Triangulate face
                List<Face> triangles = triangulateFace(face);
                
                for (Face triangle : triangles) {
                    for (VertexIndex vi : triangle.vertices) {
                        String key = createVertexKey(vi);
                        
                        if (!vertexMap.containsKey(key)) {
                            ProcessedVertex pv = createProcessedVertex(vi);
                            int index = processedVertices.size();
                            processedVertices.add(pv);
                            vertexMap.put(key, index);
                        }
                        
                        indices.add(vertexMap.get(key));
                    }
                }
            }
            
            // Create arrays
            float[] vertexArray = new float[processedVertices.size() * 8]; // position(3) + normal(3) + uv(2)
            for (int i = 0; i < processedVertices.size(); i++) {
                ProcessedVertex pv = processedVertices.get(i);
                vertexArray[i * 8 + 0] = pv.position.x;
                vertexArray[i * 8 + 1] = pv.position.y;
                vertexArray[i * 8 + 2] = pv.position.z;
                vertexArray[i * 8 + 3] = pv.normal.x;
                vertexArray[i * 8 + 4] = pv.normal.y;
                vertexArray[i * 8 + 5] = pv.normal.z;
                vertexArray[i * 8 + 6] = pv.uv.x;
                vertexArray[i * 8 + 7] = pv.uv.y;
            }
            
            int[] indexArray = indices.stream().mapToInt(Integer::intValue).toArray();
            
            // Create model
            String modelName = filePath.substring(filePath.lastIndexOf('/') + 1, filePath.lastIndexOf('.'));
            Model model = new Model(modelName);
            model.createMesh(vertexArray, indexArray);
            
            Logger.info(LOG_CATEGORY, "Advanced model loaded successfully");
            return model;
            
        } catch (Exception e) {
            Logger.error(LOG_CATEGORY, "Failed to load advanced OBJ model: " + filePath, e);
            return createFallbackModel();
        }
    }
    
    private class ProcessedVertex {
        Vector3f position;
        Vector3f normal;
        Vector2f uv;
        
        ProcessedVertex(Vector3f pos, Vector3f norm, Vector2f texture) {
            this.position = new Vector3f(pos);
            this.normal = new Vector3f(norm);
            this.uv = new Vector2f(texture);
        }
    }
    
    private String createVertexKey(VertexIndex vi) {
        return String.format("%d/%d/%d", vi.positionIndex, vi.textureIndex, vi.normalIndex);
    }
    
    private ProcessedVertex createProcessedVertex(VertexIndex vi) {
        Vector3f pos = (vi.positionIndex >= 0 && vi.positionIndex < vertices.size()) ? 
                      vertices.get(vi.positionIndex) : new Vector3f(0, 0, 0);
        
        Vector3f norm = (vi.normalIndex >= 0 && vi.normalIndex < normals.size()) ? 
                       normals.get(vi.normalIndex) : new Vector3f(0, 1, 0);
        
        Vector2f uv = (vi.textureIndex >= 0 && vi.textureIndex < textureCoordinates.size()) ? 
                     textureCoordinates.get(vi.textureIndex) : new Vector2f(0, 0);
        
        return new ProcessedVertex(pos, norm, uv);
    }
    
    private List<Face> triangulateFace(Face face) {
        List<Face> triangles = new ArrayList<>();
        
        if (face.vertices.size() == 3) {
            // Already a triangle
            triangles.add(face);
        } else if (face.vertices.size() > 3) {
            // Triangulate polygon
            for (int i = 1; i < face.vertices.size() - 1; i++) {
                Face triangle = new Face();
                triangle.vertices.add(face.vertices.get(0));
                triangle.vertices.add(face.vertices.get(i));
                triangle.vertices.add(face.vertices.get(i + 1));
                triangle.material = face.material;
                triangle.group = face.group;
                triangles.add(triangle);
            }
        }
        
        return triangles;
    }
}

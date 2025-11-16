package com.spacegame.math;

/**
 * MatrixMath - 4x4 Matrix Operations for 3D Graphics
 * Part of Phase 3: 3D Rendering Implementation
 */
public class MatrixMath {
    
    /**
     * Create identity matrix (4x4)
     */
    public static float[] createIdentityMatrix() {
        return new float[] {
            1, 0, 0, 0,
            0, 1, 0, 0,
            0, 0, 1, 0,
            0, 0, 0, 1
        };
    }
    
    /**
     * Create perspective projection matrix
     */
    public static float[] createPerspectiveMatrix(float fov, float aspect, float near, float far) {
        float[] result = new float[16];
        float fovRadians = (float) Math.toRadians(fov);
        float f = 1.0f / (float) Math.tan(fovRadians / 2.0f);
        
        result[0] = f / aspect;
        result[1] = 0;
        result[2] = 0;
        result[3] = 0;
        
        result[4] = 0;
        result[5] = f;
        result[6] = 0;
        result[7] = 0;
        
        result[8] = 0;
        result[9] = 0;
        result[10] = (far + near) / (near - far);
        result[11] = -1;
        
        result[12] = 0;
        result[13] = 0;
        result[14] = (2 * far * near) / (near - far);
        result[15] = 0;
        
        return result;
    }
    
    /**
     * Create lookAt view matrix
     */
    public static float[] createLookAtMatrix(float[] eye, float[] center, float[] up) {
        float[] result = createIdentityMatrix();
        
        // Calculate forward, side, and up vectors
        float[] forward = normalize(subtract(center, eye));
        float[] side = normalize(cross(forward, up));
        float[] up2 = cross(side, forward);
        
        // Set the rotation part of the matrix
        result[0] = side[0];
        result[1] = up2[0];
        result[2] = -forward[0];
        result[3] = 0;
        
        result[4] = side[1];
        result[5] = up2[1];
        result[6] = -forward[1];
        result[7] = 0;
        
        result[8] = side[2];
        result[9] = up2[2];
        result[10] = -forward[2];
        result[11] = 0;
        
        // Set the translation part of the matrix
        result[12] = -dot(side, eye);
        result[13] = -dot(up2, eye);
        result[14] = dot(forward, eye);
        result[15] = 1;
        
        return result;
    }
    
    /**
     * Create translation matrix
     */
    public static float[] createTranslationMatrix(float x, float y, float z) {
        float[] result = createIdentityMatrix();
        result[12] = x;
        result[13] = y;
        result[14] = z;
        return result;
    }
    
    /**
     * Create rotation matrix (X-axis)
     */
    public static float[] createRotationXMatrix(float angle) {
        float[] result = createIdentityMatrix();
        float c = (float) Math.cos(angle);
        float s = (float) Math.sin(angle);
        
        result[5] = c;
        result[6] = s;
        result[9] = -s;
        result[10] = c;
        
        return result;
    }
    
    /**
     * Create rotation matrix (Y-axis)
     */
    public static float[] createRotationYMatrix(float angle) {
        float[] result = createIdentityMatrix();
        float c = (float) Math.cos(angle);
        float s = (float) Math.sin(angle);
        
        result[0] = c;
        result[2] = -s;
        result[8] = s;
        result[10] = c;
        
        return result;
    }
    
    /**
     * Create rotation matrix (Z-axis)
     */
    public static float[] createRotationZMatrix(float angle) {
        float[] result = createIdentityMatrix();
        float c = (float) Math.cos(angle);
        float s = (float) Math.sin(angle);
        
        result[0] = c;
        result[1] = s;
        result[4] = -s;
        result[5] = c;
        
        return result;
    }
    
    /**
     * Create scale matrix
     */
    public static float[] createScaleMatrix(float x, float y, float z) {
        float[] result = createIdentityMatrix();
        result[0] = x;
        result[5] = y;
        result[10] = z;
        return result;
    }
    
    /**
     * Multiply two 4x4 matrices
     */
    public static float[] multiplyMatrices(float[] a, float[] b) {
        float[] result = new float[16];
        
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                result[i * 4 + j] = 0;
                for (int k = 0; k < 4; k++) {
                    result[i * 4 + j] += a[i * 4 + k] * b[k * 4 + j];
                }
            }
        }
        
        return result;
    }
    
    /**
     * Create model matrix (translation * rotation * scale)
     */
    public static float[] createModelMatrix(float[] translation, float[] rotation, float[] scale) {
        float[] result = createIdentityMatrix();
        
        // Apply scale first
        if (scale != null) {
            result = multiplyMatrices(result, createScaleMatrix(scale[0], scale[1], scale[2]));
        }
        
        // Apply rotations
        if (rotation != null && rotation.length >= 3) {
            result = multiplyMatrices(result, createRotationXMatrix(rotation[0]));
            result = multiplyMatrices(result, createRotationYMatrix(rotation[1]));
            result = multiplyMatrices(result, createRotationZMatrix(rotation[2]));
        }
        
        // Apply translation last
        if (translation != null) {
            result = multiplyMatrices(result, createTranslationMatrix(translation[0], translation[1], translation[2]));
        }
        
        return result;
    }
    
    // Vector operations
    private static float[] subtract(float[] a, float[] b) {
        return new float[] { a[0] - b[0], a[1] - b[1], a[2] - b[2] };
    }
    
    private static float dot(float[] a, float[] b) {
        return a[0] * b[0] + a[1] * b[1] + a[2] * b[2];
    }
    
    private static float[] cross(float[] a, float[] b) {
        return new float[] {
            a[1] * b[2] - a[2] * b[1],
            a[2] * b[0] - a[0] * b[2],
            a[0] * b[1] - a[1] * b[0]
        };
    }
    
    private static float[] normalize(float[] v) {
        float length = (float) Math.sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2]);
        if (length > 0) {
            return new float[] { v[0] / length, v[1] / length, v[2] / length };
        }
        return new float[] { 0, 0, 0 };
    }
}
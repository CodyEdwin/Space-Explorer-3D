#version 410 core

// Vertex shader for basic 3D rendering with lighting

// Input attributes
layout (location = 0) in vec3 aPos;           // Position
layout (location = 1) in vec3 aNormal;        // Normal
layout (location = 2) in vec2 aTexCoords;     // Texture coordinates
layout (location = 3) in vec3 aTangent;       // Tangent for normal mapping
layout (location = 4) in vec3 aBitangent;     // Bitangent for normal mapping
layout (location = 5) in vec4 aBoneIds;       // Animation bone IDs
layout (location = 6) in vec4 aWeights;       // Animation bone weights

// Output to fragment shader
out vec2 TexCoords;
out vec3 Normal;
out vec3 FragPos;
out vec3 ViewPos;
out mat3 TBN;  // Tangent, Bitangent, Normal matrix

// Uniform matrices
uniform mat4 model;
uniform mat4 view;
uniform mat4 projection;
uniform mat3 normalMatrix;
uniform vec3 viewPos;

// Animation uniforms
uniform bool useAnimation;
uniform mat4 boneMatrices[100];  // Maximum 100 bones for animation

void main()
{
    // Calculate final position
    vec3 position = aPos;
    vec3 normal = aNormal;
    
    // Apply bone animation if enabled
    if (useAnimation)
    {
        position = vec3(0.0);
        normal = vec3(0.0);
        
        for (int i = 0; i < 4; i++)
        {
            int boneId = int(aBoneIds[i]);
            float weight = aWeights[i];
            
            if (boneId >= 0)
            {
                position += (boneMatrices[boneId] * vec4(aPos, 1.0)).xyz * weight;
                normal += mat3(boneMatrices[boneId]) * aNormal * weight;
            }
        }
    }
    
    // Calculate final positions
    vec4 worldPos = model * vec4(position, 1.0);
    FragPos = worldPos.xyz;
    
    // Transform normal
    normal = normalize(normalMatrix * normal);
    Normal = normal;
    
    // Calculate TBN matrix for normal mapping
    vec3 T = normalize(vec3(model * vec4(aTangent, 0.0)));
    vec3 B = normalize(vec3(model * vec4(aBitangent, 0.0)));
    vec3 N = normalize(vec3(model * vec4(aNormal, 0.0)));
    TBN = mat3(T, B, N);
    
    // Output to fragment shader
    TexCoords = aTexCoords;
    ViewPos = viewPos;
    
    // Final position
    gl_Position = projection * view * worldPos;
}

#version 410 core

// Fragment shader for basic 3D rendering with lighting

// Input from vertex shader
in vec2 TexCoords;
in vec3 Normal;
in vec3 FragPos;
in vec3 ViewPos;
in mat3 TBN;

// Output color
out vec4 FragColor;

// Material properties
struct Material {
    sampler2D diffuse;      // Albedo map
    sampler2D normal;       // Normal map
    sampler2D metallic;     // Metallic map
    sampler2D roughness;    // Roughness map
    sampler2D ao;          // Ambient occlusion map
    vec3 baseColor;         // Base color when no texture
    float metallic;         // Metallic value 0.0-1.0
    float roughness;        // Roughness value 0.0-1.0
    float ambientOcclusion; // AO value
    float emissive;         // Emissive strength
    vec3 emissiveColor;     // Emissive color
    bool useDiffuse;        // Use diffuse texture
    bool useNormal;         // Use normal map
    bool useMetallic;       // Use metallic texture
    bool useRoughness;      // Use roughness texture
    bool useAO;            // Use AO texture
};

// Light properties
struct DirectionalLight {
    vec3 direction;
    vec3 color;
    float intensity;
    bool castShadows;
};

struct PointLight {
    vec3 position;
    vec3 color;
    float intensity;
    float range;
    float constant;
    float linear;
    float quadratic;
};

struct SpotLight {
    vec3 position;
    vec3 direction;
    vec3 color;
    float intensity;
    float cutoff;
    float outerCutoff;
    float range;
    float constant;
    float linear;
    float quadratic;
};

// Lighting
uniform Material material;
uniform DirectionalLight directionalLight;
uniform int numPointLights;
uniform PointLight pointLights[16];  // Maximum 16 point lights
uniform int numSpotLights;
uniform SpotLight spotLights[16];    // Maximum 16 spot lights
uniform vec3 ambientLight;
uniform vec3 fogColor;
uniform float fogDensity;
uniform bool enableFog;
uniform bool enableLighting;

// Shadow mapping
uniform bool enableShadows;
uniform sampler2D shadowMap;
uniform float shadowBias;
uniform vec2 shadowMapResolution;

// Function declarations
float calculateShadow(vec3 normal, vec3 lightDir, vec4 fragPosLightSpace);
float calculateAttenuation(float distance, float range, float constant, float linear, float quadratic);
vec3 calculateLighting(vec3 normal, vec3 viewDir, vec3 lightDir, vec3 lightColor, float intensity);
vec3 calculatePBR(vec3 albedo, float metallic, float roughness, float ao, vec3 normal, vec3 viewDir, vec3 lightDir, vec3 lightColor, float intensity);
vec3 calculateEmissive();

void main()
{
    // Early return if lighting is disabled
    if (!enableLighting)
    {
        // Simple color output
        vec3 color = material.useDiffuse ? texture(material.diffuse, TexCoords).rgb : material.baseColor;
        FragColor = vec4(color, 1.0);
        return;
    }
    
    // Extract material properties
    vec3 albedo = material.useDiffuse ? texture(material.diffuse, TexCoords).rgb : material.baseColor;
    
    float metallic = material.metallic;
    if (material.useMetallic)
    {
        metallic = texture(material.metallic, TexCoords).r;
    }
    
    float roughness = material.roughness;
    if (material.useRoughness)
    {
        roughness = texture(material.roughness, TexCoords).r;
    }
    
    float ao = material.ambientOcclusion;
    if (material.useAO)
    {
        ao = texture(material.ao, TexCoords).r;
    }
    
    // Normal calculation
    vec3 normal = normalize(Normal);
    if (material.useNormal)
    {
        normal = texture(material.normal, TexCoords).rgb;
        normal = normal * 2.0 - 1.0;  // Transform from [0,1] to [-1,1]
        normal = normalize(TBN * normal);
    }
    
    // View direction
    vec3 viewDir = normalize(ViewPos - FragPos);
    
    // Final color accumulator
    vec3 color = vec3(0.0);
    
    // Calculate directional light
    float shadow = 1.0;
    if (directionalLight.castShadows && enableShadows)
    {
        shadow = calculateShadow(normal, normalize(directionalLight.direction), vec4(0.0)); // TODO: implement shadow mapping properly
    }
    
    color += calculatePBR(albedo, metallic, roughness, ao, normal, viewDir, 
                         normalize(directionalLight.direction), directionalLight.color, 
                         directionalLight.intensity) * shadow;
    
    // Calculate point lights
    for (int i = 0; i < numPointLights; i++)
    {
        vec3 lightDir = normalize(pointLights[i].position - FragPos);
        float distance = length(pointLights[i].position - FragPos);
        
        if (distance <= pointLights[i].range)
        {
            float attenuation = calculateAttenuation(distance, pointLights[i].range,
                                                   pointLights[i].constant, pointLights[i].linear, pointLights[i].quadratic);
            color += calculatePBR(albedo, metallic, roughness, ao, normal, viewDir, lightDir,
                                pointLights[i].color, pointLights[i].intensity) * attenuation;
        }
    }
    
    // Calculate spot lights
    for (int i = 0; i < numSpotLights; i++)
    {
        vec3 lightDir = normalize(spotLights[i].position - FragPos);
        float distance = length(spotLights[i].position - FragPos);
        
        if (distance <= spotLights[i].range)
        {
            // Spot light cone
            float theta = dot(lightDir, normalize(-spotLights[i].direction));
            float epsilon = spotLights[i].cutoff - spotLights[i].outerCutoff;
            float intensity = clamp((theta - spotLights[i].outerCutoff) / epsilon, 0.0, 1.0);
            
            float attenuation = calculateAttenuation(distance, spotLights[i].range,
                                                   spotLights[i].constant, spotLights[i].linear, spotLights[i].quadratic);
            color += calculatePBR(albedo, metallic, roughness, ao, normal, viewDir, lightDir,
                                spotLights[i].color, spotLights[i].intensity) * intensity * attenuation;
        }
    }
    
    // Add ambient light
    color += ambientLight * albedo * ao;
    
    // Add emissive
    color += calculateEmissive();
    
    // Add fog
    if (enableFog)
    {
        float fogFactor = exp(-pow(fogDensity * length(ViewPos - FragPos), 2.0));
        color = mix(fogColor, color, fogFactor);
    }
    
    // Gamma correction
    color = pow(color, vec3(1.0/2.2));
    
    FragColor = vec4(color, 1.0);
}

// Calculate shadow
float calculateShadow(vec3 normal, vec3 lightDir, vec4 fragPosLightSpace)
{
    // TODO: Implement proper shadow mapping
    // This is a simplified version
    return 1.0;
}

// Calculate light attenuation
float calculateAttenuation(float distance, float range, float constant, float linear, float quadratic)
{
    return 1.0 / (constant + linear * distance + quadratic * distance * distance);
}

// Calculate basic lighting
vec3 calculateLighting(vec3 normal, vec3 viewDir, vec3 lightDir, vec3 lightColor, float intensity)
{
    // Diffuse
    float diff = max(dot(normal, lightDir), 0.0);
    vec3 diffuse = diff * lightColor * intensity;
    
    // Specular
    vec3 reflectDir = reflect(-lightDir, normal);
    float spec = pow(max(dot(viewDir, reflectDir), 0.0), 32.0);
    vec3 specular = spec * lightColor * intensity;
    
    return diffuse + specular;
}

// Calculate PBR (Physically Based Rendering)
vec3 calculatePBR(vec3 albedo, float metallic, float roughness, float ao, vec3 normal, vec3 viewDir, vec3 lightDir, vec3 lightColor, float intensity)
{
    // Fresnel equation
    vec3 F0 = mix(vec3(0.04), albedo, metallic);
    vec3 F = F0 + (1.0 - F0) * pow(1.0 - dot(normal, viewDir), 5.0);
    
    // Cook-Torrance BRDF
    vec3 kS = F;
    vec3 kD = vec3(1.0) - kS;
    kD *= 1.0 - metallic;
    
    // Distribution function (GGX)
    float a = roughness * roughness;
    float a2 = a * a;
    float NdotH = max(dot(normal, normalize(viewDir + lightDir)), 0.0);
    float D = a2 / (3.14159 * pow(NdotH * NdotH * (a2 - 1.0) + 1.0, 2.0));
    
    // Geometry function (Smith)
    float NdotV = max(dot(normal, viewDir), 0.0);
    float NdotL = max(dot(normal, lightDir), 0.0);
    float Gv = NdotV / (NdotV * (1.0 - a) + a);
    float Gl = NdotL / (NdotL * (1.0 - a) + a);
    float G = Gv * Gl;
    
    // Final contribution
    vec3 numerator = D * G * F;
    float denominator = 4.0 * NdotV * NdotL + 0.001;
    vec3 specular = numerator / denominator;
    
    vec3 kS_over_DF = specular / max(vec3(0.001), kS);
    vec3 kD_over_DF = kD / (1.0 + kS_over_DF);
    
    return (kD_over_DF * albedo / 3.14159 + kS_over_DF) * lightColor * intensity * NdotL * ao;
}

// Calculate emissive
vec3 calculateEmissive()
{
    if (material.emissive <= 0.0)
        return vec3(0.0);
    
    vec3 emissive = material.emissiveColor;
    if (material.useDiffuse)
    {
        emissive *= texture(material.diffuse, TexCoords).rgb;
    }
    
    return emissive * material.emissive;
}

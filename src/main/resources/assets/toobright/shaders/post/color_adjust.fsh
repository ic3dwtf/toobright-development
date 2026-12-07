#version 330

uniform sampler2D InSampler;
uniform sampler2D SettingsSampler;

in vec2 texCoord;

layout(std140) uniform SamplerInfo {
    vec2 OutSize;
    vec2 InSize;
};

out vec4 fragColor;

vec3 srgbToLinear(vec3 color) {
    vec3 low = color / 12.92;
    vec3 high = pow((color + 0.055) / 1.055, vec3(2.4));
    return mix(high, low, lessThanEqual(color, vec3(0.04045)));
}

vec3 linearToSrgb(vec3 color) {
    color = max(color, vec3(0.0));
    vec3 low = color * 12.92;
    vec3 high = 1.055 * pow(color, vec3(1.0 / 2.4)) - 0.055;
    return mix(high, low, lessThanEqual(color, vec3(0.0031308)));
}

float contrastLuminance(float luminance, float contrast) {
    luminance = clamp(luminance, 0.0, 1.0);
    if (luminance <= 0.0 || luminance >= 1.0 || contrast == 1.0) {
        return luminance;
    }

    float pivotOdds = 0.18 / 0.82;
    float luminanceOdds = luminance / (1.0 - luminance);
    float adjustedOdds = pivotOdds * pow(luminanceOdds / pivotOdds, contrast);
    return adjustedOdds / (1.0 + adjustedOdds);
}

void main() {
    vec4 source = texture(InSampler, texCoord);
    vec4 settings = texture(SettingsSampler, vec2(0.5, 0.5));

    float brightness = exp2(settings.r * 11.0 - 10.0);
    float contrast = settings.g * 1.5;
    float saturation = settings.b * 2.0;
    float sensitivity = settings.a;

    vec3 color = srgbToLinear(source.rgb);
    float luminance = dot(color, vec3(0.2126, 0.7152, 0.0722));
    color = mix(vec3(luminance), color, saturation);
    float adjustedLuminance = dot(color, vec3(0.2126, 0.7152, 0.0722));
    if (contrast != 1.0 && adjustedLuminance > 0.0001) {
        float contrastedLuminance = contrastLuminance(adjustedLuminance, contrast);
        color *= contrastedLuminance / adjustedLuminance;
    }

    adjustedLuminance = dot(color, vec3(0.2126, 0.7152, 0.0722));
    if (sensitivity > 0.0 && adjustedLuminance > 0.0001) {
        float lowerRange = mix(0.42, 0.01, sensitivity);
        float upperRange = mix(0.72, 0.28, sensitivity);
        float affected = sensitivity * smoothstep(lowerRange, upperRange, adjustedLuminance);
        float retainedRange = 1.0 - 0.92 * sensitivity;
        float compressedLuminance = 0.32 + (adjustedLuminance - 0.32) * retainedRange;
        float outputLuminance = mix(adjustedLuminance, compressedLuminance, affected);
        color *= outputLuminance / adjustedLuminance;
    }

    color *= brightness;
    fragColor = vec4(clamp(linearToSrgb(color), 0.0, 1.0), source.a);
}

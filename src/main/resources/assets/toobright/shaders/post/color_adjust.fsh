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

void main() {
    vec4 source = texture(InSampler, texCoord);
    vec4 settings = texture(SettingsSampler, vec2(0.5, 0.5));

    float brightness = settings.r * 2.0;
    float contrast = settings.g * 1.5;
    float saturation = settings.b * 2.0;
    float adaptive = settings.a;

    vec3 color = srgbToLinear(source.rgb) * brightness;
    float luminance = dot(color, vec3(0.2126, 0.7152, 0.0722));
    color = mix(vec3(luminance), color, saturation);
    color = (color - vec3(0.18)) * contrast + vec3(0.18);

    float adjustedLuminance = dot(color, vec3(0.2126, 0.7152, 0.0722));
    if (adaptive > 0.0) {
        float threshold = 0.42;
        float highlight = max(0.0, adjustedLuminance - threshold);
        float compressedLuminance = threshold + highlight / (1.0 + adaptive * 4.0 * highlight);
        float highlightWeight = smoothstep(threshold, 0.72, adjustedLuminance);
        float outputLuminance = mix(adjustedLuminance, compressedLuminance, highlightWeight);
        color *= outputLuminance / max(adjustedLuminance, 0.0001);
    }

    fragColor = vec4(clamp(linearToSrgb(color), 0.0, 1.0), source.a);
}

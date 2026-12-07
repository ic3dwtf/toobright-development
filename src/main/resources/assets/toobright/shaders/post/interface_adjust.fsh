#version 330

uniform sampler2D InSampler;
uniform sampler2D BackgroundSampler;
uniform sampler2D SettingsSampler;

in vec2 texCoord;

layout(std140) uniform SamplerInfo {
    vec2 OutSize;
    vec2 InSize;
    vec2 BackgroundSize;
    vec2 SettingsSize;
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
    vec3 finalColor = srgbToLinear(source.rgb);
    vec3 background = srgbToLinear(texture(BackgroundSampler, texCoord).rgb);
    float brightness = texture(SettingsSampler, vec2(0.5, 0.5)).r * 2.0;
    vec3 difference = abs(finalColor - background);
    float interfaceMask = smoothstep(0.015, 0.12,
            max(max(difference.r, difference.g), difference.b));
    vec3 adjusted = mix(finalColor, finalColor * brightness, interfaceMask);
    fragColor = vec4(clamp(linearToSrgb(adjusted), 0.0, 1.0), source.a);
}

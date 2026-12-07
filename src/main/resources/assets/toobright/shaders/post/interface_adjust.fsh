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

float proportionalResidual(vec3 background, vec3 finalColor) {
    float factor = clamp(dot(finalColor, background) / max(dot(background, background), 0.0001), 0.0, 1.0);
    vec3 residual = abs(finalColor - background * factor);
    return max(max(residual.r, residual.g), residual.b);
}

void main() {
    vec4 source = texture(InSampler, texCoord);
    vec3 backgroundSrgb = texture(BackgroundSampler, texCoord).rgb;
    vec3 finalColor = srgbToLinear(source.rgb);
    vec3 background = srgbToLinear(backgroundSrgb);
    vec2 settings = texture(SettingsSampler, vec2(0.5, 0.5)).rg;
    float brightness = exp2(settings.r * 11.0 - 10.0);
    float fullScreen = settings.g;
    vec3 difference = abs(finalColor - background);
    float changed = smoothstep(0.015, 0.12, max(max(difference.r, difference.g), difference.b));

    // Menu backdrops may be blended in either display-encoded or linear color.
    // Treat proportional darkening in either space as a backdrop overlay, not UI.
    float residual = min(proportionalResidual(background, finalColor),
            proportionalResidual(backgroundSrgb, source.rgb));
    float interfaceMask = fullScreen > 0.5 ? 1.0 : changed * smoothstep(0.006, 0.022, residual);

    vec3 adjusted = mix(finalColor, finalColor * brightness, interfaceMask);
    fragColor = vec4(clamp(linearToSrgb(adjusted), 0.0, 1.0), source.a);
}

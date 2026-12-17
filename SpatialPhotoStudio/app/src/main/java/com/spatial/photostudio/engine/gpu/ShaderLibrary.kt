package com.spatial.photostudio.engine.gpu

/**
 * GLSL ES 3.0 shader suite for GPU-accelerated 2D/3D photo editing.
 * All image math runs strictly on the GPU for 120fps responsiveness and zero CPU bottleneck.
 */
object ShaderLibrary {

    const val IMAGE_VERTEX_SHADER = """#version 300 es
precision highp float;

layout(location = 0) in vec3 aPosition;
layout(location = 1) in vec2 aTexCoord;

uniform mat4 uMvpMatrix;
uniform float uRotationRad;
uniform vec2 uFlip;
uniform float uCropZoom;
uniform float uAspect;

out vec2 vTexCoord;
out vec2 vRawUv;

void main() {
    gl_Position = uMvpMatrix * vec4(aPosition, 1.0);
    vRawUv = aTexCoord;

    vec2 centered = aTexCoord - 0.5;
    centered *= uFlip;
    centered /= max(uCropZoom, 1.0);

    // Aspect-preserving rotation inside UV space
    centered.x *= uAspect;
    float c = cos(uRotationRad);
    float s = sin(uRotationRad);
    centered = vec2(
        centered.x * c - centered.y * s,
        centered.x * s + centered.y * c
    );
    centered.x /= max(uAspect, 0.001);

    vTexCoord = centered + 0.5;
}
"""

    const val IMAGE_FRAGMENT_SHADER = """#version 300 es
precision highp float;

in vec2 vTexCoord;
in vec2 vRawUv;

uniform sampler2D uTexture;
uniform vec2 uTexelSize;

// Mode: 0 = full edited, 1 = before/after split
uniform int uSplitMode;
uniform float uSplitPos;

// Tone
uniform float uExposure;
uniform float uBrightness;
uniform float uContrast;
uniform float uHighlights;
uniform float uShadows;
uniform float uWhites;
uniform float uBlacks;
uniform float uGamma;

// Color
uniform float uTemperature;
uniform float uTint;
uniform float uSaturation;
uniform float uVibrance;
uniform float uHueShiftRad;
uniform vec3 uSplitShadowColor;
uniform float uSplitShadowAmt;
uniform vec3 uSplitHighlightColor;
uniform float uSplitHighlightAmt;
uniform float uMonochromeMix;

// Detail & Optics
uniform float uSharpen;
uniform float uClarity;
uniform float uDehaze;
uniform float uGrain;
uniform float uVignette;
uniform float uChromaticAberration;

// 3D Relighting
uniform int uLightEnabled;
uniform vec3 uLightDir;
uniform float uLightIntensity;
uniform float uLightSpecularity;
uniform float uReliefDepth;

out vec4 fragColor;

const vec3 LUMA_WEIGHTS = vec3(0.2126, 0.7152, 0.0722);

float luminance(vec3 c) {
    return dot(c, LUMA_WEIGHTS);
}

vec3 rgb2hsv(vec3 c) {
    vec4 K = vec4(0.0, -1.0 / 3.0, 2.0 / 3.0, -1.0);
    vec4 p = mix(vec4(c.bg, K.wz), vec4(c.gb, K.xy), step(c.b, c.g));
    vec4 q = mix(vec4(p.xyw, c.r), vec4(c.r, p.yzx), step(p.x, c.r));
    float d = q.x - min(q.w, q.y);
    float e = 1.0e-10;
    return vec3(abs(q.z + (q.w - q.y) / (6.0 * d + e)), d / (q.x + e), q.x);
}

vec3 hsv2rgb(vec3 c) {
    vec4 K = vec4(1.0, 2.0 / 3.0, 1.0 / 3.0, 3.0);
    vec3 p = abs(fract(c.xxx + K.xyz) * 6.0 - K.www);
    return c.z * mix(K.xxx, clamp(p - K.xxx, 0.0, 1.0), c.y);
}

float hash12(vec2 p) {
    vec3 p3 = fract(vec3(p.xyx) * 0.1031);
    p3 += dot(p3, p3.yzx + 33.33);
    return fract((p3.x + p3.y) * p3.z);
}

vec3 sampleChromatic(vec2 uv) {
    if (uChromaticAberration <= 0.001) {
        return texture(uTexture, uv).rgb;
    }
    vec2 dir = uv - 0.5;
    vec2 offset = dir * uChromaticAberration * 0.012;
    float r = texture(uTexture, uv + offset).r;
    float g = texture(uTexture, uv).g;
    float b = texture(uTexture, uv - offset).b;
    return vec3(r, g, b);
}

vec3 computeNormal(vec2 uv, float depth) {
    vec2 t = uTexelSize * 1.5;
    float l = luminance(texture(uTexture, uv - vec2(t.x, 0.0)).rgb);
    float r = luminance(texture(uTexture, uv + vec2(t.x, 0.0)).rgb);
    float d = luminance(texture(uTexture, uv - vec2(0.0, t.y)).rgb);
    float u = luminance(texture(uTexture, uv + vec2(0.0, t.y)).rgb);
    vec3 n = vec3((l - r) * depth * 4.5, (d - u) * depth * 4.5, 1.0);
    return normalize(n);
}

void main() {
    if (vTexCoord.x < 0.0 || vTexCoord.x > 1.0 || vTexCoord.y < 0.0 || vTexCoord.y > 1.0) {
        fragColor = vec4(0.08, 0.085, 0.095, 1.0);
        return;
    }

    vec4 originalSample = texture(uTexture, vTexCoord);
    vec3 original = originalSample.rgb;

    if (uSplitMode == 1 && vRawUv.x < uSplitPos) {
        float divider = abs(vRawUv.x - uSplitPos);
        if (divider < 0.0028) {
            fragColor = vec4(0.85, 0.87, 0.90, 1.0);
        } else {
            fragColor = vec4(original, originalSample.a);
        }
        return;
    }

    vec3 color = sampleChromatic(vTexCoord);

    // Sharpen & clarity local neighborhood sampling
    if (uSharpen > 0.001 || abs(uClarity) > 0.001) {
        vec2 t = uTexelSize;
        vec3 n = texture(uTexture, vTexCoord + vec2(0.0, t.y)).rgb;
        vec3 s = texture(uTexture, vTexCoord - vec2(0.0, t.y)).rgb;
        vec3 e = texture(uTexture, vTexCoord + vec2(t.x, 0.0)).rgb;
        vec3 w = texture(uTexture, vTexCoord - vec2(t.x, 0.0)).rgb;
        vec3 blur = (n + s + e + w) * 0.25;
        vec3 highPass = color - blur;
        color += highPass * (uSharpen * 0.85);

        float l = luminance(color);
        float midMask = 1.0 - abs(l * 2.0 - 1.0);
        color += highPass * (uClarity * 0.95 * midMask);
    }

    // Exposure & brightness
    color *= exp2(uExposure);
    color += uBrightness * 0.35;

    // Dehaze (subtle dark-channel contrast boost)
    if (uDehaze > 0.001) {
        color = (color - 0.12 * uDehaze) / max(1.0 - 0.18 * uDehaze, 0.2);
    }

    // Shadows / Highlights / Whites / Blacks
    float luma = luminance(clamp(color, 0.0, 1.0));
    float shadowMask = pow(1.0 - luma, 2.2);
    float highlightMask = pow(luma, 2.2);
    color += shadowMask * uShadows * 0.42;
    color += highlightMask * uHighlights * 0.42;
    color += smoothstep(0.65, 1.0, luma) * uWhites * 0.28;
    color -= smoothstep(0.35, 0.0, luma) * (-uBlacks) * 0.28;

    // Contrast & Gamma
    color = (color - 0.5) * uContrast + 0.5;
    color = pow(clamp(color, 0.0, 1.0), vec3(1.0 / max(uGamma, 0.2)));

    // Temperature & Tint
    color.r += uTemperature * 0.14;
    color.b -= uTemperature * 0.14;
    color.g -= uTint * 0.10;
    color.r += uTint * 0.05;
    color.b += uTint * 0.05;

    // Hue shift
    if (abs(uHueShiftRad) > 0.001) {
        vec3 hsv = rgb2hsv(clamp(color, 0.0, 1.0));
        hsv.x = fract(hsv.x + (uHueShiftRad / 6.2831853));
        color = hsv2rgb(hsv);
    }

    // Saturation & Vibrance
    float gray = luminance(color);
    float maxCh = max(color.r, max(color.g, color.b));
    float minCh = min(color.r, min(color.g, color.b));
    float curSat = maxCh - minCh;
    float vibFactor = 1.0 + uVibrance * (1.0 - curSat) * 1.15;
    color = mix(vec3(gray), color, max(0.0, uSaturation * vibFactor));

    // Split Toning
    float toneLuma = luminance(clamp(color, 0.0, 1.0));
    color = mix(color, color + (uSplitShadowColor - 0.5) * 0.5, (1.0 - toneLuma) * uSplitShadowAmt);
    color = mix(color, color + (uSplitHighlightColor - 0.5) * 0.5, toneLuma * uSplitHighlightAmt);

    // Monochrome mix
    if (uMonochromeMix > 0.001) {
        float bw = luminance(clamp(color, 0.0, 1.0));
        color = mix(color, vec3(bw), uMonochromeMix);
    }

    // 3D Spatial Relighting (GPU luminance-derived normal map + Blinn-Phong)
    if (uLightEnabled == 1 && uLightIntensity > 0.001) {
        vec3 normal = computeNormal(vTexCoord, uReliefDepth);
        vec3 lightDir = normalize(uLightDir);
        vec3 viewDir = vec3(0.0, 0.0, 1.0);
        vec3 halfVec = normalize(lightDir + viewDir);

        float diff = max(dot(normal, lightDir), 0.0);
        float spec = pow(max(dot(normal, halfVec), 0.0), 28.0) * uLightSpecularity;

        float shade = mix(1.0, 0.45 + 0.85 * diff, clamp(uLightIntensity, 0.0, 1.2));
        color = color * shade + vec3(spec * uLightIntensity * 0.55);
    }

    // Vignette
    if (uVignette > 0.001) {
        float dist = distance(vRawUv, vec2(0.5));
        float vig = smoothstep(0.32, 0.88, dist);
        color *= (1.0 - vig * uVignette * 0.78);
    }

    // Film grain
    if (uGrain > 0.001) {
        float noise = hash12(vTexCoord * 1024.0) - 0.5;
        color += noise * uGrain * 0.14;
    }

    if (uSplitMode == 1 && abs(vRawUv.x - uSplitPos) < 0.0028) {
        fragColor = vec4(0.85, 0.87, 0.90, 1.0);
        return;
    }

    fragColor = vec4(clamp(color, 0.0, 1.0), originalSample.a);
}
"""

    const val LINE_VERTEX_SHADER = """#version 300 es
precision highp float;

layout(location = 0) in vec3 aPosition;
uniform mat4 uMvpMatrix;

void main() {
    gl_Position = uMvpMatrix * vec4(aPosition, 1.0);
}
"""

    const val LINE_FRAGMENT_SHADER = """#version 300 es
precision highp float;

uniform vec4 uColor;
out vec4 fragColor;

void main() {
    fragColor = uColor;
}
"""
}

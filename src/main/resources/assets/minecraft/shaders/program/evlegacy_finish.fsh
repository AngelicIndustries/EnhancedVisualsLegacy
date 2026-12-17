#version 120
uniform sampler2D DiffuseSampler;
uniform vec2 OutSize;
uniform float Saturation;
uniform float Slip;
// An electric jolt: 1 at the hit, fading to 0. Its frame changes every tick, so arcs and outlines strobe.
uniform float Shock;
uniform float ShockFrame;
uniform vec3 ShockColor;
varying vec2 texCoord;

float hash(vec2 p) {
    return fract(sin(dot(p, vec2(127.1, 311.7))) * 43758.5453);
}

float luma(vec2 uv) {
    return dot(texture2D(DiffuseSampler, uv).rgb, vec3(0.299, 0.587, 0.114));
}

// How far p is from a jagged arc between a and b, all in screen units with the aspect ratio applied
float arc(vec2 p, vec2 a, vec2 b, float seed) {
    vec2 d = b - a;
    float len = length(d);
    vec2 dir = d / len, normal = vec2(-dir.y, dir.x), q = p - a;
    float t = clamp(dot(q, dir) / len, 0.0, 1.0);
    float offset = 0.0, amp = 0.12 * len;
    for (int o = 0; o < 3; o++) {
        float segments = 3.0 * pow(2.5, float(o)), x = t * segments, i = floor(x);
        offset += (mix(hash(vec2(i, seed + float(o))), hash(vec2(i + 1.0, seed + float(o))), fract(x)) - 0.5) * amp;
        amp *= 0.45;
    }
    // Pinned at the edge, free at the tip, which thins out
    offset *= min(1.0, t * 6.0);
    return length(q - dir * t * len - normal * offset) + max(0.0, t - 0.8) * 0.015;
}

void main() {
    vec2 uv = texCoord;
    float shock = Shock;
    if (shock > 0.0) {
        // The picture jolts a few pixels, hardest at first
        uv += (vec2(hash(vec2(ShockFrame, 1.3)), hash(vec2(ShockFrame, 4.7))) - 0.5) * 0.012 * shock * shock;
    }
    // Red and blue tear apart, by up to 1.6% of the screen, in a new direction every tick
    float angle = hash(vec2(ShockFrame, 11.9)) * 6.2832;
    vec2 shift = vec2(Slip, 0.0) + vec2(cos(angle), sin(angle) * OutSize.x / OutSize.y)
        * (0.008 + 0.008 * hash(vec2(ShockFrame, 12.7))) * shock;
    vec3 color = vec3(texture2D(DiffuseSampler, uv + shift).r, texture2D(DiffuseSampler, uv).g,
        texture2D(DiffuseSampler, uv - shift).b);
    float grey = dot(color, vec3(0.299, 0.587, 0.114));
    color = mix(vec3(grey), color, Saturation);
    if (shock > 0.0) {
        float on = step(0.35, hash(vec2(ShockFrame, 9.1)));
        // Outlines of the world light up
        vec2 texel = 1.0 / OutSize;
        float gx = luma(uv + vec2(texel.x, 0.0)) - luma(uv - vec2(texel.x, 0.0));
        float gy = luma(uv + vec2(0.0, texel.y)) - luma(uv - vec2(0.0, texel.y));
        float outline = smoothstep(0.04, 0.25, length(vec2(gx, gy))) * on * shock;
        // Cold cast
        color = mix(color, color * vec3(0.75, 0.95, 1.25), 0.5 * shock);
        color += ShockColor * outline * 0.9;
        // Arcs crackle in from the edges
        float aspect = OutSize.x / OutSize.y;
        vec2 p = vec2(texCoord.x * aspect, texCoord.y);
        float glow = 0.0, core = 0.0;
        for (int i = 0; i < 4; i++) {
            float s = ShockFrame * 7.0 + float(i) * 13.0;
            if (hash(vec2(s, 2.2)) > 0.75 * shock + 0.1) continue;
            float side = floor(hash(vec2(s, 3.3)) * 4.0), along = hash(vec2(s, 5.5));
            vec2 a = side < 1.0 ? vec2(along * aspect, 0.0) : side < 2.0 ? vec2(along * aspect, 1.0)
                : side < 3.0 ? vec2(0.0, along) : vec2(aspect, along);
            vec2 inward = normalize(vec2(aspect * 0.5, 0.5) - a + (vec2(hash(vec2(s, 6.1)), hash(vec2(s, 7.2))) - 0.5) * 0.8);
            vec2 b = a + inward * (0.15 + 0.3 * hash(vec2(s, 8.3)));
            float dist = arc(p, a, b, s);
            core = max(core, 1.0 - smoothstep(0.0005, 0.0025, dist));
            glow = max(glow, exp(-dist * 90.0));
        }
        color += (ShockColor * glow * 0.8 + vec3(core)) * shock;
    }
    gl_FragColor = vec4(clamp(color, 0.0, 1.0), 1.0);
}

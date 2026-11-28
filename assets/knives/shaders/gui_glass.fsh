#version 330

uniform vec2 u_size;
uniform vec2 u_box;
uniform float u_radius;
uniform float u_fade;
uniform float u_unit;
uniform float u_shadow;
uniform vec4 u_tint;

in vec2 in_uv;

out vec4 out_color;

float sdBox(vec2 p, vec2 b, float r) {
    vec2 q = abs(p) - b + r;
    return length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - r;
}

void main() {
    vec2 p = (in_uv - 0.5) * u_size;
    vec2 hs = u_box * 0.5;
    float d = sdBox(p, hs, u_radius);
    if (d > 0.0) {
        float ds = max(sdBox(p - vec2(0.0, 6.0 * u_unit * u_shadow), hs, u_radius), 0.0);
        float shadow = exp(-ds / (9.0 * u_unit * max(u_shadow, 0.05))) * 0.5 * u_shadow * smoothstep(0.0, 1.5, d);
        out_color = vec4(0.0, 0.0, 0.0, shadow * u_fade);
        return;
    }
    vec2 g = vec2(sdBox(p + vec2(1.0, 0.0), hs, u_radius) - sdBox(p - vec2(1.0, 0.0), hs, u_radius),
                  sdBox(p + vec2(0.0, 1.0), hs, u_radius) - sdBox(p - vec2(0.0, 1.0), hs, u_radius));
    vec2 n = length(g) > 0.00001 ? normalize(g) : vec2(0.0, -1.0);
    float light = dot(n, normalize(vec2(-0.55, -0.83))) * 0.5 + 0.5;
    float rim = 1.0 - smoothstep(0.0, 1.5 * u_unit, -d);
    float bevel = 12.0 * u_unit;
    float edge = 1.0 - clamp(-d / bevel, 0.0, 1.0);
    float top = clamp(1.0 - (p.y + hs.y) / (46.0 * u_unit), 0.0, 1.0);
    float a = rim * (0.06 + 0.34 * light * light) + pow(edge, 2.6) * (0.03 + 0.05 * light) + top * top * 0.03;
    float rimTint = clamp(rim * 1.4, 0.0, 1.0) * u_tint.a;
    out_color = vec4(mix(vec3(1.0), u_tint.rgb, rimTint), clamp(a + rim * u_tint.a * 0.25, 0.0, 1.0) * u_fade);
}

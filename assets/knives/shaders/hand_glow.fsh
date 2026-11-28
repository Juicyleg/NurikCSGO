#version 330

uniform int u_pass;
uniform float u_radius;
uniform float u_trail0;
uniform float u_trail1;
uniform float u_glow;
uniform float u_trailglow;
uniform float u_outline;
uniform vec3 u_tint;

in vec2 in_uv;
in vec4 in_color;
in vec4 in_pos;

out vec4 out_color;

void main() {
    float px = max(abs(dFdy(in_pos.y)), 1e-5);
    float gu = max(length(vec2(dFdx(in_uv.x), dFdy(in_uv.x))), 1e-7);
    float tagged = floor(in_color.b * 255.0 + 0.5);
    float kind = floor(tagged / 64.0);
    float high = tagged - kind * 64.0;
    float len = in_pos.z * 8192.0;
    float along = max(-in_uv.x, 0.0) + max(in_uv.x - len, 0.0);
    float age = 0.0;
    if (u_pass >= 2) {
        float alpha;
        if (u_pass == 2) {
            age = in_color.a;
            gl_FragDepth = 0.3 + (floor(in_color.r * 255.0 + 0.5) + high * 256.0) * 1e-6;
            alpha = 1.0;
        } else {
            age = in_color.r;
            alpha = 1.0 - in_uv.y;
            if (alpha <= 0.0) {
                discard;
            }
            gl_FragDepth = 0.5 + (floor(in_color.a * 255.0 + 0.5) + high * 256.0) * 1e-6;
        }
        float life = clamp(1.0 - age, 0.0, 1.0);
        out_color = vec4(u_tint, clamp(u_trailglow * life * alpha, 0.0, 1.0));
        return;
    }
    float s;
    if (kind > 2.5) {
        age = in_color.a;
        s = u_trail0 + age * u_trail1;
    } else if (kind > 1.5) {
        float core = max(length(vec2(along, in_uv.y)) - 1.0, 0.0);
        age = mix(in_color.r, in_color.g, clamp(in_uv.x / max(len, 1e-4), 0.0, 1.0));
        s = core * (px / gu) + u_trail0 + age * u_trail1;
    } else {
        s = length(vec2(along, max(in_uv.y, 0.0))) * u_radius;
        if (kind > 0.5) {
            age = mix(in_color.r, in_color.g, clamp(in_uv.x / max(len, 1e-4), 0.0, 1.0));
            s += u_trail0 + age * u_trail1;
        }
    }
    if (s >= u_radius) {
        discard;
    }
    float id = floor((kind > 2.5 ? in_color.r : in_color.a) * 255.0 + 0.5) + high * 256.0;
    float depth = 0.01 + 0.19 * (s / u_radius) + id * 3e-7;
    if (u_pass == 0) {
        gl_FragDepth = depth;
        out_color = vec4(0.0);
        return;
    }
    gl_FragDepth = depth - 6e-8;
    float x = s / u_radius;
    float falloff = (1.0 - x) * (1.0 - x);
    float fade = 1.0 - age;
    float strength = kind > 0.5 ? u_trailglow * fade : u_glow;
    float glow = falloff * falloff * 0.35 + falloff * 0.65;
    float line = kind > 0.5 ? 0.0 : u_outline * (1.0 - smoothstep(1.0, 2.0, s / px));
    vec3 col = mix(u_tint, mix(u_tint, vec3(1.0), 0.45), line);
    out_color = vec4(col, clamp(glow * strength + line, 0.0, 1.0));
}

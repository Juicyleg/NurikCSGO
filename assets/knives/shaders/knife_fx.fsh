#version 330

uniform sampler2D u_tex;
uniform vec2 u_tan;
uniform float u_depth;
uniform float u_fade;
uniform vec4 u_clip;
uniform vec4 u_rect;
uniform vec2 u_screen;
uniform float u_time;
uniform int u_mode;
uniform int u_finish;
uniform int u_material;
uniform int u_look;
uniform vec4 u_tint;
uniform float u_light;
uniform vec2 u_texsize;

in vec2 in_uv;
in vec4 in_color;
in vec4 in_pos;

out vec4 out_color;

float hash(vec2 p) {
    p = fract(p * vec2(123.34, 456.21));
    p += dot(p, p + 45.32);
    return fract(p.x * p.y);
}

float noise(vec2 p) {
    vec2 i = floor(p);
    vec2 f = fract(p);
    vec2 u = f * f * (3.0 - 2.0 * f);
    return mix(mix(hash(i), hash(i + vec2(1, 0)), u.x), mix(hash(i + vec2(0, 1)), hash(i + vec2(1, 1)), u.x), u.y);
}

float fbm(vec2 p) {
    float v = 0.0;
    float a = 0.5;
    mat2 turn = mat2(0.8, -0.6, 0.6, 0.8);
    for (int i = 0; i < 5; i++) {
        v += a * noise(p);
        p = turn * p * 2.03 + 11.7;
        a *= 0.5;
    }
    return v;
}

vec3 hsv(float h, float s, float v) {
    vec3 k = clamp(abs(mod(h * 6.0 + vec3(0.0, 4.0, 2.0), 6.0) - 3.0) - 1.0, 0.0, 1.0);
    return v * mix(vec3(1.0), k, s);
}

vec3 partner(vec3 c) {
    return clamp(vec3(c.b * 0.9 + 0.1, c.r * 0.5 + 0.2, c.g * 0.6 + 0.5), 0.0, 1.0);
}

float luma(vec3 c) {
    return dot(c, vec3(0.299, 0.587, 0.114));
}

vec3 stars(vec2 uv, float scale, float t, vec3 hue) {
    vec2 p = uv * scale;
    vec2 cell = floor(p);
    vec2 f = fract(p) - 0.5;
    float h = hash(cell);
    if (h < 0.86) {
        return vec3(0.0);
    }
    vec2 offset = vec2(hash(cell + 3.1), hash(cell + 7.7)) - 0.5;
    float d = length(f - offset * 0.6);
    float size = 0.02 + 0.05 * fract(h * 17.0);
    float twinkle = 0.55 + 0.45 * sin(t * (2.0 + 4.0 * fract(h * 31.0)) + h * 50.0);
    float core = smoothstep(size, 0.0, d);
    float halo = smoothstep(size * 5.0, 0.0, d) * 0.25;
    return mix(vec3(1.0), hue, fract(h * 13.0) * 0.7) * (core + halo) * twinkle;
}

vec2 fragPx() {
    return u_rect.w > 0.5 ? (gl_FragCoord.xy - u_rect.xy) * u_rect.z + u_screen * 0.5 : gl_FragCoord.xy;
}

vec3 studio(vec3 r) {
    float up = r.y;
    vec3 col = mix(vec3(0.03, 0.032, 0.036), vec3(0.32, 0.35, 0.4), smoothstep(-0.45, 0.35, up));
    col += vec3(1.5) * smoothstep(0.62, 0.92, up);
    col += vec3(1.3, 1.2, 1.1) * smoothstep(0.07, 0.0, abs(r.x - 0.55)) * smoothstep(-0.3, 0.2, up);
    col += vec3(0.8, 0.9, 1.15) * smoothstep(0.05, 0.0, abs(r.x + 0.62)) * smoothstep(-0.1, 0.4, up);
    col += vec3(1.0, 0.82, 0.58) * exp(-abs(up + 0.05) * 12.0) * 0.4;
    return col;
}

vec3 studioTint(vec3 r, vec3 hue) {
    float up = r.y;
    vec3 sky = mix(vec3(0.55, 0.62, 0.75), vec3(1.0), smoothstep(0.2, 0.9, up));
    vec3 floorCol = mix(vec3(0.1, 0.09, 0.1), hue * 0.35, 0.5);
    vec3 env = mix(floorCol, sky, smoothstep(-0.15, 0.15, up));
    env += vec3(1.0, 0.85, 0.6) * exp(-abs(up) * 18.0) * 0.8;
    env += vec3(1.4) * smoothstep(0.035, 0.0, abs(r.x - 0.45)) * step(0.0, up);
    env += vec3(0.9) * smoothstep(0.025, 0.0, abs(r.x + 0.55)) * step(0.1, up);
    return env * mix(vec3(1.0), hue, 0.85);
}

vec2 cells(vec2 p, out float id) {
    vec2 i = floor(p);
    vec2 f = fract(p);
    float d1 = 8.0;
    float d2 = 8.0;
    id = 0.0;
    for (int y = -1; y <= 1; y++) {
        for (int x = -1; x <= 1; x++) {
            vec2 o = vec2(x, y);
            vec2 c = i + o;
            vec2 j = vec2(hash(c), hash(c + 19.1));
            float d = length(o + j - f);
            if (d < d1) {
                d2 = d1;
                d1 = d;
                id = hash(c + 3.7);
            } else if (d < d2) {
                d2 = d;
            }
        }
    }
    return vec2(d1, d2);
}

vec3 bend(vec3 r, vec3 vp) {
    vec2 s = vp.xy / max(-vp.z, 0.05);
    return normalize(r + vec3(s.x * 0.7, s.y * 1.1 + 0.1, 0.0));
}

vec2 facets2(vec2 p, out float id, out float edge) {
    vec2 i = floor(p);
    vec2 f = fract(p);
    float d1 = 8.0;
    float d2 = 8.0;
    vec2 best = vec2(0.0);
    for (int y = -1; y <= 1; y++) {
        for (int x = -1; x <= 1; x++) {
            vec2 o = vec2(x, y);
            vec2 c = i + o;
            vec2 j = vec2(hash(c), hash(c + 19.1));
            float d = length(o + j - f);
            if (d < d1) {
                d2 = d1;
                d1 = d;
                best = c;
            } else if (d < d2) {
                d2 = d;
            }
        }
    }
    id = hash(best + 3.7);
    edge = smoothstep(0.07, 0.0, d2 - d1);
    return vec2(hash(best + 11.3), hash(best + 29.9)) - 0.5;
}

float fbm4(vec2 p) {
    float v = 0.0;
    float a = 0.5;
    for (int i = 0; i < 4; i++) {
        v += a * noise(p);
        p = p * 2.07 + vec2(7.1, 3.3);
        a *= 0.5;
    }
    return v;
}

vec3 polished(vec4 tex, vec3 N, vec3 V, vec3 vp, vec2 lp) {
    vec3 light = vec3(u_light);
    float lit = mix(0.22, 1.0, u_light);

    float hi = max(tex.r, max(tex.g, tex.b));
    float lo = min(tex.r, min(tex.g, tex.b));
    float sat = hi > 0.001 ? (hi - lo) / hi : 0.0;
    float lum = dot(tex.rgb, vec3(0.299, 0.587, 0.114));
    float coloured = smoothstep(0.2, 0.42, sat) * smoothstep(0.05, 0.16, hi);
    float steelMask = (1.0 - coloured) * smoothstep(0.08, 0.17, lum);
    float darkMask = max(1.0 - coloured - steelMask, 0.0);
    bool gemFinish = u_finish == 2 || u_finish == 3;
    float gemMask = gemFinish ? coloured : 0.0;
    if (u_finish == 3) {
        gemMask = max(gemMask, darkMask);
        darkMask = 0.0;
    }
    float chromeMask = u_finish == 4 ? coloured : 0.0;
    float paintMask = u_finish == 1 ? coloured : 0.0;
    bool needMat = u_material > 0 && (u_finish == 3 || darkMask < 0.999);

    vec3 L0 = vec3(0.3328, 0.8082, 0.4279);
    vec3 L1 = vec3(-0.7348, 0.3674, 0.5774);
    float diffuse = 0.45 + 0.55 * max(dot(N, L0), 0.0);
    vec3 Rn = reflect(-V, N);
    vec3 col = vec3(0.0);

    if (darkMask > 0.001) {
        float sheen = pow(max(dot(Rn, L0), 0.0), 18.0) * 0.18;
        col += (tex.rgb * diffuse * light + vec3(sheen) * lit) * darkMask;
    }
    if (paintMask > 0.001) {
        col += (tex.rgb * diffuse * light + studio(Rn) * 0.12 * lit + vec3(pow(max(dot(Rn, L0), 0.0), 60.0)) * 0.5 * lit) * paintMask;
    }

    vec3 Rs = vec3(0.0);
    vec3 env = vec3(0.0);
    float fresS = 0.0;
    if (steelMask > 0.001 || chromeMask > 0.001 || needMat) {
        float brush = noise(lp * vec2(0.6, 9.0)) - 0.5;
        Rs = bend(reflect(-V, normalize(N + vec3(brush * 0.04, 0.0, brush * 0.04))), vp);
        fresS = pow(1.0 - max(dot(N, V), 0.0), 5.0);
        env = studio(Rs);
        if (steelMask > 0.001) {
            vec3 steelTone = pow(mix(vec3(lum), tex.rgb, 0.5), vec3(0.75)) * 1.2;
            vec3 film = 0.5 + 0.5 * cos(6.2832 * (fresS * 1.4 + brush * 0.3 + vec3(0.0, 0.33, 0.67)));
            vec3 envS = pow(env, vec3(1.35)) * 1.15;
            col += (envS * mix(steelTone, film, 0.18 * fresS + 0.04) * lit
                    + vec3(1.0) * pow(max(dot(Rs, L0), 0.0), 320.0) * 1.4 * lit
                    + vec3(0.9, 0.95, 1.0) * pow(max(dot(Rs, L1), 0.0), 90.0) * 0.5 * lit
                    + tex.rgb * 0.1 * light) * steelMask;
        }
        if (chromeMask > 0.001) {
            col += (env * pow(tex.rgb / max(hi, 0.001), vec3(1.2)) * hi * 1.35 * lit
                    + mix(tex.rgb, vec3(1.0), 0.6) * pow(max(dot(Rs, L0), 0.0), 90.0) * 1.1 * lit + tex.rgb * 0.1 * light) * chromeMask;
        }
    }

    float id = 0.0;
    float edge = 0.0;
    float fres = 0.0;
    float bands = 0.0;
    float spark = 0.0;
    vec3 Rf = vec3(0.0);
    bool needGem = gemMask > 0.001 || (needMat && u_material == 5);
    if (needGem) {
        vec2 tilt = facets2(lp * 2.2, id, edge);
        vec3 Nf = normalize(N + vec3(tilt, -tilt.x) * 0.6);
        Rf = bend(reflect(-V, Nf), vp);
        fres = 0.06 + 0.94 * pow(1.0 - max(dot(Nf, V), 0.0), 4.0);
        float swirl = fbm4(lp * 0.35 + noise(lp * 0.2) * 3.0);
        bands = 0.5 + 0.5 * sin(swirl * 14.0 + lp.y * 0.25);
        spark = pow(max(dot(Rf, L0), 0.0), 260.0) * 3.5 + pow(max(dot(Rf, L1), 0.0), 180.0) * 1.8;
        spark *= 0.35 + 0.65 * step(0.4, id);
    }
    vec3 genv = vec3(0.0);
    if (needGem) {
        float spread = 0.03;
        genv = vec3(studio(normalize(Rf + vec3(spread, 0.0, 0.0))).r, studio(Rf).g, studio(normalize(Rf - vec3(spread, 0.0, 0.0))).b);
    }
    if (gemMask > 0.001) {
        vec3 hue = u_finish == 3 ? vec3(0.42, 0.36, 0.55) : (hi > 0.001 ? tex.rgb / hi : vec3(1.0));
        hue = pow(hue, vec3(2.2));
        float depth = u_finish == 3 ? 0.05 : hi;
        vec3 body = hue * depth * (0.12 + 0.88 * bands * bands) * (0.65 + 0.5 * id) * (0.35 + 0.65 * diffuse) * light;
        vec3 coat = genv * mix(hue, vec3(1.0), 0.35) * fres * 1.25;
        col += (body + hue * depth * 0.08 * light + (coat + vec3(spark) + mix(hue, vec3(1.0), 0.5) * edge * 0.08) * lit) * gemMask;
    }

    if (needMat) {
        float blade = u_finish == 3 ? 1.0 : 1.0 - darkMask;
        float detail = 0.7 + 0.6 * lum;
        vec3 mat;
        if (u_material == 5) {
            vec3 dh = vec3(0.3, 0.95, 0.9);
            vec3 dbody = dh * (0.18 + 0.82 * bands * bands) * (0.65 + 0.5 * id) * (0.35 + 0.65 * diffuse) * light * 0.8;
            mat = dbody + (genv * mix(dh, vec3(1.0), 0.45) * fres * 1.3 + vec3(spark) * 1.2 + vec3(0.8, 1.0, 1.0) * edge * 0.12) * lit;
        } else if (u_material == 1 || u_material == 2) {
            vec3 tint;
            if (u_material == 1) {
                float grain = 0.5 + 0.5 * sin(lp.x * 2.2 + fbm4(lp * vec2(0.15, 1.6)) * 6.0);
                tint = mix(vec3(0.42, 0.27, 0.13), vec3(0.72, 0.52, 0.3), grain);
            } else {
                float grain = fbm4(lp * 3.0);
                tint = mix(vec3(0.34, 0.34, 0.35), vec3(0.6, 0.6, 0.6), grain) * (0.85 + 0.3 * step(0.8, hash(floor(lp * 6.0))));
            }
            mat = tint * detail * diffuse * light + vec3(pow(max(dot(Rn, L0), 0.0), 24.0)) * 0.12 * lit;
        } else {
            vec3 metal = u_material == 3 ? vec3(0.78, 0.8, 0.84) : u_material == 4 ? vec3(1.0, 0.72, 0.22)
                    : u_material == 6 ? vec3(0.2, 0.18, 0.2) : vec3(0.92, 0.48, 0.3);
            mat = pow(env, vec3(1.35)) * 1.15 * metal * detail * lit
                    + mix(metal, vec3(1.0), 0.25) * pow(max(dot(Rs, L0), 0.0), 260.0) * 1.2 * lit
                    + metal * 0.1 * light;
            if (u_material == 6) {
                mat += vec3(0.25, 0.12, 0.08) * fresS * lit;
            }
        }
        col = mix(col, mat, blade);
    }
    return col;
}

vec4 chams(vec4 tex, vec3 N, vec3 V, vec2 uv, vec2 lp) {
    float t = u_time;
    vec3 hue = u_tint.rgb;
    float r = clamp(1.0 - abs(dot(N, V)), 0.0, 1.0);
    vec3 L = normalize(vec3(0.35, 0.85, 0.45));
    float diffuse = max(dot(N, L), 0.0);
    float spec = pow(max(dot(N, normalize(L + V)), 0.0), 48.0);
    int kind = u_look;
    vec3 col;
    float alpha = u_tint.a;

    if (kind == 1) {
        float lum = luma(tex.rgb);
        col = mix(tex.rgb, hue * (0.35 + lum * 1.3), 0.72);
        float sweep = smoothstep(0.09, 0.0, abs(fract(uv.x * 0.5 + uv.y * 0.35 - t * 0.35) - 0.5));
        col += vec3(1.0) * sweep * 0.45 + hue * pow(r, 2.0) * 0.6;
    } else if (kind == 2) {
        float g = 0.5 + 0.5 * sin(uv.x * 3.0 + uv.y * 2.0 - t * 1.4);
        col = mix(hue, partner(hue), g) * (0.65 + 0.35 * diffuse) + pow(r, 2.5) * 0.7 + spec * 0.4;
    } else if (kind == 3) {
        vec3 wheel = hsv(fract(uv.x * 0.7 + uv.y * 0.35 - t * 0.22), 0.75, 1.0);
        col = wheel * (0.6 + 0.4 * diffuse) + vec3(1.0) * pow(r, 3.0) * 0.6 + spec * 0.4;
    } else if (kind == 4) {
        col = hue * 0.4 + vec3(1.0) * pow(r, 2.2) * 0.9 + spec * 1.6;
        float streak = smoothstep(0.03, 0.0, abs(fract(uv.x * 0.8 - uv.y * 0.5 + 0.2) - 0.5)) * 0.35;
        col += streak;
        alpha *= 0.16 + 0.75 * pow(r, 1.8) + spec * 0.6 + streak;
    } else if (kind == 5) {
        vec3 R = normalize(reflect(-V, N) + vec3(uv.x * 0.9, uv.y * 1.6 + 0.15, 0.0));
        col = studioTint(R, hue) * 1.05 + spec * 1.5 + mix(hue, vec3(1.0), 0.6) * pow(r, 3.0) * 0.8;
    } else if (kind == 6) {
        vec2 flow = vec2(fbm(lp * 0.2 + vec2(t * 0.35, -t * 0.2)), fbm(lp.yx * 0.2 - vec2(t * 0.25, t * 0.3)));
        vec3 R = normalize(reflect(-V, normalize(N + vec3(flow - 0.5, 0.0) * 0.9)) + vec3(uv.x * 0.9, uv.y * 1.6 + 0.15, 0.0));
        col = studioTint(R, hue) * 1.05 + spec * 1.2;
        col *= 0.8 + 0.4 * smoothstep(0.3, 0.7, flow.x);
        col += mix(hue, vec3(1.0), 0.6) * pow(r, 3.0) * 0.7;
    } else if (kind == 7) {
        vec2 drift = vec2(t * 0.012, -t * 0.008);
        float n1 = fbm(uv * 2.2 + drift);
        float n2 = fbm(uv * 4.3 - drift * 1.7 + n1 * 1.5);
        col = vec3(0.01, 0.005, 0.03);
        col += mix(hue, partner(hue), n2) * pow(n1, 1.8) * 1.6;
        col += mix(partner(hue), vec3(1.0), 0.3) * pow(n2, 4.0) * 0.8;
        col += stars(uv + drift * 0.5, 14.0, t, hue);
        col += stars(uv + drift * 1.2, 32.0, t * 1.3, partner(hue)) * 0.8;
        col += hue * pow(r, 2.4) * 2.2 + vec3(1.0) * pow(r, 8.0) * 1.2;
    } else if (kind == 8) {
        col = vec3(0.004, 0.002, 0.012) + stars(uv + vec2(t * 0.004, 0.0), 40.0, t, hue) * 0.9 + hue * 0.03;
        float swirl = fbm(vec2(atan(N.y, N.x) * 2.0 + t * 0.6, r * 4.0 - t * 0.3));
        col += mix(hue, vec3(1.0, 0.55, 0.2), 0.35) * pow(r, 2.0) * (0.6 + 1.6 * swirl) + vec3(1.0, 0.9, 0.8) * pow(r, 7.0) * 1.5;
    } else if (kind == 9) {
        col = hue * 0.06;
        float v1 = abs(fbm(uv * 7.5 + vec2(t * 0.12, -t * 0.08)) * 2.0 - 1.0);
        float v2 = abs(fbm(uv * 15.0 - vec2(t * 0.16, t * 0.1) + 4.0) * 2.0 - 1.0);
        float veins = smoothstep(0.045, 0.0, v1) + 0.6 * smoothstep(0.035, 0.0, v2);
        col += hue * veins * 2.2 * (0.7 + 0.3 * sin(t * 2.6 + uv.y * 6.0)) + vec3(1.0) * pow(veins, 3.0) * 0.6;
        col += hue * pow(r, 2.5) * 2.0;
    } else if (kind == 10) {
        float scan = 0.65 + 0.35 * sin(fragPx().y * 1.4 - t * 30.0);
        float band = smoothstep(0.08, 0.0, abs(fract(uv.y * 0.6 - t * 0.35) - 0.5));
        float flicker = 0.88 + 0.12 * noise(vec2(t * 18.0, 0.0));
        col = hue * (0.35 + 0.5 * scan) * flicker + hue * band * 0.9 + vec3(1.0) * pow(r, 4.0) * 0.8 + hue * pow(r, 1.5) * 1.3;
        alpha *= 0.55 + 0.35 * pow(r, 1.5) + band * 0.2;
    } else if (kind == 11) {
        vec2 p = vec2(uv.x * 5.0, uv.y * 3.5 - t * 1.8);
        float f = fbm(p + fbm(p * 0.8 + t * 0.4) * 1.3);
        float heat = clamp(f * 1.35 - 0.15 + pow(r, 2.0) * 0.35, 0.0, 1.0);
        vec3 ember = mix(vec3(0.9, 0.12, 0.02), hue, 0.3);
        vec3 flame = mix(vec3(1.0, 0.55, 0.08), hue, 0.2);
        col = mix(vec3(0.08, 0.01, 0.0), ember, smoothstep(0.1, 0.45, heat));
        col = mix(col, flame * 1.3, smoothstep(0.45, 0.75, heat));
        col = mix(col, vec3(1.3, 1.15, 0.85), smoothstep(0.78, 0.98, heat));
    } else if (kind == 12) {
        float flicker = step(0.25, noise(vec2(t * 23.0, 1.7)));
        vec2 p = lp * 0.9;
        float a1 = abs(fbm(p + vec2(t * 1.3, -t * 0.9)) - 0.5);
        float a2 = abs(fbm(p * 1.7 - vec2(t * 1.7, t * 1.1) + 7.0) - 0.5);
        float arcs = smoothstep(0.022, 0.0, a1) + smoothstep(0.016, 0.0, a2) * 0.7;
        col = hue * 0.08 + (hue * 1.6 + 0.4) * arcs * (0.5 + 0.8 * flicker) + hue * pow(r, 2.0) * 1.2;
    } else if (kind == 13) {
        float id;
        vec2 d = cells(lp * 0.45, id);
        float facet = 0.45 + 0.55 * id;
        float edgeLine = smoothstep(0.06, 0.0, d.y - d.x);
        float glint = pow(max(0.0, sin(id * 40.0 + t * 1.5)), 24.0);
        col = mix(hue * 0.35, mix(hue, vec3(1.0), 0.45), facet) * (0.6 + 0.5 * diffuse);
        col += vec3(1.0) * (edgeLine * 0.5 + glint * 1.3) + mix(hue, vec3(1.0), 0.6) * pow(r, 2.5) * 0.9 + spec;
        alpha *= 0.82 + 0.18 * facet;
    } else if (kind == 14) {
        vec2 cell = floor(fragPx() / vec2(7.0, 10.0));
        float column = hash(vec2(cell.x, 7.0));
        float fall = fract(cell.y * 0.035 + t * (0.25 + column * 0.45) + column * 10.0);
        float glyph = step(0.45, hash(cell + floor(t * (4.0 + column * 6.0))));
        vec2 inCell = fract(fragPx() / vec2(7.0, 10.0));
        float pixel = step(0.15, inCell.x) * step(0.1, inCell.y);
        float trail = pow(fall, 5.0);
        col = hue * 0.06 + hue * glyph * pixel * trail * 1.6 + vec3(0.9, 1.0, 0.9) * glyph * pixel * step(0.97, fall);
        col += hue * pow(r, 2.5) * 0.8;
    } else if (kind == 15) {
        vec2 g = in_uv * u_texsize;
        vec2 w = fwidth(g) * 1.2;
        vec2 dist = min(fract(g), 1.0 - fract(g));
        float line = max(smoothstep(w.x, 0.0, dist.x), smoothstep(w.y, 0.0, dist.y));
        float pulse = 0.75 + 0.25 * sin(t * 3.0 - uv.y * 8.0);
        col = hue * (0.2 + line * 1.6 * pulse) + vec3(1.0) * line * pow(r, 2.0) * 0.5;
        alpha *= 0.1 + 0.9 * line;
    } else if (kind == 16) {
        float wisp = fbm(uv * 3.0 + vec2(0.0, -t * 0.25));
        col = mix(hue, vec3(1.0), 0.3) * (pow(r, 1.4) * 1.5 + wisp * 0.25);
        alpha *= clamp(0.1 + pow(r, 1.6) * 0.95 + wisp * 0.18, 0.0, 1.0);
    } else if (kind == 18) {
        float h = fbm(uv * 3.5 + vec2(t * 0.02, 0.0));
        float v = h * 9.0;
        float f = fract(v);
        float w = max(fwidth(v), 1e-4);
        float line = 1.0 - smoothstep(0.0, w * 1.4, min(f, 1.0 - f));
        vec3 fill = mix(hue * 1.08, hue * 0.82, smoothstep(0.2, 0.8, h)) * (0.85 + 0.15 * diffuse);
        col = mix(fill, hue * 0.05, line * 0.95);
    } else if (kind == 17) {
        float band = diffuse > 0.6 ? 1.0 : diffuse > 0.25 ? 0.72 : 0.48;
        col = hue * band + vec3(1.0) * step(0.6, spec) * 0.55;
        col = mix(col, hue * 0.12, smoothstep(0.68, 0.78, r));
    } else {
        col = hue * (0.62 + 0.38 * diffuse) + mix(hue, vec3(1.0), 0.5) * pow(r, 3.0) * 0.35;
    }
    return vec4(col, clamp(alpha, 0.0, 1.0));
}

void shadeMain() {
    gl_FragDepth = gl_FragCoord.z * u_depth;
    if (gl_FragCoord.x < u_clip.x || gl_FragCoord.y < u_clip.y || gl_FragCoord.x > u_clip.z || gl_FragCoord.y > u_clip.w) {
        discard;
    }
    vec4 tex = texture(u_tex, in_uv);
    if (tex.a < 0.1) {
        discard;
    }
    if (u_mode == 0) {
        out_color = vec4(tex.rgb * in_color.a, tex.a);
        return;
    }
    vec2 ndc = u_rect.w > 0.5 ? fragPx() / u_screen * 2.0 - 1.0 : in_pos.xy / in_pos.w;
    vec3 vp = vec3(ndc * u_tan, -1.0);
    vec3 N = normalize(in_color.rgb * 2.0 - 1.0);
    vec3 V = normalize(-vp);
    vec2 uv = vp.xy * 0.7;
    vec2 lp = in_uv * u_texsize;
    if (u_mode == 1) {
        out_color = vec4(polished(tex, N, V, vp, lp), 1.0);
        return;
    }
    out_color = chams(tex, N, V, uv, lp);
}

void main() {
    shadeMain();
    out_color.a *= u_fade;
}

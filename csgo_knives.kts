requireApi(10)

name("CS Knives")
description("CS:GO style knives with first person animations, inspect and sounds")

val ROOT = "knives"

val BUILT_IN: List<Array<String>> = listOf(
    arrayOf("Karambit", "karambit_geo", "karambit", "karambit_uv"),
    arrayOf("Karambit | Obsidian", "karambit_geo", "karambit", "karobsidian_uv"),
    arrayOf("Butterfly", "butterfly_geo", "butterfly", "butterfly_uv"),
    arrayOf("Butterfly | Emerald", "butterfly_geo", "butterfly", "buemerald_uv"),
    arrayOf("Butterfly | Snowfall", "butterfly_geo", "butterfly", "busnowfall_uv"),
    arrayOf("M9 Bayonet", "m9_geo", "m9", "m9_uv"),
    arrayOf("M9 Bayonet | Amethyst", "m9_geo", "m9", "m9amethyst_uv"),
    arrayOf("M9 Bayonet | Autotronic", "m9_geo", "m9", "m9auto_uv"),
    arrayOf("M9 Bayonet | Emerald", "m9_geo", "m9", "m9emerald_uv"),
    arrayOf("M9 Bayonet | Sapphire", "m9_geo", "m9", "m9sapphire_uv"),
    arrayOf("Bayonet", "bayonet_geo", "bayonet", "bayonet_uv"),
    arrayOf("Bayonet | Autotronic", "bayonet_geo", "bayonet", "bayoauto_uv"),
    arrayOf("Talon", "talon_geo", "talon", "talon_uv"),
    arrayOf("Stiletto", "stiletto_geo", "stiletto", "stiletto_uv"),
    arrayOf("Stiletto | Sapphire", "stiletto_geo", "stiletto", "stilettosapphire_uv"),
    arrayOf("Stiletto | Tiger tooth", "stiletto_geo", "stiletto", "stilettott_uv"),
    arrayOf("Skeleton", "skeleton_geo", "skeleton", "skeleton_uv"),
    arrayOf("Huntsman", "tactical_geo", "tactical", "tactical_uv"),
    arrayOf("Classic Knife", "css_geo", "css", "css_uv"),
    arrayOf("Push", "push_geo", "push", "push_uv"),
)

val CUSTOM: List<String> = scanCustom()

fun scanCustom(): List<String> {
    val found = LinkedHashSet<String>()
    for (entry in assets.list("$ROOT/custom")) {
        val rel = entry.replace('\\', '/').removePrefix("$ROOT/custom/").trimStart('/')
        val folder = rel.substringBefore('/')
        if (folder.isNotEmpty() && assets.exists("$ROOT/custom/$folder/model.json") && assets.exists("$ROOT/custom/$folder/texture.png")) {
            found.add(folder)
        }
    }
    return found.sorted()
}

val KNIFE_NAMES: Array<String> = (BUILT_IN.map { it[0] } + CUSTOM).toTypedArray()

val KNIFE_OPTIONS: Array<String> = arrayOf("None") + KNIFE_NAMES

val swordKnife by selectable("Sword", *KNIFE_OPTIONS, selected = "Butterfly")
val axeKnife by selectable("Axe", *KNIFE_OPTIONS, selected = "None")

val soundsBox = checkBox("Sounds", true)
val playSounds by soundsBox
val volume by slider(soundsBox, "Volume", 25f, 0f, 100f, 5f)
val hitVolume by slider(soundsBox, "Hit volume", 10f, 0f, 100f, 5f)
val thirdPersonSounds by checkBox(soundsBox, "Third person sounds", true)
val horizontal by slider("Horizontal", 0f, -0.5f, 0.5f, 0.01f)
val height by slider("Height", 0f, -0.5f, 0.5f, 0.01f)
val distance by slider("Distance", 0f, 0f, 1f, 0.01f)
val armLength by slider("Arm length", 100f, 25f, 100f, 5f)
val armWidth by selectable("Arm width", "Wide", "Slim")
val brightness by slider("Brightness", 100f, 20f, 100f, 5f)
var thirdPerson by selectable("Third person", "Replace sword", "Off", selected = "Replace sword")

class KnJson(private val s: String) {
    private var i = 0

    fun parse(): Any? {
        if (s.isNotEmpty() && s[0] == '﻿') i = 1
        return value()
    }

    private fun ws() {
        while (i < s.length && s[i] <= ' ') i++
    }

    private fun value(): Any? {
        ws()
        return when (s[i]) {
            '{' -> obj()
            '[' -> arr()
            '"' -> str()
            't' -> { i += 4; true }
            'f' -> { i += 5; false }
            'n' -> { i += 4; null }
            else -> num()
        }
    }

    private fun obj(): Map<String, Any?> {
        val out = LinkedHashMap<String, Any?>()
        i++
        ws()
        if (s[i] == '}') { i++; return out }
        while (true) {
            ws()
            val key = str()
            ws()
            i++
            out[key] = value()
            ws()
            val c = s[i++]
            if (c == '}') return out
        }
    }

    private fun arr(): List<Any?> {
        val out = ArrayList<Any?>()
        i++
        ws()
        if (s[i] == ']') { i++; return out }
        while (true) {
            out.add(value())
            ws()
            val c = s[i++]
            if (c == ']') return out
        }
    }

    private fun str(): String {
        i++
        val sb = StringBuilder()
        while (true) {
            val c = s[i++]
            if (c == '"') return sb.toString()
            if (c != '\\') { sb.append(c); continue }
            when (val e = s[i++]) {
                'n' -> sb.append('\n')
                't' -> sb.append('\t')
                'r' -> sb.append('\r')
                'b' -> sb.append('\b')
                'f' -> sb.append('\u000C')
                'u' -> { sb.append(s.substring(i, i + 4).toInt(16).toChar()); i += 4 }
                else -> sb.append(e)
            }
        }
    }

    private fun num(): Double {
        val start = i
        while (i < s.length && (s[i].isDigit() || s[i] == '-' || s[i] == '+' || s[i] == '.' || s[i] == 'e' || s[i] == 'E')) i++
        return s.substring(start, i).toDouble()
    }
}

@Suppress("UNCHECKED_CAST")
fun jObj(v: Any?): Map<String, Any?>? = v as? Map<String, Any?>

@Suppress("UNCHECKED_CAST")
fun jArr(v: Any?): List<Any?>? = v as? List<Any?>

fun jNum(v: Any?, fallback: Float): Float = when (v) {
    is Number -> v.toFloat()
    is String -> v.trim().toFloatOrNull() ?: fallback
    else -> fallback
}

fun jVec(v: Any?, fallback: Float): FloatArray {
    val out = floatArrayOf(fallback, fallback, fallback)
    val a = jArr(v) ?: return out
    for (k in 0 until minOf(3, a.size)) out[k] = jNum(a[k], fallback)
    return out
}

class KnMat(val m: FloatArray = floatArrayOf(1f, 0f, 0f, 0f, 0f, 1f, 0f, 0f, 0f, 0f, 1f, 0f, 0f, 0f, 0f, 1f)) {
    fun copy(): KnMat = KnMat(m.copyOf())

    fun mul(o: KnMat): KnMat {
        val r = FloatArray(16)
        for (c in 0..3) {
            for (row in 0..3) {
                var sum = 0f
                for (k in 0..3) sum += m[k * 4 + row] * o.m[c * 4 + k]
                r[c * 4 + row] = sum
            }
        }
        r.copyInto(m)
        return this
    }

    fun translate(x: Float, y: Float, z: Float): KnMat {
        for (row in 0..3) m[12 + row] += m[row] * x + m[4 + row] * y + m[8 + row] * z
        return this
    }

    fun scale(x: Float, y: Float, z: Float): KnMat {
        for (row in 0..3) {
            m[row] *= x
            m[4 + row] *= y
            m[8 + row] *= z
        }
        return this
    }

    fun rotX(a: Float): KnMat {
        if (a == 0f) return this
        val c = kotlin.math.cos(a)
        val s = kotlin.math.sin(a)
        return mul(KnMat(floatArrayOf(1f, 0f, 0f, 0f, 0f, c, s, 0f, 0f, -s, c, 0f, 0f, 0f, 0f, 1f)))
    }

    fun rotY(a: Float): KnMat {
        if (a == 0f) return this
        val c = kotlin.math.cos(a)
        val s = kotlin.math.sin(a)
        return mul(KnMat(floatArrayOf(c, 0f, -s, 0f, 0f, 1f, 0f, 0f, s, 0f, c, 0f, 0f, 0f, 0f, 1f)))
    }

    fun rotZ(a: Float): KnMat {
        if (a == 0f) return this
        val c = kotlin.math.cos(a)
        val s = kotlin.math.sin(a)
        return mul(KnMat(floatArrayOf(c, s, 0f, 0f, -s, c, 0f, 0f, 0f, 0f, 1f, 0f, 0f, 0f, 0f, 1f)))
    }

    fun invert(): KnMat {
        val a = m
        val inv = FloatArray(16)
        inv[0] = a[5] * a[10] * a[15] - a[5] * a[11] * a[14] - a[9] * a[6] * a[15] + a[9] * a[7] * a[14] + a[13] * a[6] * a[11] - a[13] * a[7] * a[10]
        inv[4] = -a[4] * a[10] * a[15] + a[4] * a[11] * a[14] + a[8] * a[6] * a[15] - a[8] * a[7] * a[14] - a[12] * a[6] * a[11] + a[12] * a[7] * a[10]
        inv[8] = a[4] * a[9] * a[15] - a[4] * a[11] * a[13] - a[8] * a[5] * a[15] + a[8] * a[7] * a[13] + a[12] * a[5] * a[11] - a[12] * a[7] * a[9]
        inv[12] = -a[4] * a[9] * a[14] + a[4] * a[10] * a[13] + a[8] * a[5] * a[14] - a[8] * a[6] * a[13] - a[12] * a[5] * a[10] + a[12] * a[6] * a[9]
        inv[1] = -a[1] * a[10] * a[15] + a[1] * a[11] * a[14] + a[9] * a[2] * a[15] - a[9] * a[3] * a[14] - a[13] * a[2] * a[11] + a[13] * a[3] * a[10]
        inv[5] = a[0] * a[10] * a[15] - a[0] * a[11] * a[14] - a[8] * a[2] * a[15] + a[8] * a[3] * a[14] + a[12] * a[2] * a[11] - a[12] * a[3] * a[10]
        inv[9] = -a[0] * a[9] * a[15] + a[0] * a[11] * a[13] + a[8] * a[1] * a[15] - a[8] * a[3] * a[13] - a[12] * a[1] * a[11] + a[12] * a[3] * a[9]
        inv[13] = a[0] * a[9] * a[14] - a[0] * a[10] * a[13] - a[8] * a[1] * a[14] + a[8] * a[2] * a[13] + a[12] * a[1] * a[10] - a[12] * a[2] * a[9]
        inv[2] = a[1] * a[6] * a[15] - a[1] * a[7] * a[14] - a[5] * a[2] * a[15] + a[5] * a[3] * a[14] + a[13] * a[2] * a[7] - a[13] * a[3] * a[6]
        inv[6] = -a[0] * a[6] * a[15] + a[0] * a[7] * a[14] + a[4] * a[2] * a[15] - a[4] * a[3] * a[14] - a[12] * a[2] * a[7] + a[12] * a[3] * a[6]
        inv[10] = a[0] * a[5] * a[15] - a[0] * a[7] * a[13] - a[4] * a[1] * a[15] + a[4] * a[3] * a[13] + a[12] * a[1] * a[7] - a[12] * a[3] * a[5]
        inv[14] = -a[0] * a[5] * a[14] + a[0] * a[6] * a[13] + a[4] * a[1] * a[14] - a[4] * a[2] * a[13] - a[12] * a[1] * a[6] + a[12] * a[2] * a[5]
        inv[3] = -a[1] * a[6] * a[11] + a[1] * a[7] * a[10] + a[5] * a[2] * a[11] - a[5] * a[3] * a[10] - a[9] * a[2] * a[7] + a[9] * a[3] * a[6]
        inv[7] = a[0] * a[6] * a[11] - a[0] * a[7] * a[10] - a[4] * a[2] * a[11] + a[4] * a[3] * a[10] + a[8] * a[2] * a[7] - a[8] * a[3] * a[6]
        inv[11] = -a[0] * a[5] * a[11] + a[0] * a[7] * a[9] + a[4] * a[1] * a[11] - a[4] * a[3] * a[9] - a[8] * a[1] * a[7] + a[8] * a[3] * a[5]
        inv[15] = a[0] * a[5] * a[10] - a[0] * a[6] * a[9] - a[4] * a[1] * a[10] + a[4] * a[2] * a[9] + a[8] * a[1] * a[6] - a[8] * a[2] * a[5]
        val det = a[0] * inv[0] + a[1] * inv[4] + a[2] * inv[8] + a[3] * inv[12]
        if (det == 0f) return this
        for (k in 0..15) m[k] = inv[k] / det
        return this
    }
}

fun rad(deg: Float): Float = deg * (kotlin.math.PI.toFloat() / 180f)

fun bedrockRotate(mat: KnMat, rx: Float, ry: Float, rz: Float) {
    mat.rotZ(rad(-rz)).rotY(rad(ry)).rotX(rad(-rx))
}

class KnFace(val u: Float, val v: Float, val w: Float, val h: Float)

class KnCube(
    val x0: Float, val y0: Float, val z0: Float, val x1: Float, val y1: Float, val z1: Float,
    val px: Float, val py: Float, val pz: Float, val rx: Float, val ry: Float, val rz: Float,
    val north: KnFace?, val south: KnFace?, val east: KnFace?, val west: KnFace?, val up: KnFace?, val down: KnFace?,
    val id: Int,
)

class KnBone(
    val name: String, val parent: Int, val px: Float, val py: Float, val pz: Float,
    val rx: Float, val ry: Float, val rz: Float, val cubes: List<KnCube>,
) {
    val children = ArrayList<Int>()
}

class KnPose {
    var rx = 0f
    var ry = 0f
    var rz = 0f
    var x = 0f
    var y = 0f
    var z = 0f
    var sx = 1f
    var sy = 1f
    var sz = 1f
}

fun poses(n: Int): Array<KnPose> = Array(n) { KnPose() }

class KnModel(val texW: Float, val texH: Float, val bones: List<KnBone>, val byName: Map<String, Int>, val roots: List<Int>) {
    fun bone(name: String): Int = byName[name] ?: -1
}

fun flipU(f: KnFace): KnFace = KnFace(f.u + f.w, f.v, -f.w, f.h)

fun faceOf(faces: Map<String, Any?>, key: String): KnFace? {
    val f = jObj(faces[key]) ?: return null
    val uv = jVec(f["uv"], 0f)
    val size = jVec(f["uv_size"], 0f)
    return KnFace(uv[0], uv[1], size[0], size[1])
}

fun cubeOf(c: Map<String, Any?>, index: Int): KnCube {
    val o = jVec(c["origin"], 0f)
    val s = jVec(c["size"], 0f)
    var inflate = jNum(c["inflate"], 0f)
    if (index >= 0) inflate = (if (kotlin.math.abs(inflate) < 0.01f) inflate * 4f else inflate) + 0.0002f * (index * 7 % 16 + 1)
    val pivot = if (c.containsKey("pivot")) jVec(c["pivot"], 0f) else floatArrayOf(o[0] + s[0] / 2f, o[1] + s[1] / 2f, o[2] + s[2] / 2f)
    val rot = jVec(c["rotation"], 0f)
    var n: KnFace?
    var so: KnFace?
    var ea: KnFace?
    var we: KnFace?
    var up: KnFace?
    var dn: KnFace?
    val faces = jObj(c["uv"])
    if (faces != null) {
        n = faceOf(faces, "north")
        so = faceOf(faces, "south")
        ea = faceOf(faces, "east")
        we = faceOf(faces, "west")
        up = faceOf(faces, "up")
        dn = faceOf(faces, "down")
    } else {
        val at = jVec(c["uv"], 0f)
        val u = at[0]
        val v = at[1]
        val w = kotlin.math.floor(s[0])
        val h = kotlin.math.floor(s[1])
        val d = kotlin.math.floor(s[2])
        ea = KnFace(u, v + d, d, h)
        n = KnFace(u + d, v + d, w, h)
        we = KnFace(u + d + w, v + d, d, h)
        so = KnFace(u + 2 * d + w, v + d, w, h)
        up = KnFace(u + d + w, v + d, -w, -d)
        dn = KnFace(u + 2 * w + d, v, -w, d)
        if (c["mirror"] == true) {
            val t = ea
            ea = flipU(we)
            we = flipU(t)
            n = flipU(n)
            so = flipU(so)
            up = flipU(up)
            dn = flipU(dn)
        }
    }
    return KnCube(
        o[0] - inflate, o[1] - inflate, o[2] - inflate, o[0] + s[0] + inflate, o[1] + s[1] + inflate, o[2] + s[2] + inflate,
        pivot[0], pivot[1], pivot[2], rot[0], rot[1], rot[2], n, so, ea, we, up, dn, index,
    )
}

fun parseModel(text: String): KnModel {
    val root = jObj(KnJson(text).parse()) ?: error("model is not a JSON object")
    val geo = jObj(jArr(root["minecraft:geometry"])?.firstOrNull()) ?: error("no minecraft:geometry")
    val desc = jObj(geo["description"]) ?: emptyMap()
    val list = jArr(geo["bones"]) ?: emptyList()
    val byName = HashMap<String, Int>()
    for (e in list) byName[jObj(e)?.get("name") as? String ?: ""] = byName.size
    val bones = ArrayList<KnBone>()
    var cubeCount = 0
    for (e in list) {
        val b = jObj(e) ?: emptyMap()
        val pivot = jVec(b["pivot"], 0f)
        val rot = jVec(b["rotation"], 0f)
        val parent = (b["parent"] as? String)?.let { byName[it] } ?: -1
        val cubes = ArrayList<KnCube>()
        for (c in jArr(b["cubes"]) ?: emptyList()) cubes.add(cubeOf(jObj(c) ?: emptyMap(), cubeCount++))
        bones.add(KnBone(b["name"] as? String ?: "", parent, pivot[0], pivot[1], pivot[2], rot[0], rot[1], rot[2], cubes))
    }
    val roots = ArrayList<Int>()
    for (k in bones.indices) {
        val p = bones[k].parent
        if (p >= 0) bones[p].children.add(k) else roots.add(k)
    }
    return KnModel(jNum(desc["texture_width"], 16f), jNum(desc["texture_height"], 16f), bones, byName, roots)
}

class KnFrame(val time: Float, val pre: FloatArray, val post: FloatArray, val smooth: Boolean)

class KnChannel(val keys: List<KnFrame>) {
    fun sample(t: Float): FloatArray {
        if (keys.size == 1 || t <= keys[0].time) return keys[0].pre
        val last = keys[keys.size - 1]
        if (t >= last.time) return last.post
        var i = 1
        while (keys[i].time < t) i++
        val a = keys[i - 1]
        val b = keys[i]
        val f = (t - a.time) / kotlin.math.max(1e-6f, b.time - a.time)
        val out = FloatArray(3)
        if (a.smooth || b.smooth) {
            val p0 = (if (i >= 2) keys[i - 2] else a).post
            val p3 = (if (i + 1 < keys.size) keys[i + 1] else b).pre
            for (k in 0..2) out[k] = spline(p0[k], a.post[k], b.pre[k], p3[k], f)
        } else {
            for (k in 0..2) out[k] = a.post[k] + (b.pre[k] - a.post[k]) * f
        }
        return out
    }

    private fun spline(p0: Float, p1: Float, p2: Float, p3: Float, t: Float): Float {
        val t2 = t * t
        val t3 = t2 * t
        return 0.5f * (2 * p1 + (-p0 + p2) * t + (2 * p0 - 5 * p1 + 4 * p2 - p3) * t2 + (-p0 + 3 * p1 - 3 * p2 + p3) * t3)
    }
}

class KnAnim(val name: String, val length: Float, val bones: Map<String, Array<KnChannel?>>, val sounds: List<Pair<Float, String>>) {
    fun moves(bone: String): Boolean = bones.containsKey(bone)

    fun apply(model: KnModel, t: Float, weight: Float, out: Array<KnPose>) {
        if (weight <= 0f) return
        for ((boneName, c) in bones) {
            val i = model.bone(boneName)
            if (i < 0) continue
            val p = out[i]
            c[0]?.sample(t)?.let { r ->
                p.rx += r[0] * weight
                p.ry += r[1] * weight
                p.rz += r[2] * weight
            }
            c[1]?.sample(t)?.let { v ->
                p.x += v[0] * weight
                p.y += v[1] * weight
                p.z += v[2] * weight
            }
            c[2]?.sample(t)?.let { s ->
                p.sx *= 1 + (s[0] - 1) * weight
                p.sy *= 1 + (s[1] - 1) * weight
                p.sz *= 1 + (s[2] - 1) * weight
            }
        }
    }
}

fun valueOf(v: Any?, rest: Float): FloatArray {
    if (v == null) return floatArrayOf(rest, rest, rest)
    val a = jArr(v)
    if (a != null && a.isNotEmpty()) {
        return floatArrayOf(jNum(a[0], rest), jNum(a[minOf(1, a.size - 1)], rest), jNum(a[minOf(2, a.size - 1)], rest))
    }
    val n = jNum(v, rest)
    return floatArrayOf(n, n, n)
}

fun channelOf(v: Any?, rest: Float): KnChannel? {
    if (v == null) return null
    val o = jObj(v)
    if (o == null) {
        val value = valueOf(v, rest)
        return KnChannel(listOf(KnFrame(0f, value, value, false)))
    }
    val frames = ArrayList<KnFrame>()
    for ((key, raw) in o) {
        val t = key.trim().toFloatOrNull() ?: continue
        val ko = jObj(raw)
        if (ko != null) {
            val post = if (ko.containsKey("post")) valueOf(ko["post"], rest) else valueOf(ko["pre"], rest)
            val pre = if (ko.containsKey("pre")) valueOf(ko["pre"], rest) else post
            frames.add(KnFrame(t, pre, post, ko["lerp_mode"] == "catmullrom"))
        } else {
            val value = valueOf(raw, rest)
            frames.add(KnFrame(t, value, value, false))
        }
    }
    if (frames.isEmpty()) return null
    frames.sortBy { it.time }
    return KnChannel(frames)
}

fun parseAnims(text: String): Map<String, KnAnim> {
    val out = HashMap<String, KnAnim>()
    val all = jObj(jObj(KnJson(text).parse())?.get("animations")) ?: return out
    for ((animName, raw) in all) {
        val a = jObj(raw) ?: continue
        val bones = HashMap<String, Array<KnChannel?>>()
        var longest = 0f
        for ((boneName, ch) in jObj(a["bones"]) ?: emptyMap()) {
            val co = jObj(ch) ?: continue
            val c = arrayOf(channelOf(co["rotation"], 0f), channelOf(co["position"], 0f), channelOf(co["scale"], 1f))
            for (x in c) if (x != null) longest = kotlin.math.max(longest, x.keys[x.keys.size - 1].time)
            bones[boneName] = c
        }
        val sounds = ArrayList<Pair<Float, String>>()
        for ((time, s) in jObj(a["sound_effects"]) ?: emptyMap()) {
            val first = jObj(jArr(s)?.firstOrNull()) ?: jObj(s) ?: continue
            val effect = first["effect"] as? String ?: continue
            sounds.add(Pair(time.trim().toFloatOrNull() ?: 0f, effect))
        }
        sounds.sortBy { it.first }
        val length = if (a.containsKey("animation_length")) jNum(a["animation_length"], longest) else longest
        out[animName] = KnAnim(animName, length, bones, sounds)
    }
    return out
}

fun boneTransform(mat: KnMat, b: KnBone, anim: KnPose?) {
    val s = 1f / 16f
    if (anim != null) mat.translate(anim.x * s, anim.y * s, anim.z * s)
    mat.translate(b.px * s, b.py * s, b.pz * s)
    bedrockRotate(mat, b.rx + (anim?.rx ?: 0f), b.ry + (anim?.ry ?: 0f), b.rz + (anim?.rz ?: 0f))
    if (anim != null && (anim.sx != 1f || anim.sy != 1f || anim.sz != 1f)) mat.scale(anim.sx, anim.sy, anim.sz)
    mat.translate(-b.px * s, -b.py * s, -b.pz * s)
}

fun poseModel(model: KnModel, anim: Array<KnPose>?): Array<KnMat> {
    val out = Array(model.bones.size) { KnMat() }
    fun visit(i: Int, parent: KnMat) {
        val m = parent.copy()
        boneTransform(m, model.bones[i], anim?.get(i))
        out[i] = m
        for (child in model.bones[i].children) visit(child, m)
    }
    for (r in model.roots) visit(r, KnMat())
    return out
}

class KnGeo {
    var data = FloatArray(8 * 4096)
    var size = 0
    var faces = IntArray(1024)
    var quads = 0

    fun clear() {
        size = 0
        quads = 0
    }

    fun face(id: Int) {
        if (quads >= faces.size) faces = faces.copyOf(faces.size * 2)
        faces[quads++] = id
    }

    fun vertex(mat: KnMat, x: Float, y: Float, z: Float, u: Float, v: Float, nx: Float, ny: Float, nz: Float) {
        if (size + 8 > data.size) data = data.copyOf(data.size * 2)
        val m = mat.m
        var tx = m[0] * nx + m[4] * ny + m[8] * nz
        var ty = m[1] * nx + m[5] * ny + m[9] * nz
        var tz = m[2] * nx + m[6] * ny + m[10] * nz
        val len = kotlin.math.sqrt(tx * tx + ty * ty + tz * tz)
        if (len > 1e-6f) {
            tx /= len
            ty /= len
            tz /= len
        }
        data[size++] = m[0] * x + m[4] * y + m[8] * z + m[12]
        data[size++] = m[1] * x + m[5] * y + m[9] * z + m[13]
        data[size++] = m[2] * x + m[6] * y + m[10] * z + m[14]
        data[size++] = u
        data[size++] = v
        data[size++] = tx
        data[size++] = ty
        data[size++] = tz
    }

    fun vertexCount(): Int = size / 8

    fun writeTo(put: (Float, Float, Float, Float, Float, Float, Float, Float) -> Int, quad: (Int, Int, Int, Int) -> Unit) {
        var k = 0
        while (k < size) {
            val a = put(data[k], data[k + 1], data[k + 2], data[k + 3], data[k + 4], data[k + 5], data[k + 6], data[k + 7])
            val b = put(data[k + 8], data[k + 9], data[k + 10], data[k + 11], data[k + 12], data[k + 13], data[k + 14], data[k + 15])
            val c = put(data[k + 16], data[k + 17], data[k + 18], data[k + 19], data[k + 20], data[k + 21], data[k + 22], data[k + 23])
            val d = put(data[k + 24], data[k + 25], data[k + 26], data[k + 27], data[k + 28], data[k + 29], data[k + 30], data[k + 31])
            quad(a, b, c, d)
            k += 32
        }
    }
}

fun quad(
    out: KnGeo, mat: KnMat, f: KnFace?, id: Int, texW: Float, texH: Float,
    ax: Float, ay: Float, az: Float, bx: Float, by: Float, bz: Float,
    cx: Float, cy: Float, cz: Float, dx: Float, dy: Float, dz: Float,
    nx: Float, ny: Float, nz: Float,
) {
    if (f == null || (f.w == 0f && f.h == 0f)) return
    val u0 = f.u / texW
    val v0 = f.v / texH
    val u1 = (f.u + f.w) / texW
    val v1 = (f.v + f.h) / texH
    out.face(id)
    out.vertex(mat, ax, ay, az, u0, v0, nx, ny, nz)
    out.vertex(mat, bx, by, bz, u1, v0, nx, ny, nz)
    out.vertex(mat, cx, cy, cz, u1, v1, nx, ny, nz)
    out.vertex(mat, dx, dy, dz, u0, v1, nx, ny, nz)
}

fun emitCube(at: KnMat, c: KnCube, texW: Float, texH: Float, out: KnGeo, mirror: Boolean) {
    val s = 1f / 16f
    var mat = at
    if (c.rx != 0f || c.ry != 0f || c.rz != 0f) {
        mat = at.copy().translate(c.px * s, c.py * s, c.pz * s)
        bedrockRotate(mat, c.rx, c.ry, c.rz)
        mat.translate(-c.px * s, -c.py * s, -c.pz * s)
    }
    val x0 = (if (mirror) c.x1 else c.x0) * s
    val y0 = c.y0 * s
    val z0 = c.z0 * s
    val x1 = (if (mirror) c.x0 else c.x1) * s
    val ex = if (mirror) -1f else 1f
    val ux0 = c.x0 * s
    val ux1 = c.x1 * s
    val y1 = c.y1 * s
    val z1 = c.z1 * s
    quad(out, mat, c.north, if (c.id < 0) -1 else c.id * 6 + 0, texW, texH, x1, y1, z0, x0, y1, z0, x0, y0, z0, x1, y0, z0, 0f, 0f, -1f)
    quad(out, mat, c.south, if (c.id < 0) -1 else c.id * 6 + 1, texW, texH, x0, y1, z1, x1, y1, z1, x1, y0, z1, x0, y0, z1, 0f, 0f, 1f)
    quad(out, mat, c.east, if (c.id < 0) -1 else c.id * 6 + 2, texW, texH, x1, y1, z1, x1, y1, z0, x1, y0, z0, x1, y0, z1, ex, 0f, 0f)
    quad(out, mat, c.west, if (c.id < 0) -1 else c.id * 6 + 3, texW, texH, x0, y1, z0, x0, y1, z1, x0, y0, z1, x0, y0, z0, -ex, 0f, 0f)
    quad(out, mat, c.up, if (c.id < 0) -1 else c.id * 6 + 4, texW, texH, ux0, y1, z0, ux1, y1, z0, ux1, y1, z1, ux0, y1, z1, 0f, 1f, 0f)
    quad(out, mat, c.down, if (c.id < 0) -1 else c.id * 6 + 5, texW, texH, ux1, y0, z0, ux0, y0, z0, ux0, y0, z1, ux1, y0, z1, 0f, -1f, 0f)
}

fun drawModel(model: KnModel, posed: Array<KnMat>, base: KnMat, out: KnGeo) {
    fun visit(i: Int) {
        val b = model.bones[i]
        if (b.name.endsWith("hand_pos")) return
        if (b.cubes.isNotEmpty()) {
            val at = base.copy().mul(posed[i])
            for (c in b.cubes) emitCube(at, c, model.texW, model.texH, out, true)
        }
        for (child in b.children) visit(child)
    }
    for (r in model.roots) visit(r)
}

fun armCube(x0: Float, w: Float, h: Int, grow: Float, u: Float, v: Float): KnCube {
    val iw = kotlin.math.round(w)
    val hand = v + 16f
    val hf = h.toFloat()
    val ox = x0 - grow
    val oy = 20f - hf - grow
    val oz = -2f - grow
    val sx = w + 2 * grow
    val sy = hf + 2 * grow
    val sz = 4f + 2 * grow
    return KnCube(
        ox, oy, oz, ox + sx, oy + sy, oz + sz, ox + sx / 2f, oy + sy / 2f, oz + sz / 2f, 0f, 0f, 0f,
        KnFace(u + 4f, hand, iw, -hf), KnFace(u + 8f + iw, hand, iw, -hf), KnFace(u, hand, 4f, -hf),
        KnFace(u + 4f + iw, hand, 4f, -hf), KnFace(u + 4f + 2 * iw, v, -iw, 4f), KnFace(u + 4f + iw, v + 4f, -iw, -4f), -1,
    )
}

fun emitArm(at: KnMat, right: Boolean, slim: Boolean, length: Float, out: KnGeo) {
    val w = if (slim) 3f else 4f
    val x0 = if (right) 4f else -4f - w
    val baseU = if (right) 40f else 32f
    val baseV = if (right) 16f else 48f
    val sleeveU = if (right) 40f else 48f
    val sleeveV = if (right) 32f else 48f
    val h = kotlin.math.round(12f * length).toInt().coerceIn(3, 12)
    emitCube(at, armCube(x0, w, h, 0f, baseU, baseV), 64f, 64f, out, false)
    emitCube(at, armCube(x0, w, h, 0.25f, sleeveU, sleeveV), 64f, 64f, out, false)
}

class KnQuat(var x: Float, var y: Float, var z: Float, var w: Float)

fun eulerQuat(rx: Float, ry: Float, rz: Float): KnQuat {
    val ax = rad(-rx) * 0.5f
    val ay = rad(ry) * 0.5f
    val az = rad(-rz) * 0.5f
    val sx = kotlin.math.sin(ax)
    val cx = kotlin.math.cos(ax)
    val sy = kotlin.math.sin(ay)
    val cy = kotlin.math.cos(ay)
    val sz = kotlin.math.sin(az)
    val cz = kotlin.math.cos(az)
    val cycz = cy * cz
    val sysz = sy * sz
    val sycz = sy * cz
    val cysz = cy * sz
    return KnQuat(sx * cycz - cx * sysz, cx * sycz + sx * cysz, cx * cysz - sx * sycz, cx * cycz + sx * sysz)
}

fun slerp(a: KnQuat, b: KnQuat, t: Float): KnQuat {
    var bx = b.x
    var by = b.y
    var bz = b.z
    var bw = b.w
    var dot = a.x * bx + a.y * by + a.z * bz + a.w * bw
    if (dot < 0f) {
        bx = -bx
        by = -by
        bz = -bz
        bw = -bw
        dot = -dot
    }
    val wa: Float
    val wb: Float
    if (1f - dot > 1e-6f) {
        val theta = kotlin.math.acos(kotlin.math.min(1f, dot))
        val sin = kotlin.math.sin(theta)
        wa = kotlin.math.sin((1f - t) * theta) / sin
        wb = kotlin.math.sin(t * theta) / sin
    } else {
        wa = 1f - t
        wb = t
    }
    return KnQuat(a.x * wa + bx * wb, a.y * wa + by * wb, a.z * wa + bz * wb, a.w * wa + bw * wb)
}

fun blendPose(o: KnPose, tp: KnPose, w: Float) {
    if (w >= 1f) {
        o.rx = tp.rx
        o.ry = tp.ry
        o.rz = tp.rz
    } else if (w > 0f) {
        val q = slerp(eulerQuat(o.rx, o.ry, o.rz), eulerQuat(tp.rx, tp.ry, tp.rz), w)
        val ex = kotlin.math.atan2(q.y * q.z + q.w * q.x, 0.5f - q.x * q.x - q.y * q.y)
        val ey = kotlin.math.asin(kotlin.math.max(-1f, kotlin.math.min(1f, -2f * (q.x * q.z - q.w * q.y))))
        val ez = kotlin.math.atan2(q.x * q.y + q.w * q.z, 0.5f - q.y * q.y - q.z * q.z)
        val toDeg = 180f / kotlin.math.PI.toFloat()
        o.rx = -ex * toDeg
        o.ry = ey * toDeg
        o.rz = -ez * toDeg
    }
    o.x += (tp.x - o.x) * w
    o.y += (tp.y - o.y) * w
    o.z += (tp.z - o.z) * w
    o.sx += (tp.sx - o.sx) * w
    o.sy += (tp.sy - o.sy) * w
    o.sz += (tp.sz - o.sz) * w
}

class KnSkin(val model: KnModel, val anims: Map<String, KnAnim>, val texture: String)

class KnLoading(val name: String) {
    var model: KnModel? = null
    var anims: Map<String, KnAnim>? = null
}

val skins = HashMap<String, KnSkin?>()
var pendingLoad: KnLoading? = null
val textureCache = HashMap<String, Texture?>()
val soundFiles = HashMap<String, Boolean>()

var mainAnim: KnAnim? = null
var mainStart = 0L
var mainBlend = 0f
var nextSound = 0
var fadingAnim: KnAnim? = null
var fadeStart = 0L
var fadeAt = 0f
var baseStart = 0L
var swingIndex = 0
var holding = false
var lastHeld = ""
var detectedSlim = false
var hitThisSwing = false
var inFirstPerson = false
var lastSwing = 0L
var clickWindow = 0

fun clockNanos(): Long = client.nanos()

fun paths(name: String): Array<String>? {
    for (k in BUILT_IN) {
        if (k[0] == name) return arrayOf("$ROOT/models/${k[1]}.json", "$ROOT/animations/${k[2]}.animation.json", "$ROOT/textures/${k[3]}.png")
    }
    if (name in CUSTOM) return arrayOf("$ROOT/custom/$name/model.json", "$ROOT/custom/$name/animation.json", "$ROOT/custom/$name/texture.png")
    return null
}

fun currentSkin(): KnSkin? = activeName()?.let { skins[it] }

fun loadStep() {
    val wanted = skinMap.values + listOf(swordKnife, axeKnife)
    val name = activeName()?.takeIf { !skins.containsKey(it) } ?: wanted.firstOrNull { it != "None" && !skins.containsKey(it) } ?: return
    val job = pendingLoad?.takeIf { it.name == name } ?: KnLoading(name).also { pendingLoad = it }
    val p = paths(name)
    if (p == null) {
        skins[name] = null
        pendingLoad = null
        return
    }
    try {
        if (job.model == null) {
            job.model = parseModel(assets.text(p[0]) ?: error("missing ${p[0]}"))
            return
        }
        if (job.anims == null) {
            val text = assets.text(p[1])
            job.anims = if (text == null) emptyMap() else parseAnims(text)
            return
        }
        val loaded = KnSkin(job.model!!, job.anims!!, p[2])
        skins[name] = loaded
        textureOf(loaded)
    } catch (ex: Exception) {
        chat.print("CS Knives: could not load $name: ${ex.message}")
        skins[name] = null
    }
    pendingLoad = null
}

val warmUp = LinkedHashSet<String>()
var lastDrawn = 0L

fun textureOf(s: KnSkin): Texture? {
    if (!textureCache.containsKey(s.texture)) textureCache[s.texture] = client.textures().image(s.texture) ?: image(s.texture)
    val tex = textureCache[s.texture]
    if (tex == null || !tex.ready()) {
        warmUp.add(s.texture)
        return null
    }
    warmUp.remove(s.texture)
    return tex
}


val TOOL_TYPES = listOf("sword", "axe")
val TOOL_MATERIALS = listOf("wooden", "stone", "copper", "iron", "golden", "diamond", "netherite")
val SINGLE_ITEMS = listOf("mace")
val ITEM_KEYS: List<String> = TOOL_MATERIALS.flatMap { m -> TOOL_TYPES.map { t -> "${m}_$t" } } + SINGLE_ITEMS

fun skinId(name: String): String = name.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_')

val SKIN_IDS: Map<String, String> = KNIFE_OPTIONS.associateBy { skinId(it) }

val skinMap = LinkedHashMap<String, String>()

fun loadSkinMap() {
    skinMap.clear()
    for (entry in storage.getList("skin_map", emptyList())) {
        val item = entry.substringBefore('=')
        val name = entry.substringAfter('=', "")
        if (normalizeItem(item) == item && name in KNIFE_OPTIONS) skinMap[item] = name
    }
}

fun saveSkinMap() {
    storage.putList("skin_map", skinMap.map { "${it.key}=${it.value}" })
    storage.save()
}

fun normalizeItem(raw: String): String? {
    var p = raw.trim().lowercase().removePrefix("minecraft:")
    if (p.startsWith("gold_")) p = "golden_" + p.removePrefix("gold_")
    if (p.startsWith("wood_")) p = "wooden_" + p.removePrefix("wood_")
    if (p in ITEM_KEYS) return p
    return if (Regex("^[a-z0-9_]+_(sword|axe)$").matches(p)) p else null
}

fun skinFor(id: String): String? {
    val path = id.substringAfter(':')
    val chosen = skinMap[path] ?: when {
        path.endsWith("_sword") -> swordKnife
        path.endsWith("_axe") -> axeKnife
        else -> null
    }
    return chosen?.takeIf { it != "None" }
}

fun activeName(): String? {
    val held = inventory.held()
    return if (held.empty()) null else skinFor(held.id())
}

fun skinCommandAdd(itemArg: String, skinArg: String): String {
    val item = normalizeItem(itemArg) ?: return "Unknown item '$itemArg'. Use a Minecraft name like diamond_sword, netherite_axe or mace."
    val name = SKIN_IDS[skinId(skinArg)] ?: return "Unknown skin '$skinArg'. Use .skin list skins to see them."
    skinMap[item] = name
    saveSkinMap()
    return if (name == "None") "$item now renders normally" else "$item now uses $name"
}

fun skinCommandRemove(itemArg: String): String {
    if (itemArg.trim().lowercase() == "all") {
        skinMap.clear()
        saveSkinMap()
        return "Removed every item skin"
    }
    val item = normalizeItem(itemArg) ?: return "Unknown item '$itemArg'"
    val removed = skinMap.remove(item) ?: return "$item has no skin set"
    saveSkinMap()
    return "Removed $removed from $item"
}

fun skinCommandList(what: String): List<String> {
    if (what.trim().lowercase() == "skins") return listOf("Skins: " + SKIN_IDS.keys.joinToString(", "))
    val defaults = "Defaults from the module: swords ${skinId(swordKnife)}, axes ${skinId(axeKnife)}"
    if (skinMap.isEmpty()) return listOf("No item skins set. Use .skin add <item> <skin>, for example .skin add diamond_sword karambit", defaults)
    return skinMap.map { "${it.key} -> ${skinId(it.value)}" } + defaults
}

fun appliesTo(id: String): Boolean = skinFor(id) != null

fun hasAnim(name: String): Boolean = currentSkin()?.anims?.containsKey(name) == true

fun pickAnim(base: String): String {
    val s = currentSkin() ?: return base
    val options = ArrayList<String>()
    if (s.anims.containsKey(base)) options.add(base)
    var i = 1
    while (s.anims.containsKey("${base}_$i")) {
        options.add("${base}_$i")
        i++
    }
    return if (options.isEmpty()) base else options[kotlin.random.Random.nextInt(options.size)]
}

fun playAnim(name: String, blend: Float) {
    val s = currentSkin() ?: return
    val a = s.anims[name] ?: return
    val t = clockNanos()
    val current = mainAnim
    if (current != null) {
        fadingAnim = current
        fadeStart = t
        fadeAt = kotlin.math.min(current.length, (t - mainStart) / 1e9f)
    }
    mainAnim = a
    mainStart = t
    mainBlend = blend
    nextSound = 0
}

fun equipCheck(id: String): Boolean {
    val s = if (!inventory.held().empty() && appliesTo(id)) currentSkin() else null
    val active = s != null && textureOf(s) != null
    if (active && (!holding || id != lastHeld)) {
        playAnim(pickAnim("draw"), 0f)
        fadingAnim = null
        baseStart = clockNanos()
    }
    holding = active
    lastHeld = id
    return active
}

fun startInspect() {
    if (!holding) return
    playAnim(pickAnim("inspect"), 0.2f)
}

fun startSwing() {
    val t = clockNanos()
    if (t - lastSwing < 80_000_000L) return
    lastSwing = t
    hitThisSwing = false
    val crit = isCrit()
    val name = if (crit && hasAnim("melee_3")) "melee_3" else "melee_" + (swingIndex + 1)
    swingIndex = (swingIndex + 1) % 2
    playAnim(name, 0.12f)
}

fun loopTime(a: KnAnim, elapsed: Long): Float {
    val t = elapsed / 1e9f
    return if (a.length > 0f) t % a.length else 0f
}

fun over(m: KnModel, out: Array<KnPose>, a: KnAnim, t: Float, w: Float) {
    val top = poses(out.size)
    a.apply(m, kotlin.math.min(t, a.length), 1f, top)
    for (i in out.indices) {
        if (!a.moves(m.bones[i].name)) continue
        blendPose(out[i], top[i], w)
    }
}

fun animate(s: KnSkin): Array<KnPose> {
    val m = s.model
    val out = poses(m.bones.size)
    val t = clockNanos()
    s.anims["static_idle"]?.let { it.apply(m, loopTime(it, t - baseStart), 1f, out) }
    val current = mainAnim
    if (current != null && (t - mainStart) / 1e9f > current.length) {
        fadingAnim = current
        fadeStart = t
        fadeAt = current.length
        mainAnim = null
    }
    val fade = fadingAnim
    if (fade != null) {
        val w = 1f - (t - fadeStart) / 1e9f / 0.15f
        if (w <= 0f) fadingAnim = null else over(m, out, fade, fadeAt, w)
    }
    val active = mainAnim
    if (active != null) {
        val time = (t - mainStart) / 1e9f
        val w = if (mainBlend <= 0f) 1f else kotlin.math.min(1f, time / mainBlend)
        over(m, out, active, time, w)
    }
    s.anims["idle"]?.let { it.apply(m, loopTime(it, t - baseStart), 1f, out) }
    return out
}

fun soundPath(name: String): String? {
    for (ext in listOf(".ogg", ".wav")) {
        val path = "$ROOT/sounds/$name$ext"
        if (soundFiles.getOrPut(path) { assets.exists(path) }) return path
    }
    return null
}

val HIT_NORMAL = listOf("knife_hit1", "knife_hit2", "knife_hit3", "knife_hit4")
val HIT_CRIT = listOf("knife_stab")

fun isCrit(): Boolean = !player.onGround() && player.fallDistanceBlocks() > 0.0 && !player.inWater()

fun playHit(crit: Boolean) {
    if (!playSounds || (!inFirstPerson && !thirdPersonSounds)) return
    val own = (if (crit) HIT_CRIT else HIT_NORMAL).mapNotNull { soundPath(it) }
    val level = hitVolume / 100f * (if (crit) 0.65f else 1f)
    if (own.isNotEmpty() && level > 0f) sound.play(own.random(), level, 1f)
}

fun onHit() {
    if (!holding) return
    val crit = isCrit()
    startSwing()
    hitThisSwing = true
    playHit(crit)
}

fun skipCues() {
    val current = mainAnim ?: return
    val t = (clockNanos() - mainStart) / 1e9f
    while (nextSound < current.sounds.size && current.sounds[nextSound].first <= t) nextSound++
}

fun playCues() {
    val current = mainAnim ?: return
    if (!playSounds || volume <= 0f) return
    val t = (clockNanos() - mainStart) / 1e9f
    val cues = current.sounds
    while (nextSound < cues.size && cues[nextSound].first <= t) {
        val effect = cues[nextSound++].second
        val file = effect.substringAfterLast('/').substringAfterLast(':')
        if (hitThisSwing && (file.contains("slash") || file.contains("attack"))) continue
        val path = soundPath(file) ?: continue
        sound.play(path, volume / 100f, 1f)
    }
}

fun buildFirstPerson(s: KnSkin, knifeOut: KnGeo, armOut: KnGeo) {
    val m = s.model
    val anim = animate(s)
    val posed = poseModel(m, anim)
    val base = KnMat().translate(horizontal + 0.1f, height, -distance).scale(-1f, 1f, 1f)
    val cam = m.bone("camera")
    if (cam >= 0) {
        val c = anim[cam]
        base.rotX(rad(c.rx)).rotY(rad(-c.ry)).rotZ(rad(c.rz))
    }
    val view = m.bone("idle_view")
    if (view >= 0) {
        val b = m.bones[view]
        val rest = poseModel(m, null)
        base.mul(rest[view].copy().translate(b.px / 16f, b.py / 16f, b.pz / 16f).invert())
    }
    drawModel(m, posed, base, knifeOut)
    val length = armLength / 100f
    val right = m.bone("righthand_pos")
    val left = m.bone("lefthand_pos")
    if (right >= 0) emitArm(base.copy().mul(posed[right]), true, slimArms(), length, armOut)
    if (left >= 0 && inventory.offhand().empty()) emitArm(base.copy().mul(posed[left]), false, slimArms(), length, armOut)
}

class KnV(val x: Float, val y: Float, val z: Float) {
    operator fun plus(o: KnV) = KnV(x + o.x, y + o.y, z + o.z)
    operator fun minus(o: KnV) = KnV(x - o.x, y - o.y, z - o.z)
    operator fun times(k: Float) = KnV(x * k, y * k, z * k)
    fun dot(o: KnV): Float = x * o.x + y * o.y + z * o.z
    fun cross(o: KnV) = KnV(y * o.z - z * o.y, z * o.x - x * o.z, x * o.y - y * o.x)
    fun length(): Float = kotlin.math.sqrt(dot(this))
    fun unit(): KnV {
        val l = length()
        return if (l < 1e-6f) this else this * (1f / l)
    }
}

fun kv(v: Vec): KnV = KnV(v.x().toFloat(), v.y().toFloat(), v.z().toFloat())

val IDENTITY = KnMat()

fun slimArms(): Boolean = armWidth == "Slim"

class KnCuboid(val corners: List<KnV>, val center: KnV) {
    fun edges(): List<KnV> = listOf(corners[1] - corners[0], corners[3] - corners[0], corners[4] - corners[0])
}

class KnRig(val parts: Map<String, KnCuboid>, val frames: Map<String, Array<KnV>>)

fun snapFrame(approx: Array<KnV>, edges: List<KnV>): Array<KnV> {
    val used = BooleanArray(3)
    val out = arrayOfNulls<KnV>(3)
    repeat(3) {
        var bi = -1
        var bj = -1
        var best = -1f
        for (i in 0..2) {
            if (out[i] != null) continue
            for (j in 0..2) {
                if (used[j]) continue
                val d = kotlin.math.abs(edges[j].unit().dot(approx[i]))
                if (d > best) {
                    best = d
                    bi = i
                    bj = j
                }
            }
        }
        used[bj] = true
        val e = edges[bj].unit()
        out[bi] = if (e.dot(approx[bi]) < 0f) e * -1f else e
    }
    val x = out[0]!!
    val y = out[1]!!
    return arrayOf(x, y, x.cross(y))
}

fun limbAxis(c: KnCuboid, head: KnV): KnV {
    val longest = c.edges().maxByOrNull { it.length() }!!
    val y = longest.unit()
    val half = longest.length() / 2f
    val endA = c.center + y * half
    val endB = c.center - y * half
    return if ((endA - head).length() >= (endB - head).length()) y else y * -1f
}

fun captureRig(me: Entity): KnRig? {
    val model = world.captureModel(me) ?: return null
    val parts = HashMap<String, KnCuboid>()
    for (c in model.cuboids()) {
        if (c.index() != 0) continue
        val cs = c.corners()
        if (cs.size < 8) continue
        parts[c.part()] = KnCuboid(cs.map { kv(it) }, kv(c.center()))
    }
    val body = parts["body"] ?: return null
    val head = parts["head"]
    val headCenter = head?.center ?: (body.center + KnV(0f, 0.6f, 0f))
    val frames = HashMap<String, Array<KnV>>()
    val sorted = body.edges().sortedBy { it.length() }
    var by = sorted[2].unit()
    if (by.dot(body.center - headCenter) < 0f) by = by * -1f
    var bx = sorted[1].unit()
    val leftArm = parts["left_arm"]
    val rightArm = parts["right_arm"]
    val sideHint = when {
        leftArm != null -> leftArm.center - body.center
        rightArm != null -> body.center - rightArm.center
        else -> bx
    }
    if (bx.dot(sideHint) < 0f) bx = bx * -1f
    frames["body"] = arrayOf(bx, by, bx.cross(by))
    if (head != null) {
        val yaw = rad(player.yaw())
        val pitch = rad(player.pitch())
        val forward = KnV(-kotlin.math.sin(yaw) * kotlin.math.cos(pitch), -kotlin.math.sin(pitch), kotlin.math.cos(yaw) * kotlin.math.cos(pitch))
        val hz = forward * -1f
        val hx = KnV(kotlin.math.cos(yaw), 0f, kotlin.math.sin(yaw))
        frames["head"] = snapFrame(arrayOf(hx, hz.cross(hx), hz), head.edges())
    }
    for (limb in listOf("right_arm", "left_arm", "right_leg", "left_leg")) {
        val c = parts[limb] ?: continue
        val y = limbAxis(c, headCenter)
        frames[limb] = snapFrame(arrayOf(bx, y, bx.cross(y)), c.edges())
    }
    if (rightArm != null) {
        val f = frames["right_arm"]!!
        val e = rightArm.edges()
        val w = e.maxByOrNull { kotlin.math.abs(it.unit().dot(f[0])) }!!.length()
        val d = e.maxByOrNull { kotlin.math.abs(it.unit().dot(f[2])) }!!.length()
        if (d > 1e-5f) detectedSlim = w / d < 0.875f
    }
    return KnRig(parts, frames)
}

fun handFrame(rig: KnRig, camera: Vec): KnMat? {
    val arm = rig.parts["right_arm"] ?: return null
    val f = rig.frames["right_arm"] ?: return null
    val x = f[0]
    val y = f[1]
    val z = f[2]
    val longest = arm.edges().maxByOrNull { it.length() }!!
    val scale = longest.length() / (12f / 16f)
    if (scale < 1e-4f) return null
    val width = arm.edges().maxByOrNull { kotlin.math.abs(it.unit().dot(x)) }!!.length() / scale * 16f
    val slim = width < 3.5f
    val local = KnV(if (slim) -0.5f / 16f else -1f / 16f, 4f / 16f, 0f)
    var pivot = arm.center - (x * local.x + y * local.y + z * local.z) * scale
    if (slim) pivot = pivot + x * (0.5f / 16f * scale)
    val rel = pivot - kv(camera)
    return KnMat(
        floatArrayOf(
            x.x * scale, x.y * scale, x.z * scale, 0f,
            y.x * scale, y.y * scale, y.z * scale, 0f,
            z.x * scale, z.y * scale, z.z * scale, 0f,
            rel.x, rel.y, rel.z, 1f,
        ),
    )
}

val SKIN_UV: Map<String, IntArray> = mapOf(
    "head" to intArrayOf(0, 0, 8, 8, 8),
    "head/hat" to intArrayOf(32, 0, 8, 8, 8),
    "body" to intArrayOf(16, 16, 8, 12, 4),
    "body/jacket" to intArrayOf(16, 32, 8, 12, 4),
    "right_arm" to intArrayOf(40, 16, 4, 12, 4),
    "right_arm/right_sleeve" to intArrayOf(40, 32, 4, 12, 4),
    "left_arm" to intArrayOf(32, 48, 4, 12, 4),
    "left_arm/left_sleeve" to intArrayOf(48, 48, 4, 12, 4),
    "right_leg" to intArrayOf(0, 16, 4, 12, 4),
    "right_leg/right_pants" to intArrayOf(0, 32, 4, 12, 4),
    "left_leg" to intArrayOf(16, 48, 4, 12, 4),
    "left_leg/left_pants" to intArrayOf(0, 48, 4, 12, 4),
)

fun skinFace(out: KnGeo, a: KnV, b: KnV, c: KnV, d: KnV, u1: Float, v1: Float, u2: Float, v2: Float, n: KnV, texW: Float = 64f, texH: Float = 64f) {
    val su = 1f / texW
    val sv = 1f / texH
    out.face(-1)
    out.vertex(IDENTITY, a.x, a.y, a.z, u2 * su, v1 * sv, n.x, n.y, n.z)
    out.vertex(IDENTITY, b.x, b.y, b.z, u1 * su, v1 * sv, n.x, n.y, n.z)
    out.vertex(IDENTITY, c.x, c.y, c.z, u1 * su, v2 * sv, n.x, n.y, n.z)
    out.vertex(IDENTITY, d.x, d.y, d.z, u2 * su, v2 * sv, n.x, n.y, n.z)
}

fun emitSkinCuboid(c: KnCuboid, f: Array<KnV>, uv: IntArray, slim: Boolean, cam: KnV, out: KnGeo) {
    val byKey = arrayOfNulls<KnV>(8)
    for (corner in c.corners) {
        val r = corner - c.center
        val key = (if (r.dot(f[0]) > 0f) 1 else 0) or (if (r.dot(f[1]) > 0f) 2 else 0) or (if (r.dot(f[2]) > 0f) 4 else 0)
        byKey[key] = corner - cam
    }
    if (byKey.any { it == null }) return
    val v0 = byKey[0]!!
    val v1 = byKey[1]!!
    val v2 = byKey[3]!!
    val v3 = byKey[2]!!
    val v4 = byKey[4]!!
    val v5 = byKey[5]!!
    val v6 = byKey[7]!!
    val v7 = byKey[6]!!
    val tu = uv[0].toFloat()
    val tv = uv[1].toFloat()
    val w = if (slim && uv[2] == 4 && uv[3] == 12 && (uv[0] == 40 || uv[0] == 32 || uv[0] == 48)) 3f else uv[2].toFloat()
    val h = uv[3].toFloat()
    val d = uv[4].toFloat()
    val f3 = tu
    val f4 = tu + d
    val f5 = tu + d + w
    val f6 = tu + d + w + w
    val f10 = tu + d + w + d
    val f11 = tu + d + w + d + w
    val f7 = tv
    val f8 = tv + d
    val f9 = tv + d + h
    val x = f[0]
    val y = f[1]
    val z = f[2]
    skinFace(out, v5, v4, v0, v1, f4, f7, f5, f8, y * -1f)
    skinFace(out, v2, v3, v7, v6, f5, f8, f6, f7, y)
    skinFace(out, v0, v4, v7, v3, f3, f8, f4, f9, x * -1f)
    skinFace(out, v1, v0, v3, v2, f4, f8, f5, f9, z * -1f)
    skinFace(out, v5, v1, v2, v6, f5, f8, f10, f9, x)
    skinFace(out, v4, v5, v6, v7, f10, f8, f11, f9, z)
}

fun buildPlayer(rig: KnRig, camera: Vec, out: KnGeo) {
    val cam = kv(camera)
    val slim = slimArms()
    for ((path, c) in rig.parts) {
        val uv = SKIN_UV[path] ?: continue
        val f = rig.frames[path.substringBefore('/')] ?: continue
        emitSkinCuboid(c, f, uv, slim, cam, out)
    }
}

fun buildThirdPerson(s: KnSkin, frame: KnMat, out: KnGeo) {
    val m = s.model
    val right = m.bone("righthand_pos")
    if (right < 0) return
    val anim = poses(m.bones.size)
    s.anims["static_idle"]?.apply(m, 0f, 1f, anim)
    val posed = poseModel(m, anim)
    val base = frame.copy().translate(5f / 16f, -10f / 16f, 0f).scale(-1f, 1f, 1f).mul(posed[right].copy().invert())
    drawModel(m, posed, base, out)
}

fun selfEntity(): Entity? = world.entitiesNear(player.position(), 4.0, filters.self()).firstOrNull()

fun firstPersonView(camera: Vec, me: Entity?): Boolean {
    val eyeHeight = player.eyePosition().y() - player.position().y()
    val eye = me?.renderPosition()?.add(0.0, eyeHeight, 0.0) ?: player.eyePosition()
    return eye.distanceTo(camera) < 0.35
}

val FRAGMENT = """
    #version 330
    uniform sampler2D u_tex;
    in vec2 in_uv;
    in vec4 in_color;
    out vec4 out_color;
    void main() {
        vec4 c = texture(u_tex, in_uv);
        if (c.a < 0.1) discard;
        out_color = vec4(c.rgb * in_color.rgb, c.a);
    }
""".trimIndent()

val texFormat = gpu.format(VertexAttribute.floats(3), VertexAttribute.floats(2), VertexAttribute.color())

class KnPass(val shader: Shader, val write: (KnGeo, KnCtx, Int) -> Boolean, val draw: () -> Unit)

var knifePass: KnPass? = null
var skinPass: KnPass? = null
var gpuFrames = 0
var gpuError: String? = null

fun makePass(name: String): KnPass {
    val sh = shader(name, FRAGMENT)
    val mesh = gpu.indexedMesh(texFormat)
    val type = gpu.renderType(gpu.pipeline(sh, DrawMode.TRIANGLES, BlendMode.ALPHA, DepthMode.TEST_AND_WRITE), mesh)
    val write: (KnGeo, KnCtx, Int) -> Boolean = { g, c, tint ->
        val verts = mesh.verts()
        if (verts.vertexCount() > 0) {
            false
        } else {
            val idx = mesh.idx()
            val p = FloatArray(3)
            val d = g.data
            for (q in 0 until g.quads) {
                val o = q * 32
                if (!facing(c, d, o)) continue
                val color = shade(tint, d[o + 5], d[o + 6], d[o + 7])
                var first = 0
                for (k in 0..3) {
                    val i = o + k * 8
                    relPoint(c, d[i], d[i + 1], d[i + 2], p)
                    val index = verts.putVec3(p[0], p[1], p[2]).putVec2(d[i + 3], d[i + 4]).putColor(color).next()
                    if (k == 0) first = index
                }
                idx?.putQuad(first, first + 1, first + 2, first + 3)
            }
            true
        }
    }
    return KnPass(sh, write, { type.draw() })
}

fun useGpu(): Boolean = gpuError == null

fun gpuReady(): Boolean = useGpu() && gpuFrames >= 3

fun checkPass(p: KnPass?): Boolean {
    if (p == null) return true
    val err = p.shader.error()
    if (err != null && err.isNotBlank()) {
        gpuError = err
        chat.print("CS Knives: knife shader failed: $err")
        return false
    }
    return true
}

val skinHandles = HashMap<String, Texture?>()

fun armTexture(): Texture? {
    val game = player.skinTexture()
    if (game == null) {
        return null
    }
    val name = game.name()
    if (!skinHandles.containsKey(name)) skinHandles[name] = texture(name)
    val byName = skinHandles[name]
    if (byName != null && byName.ready()) {
        return byName
    }
    return game.takeIf { it.ready() }
}

fun drawTextured(c: KnCtx, tex: Texture?, view: FloatArray, proj: FloatArray): Boolean {
    if (knifePass == null) knifePass = makePass("cs_knife_tex")
    if (skinPass == null) skinPass = makePass("cs_knife_skin")
    if (!checkPass(knifePass) || !checkPass(skinPass)) return false
    val kp = knifePass!!
    val sp = skinPass!!
    if (tex != null && knifeGeo.quads > 0) {
        if (!kp.write(knifeGeo, c, 0xFFFFFFFF.toInt())) {
            gpuError = "the textured draw never ran"
            chat.print("CS Knives: knife draw did not run (shader: ${kp.shader.error() ?: "no error"})")
            return false
        }
        kp.shader.set("u_tex", tex, TextureFilter.NEAREST, TextureWrap.CLAMP)
        kp.shader.setMat4("u_view", view)
        kp.shader.setMat4("u_projection", proj)
        kp.draw()
    }
    val skinTex = armTexture()
    if (skinTex != null && armGeo.quads > 0) {
        if (!sp.write(armGeo, c, 0xFFFFFFFF.toInt())) {
            gpuError = "the skin draw never ran"
            return false
        }
        sp.shader.set("u_tex", skinTex, TextureFilter.NEAREST, TextureWrap.CLAMP)
        sp.shader.setMat4("u_view", view)
        sp.shader.setMat4("u_projection", proj)
        sp.draw()
    }
    for (k in 0..3) {
        val geo = armorGeo[k]
        val atex = armorTex[k] ?: continue
        if (geo.quads == 0) continue
        if (armorPasses[k] == null) armorPasses[k] = makePass("cs_knife_armor$k")
        val ap = armorPasses[k]!!
        if (!checkPass(ap)) return false
        if (!ap.write(geo, c, armorTint[k])) {
            gpuError = "the armor draw never ran"
            return false
        }
        ap.shader.set("u_tex", atex, TextureFilter.NEAREST, TextureWrap.CLAMP)
        ap.shader.setMat4("u_view", view)
        ap.shader.setMat4("u_projection", proj)
        ap.draw()
    }
    gpuFrames++
    return true
}

val armorGeo = Array(4) { KnGeo() }
val armorTex = arrayOfNulls<Texture>(4)
val armorTint = IntArray(4) { 0xFFFFFFFF.toInt() }
val armorPasses = arrayOfNulls<KnPass>(4)
val resourceHandles = HashMap<String, Texture?>()
val resourceWarm = LinkedHashSet<String>()

fun resourceTexture(id: String): Texture? {
    if (!resourceHandles.containsKey(id)) resourceHandles[id] = texture(id)
    val t = resourceHandles[id]
    if (t == null) return null
    if (!t.ready()) {
        resourceWarm.add(id)
        return null
    }
    resourceWarm.remove(id)
    return t
}

fun armorMaterial(id: String): String? {
    val p = id.substringAfter(':')
    if (p == "turtle_helmet") return "turtle_scute"
    return when (val m = p.substringBeforeLast('_')) {
        "leather", "chainmail", "iron", "diamond", "netherite", "copper" -> m
        "golden" -> "gold"
        else -> null
    }
}

fun armorTexture(material: String, legs: Boolean): Texture? {
    val layer = if (legs) "humanoid_leggings" else "humanoid"
    val modern = resourceTexture("minecraft:textures/entity/equipment/$layer/$material.png")
    if (modern != null) return modern
    val old = if (material == "turtle_scute") "turtle" else material
    return resourceTexture("minecraft:textures/models/armor/${old}_layer_${if (legs) 2 else 1}.png")
}

fun emitJavaBox(center: KnV, f: Array<KnV>, w: Float, h: Float, d: Float, grow: Float, scale: Float, u: Float, v: Float, texW: Float, texH: Float, mirror: Boolean, cam: KnV, out: KnGeo) {
    val x = if (mirror) f[0] * -1f else f[0]
    val y = f[1]
    val z = f[2]
    val hx = (w / 2f + grow) / 16f * scale
    val hy = (h / 2f + grow) / 16f * scale
    val hz = (d / 2f + grow) / 16f * scale
    val c = center - cam
    fun corner(sx: Float, sy: Float, sz: Float): KnV = c + x * (sx * hx) + y * (sy * hy) + z * (sz * hz)
    val v0 = corner(-1f, -1f, -1f)
    val v1 = corner(1f, -1f, -1f)
    val v2 = corner(1f, 1f, -1f)
    val v3 = corner(-1f, 1f, -1f)
    val v4 = corner(-1f, -1f, 1f)
    val v5 = corner(1f, -1f, 1f)
    val v6 = corner(1f, 1f, 1f)
    val v7 = corner(-1f, 1f, 1f)
    val f3 = u
    val f4 = u + d
    val f5 = u + d + w
    val f6 = u + d + w + w
    val f10 = u + d + w + d
    val f11 = u + d + w + d + w
    val f7 = v
    val f8 = v + d
    val f9 = v + d + h
    skinFace(out, v5, v4, v0, v1, f4, f7, f5, f8, y * -1f, texW, texH)
    skinFace(out, v2, v3, v7, v6, f5, f8, f6, f7, y, texW, texH)
    skinFace(out, v0, v4, v7, v3, f3, f8, f4, f9, x * -1f, texW, texH)
    skinFace(out, v1, v0, v3, v2, f4, f8, f5, f9, z * -1f, texW, texH)
    skinFace(out, v5, v1, v2, v6, f5, f8, f10, f9, x, texW, texH)
    skinFace(out, v4, v5, v6, v7, f10, f8, f11, f9, z, texW, texH)
}

fun limbScale(c: KnCuboid): Float = (c.edges().maxByOrNull { it.length() }!!.length() / (12f / 16f))

fun buildArmor(rig: KnRig, camera: Vec): Boolean {
    val cam = kv(camera)
    val slots = listOf(ArmorSlot.HELMET, ArmorSlot.CHESTPLATE, ArmorSlot.LEGGINGS, ArmorSlot.BOOTS)
    var ready = true
    for (k in 0..3) {
        armorGeo[k].clear()
        armorTex[k] = null
        val item = inventory.armor(slots[k])
        if (item.empty()) continue
        val material = armorMaterial(item.id()) ?: continue
        val tex = armorTexture(material, k == 2)
        if (tex == null) {
            ready = false
            continue
        }
        armorTex[k] = tex
        armorTint[k] = if (material == "leather") 0xFFA06540.toInt() else 0xFFFFFFFF.toInt()
        val geo = armorGeo[k]
        val grow = if (k == 2) 0.5f else 1f
        val body = rig.parts["body"]
        val scale = rig.parts["right_leg"]?.let { limbScale(it) } ?: rig.parts["right_arm"]?.let { limbScale(it) } ?: 0.9375f
        when (k) {
            0 -> {
                val head = rig.parts["head"] ?: continue
                val f = rig.frames["head"] ?: continue
                emitJavaBox(head.center, f, 8f, 8f, 8f, grow, scale, 0f, 0f, 64f, 32f, false, cam, geo)
                emitJavaBox(head.center, f, 8f, 8f, 8f, grow + 0.5f, scale, 32f, 0f, 64f, 32f, false, cam, geo)
            }
            1 -> {
                val bf = rig.frames["body"]
                if (body != null && bf != null) emitJavaBox(body.center, bf, 8f, 12f, 4f, grow, scale, 16f, 16f, 64f, 32f, false, cam, geo)
                for ((name, right) in listOf("right_arm" to true, "left_arm" to false)) {
                    val arm = rig.parts[name] ?: continue
                    val f = rig.frames[name] ?: continue
                    val e = arm.edges()
                    val w = e.maxByOrNull { kotlin.math.abs(it.unit().dot(f[0])) }!!.length() / scale * 16f
                    val shift = if (w < 3.5f) (if (right) -0.5f else 0.5f) / 16f * scale else 0f
                    emitJavaBox(arm.center + f[0] * shift, f, 4f, 12f, 4f, grow, scale, 40f, 16f, 64f, 32f, !right, cam, geo)
                }
            }
            else -> {
                if (k == 2) {
                    val bf = rig.frames["body"]
                    if (body != null && bf != null) emitJavaBox(body.center, bf, 8f, 12f, 4f, grow, scale, 16f, 16f, 64f, 32f, false, cam, geo)
                }
                for ((name, right) in listOf("right_leg" to true, "left_leg" to false)) {
                    val leg = rig.parts[name] ?: continue
                    val f = rig.frames[name] ?: continue
                    emitJavaBox(leg.center, f, 4f, 12f, 4f, grow, scale, 0f, 16f, 64f, 32f, !right, cam, geo)
                }
            }
        }
    }
    return ready
}

val knifeGeo = KnGeo()
val armGeo = KnGeo()
var wantHidden = false
var hiddenSelf: Entity? = null

fun shade(color: Int, nx: Float, ny: Float, nz: Float): Int {
    val l1 = kotlin.math.abs(nx * 0.16f + ny * 0.8f - nz * 0.56f)
    val l2 = kotlin.math.abs(-nx * 0.16f + ny * 0.8f + nz * 0.56f)
    val k = kotlin.math.min(1f, 0.55f + 0.3f * l1 + 0.15f * l2) * (brightness / 100f)
    val r = (((color shr 16) and 255) * k).toInt().coerceIn(0, 255)
    val g = (((color shr 8) and 255) * k).toInt().coerceIn(0, 255)
    val b = ((color and 255) * k).toInt().coerceIn(0, 255)
    return (0xFF shl 24) or (r shl 16) or (g shl 8) or b
}

fun perspective70(aspect: Float): KnMat {
    val f = 1f / kotlin.math.tan(rad(35f))
    val near = 0.05f
    val far = 1000f
    return KnMat(floatArrayOf(f / aspect, 0f, 0f, 0f, 0f, f, 0f, 0f, 0f, 0f, (far + near) / (near - far), -1f, 0f, 0f, 2f * far * near / (near - far), 0f))
}

class KnCtx(val m: KnMat?, val shrink: Float, val cam: Vec, val view: FloatArray)

fun makeCtx(first: Boolean, cam: Vec, view: FloatArray, proj: FloatArray): KnCtx {
    if (!first) return KnCtx(null, 1f, cam, view)
    var nearest = Float.MAX_VALUE
    for (geo in listOf(knifeGeo, armGeo)) {
        var k = 0
        while (k < geo.size) {
            val z = -geo.data[k + 2]
            if (z > 0.001f && z < nearest) nearest = z
            k += 8
        }
    }
    val shrink = if (nearest < Float.MAX_VALUE) (0.07f / nearest).coerceIn(0.02f, 1f) else 1f
    val aspect = if (proj[0] != 0f) proj[5] / proj[0] else 16f / 9f
    val pv = KnMat(proj.copyOf()).mul(KnMat(view.copyOf())).invert()
    return KnCtx(pv.mul(perspective70(aspect)), shrink, cam, view)
}

fun relPoint(c: KnCtx, x: Float, y: Float, z: Float, out: FloatArray) {
    val m = c.m
    if (m == null) {
        out[0] = x
        out[1] = y
        out[2] = z
        return
    }
    val px = x * c.shrink
    val py = y * c.shrink
    val pz = z * c.shrink
    val a = m.m
    val wx = a[0] * px + a[4] * py + a[8] * pz + a[12]
    val wy = a[1] * px + a[5] * py + a[9] * pz + a[13]
    val wz = a[2] * px + a[6] * py + a[10] * pz + a[14]
    val ww = a[3] * px + a[7] * py + a[11] * pz + a[15]
    val inv = if (ww != 0f) 1f / ww else 1f
    out[0] = wx * inv
    out[1] = wy * inv
    out[2] = wz * inv
}

fun facing(c: KnCtx, d: FloatArray, o: Int): Boolean {
    val cx = (d[o] + d[o + 16]) * 0.5f
    val cy = (d[o + 1] + d[o + 17]) * 0.5f
    val cz = (d[o + 2] + d[o + 18]) * 0.5f
    return d[o + 5] * cx + d[o + 6] * cy + d[o + 7] * cz < 0f
}

fun viewNormal(c: KnCtx, d: FloatArray, o: Int, out: FloatArray) {
    if (c.m != null) {
        out[0] = d[o + 5]
        out[1] = d[o + 6]
        out[2] = d[o + 7]
        return
    }
    val v = c.view
    out[0] = v[0] * d[o + 5] + v[4] * d[o + 6] + v[8] * d[o + 7]
    out[1] = v[1] * d[o + 5] + v[5] * d[o + 6] + v[9] * d[o + 7]
    out[2] = v[2] * d[o + 5] + v[6] * d[o + 6] + v[10] * d[o + 7]
}

fun renderKnife(e: Render3DEvent) {
    for (g in armorGeo) g.clear()
    val held = inventory.held()
    if (held.empty() || !appliesTo(held.id())) return
    val s = currentSkin() ?: return
    val tex = textureOf(s) ?: return
    if (!useGpu()) return
    val me = selfEntity()
    val first = firstPersonView(e.camera(), me)
    inFirstPerson = first
    if (!first) {
        if (thirdPersonSounds) playCues() else skipCues()
    }
    knifeGeo.clear()
    armGeo.clear()
    if (first) {
        equipCheck(held.id())
        buildFirstPerson(s, knifeGeo, armGeo)
        playCues()
    } else if (thirdPerson == "Replace sword" && me != null) {
        val rig = captureRig(me) ?: return
        val hand = handFrame(rig, e.camera()) ?: return
        buildThirdPerson(s, hand, knifeGeo)
        if (gpuReady() && armTexture() != null && buildArmor(rig, e.camera())) {
            wantHidden = true
            if (!world.entityHidden(me)) world.hideEntity(me)
            hiddenSelf = me
            buildPlayer(rig, e.camera(), armGeo)
        } else {
            for (g in armorGeo) g.clear()
        }
    } else {
        return
    }
    val view = e.viewMatrix()
    val proj = e.projectionMatrix()
    val c = makeCtx(first, e.camera(), view, proj)
    if (drawTextured(c, tex, view, proj)) {
        lastDrawn = clockNanos()
    }
}

fun syncHidden() {
    val h = hiddenSelf ?: return
    if (wantHidden) return
    try {
        if (world.entityHidden(h)) world.showEntity(h)
    } catch (ex: Exception) {
    }
    hiddenSelf = null
}

val reported = HashSet<String>()

fun fail(ex: Exception) {
    val text = ex.toString()
    if (reported.add(text)) chat.print("CS Knives error: $text")
}

fun knifeActive(): Boolean {
    val held = inventory.held()
    return !held.empty() && appliesTo(held.id()) && clockNanos() - lastDrawn < 250_000_000L
}

fun espShaderOnSelf(): Boolean {
    val esp = client.modules().find("EntityESP") ?: return false
    if (!esp.enabled()) return false
    var shader = false
    var self = false
    for (setting in esp.settings()) {
        val ref = setting.id()
        try {
            val sel = esp.selectable(ref)
            if (sel.options().any { it.equals("Shader", true) } && sel.selected("Shader")) shader = true
            if (sel.options().any { it.equals("Self", true) } && sel.selected("Self")) self = true
        } catch (ex: Exception) {
        }
        try {
            val combo = esp.combo(ref)
            if (combo.options().any { it.equals("Shader", true) } && combo.has("Shader")) shader = true
            if (combo.options().any { it.equals("Self", true) } && combo.has("Self")) self = true
        } catch (ex: Exception) {
        }
        try {
            val box = esp.checkBox(ref)
            val name = setting.name().lowercase()
            if (box.value() && name.contains("self")) self = true
            if (box.value() && name.contains("shader")) shader = true
        } catch (ex: Exception) {
        }
    }
    return shader && self
}

fun firstLoadThirdPerson() {
    if (storage.getBoolean("third_person_checked", false)) return
    thirdPerson = if (espShaderOnSelf()) "Off" else "Replace sword"
    storage.put("third_person_checked", true)
    storage.save()
}

fun resetAnim() {
    if (!holding) return
    val current = mainAnim ?: return
    val t = clockNanos()
    fadingAnim = current
    fadeStart = t
    fadeAt = kotlin.math.min(current.length, (t - mainStart) / 1e9f)
    mainAnim = null
}

fun warmTextures(e: Render2DEvent) {
    if (warmUp.isEmpty() && resourceWarm.isEmpty()) return
    val r = e.render()
    for (path in warmUp.toList()) {
        if (textureCache[path]?.ready() == true) warmUp.remove(path) else r.image(path, 0f, 0f, 1f, 1f)
    }
    for (id in resourceWarm.toList()) r.texture(id, 0f, 0f, 1f, 1f)
}

loadSkinMap()

command("skin") {
    usage("<add|remove|list> <item> <skin>")
    sub("add") {
        usage("<item> <skin>")
        completes(0, *ITEM_KEYS.toTypedArray())
        completes(1, *SKIN_IDS.keys.toTypedArray())
        runs { reply(skinCommandAdd(argOr(0, ""), argOr(1, ""))) }
    }
    sub("remove") {
        usage("<item|all>")
        completes(0, *(listOf("all") + ITEM_KEYS).toTypedArray())
        runs { reply(skinCommandRemove(argOr(0, ""))) }
    }
    sub("list") {
        completes(0, "skins")
        runs { for (line in skinCommandList(argOr(0, ""))) reply(line) }
    }
}

hotkey("Inspect key", Key.Y) { startInspect() }

hotkey("Reset key", Key.UNKNOWN) { resetAnim() }

onEnable {
    holding = false
    mainAnim = null
    fadingAnim = null
}

on<ClientTickEvent> {
    try {
        firstLoadThirdPerson()
    } catch (ex: Exception) {
        fail(ex)
    }
    loadStep()
    equipCheck(inventory.held().id())
    if (currentSkin() == null) return@on
    if (clickWindow > 0) {
        clickWindow--
        if (holding && player.swinging()) {
            clickWindow = 0
            startSwing()
        }
    }
}

on<KeyEvent> { e ->
    if (e.key() == Key.MOUSE_1 && e.pressed()) clickWindow = 2
}

on<AttackEvent> {
    onHit()
}

on<RenderItemEvent> { e ->
    if (e.arm() == Arm.RIGHT && knifeActive()) e.scale(0.0001f, 0.0001f, 0.0001f)
}

on<Render3DEvent> { e ->
    wantHidden = false
    try {
        renderKnife(e)
    } catch (ex: Exception) {
        fail(ex)
    }
    try {
        syncHidden()
    } catch (ex: Exception) {
        fail(ex)
    }
}

on<Render2DEvent> { e -> warmTextures(e) }

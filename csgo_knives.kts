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

val CHAMS_STYLES: Array<String> = arrayOf(
    "Flat", "Tinted", "Gradient", "Rainbow", "Glass", "Chrome", "Liquid", "Galaxy", "Void", "Plasma",
    "Hologram", "Fire", "Electric", "Crystal", "Matrix", "Wireframe", "Ghost", "Toon", "Topographic",
)

val FINISH_IDS: Map<String, Int> = mapOf(
    "Karambit | Obsidian" to 3, "Butterfly | Emerald" to 2, "M9 Bayonet | Amethyst" to 2, "M9 Bayonet | Autotronic" to 4,
    "M9 Bayonet | Emerald" to 2, "M9 Bayonet | Sapphire" to 2, "Bayonet | Autotronic" to 4, "Stiletto | Sapphire" to 2,
    "Stiletto | Tiger tooth" to 4,
)

var playSounds = true
var volume = 25f
var hitVolume = 10f
var thirdPersonSounds = true
var horizontal = 0f
var height = 0f
var distance = 0f
var showArms = true
var armLength = 100f
var armWidth = "Wide"
var drawThirdPerson = true
var performanceMode = false
var chamsHand = false
var handStyle = "Hologram"
var handColor = 0xFF8A5CF6.toInt()
var handOpacity = 100f
var handSpeed = 100f
var handShader = false
var shaderColor = 0xFF4FA8FF.toInt()
var shaderGlow = 50f
var shaderOutline = true
var shaderTrail = 0.25f
var inspectKey: Key = Key.Y
var resetKey: Key = Key.UNKNOWN
var menuColorMode = "Nursultan"
var menuBase = 0xFF8A5CF6.toInt()
var menuText = 0xFFF2F2F2.toInt()
var menuSizeMode = "Nursultan"
var iconsFollow = false
var menuSize = "100%"

class KnEntry(
    var knife: String,
    val items: LinkedHashSet<String> = LinkedHashSet(),
    var chams: Boolean = false,
    var style: String = "Matrix",
    var color: Int = 0xFF8A5CF6.toInt(),
    var opacity: Float = 100f,
    var speed: Float = 100f,
    var matchSword: Boolean = false,
    var brightness: Float = 100f,
    var rareDraw: Boolean = true,
    var name: String = "",
) {
    fun encode(): String = listOf(knife, items.joinToString(","), chams, style, color, opacity, speed, matchSword, brightness, rareDraw, name.filter { it != ';' && it != ',' && it >= ' ' }.take(32)).joinToString(";")
}

fun cleanName(raw: String): String = raw.filter { it != ';' && it != ',' && it >= ' ' }.take(32)

fun decodeEntry(raw: String): KnEntry? {
    val p = raw.split(';')
    if (p.size < 10) return null
    val knife = p[0]
    if (knife !in KNIFE_NAMES) return null
    val items = LinkedHashSet(p[1].split(',').filter { it.isNotBlank() })
    return KnEntry(knife, items, p[2] == "true", p[3].takeIf { it in CHAMS_STYLES } ?: "Matrix", p[4].toIntOrNull() ?: 0xFF8A5CF6.toInt(),
        p[5].toFloatOrNull() ?: 100f, p[6].toFloatOrNull() ?: 100f, p[7] == "true", p[8].toFloatOrNull() ?: 100f, p[9] != "false", p.getOrNull(10)?.let { cleanName(it) } ?: "")
}

val entries = ArrayList<KnEntry>()

fun entryFor(id: String): KnEntry? {
    val path = id.substringAfter(':')
    for (e in entries) if (path in e.items) return e
    return null
}

fun keyNamed(name: String): Key = Key.byName(name)

val MENU_SIZES = listOf("125%", "100%", "90%", "80%")

fun loadConfig() {
    playSounds = storage.getBoolean("cfg_sounds", playSounds)
    volume = storage.getDouble("cfg_volume", volume.toDouble()).toFloat()
    hitVolume = storage.getDouble("cfg_hit_volume", hitVolume.toDouble()).toFloat()
    thirdPersonSounds = storage.getBoolean("cfg_tp_sounds", thirdPersonSounds)
    horizontal = storage.getDouble("cfg_horizontal", horizontal.toDouble()).toFloat()
    height = storage.getDouble("cfg_height", height.toDouble()).toFloat()
    distance = storage.getDouble("cfg_distance", distance.toDouble()).toFloat()
    showArms = storage.getBoolean("cfg_arms", showArms)
    armLength = storage.getDouble("cfg_arm_length", armLength.toDouble()).toFloat()
    armWidth = storage.get("cfg_arm_width", armWidth).takeIf { it == "Wide" || it == "Slim" } ?: "Wide"
    drawThirdPerson = storage.getBoolean("cfg_third_person", drawThirdPerson)
    performanceMode = storage.getBoolean("cfg_performance", performanceMode)
    chamsHand = storage.getBoolean("cfg_hand_chams", chamsHand)
    handStyle = storage.get("cfg_hand_style", handStyle).takeIf { it in CHAMS_STYLES } ?: "Hologram"
    handColor = storage.getLong("cfg_hand_color", handColor.toLong()).toInt()
    handOpacity = storage.getDouble("cfg_hand_opacity", handOpacity.toDouble()).toFloat()
    handSpeed = storage.getDouble("cfg_hand_speed", handSpeed.toDouble()).toFloat()
    handShader = storage.getBoolean("cfg_shader", handShader)
    shaderColor = storage.getLong("cfg_shader_color", shaderColor.toLong()).toInt()
    shaderGlow = storage.getDouble("cfg_shader_glow", shaderGlow.toDouble()).toFloat()
    shaderOutline = storage.getBoolean("cfg_shader_outline", shaderOutline)
    shaderTrail = storage.getDouble("cfg_shader_trail", shaderTrail.toDouble()).toFloat()
    inspectKey = keyNamed(storage.get("cfg_inspect_key", "Y"))
    resetKey = keyNamed(storage.get("cfg_reset_key", "UNKNOWN"))
    menuColorMode = storage.get("cfg_menu_color_mode", menuColorMode).takeIf { it == "Nursultan" || it == "Custom" } ?: "Nursultan"
    menuBase = storage.getLong("cfg_menu_base", menuBase.toLong()).toInt()
    menuText = storage.getLong("cfg_menu_text", menuText.toLong()).toInt()
    val storedSize = storage.get("cfg_menu_size", menuSize)
    menuSize = storedSize.takeIf { it in MENU_SIZES } ?: "100%"
    iconsFollow = storage.getBoolean("cfg_icons_accent", iconsFollow)
    menuSizeMode = storage.get("cfg_menu_size_mode", if (storedSize in MENU_SIZES) "Custom" else "Nursultan").takeIf { it == "Nursultan" || it == "Custom" } ?: "Nursultan"
    entries.clear()
    if (storage.has("cfg_entries")) {
        for (raw in storage.getList("cfg_entries")) decodeEntry(raw)?.let { entries.add(it) }
    } else {
        val old = LinkedHashMap<String, KnEntry>()
        for (raw in storage.getList("skin_map", emptyList())) {
            val item = raw.substringBefore('=')
            val name = raw.substringAfter('=', "")
            if (name in KNIFE_NAMES && item.isNotBlank()) old.getOrPut(name) { KnEntry(name) }.items.add(item)
        }
        entries.addAll(old.values)
        val taken = entries.flatMap { it.items }.toSet()
        val swords = REPLACEABLE.filter { it.endsWith("_sword") && it !in taken }
        if (swords.isNotEmpty()) entries.add(0, KnEntry("Butterfly", LinkedHashSet(swords)))
    }
}

fun keyId(k: Key): String = if (k.isUnknown()) "UNKNOWN" else k.name

fun saveConfig() {
    storage.put("cfg_sounds", playSounds)
    storage.put("cfg_volume", volume.toDouble())
    storage.put("cfg_hit_volume", hitVolume.toDouble())
    storage.put("cfg_tp_sounds", thirdPersonSounds)
    storage.put("cfg_horizontal", horizontal.toDouble())
    storage.put("cfg_height", height.toDouble())
    storage.put("cfg_distance", distance.toDouble())
    storage.put("cfg_arms", showArms)
    storage.put("cfg_arm_length", armLength.toDouble())
    storage.put("cfg_arm_width", armWidth)
    storage.put("cfg_third_person", drawThirdPerson)
    storage.put("cfg_performance", performanceMode)
    storage.put("cfg_hand_chams", chamsHand)
    storage.put("cfg_hand_style", handStyle)
    storage.put("cfg_hand_color", handColor.toLong())
    storage.put("cfg_hand_opacity", handOpacity.toDouble())
    storage.put("cfg_hand_speed", handSpeed.toDouble())
    storage.put("cfg_shader", handShader)
    storage.put("cfg_shader_color", shaderColor.toLong())
    storage.put("cfg_shader_glow", shaderGlow.toDouble())
    storage.put("cfg_shader_outline", shaderOutline)
    storage.put("cfg_shader_trail", shaderTrail.toDouble())
    storage.put("cfg_inspect_key", keyId(inspectKey))
    storage.put("cfg_reset_key", keyId(resetKey))
    storage.put("cfg_menu_color_mode", menuColorMode)
    storage.put("cfg_menu_base", menuBase.toLong())
    storage.put("cfg_menu_text", menuText.toLong())
    storage.put("cfg_menu_size", menuSize)
    storage.put("cfg_menu_size_mode", menuSizeMode)
    storage.put("cfg_icons_accent", iconsFollow)
    storage.putList("cfg_entries", entries.map { it.encode() })
    storage.save()
}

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

class KnSink {
    var data = FloatArray(24 * 256)
    var kinds = IntArray(256)
    var nearFrom = IntArray(256)
    var nearTo = IntArray(256)
    var nearList = IntArray(2048)
    var nearCount = 0
    var count = 0
    var kind = 0

    fun clear() {
        count = 0
        nearCount = 0
    }

    fun add(m: KnMat, x0: Float, y0: Float, z0: Float, x1: Float, y1: Float, z1: Float) {
        if ((count + 1) * 24 > data.size) data = data.copyOf(data.size * 2)
        if (count >= kinds.size) {
            kinds = kinds.copyOf(kinds.size * 2)
            nearFrom = nearFrom.copyOf(kinds.size)
            nearTo = nearTo.copyOf(kinds.size)
        }
        kinds[count] = kind
        nearFrom[count] = 0
        nearTo[count] = 0
        val a = m.m
        var o = count * 24
        for (k in 0..7) {
            val x = if (k and 1 == 0) x0 else x1
            val y = if (k and 2 == 0) y0 else y1
            val z = if (k and 4 == 0) z0 else z1
            data[o++] = a[0] * x + a[4] * y + a[8] * z + a[12]
            data[o++] = a[1] * x + a[5] * y + a[9] * z + a[13]
            data[o++] = a[2] * x + a[6] * y + a[10] * z + a[14]
        }
        count++
    }

    fun link(first: Int, near: Array<IntArray>) {
        for (k in near.indices) {
            val e = first + k
            if (e >= count) break
            nearFrom[e] = nearCount
            for (j in near[k]) {
                if (nearCount >= nearList.size) nearList = nearList.copyOf(nearList.size * 2)
                nearList[nearCount++] = first + j
            }
            nearTo[e] = nearCount
        }
    }
}

class KnMask(val w: Int, val h: Int, val bits: BooleanArray) {
    fun at(u: Float, v: Float, texW: Float, texH: Float): Boolean {
        val x = kotlin.math.floor(u / texW * w).toInt()
        val y = kotlin.math.floor(v / texH * h).toInt()
        if (x < 0 || y < 0 || x >= w || y >= h) return false
        return bits[y * w + x]
    }
}

val maskCache = HashMap<String, KnMask?>()

fun maskFor(texture: String): KnMask? = maskCache.getOrPut(texture) {
    try {
        val text = assets.text(texture.removeSuffix(".png") + ".mask")
        if (text == null) {
            null
        } else {
            val lines = text.split('\n')
            val head = lines[0].trim().split(' ')
            val w = head[0].toInt()
            val h = head[1].toInt()
            val bits = BooleanArray(w * h)
            for (y in 0 until h) {
                val line = lines.getOrNull(y + 1)?.trim() ?: continue
                if (line.isEmpty()) continue
                for (run in line.split(',')) {
                    val d = run.indexOf('-')
                    if (d <= 0) continue
                    val x0 = run.substring(0, d).toInt()
                    val x1 = kotlin.math.min(run.substring(d + 1).toInt(), w)
                    for (x in x0 until x1) bits[y * w + x] = true
                }
            }
            KnMask(w, h, bits)
        }
    } catch (ex: Exception) {
        null
    }
}

class KnParts(val boxes: FloatArray, val first: IntArray, val near: Array<IntArray>)

val partCache = HashMap<String, HashMap<KnBone, KnParts>>()

fun faceOpaque(m: KnMask, f: KnFace?, tu: Float, tv: Float, texW: Float, texH: Float): Boolean {
    if (f == null || (f.w == 0f && f.h == 0f)) return false
    return m.at(f.u + tu * f.w, f.v + tv * f.h, texW, texH)
}

fun anyOpaque(m: KnMask, f: KnFace?, texW: Float, texH: Float): Boolean {
    if (f == null || (f.w == 0f && f.h == 0f)) return false
    for (j in 0 until 6) for (i in 0 until 6) if (m.at(f.u + (i + 0.5f) / 6f * f.w, f.v + (j + 0.5f) / 6f * f.h, texW, texH)) return true
    return false
}

fun cubeParts(c: KnCube, m: KnMask?, texW: Float, texH: Float, out: ArrayList<Float>) {
    fun whole() {
        out.add(c.x0); out.add(c.y0); out.add(c.z0); out.add(c.x1); out.add(c.y1); out.add(c.z1)
    }
    if (m == null) return whole()
    val sx = c.x1 - c.x0
    val sy = c.y1 - c.y0
    val sz = c.z1 - c.z0
    val axis = if (sz <= sx && sz <= sy) 2 else if (sx <= sy) 0 else 1
    val fa: KnFace?
    val fb: KnFace?
    when (axis) {
        2 -> { fa = c.north; fb = c.south }
        0 -> { fa = c.east; fb = c.west }
        else -> { fa = c.up; fb = c.down }
    }
    val scale = m.w / texW
    fun cells(f: KnFace?, along: Boolean): Int = if (f == null) 1 else kotlin.math.round(kotlin.math.abs(if (along) f.w else f.h) * scale).toInt()
    val na = kotlin.math.max(cells(fa, true), cells(fb, true)).coerceIn(1, 32)
    val nb = kotlin.math.max(cells(fa, false), cells(fb, false)).coerceIn(1, 32)
    val grid = BooleanArray(na * nb)
    var filled = 0
    for (j in 0 until nb) for (i in 0 until na) {
        val ta = (i + 0.5f) / na
        val tb = (j + 0.5f) / nb
        val hit = when (axis) {
            2 -> faceOpaque(m, fa, ta, 1f - tb, texW, texH) || faceOpaque(m, fb, 1f - ta, 1f - tb, texW, texH)
            0 -> faceOpaque(m, fa, 1f - ta, 1f - tb, texW, texH) || faceOpaque(m, fb, ta, 1f - tb, texW, texH)
            else -> faceOpaque(m, fa, ta, tb, texW, texH) || faceOpaque(m, fb, 1f - ta, tb, texW, texH)
        }
        if (hit) {
            grid[j * na + i] = true
            filled++
        }
    }
    if (filled == na * nb) return whole()
    if (filled == 0) {
        if (listOf(c.north, c.south, c.east, c.west, c.up, c.down).any { anyOpaque(m, it, texW, texH) }) whole()
        return
    }
    val start = out.size
    var rects = 0
    for (j in 0 until nb) {
        var i = 0
        while (i < na) {
            if (!grid[j * na + i]) {
                i++
                continue
            }
            var i1 = i
            while (i1 < na && grid[j * na + i1]) i1++
            var j1 = j + 1
            while (j1 < nb && (i until i1).all { grid[j1 * na + it] }) j1++
            for (y in j until j1) for (x in i until i1) grid[y * na + x] = false
            val a0 = i.toFloat() / na
            val a1 = i1.toFloat() / na
            val b0 = j.toFloat() / nb
            val b1 = j1.toFloat() / nb
            when (axis) {
                2 -> { out.add(c.x0 + sx * a0); out.add(c.y0 + sy * b0); out.add(c.z0); out.add(c.x0 + sx * a1); out.add(c.y0 + sy * b1); out.add(c.z1) }
                0 -> { out.add(c.x0); out.add(c.y0 + sy * b0); out.add(c.z0 + sz * a0); out.add(c.x1); out.add(c.y0 + sy * b1); out.add(c.z0 + sz * a1) }
                else -> { out.add(c.x0 + sx * a0); out.add(c.y0); out.add(c.z0 + sz * b0); out.add(c.x0 + sx * a1); out.add(c.y1); out.add(c.z0 + sz * b1) }
            }
            rects++
            i = i1
        }
    }
    if (rects > 48) {
        while (out.size > start) out.removeAt(out.size - 1)
        whole()
    }
}

fun cubeMatrix(at: KnMat, c: KnCube): KnMat {
    if (c.rx == 0f && c.ry == 0f && c.rz == 0f) return at
    val s = 1f / 16f
    val mat = at.copy().translate(c.px * s, c.py * s, c.pz * s)
    bedrockRotate(mat, c.rx, c.ry, c.rz)
    mat.translate(-c.px * s, -c.py * s, -c.pz * s)
    return mat
}

fun boneParts(b: KnBone, texture: String?, texW: Float, texH: Float): KnParts {
    val byBone = partCache.getOrPut(texture ?: "") { HashMap() }
    byBone[b]?.let { return it }
    val m = texture?.let { maskFor(it) }
    val list = ArrayList<Float>()
    val first = IntArray(b.cubes.size + 1)
    for ((k, c) in b.cubes.withIndex()) {
        first[k] = list.size / 6
        cubeParts(c, m, texW, texH, list)
    }
    first[b.cubes.size] = list.size / 6
    val boxes = list.toFloatArray()
    val n = boxes.size / 6
    val aabb = FloatArray(n * 6)
    val sc = 1f / 16f
    for ((k, c) in b.cubes.withIndex()) {
        val mat = cubeMatrix(KnMat(), c)
        for (q in first[k] until first[k + 1]) {
            for (t in 0..2) {
                aabb[q * 6 + t] = Float.MAX_VALUE
                aabb[q * 6 + 3 + t] = -Float.MAX_VALUE
            }
            for (corner in 0..7) {
                val p = pointOf(mat, boxes[q * 6 + (if (corner and 1 == 0) 0 else 3)] * sc, boxes[q * 6 + (if (corner and 2 == 0) 1 else 4)] * sc, boxes[q * 6 + (if (corner and 4 == 0) 2 else 5)] * sc)
                val v = floatArrayOf(p.x, p.y, p.z)
                for (t in 0..2) {
                    aabb[q * 6 + t] = kotlin.math.min(aabb[q * 6 + t], v[t])
                    aabb[q * 6 + 3 + t] = kotlin.math.max(aabb[q * 6 + 3 + t], v[t])
                }
            }
        }
    }
    val pad = 0.02f * sc
    val near = Array(n) { i ->
        val found = ArrayList<Int>()
        for (j in 0 until n) {
            if (j == i) continue
            var touch = true
            for (t in 0..2) {
                if (aabb[j * 6 + t] > aabb[i * 6 + 3 + t] + pad || aabb[i * 6 + t] > aabb[j * 6 + 3 + t] + pad) {
                    touch = false
                    break
                }
            }
            if (touch) found.add(j)
        }
        found.toIntArray()
    }
    val parts = KnParts(boxes, first, near)
    byBone[b] = parts
    return parts
}

var sinkTexture: String? = null

val cubeSink = KnSink()

fun emitCube(at: KnMat, c: KnCube, texW: Float, texH: Float, out: KnGeo, mirror: Boolean, grow: Float = 0f, sink: KnSink? = null) {
    val s = 1f / 16f
    var mat = at
    if (c.rx != 0f || c.ry != 0f || c.rz != 0f) {
        mat = at.copy().translate(c.px * s, c.py * s, c.pz * s)
        bedrockRotate(mat, c.rx, c.ry, c.rz)
        mat.translate(-c.px * s, -c.py * s, -c.pz * s)
    }
    val gx0 = c.x0 - grow
    val gx1 = c.x1 + grow
    val x0 = (if (mirror) gx1 else gx0) * s
    val y0 = (c.y0 - grow) * s
    val z0 = (c.z0 - grow) * s
    val x1 = (if (mirror) gx0 else gx1) * s
    val ex = if (mirror) -1f else 1f
    val ux0 = gx0 * s
    val ux1 = gx1 * s
    val y1 = (c.y1 + grow) * s
    val z1 = (c.z1 + grow) * s
    if (sink != null) {
        sink.add(mat, ux0, y0, z0, ux1, y1, z1)
    }
    quad(out, mat, c.north, if (c.id < 0) -1 else c.id * 6 + 0, texW, texH, x1, y1, z0, x0, y1, z0, x0, y0, z0, x1, y0, z0, 0f, 0f, -1f)
    quad(out, mat, c.south, if (c.id < 0) -1 else c.id * 6 + 1, texW, texH, x0, y1, z1, x1, y1, z1, x1, y0, z1, x0, y0, z1, 0f, 0f, 1f)
    quad(out, mat, c.east, if (c.id < 0) -1 else c.id * 6 + 2, texW, texH, x1, y1, z1, x1, y1, z0, x1, y0, z0, x1, y0, z1, ex, 0f, 0f)
    quad(out, mat, c.west, if (c.id < 0) -1 else c.id * 6 + 3, texW, texH, x0, y1, z0, x0, y1, z1, x0, y0, z1, x0, y0, z0, -ex, 0f, 0f)
    quad(out, mat, c.up, if (c.id < 0) -1 else c.id * 6 + 4, texW, texH, ux0, y1, z0, ux1, y1, z0, ux1, y1, z1, ux0, y1, z1, 0f, 1f, 0f)
    quad(out, mat, c.down, if (c.id < 0) -1 else c.id * 6 + 5, texW, texH, ux1, y0, z0, ux0, y0, z0, ux0, y0, z1, ux1, y0, z1, 0f, -1f, 0f)
}

fun drawModel(model: KnModel, posed: Array<KnMat>, base: KnMat, out: KnGeo, grow: Float = 0f, sink: KnSink? = null) {
    fun visit(i: Int) {
        val b = model.bones[i]
        if (b.name.endsWith("hand_pos")) return
        if (b.cubes.isNotEmpty()) {
            val at = base.copy().mul(posed[i])
            for (c in b.cubes) emitCube(at, c, model.texW, model.texH, out, true, grow)
            if (sink != null) {
                val parts = boneParts(b, sinkTexture, model.texW, model.texH)
                val first = sink.count
                val bx = parts.boxes
                for ((k, c) in b.cubes.withIndex()) {
                    if (parts.first[k] == parts.first[k + 1]) continue
                    val mat = cubeMatrix(at, c)
                    val sc = 1f / 16f
                    for (q in parts.first[k] until parts.first[k + 1]) sink.add(mat, bx[q * 6] * sc, bx[q * 6 + 1] * sc, bx[q * 6 + 2] * sc, bx[q * 6 + 3] * sc, bx[q * 6 + 4] * sc, bx[q * 6 + 5] * sc)
                }
                sink.link(first, parts.near)
            }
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

fun emitArm(at: KnMat, right: Boolean, slim: Boolean, length: Float, out: KnGeo, skinRight: Boolean = right, mirror: Boolean = false, sink: KnSink? = null) {
    val w = if (slim) 3f else 4f
    val x0 = if (right) 4f else -4f - w
    val baseU = if (skinRight) 40f else 32f
    val baseV = if (skinRight) 16f else 48f
    val sleeveU = if (skinRight) 40f else 48f
    val sleeveV = if (skinRight) 32f else 48f
    val h = kotlin.math.round(12f * length).toInt().coerceIn(3, 12)
    emitCube(at, armCube(x0, w, h, 0f, baseU, baseV), 64f, 64f, out, mirror, 0f, sink)
    emitCube(at, armCube(x0, w, h, 0.25f, sleeveU, sleeveV), 64f, 64f, out, mirror)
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

class KnHand(val off: Boolean) {
    var anim: KnAnim? = null
    var start = 0L
    var blend = 0f
    var nextSound = 0
    var fading: KnAnim? = null
    var fadeStart = 0L
    var fadeAt = 0f
    var baseStart = 0L
    var holding = false
    var lastHeld = ""
    var lastDrawn = 0L
    var skin: KnSkin? = null

    fun reset() {
        holding = false
        anim = null
        fading = null
        skin = null
        lastHeld = ""
    }
}

val mainHand = KnHand(false)
val offHand = KnHand(true)
val hands = listOf(mainHand, offHand)
var mainLeft = storage.getBoolean("main_left", false)
val seenArms = HashSet<Arm>()
var swingIndex = 0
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

fun handItem(h: KnHand): Item = if (h.off) inventory.offhand() else inventory.held()

fun nameFor(h: KnHand): String? {
    val item = handItem(h)
    return if (item.empty()) null else skinFor(item.id())
}

fun loadStep() {
    val name = activeName()?.takeIf { !skins.containsKey(it) } ?: nameFor(offHand)?.takeIf { !skins.containsKey(it) } ?: entries.firstOrNull { !skins.containsKey(it.knife) }?.knife ?: return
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


val REPLACEABLE: List<String> = listOf("wooden", "stone", "copper", "iron", "golden", "diamond", "netherite").flatMap { m -> listOf("${m}_sword", "${m}_axe") } + listOf("mace")

fun skinFor(id: String): String? = entryFor(id)?.knife

fun activeName(): String? {
    val held = inventory.held()
    return if (held.empty()) null else skinFor(held.id())
}

fun entryOf(h: KnHand): KnEntry? {
    val item = handItem(h)
    return if (item.empty()) null else entryFor(item.id())
}

fun pickAnim(s: KnSkin, base: String): String {
    val options = ArrayList<String>()
    if (s.anims.containsKey(base)) options.add(base)
    var i = 1
    while (s.anims.containsKey("${base}_$i")) {
        options.add("${base}_$i")
        i++
    }
    return if (options.isEmpty()) base else options[kotlin.random.Random.nextInt(options.size)]
}

fun drawAnim(h: KnHand): String {
    val s = h.skin ?: return "draw"
    if (entryOf(h)?.rareDraw != false && nameFor(h)?.let { n -> BUILT_IN.firstOrNull { it[0] == n }?.get(2) } == "skeleton") return "draw"
    return pickAnim(s, "draw")
}

fun playAnim(h: KnHand, name: String, blend: Float) {
    val s = h.skin ?: return
    val a = s.anims[name] ?: return
    val t = clockNanos()
    val current = h.anim
    if (current != null) {
        h.fading = current
        h.fadeStart = t
        h.fadeAt = kotlin.math.min(current.length, (t - h.start) / 1e9f)
    }
    h.anim = a
    h.start = t
    h.blend = blend
    h.nextSound = 0
}

fun equipCheck(h: KnHand): Boolean {
    val name = nameFor(h)
    val s = name?.let { skins[it] }
    val active = s != null && textureOf(s) != null
    val id = handItem(h).id() + "|" + name
    h.skin = if (active) s else null
    if (active && (!h.holding || id != h.lastHeld)) {
        playAnim(h, drawAnim(h), 0f)
        h.fading = null
        h.baseStart = clockNanos()
    }
    h.holding = active
    h.lastHeld = id
    return active
}

fun startInspect() {
    for (h in hands) {
        val s = h.skin ?: continue
        if (h.holding) playAnim(h, pickAnim(s, "inspect"), 0.2f)
    }
}

fun swingHand(): KnHand? = when {
    mainHand.holding -> mainHand
    offHand.holding && inventory.held().empty() -> offHand
    else -> null
}

fun startSwing() {
    val h = swingHand() ?: return
    val s = h.skin ?: return
    val t = clockNanos()
    if (t - lastSwing < 80_000_000L) return
    lastSwing = t
    hitThisSwing = false
    val crit = isCrit()
    val name = if (crit && s.anims.containsKey("melee_3")) "melee_3" else "melee_" + (swingIndex + 1)
    swingIndex = (swingIndex + 1) % 2
    playAnim(h, name, 0.12f)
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

fun animate(h: KnHand, s: KnSkin): Array<KnPose> {
    val m = s.model
    val out = poses(m.bones.size)
    val t = clockNanos()
    s.anims["static_idle"]?.let { it.apply(m, loopTime(it, t - h.baseStart), 1f, out) }
    val current = h.anim
    if (current != null && (t - h.start) / 1e9f > current.length) {
        h.fading = current
        h.fadeStart = t
        h.fadeAt = current.length
        h.anim = null
    }
    val fade = h.fading
    if (fade != null) {
        val w = 1f - (t - h.fadeStart) / 1e9f / 0.15f
        if (w <= 0f) h.fading = null else over(m, out, fade, h.fadeAt, w)
    }
    val active = h.anim
    if (active != null) {
        val time = (t - h.start) / 1e9f
        val w = if (h.blend <= 0f) 1f else kotlin.math.min(1f, time / h.blend)
        over(m, out, active, time, w)
    }
    s.anims["idle"]?.let { it.apply(m, loopTime(it, t - h.baseStart), 1f, out) }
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
    if (swingHand() == null) return
    val crit = isCrit()
    startSwing()
    hitThisSwing = true
    playHit(crit)
}

fun skipCues(h: KnHand) {
    val current = h.anim ?: return
    val t = (clockNanos() - h.start) / 1e9f
    while (h.nextSound < current.sounds.size && current.sounds[h.nextSound].first <= t) h.nextSound++
}

fun playCues(h: KnHand) {
    val current = h.anim ?: return
    if (!playSounds || volume <= 0f) return
    val t = (clockNanos() - h.start) / 1e9f
    val cues = current.sounds
    while (h.nextSound < cues.size && cues[h.nextSound].first <= t) {
        val effect = cues[h.nextSound++].second
        val file = effect.substringAfterLast('/').substringAfterLast(':')
        if (hitThisSwing && (file.contains("slash") || file.contains("attack"))) continue
        val path = soundPath(file) ?: continue
        sound.play(path, volume / 100f, 1f)
    }
}

class KnView(val m: KnModel, val posed: Array<KnMat>, val base: KnMat, val knifeBase: KnMat, val right: Int, val left: Int, val mirror: Boolean, val otherFree: Boolean)

val INSPECT_OFFSET_MODELS = setOf("karambit_geo", "talon_geo")

val inspectCurves = HashMap<KnAnim, FloatArray>()
val CURVE_STEP = 0.05f

fun inspectCurve(s: KnSkin, a: KnAnim): FloatArray = inspectCurves.getOrPut(a) {
    val m = s.model
    val r = m.bone("righthand_pos")
    if (r < 0) return@getOrPut FloatArray(0)
    val idlePose = poses(m.bones.size)
    s.anims["static_idle"]?.apply(m, 0f, 1f, idlePose)
    val idle = poseModel(m, idlePose)[r].m
    val n = kotlin.math.ceil(a.length / CURVE_STEP).toInt() + 1
    val mats = Array(n) { i ->
        val pose = poses(m.bones.size)
        a.apply(m, i * CURVE_STEP, 1f, pose)
        poseModel(m, pose)[r].m.copyOf()
    }
    fun diff(p: FloatArray, q: FloatArray): Float {
        var d = 0f
        for (k in 0..10) if (k != 3 && k != 7) d += kotlin.math.abs(p[k] - q[k])
        for (k in 12..14) d += kotlin.math.abs(p[k] - q[k]) * 16f
        return d
    }
    val speed = FloatArray(n) { i -> if (i == 0) 0f else diff(mats[i], mats[i - 1]) }
    val peak = speed.maxOrNull() ?: 0f
    if (peak < 1e-5f) return@getOrPut FloatArray(n)
    val calm = peak * 0.12f
    var bestStart = -1
    var bestLen = 0
    var runStart = -1
    for (i in 1 until n) {
        if (speed[i] < calm) {
            if (runStart < 0) runStart = i
            if (i - runStart + 1 > bestLen) {
                bestLen = i - runStart + 1
                bestStart = runStart
            }
        } else {
            runStart = -1
        }
    }
    if (bestStart < 0) return@getOrPut FloatArray(n) { 1f }
    val holdIn = bestStart
    val holdOut = bestStart + bestLen - 1
    var settle = n - 1
    while (settle > holdOut && speed[settle] < peak * 0.02f && diff(mats[settle], idle) < 0.5f) settle--
    FloatArray(n) { i ->
        val raw = when {
            i <= holdIn -> i.toFloat() / kotlin.math.max(holdIn, 1)
            i <= holdOut -> 1f
            else -> 1f - (i - holdOut).toFloat() / kotlin.math.max(settle - holdOut, 1)
        }.coerceIn(0f, 1f)
        raw * raw * (3f - 2f * raw)
    }
}

fun curveAt(c: FloatArray, time: Float): Float {
    if (c.isEmpty()) return 0f
    val f = (time / CURVE_STEP).coerceIn(0f, (c.size - 1).toFloat())
    val i = f.toInt().coerceAtMost(c.size - 1)
    val j = kotlin.math.min(i + 1, c.size - 1)
    return c[i] + (c[j] - c[i]) * (f - i)
}

fun inspectOffsetWeight(h: KnHand): Float {
    val model = nameFor(h)?.let { n -> BUILT_IN.firstOrNull { it[0] == n }?.get(1) } ?: return 0f
    if (model !in INSPECT_OFFSET_MODELS) return 0f
    val s = h.skin ?: return 0f
    val t = clockNanos()
    var w = 0f
    val a = h.anim
    if (a != null && a.name.startsWith("inspect")) w = curveAt(inspectCurve(s, a), (t - h.start) / 1e9f)
    val f = h.fading
    if (f != null && f.name.startsWith("inspect")) {
        val k = ((t - h.fadeStart) / 1e9f / 0.25f).coerceIn(0f, 1f)
        val e = 1f - k * k * (3f - 2f * k)
        w = kotlin.math.max(w, e * curveAt(inspectCurve(s, f), h.fadeAt))
    }
    return w
}

var swayYaw = 0f
var swayPitch = 0f
var swayTime = 0L
var swayX = 0f
var swayY = 0f

fun wrapDegrees(d: Float): Float {
    var v = d % 360f
    if (v >= 180f) v -= 360f
    if (v < -180f) v += 360f
    return v
}

fun updateSway() {
    val yaw = player.yaw()
    val pitch = player.pitch()
    val now = clockNanos()
    val dt = (now - swayTime) / 1e9f
    swayTime = now
    if (dt > 0.5f || dt < 0f) {
        swayYaw = yaw
        swayPitch = pitch
        swayX = 0f
        swayY = 0f
        return
    }
    val k = 1f - kotlin.math.exp(-0.6931472f * dt * 20f)
    swayYaw = yaw - wrapDegrees(yaw - swayYaw) * (1f - k)
    swayPitch += (pitch - swayPitch) * k
    swayX = (pitch - swayPitch) * 0.1f
    swayY = wrapDegrees(yaw - swayYaw) * 0.1f
}

fun buildFirstPerson(h: KnHand, s: KnSkin, mirror: Boolean, otherFree: Boolean): KnView {
    val m = s.model
    val anim = animate(h, s)
    val posed = poseModel(m, anim)
    val base = KnMat()
    if (swayX != 0f || swayY != 0f) base.rotX(rad(swayX)).rotY(rad(swayY))
    if (mirror) base.scale(-1f, 1f, 1f)
    base.translate(horizontal + 0.1f, height, -distance).scale(-1f, 1f, 1f)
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
    val right = m.bone("righthand_pos")
    val left = m.bone("lefthand_pos")
    var knifeBase = base
    val weight = if (right >= 0) inspectOffsetWeight(h) else 0f
    if (weight > 0f) {
        val off = gripOffset(s)
        if (off.x != 0f || off.y != 0f) knifeBase = base.copy().mul(posed[right]).translate(off.x * weight / 16f, off.y * weight / 16f, 0f).mul(posed[right].copy().invert())
    }
    return KnView(m, posed, base, knifeBase, right, left, mirror, otherFree)
}

fun emitView(v: KnView, knifeOut: KnGeo, armOut: KnGeo, sink: KnSink?) {
    sink?.kind = 0
    drawModel(v.m, v.posed, v.knifeBase, knifeOut, 0f, sink)
    if (!showArms) return
    sink?.kind = 1
    val length = armLength / 100f
    if (v.right >= 0) emitArm(v.base.copy().mul(v.posed[v.right]), true, slimArms(), length, armOut, !v.mirror, v.mirror, sink)
    if (v.left >= 0 && v.otherFree) emitArm(v.base.copy().mul(v.posed[v.left]), false, slimArms(), length, armOut, v.mirror, v.mirror, sink)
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

fun handFrame(rig: KnRig, camera: Vec, left: Boolean): KnMat? {
    val part = if (left) "left_arm" else "right_arm"
    val arm = rig.parts[part] ?: return null
    val f = rig.frames[part] ?: return null
    val x = if (left) f[0] * -1f else f[0]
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

class KnPass(val shader: Shader, val mesh: Mesh, val fx: Boolean, val ready: () -> Boolean, val write: (KnGeo, KnCtx, Int, Int, Boolean) -> Unit, val raw: (FloatArray, Int) -> Unit, val draw: () -> Unit)

var gpuFrames = 0
var gpuError: String? = null

fun makePass(name: String, source: String = FRAGMENT, fx: Boolean = false, blend: BlendMode = BlendMode.ALPHA, depth: DepthMode = DepthMode.TEST_AND_WRITE): KnPass {
    val sh = shader(name, source)
    val mesh = gpu.indexedMesh(texFormat)
    val type = gpu.renderType(gpu.pipeline(sh, DrawMode.TRIANGLES, blend, depth), mesh)
    val ready: () -> Boolean = { mesh.verts().vertexCount() == 0 }
    val write: (KnGeo, KnCtx, Int, Int, Boolean) -> Unit = { g, c, tint, alpha, back ->
        val verts = mesh.verts()
        val idx = mesh.idx()
        val p = FloatArray(3)
        val n = FloatArray(3)
        val d = g.data
        for (q in 0 until g.quads) {
            val o = q * 32
            if (facing(c, d, o) == back) continue
            val color = if (fx) packNormal(c, d, o, n, alpha) else shade(tint, d[o + 5], d[o + 6], d[o + 7])
            var first = 0
            for (k in 0..3) {
                val i = o + k * 8
                relPoint(c, d[i], d[i + 1], d[i + 2], p)
                val index = verts.putVec3(p[0], p[1], p[2]).putVec2(d[i + 3], d[i + 4]).putColor(color).next()
                if (k == 0) first = index
            }
            idx?.putQuad(first, first + 1, first + 2, first + 3)
        }
    }
    val raw: (FloatArray, Int) -> Unit = { q, color ->
        val verts = mesh.verts()
        var first = 0
        for (k in 0..3) {
            val o = k * 5
            val index = verts.putVec3(q[o], q[o + 1], q[o + 2]).putVec2(q[o + 3], q[o + 4]).putColor(color).next()
            if (k == 0) first = index
        }
        mesh.idx()?.putQuad(first, first + 1, first + 2, first + 3)
    }
    return KnPass(sh, mesh, fx, ready, write, raw, { type.draw() })
}

val FX_SOURCE: String? = try {
    assets.text("$ROOT/shaders/knife_fx.fsh")?.takeIf { it.contains("void main") }
} catch (ex: Exception) {
    null
}
var fxFailed = false
val fxPasses = HashMap<String, KnPass>()
val fxStart = clockNanos()

fun fxPass(name: String, blend: BlendMode = BlendMode.ALPHA, depth: DepthMode = DepthMode.TEST_AND_WRITE, fxOnly: Boolean = false): KnPass? {
    val src = FX_SOURCE
    val useFx = src != null && !fxFailed
    if (fxOnly && !useFx) return null
    val key = if (useFx) name else name + "_flat"
    val p = fxPasses.getOrPut(key) { if (useFx) makePass(key, src!!, true, blend, depth) else makePass(key) }
    val err = p.shader.error()
    if (err != null && err.isNotBlank()) {
        if (useFx) {
            fxFailed = true
            chat.print("CS Knives: the finish and shader effects did not compile, using the flat look. Error: ${err.take(400)}")
            return fxPass(name, blend, depth, fxOnly)
        }
        gpuError = err
        chat.print("CS Knives: knife shader failed: $err")
        return null
    }
    if (!p.ready()) {
        gpuError = "the $name draw never ran"
        chat.print("CS Knives: the $name draw did not run (shader: ${p.shader.error() ?: "no error"})")
        return null
    }
    return p
}

fun materialOf(item: Item, match: Boolean): Int {
    if (!match || item.empty()) return 0
    val path = item.id().substringAfter(':')
    return when (path.substringBefore('_')) {
        "wooden" -> 1
        "stone" -> 2
        "iron" -> 3
        "golden" -> 4
        "diamond" -> 5
        "netherite" -> 6
        "copper" -> 7
        else -> 0
    }
}

var fxFrozen = false

fun fxTime(speed: Float): Float = if (fxFrozen) 1.5f * (speed / 100f) else ((clockNanos() - fxStart) / 1e9 % 3600.0).toFloat() * (speed / 100f)

class KnFx(val mode: Int, val finishId: Int, val material: Int, val look: Int, val argb: Int, val alpha: Float, val texW: Float, val texH: Float, val speed: Float = 100f, val light: Float = 1f)

var writeLight = 1f

var fxTan = floatArrayOf(1f, 1f)
var fxDepth = 1f
val fxRect = floatArrayOf(0f, 0f, 1f, 0f)
val fxScreen = floatArrayOf(1920f, 1080f)
var fxFade = 1f
val fxClip = floatArrayOf(-1e9f, -1e9f, 1e9f, 1e9f)

fun applyFx(p: KnPass, tex: Texture, view: FloatArray, proj: FloatArray, fx: KnFx) {
    val sh = p.shader
    sh.set("u_tex", tex, TextureFilter.NEAREST, TextureWrap.CLAMP)
    sh.setMat4("u_view", view)
    sh.setMat4("u_projection", proj)
    if (!p.fx) return
    sh.set("u_depth", fxDepth)
    sh.set("u_fade", fxFade)
    sh.set("u_clip", fxClip[0], fxClip[1], fxClip[2], fxClip[3])
    sh.set("u_tan", fxTan[0], fxTan[1])
    sh.set("u_rect", fxRect[0], fxRect[1], fxRect[2], fxRect[3])
    sh.set("u_screen", fxScreen[0], fxScreen[1])
    sh.set("u_time", fxTime(fx.speed))
    sh.set("u_mode", fx.mode)
    sh.set("u_finish", fx.finishId)
    sh.set("u_material", fx.material)
    sh.set("u_look", fx.look)
    sh.set("u_tint", ((fx.argb shr 16) and 255) / 255f, ((fx.argb shr 8) and 255) / 255f, (fx.argb and 255) / 255f, fx.alpha)
    sh.set("u_light", fx.light)
    sh.set("u_texsize", fx.texW, fx.texH)
}

fun knifeFx(h: KnHand, s: KnSkin, first: Boolean): KnFx {
    val e = entryOf(h)
    val material = materialOf(handItem(h), e?.matchSword == true)
    val finishId = FINISH_IDS[nameFor(h)] ?: 1
    val light = (e?.brightness ?: 100f) / 100f
    val look = CHAMS_STYLES.indexOf(e?.style ?: "Matrix").coerceAtLeast(0)
    val color = e?.color ?: 0xFF8A5CF6.toInt()
    return when {
        e != null && e.chams -> KnFx(2, finishId, material, look, color, e.opacity / 100f * ((color ushr 24) / 255f), s.model.texW, s.model.texH, e.speed, light)
        performanceMode -> KnFx(0, finishId, material, look, color, 1f, s.model.texW, s.model.texH, 100f, light)
        else -> KnFx(1, finishId, material, look, color, 1f, s.model.texW, s.model.texH, 100f, light)
    }
}

fun armFx(first: Boolean): KnFx {
    val look = CHAMS_STYLES.indexOf(handStyle).coerceAtLeast(0)
    return when {
        first && chamsHand -> KnFx(2, 0, 0, look, handColor, handOpacity / 100f * ((handColor ushr 24) / 255f), 64f, 64f, handSpeed)
        else -> KnFx(0, 0, 0, look, handColor, 1f, 64f, 64f)
    }
}

fun drawGeo(name: String, geo: KnGeo, tex: Texture, c: KnCtx, view: FloatArray, proj: FloatArray, fx: KnFx): Boolean {
    if (geo.quads == 0) return true
    val p = fxPass(name) ?: return false
    writeLight = fx.light
    p.write(geo, c, 0xFFFFFFFF.toInt(), -1, false)
    writeLight = 1f
    applyFx(p, tex, view, proj, fx)
    p.draw()
    return true
}

class KnHulls(n: Int) {
    var keep = IntArray(n)
    var corner = IntArray(n * 16)
    var known = LongArray(n)
    var cover = LongArray(n)
    var box = FloatArray(n * 4)
    var xs = FloatArray(n * 16)
    var ys = FloatArray(n * 16)
    var cnt = IntArray(n)
    var kind = IntArray(n)
    var area = FloatArray(n)
    var count = 0

    fun ensure(n: Int) {
        if (cnt.size >= n) return
        xs = xs.copyOf(n * 16)
        ys = ys.copyOf(n * 16)
        keep = keep.copyOf(n)
        corner = corner.copyOf(n * 16)
        known = known.copyOf(n)
        cover = cover.copyOf(n)
        box = box.copyOf(n * 4)
        cnt = cnt.copyOf(n)
        kind = kind.copyOf(n)
        area = area.copyOf(n)
    }

    fun copyFrom(o: KnHulls) {
        ensure(o.count)
        o.xs.copyInto(xs, 0, 0, o.count * 16)
        o.ys.copyInto(ys, 0, 0, o.count * 16)
        o.cnt.copyInto(cnt, 0, 0, o.count)
        o.kind.copyInto(kind, 0, 0, o.count)
        count = o.count
    }
}

val RING = 40
val hulls = KnHulls(256)
val ring = Array(RING) { KnHulls(0) }
val ringTime = LongArray(RING)
var ringHead = 0
var ringSize = 0
var lastSample = 0L
var trailLayout = 0
var glowAspect = 16f / 9f
var glowRadius = 0.05f
val BOX_EDGES = intArrayOf(0, 1, 2, 3, 4, 5, 6, 7, 0, 2, 1, 3, 4, 6, 5, 7, 0, 4, 1, 5, 2, 6, 3, 7)
val ptX = FloatArray(40)
val ptY = FloatArray(40)
val ptA = FloatArray(40)
val hullOrder = IntArray(40)
val hullStack = IntArray(80)
var pieceId = 0

fun convexHull(px: FloatArray, py: FloatArray, n: Int): Int {
    for (i in 0 until n) hullOrder[i] = i
    for (i in 1 until n) {
        val v = hullOrder[i]
        var j = i - 1
        while (j >= 0 && (px[hullOrder[j]] > px[v] || (px[hullOrder[j]] == px[v] && py[hullOrder[j]] > py[v]))) {
            hullOrder[j + 1] = hullOrder[j]
            j--
        }
        hullOrder[j + 1] = v
    }
    if (n < 3) {
        for (i in 0 until n) hullStack[i] = hullOrder[i]
        return n
    }
    fun turn(o: Int, a: Int, b: Int): Float = (px[a] - px[o]) * (py[b] - py[o]) - (py[a] - py[o]) * (px[b] - px[o])
    var k = 0
    for (i in 0 until n) {
        val p = hullOrder[i]
        while (k >= 2 && turn(hullStack[k - 2], hullStack[k - 1], p) <= 0f) k--
        hullStack[k++] = p
    }
    val lower = k + 1
    for (i in n - 2 downTo 0) {
        val p = hullOrder[i]
        while (k >= lower && turn(hullStack[k - 2], hullStack[k - 1], p) <= 0f) k--
        hullStack[k++] = p
    }
    return k - 1
}

fun projectCubes(aspect: Float, shrink: Float) {
    glowAspect = aspect
    val near = 0.0502f / shrink
    val f = 1f / kotlin.math.tan(rad(35f))
    val n = cubeSink.count
    hulls.ensure(n)
    hulls.count = n
    val d = cubeSink.data
    for (i in 0 until n) {
        val o = i * 24
        var m = 0
        for (k in 0..7) {
            val z = d[o + k * 3 + 2]
            if (z < -near) {
                ptX[m] = d[o + k * 3] * f / -z
                ptY[m] = d[o + k * 3 + 1] * f / -z
                m++
            }
        }
        hulls.kind[i] = cubeSink.kinds[i]
        if (m == 0) {
            hulls.cnt[i] = 0
            hulls.area[i] = 0f
            continue
        }
        if (m < 8) {
            var e = 0
            while (e < 24) {
                val a = o + BOX_EDGES[e] * 3
                val b = o + BOX_EDGES[e + 1] * 3
                e += 2
                val za = d[a + 2]
                val zb = d[b + 2]
                if ((za < -near) == (zb < -near)) continue
                val t = (-near - za) / (zb - za)
                ptX[m] = (d[a] + (d[b] - d[a]) * t) * f / near
                ptY[m] = (d[a + 1] + (d[b + 1] - d[a + 1]) * t) * f / near
                m++
            }
        }
        val h = kotlin.math.min(convexHull(ptX, ptY, m), 16)
        var area = 0f
        for (k in 0 until h) {
            val q = hullStack[k]
            hulls.xs[i * 16 + k] = ptX[q]
            hulls.ys[i * 16 + k] = ptY[q]
            hulls.corner[i * 16 + k] = if (m == 8) q else -1
        }
        for (k in 0 until h) {
            val j = if (k + 1 == h) 0 else k + 1
            area += hulls.xs[i * 16 + k] * hulls.ys[i * 16 + j] - hulls.xs[i * 16 + j] * hulls.ys[i * 16 + k]
        }
        hulls.cnt[i] = h
        hulls.area[i] = area * 0.5f
    }
    val now = clockNanos()
    val life = (shaderTrail * 0.4f * 1e9f).toLong()
    val newest = (ringHead - 1 + RING) % RING
    if (life <= 0L || (ringSize > 0 && (ring[newest].count != n || now - ringTime[newest] > 150_000_000L))) ringSize = 0
    while (ringSize > 1) {
        val second = (ringHead - ringSize + 1 + RING) % RING
        if (now - ringTime[second] <= life) break
        ringSize--
    }
    if (life > 0L && now - lastSample >= 30_000_000L) {
        lastSample = now
        ring[ringHead].copyFrom(hulls)
        ringTime[ringHead] = now
        ringHead = (ringHead + 1) % RING
        if (ringSize < RING) ringSize++
    }
}

var lastCover = -1

fun covered(self: Int, x: Float, y: Float): Boolean {
    val last = lastCover
    if (last >= 0 && last != self && last < hulls.count && insideHull(last, x, y)) return true
    val list = cubeSink.nearList
    for (k in cubeSink.nearFrom[self] until cubeSink.nearTo[self]) {
        val other = list[k]
        if (other != last && insideHull(other, x, y)) {
            lastCover = other
            return true
        }
    }
    return false
}

fun insideHull(i: Int, x: Float, y: Float): Boolean {
    val b = i * 4
    if (x < hulls.box[b] || x > hulls.box[b + 1] || y < hulls.box[b + 2] || y > hulls.box[b + 3]) return false
    val n = hulls.cnt[i]
    if (n < 3) return false
    val o = i * 16
    for (k in 0 until n) {
        val j = if (k + 1 == n) 0 else k + 1
        val ax = hulls.xs[o + k]
        val ay = hulls.ys[o + k]
        if ((hulls.xs[o + j] - ax) * (y - ay) - (hulls.ys[o + j] - ay) * (x - ax) <= 0f) return false
    }
    return true
}

var cullFrame = 0
var cullCount = -1

fun cullEdges() {
    val n = hulls.count
    cullFrame++
    val all = n != cullCount
    cullCount = n
    for (i in 0 until n) {
        val h = hulls.cnt[i]
        val o = i * 16
        var x0 = Float.MAX_VALUE
        var x1 = -Float.MAX_VALUE
        var y0 = Float.MAX_VALUE
        var y1 = -Float.MAX_VALUE
        for (k in 0 until h) {
            val x = hulls.xs[o + k]
            val y = hulls.ys[o + k]
            if (x < x0) x0 = x
            if (x > x1) x1 = x
            if (y < y0) y0 = y
            if (y > y1) y1 = y
        }
        hulls.box[i * 4] = x0
        hulls.box[i * 4 + 1] = x1
        hulls.box[i * 4 + 2] = y0
        hulls.box[i * 4 + 3] = y1
    }
    val eps = 0.0015f
    lastCover = -1
    for (i in 0 until n) {
        val h = hulls.cnt[i]
        if (cubeSink.nearFrom[i] == cubeSink.nearTo[i]) {
            hulls.keep[i] = -1
            continue
        }
        var keep = 0
        val o = i * 16
        if (all || (i + cullFrame) and 3 == 0) hulls.known[i] = 0L
        var known = hulls.known[i]
        var cover = hulls.cover[i]
        for (e in 0 until h) {
            val j = if (e + 1 == h) 0 else e + 1
            val ca = hulls.corner[o + e]
            val cb = hulls.corner[o + j]
            val bit = if (ca >= 0 && cb >= 0) 1L shl (kotlin.math.min(ca, cb) * 8 + kotlin.math.max(ca, cb)) else 0L
            if (bit != 0L && known and bit != 0L) {
                if (cover and bit == 0L) keep = keep or (1 shl e)
                continue
            }
            val ax = hulls.xs[o + e]
            val ay = hulls.ys[o + e]
            val dx = hulls.xs[o + j] - ax
            val dy = hulls.ys[o + j] - ay
            val len = kotlin.math.sqrt(dx * dx + dy * dy)
            if (len < 1e-6f) continue
            val nx = dy / len * eps
            val ny = -dx / len * eps
            val hidden = covered(i, ax + dx * 0.5f + nx, ay + dy * 0.5f + ny) && covered(i, ax + dx * 0.08f + nx, ay + dy * 0.08f + ny) && covered(i, ax + dx * 0.92f + nx, ay + dy * 0.92f + ny)
            known = known or bit
            cover = if (hidden) cover or bit else cover and bit.inv()
            if (!hidden) keep = keep or (1 shl e)
        }
        hulls.known[i] = known
        hulls.cover[i] = cover
        hulls.keep[i] = keep
    }
}

fun clearGlow() {
    hulls.count = 0
    ringSize = 0
}

fun ageByte(a: Float): Int = (a.coerceIn(0f, 1f) * 255f + 0.5f).toInt()

fun emitEdges(verts: VertexWriter, idx: IndexWriter, xs: FloatArray, ys: FloatArray, ages: FloatArray?, off: Int, n: Int, keep: Int = -1) {
    if (n < 2) return
    val r = glowRadius
    val inv = 1f / glowAspect
    for (e in 0 until n) {
        if (keep and (1 shl e) == 0) continue
        val j = if (e + 1 == n) 0 else e + 1
        val reach = if (ages == null) 1f else 0.92f - 0.9f * kotlin.math.min(ages[off + e], ages[off + j])
        if (reach <= 0.01f) continue
        val ax = xs[off + e]
        val ay = ys[off + e]
        val bx = xs[off + j]
        val by = ys[off + j]
        val dx = bx - ax
        val dy = by - ay
        val len = kotlin.math.sqrt(dx * dx + dy * dy)
        if (len < 1e-6f) continue
        val tx = dx / len * r * reach
        val ty = dy / len * r * reach
        val lr = kotlin.math.min(len / r, 8000f)
        val z = lr / 8192f
        pieceId = (pieceId + 1) and 16383
        val tag = (pieceId and 255) shl 24
        val high = pieceId shr 8
        val color = if (ages == null) tag or high else tag or (ageByte(ages[off + e]) shl 16) or (ageByte(ages[off + j]) shl 8) or 64 or high
        val v0 = verts.putVec3((ax - tx) * inv, ay - ty, z).putVec2(-reach, 0f).putColor(color).next()
        verts.putVec3((bx + tx) * inv, by + ty, z).putVec2(lr + reach, 0f).putColor(color).next()
        verts.putVec3((bx + tx + ty) * inv, by + ty - tx, z).putVec2(lr + reach, reach).putColor(color).next()
        verts.putVec3((ax - tx + ty) * inv, ay - ty - tx, z).putVec2(-reach, reach).putColor(color).next()
        idx.putQuad(v0, v0 + 1, v0 + 2, v0 + 3)
    }
}

var sweepX = FloatArray(32 * 256)
var sweepY = FloatArray(32 * 256)
var sweepA = FloatArray(32 * 256)
var sweepN = IntArray(256)
var sweepCount = 0
val MAX_SWEEPS = 1200

fun addSweep(a: KnHulls, b: KnHulls, c: Int, ageA: Float, ageB: Float) {
    val o = c * 16
    var m = 0
    for (k in 0 until a.cnt[c]) {
        ptX[m] = a.xs[o + k]
        ptY[m] = a.ys[o + k]
        ptA[m] = ageA
        m++
    }
    for (k in 0 until b.cnt[c]) {
        ptX[m] = b.xs[o + k]
        ptY[m] = b.ys[o + k]
        ptA[m] = ageB
        m++
    }
    val h = kotlin.math.min(convexHull(ptX, ptY, m), 32)
    if (h < 3) return
    if (sweepCount >= sweepN.size) {
        sweepN = sweepN.copyOf(sweepCount * 2)
        sweepX = sweepX.copyOf(sweepCount * 64)
        sweepY = sweepY.copyOf(sweepCount * 64)
        sweepA = sweepA.copyOf(sweepCount * 64)
    }
    val base = sweepCount * 32
    for (k in 0 until h) {
        val q = hullStack[k]
        sweepX[base + k] = ptX[q]
        sweepY[base + k] = ptY[q]
        sweepA[base + k] = ptA[q]
    }
    sweepN[sweepCount++] = h
}

fun buildTrail() {
    sweepCount = 0
    if (ringSize == 0) return
    val life = shaderTrail * 0.4f * 1e9f
    if (life <= 0f) return
    val now = clockNanos()
    val start = (ringHead - ringSize + RING) % RING
    for (s in ringSize - 1 downTo 0) {
        val ia = (start + s) % RING
        val a = ring[ia]
        val b = if (s + 1 < ringSize) ring[(ia + 1) % RING] else hulls
        val timeB = if (s + 1 < ringSize) ringTime[(ia + 1) % RING] else now
        val ageA = (now - ringTime[ia]) / life
        val ageB = (now - timeB) / life
        if (ageB >= 1f || a.count != b.count || timeB - ringTime[ia] > 90_000_000L) continue
        for (c in 0 until hulls.count) {
            if (hulls.keep[c] == 0 || a.cnt[c] < 3 || b.cnt[c] < 3 || hulls.area[c] < 4e-5f) continue
            val o = c * 16
            var moved = 0f
            for (k in 0 until kotlin.math.min(a.cnt[c], b.cnt[c])) {
                val dx = a.xs[o + k] - b.xs[o + k]
                val dy = a.ys[o + k] - b.ys[o + k]
                moved = kotlin.math.max(moved, dx * dx + dy * dy)
            }
            if (moved < 2.5e-6f && a.cnt[c] == b.cnt[c]) continue
            if (sweepCount >= MAX_SWEEPS) return
            addSweep(a, b, c, ageA, ageB)
        }
    }
}

fun emitTrail(mesh: Mesh, fringe: Boolean) {
    mesh.clear()
    val verts = mesh.verts()
    val idx = mesh.idx() ?: return
    val inv = 1f / glowAspect
    val pad = 0.003f
    var edgeId = 0
    for (t in 0 until sweepCount) {
        val h = sweepN[t]
        val base = t * 32
        val id = t and 16383
        if (!fringe) {
            val tag = ((id and 255) shl 16) or 192 or (id shr 8)
            var first = 0
            for (k in 0 until h) {
                val i = verts.putVec3(sweepX[base + k] * inv, sweepY[base + k], 0f).putVec2(0f, 0f).putColor((ageByte(sweepA[base + k]) shl 24) or tag).next()
                if (k == 0) first = i
            }
            for (k in 1 until h - 1) idx.putTriangle(first, first + k, first + k + 1)
            continue
        }
        for (e in 0 until h) {
            edgeId = (edgeId + 1) and 16383
            val tag = ((edgeId and 255) shl 24) or 64 or (edgeId shr 8)
            val j = if (e + 1 == h) 0 else e + 1
            val ax = sweepX[base + e]
            val ay = sweepY[base + e]
            val bx = sweepX[base + j]
            val by = sweepY[base + j]
            val dx = bx - ax
            val dy = by - ay
            val len = kotlin.math.sqrt(dx * dx + dy * dy)
            if (len < 1e-6f) continue
            val nx = dy / len * pad
            val ny = -dx / len * pad
            val ca = tag or (ageByte(sweepA[base + e]) shl 16)
            val cb = tag or (ageByte(sweepA[base + j]) shl 16)
            val v0 = verts.putVec3(ax * inv, ay, 0f).putVec2(0f, 0f).putColor(ca).next()
            verts.putVec3(bx * inv, by, 0f).putVec2(0f, 0f).putColor(cb).next()
            verts.putVec3((bx + nx) * inv, by + ny, 0f).putVec2(0f, 1f).putColor(cb).next()
            verts.putVec3((ax + nx) * inv, ay + ny, 0f).putVec2(0f, 1f).putColor(ca).next()
            idx.putQuad(v0, v0 + 1, v0 + 2, v0 + 3)
        }
    }
}

fun emitGlow(mesh: Mesh) {
    mesh.clear()
    pieceId = 0
    val verts = mesh.verts()
    val idx = mesh.idx() ?: return
    for (i in 0 until hulls.count) emitEdges(verts, idx, hulls.xs, hulls.ys, null, i * 16, hulls.cnt[i], hulls.keep[i])
}

val IDENTITY16 = floatArrayOf(1f, 0f, 0f, 0f, 0f, 1f, 0f, 0f, 0f, 0f, 1f, 0f, 0f, 0f, 0f, 1f)
val GLOW_SOURCE: String? = try {
    assets.text("$ROOT/shaders/hand_glow.fsh")?.takeIf { it.contains("void main") }
} catch (ex: Exception) {
    null
}
var glowFailed = false
var glowMask: KnPass? = null
var glowColor: KnPass? = null
var glowTrail: KnPass? = null
var glowFringe: KnPass? = null

fun glowSettings(p: KnPass, pass: Int) {
    val sh = p.shader
    val g = shaderGlow / 100f
    sh.setMat4("u_view", IDENTITY16)
    sh.setMat4("u_projection", IDENTITY16)
    sh.set("u_pass", pass)
    sh.set("u_radius", glowRadius)
    sh.set("u_trail0", glowRadius * 0.08f)
    sh.set("u_trail1", glowRadius * 0.75f)
    sh.set("u_glow", kotlin.math.min(1f, g * 1.15f))
    sh.set("u_trailglow", 0.4f + g * 0.2f)
    sh.set("u_outline", if (shaderOutline) 1f else 0f)
    sh.set("u_tint", ((shaderColor shr 16) and 255) / 255f, ((shaderColor shr 8) and 255) / 255f, (shaderColor and 255) / 255f)
}

fun drawHandGlow() {
    if (glowFailed || hulls.count == 0) return
    val src = GLOW_SOURCE ?: return
    val mask = glowMask ?: makePass("cs_knife_glow_mask", src, false, BlendMode.ALPHA, DepthMode.TEST_AND_WRITE).also { glowMask = it }
    val color = glowColor ?: makePass("cs_knife_glow", src, false, BlendMode.ALPHA, DepthMode.TEST).also { glowColor = it }
    val trailPass = glowTrail ?: makePass("cs_knife_glow_trail", src, false, BlendMode.ALPHA, DepthMode.TEST_AND_WRITE).also { glowTrail = it }
    val fringePass = glowFringe ?: makePass("cs_knife_glow_fringe", src, false, BlendMode.ALPHA, DepthMode.TEST_AND_WRITE).also { glowFringe = it }
    for (p in arrayOf(mask, color, trailPass, fringePass)) {
        val err = p.shader.error()
        if (err != null && err.isNotBlank()) {
            glowFailed = true
            chat.print("CS Knives: the hand shader did not compile, knives draw without it. Error: ${err.take(400)}")
            return
        }
    }
    glowRadius = 0.012f + 0.07f * (shaderGlow / 100f)
    cullEdges()
    buildTrail()
    if (sweepCount > 0) {
        emitTrail(trailPass.mesh, false)
        glowSettings(trailPass, 2)
        trailPass.draw()
        emitTrail(fringePass.mesh, true)
        glowSettings(fringePass, 3)
        fringePass.draw()
    }
    emitGlow(mask.mesh)
    glowSettings(mask, 0)
    mask.draw()
    emitGlow(color.mesh)
    glowSettings(color, 1)
    color.draw()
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

fun drawTextured(c: KnCtx, ms: KnSkin?, os: KnSkin?, view: FloatArray, proj: FloatArray, first: Boolean): Boolean {
    val tex = ms?.let { textureOf(it) }
    val offTex = os?.let { textureOf(it) }
    val skinTex = armTexture()
    val shaderOn = first && handShader && FX_SOURCE != null && !fxFailed && GLOW_SOURCE != null && !glowFailed
    val mainFx = if (ms != null) knifeFx(mainHand, ms, first) else null
    val offFx = if (os != null) knifeFx(offHand, os, first) else null
    val skinFx = armFx(first)
    if (tex != null && mainFx != null && !drawGeo("cs_knife_tex", knifeGeo, tex, c, view, proj, mainFx)) return false
    if (offTex != null && offFx != null && !drawGeo("cs_knife_off", offGeo, offTex, c, view, proj, offFx)) return false
    if (skinTex != null && !drawGeo("cs_knife_skin", armGeo, skinTex, c, view, proj, skinFx)) return false
    if (shaderOn) drawHandGlow()
    for (k in 0..3) {
        val geo = armorGeo[k]
        val atex = armorTex[k] ?: continue
        if (geo.quads == 0) continue
        if (armorPasses[k] == null) armorPasses[k] = makePass("cs_knife_armor$k")
        val ap = armorPasses[k]!!
        if (!checkPass(ap)) return false
        if (!ap.ready()) {
            gpuError = "the armor draw never ran"
            return false
        }
        ap.write(geo, c, armorTint[k], -1, false)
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
val offGeo = KnGeo()
val armGeo = KnGeo()
var wantHidden = false
var wantInvisible = false
var madeInvisible = false

fun syncInvisible() {
    if (wantInvisible) {
        if (!player.invisible()) player.invisible(true)
        madeInvisible = true
    } else if (madeInvisible) {
        madeInvisible = false
        player.invisible(player.hasEffect("minecraft:invisibility"))
    }
}
var hiddenSelf: Entity? = null

fun shadeK(nx: Float, ny: Float, nz: Float): Float {
    val l1 = kotlin.math.abs(nx * 0.16f + ny * 0.8f - nz * 0.56f)
    val l2 = kotlin.math.abs(-nx * 0.16f + ny * 0.8f + nz * 0.56f)
    return kotlin.math.min(1f, 0.55f + 0.3f * l1 + 0.15f * l2) * writeLight
}

fun packNormal(c: KnCtx, d: FloatArray, o: Int, n: FloatArray, alpha: Int): Int {
    viewNormal(c, d, o, n)
    val len = kotlin.math.sqrt(n[0] * n[0] + n[1] * n[1] + n[2] * n[2]).takeIf { it > 1e-6f } ?: 1f
    fun enc(v: Float): Int = ((v / len * 0.5f + 0.5f) * 255f).toInt().coerceIn(0, 255)
    val k = if (alpha >= 0) alpha.coerceIn(0, 255) else (shadeK(d[o + 5], d[o + 6], d[o + 7]) * 255f).toInt().coerceIn(0, 255)
    return (k shl 24) or (enc(n[0]) shl 16) or (enc(n[1]) shl 8) or enc(n[2])
}

fun shade(color: Int, nx: Float, ny: Float, nz: Float): Int {
    val k = shadeK(nx, ny, nz)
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

class KnCtx(val m: KnMat?, val shrink: Float, val cam: Vec?, val view: FloatArray)

fun makeCtx(first: Boolean, cam: Vec, view: FloatArray, proj: FloatArray): KnCtx {
    if (!first) return KnCtx(null, 1f, cam, view)
    var nearest = Float.MAX_VALUE
    for (geo in listOf(knifeGeo, offGeo, armGeo)) {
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
    knifeGeo.clear()
    offGeo.clear()
    armGeo.clear()
    cubeSink.clear()
    if (!useGpu()) return
    if (nameFor(mainHand) == null && nameFor(offHand) == null) return
    val me = selfEntity()
    val first = firstPersonView(e.camera(), me)
    inFirstPerson = first
    if (first) {
        for (h in hands) equipCheck(h)
        updateSway()
    }
    val ms = mainHand.skin?.takeIf { mainHand.holding }
    val os = offHand.skin?.takeIf { offHand.holding }
    if (ms == null && os == null) return
    if (first) {
        val shaderOn = handShader && FX_SOURCE != null && !fxFailed && GLOW_SOURCE != null && !glowFailed
        val sink = if (shaderOn) cubeSink else null
        if (ms != null) {
            val v = buildFirstPerson(mainHand, ms, mainLeft, inventory.offhand().empty())
            sinkTexture = ms.texture
            emitView(v, knifeGeo, armGeo, sink)
            playCues(mainHand)
        }
        if (os != null) {
            val v = buildFirstPerson(offHand, os, !mainLeft, inventory.held().empty())
            sinkTexture = os.texture
            emitView(v, offGeo, armGeo, sink)
            if (inventory.held().empty()) wantInvisible = true
            playCues(offHand)
        }
        if (!shaderOn) clearGlow()
    } else {
        clearGlow()
        for (h in hands) if (thirdPersonSounds) playCues(h) else skipCues(h)
        if (!drawThirdPerson || me == null) return
        val rig = captureRig(me) ?: return
        if (ms != null) buildThirdPerson(ms, handFrame(rig, e.camera(), mainLeft) ?: return, knifeGeo)
        if (os != null) buildThirdPerson(os, handFrame(rig, e.camera(), !mainLeft) ?: return, offGeo)
        if (gpuReady() && armTexture() != null && buildArmor(rig, e.camera())) {
            wantHidden = true
            if (!world.entityHidden(me)) world.hideEntity(me)
            hiddenSelf = me
            buildPlayer(rig, e.camera(), armGeo)
        } else {
            for (g in armorGeo) g.clear()
        }
    }
    val view = e.viewMatrix()
    val proj = e.projectionMatrix()
    val c = makeCtx(first, e.camera(), view, proj)
    fxDepth = if (first) 0.01f else 1f
    if (first) {
        val layout = (if (mainLeft) 1 else 0) + (if (ms != null) 2 else 0) + (if (os != null) 4 else 0) + (if (inventory.offhand().empty()) 8 else 0) + (if (inventory.held().empty()) 16 else 0) + (if (showArms) 32 else 0) + 64 * ((ms?.texture?.hashCode() ?: 0) * 31 + (os?.texture?.hashCode() ?: 0))
        if (layout != trailLayout) {
            trailLayout = layout
            ringSize = 0
        }
    }
    if (first && cubeSink.count > 0) projectCubes(if (proj[0] != 0f) proj[5] / proj[0] else 16f / 9f, c.shrink)
    if (first) {
        val aspect = if (proj[0] != 0f) proj[5] / proj[0] else 16f / 9f
        val f = 1f / kotlin.math.tan(rad(35f))
        fxTan = floatArrayOf(aspect / f, 1f / f)
    } else {
        fxTan = floatArrayOf(if (proj[0] != 0f) 1f / proj[0] else 1f, if (proj[5] != 0f) 1f / proj[5] else 1f)
    }
    if (drawTextured(c, ms, os, view, proj, first)) {
        val now = clockNanos()
        if (ms != null) mainHand.lastDrawn = now
        if (os != null) offHand.lastDrawn = now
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
    if (ex.message?.contains("not in a world") == true) return
    val text = ex.toString()
    if (reported.add(text)) chat.print("CS Knives error: $text")
}

var lastSelf: Entity? = null

fun guard(block: () -> Unit) {
    try {
        block()
    } catch (ex: Exception) {
        fail(ex)
    }
}

fun worldCheck() {
    val me = selfEntity()
    if (me === lastSelf) return
    lastSelf = me
    val old = hiddenSelf
    hiddenSelf = null
    if (old != null) {
        try {
            if (world.entityHidden(old)) world.showEntity(old)
        } catch (ex: Exception) {
        }
    }
    textureCache.clear()
    skinHandles.clear()
    resourceHandles.clear()
    warmUp.clear()
    resourceWarm.clear()
    for (h in hands) h.reset()
    madeInvisible = false
    clickWindow = 0
}

fun handOn(arm: Arm): KnHand = if ((arm == Arm.LEFT) == mainLeft) mainHand else offHand

fun knifeActive(arm: Arm): Boolean {
    val now = clockNanos()
    val h = handOn(arm)
    return h.holding && now - h.lastDrawn < 250_000_000L
}

fun detectMainArm() {
    val seen = seenArms.toList()
    seenArms.clear()
    if (seen.size != 1) return
    if (inventory.held().empty() || !inventory.offhand().empty()) return
    val left = seen[0] == Arm.LEFT
    if (left == mainLeft) return
    mainLeft = left
    storage.put("main_left", left)
    storage.save()
}

fun resetAnim() {
    val t = clockNanos()
    for (h in hands) {
        if (!h.holding) continue
        val current = h.anim ?: continue
        h.fading = current
        h.fadeStart = t
        h.fadeAt = kotlin.math.min(current.length, (t - h.start) / 1e9f)
        h.anim = null
    }
}

fun warmTextures(e: Render2DEvent) {
    if (warmUp.isEmpty() && resourceWarm.isEmpty()) return
    val r = e.render()
    for (path in warmUp.toList()) {
        if (textureCache[path]?.ready() == true) warmUp.remove(path) else r.image(path, 0f, 0f, 1f, 1f)
    }
    for (id in resourceWarm.toList()) r.texture(id, 0f, 0f, 1f, 1f)
}


val gripCache = HashMap<String, KnV>()

fun pointOf(m: KnMat, x: Float, y: Float, z: Float): KnV {
    val a = m.m
    return KnV(a[0] * x + a[4] * y + a[8] * z + a[12], a[1] * x + a[5] * y + a[9] * z + a[13], a[2] * x + a[6] * y + a[10] * z + a[14])
}

fun gripOffset(s: KnSkin): KnV {
    val slim = slimArms()
    val key = s.texture + if (slim) "|slim" else "|wide"
    gripCache[key]?.let { return it }
    val m = s.model
    val r = m.bone("righthand_pos")
    var result = KnV(0f, 0f, 0f)
    if (r >= 0) {
        val pose = poses(m.bones.size)
        s.anims["static_idle"]?.apply(m, 0f, 1f, pose)
        val posed = poseModel(m, pose)
        val inv = posed[r].copy().invert()
        val handX1 = if (slim) 7f else 8f
        val lo = floatArrayOf(1e9f, 1e9f)
        val hi = floatArrayOf(-1e9f, -1e9f)
        var found = false
        val sc = 1f / 16f
        fun visit(i: Int) {
            val b = m.bones[i]
            if (b.name.endsWith("hand_pos")) return
            for (c in b.cubes) {
                var mat = inv.copy().mul(posed[i])
                if (c.rx != 0f || c.ry != 0f || c.rz != 0f) {
                    mat.translate(c.px * sc, c.py * sc, c.pz * sc)
                    bedrockRotate(mat, c.rx, c.ry, c.rz)
                    mat.translate(-c.px * sc, -c.py * sc, -c.pz * sc)
                }
                val cl = floatArrayOf(1e9f, 1e9f, 1e9f)
                val ch = floatArrayOf(-1e9f, -1e9f, -1e9f)
                for (corner in 0..7) {
                    val p = pointOf(mat, (if (corner and 1 == 0) c.x0 else c.x1) * sc, (if (corner and 2 == 0) c.y0 else c.y1) * sc, (if (corner and 4 == 0) c.z0 else c.z1) * sc)
                    val v = floatArrayOf(p.x * 16f, p.y * 16f, p.z * 16f)
                    for (k in 0..2) {
                        cl[k] = kotlin.math.min(cl[k], v[k])
                        ch[k] = kotlin.math.max(ch[k], v[k])
                    }
                }
                if (ch[0] > 4f && cl[0] < handX1 && ch[1] > 16f && cl[1] < 20f && ch[2] > -2f && cl[2] < 2f) {
                    found = true
                    for (k in 0..1) {
                        lo[k] = kotlin.math.min(lo[k], cl[k])
                        hi[k] = kotlin.math.max(hi[k], ch[k])
                    }
                }
            }
            for (child in b.children) visit(child)
        }
        for (root in m.roots) visit(root)
        if (found) {
            val dx = (4f + handX1) / 2f - (lo[0] + hi[0]) / 2f
            val dy = 18f - (lo[1] + hi[1]) / 2f
            result = KnV(dx.coerceIn(-2f, 2f), dy.coerceIn(-2f, 2f), 0f)
        }
    }
    gripCache[key] = result
    return result
}

fun defaultMenuKey(): Key {
    val k = Key.byName("GRAVE_ACCENT")
    return if (k.isUnknown()) Key.byName("`") else k
}

val KEY_ESCAPE: Key = Key.byName("ESCAPE")
val KEY_BACKSPACE: Key = Key.byName("BACKSPACE")
val KEY_ENTER: Key = Key.byName("ENTER")
val KEY_KP_ENTER: Key = Key.byName("KP_ENTER")
val KEY_V: Key = Key.byName("V")
val KEY_C: Key = Key.byName("C")
val KEY_LCTRL: Key = Key.byName("LEFT_CONTROL")
val KEY_RCTRL: Key = Key.byName("RIGHT_CONTROL")

val C_WIN = 0xC40A0B0E.toInt()
val C_SIDE = 0x38000000
var C_EDGE = 0x26FFFFFF
val C_LINE = 0x14FFFFFF
val C_CARD = 0x0AFFFFFF
var C_CARD_EDGE = 0x1AFFFFFF
val C_FIELD = 0x0FFFFFFF
val C_FIELD_EDGE = 0x1AFFFFFF
var C_FIELD_EDGE_HOVER = 0x2EFFFFFF
val C_FIELD_HOVER = 0x17FFFFFF
val C_TRACK = 0x26FFFFFF
val C_BOX = 0x0DFFFFFF
val C_HOVER_ROW = 0x0FFFFFFF
val C_TOGGLE_OFF = 0x33FFFFFF
var C_TEXT = 0xFFF2F2F2.toInt()
var C_TEXT2 = 0xFFD2D2D2.toInt()
var C_MUTE = 0xFF969696.toInt()
var C_LABEL = 0xFF9A9A9A.toInt()
var C_SIDE_TEXT = 0xFFD9D9D9.toInt()
var C_SEG_OFF = 0xFF8A8A8A.toInt()
var C_DROP_TEXT = 0xFFB0B0B0.toInt()

fun shadeText(c: Int, k: Float): Int {
    val r = (((c shr 16) and 255) * k).toInt().coerceIn(0, 255)
    val g = (((c shr 8) and 255) * k).toInt().coerceIn(0, 255)
    val b = ((c and 255) * k).toInt().coerceIn(0, 255)
    return 0xFF000000.toInt() or (r shl 16) or (g shl 8) or b
}

fun updateTextColors() {
    val base = if (menuColorMode == "Custom") menuText or 0xFF000000.toInt() else 0xFFF2F2F2.toInt()
    val norm = shadeText(base, 1f)
    C_TEXT = norm
    C_TEXT2 = shadeText(norm, 0.868f)
    C_MUTE = shadeText(norm, 0.62f)
    C_LABEL = shadeText(norm, 0.637f)
    C_SIDE_TEXT = shadeText(norm, 0.897f)
    C_SEG_OFF = shadeText(norm, 0.57f)
    C_DROP_TEXT = shadeText(norm, 0.727f)
    val acc = accent()
    C_EDGE = withAlpha(acc, 0x66)
    C_CARD_EDGE = withAlpha(acc, 0x38)
    C_FIELD_EDGE_HOVER = withAlpha(acc, 0x5C)
}

fun menuScaleFactor(): Float = if (menuSizeMode != "Custom") kotlin.math.min(client.theme().menuScale(), 1.25f) else when (menuSize) {
    "125%" -> 1.25f
    "90%" -> 0.9f
    "80%" -> 0.8f
    else -> 1f
}
val C_PREVIEW_BG = 0xFF15161B.toInt()
val TEMPLE_SWATCHES = intArrayOf(0xFFFF5A5A.toInt(), 0xFFFFB340.toInt(), 0xFFFFD60A.toInt(), 0xFF34C759.toInt(), 0xFF5AC8FA.toInt(), 0xFFAF52DE.toInt(), 0xFFFFFFFF.toInt())

val WIN_W = 640f
val WIN_H = 410f
val SIDEBAR = 136f
val TOP = 31f
val PAD = 11f
val GAP = 9f
val CARD_R = 7f
val F_TITLE = 10f
val F_SIDE = 8.8f
val F_SET = 8.3f
val F_VAL = 7.6f
val F_LABEL = 7.4f
val F_CARD = 8f

var menuOpen = false
var menuOpenedAt = 0L
var menuAppear = 0f
var menuTab = 0
var editIndex = -1
var menuScrollPos = 0f
var menuScrollTarget = 0f
var menuContentH = 0f
var lastMenuFrame = 0L
var menuDt = 0.016f
var guiUnit = 1.25f
var mouseUX = 0f
var mouseUY = 0f
var cfgDirty = false
var lastCfgSave = 0L
var listening = 0
var inContent = false
var dryRun = false
var popupLayer = false
var winX = Float.NaN
var winY = Float.NaN
var switchStart = 0L
var switchKey = ""
val contentBox = FloatArray(4)
val menuEases = HashMap<String, Float>()
var dragAction: ((Float, Float) -> Unit)? = null

class KnHit(val x0: Float, val y0: Float, val x1: Float, val y1: Float, val right: Boolean, val run: (Float, Float) -> Unit)

val menuHits = ArrayList<KnHit>()
val nextHits = ArrayList<KnHit>()

class KnDrop(val key: String, val options: List<String>, val selected: String, val pick: (String) -> Unit, val x: Float, val y: Float, val w: Float, val h: Float, val multi: Boolean = false, val isOn: ((String) -> Boolean)? = null, val labelOf: ((String) -> String)? = null, val itemIcons: Boolean = false) {
    var scroll = 0f
    var appear = 0f
}

var dropdown: KnDrop? = null

class KnPopup(val kind: Int, var x: Float, var y: Float, val w: Float, var h: Float, val title: String) {
    var appear = 0f
    var colorGet: (() -> Int)? = null
    var colorSet: ((Int) -> Unit)? = null
    var hsv: FloatArray? = null
    var entry: KnEntry? = null
    val text = StringBuilder()
    var selectAll = false
}

val popups = ArrayList<KnPopup>()
var typing: KnPopup? = null

class KnPreview(val name: String, val entry: KnEntry?, val x: Float, val y: Float, val w: Float, val h: Float, val animated: Boolean, val fade: Float)

val previews = ArrayList<KnPreview>()
var drawEvent: Render2DEvent? = null
var holesOn = false
var previewsLiveAt = 0L
var previewW = 1920f
var previewH = 1080f

fun rd() = drawEvent!!.render()

fun px(v: Float): Float = v * guiUnit

var fadeMul = 1f

fun menuFade(): Float = menuAppear * fadeMul

fun accent(): Int = (if (menuColorMode == "Custom") menuBase else client.theme().accent()) or 0xFF000000.toInt()

fun luma(c: Int): Float = (((c shr 16) and 255) * 0.299f + ((c shr 8) and 255) * 0.587f + (c and 255) * 0.114f) / 255f

fun onAccentDark(): Boolean = luma(accent()) > 0.62f

fun faded(argb: Int): Int {
    val a = (((argb ushr 24) * menuFade()).toInt()).coerceIn(0, 255)
    return (a shl 24) or (argb and 0xFFFFFF)
}

fun fill(x: Float, y: Float, w: Float, h: Float, r: Float, argb: Int) {
    if (dryRun || (argb ushr 24) == 0 || w <= 0f || h <= 0f) return
    val c = faded(argb)
    if ((c ushr 24) == 0) return
    if (r <= 0f) rd().rect(px(x), px(y), px(w), px(h), c) else rd().roundedRect(px(x), px(y), px(w), px(h), px(r), c)
}

fun fillCorners(x: Float, y: Float, w: Float, h: Float, tl: Float, tr: Float, br: Float, bl: Float, argb: Int) {
    if (dryRun || w <= 0f || h <= 0f) return
    val c = faded(argb)
    if ((c ushr 24) == 0) return
    if (tl <= 0f && tr <= 0f && br <= 0f && bl <= 0f) rd().rect(px(x), px(y), px(w), px(h), c) else rd().roundedRect(px(x), px(y), px(w), px(h), px(tl), px(tr), px(br), px(bl), c)
}

fun holeSplit(x: Float, y: Float, w: Float, h: Float, r: Float, piece: (Float, Float, Float, Float, Float, Float, Float, Float) -> Unit) {
    val holes = if (!holesOn) emptyList() else previews.filter { it.x < x + w && it.x + it.w > x && it.y < y + h && it.y + it.h > y }
    if (holes.isEmpty()) {
        piece(x, y, w, h, r, r, r, r)
        return
    }
    val cuts = ArrayList<Float>()
    cuts.add(y)
    cuts.add(y + h)
    for (p in holes) {
        cuts.add(p.y.coerceIn(y, y + h))
        cuts.add((p.y + p.h).coerceIn(y, y + h))
    }
    val ys = cuts.distinct().sorted()
    for (i in 0 until ys.size - 1) {
        val y0 = ys[i]
        val y1 = ys[i + 1]
        if (y1 - y0 < 0.01f) continue
        val mid = (y0 + y1) / 2f
        val spans = holes.filter { it.y <= mid && it.y + it.h >= mid }.map { floatArrayOf(kotlin.math.max(x, it.x), kotlin.math.min(x + w, it.x + it.w)) }.sortedBy { it[0] }
        var cx = x
        val pieces = ArrayList<FloatArray>()
        for (s in spans) {
            if (s[0] > cx) pieces.add(floatArrayOf(cx, s[0]))
            cx = kotlin.math.max(cx, s[1])
        }
        if (cx < x + w) pieces.add(floatArrayOf(cx, x + w))
        for (pc in pieces) {
            val left = pc[0] <= x + 0.01f
            val right = pc[1] >= x + w - 0.01f
            val top = y0 <= y + 0.01f
            val bottom = y1 >= y + h - 0.01f
            piece(pc[0], y0, pc[1] - pc[0], y1 - y0, if (left && top) r else 0f, if (right && top) r else 0f, if (right && bottom) r else 0f, if (left && bottom) r else 0f)
        }
    }
}

fun fillHoled(x: Float, y: Float, w: Float, h: Float, r: Float, argb: Int) {
    if (dryRun) return
    holeSplit(x, y, w, h, r) { px0, py0, pw, ph, tl, tr, br, bl -> fillCorners(px0, py0, pw, ph, tl, tr, br, bl, argb) }
}

fun blurHoled(x: Float, y: Float, w: Float, h: Float, r: Float) {
    if (dryRun) return
    val a = (menuFade() * 255f).toInt().coerceIn(0, 255) shl 24
    holeSplit(x, y, w, h, r) { px0, py0, pw, ph, tl, tr, br, bl ->
        rd().blur(px(px0), px(py0), px(pw), px(ph), px(9f), a, px(tl), px(tr), px(bl), px(br))
    }
}

fun ring(x: Float, y: Float, w: Float, h: Float, r: Float, argb: Int) {
    if (dryRun) return
    val c = faded(argb)
    if ((c ushr 24) == 0) return
    rd().roundedOutline(px(x), px(y), px(w), px(h), px(r), 1f, c)
}

fun gradientV(x: Float, y: Float, w: Float, h: Float, top: Int, bottom: Int) {
    if (dryRun) return
    rd().gradient(px(x), px(y), px(w), px(h), faded(top), faded(bottom), false)
}

fun outlineBox(x: Float, y: Float, w: Float, h: Float, argb: Int) {
    if (dryRun) return
    rd().outline(px(x), px(y), px(w), px(h), 1f, faded(argb))
}

fun weightOf(semi: Boolean): Weight = if (semi) Weight.SEMI_BOLD else Weight.MEDIUM

fun tw(text: String, size: Float, semi: Boolean = false): Float = rd().textWidth(text, px(size), weightOf(semi)) / guiUnit

fun label(text: String, x: Float, cy: Float, size: Float, argb: Int, semi: Boolean = false) {
    if (dryRun || text.isEmpty()) return
    val c = faded(argb)
    if ((c ushr 24) == 0) return
    val h = rd().textHeight(px(size), weightOf(semi))
    rd().text(text, px(x), px(cy) - h / 2f, px(size), c, weightOf(semi))
}

fun fit(text: String, size: Float, semi: Boolean, max: Float): String {
    var t = text
    while (t.length > 3 && tw(t, size, semi) > max) t = t.substring(0, t.length - 2).trimEnd() + "…"
    return t
}

fun icon(name: String, tint: Char, cx: Float, cy: Float, size: Float, themed: Boolean = true) {
    if (dryRun || menuFade() < 0.5f) return
    if (themed && iconsFollow && tint != 'd') {
        val base = stableIconAccent()
        val tex = tintedIcon(name, if (tint == 'w') base else shadeText(base, 0.68f))
        if (tex != null) {
            rd().texture(tex, px(cx - size / 2f), px(cy - size / 2f), px(size), px(size))
            return
        }
    }
    rd().image("$ROOT/gui/${name}_$tint.png", px(cx - size / 2f), px(cy - size / 2f), px(size), px(size))
}

var iconMasks: HashMap<String, ByteArray>? = null
val tintedIcons = HashMap<String, Texture?>()
var iconAccent = -1
var iconAccentSeen = -1
var iconAccentSince = 0L

fun stableIconAccent(): Int {
    val a = accent() and 0xFFFFFF
    val now = clockNanos()
    if (a != iconAccentSeen) {
        iconAccentSeen = a
        iconAccentSince = now
    }
    if (iconAccent < 0 || (a != iconAccent && now - iconAccentSince > 250_000_000L)) iconAccent = a
    return iconAccent or 0xFF000000.toInt()
}

fun loadIconMasks(): HashMap<String, ByteArray> {
    iconMasks?.let { return it }
    val map = HashMap<String, ByteArray>()
    val data = try {
        assets.bytes("$ROOT/gui/icons.mask")
    } catch (ex: Exception) {
        null
    }
    if (data != null) {
        var i = 0
        while (i < data.size) {
            val n = data[i].toInt() and 255
            if (i + 1 + n + 1024 > data.size) break
            val name = data.copyOfRange(i + 1, i + 1 + n).decodeToString()
            map[name] = data.copyOfRange(i + 1 + n, i + 1 + n + 1024)
            i += 1 + n + 1024
        }
    }
    iconMasks = map
    return map
}

fun tintedIcon(name: String, color: Int): Texture? {
    val key = name + "_" + ((color and 0xFFFFFF) or 0x1000000).toString(16).substring(1)
    if (!tintedIcons.containsKey(key)) {
        val mask = loadIconMasks()[name]
        tintedIcons[key] = if (mask == null) null else try {
            client.textures().image("csk_icon_$key", iconPng(mask, color))
        } catch (ex: Exception) {
            null
        }
    }
    val tex = tintedIcons[key] ?: return null
    return if (tex.ready()) tex else null
}

val CRC_TABLE = IntArray(256) { n ->
    var c = n
    repeat(8) { c = if (c and 1 != 0) (0xEDB88320.toInt() xor (c ushr 1)) else c ushr 1 }
    c
}

fun crc32(data: ByteArray, from: Int, to: Int): Int {
    var c = -1
    for (i in from until to) c = CRC_TABLE[(c xor data[i].toInt()) and 255] xor (c ushr 8)
    return c.inv()
}

fun iconPng(mask: ByteArray, rgb: Int): ByteArray {
    val w = 32
    val raw = ByteArray(w * (w * 4 + 1))
    val r = ((rgb shr 16) and 255).toByte()
    val g = ((rgb shr 8) and 255).toByte()
    val b = (rgb and 255).toByte()
    for (y in 0 until w) {
        val o = y * (w * 4 + 1)
        raw[o] = 0
        for (x in 0 until w) {
            val p = o + 1 + x * 4
            raw[p] = r
            raw[p + 1] = g
            raw[p + 2] = b
            raw[p + 3] = mask[y * w + x]
        }
    }
    var a1 = 1
    var a2 = 0
    for (v in raw) {
        a1 = (a1 + (v.toInt() and 255)) % 65521
        a2 = (a2 + a1) % 65521
    }
    val adler = (a2 shl 16) or a1
    val z = ByteArray(2 + 5 + raw.size + 4)
    z[0] = 0x78
    z[1] = 0x01
    z[2] = 1
    z[3] = (raw.size and 255).toByte()
    z[4] = ((raw.size shr 8) and 255).toByte()
    z[5] = (raw.size.inv() and 255).toByte()
    z[6] = ((raw.size.inv() shr 8) and 255).toByte()
    raw.copyInto(z, 7)
    for (k in 0..3) z[7 + raw.size + k] = ((adler ushr (24 - 8 * k)) and 255).toByte()
    val out = ArrayList<Byte>(z.size + 80)
    for (v in intArrayOf(137, 80, 78, 71, 13, 10, 26, 10)) out.add(v.toByte())
    fun chunk(type: String, body: ByteArray) {
        val len = body.size
        for (k in 0..3) out.add(((len ushr (24 - 8 * k)) and 255).toByte())
        val tb = ByteArray(4 + len)
        for (k in 0..3) tb[k] = type[k].code.toByte()
        body.copyInto(tb, 4)
        for (v in tb) out.add(v)
        val c = crc32(tb, 0, tb.size)
        for (k in 0..3) out.add(((c ushr (24 - 8 * k)) and 255).toByte())
    }
    chunk("IHDR", byteArrayOf(0, 0, 0, 32, 0, 0, 0, 32, 8, 6, 0, 0, 0))
    chunk("IDAT", z)
    chunk("IEND", ByteArray(0))
    return out.toByteArray()
}

fun itemIcon(id: String, x: Float, y: Float, size: Float) {
    if (dryRun || menuFade() < 0.5f) return
    rd().item("minecraft:$id", px(x), px(y), px(size))
}

fun popupAt(x: Float, y: Float): KnPopup? {
    for (i in popups.indices.reversed()) {
        val p = popups[i]
        if (x >= p.x && y >= p.y && x <= p.x + p.w && y <= p.y + p.h) return p
    }
    return null
}

fun over(x: Float, y: Float, w: Float, h: Float): Boolean {
    if (dryRun || dropdown != null) return false
    if (!popupLayer && popupAt(mouseUX, mouseUY) != null) return false
    var inside = mouseUX >= x && mouseUY >= y && mouseUX <= x + w && mouseUY <= y + h
    if (inside && inContent) inside = mouseUX >= contentBox[0] && mouseUY >= contentBox[1] && mouseUX <= contentBox[2] && mouseUY <= contentBox[3]
    return inside
}

fun hit(x: Float, y: Float, w: Float, h: Float, right: Boolean = false, run: (Float, Float) -> Unit) {
    if (dryRun) return
    var x0 = x
    var y0 = y
    var x1 = x + w
    var y1 = y + h
    if (inContent) {
        x0 = kotlin.math.max(x0, contentBox[0])
        y0 = kotlin.math.max(y0, contentBox[1])
        x1 = kotlin.math.min(x1, contentBox[2])
        y1 = kotlin.math.min(y1, contentBox[3])
        if (x1 <= x0 || y1 <= y0) return
    }
    nextHits.add(KnHit(x0, y0, x1, y1, right, run))
}

fun ease(key: String, on: Boolean): Float {
    val target = if (on) 1f else 0f
    var v = menuEases[key] ?: target
    if (!dryRun) {
        v += (target - v) * kotlin.math.min(1f, menuDt * 16f)
        if (kotlin.math.abs(target - v) < 0.002f) v = target
        menuEases[key] = v
    }
    return v
}

fun approach(key: String, target: Float, rate: Float): Float {
    var v = menuEases[key] ?: target
    if (!dryRun) {
        v += (target - v) * kotlin.math.min(1f, menuDt * rate)
        if (kotlin.math.abs(target - v) < 0.0005f) v = target
        menuEases[key] = v
    }
    return v
}

fun easeOut(t: Float): Float {
    val k = t.coerceIn(0f, 1f)
    return 1f - (1f - k) * (1f - k) * (1f - k)
}

fun lerpColor(a: Int, b: Int, t: Float): Int {
    val k = t.coerceIn(0f, 1f)
    fun ch(s: Int): Int = ((((a ushr s) and 255) + ((((b ushr s) and 255) - ((a ushr s) and 255)) * k)).toInt()).coerceIn(0, 255) shl s
    return ch(24) or ch(16) or ch(8) or ch(0)
}

fun withAlpha(argb: Int, alpha: Int): Int = (alpha.coerceIn(0, 255) shl 24) or (argb and 0xFFFFFF)

fun changed() {
    cfgDirty = true
}

fun saveIfDirty() {
    if (!cfgDirty) return
    cfgDirty = false
    lastCfgSave = clockNanos()
    saveConfig()
}

fun fmt2(v: Float): String {
    val n = kotlin.math.round(v * 100f).toInt()
    val a = kotlin.math.abs(n)
    return (if (n < 0) "-" else "") + (a / 100) + "." + (a % 100).toString().padStart(2, '0')
}

fun openMenu() {
    if (menuOpen || keys.inputBlocked()) return
    menuOpen = true
    menuOpenedAt = clockNanos()
    dropdown = null
    listening = 0
    keys.unlockCursor()
}

fun closeMenu() {
    if (!menuOpen) return
    menuOpen = false
    dropdown = null
    listening = 0
    dragAction = null
    typing = null
    popups.clear()
    saveIfDirty()
    keys.lockCursor()
}

fun pageSwitched() {
    switchStart = clockNanos()
    dropdown = null
    menuScrollTarget = 0f
    menuScrollPos = 0f
}

fun menuKeyEvent(e: KeyEvent, toggle: Key): Boolean {
    if (!menuOpen) return false
    val k = e.key()
    if (listening != 0) {
        if (!e.pressed()) return true
        if (k == Key.MOUSE_1 || k == Key.MOUSE_2) {
            listening = 0
            return true
        }
        val chosen = if (k == KEY_ESCAPE) Key.UNKNOWN else k
        if (listening == 1) inspectKey = chosen else resetKey = chosen
        listening = 0
        changed()
        saveIfDirty()
        return true
    }
    val t = typing
    if (t != null && !e.mouse()) {
        if (e.pressed() || e.action() == KeyAction.REPEAT) typingKey(t, k)
        return true
    }
    if (e.mouse()) {
        if (k == Key.MOUSE_1 || k == Key.MOUSE_2) {
            if (e.pressed()) menuPress(k == Key.MOUSE_2) else if (e.released() && k == Key.MOUSE_1) menuRelease()
        }
        return true
    }
    if (e.pressed() && k == KEY_ESCAPE) {
        if (popups.isNotEmpty()) {
            popups.removeAt(popups.size - 1)
            typing = null
        } else if (dropdown != null) {
            dropdown = null
        } else {
            closeMenu()
        }
        return true
    }
    if (e.pressed() && k == toggle && clockNanos() - menuOpenedAt > 200_000_000L) {
        closeMenu()
        return true
    }
    return false
}

fun configEnter() {
    typing = null
    if (configNameField.selectAll || configSel in savedConfigs.indices) {
        configNameField.selectAll = false
        if (configSel in savedConfigs.indices && fieldName().isNotBlank()) configAction("Rename")
    } else {
        configAction("Create")
    }
}

fun ctrlHeld(): Boolean = keys.isDown(KEY_LCTRL) || keys.isDown(KEY_RCTRL)

fun typingKey(t: KnPopup, k: Key) {
    val hex = t.kind == 0
    if (ctrlHeld() && k == KEY_V) {
        val clip = try {
            client.clipboard().get()
        } catch (ex: Exception) {
            ""
        }
        if (t.selectAll || hex) t.text.setLength(0)
        t.selectAll = false
        typeText(t, clip.trim())
        return
    }
    if (ctrlHeld() && k == KEY_C) {
        try {
            client.clipboard().set(if (hex) "#" + t.text.toString() else t.text.toString())
        } catch (ex: Exception) {
        }
        return
    }
    when (k) {
        KEY_BACKSPACE -> {
            if (t.selectAll) t.text.setLength(0) else if (t.text.isNotEmpty()) t.text.setLength(t.text.length - 1)
            t.selectAll = false
            if (hex) applyHex(t)
        }
        KEY_ENTER, KEY_KP_ENTER -> if (hex) endHex(t) else if (t.kind == 2) commitRename(t) else configEnter()
        KEY_ESCAPE -> {
            typing = null
            if (hex) endHex(t) else if (t.kind == 2) popups.remove(t)
        }
        else -> {}
    }
}

fun typeText(t: KnPopup, text: String) {
    if (t.kind == 0) {
        if (t.selectAll) t.text.setLength(0)
        t.selectAll = false
        for (ch in text) if (t.text.length < 8 && (ch in '0'..'9' || ch in 'a'..'f' || ch in 'A'..'F')) t.text.append(ch.uppercaseChar())
        applyHex(t)
        return
    }
    if (t.selectAll) t.text.setLength(0)
    t.selectAll = false
    for (ch in text) if (ch >= ' ' && ch != ';' && ch != ',' && t.text.length < 32) t.text.append(ch)
}

fun parseHex(s: String): Long? {
    var v = 0L
    for (ch in s) {
        val d = when (ch) {
            in '0'..'9' -> ch - '0'
            in 'A'..'F' -> ch - 'A' + 10
            in 'a'..'f' -> ch - 'a' + 10
            else -> return null
        }
        v = v * 16 + d
    }
    return v
}

fun applyHex(t: KnPopup) {
    val set = t.colorSet ?: return
    val get = t.colorGet ?: return
    val s = t.text.toString()
    val v = parseHex(s) ?: return
    val c = when (s.length) {
        6 -> (get() and 0xFF000000.toInt()) or v.toInt()
        8 -> ((v and 0xFF).toInt() shl 24) or ((v shr 8).toInt() and 0xFFFFFF)
        3 -> {
            val r = ((v shr 8) and 15).toInt() * 17
            val g = ((v shr 4) and 15).toInt() * 17
            val b = (v and 15).toInt() * 17
            (get() and 0xFF000000.toInt()) or (r shl 16) or (g shl 8) or b
        }
        else -> return
    }
    set(c)
    t.hsv = null
    changed()
}

fun endHex(t: KnPopup) {
    applyHex(t)
    if (typing === t) typing = null
    t.selectAll = false
    saveIfDirty()
}

fun overMenu(): Boolean {
    if (dropdown != null || popupAt(mouseUX, mouseUY) != null) return true
    return mouseUX >= winX && mouseUY >= winY && mouseUX <= winX + WIN_W && mouseUY <= winY + WIN_H
}

fun menuChar(text: String): Boolean {
    if (!menuOpen) return false
    val t = typing ?: return false
    typeText(t, text)
    return true
}

fun bindKeyEvent(e: KeyEvent) {
    if (menuOpen || !e.pressed() || keys.inputBlocked()) return
    val k = e.key()
    if (k.isUnknown()) return
    if (k == inspectKey) startInspect()
    if (k == resetKey) resetAnim()
}

fun menuPress(right: Boolean) {
    val x = keys.mouseX() / guiUnit
    val y = keys.mouseY() / guiUnit
    val drop = dropdown
    if (drop != null) {
        val r = dropRect(drop)
        if (x >= r[0] && x <= r[0] + r[2] && y >= r[1] && y <= r[1] + r[3]) {
            val i = ((y - r[1] - 2f + drop.scroll) / dropRowH(drop)).toInt()
            if (i in drop.options.indices) {
                drop.pick(drop.options[i])
                changed()
                if (drop.multi) {
                    saveIfDirty()
                    return
                }
            } else if (drop.multi) {
                return
            }
        }
        dropdown = null
        saveIfDirty()
        return
    }
    if (typing === configNameField) typing = null
    val top = popupAt(x, y)
    if (top == null && popups.isNotEmpty()) {
        popups.clear()
        typing = null
    }
    for (i in menuHits.indices.reversed()) {
        val h = menuHits[i]
        if (h.right != right) continue
        if (x >= h.x0 && x <= h.x1 && y >= h.y0 && y <= h.y1) {
            h.run(x, y)
            return
        }
    }
}

fun menuRelease() {
    if (dragAction != null) {
        dragAction = null
        saveIfDirty()
    }
}

fun menuScroll(amount: Float): Boolean {
    if (!menuOpen) return false
    val drop = dropdown
    if (drop != null) {
        val max = kotlin.math.max(0f, drop.options.size * dropRowH(drop) + 4f - dropRect(drop)[3])
        drop.scroll = (drop.scroll - amount * dropRowH(drop) * 2f).coerceIn(0f, max)
        return true
    }
    if (popupAt(mouseUX, mouseUY) != null) return true
    if (!overMenu()) return false
    menuScrollTarget -= amount * 32f
    return true
}

fun dropRowH(d: KnDrop): Float = if (d.itemIcons) 18f else 15f

fun dropRect(d: KnDrop): FloatArray {
    val row = dropRowH(d)
    val h = kotlin.math.min(d.options.size * row + 4f, row * 10f + 4f)
    var y = d.y + d.h + 3f
    val screenH = (drawEvent?.height() ?: 1080f) / guiUnit
    if (y + h > screenH - 6f) y = kotlin.math.max(6f, d.y - 3f - h)
    return floatArrayOf(d.x, y, d.w, h)
}

fun openDrop(d: KnDrop) {
    if (dryRun) return
    if (dropdown?.key == d.key) {
        dropdown = null
        return
    }
    val idx = d.options.indexOf(d.selected)
    if (idx >= 0) {
        val visible = dropRect(d)[3]
        d.scroll = (idx * dropRowH(d) - visible / 2f + dropRowH(d)).coerceIn(0f, kotlin.math.max(0f, d.options.size * dropRowH(d) + 4f - visible))
    }
    dropdown = d
}

val glassSource: String? = try {
    assets.text("$ROOT/shaders/gui_glass.fsh")?.takeIf { it.contains("void main") }
} catch (ex: Exception) {
    null
}
val glassShaders = ArrayList<Shader?>()
var glassUsed = 0

fun nextGlass(): Shader? {
    val src = glassSource ?: return null
    if (glassUsed >= 6) return null
    while (glassShaders.size <= glassUsed) glassShaders.add(shader("cs_knife_gui_glass" + (if (glassShaders.isEmpty()) "" else "_${glassShaders.size}"), src))
    return glassShaders[glassUsed++]
}

fun glassPanel(x: Float, y: Float, w: Float, h: Float, r: Float, shadow: Float = 1f, alpha: Float = 1f, margin: Float = 26f, tint: Float = 0f) {
    if (dryRun) return
    val sh = nextGlass() ?: return
    val err = sh.error()
    if (err != null && err.isNotBlank()) return
    sh.set("u_size", px(w + margin * 2f), px(h + margin * 2f))
    sh.set("u_box", px(w), px(h))
    sh.set("u_radius", px(r))
    sh.set("u_fade", menuFade() * alpha)
    sh.set("u_unit", guiUnit)
    sh.set("u_shadow", shadow)
    val acc = accent()
    sh.set("u_tint", ((acc shr 16) and 255) / 255f, ((acc shr 8) and 255) / 255f, (acc and 255) / 255f, tint)
    rd().shader(sh, px(x - margin), px(y - margin), px(w + margin * 2f), px(h + margin * 2f))
}

fun drawMenu(e: Render2DEvent) {
    val now = clockNanos()
    menuDt = if (lastMenuFrame == 0L) 0.016f else ((now - lastMenuFrame) / 1e9f).coerceIn(0f, 0.1f)
    lastMenuFrame = now
    menuAppear = (menuAppear + (if (menuOpen) 1f else -1f) * menuDt / 0.18f).coerceIn(0f, 1f)
    if (cfgDirty && dragAction == null && now - lastCfgSave > 2_000_000_000L) saveIfDirty()
    if (menuOpen && game.screenOpen()) {
        menuOpen = false
        dropdown = null
        listening = 0
        dragAction = null
        typing = null
        popups.clear()
        saveIfDirty()
    }
    if (menuAppear <= 0f) {
        menuHits.clear()
        previews.clear()
        return
    }
    drawEvent = e
    val sw = e.width()
    val sh = e.height()
    updateTextColors()
    val scale = menuScaleFactor().coerceIn(0.5f, 3f)
    guiUnit = (sh / 1080f * 1.2f * scale).coerceAtLeast(0.5f)
    guiUnit = kotlin.math.min(guiUnit, kotlin.math.min((sw - 20f) / WIN_W, (sh - 20f) / WIN_H)).coerceAtLeast(0.4f)
    mouseUX = keys.mouseX() / guiUnit
    mouseUY = keys.mouseY() / guiUnit
    val drag = dragAction
    if (drag != null && menuOpen) drag(mouseUX, mouseUY)
    val screenW = sw / guiUnit
    val screenH = sh / guiUnit
    if (winX.isNaN()) {
        winX = kotlin.math.round((screenW - WIN_W) / 2f)
        winY = kotlin.math.round((screenH - WIN_H) / 2f)
    }
    winX = winX.coerceIn(0f, kotlin.math.max(0f, screenW - WIN_W))
    winY = winY.coerceIn(0f, kotlin.math.max(0f, screenH - WIN_H))
    val t = easeOut(menuAppear)
    val x = winX
    val y = winY + (1f - t) * 8f
    contentBox[0] = x + SIDEBAR + 1f
    contentBox[1] = y + TOP + 1f
    contentBox[2] = x + WIN_W
    contentBox[3] = y + WIN_H - 1f
    menuScrollPos += (menuScrollTarget - menuScrollPos) * kotlin.math.min(1f, menuDt * 14f)
    nextHits.clear()
    previews.clear()
    glassUsed = 0
    dryRun = true
    drawContent()
    dryRun = false
    previewW = sw
    previewH = sh
    holesOn = previews.isNotEmpty() && now - previewsLiveAt < 250_000_000L
    val r = rd()
    blurHoled(x, y, WIN_W, WIN_H, 14f)
    fillHoled(x, y, WIN_W, WIN_H, 14f, C_WIN)
    fillCorners(x, y, SIDEBAR, WIN_H, 14f, 0f, 0f, 14f, C_SIDE)
    fill(x + SIDEBAR, y, 1f, WIN_H, 0f, C_EDGE)
    hit(x, y, SIDEBAR, TOP + 22f) { mx, my -> startWindowDrag(mx, my) }
    hit(x + SIDEBAR, y, WIN_W - SIDEBAR, TOP) { mx, my -> startWindowDrag(mx, my) }
    glassPanel(x, y, WIN_W, WIN_H, 14f, tint = 1f)
    ring(x, y, WIN_W, WIN_H, 14f, C_EDGE)
    drawSidebar(x, y)
    drawTopBar(x + SIDEBAR + 1f, y, WIN_W - SIDEBAR - 1f)
    r.pushScissor(px(contentBox[0]), px(contentBox[1]), px(contentBox[2] - contentBox[0]), px(contentBox[3] - contentBox[1]))
    drawContent()
    r.popScissor()
    val viewH = contentBox[3] - contentBox[1]
    val maxScroll = kotlin.math.max(0f, menuContentH - viewH + PAD * 2f)
    menuScrollTarget = menuScrollTarget.coerceIn(0f, maxScroll)
    if (maxScroll > 0f) {
        val trackH = viewH - 8f
        val barH = kotlin.math.max(18f, trackH * (trackH / (trackH + maxScroll)))
        val barY = contentBox[1] + 4f + (trackH - barH) * (menuScrollPos / maxScroll).coerceIn(0f, 1f)
        fill(x + WIN_W - 5f, barY, 2f, barH, 1f, 0x59FFFFFF)
    }
    popupLayer = true
    for (p in popups.toList()) drawPopup(p)
    popupLayer = false
    val d = dropdown
    if (d != null) drawDropdown(d)
    menuHits.clear()
    if (menuOpen) menuHits.addAll(nextHits)
}

fun startWindowDrag(mx: Float, my: Float) {
    val ox = mx - winX
    val oy = my - winY
    dragAction = { nx, ny ->
        winX = nx - ox
        winY = ny - oy
    }
}

fun pageKey(): String = "$menuTab/$editIndex"

fun drawContent() {
    inContent = true
    val key = pageKey()
    if (key != switchKey) {
        if (!dryRun) {
            switchKey = key
            switchStart = clockNanos()
        }
    }
    val cx = contentBox[0] + PAD
    val cy = contentBox[1] + PAD - menuScrollPos
    val cw = contentBox[2] - contentBox[0] - PAD * 2f
    when {
        menuTab == 0 && editIndex >= 0 && editIndex < entries.size -> drawEditor(cx, cy, cw, entries[editIndex])
        menuTab == 0 -> drawSkinGrid(cx, cy, cw)
        menuTab == 2 -> drawMisc(cx, cy, cw)
        menuTab == 3 -> drawConfigs(cx, cy, cw)
        else -> drawSettings(cx, cy, cw)
    }
    fadeMul = 1f
    inContent = false
}

fun stagger(index: Int): Float {
    val since = (clockNanos() - switchStart) / 1e9f
    return easeOut((since * 1.6f / 0.45f - kotlin.math.min(index, 14) * 0.05f) / 0.55f)
}

fun drawSidebar(x: Float, y: Float) {
    label("CSGO Knives", x + 11f, y + 16f, F_TITLE, C_TEXT, true)
    val tx = x + 11f + tw("CSGO Knives", F_TITLE, true) + 4.5f
    label("BY @JUICYLEG", tx, y + 16.5f, 5.1f, C_LABEL, true)
    label("Menu", x + 9f, y + 44f, F_LABEL, C_LABEL)
    val tabs = listOf(Triple("swords", "Skin Changer", 0), Triple("box", "Misc", 2), Triple("folder", "Configs", 3), Triple("settings", "Settings", 1))
    val first = y + 44f + 22f
    val sel = tabs.indexOfFirst { it.third == menuTab }.coerceAtLeast(0)
    val pillY = approach("side-pill", first + sel * SIDE_STEP, 16f)
    val pillX = x + 6f
    val pillW = SIDEBAR - 12f
    liquidPill(pillX, pillY - SIDE_ROW / 2f, pillW, SIDE_ROW, 1f, true)
    for ((i, t) in tabs.withIndex()) {
        sideRow(x, first + i * SIDE_STEP, t.first, t.second, menuTab == t.third) {
            if (menuTab != t.third || editIndex >= 0) {
                menuTab = t.third
                editIndex = -1
                pageSwitched()
            }
        }
    }
}

val SIDE_ROW = 26f
val SIDE_STEP = 30f

fun liquidPill(x: Float, y: Float, w: Float, h: Float, strength: Float, tinted: Boolean) {
    if (dryRun || strength <= 0.01f) return
    val r = h / 2f
    val acc = accent()
    if (tinted) fill(x, y, w, h, r, withAlpha(acc, (0x3D * strength).toInt()))
    fill(x, y, w, h, r, withAlpha(0xFFFFFF, ((if (tinted) 0x0D else 0x10) * strength).toInt()))
    val sheenH = h * 0.46f
    fill(x + 3f, y + 1.5f, w - 6f, sheenH, sheenH / 2f, withAlpha(0xFFFFFF, (0x12 * strength).toInt()))
    fill(x + r * 0.6f, y + h - 3.2f, w - r * 1.2f, 1.4f, 0.7f, withAlpha(if (tinted) acc else 0xFFFFFF, ((if (tinted) 0x55 else 0x14) * strength).toInt()))
    glassPanel(x, y, w, h, r, 0.35f, strength, 10f, if (tinted) 0.7f else 0f)
    ring(x, y, w, h, r, withAlpha(if (tinted) acc else 0xFFFFFF, ((if (tinted) 0x6B else 0x1F) * strength).toInt()))
}

fun sideRow(x: Float, cy: Float, iconName: String, text: String, selected: Boolean, action: () -> Unit) {
    val rh = SIDE_ROW
    val top = cy - rh / 2f
    val hov = ease("rowh-$text", over(x + 6f, top, SIDEBAR - 12f, rh) && !selected)
    val lit = ease("rowsel-$text", selected)
    liquidPill(x + 6f, top, SIDEBAR - 12f, rh, hov * 0.8f, false)
    icon(iconName, 'w', x + 19f, cy, 9.5f)
    label(text, x + 30f, cy, F_SIDE + 0.3f, lerpColor(C_SIDE_TEXT, C_TEXT, kotlin.math.max(lit, hov)), true)
    hit(x + 6f, top, SIDEBAR - 12f, rh) { _, _ -> action() }
}

fun entryTitle(e: KnEntry): String = if (e.name.isNotBlank()) e.name else knifeTitle(e.knife)

fun knifeTitle(name: String): String {
    val skin = knifeSkin(name)
    return if (skin == DEFAULT_SKIN) knifeBase(name) else "${knifeBase(name)} | $skin"
}

fun drawTopBar(x: Float, y: Float, w: Float) {
    fill(x, y + TOP, w, 1f, 0f, C_LINE)
    val cy = y + TOP / 2f
    val editing = menuTab == 0 && editIndex >= 0 && editIndex < entries.size
    var tx = x + 13f
    if (editing) {
        val backOver = over(x + 8f, cy - 7.5f, 15f, 15f)
        if (backOver) fill(x + 8f, cy - 7.5f, 15f, 15f, 4.5f, C_HOVER_ROW)
        icon("back", 'w', x + 15.5f, cy, 9f)
        hit(x + 8f, cy - 7.5f, 15f, 15f) { _, _ ->
            editIndex = -1
            pageSwitched()
        }
        fill(x + 30f, cy - 5.5f, 1f, 11f, 0f, C_FIELD_EDGE_HOVER)
        tx = x + 38f
    }
    val title = when {
        editing -> entryTitle(entries[editIndex])
        menuTab == 0 -> "Skin Changer"
        menuTab == 2 -> "Misc"
        menuTab == 3 -> "Configs"
        else -> "Settings"
    }
    label(title, tx, cy, F_SET + 0.6f, C_TEXT, true)
    if (editing) {
        val e = entries[editIndex]
        if (e.name.isNotBlank()) label(knifeTitle(e.knife), tx + tw(title, F_SET + 0.6f, true) + 6f, cy, F_VAL, C_MUTE)
        val bx = x + w - 24f
        val delOver = over(bx - 7.5f, cy - 7.5f, 15f, 15f)
        if (delOver) fill(bx - 7.5f, cy - 7.5f, 15f, 15f, 4.5f, C_HOVER_ROW)
        icon("trash", if (delOver) 'w' else 'm', bx, cy, 9f)
        hit(bx - 7.5f, cy - 7.5f, 15f, 15f) { _, _ -> deleteEntry(e) }
        val nx = bx - 19f
        val renOver = over(nx - 7.5f, cy - 7.5f, 15f, 15f)
        if (renOver) fill(nx - 7.5f, cy - 7.5f, 15f, 15f, 4.5f, C_HOVER_ROW)
        icon("pencil", if (renOver) 'w' else 'm', nx, cy, 9f)
        hit(nx - 7.5f, cy - 7.5f, 15f, 15f) { mx, my -> openRename(e, mx - 60f, my + 12f) }
    } else if (menuTab == 0) {
        val count = "${entries.size} ${if (entries.size == 1) "skin" else "skins"}"
        label(count, tx + tw(title, F_SET + 0.6f, true) + 6f, cy, F_VAL, C_MUTE)
    }
}

fun deleteEntry(e: KnEntry) {
    entries.remove(e)
    val keep = entries.map { it.knife }.toHashSet()
    previewModels.keys.retainAll(keep)
    if (editIndex >= entries.size || (editIndex >= 0 && entries.getOrNull(editIndex) !== e)) editIndex = -1
    editIndex = -1
    popups.clear()
    typing = null
    pageSwitched()
    changed()
    saveIfDirty()
}

val DEFAULT_SKIN = "Default"

fun knifeBase(name: String): String = name.substringBefore(" | ")

fun knifeSkin(name: String): String = name.substringAfter(" | ", DEFAULT_SKIN)

val KNIFE_BASES: List<String> = KNIFE_NAMES.map { knifeBase(it) }.distinct()

fun skinsOf(base: String): List<String> = KNIFE_NAMES.filter { knifeBase(it) == base }.map { knifeSkin(it) }

fun fullName(base: String, skin: String): String = if (skin == DEFAULT_SKIN) base else "$base | $skin"

fun thumbPath(name: String): String? {
    for (k in BUILT_IN) if (k[0] == name) return "$ROOT/gui/thumbs/${k[3]}.png"
    return null
}

fun previewSlot(name: String, entry: KnEntry?, x: Float, y: Float, w: Float, h: Float, animated: Boolean) {
    if (dryRun) {
        val x0 = kotlin.math.max(x, contentBox[0])
        val y0 = kotlin.math.max(y, contentBox[1])
        val x1 = kotlin.math.min(x + w, contentBox[2])
        val y1 = kotlin.math.min(y + h, contentBox[3] - 15f)
        if (x1 - x0 > 1f && y1 - y0 > 1f && previewsReady()) previews.add(KnPreview(name, entry, x0, y0, x1 - x0, y1 - y0, animated, menuFade()))
        return
    }
    if (holesOn && previews.any { kotlin.math.abs(it.x - kotlin.math.max(x, contentBox[0])) < 0.01f && kotlin.math.abs(it.y - kotlin.math.max(y, contentBox[1])) < 0.01f }) {
        outlineBox(x, y, w, h, 0x14FFFFFF)
        return
    }
    fill(x, y, w, h, 0f, C_PREVIEW_BG)
    val path = thumbPath(name)
    if (path == null || menuFade() < 0.5f) {
        icon("swords", 'm', x + w / 2f, y + h / 2f, kotlin.math.min(w, h) * 0.4f)
        return
    }
    var dw = w * 0.9f
    var dh = dw / 2f
    if (dh > h * 0.9f) {
        dh = h * 0.9f
        dw = dh * 2f
    }
    rd().image(path, px(x + (w - dw) / 2f), px(y + (h - dh) / 2f), px(dw), px(dh))
}

fun drawSkinGrid(x: Float, y: Float, w: Float) {
    val cols = if (w >= 440f) 4 else 3
    val cardW = (w - GAP * (cols - 1)) / cols
    val cardH = 112f
    val total = entries.size + 1
    for (i in 0 until total) {
        val col = i % cols
        val row = i / cols
        val a = stagger(i)
        fadeMul = a
        val cx = x + col * (cardW + GAP)
        val cy = y + row * (cardH + GAP) + (1f - a) * 8f
        if (cy + cardH < contentBox[1] - 4f || cy > contentBox[3] + 4f) continue
        if (i == 0) addCard(cx, cy, cardW, cardH) else skinCard(i - 1, cx, cy, cardW, cardH)
    }
    fadeMul = 1f
    val rows = (total + cols - 1) / cols
    menuContentH = rows * cardH + (rows - 1) * GAP
}

fun addCard(x: Float, y: Float, w: Float, h: Float) {
    val hov = ease("card-add", over(x, y, w, h))
    fill(x, y, w, h, CARD_R, lerpColor(C_CARD, C_FIELD_HOVER, hov))
    ring(x, y, w, h, CARD_R, lerpColor(C_CARD_EDGE, C_FIELD_EDGE_HOVER, hov))
    val d = 25f
    fill(x + w / 2f - d / 2f, y + h / 2f - d / 2f - 8f, d, d, d / 2f, lerpColor(0x17FFFFFF, withAlpha(accent(), 0x40), hov))
    icon("plus", 'w', x + w / 2f, y + h / 2f - 8f, 11.5f)
    val text = "Add skin"
    label(text, x + (w - tw(text, F_CARD, true)) / 2f, y + h / 2f + 15f, F_CARD, lerpColor(C_TEXT2, C_TEXT, hov), true)
    hit(x, y, w, h) { _, _ ->
        val held = inventory.held()
        val e = KnEntry("Karambit")
        val id = if (held.empty()) "" else held.id().substringAfter(':')
        if (id in REPLACEABLE && entryFor(id) == null) e.items.add(id)
        entries.add(e)
        editIndex = entries.size - 1
        pageSwitched()
        changed()
    }
}

fun skinCard(index: Int, x: Float, y: Float, w: Float, h: Float) {
    val e = entries[index]
    val hov = ease("card-$index", over(x, y, w, h))
    holeSplit(x, y, w, h, CARD_R) { px0, py0, pw, ph, tl, tr, br, bl -> fillCorners(px0, py0, pw, ph, tl, tr, br, bl, lerpColor(C_CARD, C_FIELD_HOVER, hov)) }
    ring(x, y, w, h, CARD_R, lerpColor(C_CARD_EDGE, C_FIELD_EDGE_HOVER, hov))
    previewSlot(e.knife, e, x + 8f, y + 14f, w - 16f, 52f, false)
    label(fit(entryTitle(e), F_CARD, true, w - 26f), x + 8f, y + 78f, F_CARD, C_TEXT, true)
    val items = ITEM_ORDER.filter { it in e.items }
    if (items.isEmpty()) {
        label("No items", x + 8f, y + 96f, F_LABEL, C_MUTE)
    } else {
        val size = 11f
        val maxShown = ((w - 16f) / (size + 2f)).toInt()
        val shown = if (items.size > maxShown) maxShown - 1 else items.size
        for (k in 0 until shown) itemIcon(items[k], x + 8f + k * (size + 2f), y + 90.5f, size)
        if (shown < items.size) label("+${items.size - shown}", x + 9f + shown * (size + 2f), y + 96f, F_LABEL, C_MUTE, true)
    }
    if (e.chams) {
        val sw = 5.5f
        fill(x + w - 8f - sw, y + 78f - sw / 2f, sw, sw, sw / 2f, e.color or 0xFF000000.toInt())
    }
    hit(x, y, w, h) { _, _ ->
        editIndex = index
        pageSwitched()
    }
    hit(x, y, w, h, true) { mx, my -> openContext(e, mx, my) }
}

fun openContext(e: KnEntry, mx: Float, my: Float) {
    popups.removeAll { it.kind != 0 }
    typing = null
    val p = KnPopup(1, mx, my, 112f, 0f, entryTitle(e))
    p.entry = e
    p.h = 30f + 2f * 19f + 6f
    popups.add(p)
}

fun openRename(e: KnEntry, x: Float, y: Float) {
    popups.removeAll { it.kind != 0 }
    val p = KnPopup(2, x, y, 170f, 74f, "Rename")
    p.entry = e
    p.text.append(e.name)
    popups.add(p)
    typing = p
}

fun commitRename(p: KnPopup) {
    if (p.kind != 2) return
    val e = p.entry
    if (e != null) {
        e.name = cleanName(p.text.toString().trim())
        changed()
        saveIfDirty()
    }
    popups.remove(p)
    typing = null
}

fun openColor(title: String, get: () -> Int, set: (Int) -> Unit, mx: Float, my: Float) {
    popups.removeAll { it.kind == 0 && it.title == title }
    val p = KnPopup(0, mx, my, 200f, 0f, title)
    p.colorGet = get
    p.colorSet = set
    p.h = 32f + 64f + 10f + 11f + 10f + 18f + 10f
    popups.add(p)
}

fun sectionCard(key: String, index: Int, x: Float, y: Float, w: Float, title: String, iconName: String, toggle: Boolean?, onToggle: (() -> Unit)?, body: (Float, Float, Float) -> Float): Float {
    val head = 27f
    val inner = w - 21f
    val wasDry = dryRun
    dryRun = true
    val bodyH = body(x + 10.5f, -10000f, inner)
    dryRun = wasDry
    val h = head + bodyH + 5f
    val a = stagger(index)
    val saveFade = fadeMul
    fadeMul = a
    val yy = y + (1f - a) * 8f
    if (yy + h >= contentBox[1] - 4f && yy <= contentBox[3] + 4f) {
        holeSplit(x, yy, w, h, CARD_R) { px0, py0, pw, ph, tl, tr, br, bl -> fillCorners(px0, py0, pw, ph, tl, tr, br, bl, C_CARD) }
        ring(x, yy, w, h, CARD_R, if (over(x, yy, w, h)) C_FIELD_EDGE_HOVER else C_CARD_EDGE)
        val hy = yy + head / 2f
        icon(iconName, 'w', x + 15f, hy, 9.5f)
        label(title, x + 24.5f, hy, F_SET + 1f, C_TEXT, true)
        if (toggle != null && onToggle != null) {
            val swW = 18f
            val swX = x + w - 10.5f - swW
            toggleSwitch(swX, hy - 5.25f, swW, 10.5f, toggle, "sw-$key")
            hit(swX - 2f, hy - 7.5f, swW + 4f, 15f) { _, _ ->
                onToggle()
                changed()
                saveIfDirty()
            }
        }
        fill(x + 10.5f, yy + head - 1f, inner, 1f, 0f, C_LINE)
        body(x + 10.5f, yy + head + 3.5f, inner)
    }
    fadeMul = saveFade
    return h
}

fun toggleSwitch(x: Float, y: Float, w: Float, h: Float, on: Boolean, key: String) {
    val t = ease(key, on)
    fill(x, y, w, h, h / 2f, lerpColor(C_TOGGLE_OFF, accent(), t))
    val knob = h - 3f
    val knobOn = if (onAccentDark()) 0xFF0A0A0A.toInt() else 0xFFFFFFFF.toInt()
    fill(x + 1.5f + (w - knob - 3f) * t, y + 1.5f, knob, knob, knob / 2f, lerpColor(0xFF8A8A8A.toInt(), knobOn, t))
}

fun drawing(y: Float): Boolean = y > -9000f

fun checkRow(x: Float, y: Float, w: Float, text: String, value: Boolean, key: String, set: (Boolean) -> Unit): Float {
    val h = 23f
    if (!drawing(y)) return h
    val cy = y + h / 2f
    val hov = over(x - 4f, y, w + 8f, h)
    label(text, x, cy, F_SET, if (hov) C_TEXT else C_TEXT2, true)
    val t = ease(key, value)
    val cb = 9.5f
    val bx = x + w - cb
    fill(bx, cy - cb / 2f, cb, cb, 2.8f, lerpColor(C_BOX, accent(), t))
    if (t < 0.99f) ring(bx, cy - cb / 2f, cb, cb, 2.8f, withAlpha(0x3A3A3A, (255 * (1f - t)).toInt()))
    if (t > 0.3f) icon("check", if (onAccentDark()) 'd' else 'w', bx + cb / 2f, cy, 7f, false)
    hit(x - 4f, y, w + 8f, h) { _, _ ->
        set(!value)
        changed()
        saveIfDirty()
    }
    return h
}

fun sliderRow(x: Float, y: Float, w: Float, text: String, value: Float, min: Float, max: Float, step: Float, shown: String, key: String, set: (Float) -> Unit): Float {
    val h = 29f
    if (!drawing(y)) return h
    val ty = y + 7.5f
    label(text, x, ty, F_SET, C_TEXT2, true)
    label(shown, x + w - tw(shown, F_VAL), ty, F_VAL, C_LABEL)
    val target = ((value - min) / (max - min)).coerceIn(0f, 1f)
    val frac = approach("$key/v", target, if (dragAction != null) 60f else 18f)
    val sy = y + 21f
    val acc = accent()
    fill(x, sy - 1.25f, w, 2.5f, 1.25f, C_TRACK)
    fill(x, sy - 1.25f, kotlin.math.max(2.5f, w * frac), 2.5f, 1.25f, acc)
    val kx = x + w * frac
    val k = 8f
    fill(kx - k / 2f, sy - k / 2f, k, k, k / 2f, 0xFF0A0A0A.toInt())
    fill(kx - k / 2f + 1.2f, sy - k / 2f + 1.2f, k - 2.4f, k - 2.4f, (k - 2.4f) / 2f, 0xFFF5F5F5.toInt())
    val apply: (Float, Float) -> Unit = { mx, _ ->
        val f = ((mx - x) / w).coerceIn(0f, 1f)
        var v = min + (max - min) * f
        if (step > 0f) v = min + kotlin.math.round((v - min) / step) * step
        set(v.coerceIn(min, max))
        changed()
    }
    hit(x - 4f, sy - 6.5f, w + 8f, 13f) { mx, my ->
        apply(mx, my)
        dragAction = apply
    }
    return h
}

fun fieldBox(x: Float, y: Float, w: Float, h: Float, hover: Boolean) {
    fill(x, y, w, h, 6f, if (hover) C_FIELD_HOVER else C_FIELD)
    ring(x, y, w, h, 6f, if (hover) C_FIELD_EDGE_HOVER else C_FIELD_EDGE)
}

fun dropRow(x: Float, y: Float, w: Float, text: String, options: List<String>, value: String, key: String, set: (String) -> Unit): Float {
    val h = 38f
    if (!drawing(y)) return h
    label(text, x, y + 7.5f, F_SET, C_TEXT2, true)
    val by = y + 15.5f
    val bh = 18f
    val open = dropdown?.key == key
    fieldBox(x, by, w, bh, open || over(x, by, w, bh))
    label(value, x + 7.5f, by + bh / 2f, F_SET, C_TEXT, true)
    icon("chevrons", 'm', x + w - 9.5f, by + bh / 2f, 8f)
    hit(x, by, w, bh) { _, _ -> openDrop(KnDrop(key, options, value, set, x, by, w, bh)) }
    return h
}

fun segmentRow(x: Float, y: Float, w: Float, text: String, options: List<String>, value: String, key: String, set: (String) -> Unit): Float {
    val h = 38f
    if (!drawing(y)) return h
    label(text, x, y + 7.5f, F_SET, C_TEXT2, true)
    val by = y + 15.5f
    val bh = 18f
    fill(x, by, w, bh, 6f, C_FIELD_HOVER)
    val seg = (w - 4f) / options.size
    val sel = options.indexOf(value).coerceAtLeast(0)
    val at = approach("$key/seg", sel.toFloat(), 16f)
    val acc = accent()
    fill(x + 2f + seg * at, by + 2f, seg, bh - 4f, 4.5f, withAlpha(acc, 0x38))
    ring(x + 2f + seg * at, by + 2f, seg, bh - 4f, 4.5f, withAlpha(acc, 0x8C))
    for ((i, opt) in options.withIndex()) {
        val sx = x + 2f + seg * i
        label(opt, sx + (seg - tw(opt, F_VAL + 0.4f)) / 2f, by + bh / 2f, F_VAL + 0.4f, if (i == sel) C_TEXT else C_SEG_OFF)
        hit(sx, by, seg, bh) { _, _ ->
            set(opt)
            changed()
            saveIfDirty()
        }
    }
    return h
}

fun hexText(argb: Int): String = "#" + (argb and 0xFFFFFF).toString(16).uppercase().padStart(6, '0')

fun colorRow(x: Float, y: Float, w: Float, text: String, value: Int, title: String, set: (Int) -> Unit, get: () -> Int): Float {
    val h = 30f
    if (!drawing(y)) return h
    val cy = y + h / 2f
    label(text, x, cy, F_SET, C_TEXT2, true)
    val hex = hexText(value)
    val sw = 26f
    val sh = 13f
    val sx = x + w - sw
    fill(sx, cy - sh / 2f, sw, sh, 4f, value or 0xFF000000.toInt())
    ring(sx, cy - sh / 2f, sw, sh, 4f, 0x70FFFFFF)
    val hw = tw(hex, F_VAL)
    val open = popups.any { it.kind == 0 && it.title == title }
    val hov = over(sx - hw - 12f, cy - 8f, sw + hw + 12f, 16f)
    label(hex, sx - 8f - hw, cy, F_VAL, if (hov || open) C_TEXT else C_MUTE)
    hit(x - 4f, y, w + 8f, h) { mx, my ->
        if (open) popups.removeAll { it.kind == 0 && it.title == title } else openColor(title, get, set, kotlin.math.min(mx + 10f, x + w + 20f), my - 10f)
    }
    return h
}

fun bindRow(x: Float, y: Float, w: Float, text: String, key: Key, slot: Int): Float {
    val h = 38f
    if (!drawing(y)) return h
    label(text, x, y + 7.5f, F_SET, C_TEXT2, true)
    val by = y + 15.5f
    val bh = 18f
    val active = listening == slot
    fieldBox(x, by, w, bh, active || over(x, by, w, bh))
    if (active) ring(x, by, w, bh, 6f, withAlpha(accent(), 0xB3))
    val name = if (active) "Press a key…" else if (key.isUnknown()) "None" else key.displayName()
    val lw = tw(name, F_SET) + 12f
    icon("keyboard", 'm', x + (w - lw) / 2f + 4f, by + bh / 2f, 7.5f)
    label(name, x + (w - lw) / 2f + 12f, by + bh / 2f, F_SET, if (key.isUnknown() && !active) C_MUTE else C_TEXT)
    hit(x, by, w, bh) { _, _ -> listening = if (active) 0 else slot }
    hit(x, by, w, bh, true) { _, _ ->
        if (slot == 1) inspectKey = Key.UNKNOWN else resetKey = Key.UNKNOWN
        listening = 0
        changed()
        saveIfDirty()
    }
    return h
}

val ITEM_TIERS = listOf("netherite", "diamond", "golden", "iron", "copper", "stone", "wooden")
val ITEM_ORDER: List<String> = ITEM_TIERS.map { "${it}_sword" } + ITEM_TIERS.map { "${it}_axe" } + listOf("mace")

fun itemName(id: String): String = id.split('_').joinToString(" ") { part -> part.replaceFirstChar { it.uppercaseChar() } }

fun itemsRow(x: Float, y: Float, w: Float, e: KnEntry): Float {
    val h = 38f
    if (!drawing(y)) return h
    label("Replaces", x, y + 7.5f, F_SET, C_TEXT2, true)
    val by = y + 15.5f
    val bh = 18f
    val key = "drop-items"
    val open = dropdown?.key == key
    fieldBox(x, by, w, bh, open || over(x, by, w, bh))
    val mine = ITEM_ORDER.filter { it in e.items }
    if (mine.isEmpty()) {
        label("None", x + 7.5f, by + bh / 2f, F_SET, C_MUTE, true)
    } else {
        val size = 12f
        val room = ((w - 30f) / (size + 2f)).toInt().coerceAtLeast(1)
        val shown = if (mine.size > room) room - 1 else mine.size
        for (k in 0 until shown) itemIcon(mine[k], x + 6f + k * (size + 2f), by + (bh - size) / 2f, size)
        if (shown < mine.size) label("+${mine.size - shown}", x + 7f + shown * (size + 2f), by + bh / 2f, F_LABEL, C_MUTE, true)
    }
    icon("chevrons", 'm', x + w - 9.5f, by + bh / 2f, 8f)
    hit(x, by, w, bh) { _, _ ->
        openDrop(KnDrop(key, ITEM_ORDER, mine.firstOrNull() ?: "", { id ->
            if (id in e.items) {
                e.items.remove(id)
            } else {
                for (o in entries) if (o !== e) o.items.remove(id)
                e.items.add(id)
            }
        }, x, by, w, bh, true, { id -> id in e.items }, { id ->
            val owner = entryFor(id)
            if (owner != null && owner !== e) itemName(id) + "  ·  " + entryTitle(owner) else itemName(id)
        }, true))
    }
    return h
}

fun previewCard(x: Float, y: Float, w: Float, e: KnEntry): Float {
    val h = 124f
    if (!drawing(y)) return h
    val a = stagger(0)
    fadeMul = a
    val yy = y + (1f - a) * 8f
    holeSplit(x, yy, w, h, CARD_R) { px0, py0, pw, ph, tl, tr, br, bl -> fillCorners(px0, py0, pw, ph, tl, tr, br, bl, C_CARD) }
    ring(x, yy, w, h, CARD_R, C_CARD_EDGE)
    previewSlot(e.knife, e, x + 9f, yy + 14f, w - 18f, h - 28f, true)
    fadeMul = 1f
    return h
}

fun drawEditor(x: Float, y: Float, w: Float, e: KnEntry) {
    val colW = (w - GAP) / 2f
    var ly = y
    ly += previewCard(x, ly, colW, e) + GAP
    ly += sectionCard("knife", 1, x, ly, colW, "Knife", "swords", null, null) { bx, by, bw ->
        var yy = by
        yy += dropRow(bx, yy, bw, "Model", KNIFE_BASES, knifeBase(e.knife), "drop-model") { v ->
            val skins = skinsOf(v)
            val keep = knifeSkin(e.knife)
            e.knife = fullName(v, if (keep in skins) keep else skins.firstOrNull() ?: DEFAULT_SKIN)
        }
        val skins = skinsOf(knifeBase(e.knife))
        yy += if (skins.size in 2..3) {
            segmentRow(bx, yy, bw, "Skin", skins, knifeSkin(e.knife), "seg-skin-${knifeBase(e.knife)}") { v -> e.knife = fullName(knifeBase(e.knife), v) }
        } else {
            dropRow(bx, yy, bw, "Skin", skins, knifeSkin(e.knife), "drop-skin") { v -> e.knife = fullName(knifeBase(e.knife), v) }
        }
        yy += itemsRow(bx, yy, bw, e)
        yy - by
    }
    val rx = x + colW + GAP
    var ry = y
    ry += sectionCard("chams", 2, rx, ry, colW, "Knife chams", "sparkles", e.chams, { e.chams = !e.chams }) { bx, by, bw ->
        var yy = by
        yy += dropRow(bx, yy, bw, "Style", CHAMS_STYLES.toList(), e.style, "drop-style") { v -> e.style = v }
        yy += colorRow(bx, yy, bw, "Color", e.color, "Knife color", { v -> e.color = v }, { e.color })
        yy += sliderRow(bx, yy, bw, "Opacity", e.opacity, 10f, 100f, 5f, "${e.opacity.toInt()}%", "sl-opacity") { v -> e.opacity = v }
        yy += sliderRow(bx, yy, bw, "Speed", e.speed, 0f, 300f, 10f, "${e.speed.toInt()}%", "sl-speed") { v -> e.speed = v }
        yy - by
    } + GAP
    ry += sectionCard("finish", 3, rx, ry, colW, "Finish", "palette", null, null) { bx, by, bw ->
        var yy = by
        yy += checkRow(bx, yy, bw, "Match sword material", e.matchSword, "cb-match") { v -> e.matchSword = v }
        yy += sliderRow(bx, yy, bw, "Brightness", e.brightness, 20f, 100f, 5f, "${e.brightness.toInt()}%", "sl-bright") { v -> e.brightness = v }
        if (knifeBase(e.knife) == "Skeleton") yy += checkRow(bx, yy, bw, "Rare draw only", e.rareDraw, "cb-rare") { v -> e.rareDraw = v }
        yy - by
    }
    menuContentH = kotlin.math.max(ly, ry) - y
}

fun drawSettings(x: Float, y: Float, w: Float) {
    val colW = (w - GAP) / 2f
    val colY = floatArrayOf(y, y)
    var index = 0
    fun place(build: (Float, Float, Int) -> Float) {
        val c = if (colY[1] < colY[0] - 0.5f) 1 else 0
        val h = build(x + c * (colW + GAP), colY[c], index++)
        colY[c] += h + GAP
    }
    place { cx, cy, i ->
        sectionCard("binds", i, cx, cy, colW, "Binds", "keyboard", null, null) { bx, by, bw ->
            var yy = by
            yy += bindRow(bx, yy, bw, "Inspect", inspectKey, 1)
            yy += bindRow(bx, yy, bw, "Reset animation", resetKey, 2)
            yy - by
        }
    }
    place { cx, cy, i ->
        sectionCard("general", i, cx, cy, colW, "General", "gauge", null, null) { bx, by, bw ->
            var yy = by
            yy += checkRow(bx, yy, bw, "Performance mode", performanceMode, "cb-perf") { v -> performanceMode = v }
            yy += checkRow(bx, yy, bw, "Draw in third person", drawThirdPerson, "cb-third") { v -> drawThirdPerson = v }
            yy - by
        }
    }
    place { cx, cy, i ->
        sectionCard("menu-look", i, cx, cy, colW, "Menu", "palette", null, null) { bx, by, bw ->
            var yy = by
            yy += segmentRow(bx, yy, bw, "Colours", listOf("Nursultan", "Custom"), menuColorMode, "seg-menu-colors") { v -> menuColorMode = v }
            if (menuColorMode == "Custom") {
                yy += colorRow(bx, yy, bw, "Base colour", menuBase, "Base colour", { v -> menuBase = v }, { menuBase })
                yy += colorRow(bx, yy, bw, "Text colour", menuText, "Text colour", { v -> menuText = v }, { menuText })
            }
            yy += checkRow(bx, yy, bw, "Icons follow base colour", iconsFollow, "cb-icons-accent") { v -> iconsFollow = v }
            yy += segmentRow(bx, yy, bw, "Size", listOf("Nursultan", "Custom"), menuSizeMode, "seg-menu-size-mode") { v -> menuSizeMode = v }
            if (menuSizeMode == "Custom") {
                yy += segmentRow(bx, yy, bw, "Scale", MENU_SIZES, menuSize, "seg-menu-size") { v -> menuSize = v }
            }
            yy - by
        }
    }
    menuContentH = kotlin.math.max(colY[0], colY[1]) - GAP - y
}

fun drawMisc(x: Float, y: Float, w: Float) {
    val colW = (w - GAP) / 2f
    val colY = floatArrayOf(y, y)
    var index = 0
    fun place(build: (Float, Float, Int) -> Float) {
        val c = if (colY[1] < colY[0] - 0.5f) 1 else 0
        val h = build(x + c * (colW + GAP), colY[c], index++)
        colY[c] += h + GAP
    }
    place { cx, cy, i ->
        sectionCard("hand-chams", i, cx, cy, colW, "Hand chams", "sparkles", chamsHand, { chamsHand = !chamsHand }) { bx, by, bw ->
            var yy = by
            yy += dropRow(bx, yy, bw, "Style", CHAMS_STYLES.toList(), handStyle, "drop-hand-style") { v -> handStyle = v }
            yy += colorRow(bx, yy, bw, "Color", handColor, "Hand color", { v -> handColor = v }, { handColor })
            yy += sliderRow(bx, yy, bw, "Opacity", handOpacity, 10f, 100f, 5f, "${handOpacity.toInt()}%", "sl-hand-opacity") { v -> handOpacity = v }
            yy += sliderRow(bx, yy, bw, "Speed", handSpeed, 0f, 300f, 10f, "${handSpeed.toInt()}%", "sl-hand-speed") { v -> handSpeed = v }
            yy - by
        }
    }
    place { cx, cy, i ->
        sectionCard("hand-shader", i, cx, cy, colW, "Hand shader", "layers", handShader, { handShader = !handShader }) { bx, by, bw ->
            var yy = by
            yy += colorRow(bx, yy, bw, "Color", shaderColor, "Shader color", { v -> shaderColor = v }, { shaderColor })
            yy += sliderRow(bx, yy, bw, "Glow", shaderGlow, 0f, 100f, 5f, "${shaderGlow.toInt()}%", "sl-glow") { v -> shaderGlow = v }
            yy += checkRow(bx, yy, bw, "Outline", shaderOutline, "cb-outline") { v -> shaderOutline = v }
            yy += sliderRow(bx, yy, bw, "Trail length", shaderTrail, 0f, 1f, 0.05f, fmt2(shaderTrail), "sl-trail") { v -> shaderTrail = v }
            yy - by
        }
    }
    place { cx, cy, i ->
        sectionCard("offsets", i, cx, cy, colW, "Offsets", "move", null, null) { bx, by, bw ->
            var yy = by
            yy += sliderRow(bx, yy, bw, "Horizontal", horizontal, -0.5f, 0.5f, 0.01f, fmt2(horizontal), "sl-hor") { v -> horizontal = v }
            yy += sliderRow(bx, yy, bw, "Height", height, -0.5f, 0.5f, 0.01f, fmt2(height), "sl-height") { v -> height = v }
            yy += sliderRow(bx, yy, bw, "Distance", distance, 0f, 1f, 0.01f, fmt2(distance), "sl-dist") { v -> distance = v }
            yy - by
        }
    }
    place { cx, cy, i ->
        sectionCard("arms", i, cx, cy, colW, "Arms", "user", showArms, { showArms = !showArms }) { bx, by, bw ->
            var yy = by
            yy += sliderRow(bx, yy, bw, "Arm length", armLength, 25f, 100f, 5f, "${armLength.toInt()}%", "sl-arm") { v -> armLength = v }
            yy += segmentRow(bx, yy, bw, "Arm width", listOf("Wide", "Slim"), armWidth, "seg-width") { v -> armWidth = v }
            yy - by
        }
    }
    place { cx, cy, i ->
        sectionCard("sounds", i, cx, cy, colW, "Sounds", "music", playSounds, { playSounds = !playSounds }) { bx, by, bw ->
            var yy = by
            yy += sliderRow(bx, yy, bw, "Volume", volume, 0f, 100f, 5f, "${volume.toInt()}%", "sl-vol") { v -> volume = v }
            yy += sliderRow(bx, yy, bw, "Hit volume", hitVolume, 0f, 100f, 5f, "${hitVolume.toInt()}%", "sl-hitvol") { v -> hitVolume = v }
            yy += checkRow(bx, yy, bw, "Third person sounds", thirdPersonSounds, "cb-tps") { v -> thirdPersonSounds = v }
            yy - by
        }
    }
    menuContentH = kotlin.math.max(colY[0], colY[1]) - GAP - y
}

fun popupShell(p: KnPopup): Float {
    p.appear = kotlin.math.min(1f, p.appear + menuDt / 0.14f)
    val e = easeOut(p.appear)
    fadeMul = e
    val x = p.x
    val y = p.y + (1f - e) * 4f
    rd().blur(px(x), px(y), px(p.w), px(p.h), px(8f), ((menuFade() * 255f).toInt().coerceIn(0, 255)) shl 24, px(10f))
    fill(x, y, p.w, p.h, 10f, 0xE60B0C10.toInt())
    ring(x, y, p.w, p.h, 10f, C_EDGE)
    hit(x, y, p.w, p.h) { _, _ -> if (typing === p && p.kind == 0) endHex(p) }
    hit(x, y, p.w, p.h, true) { _, _ -> }
    hit(x, y, p.w, 24f) { mx, my ->
        if (typing === p && p.kind == 0) endHex(p)
        val ox = mx - p.x
        val oy = my - p.y
        popups.remove(p)
        popups.add(p)
        dragAction = { nx, ny ->
            p.x = nx - ox
            p.y = ny - oy
        }
    }
    label(fit(p.title, F_SET, true, p.w - 34f), x + 10f, y + 12f, F_SET, C_TEXT, true)
    val cx = x + p.w - 13f
    val closeOver = over(cx - 6.5f, y + 5.5f, 13f, 13f)
    if (closeOver) fill(cx - 6.5f, y + 5.5f, 13f, 13f, 4f, C_HOVER_ROW)
    icon("close", if (closeOver) 'w' else 'm', cx, y + 12f, 8f)
    hit(cx - 6.5f, y + 5.5f, 13f, 13f) { _, _ ->
        popups.remove(p)
        if (typing === p) typing = null
    }
    fill(x + 8f, y + 24f, p.w - 16f, 1f, 0f, C_LINE)
    return y
}

fun drawPopup(p: KnPopup) {
    val screenW = (drawEvent?.width() ?: 1920f) / guiUnit
    val screenH = (drawEvent?.height() ?: 1080f) / guiUnit
    p.x = p.x.coerceIn(0f, kotlin.math.max(0f, screenW - p.w))
    p.y = p.y.coerceIn(0f, kotlin.math.max(0f, screenH - p.h))
    val y = popupShell(p)
    when (p.kind) {
        0 -> drawColorPicker(p, p.x + 10f, y + 32f, p.w - 20f)
        1 -> drawContextMenu(p, y)
        4 -> drawConfigMenu(p, y)
        2 -> drawRenameBox(p, y)
    }
    fadeMul = 1f
}

fun hsbToRgb(h: Float, s: Float, v: Float): Int {
    val hh = (h - kotlin.math.floor(h)) * 6f
    val i = hh.toInt()
    val f = hh - i
    val p = v * (1f - s)
    val q = v * (1f - s * f)
    val t = v * (1f - s * (1f - f))
    val (r, g, b) = when (i) {
        0 -> Triple(v, t, p)
        1 -> Triple(q, v, p)
        2 -> Triple(p, v, t)
        3 -> Triple(p, q, v)
        4 -> Triple(t, p, v)
        else -> Triple(v, p, q)
    }
    return 0xFF000000.toInt() or ((r * 255f + 0.5f).toInt() shl 16) or ((g * 255f + 0.5f).toInt() shl 8) or (b * 255f + 0.5f).toInt()
}

fun rgbToHsb(argb: Int): FloatArray {
    val r = ((argb shr 16) and 255) / 255f
    val g = ((argb shr 8) and 255) / 255f
    val b = (argb and 255) / 255f
    val max = kotlin.math.max(r, kotlin.math.max(g, b))
    val min = kotlin.math.min(r, kotlin.math.min(g, b))
    val d = max - min
    var h = 0f
    if (d > 1e-6f) {
        h = when (max) {
            r -> ((g - b) / d) / 6f
            g -> ((b - r) / d + 2f) / 6f
            else -> ((r - g) / d + 4f) / 6f
        }
        if (h < 0f) h += 1f
    }
    val s = if (max > 1e-6f) d / max else 0f
    return floatArrayOf(h, s, max, ((argb ushr 24) and 255) / 255f)
}

fun drawColorPicker(p: KnPopup, px0: Float, py: Float, w: Float) {
    val get = p.colorGet ?: return
    val set = p.colorSet ?: return
    val v = p.hsv ?: rgbToHsb(get()).also { p.hsv = it }
    fun apply() {
        set((((v[3] * 255f + 0.5f).toInt().coerceIn(0, 255)) shl 24) or (hsbToRgb(v[0], v[1], v[2]) and 0xFFFFFF))
        changed()
    }
    val svW = w - 26f
    val svH = 64f
    val columns = 24
    for (i in 0 until columns) {
        val sat = i / (columns - 1f)
        gradientV(px0 + svW * i / columns, py, svW / columns + 0.8f / guiUnit, svH, hsbToRgb(v[0], sat, 1f), 0xFF000000.toInt())
    }
    val markX = px0 + svW * v[1]
    val markY = py + svH * (1f - v[2])
    outlineBox(markX - 2f, markY - 2f, 4f, 4f, 0xFFFFFFFF.toInt())
    val hx = px0 + svW + 5f
    val bands = 24
    for (i in 0 until bands) {
        gradientV(hx, py + svH * i / bands, 8f, svH / bands + 0.8f / guiUnit, hsbToRgb(i.toFloat() / bands, 1f, 1f), hsbToRgb((i + 1f) / bands, 1f, 1f))
    }
    fill(hx - 1f, py + svH * v[0] - 0.75f, 10f, 1.5f, 0f, 0xFFFFFFFF.toInt())
    val ax = px0 + w - 8f
    fill(ax, py, 8f, svH, 0f, 0x33FFFFFF)
    val rgb = get() and 0xFFFFFF
    gradientV(ax, py, 8f, svH, 0xFF000000.toInt() or rgb, rgb)
    fill(ax - 1f, py + svH * (1f - v[3]) - 0.75f, 10f, 1.5f, 0f, 0xFFFFFFFF.toInt())
    hit(px0, py, svW, svH) { mx, my ->
        val d: (Float, Float) -> Unit = { dx, dy ->
            v[1] = ((dx - px0) / svW).coerceIn(0f, 1f)
            v[2] = 1f - ((dy - py) / svH).coerceIn(0f, 1f)
            apply()
        }
        d(mx, my)
        dragAction = d
    }
    hit(hx - 1f, py, 10f, svH) { mx, my ->
        val d: (Float, Float) -> Unit = { _, dy ->
            v[0] = ((dy - py) / svH).coerceIn(0f, 1f) * 0.999f
            apply()
        }
        d(mx, my)
        dragAction = d
    }
    hit(ax - 1f, py, 10f, svH) { mx, my ->
        val d: (Float, Float) -> Unit = { _, dy ->
            v[3] = 1f - ((dy - py) / svH).coerceIn(0f, 1f)
            apply()
        }
        d(mx, my)
        dragAction = d
    }
    val sy = py + svH + 10f
    for ((i, swatch) in TEMPLE_SWATCHES.withIndex()) {
        val sx = px0 + i * 17f
        fill(sx, sy, 12f, 11f, 5.5f, swatch)
        if ((swatch and 0xFFFFFF) == (get() and 0xFFFFFF)) ring(sx - 1.5f, sy - 1.5f, 15f, 14f, 7f, 0xFFFFFFFF.toInt())
        hit(sx, sy, 12f, 11f) { _, _ ->
            if (typing === p) typing = null
            set(swatch)
            p.hsv = null
            changed()
            saveIfDirty()
        }
    }
    val alpha = "${kotlin.math.round(v[3] * 100f).toInt()}% opacity"
    label(alpha, px0 + w - tw(alpha, 7.5f), sy + 5.5f, 7.5f, C_MUTE)
    val fy = sy + 21f
    val fh = 18f
    val focused = typing === p
    val hov = over(px0, fy, w, fh)
    fieldBox(px0, fy, w, fh, hov || focused)
    if (focused) ring(px0, fy, w, fh, 6f, withAlpha(accent(), 0xB3))
    label("Hex", px0 + 7f, fy + fh / 2f, F_VAL, C_MUTE, true)
    val tx = px0 + 7f + tw("Hex", F_VAL, true) + 8f
    val shown = if (focused) p.text.toString() else hexText(get()).substring(1) + (if ((get() ushr 24) != 255) ((get() ushr 24) or 0x100).toString(16).substring(1).uppercase() else "")
    val full = "#$shown"
    if (focused && p.selectAll && shown.isNotEmpty()) fill(tx - 1f, fy + 3.5f, tw(full, F_SET) + 2f, fh - 7f, 2f, withAlpha(accent(), 0x66))
    val caret = if (focused && !p.selectAll && (clockNanos() / 500_000_000L) % 2L == 0L) "|" else ""
    label(full + caret, tx, fy + fh / 2f, F_SET, if (focused || hov) C_TEXT else C_TEXT2)
    val sw = 9f
    fill(px0 + w - 6f - sw, fy + (fh - sw) / 2f, sw, sw, 3f, get() or 0xFF000000.toInt())
    ring(px0 + w - 6f - sw, fy + (fh - sw) / 2f, sw, sw, 3f, 0x70FFFFFF)
    hit(px0, fy, w, fh) { _, _ ->
        if (typing !== p) {
            typing = p
            p.text.setLength(0)
            p.text.append(shown)
            p.selectAll = true
        } else {
            p.selectAll = false
        }
    }
}

fun drawContextMenu(p: KnPopup, y: Float) {
    val e = p.entry ?: return
    val rows = listOf("pencil" to "Rename", "trash" to "Delete")
    for ((i, row) in rows.withIndex()) {
        val ry = y + 29f + i * 19f
        val hov = over(p.x + 4f, ry, p.w - 8f, 18f)
        if (hov) fill(p.x + 4f, ry, p.w - 8f, 18f, 5f, if (i == 1) 0x33E5484D else C_HOVER_ROW)
        icon(row.first, if (hov) 'w' else 'm', p.x + 14f, ry + 9f, 8.5f)
        label(row.second, p.x + 24f, ry + 9f, F_SET, if (i == 1 && hov) 0xFFFF6B6B.toInt() else if (hov) C_TEXT else C_TEXT2, true)
        hit(p.x + 4f, ry, p.w - 8f, 18f) { _, _ ->
            popups.remove(p)
            if (i == 0) openRename(e, p.x, p.y) else deleteEntry(e)
        }
    }
}

fun drawRenameBox(p: KnPopup, y: Float) {
    val e = p.entry ?: return
    val fx = p.x + 10f
    val fy = y + 31f
    val fw = p.w - 20f
    val fh = 18f
    fieldBox(fx, fy, fw, fh, true)
    ring(fx, fy, fw, fh, 6f, withAlpha(accent(), 0xB3))
    val caret = if ((clockNanos() / 500_000_000L) % 2L == 0L) "|" else ""
    val shown = p.text.toString()
    if (shown.isEmpty()) label(knifeTitle(e.knife), fx + 7f, fy + fh / 2f, F_SET, C_MUTE)
    label(fit(shown, F_SET, false, fw - 14f) + caret, fx + 7f, fy + fh / 2f, F_SET, C_TEXT)
    val bw = 52f
    val bx = p.x + p.w - 10f - bw
    val by = fy + fh + 6f
    val hov = over(bx, by, bw, 15f)
    fill(bx, by, bw, 15f, 5f, withAlpha(accent(), if (hov) 0xFF else 0xD9))
    label("Save", bx + (bw - tw("Save", F_VAL, true)) / 2f, by + 7.5f, F_VAL, if (onAccentDark()) 0xFF0A0A0A.toInt() else C_TEXT, true)
    hit(bx, by, bw, 15f) { _, _ -> commitRename(p) }
    val rbw = 52f
    val rbx = bx - rbw - 6f
    val rhov = over(rbx, by, rbw, 15f)
    fill(rbx, by, rbw, 15f, 5f, if (rhov) C_FIELD_HOVER else C_FIELD)
    label("Reset", rbx + (rbw - tw("Reset", F_VAL, true)) / 2f, by + 7.5f, F_VAL, C_TEXT2, true)
    hit(rbx, by, rbw, 15f) { _, _ ->
        p.text.setLength(0)
        commitRename(p)
    }
}

fun drawDropdown(d: KnDrop) {
    d.appear = kotlin.math.min(1f, d.appear + menuDt / 0.14f)
    val e = easeOut(d.appear)
    val r = dropRect(d)
    val row = dropRowH(d)
    val y = r[1] - (1f - e) * 4f
    val r2 = rd()
    fadeMul = e
    fill(r[0], y, r[2], r[3], 6f, 0xFF101010.toInt())
    ring(r[0], y, r[2], r[3], 6f, 0xFF2A2A2A.toInt())
    r2.pushScissor(px(r[0]), px(y + 2f), px(r[2]), px(r[3] - 4f))
    var hovered = -1
    if (mouseUX >= r[0] && mouseUX <= r[0] + r[2] && mouseUY >= y + 2f && mouseUY <= y + r[3] - 2f) hovered = ((mouseUY - y - 2f + d.scroll) / row).toInt()
    val acc = accent()
    for ((i, opt) in d.options.withIndex()) {
        val top = y + 2f + i * row - d.scroll
        if (top + row < y || top > y + r[3]) continue
        val selected = if (d.multi) d.isOn?.invoke(opt) == true else opt == d.selected
        if (selected) fill(r[0] + 2f, top, r[2] - 4f, row, 4.5f, withAlpha(acc, 0x26))
        if (i == hovered) fill(r[0] + 2f, top, r[2] - 4f, row, 4.5f, 0x14FFFFFF)
        var tx = r[0] + 7.5f
        if (d.itemIcons) {
            itemIcon(opt, tx - 1f, top + (row - 12f) / 2f, 12f)
            tx += 15f
        }
        val text = d.labelOf?.invoke(opt) ?: opt
        label(fit(text, F_SET, false, r[2] - (tx - r[0]) - 18f), tx, top + row / 2f, F_SET, if (i == hovered || selected) C_TEXT else C_DROP_TEXT)
        if (selected) icon("check", 'w', r[0] + r[2] - 9.5f, top + row / 2f, 7.5f)
    }
    r2.popScissor()
    fadeMul = 1f
}

class KnPreviewModel(val geo: KnGeo, val base: FloatArray)

val previewModels = HashMap<String, KnPreviewModel?>()
val previewScratch = KnGeo()
var previewFailed = false

fun previewsReady(): Boolean = !previewFailed && useGpu() && FX_SOURCE != null && !fxFailed

fun jacobiAxes(cov: FloatArray): Array<FloatArray> {
    val a = Array(3) { i -> DoubleArray(3) { j -> cov[i * 3 + j].toDouble() } }
    val v = Array(3) { i -> DoubleArray(3) { j -> if (i == j) 1.0 else 0.0 } }
    repeat(24) {
        for (p in 0..1) for (q in p + 1..2) {
            if (kotlin.math.abs(a[p][q]) < 1e-12) continue
            val theta = (a[q][q] - a[p][p]) / (2.0 * a[p][q])
            val t = (if (theta >= 0) 1.0 else -1.0) / (kotlin.math.abs(theta) + kotlin.math.sqrt(theta * theta + 1.0))
            val c = 1.0 / kotlin.math.sqrt(t * t + 1.0)
            val s = t * c
            for (k in 0..2) {
                val akp = a[k][p]
                val akq = a[k][q]
                a[k][p] = c * akp - s * akq
                a[k][q] = s * akp + c * akq
            }
            for (k in 0..2) {
                val apk = a[p][k]
                val aqk = a[q][k]
                a[p][k] = c * apk - s * aqk
                a[q][k] = s * apk + c * aqk
            }
            for (k in 0..2) {
                val vkp = v[k][p]
                val vkq = v[k][q]
                v[k][p] = c * vkp - s * vkq
                v[k][q] = s * vkp + c * vkq
            }
        }
    }
    val order = (0..2).sortedByDescending { a[it][it] }
    return Array(3) { r -> FloatArray(3) { k -> v[k][order[r]].toFloat() } }
}

val LIFT_COS = kotlin.math.cos(0.42f)
val LIFT_SIN = kotlin.math.sin(0.42f)
val LIFT_VIEW = floatArrayOf(1f, 0f, 0f, 0f, 0f, LIFT_COS, -LIFT_SIN, 0f, 0f, LIFT_SIN, LIFT_COS, 0f, 0f, 0f, 0f, 1f)

fun previewPose(s: KnSkin): Array<KnMat> {
    val pose = poses(s.model.bones.size)
    s.anims["static_idle"]?.apply(s.model, 0f, 1f, pose)
    return poseModel(s.model, pose)
}

fun previewModel(name: String, s: KnSkin): KnPreviewModel? = previewModels.getOrPut(name) {
    val geo = KnGeo()
    drawModel(s.model, previewPose(s), KnMat(), geo)
    if (geo.quads == 0) return@getOrPut null
    val n = geo.size / 8
    var cx = 0f
    var cy = 0f
    var cz = 0f
    for (i in 0 until n) {
        cx += geo.data[i * 8]
        cy += geo.data[i * 8 + 1]
        cz += geo.data[i * 8 + 2]
    }
    cx /= n
    cy /= n
    cz /= n
    val cov = FloatArray(9)
    for (i in 0 until n) {
        val d = floatArrayOf(geo.data[i * 8] - cx, geo.data[i * 8 + 1] - cy, geo.data[i * 8 + 2] - cz)
        for (r in 0..2) for (c in 0..2) cov[r * 3 + c] += d[r] * d[c]
    }
    val axes = jacobiAxes(cov)
    val e2 = floatArrayOf(axes[0][1] * axes[1][2] - axes[0][2] * axes[1][1], axes[0][2] * axes[1][0] - axes[0][0] * axes[1][2], axes[0][0] * axes[1][1] - axes[0][1] * axes[1][0])
    val rows = arrayOf(axes[0], axes[1], e2)
    fun proj(i: Int, r: Int): Float = (geo.data[i * 8] - cx) * rows[r][0] + (geo.data[i * 8 + 1] - cy) * rows[r][1] + (geo.data[i * 8 + 2] - cz) * rows[r][2]
    var far = 0
    for (i in 0 until n) if (kotlin.math.abs(proj(i, 0)) > kotlin.math.abs(proj(far, 0))) far = i
    if (proj(far, 0) < 0f) {
        for (k in 0..2) {
            rows[0][k] = -rows[0][k]
            rows[2][k] = -rows[2][k]
        }
    }
    val model = BUILT_IN.firstOrNull { it[0] == name }?.get(1) ?: ""
    var roll = 0f
    if (model == "butterfly_geo") {
        for (k in 0..2) {
            rows[0][k] = -rows[0][k]
            rows[2][k] = -rows[2][k]
        }
        roll = 0f
    }
    val tilt = 0.25f
    val ct = kotlin.math.cos(tilt)
    val st = kotlin.math.sin(tilt)
    val cr = kotlin.math.cos(roll)
    val sr = kotlin.math.sin(roll)
    val a = Array(3) { FloatArray(3) }
    for (k in 0..2) {
        val x0 = rows[0][k]
        val y0 = rows[1][k]
        val z0 = rows[2][k]
        val y1 = ct * y0 - st * z0
        val z1 = st * y0 + ct * z0
        a[0][k] = cr * x0 - sr * y1
        a[1][k] = sr * x0 + cr * y1
        a[2][k] = z1
    }
    var lx = Float.MAX_VALUE
    var hx = -Float.MAX_VALUE
    var ly = Float.MAX_VALUE
    var hy = -Float.MAX_VALUE
    for (i in 0 until n) {
        val dx = geo.data[i * 8] - cx
        val dy = geo.data[i * 8 + 1] - cy
        val dz = geo.data[i * 8 + 2] - cz
        val x = dx * a[0][0] + dy * a[0][1] + dz * a[0][2]
        val y = dx * a[1][0] + dy * a[1][1] + dz * a[1][2]
        lx = kotlin.math.min(lx, x)
        hx = kotlin.math.max(hx, x)
        ly = kotlin.math.min(ly, y)
        hy = kotlin.math.max(hy, y)
    }
    val scale = 0.86f / kotlin.math.max((hx - lx) / 2f, (hy - ly) / 1f).coerceAtLeast(1e-4f)
    val mx = (lx + hx) / 2f
    val my = (ly + hy) / 2f
    val m = FloatArray(16)
    for (r in 0..2) for (k in 0..2) m[k * 4 + r] = a[r][k] * scale
    m[12] = -(a[0][0] * cx + a[0][1] * cy + a[0][2] * cz) * scale - mx * scale
    m[13] = -(a[1][0] * cx + a[1][1] * cy + a[1][2] * cz) * scale - my * scale
    m[14] = -(a[2][0] * cx + a[2][1] * cy + a[2][2] * cz) * scale - 10f
    m[15] = 1f
    val still = KnGeo()
    drawModel(s.model, previewPose(s), KnMat(m.copyOf()), still)
    KnPreviewModel(still, m)
}

val BG_SOURCE = """
#version 330

uniform float u_fade;

in vec4 in_color;

out vec4 out_color;

void main() {
    gl_FragDepth = 0.004;
    out_color = vec4(in_color.rgb, in_color.a * u_fade);
}
""".trimIndent()

var previewBgPass: KnPass? = null
val previewCtx = KnCtx(null, 1f, null, LIFT_VIEW)

fun previewProjection(p: KnPreview, sw: Float, sh: Float): FloatArray {
    val cxp = px(p.x + p.w / 2f)
    val cyp = px(p.y + p.h / 2f)
    val s = kotlin.math.min(px(p.w) / 2f, px(p.h)) * 0.94f
    return floatArrayOf(2f * s / sw, 0f, 0f, 0f, 0f, 2f * s / sh, 0f, 0f, 0f, 0f, -0.25f, 0f, 2f * cxp / sw - 1f, 1f - 2f * cyp / sh, -2.5f, 1f)
}

fun drawMenuPreviews() {
    if (menuAppear <= 0f || previews.isEmpty() || !previewsReady()) return
    if (clockNanos() - lastMenuFrame > 200_000_000L) return
    drawPreviews(previewW, previewH)
    if (!previewFailed) previewsLiveAt = clockNanos()
}

fun drawPreviews(sw: Float, sh: Float) {
    if (previews.isEmpty()) return
    val savedTan = fxTan
    try {
        val bg = previewBgPass ?: makePass("cs_knife_preview_bg", BG_SOURCE, false, BlendMode.ALPHA, DepthMode.TEST_AND_WRITE).also { previewBgPass = it }
        val bgErr = bg.shader.error()
        if (bgErr != null && bgErr.isNotBlank()) {
            previewFailed = true
            return
        }
        val quad = FloatArray(20)
        for (p in previews) {
            val x0 = (px(p.x) - 2f) / sw * 2f - 1f
            val x1 = (px(p.x + p.w) + 2f) / sw * 2f - 1f
            val y0 = 1f - (px(p.y) - 2f) / sh * 2f
            val y1 = 1f - (px(p.y + p.h) + 2f) / sh * 2f
            val xs = floatArrayOf(x0, x1, x1, x0)
            val ys = floatArrayOf(y0, y0, y1, y1)
            for (k in 0..3) {
                quad[k * 5] = xs[k]
                quad[k * 5 + 1] = ys[k]
                quad[k * 5 + 2] = 0f
            }
            bg.raw(quad, C_PREVIEW_BG)
        }
        bg.shader.setMat4("u_view", IDENTITY16)
        bg.shader.setMat4("u_projection", IDENTITY16)
        bg.shader.set("u_fade", menuAppear)
        bg.draw()
        val pass = fxPass("cs_knife_preview") ?: return
        for (p in previews) {
            val s = skins[p.name] ?: continue
            val tex = textureOf(s) ?: continue
            val model = previewModel(p.name, s) ?: continue
            val geo = if (p.animated) animatedPreview(s, model) else model.geo
            val e = p.entry
            val look = CHAMS_STYLES.indexOf(e?.style ?: "Matrix").coerceAtLeast(0)
            val color = e?.color ?: 0xFF8A5CF6.toInt()
            val finishId = FINISH_IDS[p.name] ?: 1
            val light = (e?.brightness ?: 100f) / 100f
            val fx = when {
                e != null && e.chams -> KnFx(2, finishId, 0, look, color, e.opacity / 100f * ((color ushr 24) / 255f), s.model.texW, s.model.texH, e.speed, light)
                else -> KnFx(1, finishId, 0, look, color, 1f, s.model.texW, s.model.texH, 100f, light)
            }
            fxClip[0] = px(p.x) - 1f
            fxClip[1] = sh - px(p.y + p.h) - 1f
            fxClip[2] = px(p.x + p.w) + 1f
            fxClip[3] = sh - px(p.y) + 1f
            fxDepth = 0.002f
            fxFade = p.fade
            val span = kotlin.math.min(px(p.w) / 2f, px(p.h)) * 0.94f * 1.72f
            fxRect[0] = px(p.x + p.w / 2f)
            fxRect[1] = sh - px(p.y + p.h / 2f)
            fxRect[2] = (0.45f * sh / span.coerceAtLeast(1f)).coerceIn(0.5f, 12f)
            fxRect[3] = 1f
            fxScreen[0] = sw
            fxScreen[1] = sh
            fxTan = floatArrayOf(0.7002f * sw / sh, 0.7002f)
            fxFrozen = !p.animated
            writeLight = fx.light
            pass.write(geo, previewCtx, 0xFFFFFFFF.toInt(), -1, false)
            writeLight = 1f
            applyFx(pass, tex, IDENTITY16, previewProjection(p, sw, sh), fx)
            pass.draw()
        }
    } catch (ex: Exception) {
        previewFailed = true
        fail(ex)
    } finally {
        fxRect[3] = 0f
        fxTan = savedTan
        fxClip[0] = -1e9f
        fxClip[1] = -1e9f
        fxClip[2] = 1e9f
        fxClip[3] = 1e9f
        fxDepth = 1f
        fxFade = 1f
        fxFrozen = false
    }
}

fun animatedPreview(s: KnSkin, model: KnPreviewModel): KnGeo {
    val t = (clockNanos() / 1e9).toFloat()
    val yaw = kotlin.math.sin(t * 0.7f) * 0.45f
    val bob = kotlin.math.sin(t * 1.4f) * 0.025f
    val cy = kotlin.math.cos(yaw)
    val sy = kotlin.math.sin(yaw)
    val b = model.base
    val m = FloatArray(16)
    for (c in 0..3) {
        val x = b[c * 4]
        val y = b[c * 4 + 1]
        val z = b[c * 4 + 2] + (if (c == 3) 10f else 0f)
        m[c * 4] = cy * x + sy * z
        m[c * 4 + 1] = y + (if (c == 3) bob else 0f)
        m[c * 4 + 2] = -sy * x + cy * z - (if (c == 3) 10f else 0f)
        m[c * 4 + 3] = b[c * 4 + 3]
    }
    previewScratch.clear()
    drawModel(s.model, previewPose(s), KnMat(m), previewScratch)
    return previewScratch
}

val B64 = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/"

fun b64Encode(data: ByteArray): String {
    val sb = StringBuilder((data.size + 2) / 3 * 4)
    var i = 0
    while (i < data.size) {
        val b0 = data[i].toInt() and 255
        val b1 = if (i + 1 < data.size) data[i + 1].toInt() and 255 else 0
        val b2 = if (i + 2 < data.size) data[i + 2].toInt() and 255 else 0
        val n = (b0 shl 16) or (b1 shl 8) or b2
        sb.append(B64[(n shr 18) and 63])
        sb.append(B64[(n shr 12) and 63])
        sb.append(if (i + 1 < data.size) B64[(n shr 6) and 63] else '=')
        sb.append(if (i + 2 < data.size) B64[n and 63] else '=')
        i += 3
    }
    return sb.toString()
}

fun b64Decode(text: String): ByteArray? {
    val clean = text.filter { it != '=' && it > ' ' }.map { if (it == '-') '+' else if (it == '_') '/' else it }
    val out = ArrayList<Byte>(clean.size * 3 / 4)
    var acc = 0
    var bits = 0
    for (ch in clean) {
        val v = B64.indexOf(ch)
        if (v < 0) return null
        acc = (acc shl 6) or v
        bits += 6
        if (bits >= 8) {
            bits -= 8
            out.add(((acc shr bits) and 255).toByte())
        }
    }
    return out.toByteArray()
}

val CODE_PREFIX = "Skin-"

class KnConfig(var name: String, var code: String)

val savedConfigs = ArrayList<KnConfig>()
var configSel = -1
var configStatus = ""
var configStatusAt = 0L
var configStatusBad = false
val configNameField = KnPopup(3, 0f, 0f, 0f, 0f, "Config name")

fun loadSavedConfigs() {
    savedConfigs.clear()
    for (raw in storage.getList("cfg_saved_configs", emptyList())) {
        val name = raw.substringBefore(';')
        val code = raw.substringAfter(';', "")
        if (code.startsWith(CODE_PREFIX)) savedConfigs.add(KnConfig(cleanName(name).ifBlank { "Config" }, code))
    }
}

fun storeSavedConfigs() {
    storage.putList("cfg_saved_configs", savedConfigs.map { cleanName(it.name) + ";" + it.code })
    storage.save()
}

fun settingsText(name: String): String {
    val sb = StringBuilder("v1")
    fun put(k: String, v: Any) {
        sb.append('\n').append(k).append('=').append(v.toString())
    }
    put("name", cleanName(name))
    put("sounds", playSounds)
    put("volume", volume)
    put("hit_volume", hitVolume)
    put("tp_sounds", thirdPersonSounds)
    put("horizontal", horizontal)
    put("height", height)
    put("distance", distance)
    put("arms", showArms)
    put("arm_length", armLength)
    put("arm_width", armWidth)
    put("third_person", drawThirdPerson)
    put("performance", performanceMode)
    put("hand_chams", chamsHand)
    put("hand_style", handStyle)
    put("hand_color", handColor)
    put("hand_opacity", handOpacity)
    put("hand_speed", handSpeed)
    put("shader", handShader)
    put("shader_color", shaderColor)
    put("shader_glow", shaderGlow)
    put("shader_outline", shaderOutline)
    put("shader_trail", shaderTrail)
    put("inspect_key", keyId(inspectKey))
    put("reset_key", keyId(resetKey))
    put("menu_color_mode", menuColorMode)
    put("menu_base", menuBase)
    put("menu_text", menuText)
    put("menu_size_mode", menuSizeMode)
    put("menu_size", menuSize)
    put("icons_accent", iconsFollow)
    for (e in entries) put("entry", e.encode())
    return sb.toString()
}

fun currentCode(name: String): String = CODE_PREFIX + b64Encode(settingsText(name).encodeToByteArray())

fun decodeCode(raw: String): Map<String, List<String>>? {
    val code = raw.trim()
    if (!code.startsWith(CODE_PREFIX)) return null
    val bytes = b64Decode(code.substring(CODE_PREFIX.length)) ?: return null
    val text = try {
        bytes.decodeToString()
    } catch (ex: Exception) {
        return null
    }
    val lines = text.split('\n')
    if (lines.firstOrNull()?.trim() != "v1") return null
    val map = LinkedHashMap<String, ArrayList<String>>()
    for (l in lines.drop(1)) {
        val i = l.indexOf('=')
        if (i <= 0) continue
        map.getOrPut(l.substring(0, i)) { ArrayList() }.add(l.substring(i + 1).trimEnd('\r'))
    }
    return map
}

fun applyCode(raw: String): Boolean {
    val m = decodeCode(raw) ?: return false
    fun s(k: String): String? = m[k]?.firstOrNull()
    fun b(k: String, d: Boolean): Boolean = s(k)?.let { it == "true" } ?: d
    fun f(k: String, d: Float, lo: Float, hi: Float): Float = (s(k)?.toFloatOrNull() ?: d).coerceIn(lo, hi)
    fun i(k: String, d: Int): Int = s(k)?.toIntOrNull() ?: d
    playSounds = b("sounds", playSounds)
    volume = f("volume", volume, 0f, 100f)
    hitVolume = f("hit_volume", hitVolume, 0f, 100f)
    thirdPersonSounds = b("tp_sounds", thirdPersonSounds)
    horizontal = f("horizontal", horizontal, -0.5f, 0.5f)
    height = f("height", height, -0.5f, 0.5f)
    distance = f("distance", distance, 0f, 1f)
    showArms = b("arms", showArms)
    armLength = f("arm_length", armLength, 25f, 100f)
    armWidth = s("arm_width")?.takeIf { it == "Wide" || it == "Slim" } ?: armWidth
    drawThirdPerson = b("third_person", drawThirdPerson)
    performanceMode = b("performance", performanceMode)
    chamsHand = b("hand_chams", chamsHand)
    handStyle = s("hand_style")?.takeIf { it in CHAMS_STYLES } ?: handStyle
    handColor = i("hand_color", handColor)
    handOpacity = f("hand_opacity", handOpacity, 10f, 100f)
    handSpeed = f("hand_speed", handSpeed, 0f, 300f)
    handShader = b("shader", handShader)
    shaderColor = i("shader_color", shaderColor)
    shaderGlow = f("shader_glow", shaderGlow, 0f, 100f)
    shaderOutline = b("shader_outline", shaderOutline)
    shaderTrail = f("shader_trail", shaderTrail, 0f, 1f)
    s("inspect_key")?.let { inspectKey = keyNamed(it) }
    s("reset_key")?.let { resetKey = keyNamed(it) }
    menuColorMode = s("menu_color_mode")?.takeIf { it == "Nursultan" || it == "Custom" } ?: menuColorMode
    menuBase = i("menu_base", menuBase)
    menuText = i("menu_text", menuText)
    menuSizeMode = s("menu_size_mode")?.takeIf { it == "Nursultan" || it == "Custom" } ?: menuSizeMode
    menuSize = s("menu_size")?.takeIf { it in MENU_SIZES } ?: menuSize
    iconsFollow = b("icons_accent", iconsFollow)
    val list = ArrayList<KnEntry>()
    val taken = HashSet<String>()
    for (raw2 in m["entry"] ?: emptyList()) {
        val e = decodeEntry(raw2) ?: continue
        e.items.retainAll { it in REPLACEABLE && it !in taken }
        taken.addAll(e.items)
        list.add(e)
    }
    entries.clear()
    entries.addAll(list)
    previewModels.clear()
    editIndex = -1
    dropdown = null
    saveConfig()
    return true
}

fun codeName(code: String): String? = decodeCode(code)?.get("name")?.firstOrNull()?.let { cleanName(it) }?.takeIf { it.isNotBlank() }

val skinCounts = HashMap<String, Int>()

fun codeSkins(code: String): Int = skinCounts.getOrPut(code) { decodeCode(code)?.get("entry")?.size ?: 0 }

fun configNotice(text: String, bad: Boolean = false) {
    configStatus = text
    configStatusAt = clockNanos()
    configStatusBad = bad
}

fun fieldName(): String = cleanName(configNameField.text.toString().trim())

fun uniqueConfigName(base: String): String {
    if (savedConfigs.none { it.name.equals(base, true) }) return base
    var n = 2
    while (savedConfigs.any { it.name.equals("$base $n", true) }) n++
    return "$base $n"
}

fun selectConfig(i: Int) {
    configSel = i
    if (typing === configNameField) typing = null
    configNameField.text.setLength(0)
    savedConfigs.getOrNull(i)?.let { configNameField.text.append(it.name) }
}

fun configAction(action: String) {
    val sel = savedConfigs.getOrNull(configSel)
    if (typing === configNameField) typing = null
    when (action) {
        "Create" -> {
            val name = uniqueConfigName(fieldName().ifBlank { "Config ${savedConfigs.size + 1}" })
            savedConfigs.add(KnConfig(name, currentCode(name)))
            selectConfig(savedConfigs.size - 1)
            storeSavedConfigs()
            configNotice("Created $name")
        }
        "Save" -> {
            if (sel == null) return configNotice("Select a config first", true)
            sel.code = currentCode(sel.name)
            storeSavedConfigs()
            configNotice("Saved ${sel.name}")
        }
        "Load" -> {
            if (sel == null) return configNotice("Select a config first", true)
            if (applyCode(sel.code)) configNotice("Loaded ${sel.name}") else configNotice("This config could not be read", true)
        }
        "Rename" -> {
            if (sel == null) return configNotice("Select a config first", true)
            val name = fieldName()
            if (name.isBlank()) return configNotice("Type a name first", true)
            sel.name = name
            sel.code = CODE_PREFIX + b64Encode(renamedText(sel.code, name).encodeToByteArray())
            storeSavedConfigs()
            configNotice("Renamed to $name")
        }
        "Import" -> {
            val clip = try {
                client.clipboard().get().trim()
            } catch (ex: Exception) {
                ""
            }
            if (decodeCode(clip) == null) return configNotice("Clipboard has no Skin- code", true)
            val name = uniqueConfigName(fieldName().takeIf { it.isNotBlank() && savedConfigs.none { c -> c.name == it } } ?: codeName(clip) ?: "Imported")
            savedConfigs.add(KnConfig(name, clip))
            selectConfig(savedConfigs.size - 1)
            storeSavedConfigs()
            configNotice("Imported $name")
        }
        "Export" -> {
            val code = sel?.code ?: currentCode(fieldName().ifBlank { "Current" })
            try {
                client.clipboard().set(code)
                configNotice(if (sel != null) "Copied ${sel.name}" else "Copied current settings")
            } catch (ex: Exception) {
                configNotice("Could not reach the clipboard", true)
            }
        }
        "Delete" -> {
            if (sel == null) return
            savedConfigs.remove(sel)
            selectConfig(-1)
            storeSavedConfigs()
            configNotice("Deleted ${sel.name}")
        }
    }
}

fun renamedText(code: String, name: String): String {
    val m = decodeCode(code) ?: return settingsText(name)
    val sb = StringBuilder("v1")
    sb.append("\nname=").append(name)
    for ((k, vs) in m) if (k != "name") for (v in vs) sb.append('\n').append(k).append('=').append(v)
    return sb.toString()
}

fun drawConfigs(x: Float, y: Float, w: Float) {
    val sideW = 190f
    val listW = w - sideW - GAP
    val listH = sectionCard("config-list", 0, x, y, listW, "Saved configs", "folder", null, null) { bx, by, bw ->
        var yy = by
        if (savedConfigs.isEmpty()) {
            if (drawing(by)) {
                label("No saved configs yet", bx, yy + 12f, F_SET, C_TEXT2, true)
                label("Create one or import a code from the panel", bx, yy + 26f, F_LABEL, C_MUTE)
            }
            yy += 38f
        }
        for ((i, c) in savedConfigs.withIndex()) {
            yy += configRow(bx, yy, bw, i, c)
        }
        yy - by
    }
    val sideH = sectionCard("config-side", 1, x + listW + GAP, y, sideW, "Config", "sliders", null, null) { bx, by, bw ->
        var yy = by
        yy += configNameRow(bx, yy, bw)
        val bwh = (bw - 6f) / 2f
        val actions = listOf("Create" to "plus", "Save" to "check", "Load" to "download", "Rename" to "pencil", "Import" to "paste", "Export" to "copy")
        for ((k, a) in actions.withIndex()) {
            val col = k % 2
            val row = k / 2
            configButton(bx + col * (bwh + 6f), yy + row * 25f, bwh, 20f, a.first, a.second)
        }
        yy += 3f * 25f + 2f
        yy += 20f
        if (drawing(by)) {
            val age = (clockNanos() - configStatusAt) / 1e9f
            if (configStatus.isNotEmpty() && age < 3f) {
                val a = (1f - ((age - 2.4f) / 0.6f).coerceIn(0f, 1f))
                val col = if (configStatusBad) 0xFFFF6B6B.toInt() else C_TEXT2
                label(fit(configStatus, F_LABEL, true, bw), bx, yy - 11f, F_LABEL, withAlpha(col, (255 * a).toInt()), true)
            } else {
                val sel = savedConfigs.getOrNull(configSel)
                label(fit(if (sel != null) "Selected: ${sel.name}" else "Export copies your current settings", F_LABEL, false, bw), bx, yy - 11f, F_LABEL, C_MUTE)
            }
        }
        yy - by
    }
    menuContentH = kotlin.math.max(listH, sideH)
}

fun configRow(x: Float, y: Float, w: Float, i: Int, c: KnConfig): Float {
    val h = 30f
    if (!drawing(y)) return h
    val top = y + 1f
    val rh = h - 4f
    val selected = i == configSel
    val hov = ease("cfgrow-$i", over(x - 4f, top, w + 8f, rh))
    val lit = ease("cfgsel-$i", selected)
    if (lit > 0.01f) {
        fill(x - 4f, top, w + 8f, rh, 6f, withAlpha(accent(), (0x2E * lit).toInt()))
        ring(x - 4f, top, w + 8f, rh, 6f, withAlpha(accent(), (0x70 * lit).toInt()))
    }
    if (hov > 0.01f && !selected) fill(x - 4f, top, w + 8f, rh, 6f, withAlpha(C_HOVER_ROW, ((C_HOVER_ROW ushr 24) * hov).toInt()))
    icon("folder", if (selected) 'w' else 'm', x + 5f, top + rh / 2f, 9f)
    label(fit(c.name, F_SET, true, w - 90f), x + 15f, top + rh / 2f, F_SET, if (selected || hov > 0.5f) C_TEXT else C_TEXT2, true)
    val n = codeSkins(c.code)
    val info = "$n ${if (n == 1) "skin" else "skins"}"
    label(info, x + w - tw(info, F_LABEL), top + rh / 2f, F_LABEL, C_MUTE)
    hit(x - 4f, top, w + 8f, rh) { _, _ -> selectConfig(i) }
    hit(x - 4f, top, w + 8f, rh, true) { mx, my ->
        selectConfig(i)
        popups.removeAll { it.kind != 0 }
        val p = KnPopup(4, mx, my, 112f, 30f + 2f * 19f + 6f, c.name)
        popups.add(p)
    }
    return h
}

fun configNameRow(x: Float, y: Float, w: Float): Float {
    val h = 38f
    if (!drawing(y)) return h
    label("Name", x, y + 7.5f, F_SET, C_TEXT2, true)
    val by = y + 15.5f
    val bh = 18f
    val focused = typing === configNameField
    fieldBox(x, by, w, bh, focused || over(x, by, w, bh))
    if (focused) ring(x, by, w, bh, 6f, withAlpha(accent(), 0xB3))
    val text = configNameField.text.toString()
    val caret = if (focused && (clockNanos() / 500_000_000L) % 2L == 0L) "|" else ""
    if (text.isEmpty() && !focused) label("Config ${savedConfigs.size + 1}", x + 7f, by + bh / 2f, F_SET, C_MUTE)
    else label(fit(text, F_SET, false, w - 14f) + caret, x + 7f, by + bh / 2f, F_SET, C_TEXT)
    hit(x, by, w, bh) { _, _ ->
        typing = configNameField
        configNameField.selectAll = false
    }
    return h
}

fun configButton(x: Float, y: Float, w: Float, h: Float, text: String, iconName: String) {
    if (dryRun) return
    val needsSel = text == "Save" || text == "Load" || text == "Rename"
    val enabled = !needsSel || configSel in savedConfigs.indices
    val hov = enabled && over(x, y, w, h)
    val primary = text == "Load" || text == "Create"
    if (primary && enabled) {
        fill(x, y, w, h, 6f, withAlpha(accent(), if (hov) 0x66 else 0x40))
        ring(x, y, w, h, 6f, withAlpha(accent(), 0x8C))
    } else {
        fieldBox(x, y, w, h, hov)
    }
    val col = if (!enabled) C_MUTE else if (hov || primary) C_TEXT else C_TEXT2
    val tw0 = tw(text, F_VAL + 0.3f, true) + 12f
    val sx = x + (w - tw0) / 2f
    icon(iconName, if (enabled) 'w' else 'm', sx + 4f, y + h / 2f, 8f, !(primary && enabled))
    label(text, sx + 12f, y + h / 2f, F_VAL + 0.3f, col, true)
    hit(x, y, w, h) { _, _ -> if (enabled) configAction(text) }
}

fun drawConfigMenu(p: KnPopup, y: Float) {
    val rows = listOf("pencil" to "Rename", "trash" to "Delete")
    for ((i, row) in rows.withIndex()) {
        val ry = y + 29f + i * 19f
        val hov = over(p.x + 4f, ry, p.w - 8f, 18f)
        if (hov) fill(p.x + 4f, ry, p.w - 8f, 18f, 5f, if (i == 1) 0x33E5484D else C_HOVER_ROW)
        icon(row.first, if (hov) 'w' else 'm', p.x + 14f, ry + 9f, 8.5f)
        label(row.second, p.x + 24f, ry + 9f, F_SET, if (i == 1 && hov) 0xFFFF6B6B.toInt() else if (hov) C_TEXT else C_TEXT2, true)
        hit(p.x + 4f, ry, p.w - 8f, 18f) { _, _ ->
            popups.remove(p)
            if (i == 0) {
                typing = configNameField
                configNameField.selectAll = true
            } else {
                configAction("Delete")
            }
        }
    }
}

loadConfig()
loadSavedConfigs()

val menuKey by hotkey("Menu key", defaultMenuKey()) { guard { openMenu() } }

onEnable {
    for (h in hands) h.reset()
    lastSelf = null
}

on<ClientTickEvent> {
    guard {
        worldCheck()
        loadStep()
        for (h in hands) equipCheck(h)
        if (clickWindow > 0) {
            clickWindow--
            if (swingHand() != null && player.swinging()) {
                clickWindow = 0
                startSwing()
            }
        }
    }
}

on<KeyEvent> { e ->
    guard {
        if (menuKeyEvent(e, menuKey)) {
            e.cancel()
        } else {
            if (e.key() == Key.MOUSE_1 && e.pressed()) clickWindow = 2
            bindKeyEvent(e)
        }
    }
}

on<MouseScrollEvent> { e ->
    guard { if (menuScroll(e.vertical().toFloat())) e.cancel() }
}

on<LookInputEvent> { e ->
    if (menuOpen) e.cancel()
}

on<AttackEvent> {
    guard { onHit() }
}

on<RenderItemEvent> { e ->
    guard {
        seenArms.add(e.arm())
        if (knifeActive(e.arm())) e.scale(0.0001f, 0.0001f, 0.0001f)
    }
}

on<Render3DEvent> { e ->
    wantHidden = false
    wantInvisible = false
    guard { renderKnife(e) }
    guard { drawMenuPreviews() }
    guard { syncHidden() }
    guard { syncInvisible() }
}

on<Render2DEvent> { e ->
    guard { detectMainArm() }
    guard { warmTextures(e) }
    guard { drawMenu(e) }
}

on<CharEvent> { e ->
    guard { if (menuChar(e.character())) e.cancel() }
}

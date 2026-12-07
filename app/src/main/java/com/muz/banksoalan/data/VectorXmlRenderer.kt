package com.muz.banksoalan.data

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Shader
import android.graphics.SweepGradient
import android.util.Xml
import androidx.core.graphics.PathParser
import org.xmlpull.v1.XmlPullParser
import java.io.StringReader
import java.util.Locale
import kotlin.math.roundToInt

enum class VectorGradientType {
    LINEAR,
    RADIAL,
    SWEEP
}

data class VectorGradientStop(
    val offset: Float,
    val color: Int
)

data class VectorGradientSpec(
    val type: VectorGradientType = VectorGradientType.LINEAR,
    val startX: Float = 0f,
    val startY: Float = 0f,
    val endX: Float = 0f,
    val endY: Float = 0f,
    val centerX: Float = 0f,
    val centerY: Float = 0f,
    val gradientRadius: Float = 1f,
    val startColor: Int? = null,
    val centerColor: Int? = null,
    val endColor: Int? = null,
    val tileMode: Shader.TileMode = Shader.TileMode.CLAMP,
    val stops: List<VectorGradientStop> = emptyList()
)

sealed class VectorRenderNode {
    data class ClipPathNode(
        val pathData: String
    ) : VectorRenderNode()

    data class PathNode(
        val pathData: String,
        val fillColor: Int? = null,
        val fillGradient: VectorGradientSpec? = null,
        val fillAlpha: Float = 1f,
        val fillType: Path.FillType = Path.FillType.WINDING,
        val strokeColor: Int? = null,
        val strokeGradient: VectorGradientSpec? = null,
        val strokeWidth: Float = 0f,
        val strokeAlpha: Float = 1f,
        val strokeLineCap: Paint.Cap = Paint.Cap.BUTT,
        val strokeLineJoin: Paint.Join = Paint.Join.MITER,
        val strokeMiterLimit: Float = 4f
    ) : VectorRenderNode()

    data class GroupNode(
        val rotation: Float = 0f,
        val pivotX: Float = 0f,
        val pivotY: Float = 0f,
        val scaleX: Float = 1f,
        val scaleY: Float = 1f,
        val translateX: Float = 0f,
        val translateY: Float = 0f,
        val children: List<VectorRenderNode> = emptyList()
    ) : VectorRenderNode()
}

data class ParsedVectorDocument(
    val viewportWidth: Float,
    val viewportHeight: Float,
    val alpha: Float,
    val pathCount: Int,
    val rootChildren: List<VectorRenderNode>
)

object VectorXmlRenderer {
    private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"
    const val MAX_XML_BYTES = 512 * 1024
    const val MAX_AAPT_PATH_DATA_LENGTH = 32766
    const val DEFAULT_RENDER_MAX_SIDE_PX = 720

    private class MutableGroup(
        val rotation: Float = 0f,
        val pivotX: Float = 0f,
        val pivotY: Float = 0f,
        val scaleX: Float = 1f,
        val scaleY: Float = 1f,
        val translateX: Float = 0f,
        val translateY: Float = 0f,
        val children: MutableList<VectorRenderNode> = mutableListOf()
    )

    private class MutablePath(
        val pathData: String,
        val fillColor: Int?,
        var fillGradient: VectorGradientSpec?,
        val fillAlpha: Float,
        val fillType: Path.FillType,
        val strokeColor: Int?,
        var strokeGradient: VectorGradientSpec?,
        val strokeWidth: Float,
        val strokeAlpha: Float,
        val strokeLineCap: Paint.Cap,
        val strokeLineJoin: Paint.Join,
        val strokeMiterLimit: Float
    )

    private class MutableGradient(
        val type: VectorGradientType,
        val startX: Float,
        val startY: Float,
        val endX: Float,
        val endY: Float,
        val centerX: Float,
        val centerY: Float,
        val gradientRadius: Float,
        val startColor: Int?,
        val centerColor: Int?,
        val endColor: Int?,
        val tileMode: Shader.TileMode,
        val stops: MutableList<VectorGradientStop> = mutableListOf()
    )

    fun validateAndParse(xmlText: String): Result<ParsedVectorDocument> {
        val cleaned = xmlText.trim()
        if (cleaned.isEmpty()) {
            return Result.failure(IllegalArgumentException("Fail XML vektor kosong."))
        }
        val rawByteCount = cleaned.toByteArray(Charsets.UTF_8).size
        if (rawByteCount > MAX_XML_BYTES) {
            return Result.failure(IllegalArgumentException("Saiz fail XML vektor melebihi had maksimum 512 KB."))
        }

        return try {
            val parser = Xml.newPullParser()
            parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, true)
            parser.setInput(StringReader(cleaned))

            var foundVectorRoot = false
            var viewportWidth = 0f
            var viewportHeight = 0f
            var rootAlpha = 1f
            var totalPaths = 0

            val groupStack = mutableListOf(MutableGroup())
            var activePath: MutablePath? = null
            var activeAttrTarget: String? = null
            var activeGradient: MutableGradient? = null

            var eventType = parser.eventType
            while (eventType != XmlPullParser.END_DOCUMENT) {
                when (eventType) {
                    XmlPullParser.START_TAG -> {
                        val tag = parser.name?.lowercase(Locale.US).orEmpty()
                        when (tag) {
                            "vector" -> {
                                if (!foundVectorRoot) {
                                    foundVectorRoot = true
                                    viewportWidth = parseFloatAttr(parser, "viewportWidth", 0f)
                                    viewportHeight = parseFloatAttr(parser, "viewportHeight", 0f)
                                    rootAlpha = parseFloatAttr(parser, "alpha", 1f).coerceIn(0f, 1f)
                                    if (viewportWidth <= 0f || viewportHeight <= 0f) {
                                        return Result.failure(
                                            IllegalArgumentException(
                                                "Atribut viewportWidth dan viewportHeight mestilah lebih besar daripada 0."
                                            )
                                        )
                                    }
                                }
                            }
                            "group" -> {
                                if (!foundVectorRoot) {
                                    return Result.failure(IllegalArgumentException("Elemen akar mestilah <vector>."))
                                }
                                val g = MutableGroup(
                                    rotation = parseFloatAttr(parser, "rotation", 0f),
                                    pivotX = parseFloatAttr(parser, "pivotX", 0f),
                                    pivotY = parseFloatAttr(parser, "pivotY", 0f),
                                    scaleX = parseFloatAttr(parser, "scaleX", 1f),
                                    scaleY = parseFloatAttr(parser, "scaleY", 1f),
                                    translateX = parseFloatAttr(parser, "translateX", 0f),
                                    translateY = parseFloatAttr(parser, "translateY", 0f)
                                )
                                groupStack.add(g)
                            }
                            "clip-path" -> {
                                if (!foundVectorRoot) {
                                    return Result.failure(IllegalArgumentException("Elemen akar mestilah <vector>."))
                                }
                                val pd = getAttr(parser, "pathData")?.trim().orEmpty()
                                if (pd.isEmpty()) {
                                    return Result.failure(IllegalArgumentException("Elemen <clip-path> tiada pathData."))
                                }
                                validatePathData(pd, "clip-path")?.let { err ->
                                    return Result.failure(IllegalArgumentException(err))
                                }
                                groupStack.last().children.add(VectorRenderNode.ClipPathNode(pd))
                            }
                            "path" -> {
                                if (!foundVectorRoot) {
                                    return Result.failure(IllegalArgumentException("Elemen akar mestilah <vector>."))
                                }
                                val pd = getAttr(parser, "pathData")?.trim().orEmpty()
                                if (pd.isEmpty()) {
                                    return Result.failure(IllegalArgumentException("Terdapat elemen <path> tanpa pathData."))
                                }
                                validatePathData(pd, "path")?.let { err ->
                                    return Result.failure(IllegalArgumentException(err))
                                }

                                val rawFill = getAttr(parser, "fillColor")
                                val fillColor = if (!rawFill.isNullOrBlank()) {
                                    parseColorOrNull(rawFill)
                                        ?: return Result.failure(
                                            IllegalArgumentException("Kod warna fillColor tidak sah: $rawFill")
                                        )
                                } else {
                                    null
                                }

                                val rawStroke = getAttr(parser, "strokeColor")
                                val strokeColor = if (!rawStroke.isNullOrBlank()) {
                                    parseColorOrNull(rawStroke)
                                        ?: return Result.failure(
                                            IllegalArgumentException("Kod warna strokeColor tidak sah: $rawStroke")
                                        )
                                } else {
                                    null
                                }

                                val fillType = when (getAttr(parser, "fillType")?.trim()?.lowercase(Locale.US)) {
                                    "evenodd" -> Path.FillType.EVEN_ODD
                                    else -> Path.FillType.WINDING
                                }
                                val lineCap = when (getAttr(parser, "strokeLineCap")?.trim()?.lowercase(Locale.US)) {
                                    "round" -> Paint.Cap.ROUND
                                    "square" -> Paint.Cap.SQUARE
                                    else -> Paint.Cap.BUTT
                                }
                                val lineJoin = when (getAttr(parser, "strokeLineJoin")?.trim()?.lowercase(Locale.US)) {
                                    "round" -> Paint.Join.ROUND
                                    "bevel" -> Paint.Join.BEVEL
                                    else -> Paint.Join.MITER
                                }

                                activePath = MutablePath(
                                    pathData = pd,
                                    fillColor = fillColor,
                                    fillGradient = null,
                                    fillAlpha = parseFloatAttr(parser, "fillAlpha", 1f).coerceIn(0f, 1f),
                                    fillType = fillType,
                                    strokeColor = strokeColor,
                                    strokeGradient = null,
                                    strokeWidth = parseFloatAttr(parser, "strokeWidth", 0f).coerceAtLeast(0f),
                                    strokeAlpha = parseFloatAttr(parser, "strokeAlpha", 1f).coerceIn(0f, 1f),
                                    strokeLineCap = lineCap,
                                    strokeLineJoin = lineJoin,
                                    strokeMiterLimit = parseFloatAttr(parser, "strokeMiterLimit", 4f).coerceAtLeast(1f)
                                )
                                totalPaths += 1
                            }
                            "attr" -> {
                                if (activePath != null) {
                                    val attrName = getAttr(parser, "name")?.trim()?.lowercase(Locale.US).orEmpty()
                                    activeAttrTarget = when {
                                        attrName.endsWith("fillcolor") -> "fill"
                                        attrName.endsWith("strokecolor") -> "stroke"
                                        else -> null
                                    }
                                }
                            }
                            "gradient" -> {
                                if (activePath != null && activeAttrTarget != null) {
                                    val type = when (getAttr(parser, "type")?.trim()?.lowercase(Locale.US)) {
                                        "radial" -> VectorGradientType.RADIAL
                                        "sweep" -> VectorGradientType.SWEEP
                                        else -> VectorGradientType.LINEAR
                                    }
                                    val tileMode = when (getAttr(parser, "tileMode")?.trim()?.lowercase(Locale.US)) {
                                        "repeat" -> Shader.TileMode.REPEAT
                                        "mirror" -> Shader.TileMode.MIRROR
                                        else -> Shader.TileMode.CLAMP
                                    }
                                    val startColor = parseOptionalColorAttr(parser, "startColor")
                                        .getOrElse { return Result.failure(it) }
                                    val centerColor = parseOptionalColorAttr(parser, "centerColor")
                                        .getOrElse { return Result.failure(it) }
                                    val endColor = parseOptionalColorAttr(parser, "endColor")
                                        .getOrElse { return Result.failure(it) }

                                    activeGradient = MutableGradient(
                                        type = type,
                                        startX = parseFloatAttr(parser, "startX", 0f),
                                        startY = parseFloatAttr(parser, "startY", 0f),
                                        endX = parseFloatAttr(parser, "endX", 0f),
                                        endY = parseFloatAttr(parser, "endY", 0f),
                                        centerX = parseFloatAttr(parser, "centerX", 0f),
                                        centerY = parseFloatAttr(parser, "centerY", 0f),
                                        gradientRadius = parseFloatAttr(parser, "gradientRadius", 1f),
                                        startColor = startColor,
                                        centerColor = centerColor,
                                        endColor = endColor,
                                        tileMode = tileMode
                                    )
                                }
                            }
                            "item" -> {
                                val grad = activeGradient
                                if (grad != null) {
                                    val rawCol = getAttr(parser, "color")
                                    val col = parseColorOrNull(rawCol)
                                        ?: return Result.failure(
                                            IllegalArgumentException("Kod warna gradien tidak sah: ${rawCol ?: "(kosong)"}")
                                        )
                                    val offset = parseFloatAttr(parser, "offset", 0f).coerceIn(0f, 1f)
                                    grad.stops.add(VectorGradientStop(offset = offset, color = col))
                                }
                            }
                        }
                    }
                    XmlPullParser.END_TAG -> {
                        val tag = parser.name?.lowercase(Locale.US).orEmpty()
                        when (tag) {
                            "gradient" -> {
                                val grad = activeGradient
                                val path = activePath
                                if (grad != null && path != null) {
                                    val spec = VectorGradientSpec(
                                        type = grad.type,
                                        startX = grad.startX,
                                        startY = grad.startY,
                                        endX = grad.endX,
                                        endY = grad.endY,
                                        centerX = grad.centerX,
                                        centerY = grad.centerY,
                                        gradientRadius = grad.gradientRadius,
                                        startColor = grad.startColor,
                                        centerColor = grad.centerColor,
                                        endColor = grad.endColor,
                                        tileMode = grad.tileMode,
                                        stops = grad.stops.sortedBy { it.offset }
                                    )
                                    if (activeAttrTarget == "fill") {
                                        path.fillGradient = spec
                                    } else if (activeAttrTarget == "stroke") {
                                        path.strokeGradient = spec
                                    }
                                }
                                activeGradient = null
                            }
                            "attr" -> {
                                activeAttrTarget = null
                            }
                            "path" -> {
                                val p = activePath
                                if (p != null) {
                                    groupStack.last().children.add(
                                        VectorRenderNode.PathNode(
                                            pathData = p.pathData,
                                            fillColor = p.fillColor,
                                            fillGradient = p.fillGradient,
                                            fillAlpha = p.fillAlpha,
                                            fillType = p.fillType,
                                            strokeColor = p.strokeColor,
                                            strokeGradient = p.strokeGradient,
                                            strokeWidth = p.strokeWidth,
                                            strokeAlpha = p.strokeAlpha,
                                            strokeLineCap = p.strokeLineCap,
                                            strokeLineJoin = p.strokeLineJoin,
                                            strokeMiterLimit = p.strokeMiterLimit
                                        )
                                    )
                                }
                                activePath = null
                                activeAttrTarget = null
                                activeGradient = null
                            }
                            "group" -> {
                                if (groupStack.size > 1) {
                                    val finished = groupStack.removeAt(groupStack.lastIndex)
                                    groupStack.last().children.add(
                                        VectorRenderNode.GroupNode(
                                            rotation = finished.rotation,
                                            pivotX = finished.pivotX,
                                            pivotY = finished.pivotY,
                                            scaleX = finished.scaleX,
                                            scaleY = finished.scaleY,
                                            translateX = finished.translateX,
                                            translateY = finished.translateY,
                                            children = finished.children.toList()
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
                eventType = parser.next()
            }

            if (!foundVectorRoot) {
                return Result.failure(IllegalArgumentException("Fail XML tidak mengandungi tag <vector> yang sah."))
            }
            if (totalPaths == 0) {
                return Result.failure(IllegalArgumentException("Fail XML vektor tidak mempunyai sebarang elemen <path>."))
            }

            Result.success(
                ParsedVectorDocument(
                    viewportWidth = viewportWidth,
                    viewportHeight = viewportHeight,
                    alpha = rootAlpha,
                    pathCount = totalPaths,
                    rootChildren = groupStack.first().children.toList()
                )
            )
        } catch (e: Exception) {
            Result.failure(
                IllegalArgumentException("Struktur XML vektor tidak sah: ${e.message ?: "Ralat penghuraian"}")
            )
        }
    }

    fun renderToBitmap(
        xmlText: String,
        maxSidePx: Int = DEFAULT_RENDER_MAX_SIDE_PX
    ): Bitmap? {
        val doc = validateAndParse(xmlText).getOrNull() ?: return null
        return renderDocumentToBitmap(doc, maxSidePx)
    }

    fun renderDocumentToBitmap(
        doc: ParsedVectorDocument,
        maxSidePx: Int = DEFAULT_RENDER_MAX_SIDE_PX
    ): Bitmap? {
        return try {
            val aspect = doc.viewportWidth / doc.viewportHeight
            val (bmpW, bmpH) = if (aspect >= 1f) {
                val w = maxSidePx.coerceIn(64, 1440)
                val h = (w / aspect).roundToInt().coerceAtLeast(1)
                w to h
            } else {
                val h = maxSidePx.coerceIn(64, 1440)
                val w = (h * aspect).roundToInt().coerceAtLeast(1)
                w to h
            }

            val bitmap = Bitmap.createBitmap(bmpW, bmpH, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)

            val layerId = if (doc.alpha < 0.999f) {
                canvas.saveLayerAlpha(
                    0f,
                    0f,
                    bmpW.toFloat(),
                    bmpH.toFloat(),
                    (doc.alpha * 255f).roundToInt().coerceIn(0, 255)
                )
            } else {
                -1
            }

            canvas.scale(bmpW.toFloat() / doc.viewportWidth, bmpH.toFloat() / doc.viewportHeight)
            val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
            val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }

            renderNodes(canvas, doc.rootChildren, fillPaint, strokePaint)

            if (layerId >= 0) {
                canvas.restoreToCount(layerId)
            }
            bitmap
        } catch (_: Exception) {
            null
        }
    }

    private fun renderNodes(
        canvas: Canvas,
        nodes: List<VectorRenderNode>,
        fillPaint: Paint,
        strokePaint: Paint
    ) {
        for (node in nodes) {
            when (node) {
                is VectorRenderNode.ClipPathNode -> {
                    val clipPath = safeCreatePath(node.pathData)
                    if (clipPath != null) {
                        canvas.clipPath(clipPath)
                    }
                }
                is VectorRenderNode.GroupNode -> {
                    canvas.save()
                    canvas.translate(node.translateX + node.pivotX, node.translateY + node.pivotY)
                    if (node.rotation != 0f) {
                        canvas.rotate(node.rotation)
                    }
                    if (node.scaleX != 1f || node.scaleY != 1f) {
                        canvas.scale(node.scaleX, node.scaleY)
                    }
                    canvas.translate(-node.pivotX, -node.pivotY)
                    renderNodes(canvas, node.children, fillPaint, strokePaint)
                    canvas.restore()
                }
                is VectorRenderNode.PathNode -> {
                    val path = safeCreatePath(node.pathData) ?: continue
                    path.fillType = node.fillType

                    // Lukis isian (fill)
                    if (node.fillAlpha > 0f && (node.fillGradient != null || node.fillColor != null)) {
                        val shader = node.fillGradient?.let { buildShader(it) }
                        if (shader != null) {
                            fillPaint.shader = shader
                            fillPaint.color = Color.WHITE
                            fillPaint.alpha = (node.fillAlpha * 255f).roundToInt().coerceIn(0, 255)
                            canvas.drawPath(path, fillPaint)
                        } else if (node.fillColor != null) {
                            fillPaint.shader = null
                            fillPaint.color = applyAlphaToColor(node.fillColor, node.fillAlpha)
                            if (Color.alpha(fillPaint.color) > 0) {
                                canvas.drawPath(path, fillPaint)
                            }
                        }
                    }

                    // Lukis garisan luar (stroke)
                    if (node.strokeWidth > 0f && node.strokeAlpha > 0f && (node.strokeGradient != null || node.strokeColor != null)) {
                        strokePaint.strokeWidth = node.strokeWidth
                        strokePaint.strokeCap = node.strokeLineCap
                        strokePaint.strokeJoin = node.strokeLineJoin
                        strokePaint.strokeMiter = node.strokeMiterLimit

                        val shader = node.strokeGradient?.let { buildShader(it) }
                        if (shader != null) {
                            strokePaint.shader = shader
                            strokePaint.color = Color.WHITE
                            strokePaint.alpha = (node.strokeAlpha * 255f).roundToInt().coerceIn(0, 255)
                            canvas.drawPath(path, strokePaint)
                        } else if (node.strokeColor != null) {
                            strokePaint.shader = null
                            strokePaint.color = applyAlphaToColor(node.strokeColor, node.strokeAlpha)
                            if (Color.alpha(strokePaint.color) > 0) {
                                canvas.drawPath(path, strokePaint)
                            }
                        }
                    }
                }
            }
        }
    }

    private fun buildShader(spec: VectorGradientSpec): Shader? {
        val colors: IntArray
        val positions: FloatArray?

        if (spec.stops.size >= 2) {
            colors = IntArray(spec.stops.size) { spec.stops[it].color }
            positions = FloatArray(spec.stops.size) { spec.stops[it].offset }
        } else if (spec.stops.size == 1) {
            val c = spec.stops.first().color
            colors = intArrayOf(c, c)
            positions = floatArrayOf(0f, 1f)
        } else if (spec.startColor != null && spec.endColor != null) {
            if (spec.centerColor != null) {
                colors = intArrayOf(spec.startColor, spec.centerColor, spec.endColor)
                positions = floatArrayOf(0f, 0.5f, 1f)
            } else {
                colors = intArrayOf(spec.startColor, spec.endColor)
                positions = floatArrayOf(0f, 1f)
            }
        } else {
            return null
        }

        return try {
            when (spec.type) {
                VectorGradientType.LINEAR -> {
                    val samePoint = spec.startX == spec.endX && spec.startY == spec.endY
                    LinearGradient(
                        spec.startX,
                        spec.startY,
                        spec.endX,
                        if (samePoint) spec.endY + 0.001f else spec.endY,
                        colors,
                        positions,
                        spec.tileMode
                    )
                }
                VectorGradientType.RADIAL -> {
                    RadialGradient(
                        spec.centerX,
                        spec.centerY,
                        spec.gradientRadius.coerceAtLeast(0.001f),
                        colors,
                        positions,
                        spec.tileMode
                    )
                }
                VectorGradientType.SWEEP -> {
                    SweepGradient(
                        spec.centerX,
                        spec.centerY,
                        colors,
                        positions
                    )
                }
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun validatePathData(pathData: String, tagName: String): String? {
        if (pathData.length > MAX_AAPT_PATH_DATA_LENGTH) {
            return "Panjang pathData pada <$tagName> melebihi had maksimum AAPT2 (32,766 aksara)."
        }
        val parsed = safeCreatePath(pathData)
        return if (parsed == null) {
            "Format pathData pada <$tagName> tidak sah atau rosak."
        } else {
            null
        }
    }

    private fun safeCreatePath(pathData: String): Path? {
        return try {
            PathParser.createPathFromPathData(pathData)
        } catch (_: Exception) {
            null
        }
    }

    private fun applyAlphaToColor(color: Int, alphaMultiplier: Float): Int {
        val combinedAlpha = (Color.alpha(color) * alphaMultiplier).roundToInt().coerceIn(0, 255)
        return Color.argb(combinedAlpha, Color.red(color), Color.green(color), Color.blue(color))
    }

    private fun getAttr(parser: XmlPullParser, localName: String): String? {
        parser.getAttributeValue(ANDROID_NS, localName)?.let { return it }
        for (i in 0 until parser.attributeCount) {
            val attrName = parser.getAttributeName(i)
            if (attrName == localName || attrName.endsWith(":$localName")) {
                return parser.getAttributeValue(i)
            }
        }
        return null
    }

    private fun parseFloatAttr(parser: XmlPullParser, localName: String, defaultValue: Float): Float {
        val raw = getAttr(parser, localName)?.trim() ?: return defaultValue
        val cleaned = raw.removeSuffix("dp").removeSuffix("dip").removeSuffix("px").trim()
        return cleaned.toFloatOrNull() ?: defaultValue
    }

    private fun parseOptionalColorAttr(parser: XmlPullParser, localName: String): Result<Int?> {
        val raw = getAttr(parser, localName)
        if (raw.isNullOrBlank()) return Result.success(null)
        val parsed = parseColorOrNull(raw)
        return if (parsed != null) {
            Result.success(parsed)
        } else {
            Result.failure(IllegalArgumentException("Kod warna $localName tidak sah: $raw"))
        }
    }

    private fun parseColorOrNull(raw: String?): Int? {
        val trimmed = raw?.trim().orEmpty()
        if (trimmed.isEmpty()) return null
        if (trimmed.startsWith("@") || trimmed.startsWith("?")) return null
        if (trimmed.equals("transparent", ignoreCase = true)) return Color.TRANSPARENT

        val normalized = if (trimmed.startsWith("#")) {
            val hex = trimmed.substring(1)
            when (hex.length) {
                3 -> "#${hex[0]}${hex[0]}${hex[1]}${hex[1]}${hex[2]}${hex[2]}"
                4 -> "#${hex[0]}${hex[0]}${hex[1]}${hex[1]}${hex[2]}${hex[2]}${hex[3]}${hex[3]}"
                6, 8 -> trimmed
                else -> return null
            }
        } else {
            trimmed
        }

        return try {
            Color.parseColor(normalized)
        } catch (_: Exception) {
            null
        }
    }
}

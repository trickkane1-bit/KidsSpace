package com.itoyu.kidsspace.ui.dressup

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.itoyu.kidsspace.data.Category
import com.itoyu.kidsspace.data.Item
import com.itoyu.kidsspace.data.Outfit
import com.itoyu.kidsspace.data.SkinColor
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * ワニッピの設計図(横100×縦140の方眼)。
 * Frame は方眼の座標を画面のピクセルに変換する。
 */
class Frame(private val ox: Float, private val oy: Float, val u: Float) {
    fun px(x: Number) = ox + x.toFloat() * u
    fun py(y: Number) = oy + y.toFloat() * u
    fun p(x: Number, y: Number) = Offset(px(x), py(y))
    fun d(v: Number) = v.toFloat() * u
    fun sz(w: Number, h: Number) = Size(d(w), d(h))

    fun poly(vararg pts: Float): Path = Path().apply {
        moveTo(px(pts[0]), py(pts[1]))
        var i = 2
        while (i + 1 < pts.size) {
            lineTo(px(pts[i]), py(pts[i + 1]))
            i += 2
        }
        close()
    }

    fun heart(cx: Float, cy: Float, s: Float): Path = Path().apply {
        moveTo(px(cx), py(cy + 0.35f * s))
        cubicTo(
            px(cx - 0.6f * s), py(cy - 0.05f * s),
            px(cx - 0.35f * s), py(cy - 0.55f * s),
            px(cx), py(cy - 0.2f * s),
        )
        cubicTo(
            px(cx + 0.35f * s), py(cy - 0.55f * s),
            px(cx + 0.6f * s), py(cy - 0.05f * s),
            px(cx), py(cy + 0.35f * s),
        )
        close()
    }

    fun star(cx: Float, cy: Float, ro: Float, ri: Float): Path = Path().apply {
        for (i in 0 until 10) {
            val r = if (i % 2 == 0) ro else ri
            val a = -PI / 2 + i * PI / 5
            val x = cx + (r * cos(a)).toFloat()
            val y = cy + (r * sin(a)).toFloat()
            if (i == 0) moveTo(px(x), py(y)) else lineTo(px(x), py(y))
        }
        close()
    }

    companion object {
        /** 方眼の範囲(x0,y0)-(x1,y1)がちょうど収まるようにする */
        fun fit(size: Size, x0: Float, y0: Float, x1: Float, y1: Float): Frame {
            val u = min(size.width / (x1 - x0), size.height / (y1 - y0))
            val ox = (size.width - (x1 - x0) * u) / 2f - x0 * u
            val oy = (size.height - (y1 - y0) * u) / 2f - y0 * u
            return Frame(ox, oy, u)
        }
    }
}

private val INK = Color(0xFF2B2B3A)
private val PINK = Color(0xFFFFA8C8)
private val CHEEK = Color(0x88FF8FB1)
private val HOODIE = Color(0xFFC68B59)
private val HOODIE_LIGHT = Color(0xFFE2B48A)

private fun DrawScope.oval(f: Frame, c: Color, cx: Number, cy: Number, w: Number, h: Number) {
    val ww = w.toFloat()
    val hh = h.toFloat()
    drawOval(c, topLeft = f.p(cx.toFloat() - ww / 2f, cy.toFloat() - hh / 2f), size = f.sz(ww, hh))
}

private fun DrawScope.circle(f: Frame, c: Color, cx: Number, cy: Number, r: Number) {
    drawCircle(c, f.d(r), f.p(cx, cy))
}

private fun DrawScope.rrect(f: Frame, c: Color, l: Number, t: Number, r: Number, b: Number, rad: Number) {
    drawRoundRect(
        c,
        topLeft = f.p(l, t),
        size = f.sz(r.toFloat() - l.toFloat(), b.toFloat() - t.toFloat()),
        cornerRadius = CornerRadius(f.d(rad)),
    )
}

private fun DrawScope.bow(f: Frame, c: Color, cx: Float, cy: Float, s: Float) {
    drawPath(f.poly(cx, cy, cx - s * 0.6f, cy - s * 0.4f, cx - s * 0.6f, cy + s * 0.4f), c)
    drawPath(f.poly(cx, cy, cx + s * 0.6f, cy - s * 0.4f, cx + s * 0.6f, cy + s * 0.4f), c)
    circle(f, Color(0xFFFF6F9C), cx, cy, s * 0.18f)
}

/** ワニッピを描く(オリジナルキャラクター) */
fun DrawScope.drawWanippi(f: Frame, o: Outfit, blink: Boolean = false) {
    val skin = o.skin

    // しっぽ
    drawPath(f.poly(64f, 104f, 94f, 114f, 66f, 120f), skin.base)
    circle(f, skin.base, 92, 113, 3.5)

    // あし(くつをはいていないとき)
    if (o.shoes == null) {
        oval(f, skin.dark, 37, 128, 20, 12)
        oval(f, skin.dark, 63, 128, 20, 12)
    }

    // からだとおなか
    oval(f, skin.base, 50, 100, 52, 46)
    oval(f, skin.belly, 50, 104, 34, 32)

    // ふく
    o.clothes?.let { drawClothes(f, it) }

    // うで(パーカーのときはそで)
    val armColor = if (o.clothes == Item.BearHoodie) HOODIE else skin.base
    rotate(25f, f.p(25, 92)) { oval(f, armColor, 25, 100, 12, 22) }
    rotate(-25f, f.p(75, 92)) { oval(f, armColor, 75, 100, 12, 22) }
    if (armColor != skin.base) {
        circle(f, skin.base, 17, 109, 4.5)
        circle(f, skin.base, 83, 109, 4.5)
    }

    // くつ
    o.shoes?.let { drawShoes(f, it) }

    // あたま
    circle(f, skin.base, 35, 36, 12.5)
    circle(f, skin.base, 65, 36, 12.5)
    oval(f, skin.base, 50, 54, 72, 48)
    // うろこ
    circle(f, skin.dark, 50, 31.5, 2.6)
    circle(f, skin.dark, 44, 32.5, 2.2)
    circle(f, skin.dark, 56, 32.5, 2.2)

    // はなさきとくち
    oval(f, skin.base, 50, 68, 56, 26)
    circle(f, skin.dark, 44, 62, 1.6)
    circle(f, skin.dark, 56, 62, 1.6)
    drawArc(
        skin.dark,
        startAngle = 20f,
        sweepAngle = 140f,
        useCenter = false,
        topLeft = f.p(34, 58),
        size = f.sz(32, 16),
        style = Stroke(width = f.d(2.2), cap = StrokeCap.Round),
    )
    drawPath(f.poly(41f, 72.6f, 44f, 72.9f, 42.5f, 76f), Color.White)
    drawPath(f.poly(56f, 72.9f, 59f, 72.6f, 57.5f, 76f), Color.White)

    // ほっぺ
    oval(f, CHEEK, 22, 63, 10, 6)
    oval(f, CHEEK, 78, 63, 10, 6)

    // め
    eye(f, 35f, 37f, blink)
    eye(f, 65f, 37f, blink)

    o.glasses?.let { drawGlasses(f, it) }
    o.hat?.let { drawHat(f, it) }
}

private fun DrawScope.eye(f: Frame, cx: Float, cy: Float, blink: Boolean) {
    if (blink) {
        drawArc(
            INK,
            startAngle = 200f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = f.p(cx - 6f, cy - 2f),
            size = f.sz(12, 8),
            style = Stroke(width = f.d(2.2), cap = StrokeCap.Round),
        )
    } else {
        circle(f, Color.White, cx, cy, 9)
        circle(f, INK, cx + 1f, cy + 1f, 5.5)
        circle(f, Color.White, cx + 2.8f, cy - 1.8f, 2)
    }
}

fun DrawScope.drawClothes(f: Frame, item: Item) {
    when (item) {
        Item.PastelDress -> {
            val c = Color(0xFFFFB3D1)
            drawPath(f.poly(36f, 80f, 64f, 80f, 76f, 120f, 24f, 120f), c)
            for (i in 0..5) circle(f, c, 26.5f + i * 9.4f, 120, 4.8)
            oval(f, Color.White, 44.5, 82, 9, 6)
            oval(f, Color.White, 55.5, 82, 9, 6)
            drawPath(f.heart(50f, 96f, 10f), Color(0xFFFF5C8D))
            for ((x, y) in listOf(36 to 108, 50 to 112, 64 to 108, 43 to 103, 57 to 103)) {
                circle(f, Color(0xCCFFFFFF), x, y, 1.3)
            }
        }

        Item.BearHoodie -> {
            oval(f, HOODIE, 50, 100, 54, 47)
            rrect(f, HOODIE_LIGHT, 37, 104, 63, 116, 5)
            circle(f, HOODIE_LIGHT, 45, 87, 3)
            circle(f, HOODIE_LIGHT, 55, 87, 3)
            circle(f, HOODIE_LIGHT, 50, 92, 6.5)
            circle(f, INK, 47.6, 91, 0.9)
            circle(f, INK, 52.4, 91, 0.9)
            circle(f, Color(0xFF6B4226), 50, 93.5, 1.2)
        }

        Item.DotOveralls -> {
            val c = Color(0xFF6FA8DC)
            rrect(f, c, 26, 99, 74, 122, 12)
            rrect(f, c, 38, 84, 62, 102, 4)
            drawLine(c, f.p(39, 85), f.p(33, 79), f.d(3.5), cap = StrokeCap.Round)
            drawLine(c, f.p(61, 85), f.p(67, 79), f.d(3.5), cap = StrokeCap.Round)
            circle(f, Color(0xFFFFD45C), 40.5, 87, 1.8)
            circle(f, Color(0xFFFFD45C), 59.5, 87, 1.8)
            val dots = listOf(
                31 to 105, 41 to 109, 52 to 106, 63 to 110, 70 to 104,
                35 to 116, 47 to 117, 58 to 118, 68 to 117, 45 to 93, 55 to 96,
            )
            for ((x, y) in dots) circle(f, Color.White, x, y, 1.6)
        }

        else -> Unit
    }
}

fun DrawScope.drawShoes(f: Frame, item: Item) {
    for (x in listOf(37f, 63f)) {
        when (item) {
            Item.BunnySlippers -> {
                oval(f, Color(0x22000000), x, 132, 24, 5)
                oval(f, Color.White, x - 3.5f, 120, 5, 11)
                oval(f, Color.White, x + 3.5f, 120, 5, 11)
                oval(f, PINK, x - 3.5f, 120.5, 2.4, 7)
                oval(f, PINK, x + 3.5f, 120.5, 2.4, 7)
                oval(f, Color.White, x, 128, 24, 14)
                circle(f, INK, x - 3f, 127, 1)
                circle(f, INK, x + 3f, 127, 1)
                circle(f, PINK, x, 129.5, 1.2)
            }

            Item.RibbonShoes -> {
                oval(f, Color(0xFFE84A5F), x, 128, 22, 13)
                oval(f, Color(0x55FFFFFF), x - 4f, 125.5, 7, 3)
                bow(f, Color(0xFFFFC2D1), x, 122.5f, 8f)
            }

            else -> Unit
        }
    }
}

fun DrawScope.drawHat(f: Frame, item: Item) {
    when (item) {
        Item.RibbonBeret -> {
            val c = Color(0xFFE85D75)
            oval(f, c, 50, 21, 58, 15)
            circle(f, c, 50, 13.5, 2.6)
            bow(f, Color(0xFFFFC2D1), 70f, 22f, 11f)
        }

        Item.CatKnit -> {
            val c = Color(0xFFB9A7E8)
            drawPath(f.poly(28f, 16f, 32f, 1f, 43f, 11f), c)
            drawPath(f.poly(72f, 16f, 68f, 1f, 57f, 11f), c)
            drawPath(f.poly(31f, 13f, 33f, 5f, 39f, 11f), PINK)
            drawPath(f.poly(69f, 13f, 67f, 5f, 61f, 11f), PINK)
            drawArc(c, 180f, 180f, true, topLeft = f.p(26, 6), size = f.sz(48, 36))
            rrect(f, Color(0xFF9D88DB), 25, 20, 75, 28, 4)
            for (i in 0..5) {
                drawLine(Color(0x33FFFFFF), f.p(30 + i * 8, 21.5), f.p(30 + i * 8, 26.5), f.d(1.2))
            }
        }

        Item.StrawberryHat -> {
            val red = Color(0xFFF2545B)
            val green = Color(0xFF4CB963)
            drawArc(red, 180f, 180f, true, topLeft = f.p(26, 4), size = f.sz(48, 40))
            rrect(f, red, 26, 18, 74, 27, 4)
            val seeds = listOf(36 to 14, 44 to 9, 52 to 12, 60 to 9, 66 to 16, 40 to 21, 50 to 20, 60 to 22, 31 to 21)
            for ((x, y) in seeds) oval(f, Color(0xFFFFE08A), x, y, 1.4, 2.2)
            for (a in listOf(-70f, -35f, 0f, 35f, 70f)) {
                rotate(a, f.p(50, 5)) { oval(f, green, 50, 0, 5, 10) }
            }
            rrect(f, green, 49, -6, 51, 0, 1)
        }

        else -> Unit
    }
}

fun DrawScope.drawGlasses(f: Frame, item: Item) {
    when (item) {
        Item.RoundGlasses -> {
            val st = Stroke(width = f.d(2))
            for (cx in listOf(35, 65)) {
                drawCircle(Color(0x2299CCFF), f.d(11), f.p(cx, 37))
                drawCircle(INK, f.d(11.5), f.p(cx, 37), style = st)
            }
            drawLine(INK, f.p(46.5, 36), f.p(53.5, 36), f.d(2))
            drawLine(INK, f.p(23.5, 35), f.p(18, 33), f.d(2))
            drawLine(INK, f.p(76.5, 35), f.p(82, 33), f.d(2))
        }

        Item.HeartGlasses -> {
            val c = Color(0xFFFF4F8B)
            for (cx in listOf(35f, 65f)) {
                val h = f.heart(cx, 40f, 30f)
                drawPath(h, Color(0x55FF7AA8))
                drawPath(h, c, style = Stroke(width = f.d(2.2)))
            }
            drawLine(c, f.p(46, 36), f.p(54, 36), f.d(2))
        }

        Item.StarGlasses -> {
            val c = Color(0xFFFFB800)
            for (cx in listOf(35f, 65f)) {
                val s = f.star(cx, 38f, 14f, 6.5f)
                drawPath(s, Color(0x66FFD45C))
                drawPath(s, c, style = Stroke(width = f.d(2.2)))
            }
            drawLine(c, f.p(47, 36), f.p(53, 36), f.d(2))
        }

        else -> Unit
    }
}

/** おきがえボタン用の小さな絵 */
fun DrawScope.drawItemPreview(item: Item) {
    when (item.category) {
        Category.Hat -> drawHat(Frame.fit(size, 18f, -10f, 82f, 30f), item)
        Category.Glasses -> drawGlasses(Frame.fit(size, 14f, 20f, 86f, 54f), item)
        Category.Clothes -> drawClothes(Frame.fit(size, 18f, 76f, 82f, 126f), item)
        Category.Shoes -> drawShoes(Frame.fit(size, 22f, 110f, 78f, 138f), item)
        Category.BodyColor -> Unit
    }
}

/** タブ用の絵 */
fun DrawScope.drawCategoryIcon(c: Category) {
    if (c == Category.BodyColor) {
        val f = Frame.fit(size, 0f, 0f, 100f, 100f)
        val colors = SkinColor.entries
        colors.forEachIndexed { i, sc ->
            val a = -PI / 2 + i * 2 * PI / colors.size
            circle(f, sc.base, 50 + 26 * cos(a), 50 + 26 * sin(a), 20)
        }
    } else {
        drawItemPreview(Item.entries.first { it.category == c })
    }
}

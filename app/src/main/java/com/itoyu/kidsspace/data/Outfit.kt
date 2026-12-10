package com.itoyu.kidsspace.data

import androidx.compose.ui.graphics.Color

/** おきがえのタブ */
enum class Category(val label: String) {
    Hat("ぼうし"),
    Glasses("メガネ"),
    Clothes("ふく"),
    Shoes("くつ"),
    BodyColor("いろ"),
}

/** 着られるもの */
enum class Item(val category: Category, val label: String) {
    RibbonBeret(Category.Hat, "リボンのベレーぼう"),
    CatKnit(Category.Hat, "ネコみみニット"),
    StrawberryHat(Category.Hat, "いちごのぼうし"),
    HeartGlasses(Category.Glasses, "ハートのメガネ"),
    StarGlasses(Category.Glasses, "ほしのメガネ"),
    RoundGlasses(Category.Glasses, "まるメガネ"),
    PastelDress(Category.Clothes, "パステルワンピース"),
    BearHoodie(Category.Clothes, "くまのパーカー"),
    DotOveralls(Category.Clothes, "みずたまオーバーオール"),
    BunnySlippers(Category.Shoes, "うさぎスリッパ"),
    RibbonShoes(Category.Shoes, "リボンのくつ"),
}

/** ワニッピの体の色 */
enum class SkinColor(val label: String, val base: Color, val dark: Color, val belly: Color) {
    Green("みどり", Color(0xFF5CC46A), Color(0xFF3E9E4E), Color(0xFFFFF1B8)),
    Pink("ピンク", Color(0xFFFF8FB8), Color(0xFFE0679A), Color(0xFFFFF0F5)),
    Sky("みずいろ", Color(0xFF6FC6F2), Color(0xFF3FA0D6), Color(0xFFE8F7FF)),
    Yellow("きいろ", Color(0xFFFFD45C), Color(0xFFE6B32E), Color(0xFFFFF8DA)),
    Purple("むらさき", Color(0xFFB494F0), Color(0xFF8E6BD6), Color(0xFFF3ECFF)),
}

/** いまの格好 */
data class Outfit(
    val hat: Item? = null,
    val glasses: Item? = null,
    val clothes: Item? = null,
    val shoes: Item? = null,
    val skin: SkinColor = SkinColor.Green,
) {
    fun worn(c: Category): Item? = when (c) {
        Category.Hat -> hat
        Category.Glasses -> glasses
        Category.Clothes -> clothes
        Category.Shoes -> shoes
        Category.BodyColor -> null
    }

    fun without(c: Category): Outfit = when (c) {
        Category.Hat -> copy(hat = null)
        Category.Glasses -> copy(glasses = null)
        Category.Clothes -> copy(clothes = null)
        Category.Shoes -> copy(shoes = null)
        Category.BodyColor -> this
    }

    /** 着ていなければ着る、着ていれば脱ぐ */
    fun toggle(item: Item): Outfit =
        if (worn(item.category) == item) {
            without(item.category)
        } else {
            when (item.category) {
                Category.Hat -> copy(hat = item)
                Category.Glasses -> copy(glasses = item)
                Category.Clothes -> copy(clothes = item)
                Category.Shoes -> copy(shoes = item)
                Category.BodyColor -> this
            }
        }

    /** 体の色はそのままで、全部脱ぐ */
    fun naked(): Outfit = Outfit(skin = skin)

    fun encode(): String = listOf(
        hat?.name.orEmpty(),
        glasses?.name.orEmpty(),
        clothes?.name.orEmpty(),
        shoes?.name.orEmpty(),
        skin.name,
    ).joinToString(",")

    companion object {
        fun decode(s: String?): Outfit {
            if (s.isNullOrBlank()) return Outfit()
            val parts = s.split(",")
            fun itemAt(i: Int): Item? {
                val name = parts.getOrNull(i)?.takeIf { it.isNotEmpty() } ?: return null
                return Item.entries.firstOrNull { it.name == name }
            }
            val skin = parts.getOrNull(4)?.let { n -> SkinColor.entries.firstOrNull { it.name == n } }
                ?: SkinColor.Green
            return Outfit(itemAt(0), itemAt(1), itemAt(2), itemAt(3), skin)
        }
    }
}

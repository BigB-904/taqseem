package com.fast.taqseem

import android.content.Context

data class Item(
    var id: Int = 0,
    var driveId: Int = 0,
    var name: String = "",
    var perFamily: Int = 1,
    var stock: Int = 0
)

fun itemName(c: Context, name: String): String {
    if (name == "ration") {
        return c.getString(R.string.ration_bag)
    } else if (name == "tent") {
        return c.getString(R.string.tent)
    } else if (name == "medicine") {
        return c.getString(R.string.medicine_kit)
    } else if (name == "hygiene") {
        return c.getString(R.string.hygiene_kit)
    } else if (name == "blanket") {
        return c.getString(R.string.blanket)
    } else if (name == "clothes") {
        return c.getString(R.string.clothes)
    } else if (name == "water") {
        return c.getString(R.string.water)
    } else if (name == "baby_food") {
        return c.getString(R.string.baby_food)
    }
    return name
}

fun itemIcon(name: String): Int {
    if (name == "ration") {
        return R.drawable.ic_wheat
    } else if (name == "tent") {
        return R.drawable.ic_tent
    } else if (name == "medicine") {
        return R.drawable.ic_pill
    } else if (name == "hygiene" || name == "water") {
        return R.drawable.ic_droplet
    }
    return R.drawable.ic_logo
}

fun itemColor(name: String): Int {
    if (name == "ration" || name == "baby_food") {
        return R.color.amber
    } else if (name == "tent" || name == "water") {
        return R.color.blue
    } else if (name == "medicine") {
        return R.color.red
    }
    return R.color.green
}

fun itemSoftColor(name: String): Int {
    if (name == "ration" || name == "baby_food") {
        return R.color.amber_soft
    } else if (name == "tent" || name == "water") {
        return R.color.blue_soft
    } else if (name == "medicine") {
        return R.color.red_soft
    }
    return R.color.green_soft
}

package com.fast.taqseem

data class Family(
    var token: String = "",
    var name: String = "",
    var cnic: String = "",
    var area: String = "",
    var members: Int = 0,
    var urgency: String = "normal",
    var status: String = "waiting",
    var uploaded: Boolean = false,
    var id: Int = 0,
    var uid: String = "",
    var driveId: Int = 0,
    var phone: String = "",
    var needs: String = "",
    var photo: String = "",
    var photoUrl: String = "",
    var addedBy: Int = 0,
    var addedByName: String = "",
    var createdAt: Long = 0
)

fun showToken(token: Int): String {
    return token.toString().padStart(3, '0')
}

fun sameArea(a: String, b: String): Boolean {
    return a.trim().lowercase() == b.trim().lowercase()
}

fun topAreas(families: ArrayList<Family>, count: Int): ArrayList<String> {
    var names = ArrayList<String>()
    var counts = ArrayList<Int>()
    for (family in families) {
        var found = -1
        for (i in 0 until names.size) {
            if (sameArea(names[i], family.area)) {
                found = i
            }
        }
        if (found == -1) {
            names.add(family.area.trim())
            counts.add(1)
        } else {
            counts[found] = counts[found] + 1
        }
    }

    var top = ArrayList<String>()
    while (top.size < count && names.size > 0) {
        var best = 0
        for (i in 0 until names.size) {
            if (counts[i] > counts[best]) {
                best = i
            }
        }
        top.add(names[best])
        names.removeAt(best)
        counts.removeAt(best)
    }
    return top
}

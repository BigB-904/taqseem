package com.fast.taqseem

data class Handover(
    var id: Int = 0,
    var uid: String = "",
    var driveId: Int = 0,
    var familyUid: String = "",
    var photo: String = "",
    var photoUrl: String = "",
    var givenBy: Int = 0,
    var givenByName: String = "",
    var createdAt: Long = 0,
    var uploaded: Boolean = false
)

data class HandoverItem(
    var handoverUid: String = "",
    var itemId: Int = 0,
    var qty: Int = 0,
    var reason: String = ""
)

data class HistoryRow(
    var handover: Handover = Handover(),
    var item: HandoverItem = HandoverItem()
)

data class RecentRow(
    var title: String = "",
    var sub: String = "",
    var time: Long = 0,
    var uploaded: Boolean = false,
    var familyUid: String = "",
    var handover: Boolean = false
)

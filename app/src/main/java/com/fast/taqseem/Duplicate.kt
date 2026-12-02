package com.fast.taqseem

data class Duplicate(
    var id: Int = 0,
    var driveId: Int = 0,
    var familyA: String = "",
    var familyB: String = "",
    var status: String = "pending",
    var createdAt: Long = 0
)

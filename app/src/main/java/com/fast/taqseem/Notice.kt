package com.fast.taqseem

data class Notice(
    var id: Int = 0,
    var driveId: Int = 0,
    var type: String = "",
    var ref: String = "",
    var text: String = "",
    var fromName: String = "",
    var createdAt: Long = 0,
    var seen: Boolean = false
)

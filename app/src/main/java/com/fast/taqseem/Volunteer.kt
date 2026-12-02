package com.fast.taqseem

data class Volunteer(
    var name: String = "",
    var initials: String = "",
    var families: Int = 0,
    var handovers: Int = 0,
    var coordinator: Boolean = false,
    var syncTime: String = "",
    var notUploaded: Int = 0,
    var activeToday: Boolean = false,
    var color: Int = 0,
    var userId: Int = 0,
    var lastSync: Long = 0
)

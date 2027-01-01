package com.mgprojects.detachyou.data

data class AppEntry(
    val packageName: String,
    val label: String,
    val installed: Boolean = true,
    val isSystem: Boolean = false,
    val fromPlayStore: Boolean = false,
)

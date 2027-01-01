package com.mgprojects.detachyou.ui.navigation

/** Every page and the page that Back returns to. */
enum class Screen(val parent: Screen?) {
    HOME(null),
    APPS(HOME),
    ABOUT(HOME),
    LICENSE(ABOUT),
    CREDITS(ABOUT);

    val depth: Int get() = if (parent == null) 0 else parent.depth + 1
}

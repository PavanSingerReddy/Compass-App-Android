package com.diksoochi.compass.data

/**
 * What makes this build the Malayalam app. Each language branch has its own edition, made of this
 * object, `res/values/edition.xml` and the `applicationId` in `app/build.gradle.kts`.
 */
object Edition {
    /** Shown on first launch. Must not be English, which borrows its fonts from this language. */
    val defaultLanguage = AppLanguage.MALAYALAM

    /** Order of the choices in Settings: the edition's own language first. */
    val languages = listOf(defaultLanguage) + (AppLanguage.entries - defaultLanguage)
}

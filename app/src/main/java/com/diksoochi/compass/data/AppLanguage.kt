package com.diksoochi.compass.data

/**
 * The languages this app can be shown in. The name is what gets stored, so never rename an entry.
 *
 * @property tag selects the `res/values-xx` folder and how numbers are written.
 */
enum class AppLanguage(val tag: String) {
    TELUGU("te-IN"),
    HINDI("hi-IN"),
    ENGLISH("en-IN");

    /** Language of the small second line under the direction: English, or the edition's own. */
    val companion: AppLanguage
        get() = if (this == ENGLISH) Edition.defaultLanguage else ENGLISH
}

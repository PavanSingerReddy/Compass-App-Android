package com.diksoochi.compass

import android.content.Intent
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertSame
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MainActivityTest {

    /** "Open" after installing starts the app a little differently from its icon. Old versions of Android care. */
    @Test
    fun theIconReturnsToTheAppThatWasOpenedAfterInstalling() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val context = instrumentation.targetContext
        val icon = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
            .setClass(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val opened = instrumentation.startActivitySync(Intent(icon).setPackage(context.packageName))
        val screens = instrumentation.addMonitor(MainActivity::class.java.name, null, false)
        try {
            context.startActivity(icon)
            // Also reports the first one when it comes back to the front.
            val shown = instrumentation.waitForMonitorWithTimeout(screens, 3_000) ?: opened
            assertSame("a second compass on top of the first", opened, shown)
        } finally {
            instrumentation.removeMonitor(screens)
            opened.finishAndRemoveTask()
        }
    }
}

package dev.marcosfarias.pokedex.blackbox

import android.content.Intent
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.BySelector
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.UiObject2
import androidx.test.uiautomator.Until
import org.junit.Assert.assertNull
import org.junit.Before

open class BaseBlackBoxTest {

    private val instrumentation = InstrumentationRegistry.getInstrumentation()

    protected val device: UiDevice = UiDevice.getInstance(instrumentation)
    protected val packageName: String = instrumentation.targetContext.packageName

    @Before
    fun launchApp() {
        val context = instrumentation.targetContext
        val launchIntent = checkNotNull(
            context.packageManager.getLaunchIntentForPackage(packageName)
        ) {
            "Launch intent not found for $packageName"
        }.apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        }

        context.startActivity(launchIntent)
        check(device.wait(Until.hasObject(By.res(packageName, "search_title")), APP_LAUNCH_TIMEOUT)) {
            "Home screen did not appear within $APP_LAUNCH_TIMEOUT ms"
        }
    }

    protected fun waitForRes(resId: String, timeout: Long = UI_TIMEOUT): UiObject2 {
        return waitForObject(By.res(packageName, resId), timeout)
    }

    protected fun waitForText(text: String, timeout: Long = UI_TIMEOUT): UiObject2 {
        return waitForObject(By.text(text), timeout)
    }

    protected fun assertTextAbsent(text: String, timeout: Long = SHORT_TIMEOUT) {
        assertNull(
            "Text '$text' was unexpectedly displayed",
            device.wait(Until.findObject(By.text(text)), timeout)
        )
    }

    protected fun swipeUp() {
        val displayWidth = device.displayWidth / 2
        val startY = (device.displayHeight * 0.8).toInt()
        val endY = (device.displayHeight * 0.2).toInt()
        device.swipe(displayWidth, startY, displayWidth, endY, 24)
    }

    protected fun openPokedexFromHome() {
        waitForText("Pokedex").click()
        waitForRes("speedDial")
        waitForRes("recyclerView")
    }

    protected fun openSearchBottomSheet() {
        openPokedexFromHome()
        waitForRes("speedDial").click()
        waitForText("Search").click()
        waitForText("Search Pokemon, Move, Ability, etc")
    }

    protected fun openGenerationBottomSheet() {
        openPokedexFromHome()
        waitForRes("speedDial").click()
        waitForText("All Gen").click()
        waitForText("Generation")
    }

    private fun waitForObject(selector: BySelector, timeout: Long): UiObject2 {
        return checkNotNull(device.wait(Until.findObject(selector), timeout)) {
            "UI object was not found within $timeout ms for selector: $selector"
        }
    }

    private companion object {
        const val APP_LAUNCH_TIMEOUT = 10_000L
        const val UI_TIMEOUT = 5_000L
        const val SHORT_TIMEOUT = 1_000L
    }
}
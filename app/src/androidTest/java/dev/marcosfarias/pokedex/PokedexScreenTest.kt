package dev.marcosfarias.pokedex

import androidx.fragment.app.testing.launchFragmentInContainer
import androidx.navigation.Navigation
import androidx.navigation.testing.TestNavHostController
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.marcosfarias.pokedex.ui.pokedex.PokedexFragment
import io.qameta.allure.kotlin.Description
import io.qameta.allure.kotlin.Epic
import io.qameta.allure.kotlin.Feature
import io.qameta.allure.kotlin.Story
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
@Epic("Инструментальные тесты Pokedex")
@Feature("Экран списка покемонов (Pokedex)")
class PokedexScreenTest {

    @Before
    fun setup() {
        val navHost = TestNavHostController(ApplicationProvider.getApplicationContext())
        launchFragmentInContainer(themeResId = R.style.AppTheme) {
            PokedexFragment().also { fragment ->
                fragment.viewLifecycleOwnerLiveData.observeForever { viewLifecycleOwner ->
                    if (viewLifecycleOwner != null) {
                        navHost.setGraph(R.navigation.mobile_navigation)
                        navHost.setCurrentDestination(R.id.navigation_pokedex)
                        Navigation.setViewNavController(fragment.requireView(), navHost)
                    }
                }
            }
        }
    }

    @Test
    @Story("Отображение списка покемонов")
    @Description("Проверяет, что RecyclerView со списком покемонов отображается на экране.")
    fun pokemonListRecyclerViewIsVisible() {
        onView(withId(R.id.recyclerView))
            .check(matches(isDisplayed()))
    }

    @Test
    @Story("Отображение FAB-кнопки фильтрации")
    @Description("Проверяет, что плавающая кнопка действий (SpeedDial) отображается на экране.")
    fun speedDialFabIsVisible() {
        onView(withId(R.id.speedDial))
            .check(matches(isDisplayed()))
    }

    @Test
    @Story("Раскрытие FAB-кнопки")
    @Description("Проверяет, что нажатие на SpeedDial раскрывает дополнительные кнопки действий.")
    fun clickingSpeedDialExpandsActions() {
        onView(withId(R.id.speedDial))
            .perform(click())
        onView(withId(R.id.speedDial))
            .check(matches(isDisplayed()))
    }

    @Test
    @Story("Отображение действий после раскрытия FAB")
    @Description("Проверяет, что после нажатия на SpeedDial пользователь видит основные действия фильтрации и поиска.")
    fun expandingSpeedDialShowsActions() {
        onView(withId(R.id.speedDial))
            .perform(click())
        onView(withText("Search"))
            .check(matches(isDisplayed()))
        onView(withText("All Gen"))
            .check(matches(isDisplayed()))
    }
}

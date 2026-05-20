package dev.marcosfarias.pokedex

import android.os.Bundle
import androidx.fragment.app.testing.launchFragmentInContainer
import androidx.navigation.Navigation
import androidx.navigation.testing.TestNavHostController
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.assertion.ViewAssertions.doesNotExist
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.marcosfarias.pokedex.ui.dashboard.DashboardFragment
import io.qameta.allure.kotlin.Description
import io.qameta.allure.kotlin.Epic
import io.qameta.allure.kotlin.Feature
import io.qameta.allure.kotlin.Story
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
@Epic("Инструментальные тесты Pokedex")
@Feature("Экран детальной карточки покемона (Dashboard)")
class DashboardScreenTest {

    private fun launchDashboardWithArgs(id: String, name: String) {
        val args = Bundle().apply {
            putString("id", id)
            putString("name", name)
        }
        val navHost = TestNavHostController(ApplicationProvider.getApplicationContext())
        launchFragmentInContainer(fragmentArgs = args, themeResId = R.style.AppTheme) {
            DashboardFragment().also { fragment ->
                fragment.viewLifecycleOwnerLiveData.observeForever { viewLifecycleOwner ->
                    if (viewLifecycleOwner != null) {
                        navHost.setGraph(R.navigation.mobile_navigation)
                        navHost.setCurrentDestination(R.id.navigation_dashboard)
                        Navigation.setViewNavController(fragment.requireView(), navHost)
                    }
                }
            }
        }
    }

    @Test
    @Story("Отображение AppBar с именем покемона")
    @Description("Проверяет, что AppBar с именем покемона отображается на экране детальной карточки.")
    fun appBarIsVisibleWithPokemonName() {
        launchDashboardWithArgs("001", "Bulbasaur")
        onView(withId(R.id.app_bar))
            .check(matches(isDisplayed()))
    }

    @Test
    @Story("Отображение вкладок (TabLayout)")
    @Description("Проверяет, что TabLayout с вкладками About, Stats, Evolution, Moves отображается на экране.")
    fun tabLayoutIsVisible() {
        launchDashboardWithArgs("001", "Bulbasaur")
        onView(withId(R.id.tabs))
            .check(matches(isDisplayed()))
    }

    @Test
    @Story("Отображение ViewPager с содержимым вкладок")
    @Description("Проверяет, что ViewPager с содержимым вкладок виден на экране детальной карточки покемона.")
    fun viewPagerIsVisible() {
        launchDashboardWithArgs("001", "Bulbasaur")
        onView(withId(R.id.viewPager))
            .check(matches(isDisplayed()))
    }

    @Test
    @Story("Ошибочный сценарий: неизвестная вкладка не отображается")
    @Description("Проверяет, что на экране детальной карточки не появляется вкладка с произвольным невалидным названием.")
    fun unknownTabIsNotDisplayed() {
        launchDashboardWithArgs("001", "Bulbasaur")
        onView(withText("Unknown tab"))
            .check(doesNotExist())
    }
}

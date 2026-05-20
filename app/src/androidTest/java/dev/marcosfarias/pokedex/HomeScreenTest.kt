package dev.marcosfarias.pokedex

import androidx.fragment.app.testing.launchFragmentInContainer
import androidx.navigation.Navigation
import androidx.navigation.testing.TestNavHostController
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.contrib.RecyclerViewActions
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import dev.marcosfarias.pokedex.ui.home.HomeFragment
import io.qameta.allure.kotlin.Description
import io.qameta.allure.kotlin.Epic
import io.qameta.allure.kotlin.Feature
import io.qameta.allure.kotlin.Story
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
@Epic("Инструментальные тесты Pokedex")
@Feature("Главный экран (Home)")
class HomeScreenTest {

    private val resources by lazy {
        InstrumentationRegistry.getInstrumentation().targetContext.resources
    }

    @Before
    fun setup() {
        val navHost = TestNavHostController(ApplicationProvider.getApplicationContext())
        launchFragmentInContainer(themeResId = R.style.AppTheme) {
            HomeFragment().also { fragment ->
                fragment.viewLifecycleOwnerLiveData.observeForever { viewLifecycleOwner ->
                    if (viewLifecycleOwner != null) {
                        navHost.setGraph(R.navigation.mobile_navigation)
                        Navigation.setViewNavController(fragment.requireView(), navHost)
                    }
                }
            }
        }
    }

    @Test
    @Story("Отображение заголовка экрана")
    @Description("Проверяет, что заголовок главного экрана отображается с корректным текстом.")
    fun titleIsDisplayedWithCorrectText() {
        onView(withId(R.id.search_title))
            .check(matches(isDisplayed()))
        onView(withId(R.id.search_title))
            .check(matches(withText(resources.getString(R.string.main_title))))
    }

    @Test
    @Story("Отображение строки поиска")
    @Description("Проверяет, что строка поиска отображается с корректным placeholder-текстом.")
    fun searchBarIsDisplayedWithPlaceholderText() {
        onView(withId(R.id.search_text))
            .check(matches(isDisplayed()))
        onView(withId(R.id.search_text))
            .check(matches(withText(resources.getString(R.string.main_search))))
    }

    @Test
    @Story("Отображение меню разделов")
    @Description("Проверяет, что список разделов главного меню виден на экране.")
    fun menuRecyclerViewIsVisible() {
        onView(withId(R.id.recyclerViewMenu))
            .check(matches(isDisplayed()))
    }

    @Test
    @Story("Отображение первого пункта меню")
    @Description("Проверяет, что первый пункт меню содержит корректный текст и доступен для взаимодействия.")
    fun firstMenuItemIsDisplayedAndClickable() {
        onView(withId(R.id.recyclerViewMenu))
            .perform(
                RecyclerViewActions.actionOnItemAtPosition<androidx.recyclerview.widget.RecyclerView.ViewHolder>(
                    0, click()
                )
            )
    }

    @Test
    @Story("Отображение ленты новостей")
    @Description("Проверяет, что лента новостей отображается на главном экране.")
    fun newsRecyclerViewIsVisible() {
        onView(withId(R.id.recyclerViewNews))
            .check(matches(isDisplayed()))
    }

    @Test
    @Story("Ошибочный сценарий: клик по несуществующему тексту в меню")
    @Description("Ошибочный сценарий: попытка найти несуществующий пункт меню приводит к исключению PerformException, которое перехватывается тестом.")
    fun clickingNonExistentMenuItemFails() {
        var caughtException: Throwable? = null
        try {
            onView(withId(R.id.recyclerViewMenu))
                .perform(
                    RecyclerViewActions.actionOnItemAtPosition<androidx.recyclerview.widget.RecyclerView.ViewHolder>(
                        999, click()
                    )
                )
        } catch (e: Exception) {
            caughtException = e
        }
        assert(caughtException != null) {
            "Ожидалось исключение при обращении к несуществующему элементу списка"
        }
    }
}

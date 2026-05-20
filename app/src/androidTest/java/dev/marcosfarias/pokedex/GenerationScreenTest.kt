package dev.marcosfarias.pokedex

import androidx.fragment.app.testing.launchFragmentInContainer
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.contrib.RecyclerViewActions
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.marcosfarias.pokedex.ui.generation.GenerationFragment
import io.qameta.allure.kotlin.Description
import io.qameta.allure.kotlin.Epic
import io.qameta.allure.kotlin.Feature
import io.qameta.allure.kotlin.Story
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
@Epic("Инструментальные тесты Pokedex")
@Feature("Экран выбора поколений (Generation)")
class GenerationScreenTest {

    @Before
    fun setup() {
        launchFragmentInContainer(themeResId = R.style.AppTheme) {
            GenerationFragment()
        }
    }

    @Test
    @Story("Отображение списка поколений")
    @Description("Проверяет, что RecyclerView со списком поколений отображается в диалоге выбора поколений.")
    fun generationRecyclerViewIsVisible() {
        onView(withId(R.id.recyclerView))
            .check(matches(isDisplayed()))
    }

    @Test
    @Story("Заголовок диалога поколений")
    @Description("Проверяет, что заголовок диалога выбора поколений содержит корректный текст.")
    fun generationDialogTitleIsDisplayed() {
        onView(withText(R.string.generation))
            .check(matches(isDisplayed()))
    }

    @Test
    @Story("Клик по первому поколению")
    @Description("Проверяет, что первый элемент списка поколений можно нажать.")
    fun firstGenerationItemIsClickable() {
        onView(withId(R.id.recyclerView))
            .perform(
                RecyclerViewActions.actionOnItemAtPosition<androidx.recyclerview.widget.RecyclerView.ViewHolder>(
                    0, click()
                )
            )
    }

    @Test
    @Story("Ошибочный сценарий: клик по несуществующему поколению")
    @Description("Ошибочный сценарий: попытка кликнуть по поколению с индексом, превышающим количество элементов (8 поколений), приводит к исключению, которое перехватывается тестом.")
    fun clickingOutOfBoundsGenerationIndexFails() {
        var caughtException: Throwable? = null
        try {
            onView(withId(R.id.recyclerView))
                .perform(
                    RecyclerViewActions.actionOnItemAtPosition<androidx.recyclerview.widget.RecyclerView.ViewHolder>(
                        100, click()
                    )
                )
        } catch (e: Exception) {
            caughtException = e
        }
        assert(caughtException != null) {
            "Ожидалось исключение при обращении к элементу с несуществующим индексом"
        }
    }
}

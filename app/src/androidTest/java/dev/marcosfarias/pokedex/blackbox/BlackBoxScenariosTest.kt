package dev.marcosfarias.pokedex.blackbox

import androidx.test.ext.junit.runners.AndroidJUnit4
import io.qameta.allure.kotlin.Description
import io.qameta.allure.kotlin.Epic
import io.qameta.allure.kotlin.Feature
import io.qameta.allure.kotlin.Story
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
@Epic("Сценарные black-box тесты Pokedex")
@Feature("Основные пользовательские маршруты через Ui Automator")
class BlackBoxScenariosTest : BaseBlackBoxTest() {

    @Test
    @Story("Запуск приложения и отображение Home")
    @Description("Проверяет, что после запуска приложения пользователь видит главный экран, заголовок, строку поиска и меню разделов.")
    fun homeScreenShowsMainContent() {
        waitForRes("search_title")
        waitForRes("search_text")
        waitForRes("recyclerViewMenu")
        waitForText("Pokémon News")
    }

    @Test
    @Story("Переход из Home в Pokedex")
    @Description("Проверяет основной сценарий перехода с главного экрана в список покемонов через пункт меню Pokedex.")
    fun homeMenuOpensPokedexScreen() {
        openPokedexFromHome()
        waitForText("Pokedex")
        waitForRes("speedDial")
    }

    @Test
    @Story("Переход из Home в новость")
    @Description("Проверяет, что пользователь может открыть экран детальной новости с главного экрана приложения.")
    fun newsCardOpensNewsDetailsScreen() {
        swipeUp()
        waitForText("Pokémon Rumble Rush Arrives Soon").click()
        waitForRes("txtNewsTitle")
        waitForText("15 May 2019")
    }

    @Test
    @Story("Открытие поиска из Pokedex")
    @Description("Проверяет сценарий открытия нижнего экрана поиска через кнопку действий на экране списка покемонов.")
    fun searchActionOpensSearchBottomSheet() {
        openSearchBottomSheet()
        waitForText("Search Pokemon, Move, Ability, etc")
    }

    @Test
    @Story("Ошибочный сценарий: неподдерживаемое поколение отсутствует")
    @Description("Проверяет, что в списке поколений пользователь не видит неподдерживаемое поколение Generation IX после открытия фильтра поколений.")
    fun unsupportedGenerationIsNotShown() {
        openGenerationBottomSheet()
        waitForText("Generation I")
        assertTextAbsent("Generation IX")
    }
}
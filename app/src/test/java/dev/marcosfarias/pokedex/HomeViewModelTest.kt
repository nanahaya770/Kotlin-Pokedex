package dev.marcosfarias.pokedex

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import dev.marcosfarias.pokedex.model.Menu
import dev.marcosfarias.pokedex.ui.home.HomeViewModel
import io.mockk.unmockkAll
import io.qameta.allure.Description
import io.qameta.allure.Epic
import io.qameta.allure.Feature
import io.qameta.allure.Story
import org.junit.*

@Epic("Юнит-тесты Pokedex")
@Feature("Главный экран (Home)")
class HomeViewModelTest {

    @get:Rule
    val instantExecutorRule = InstantTaskExecutorRule()

    private lateinit var viewModel: HomeViewModel

    @Before
    fun before() {
        viewModel = HomeViewModel()
    }

    @Test
    @Story("Получение меню разделов")
    @Description("Проверка корректности получения списка разделов меню и их цветов.")
    fun `GIVEN list of menus WHEN call function THEN result as expected`() {
        // GIVEN
        val expected = listOf(
            Menu(id = 1, name = R.string.menu_item_1, color = R.color.lightTeal),
            Menu(id = 1, name = R.string.menu_item_2, color = R.color.lightRed),
            Menu(id = 1, name = R.string.menu_item_3, color = R.color.lightBlue),
            Menu(id = 1, name = R.string.menu_item_4, color = R.color.lightYellow),
            Menu(id = 1, name = R.string.menu_item_5, color = R.color.lightPurple),
            Menu(id = 1, name = R.string.menu_item_6, color = R.color.lightBrown)
        )

        // WHEN
        val result = viewModel.getListMenu()

        // THEN
        val expectedTransformed = expected.map { it.toString() }
        val resultTransformed = result.value!!.map { it.toString() }
        Assert.assertEquals(expectedTransformed, resultTransformed)
    }

    @Test
    @Story("Получение списка новостей")
    @Description("Проверка корректности размера возвращаемого списка новостей.")
    fun `GIVEN list of news WHEN call function THEN result expected size`() {
        // GIVEN
        val expectedSize = 8

        // WHEN
        val result = viewModel.getListNews()

        // THEN
        Assert.assertEquals(expectedSize, result.value!!.size)
    }

    @Test
    @Story("Многократный запрос меню")
    @Description("Проверка того, что при многократном вызове getListMenu возвращается один и тот же непротиворечивый список пунктов меню.")
    fun `GIVEN multiple requests WHEN get menu THEN result lists are equal`() {
        val firstResult = viewModel.getListMenu().value
        val secondResult = viewModel.getListMenu().value
        Assert.assertEquals(firstResult?.map { it.toString() }, secondResult?.map { it.toString() })
    }

    @Test
    @Story("Многократный запрос новостей")
    @Description("Проверка того, что при многократном вызове getListNews возвращается один и тот же непротиворечивый список новостей.")
    fun `GIVEN multiple requests WHEN get news THEN result lists are equal`() {
        val firstResult = viewModel.getListNews().value
        val secondResult = viewModel.getListNews().value
        Assert.assertEquals(firstResult?.size, secondResult?.size)
    }

    companion object {
        @JvmStatic
        @AfterClass
        fun tearDown() {
            unmockkAll()
        }
    }
}

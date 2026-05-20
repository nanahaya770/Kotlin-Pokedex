package dev.marcosfarias.pokedex

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import dev.marcosfarias.pokedex.model.Generation
import dev.marcosfarias.pokedex.ui.generation.GenerationViewModel
import io.mockk.spyk
import io.mockk.unmockkAll
import io.qameta.allure.Description
import io.qameta.allure.Epic
import io.qameta.allure.Feature
import io.qameta.allure.Story
import org.junit.*

@Epic("Юнит-тесты Pokedex")
@Feature("Выбор поколений (Generation)")
class GenerationViewModelTest {

    @get:Rule
    val instantExecutorRule = InstantTaskExecutorRule()

    private lateinit var viewModel: GenerationViewModel

    @Before
    fun before() {
        viewModel = spyk(GenerationViewModel(), recordPrivateCalls = true)
    }

    @Test
    @Story("Получение списка поколений")
    @Description("Проверка корректности получения списка поколений и их соответствия эталону.")
    fun `GIVEN list generation WHEN call function to get generations THEN result as expected`() {
        // GIVEN
        val expected = listOf(
            Generation(id = 1, title = R.string.generation_item_1, image = R.drawable.gen1),
            Generation(id = 1, title = R.string.generation_item_2, image = R.drawable.gen2),
            Generation(id = 1, title = R.string.generation_item_3, image = R.drawable.gen3),
            Generation(id = 1, title = R.string.generation_item_4, image = R.drawable.gen4),
            Generation(id = 1, title = R.string.generation_item_5, image = R.drawable.gen5),
            Generation(id = 1, title = R.string.generation_item_6, image = R.drawable.gen6),
            Generation(id = 1, title = R.string.generation_item_7, image = R.drawable.gen7),
            Generation(id = 1, title = R.string.generation_item_8, image = R.drawable.gen8)
        )

        // WHEN
        val result = viewModel.getListGeneration()

        // THEN
        val expectedTransformed = expected.map { it.toString() }
        val resultTransformed = result.value!!.map { it.toString() }
        Assert.assertEquals(expectedTransformed, resultTransformed)
    }

    @Test
    @Story("Многократный запрос поколений")
    @Description("Проверка того, что при многократном вызове getListGeneration возвращается один и тот же непротиворечивый список поколений.")
    fun `GIVEN multiple requests WHEN get generations THEN result lists are equal`() {
        val firstResult = viewModel.getListGeneration().value
        val secondResult = viewModel.getListGeneration().value
        Assert.assertEquals(firstResult?.map { it.toString() }, secondResult?.map { it.toString() })
    }

    companion object {
        @JvmStatic
        @AfterClass
        fun tearDown() {
            unmockkAll()
        }
    }
}

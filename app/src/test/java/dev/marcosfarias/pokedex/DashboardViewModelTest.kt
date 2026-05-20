package dev.marcosfarias.pokedex

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import dev.marcosfarias.pokedex.database.dao.PokemonDAO
import dev.marcosfarias.pokedex.model.Pokemon
import dev.marcosfarias.pokedex.ui.dashboard.DashboardViewModel
import io.mockk.*
import io.qameta.allure.Description
import io.qameta.allure.Epic
import io.qameta.allure.Feature
import io.qameta.allure.Story
import org.junit.*

@Epic("Юнит-тесты Pokedex")
@Feature("Панель деталей покемона (Dashboard)")
class DashboardViewModelTest {

    @get:Rule
    val instantExecutorRule = InstantTaskExecutorRule()

    private val dao: PokemonDAO = mockk(relaxed = true)
    private lateinit var viewModel: DashboardViewModel

    @Before
    fun before() {
        viewModel = DashboardViewModel(pokemonDAO = dao)
    }

    @Test
    @Story("Получение покемона по ID")
    @Description("Проверка того, что при запросе покемона по конкретному ID метод DAO вызывается ровно один раз с нужным ID.")
    fun `GIVEN id WHEN request pokemon THEN get pokemon as result and call only 1 request`() {
        // GIVEN
        val input = "123"
        val expected: LiveData<Pokemon> = mockk(relaxed = true)
        every { dao.getById(input) } returns expected

        // WHEN
        val result = viewModel.getPokemonById(id = input)

        // THEN
        verify(exactly = 1) { dao.getById(input) }
        confirmVerified(dao)
        Assert.assertEquals(expected.value, result.value)
    }

    @Test
    @Story("Получение эволюций по списку ID")
    @Description("Проверка того, что при запросе эволюций по списку ID метод DAO вызывается ровно один раз с нужным списком.")
    fun `GIVEN a list of ids WHEN request pokemon evolutions THEN get a list of pokemons and call only 1 request`() {
        // GIVEN
        val input = listOf("123", "321")
        val pikachu = Pokemon().apply { name = "Pikachu" }
        val squirtle = Pokemon().apply { name = "Squirtle" }
        val expected = MutableLiveData(listOf(pikachu, squirtle))
        every { dao.getEvolutionsByIds(input) } returns expected

        // WHEN
        val result = viewModel.getPokemonEvolutionsByIds(ids = input)

        // THEN
        verify(exactly = 1) { dao.getEvolutionsByIds(input) }
        confirmVerified(dao)
        Assert.assertEquals(expected, result)
    }

    @Test
    @Story("Получение покемона по некорректному ID")
    @Description("Проверка того, что при запросе покемона с некорректным или null ID метод DAO по-прежнему вызывается с переданным значением.")
    fun `GIVEN null id WHEN request pokemon THEN get expected null result`() {
        val expected: LiveData<Pokemon> = mockk(relaxed = true)
        every { dao.getById(null) } returns expected
        val result = viewModel.getPokemonById(id = null)
        verify(exactly = 1) { dao.getById(null) }
        confirmVerified(dao)
        Assert.assertEquals(expected.value, result.value)
    }

    @Test
    @Story("Получение эволюций для пустого списка ID")
    @Description("Проверка того, что при запросе эволюций для пустого списка идентификаторов метод DAO вызывается с пустым списком и возвращает ожидаемый результат.")
    fun `GIVEN empty list of ids WHEN request pokemon evolutions THEN get expected result`() {
        val input = emptyList<String>()
        val expected = MutableLiveData<List<Pokemon>>(emptyList())
        every { dao.getEvolutionsByIds(input) } returns expected
        val result = viewModel.getPokemonEvolutionsByIds(ids = input)
        verify(exactly = 1) { dao.getEvolutionsByIds(input) }
        confirmVerified(dao)
        Assert.assertEquals(expected, result)
    }

    companion object {
        @JvmStatic
        @AfterClass
        fun tearDown() {
            unmockkAll()
        }
    }
}

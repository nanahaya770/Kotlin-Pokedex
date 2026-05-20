package dev.marcosfarias.pokedex

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.MutableLiveData
import dev.marcosfarias.pokedex.database.dao.PokemonDAO
import dev.marcosfarias.pokedex.model.Pokemon
import dev.marcosfarias.pokedex.repository.PokemonService
import dev.marcosfarias.pokedex.ui.pokedex.PokedexViewModel
import io.mockk.*
import io.qameta.allure.Description
import io.qameta.allure.Epic
import io.qameta.allure.Feature
import io.qameta.allure.Story
import org.junit.*
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

@Epic("Юнит-тесты Pokedex")
@Feature("Главный экран Pokedex")
class PokedexViewModelTest {

    @get:Rule
    val instantExecutorRule = InstantTaskExecutorRule()

    private val dao: PokemonDAO = mockk(relaxed = true)
    private val service: PokemonService = mockk(relaxed = true)
    private lateinit var viewModel: PokedexViewModel

    @Before
    fun before() {
        viewModel = PokedexViewModel(dao, service)
    }

    @Test
    @Story("Инициализация PokedexViewModel")
    @Description("Проверка того, что при инициализации PokedexViewModel вызывается сетевой запрос к API покемонов ровно один раз.")
    fun `GIVEN service WHEN call service THEN check if is called once at viewmodel initialization`() {
        verify(exactly = 1) { service.get() }
    }

    @Test
    @Story("Получение списка покемонов")
    @Description("Проверка корректности получения списка покемонов из локальной базы данных (DAO) через LiveData.")
    fun `GIVEN mocked dao results WHEN get list of pokemons from view model THEN result as expected`() {
        // GIVEN
        val expected = listOf(
            Pokemon().apply { name = "Psyduck" },
            Pokemon().apply { name = "Onyx" }
        )
        every { dao.all() } returns MutableLiveData(expected)

        // WHEN
        val result = viewModel.getListPokemon()

        // THEN
        Assert.assertEquals(expected, result.value!!)
    }

    @Test
    @Suppress("UNCHECKED_CAST")
    @Story("Обработка сетевого ответа")
    @Description("Проверка того, что при успешном сетевом ответе с непустым телом список покемонов корректно сохраняется в локальную базу данных (DAO).")
    fun `GIVEN successful network response WHEN init network request THEN verify dao add is called`() {
        val mockCall = mockk<Call<List<Pokemon>>>(relaxed = true)
        val callbackSlot = slot<Callback<List<Pokemon>?>>()
        every { service.get() } returns mockCall
        PokedexViewModel(dao, service)
        verify(exactly = 1) { mockCall.enqueue(capture(callbackSlot)) }
        val pokemons = listOf(Pokemon().apply { id = "1"; name = "Bulbasaur" })
        callbackSlot.captured.onResponse(mockCall as Call<List<Pokemon>?>, Response.success(pokemons as List<Pokemon>?) as Response<List<Pokemon>?>)
        verify(timeout = 1000, exactly = 1) { dao.add(pokemons) }
    }

    @Test
    @Suppress("UNCHECKED_CAST")
    @Story("Обработка пустого сетевого ответа")
    @Description("Проверка того, что если сетевой ответ содержит пустое тело (null), то метод сохранения в базу данных (DAO) не вызывается.")
    fun `GIVEN empty network response WHEN init network request THEN verify dao add is never called`() {
        val mockCall = mockk<Call<List<Pokemon>>>(relaxed = true)
        val callbackSlot = slot<Callback<List<Pokemon>?>>()
        every { service.get() } returns mockCall
        PokedexViewModel(dao, service)
        verify(exactly = 1) { mockCall.enqueue(capture(callbackSlot)) }
        callbackSlot.captured.onResponse(mockCall as Call<List<Pokemon>?>, Response.success(null as List<Pokemon>?) as Response<List<Pokemon>?>)
        verify(exactly = 0) { dao.add(any()) }
    }

    companion object {
        @JvmStatic
        @AfterClass
        fun tearDown() {
            unmockkAll()
        }
    }
}

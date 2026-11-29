package hu.toliver.vinotes.data.repository

import hu.toliver.vinotes.data.dao.WineDao
import hu.toliver.vinotes.domain.model.Wine
import hu.toliver.vinotes.domain.model.enums.WineColour
import hu.toliver.vinotes.domain.model.enums.WineSweetness
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.just
import io.mockk.mockk
import io.mockk.Runs
import kotlinx.coroutines.test.runTest
import org.junit.Test

class WineRepositoryImplCatalogImportTest {

    private val dao = mockk<WineDao>()
    private val repository = WineRepositoryImpl(dao)

    @Test
    fun insertAll_fromCatalog_repairsMisclassifiedRoseColours() = runTest {
        coEvery { dao.insertAll(any()) } just Runs
        coEvery { dao.repairMisclassifiedRoseColours(any()) } returns 1

        val roseWine = sampleWine(id = "rose-1", colour = WineColour.ROSE)
        val redWine = sampleWine(id = "red-1", colour = WineColour.RED)

        repository.insertAll(listOf(roseWine, redWine), fromCatalog = true).getOrThrow()

        coVerify { dao.repairMisclassifiedRoseColours(listOf("rose-1")) }
    }

    @Test
    fun insertAll_notFromCatalog_skipsRoseColourRepair() = runTest {
        coEvery { dao.insertAll(any()) } just Runs

        repository.insertAll(listOf(sampleWine(id = "rose-1", colour = WineColour.ROSE)), fromCatalog = false)
            .getOrThrow()

        coVerify(exactly = 0) { dao.repairMisclassifiedRoseColours(any()) }
    }

    private fun sampleWine(id: String, colour: WineColour) = Wine(
        id = id,
        name = "Test",
        producer = "Producer",
        year = 2020,
        grape = "Grape",
        isCuvee = false,
        cuveeComponents = emptyList(),
        colour = colour,
        sugar = 0f,
        sweetness = WineSweetness.DRY,
        country = "HU",
        region = "Region",
        alcoholPercentage = 12.0,
        volume = 750,
        description = "",
        image = "",
    )
}
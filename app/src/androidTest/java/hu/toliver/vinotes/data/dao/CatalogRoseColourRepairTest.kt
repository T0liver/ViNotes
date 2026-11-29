package hu.toliver.vinotes.data.dao

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import hu.toliver.vinotes.data.WineDatabase
import hu.toliver.vinotes.data.local.entity.TasteEntity
import hu.toliver.vinotes.data.local.entity.WineEntity
import hu.toliver.vinotes.data.repository.WineRepositoryImpl
import hu.toliver.vinotes.domain.model.Wine
import hu.toliver.vinotes.domain.model.enums.WineColour
import hu.toliver.vinotes.domain.model.enums.WineSweetness
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CatalogRoseColourRepairTest {

    private lateinit var database: WineDatabase
    private lateinit var wineDao: WineDao
    private lateinit var tasteDao: TasteDao
    private lateinit var repository: WineRepositoryImpl

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, WineDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        wineDao = database.wineDao()
        tasteDao = database.tasteDao()
        repository = WineRepositoryImpl(wineDao)
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun catalogReimportRepairsRedFallbackToRoseAndPreservesOtherFields() = runBlocking {
        val wineId = "rose-kettesben"
        val legacyRed = sampleCatalogWine(id = wineId, colour = "RED", producer = "Legacy Producer", year = 2018)
        wineDao.insertAll(listOf(legacyRed))

        val userEdited = legacyRed.copy(producer = "User Producer", year = 2017)
        wineDao.update(userEdited)

        val catalogueRose = sampleRoseWineFromCatalog(id = wineId, producer = "Catalog Producer", year = 2022)
        repository.insertAll(listOf(catalogueRose), fromCatalog = true).getOrThrow()

        val stored = wineDao.getById(wineId)
        assertNotNull(stored)
        assertEquals("ROSE", stored!!.colour)
        assertEquals("User Producer", stored.producer)
        assertEquals(2017, stored.year)
    }

    @Test
    fun catalogReimportRepairsRoseColourWithoutAffectingTastings() = runBlocking {
        val wineId = "rose-with-tasting"
        wineDao.insertAll(listOf(sampleCatalogWine(id = wineId, colour = "RED")))

        tasteDao.insert(sampleTasting(wineId = wineId, id = "taste-1"))

        repository.insertAll(listOf(sampleRoseWineFromCatalog(id = wineId)), fromCatalog = true).getOrThrow()

        assertEquals("ROSE", wineDao.getById(wineId)!!.colour)
        val tastings = tasteDao.getByWineId(wineId).first()
        assertEquals(1, tastings.size)
        assertEquals("taste-1", tastings.first().id)
    }

    @Test
    fun catalogReimportDoesNotChangeNonRedStoredColours() = runBlocking {
        val wineId = "actually-red"
        wineDao.insertAll(listOf(sampleCatalogWine(id = wineId, colour = "RED")))

        val userSetWhite = sampleCatalogWine(id = wineId, colour = "WHITE")
        wineDao.update(userSetWhite)

        repository.insertAll(
            listOf(sampleRoseWineFromCatalog(id = wineId)),
            fromCatalog = true
        ).getOrThrow()

        assertEquals("WHITE", wineDao.getById(wineId)!!.colour)
    }

    @Test
    fun catalogReimportDoesNotRepairWhenCatalogueWineIsRed() = runBlocking {
        val wineId = "stays-red"
        wineDao.insertAll(listOf(sampleCatalogWine(id = wineId, colour = "RED")))

        val catalogueRed = sampleRoseWineFromCatalog(id = wineId).copy(colour = WineColour.RED)
        repository.insertAll(listOf(catalogueRed), fromCatalog = true).getOrThrow()

        assertEquals("RED", wineDao.getById(wineId)!!.colour)
    }

    private fun sampleRoseWineFromCatalog(
        id: String,
        producer: String = "Catalog Producer",
        year: Int = 2022,
    ) = Wine(
        id = id,
        name = "Rosé kettesben",
        producer = producer,
        year = year,
        grape = "Kékfrankos",
        isCuvee = false,
        cuveeComponents = emptyList(),
        colour = WineColour.ROSE,
        sugar = 0f,
        sweetness = WineSweetness.DRY,
        country = "HU",
        region = "Villány",
        alcoholPercentage = 12.5,
        volume = 750,
        description = "",
        image = "",
    )

    private fun sampleCatalogWine(
        id: String,
        colour: String,
        producer: String = "Test Producer",
        year: Int = 2020,
    ) = WineEntity(
        id = id,
        name = "Rosé kettesben",
        producer = producer,
        year = year,
        grape = "Kékfrankos",
        isCuvee = false,
        cuveeComponents = "",
        country = "HU",
        region = "Villány",
        colour = colour,
        sweetness = "DRY",
        sugar = 0f,
        alcoholPercentage = 12.5,
        volume = 750,
        description = "",
        imageUrl = "",
        isFromCatalog = true,
    )

    private fun sampleTasting(wineId: String, id: String) = TasteEntity(
        id = id,
        wineId = wineId,
        clarity = "CLEAR",
        colourIntensity = "MEDIUM",
        colour = "ROSE",
        otherVisual = "",
        noseIntensity = "MEDIUM",
        noseAroma = "",
        noseDevelopment = "DEVELOPED",
        otherNose = "",
        sweetness = "DRY",
        acidity = "MEDIUM",
        tannin = "LOW",
        body = "MEDIUM",
        alcohol = "MEDIUM",
        flavourIntensity = "MEDIUM",
        flavourCharacteristics = "",
        finish = "MEDIUM",
        otherPalate = "",
        rating = 4,
        overallImpression = "",
        bestWith = "",
        wouldDrinkAgain = true,
        date = 1_700_000_000_000L,
        place = "Home",
        latitude = null,
        longitude = null,
    )
}
package com.prokodev.trava.data

import com.prokodev.trava.data.remote.CreditsDto
import com.prokodev.trava.data.remote.DetailsDto
import com.prokodev.trava.data.remote.MediaDto
import com.prokodev.trava.data.remote.RecommendationsDto
import com.prokodev.trava.domain.MediaType
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CatalogMappingTest {
    @Test
    fun ratingDistinguishesNoVotesUnavailableAndRealZero() {
        val detail = DetailsDto(id = 9, voteAverage = 0.0)

        assertNull(detail.toDetails(MediaType.MOVIE).voteCount)
        assertNull(detail.toDetails(MediaType.MOVIE).item.rating)
        val unrated = detail.copy(voteCount = 0).toDetails(MediaType.MOVIE)
        assertEquals(0, unrated.voteCount)
        assertNull(unrated.item.rating)
        assertEquals(0.0, requireNotNull(detail.copy(voteCount = 2).toDetails(MediaType.MOVIE).item.rating), 0.0)
    }

    @Test
    fun localizedSeriesKeepsTypeAndFallsBackToOriginalTitle() {
        val series = MediaDto(id = 9, name = "", originalName = "The Bear", firstAirDate = "2022-06-23")
        val detail = DetailsDto(id = 8, name = "Series", recommendations = RecommendationsDto(listOf(series, series)))
        val recommendation = detail.toDetails(MediaType.TV).recommendations.single()

        assertEquals("TV:9", recommendation.key)
        assertEquals("The Bear", recommendation.title)
        assertEquals("2022", recommendation.year)
    }

    @Test
    fun failedAppendedSectionDoesNotDiscardOtherDetails() {
        val json = Json { ignoreUnknownKeys = true }
        val detail = json.decodeFromString<DetailsDto>(
            """{"id":4,"title":"Movie","credits":{"success":false,"status_code":34},"recommendations":{"results":[]}}"""
        )
        val partial = detail.toDetails(MediaType.MOVIE)

        assertEquals("Movie", partial.item.title)
        assertTrue(partial.hasIncompleteSections)
        assertFalse(detail.copy(credits = CreditsDto(emptyList())).toDetails(MediaType.MOVIE).hasIncompleteSections)
    }
}

package io.github.alxiw.punkapp.presentation.detail.model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

internal class ContributedByTest {

    @DisplayName("Parses name and alias from angle brackets")
    @ParameterizedTest(name = "\"{0}\" -> name=\"{1}\", alias=\"{2}\"")
    @CsvSource(
        "'Alexander Ivanovsky <alxiw>', 'Alexander Ivanovsky', 'alxiw'",
        "'Sam Mason <sammdec>', 'Sam Mason', 'sammdec'",
        "'Sam Mason<sammdec>', 'Sam Mason', 'sammdec'",
        "'  Sam Mason   <  sammdec  >  ', 'Sam Mason', 'sammdec'",
        "'<alxiw>', '', 'alxiw'",
    )
    fun parsesNameAndAlias(input: String, expectedName: String, expectedAlias: String) {
        assertEquals(
            ContributedByUiModel(name = expectedName, alias = expectedAlias),
            input.toContributedByUiModel()
        )
    }

    @DisplayName("Returns null alias when angle brackets are absent or empty")
    @ParameterizedTest(name = "\"{0}\" -> name=\"{1}\", alias=null")
    @CsvSource(
        "'Alexander Ivanovsky', 'Alexander Ivanovsky'",
        "'Alexander Ivanovsky <>', 'Alexander Ivanovsky'",
        "'Alexander Ivanovsky <   >', 'Alexander Ivanovsky'",
    )
    fun handlesMissingOrEmptyAlias(input: String, expectedName: String) {
        assertEquals(
            ContributedByUiModel(name = expectedName, alias = null),
            input.toContributedByUiModel()
        )
    }

    @Test
    @DisplayName("Handles blank string")
    fun handlesBlankString() {
        assertEquals(
            ContributedByUiModel(name = "", alias = null),
            "   ".toContributedByUiModel()
        )
    }
}

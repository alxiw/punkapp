package io.github.alxiw.punkapp.data.remote.model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

internal class TwistListTest {

    @Test
    @DisplayName("Returns empty list for null, empty, or blank strings")
    fun handlesNullAndBlank() {
        assertEquals(emptyList<String>(), null.toTwistList())
        assertEquals(emptyList<String>(), "".toTwistList())
        assertEquals(emptyList<String>(), "   ".toTwistList())
    }

    @Test
    @DisplayName("Keeps commas inside a sentence when followed by lowercase")
    fun keepsMidSentenceComma() {
        val input = "Try ageing on oak chips, infusing with rum raisins"
        assertEquals(listOf(input), input.toTwistList())
    }

    @Test
    @DisplayName("Splits on comma and whitespace before uppercase letter")
    fun splitsBeforeUppercaseLetter() {
        assertEquals(
            listOf("Lactose: 125g", "Sour cherries: 187.5g"),
            "Lactose: 125g, Sour cherries: 187.5g".toTwistList()
        )
    }

    @Test
    @DisplayName("Splits on comma and whitespace before Unicode uppercase letter")
    fun splitsBeforeUnicodeUppercaseLetter() {
        assertEquals(
            listOf("Охладить до 5°C", "Добавить вишню"),
            "Охладить до 5°C, Добавить вишню".toTwistList()
        )
    }

    @Test
    @DisplayName("Splits on comma and whitespace before numbers in any numeral system")
    fun splitsBeforeNumber() {
        assertEquals(
            listOf("Oak chips: 50g", "200g cacao nibs", "٢ cinnamon sticks"),
            "Oak chips: 50g, 200g cacao nibs, ٢ cinnamon sticks".toTwistList()
        )
    }

    @Test
    @DisplayName("Handles multiple whitespace characters and filters empty parts")
    fun handlesMultipleWhitespaceAndEmptyParts() {
        assertEquals(
            listOf("Dry hop for 5 days", "Add honey"),
            ",  Dry hop for 5 days,\t\n  Add honey".toTwistList()
        )
    }

    @Test
    @DisplayName("Does not split when there is no whitespace after comma")
    fun doesNotSplitWithoutWhitespace() {
        assertEquals(
            listOf("Lactose: 125g,Sour cherries: 187.5g"),
            "Lactose: 125g,Sour cherries: 187.5g".toTwistList()
        )
    }
}

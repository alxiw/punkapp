package io.github.alxiw.punkapp.data.remote.model

import io.github.alxiw.punkapp.data.remote.api.BeersSearchService
import io.github.alxiw.punkapp.domain.model.Beer
import io.github.alxiw.punkapp.domain.model.FermentationTemp
import io.github.alxiw.punkapp.domain.model.Hop
import io.github.alxiw.punkapp.domain.model.Ingredients
import io.github.alxiw.punkapp.domain.model.Malt
import io.github.alxiw.punkapp.domain.model.MashTemp
import io.github.alxiw.punkapp.domain.model.Method
import io.github.alxiw.punkapp.domain.model.Volume
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import io.github.alxiw.punkapp.domain.model.Amount
import io.github.alxiw.punkapp.domain.model.Duration
import io.github.alxiw.punkapp.domain.model.Temp

private val TWIST_REGEX = Regex(""",\s+(?=[\p{Lu}\p{N}])""")

/**
 * Splits the API twist string into separate tweaks on a comma followed by whitespace
 * and a new item start (uppercase letter in any alphabet or number in any numeral system).
 */
internal fun String?.toTwistList(): List<String> {
    if (this.isNullOrBlank()) return emptyList()
    return split(TWIST_REGEX)
        .map { it.trim() }
        .filter { it.isNotEmpty() }
}

@JsonClass(generateAdapter = true)
internal data class BeerResponse(
    val id: Int,
    val name: String,
    val tagline: String,
    @Json(name = "first_brewed") val firstBrewed: String,
    val description: String,
    val image: String,
    val abv: Double,
    val ibu: Double?,
    val ebc: Double?,
    val srm: Double?,
    @Json(name = "target_fg") val targetFg: Double?,
    @Json(name = "target_og") val targetOg: Double?,
    val ph: Double?,
    @Json(name = "attenuation_level") val attenuationLevel: Double?,
    val volume: VolumeResponse,
    @Json(name = "boil_volume") val boilVolume: VolumeResponse,
    val method: MethodResponse,
    val ingredients: IngredientsResponse,
    @Json(name = "food_pairing") val foodPairing: List<String>,
    @Json(name = "brewers_tips") val brewersTips: String,
    @Json(name = "contributed_by") val contributedBy: String,
)

// volume

@JsonClass(generateAdapter = true)
internal data class VolumeResponse(
    val value: Int,
    val unit: String // litres
)

// method

@JsonClass(generateAdapter = true)
internal data class MethodResponse(
    @Json(name = "mash_temp") val mashTemp: List<MashTempResponse>, // not empty
    val fermentation: FermentationResponse,
    val twist: String?
)

@JsonClass(generateAdapter = true)
internal data class MashTempResponse(
    val temp: TempResponse,
    val duration: Int?
)

@JsonClass(generateAdapter = true)
internal data class FermentationResponse(
    val temp: TempResponse
)

@JsonClass(generateAdapter = true)
internal data class TempResponse(
    val value: Double?,
    val unit: String // "celsius"
)

// ingredients

@JsonClass(generateAdapter = true)
internal data class IngredientsResponse(
    val malt: List<MaltResponse>, // might be empty (1 case)
    val hops: List<HopResponse>, // might be empty (1 case)
    val yeast: String? // might be null (1 case)
)

@JsonClass(generateAdapter = true)
internal data class MaltResponse(
    val name: String,
    val amount: AmountResponse
)

@JsonClass(generateAdapter = true)
internal data class HopResponse(
    val name: String,
    val amount: AmountResponse,
    val add: String, // "start"/"middle"/"end", or also "Dry Hop", "60", "FWH" etc.
    val attribute: String?
)

@JsonClass(generateAdapter = true)
internal data class AmountResponse(
    val value: Double,
    val unit: String // "kilograms" or "grams"
)

internal fun BeerResponse.toBeer() = Beer(
    id = id,
    name = name,
    tagline = tagline,
    firstBrewed = firstBrewed,
    description = description,
    imageUrl = "${BeersSearchService.ENDPOINT}images/$image",
    abv = abv,
    ibu = ibu,
    ebc = ebc,
    srm = srm,
    targetOg = targetOg,
    targetFg = targetFg,
    ph = ph,
    attenuationLevel = attenuationLevel,
    volume = volume.toDomain(),
    boilVolume = boilVolume.toDomain(),
    method = method.toDomain(),
    ingredients = ingredients.toDomain(),
    foodPairing = foodPairing,
    brewersTips = brewersTips,
    contributedBy = contributedBy
)

private fun VolumeResponse.toDomain() = Volume(
    value = value,
    unit = unit
)

private fun MethodResponse.toDomain() = Method(
    mash = mashTemp.map { it.toDomain() },
    fermentation = fermentation.toDomain(),
    twist = twist.toTwistList()
)

private fun TempResponse.toDomain() = Temp(
    value = value,
    unit = unit
)
private fun MashTempResponse.toDomain() = MashTemp(
    temp = temp.toDomain(),
    duration = Duration(
        value = duration,
        unit = "minutes"
    )
)

private fun FermentationResponse.toDomain() = FermentationTemp(
    temp = temp.toDomain()
)

// here

private fun AmountResponse.toDomain() = Amount(
    value = value,
    unit = unit
)

private fun IngredientsResponse.toDomain() = Ingredients(
    malt = malt.map { it.toDomain() },
    hops = hops.map { it.toDomain() },
    yeast = yeast
)

private fun MaltResponse.toDomain() = Malt(
    name = name,
    amount = amount.toDomain()
)

private fun HopResponse.toDomain() = Hop(
    name = name,
    amount = amount.toDomain(),
    add = add,
    attribute = attribute
)

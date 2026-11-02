package ca.unb.mobiledev.yourdrobe.data


import android.graphics.Bitmap
import android.util.Base64
import androidx.core.graphics.scale
import ca.unb.mobiledev.yourdrobe.BuildConfig
import ca.unb.mobiledev.yourdrobe.model.ClothingCategory
import ca.unb.mobiledev.yourdrobe.model.ClothingColour
import ca.unb.mobiledev.yourdrobe.model.ClothingPattern
import ca.unb.mobiledev.yourdrobe.model.ClothingType
import ca.unb.mobiledev.yourdrobe.model.RecognizedClothing
import ca.unb.mobiledev.yourdrobe.model.WarmthLevel
import com.anthropic.client.okhttp.AnthropicOkHttpClient
import com.anthropic.core.JsonValue
import com.anthropic.models.messages.Base64ImageSource
import com.anthropic.models.messages.ContentBlockParam
import com.anthropic.models.messages.ImageBlockParam
import com.anthropic.models.messages.JsonOutputFormat
import com.anthropic.models.messages.MessageCreateParams
import com.anthropic.models.messages.OutputConfig
import com.anthropic.models.messages.StopReason
import com.anthropic.models.messages.TextBlockParam
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.ByteArrayOutputStream


class ClothingRecognizer {

    //What we ask Claude to do with the photo

    private val prompt = """
    You are helping a user add a piece of clothing to their digital wardrobe.
    Look at the photo and describe the single main clothing item.

    Which item:
    - If there are several items, describe the one that is largest and most centred.
    - Ignore the background, hangers, people and anything that isn't clothing.

    name:
    - A short, plain description a person would use, 2 to 4 words.
    - Include the main colour and the kind of item, e.g. "Navy Striped T-Shirt", "Black Ankle Boots".
    - Do not invent a brand or exact product name unless it is clearly printed on the item.

    category and type:
    - Choose the closest match. Hoodies and sweaters are tops, not outerwear.
    - Outerwear is anything worn over other clothes, like jackets and coats.

    colours:
    - List 1 to 3 main colours, most visible first.
    - Ignore tiny details like small logos, buttons or stitching.
    - Choose the closest listed colour, e.g. khaki counts as BEIGE, charcoal as GREY.

    pattern:
    - SOLID: one plain colour. A small logo or small text still counts as SOLID.
    - STRIPED: lines in one direction.
    - PLAID: crossing lines or checks, including flannel.
    - FLORAL: flowers or leaves.
    - POLKA_DOT: evenly spaced dots.
    - GRAPHIC: a large print, picture, text or logo.
    - OTHER: anything else, like camo, tie-dye, animal print or colour-blocking.

    warmth (how warm the item is to wear):
    - VERY_LIGHT: tank tops, shorts, sandals.
    - LIGHT: t-shirts, blouses, skirts, light dresses, sneakers.
    - MEDIUM: long sleeves, jeans, trousers, light jackets.
    - WARM: sweaters, hoodies, boots, rain jackets.
    - VERY_WARM: winter coats, gloves, heavy scarves.
    - For accessories like bags and hats, use how warm they would be to wear (a bag is VERY_LIGHT).
      """.trimIndent()


    //Connecting Claude using API key from local.properties
    private val client =
        AnthropicOkHttpClient.builder().apiKey(BuildConfig.ANTHROPIC_API_KEY).build()

    // Main function, pass in a photo and get back clothing details
    //"suspend" so it doesn't freeze the app while waiting for conncection to internet
    suspend fun recognize(photo: Bitmap): RecognizedClothing = withContext(Dispatchers.IO) {

        //The photo to be recognized as message block
        val image = ContentBlockParam.ofImage(
            ImageBlockParam.builder().source(
                Base64ImageSource.builder().data(photoToText(photo))
                    .mediaType(Base64ImageSource.MediaType.IMAGE_JPEG).build()
            ).build()
        )

        //Instructions to Claude as message block
        val instructions = ContentBlockParam.ofText(TextBlockParam.builder().text(prompt).build())

        //Building request to Claude and making sure output fits Recognized Clothing.
        val request = MessageCreateParams.builder()
            .model("claude-opus-5-5")
            .maxTokens(4096L)
            .outputConfig(
                OutputConfig.builder().format(JsonOutputFormat.builder().schema(answerFormat()).build()).build())
            .addUserMessageOfContentBlockParams(listOf(image, instructions)).build()

        //Send to Claude and wait for response
        val response = client.messages().create(request)

        //Stop if Claude refuses to answer
        if (response.stopReason().orElse(null) == StopReason.REFUSAL) {
            throw Exception("Claude could not identify this photo")
        }

        //Get Claude's answer (JSO) and turn it to Recognized Clothing object
        val answer = response.content().firstNotNullOf { it.text().orElse(null) }.text()


        jsonToClothing(answer)


    }

    //telling claude what the respose/answer should look like
    private fun answerFormat(): JsonOutputFormat.Schema {

        val fields = mapOf(
            "name" to mapOf("type" to "string"),
            "category" to mapOf("type" to "string", "enum" to ClothingCategory.entries.map { it.name }),
            "type" to mapOf("type" to "string", "enum" to ClothingType.entries.map { it.name }),
            "colours" to mapOf("type" to "array", "items" to mapOf("type" to "string", "enum" to ClothingColour.entries.map { it.name })),
            "pattern" to mapOf("type" to "string", "enum" to ClothingPattern.entries.map { it.name }),
            "warmth" to mapOf("type" to "string", "enum" to WarmthLevel.entries.map { it.name })
        )

        // Build the answer with one object with exactly the fields above
        return JsonOutputFormat.Schema.builder()
            .putAdditionalProperty("type", JsonValue.from("object"))
            .putAdditionalProperty("properties", JsonValue.from(fields))
            .putAdditionalProperty("required", JsonValue.from(fields.keys.toList()))
            .putAdditionalProperty("additionalProperties", JsonValue.from(false))
            .build()

    }

    // Turns Claude's JSON answer into a RecognizedClothing object
    private fun jsonToClothing(answer: String): RecognizedClothing {
        val json = JSONObject(answer)
        val colourArray = json.getJSONArray("colours")

        return RecognizedClothing(
            name = json.getString("name"),
            category = ClothingCategory.valueOf(json.getString("category")),
            type = ClothingType.valueOf(json.getString("type")),
            colours = List(colourArray.length()) { i -> colourArray.getString(i) },
            pattern = ClothingPattern.valueOf(json.getString("pattern")),
            warmth = WarmthLevel.valueOf(json.getString("warmth"))
        )
    }

    //Makes photo smaller and turns it to text for it to be able to be sent to claude.
    private fun photoToText(photo: Bitmap): String {

        //Shrink photo
        val height = photo.height * 1024 / photo.width
        val small = photo.scale(1024, height)

        //Save photo as JPEG in memory
        val stream = ByteArrayOutputStream()
        small.compress(Bitmap.CompressFormat.JPEG, 85, stream)

        // Turn JPEG to text and return
        return Base64.encodeToString(stream.toByteArray(), Base64.NO_WRAP)
    }


}
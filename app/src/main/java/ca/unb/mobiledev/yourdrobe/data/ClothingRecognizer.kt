package ca.unb.mobiledev.yourdrobe.data


import android.graphics.Bitmap
import android.util.Base64
import androidx.core.graphics.scale
import ca.unb.mobiledev.yourdrobe.BuildConfig
import ca.unb.mobiledev.yourdrobe.model.RecognizedClothing
import com.anthropic.client.okhttp.AnthropicOkHttpClient
import com.anthropic.models.messages.Base64ImageSource
import com.anthropic.models.messages.ContentBlockParam
import com.anthropic.models.messages.ImageBlockParam
import com.anthropic.models.messages.MessageCreateParams
import com.anthropic.models.messages.StopReason
import com.anthropic.models.messages.TextBlockParam
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream


class ClothingRecognizer {

    //What we ask Claude to do with the photo

    private val prompt = """
    Identify the main clothing item in this photo.

    Return all fields required by the RecognizedClothing model.

    1. name: A short descriptive name, such as "White Graphic T-Shirt".

    2. category: Choose exactly one:
       TOP, BOTTOM, DRESS, OUTERWEAR, SHOES, ACCESSORY.

    3. type: Choose the closest matching value:
       T_SHIRT, LONG_SLEEVE, SWEATER, HOODIE, BLOUSE,
       JEANS, SHORTS, LEGGINGS, SKIRT, TROUSERS,
       CASUAL_DRESS, FORMAL_DRESS, LIGHT_JACKET,
       WINTER_COAT, RAIN_JACKET, SNEAKERS, BOOTS,
       SANDALS, DRESS_SHOES, HAT, SCARF, GLOVES, BAG.

    4. colors: Return a list using only these values:
       BLACK, WHITE, GREY, NAVY, BLUE, RED, PINK,
       PURPLE, GREEN, YELLOW, ORANGE, BROWN, BEIGE.

    5. pattern: Choose exactly one:
       SOLID, STRIPED, FLORAL, PLAID, POLKA_DOT,
       GRAPHIC, OTHER.

    6. warmth: Choose exactly one:
       VERY_LIGHT, LIGHT, MEDIUM, WARM, VERY_WARM.

    Warmth guidelines:
    VERY_LIGHT = tank tops or shorts.
    LIGHT = t-shirts or other light garments.
    MEDIUM = jeans or long-sleeved clothing.
    WARM = sweaters or hoodies.
    VERY_WARM = winter coats.

    Identify the main visible garment, not the background.
    Choose the closest matching enum values.
    Do not invent a brand or claim an exact product identity
    when it cannot be determined from the image.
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
        val request = MessageCreateParams.builder().model("claude-opus-5-5").maxTokens(4096L)
            .outputConfig(RecognizedClothing::class.java)
            .addUserMessageOfContentBlockParams(listOf(image, instructions)).build()

        //Send to Claude and wait for response
        val response = client.messages().create(request)

        //Stop if Claude refuses to answer
        if (response.stopReason().orElse(null) == StopReason.REFUSAL) {
            throw Exception("Claude could not identify this photo")
        }

        //Get Claude's answer
        val recognizedClothing = response.content()
            .firstNotNullOf { it.text().orElse(null) }
            .text()

        recognizedClothing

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
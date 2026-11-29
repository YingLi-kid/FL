package com.example.myapplication.service

import android.content.Context
import android.util.Base64
import com.example.myapplication.R
import com.example.myapplication.appText
import com.example.myapplication.data.VoiceEngine
import com.example.myapplication.data.VoiceOption
import com.example.myapplication.data.VoiceProfile
import com.example.myapplication.data.serviceProviders
import com.example.myapplication.data.supportedLanguages
import java.io.File
import java.io.IOException
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import okio.ByteString.Companion.decodeHex
import org.json.JSONObject

private val cloudHttp = OkHttpClient.Builder()
    .callTimeout(120, TimeUnit.SECONDS)
    .followRedirects(false)
    .retryOnConnectionFailure(false)
    .build()
private val jsonMediaType = "application/json".toMediaType()

internal abstract class KeyCloudBackend(
    override val id: String,
    private val endpoint: String,
    internal val minimumSeconds: Int = 5,
    internal val maximumMb: Int = 10
) : CloudSpeechBackend {
    override val provider get() = serviceProviders.first { it.id == id }
    override val name get() = provider.name
    override val engine = VoiceEngine.CLOUD
    override val sampleLanguages = supportedLanguages.filter { it.code in setOf("zh", "en", "ja") }
    override val outputLanguages = sampleLanguages
    override val parameters = emptySet<SpeechParameter>()
    override val format = SpeechFormat.MP3
    override fun credentialsReady(credentials: Map<String, String>) = !credentials["apiKey"].isNullOrBlank()
    override fun isVoiceUsable(context: Context, profile: VoiceProfile) =
        acceptsVoice(profile) && !profile.speakerId.isNullOrBlank()
    override suspend fun refreshStatus(credentials: Map<String, String>, speakerId: String) = "OK"

    private fun key(credentials: Map<String, String>): String =
        requireNotNull(credentials["apiKey"]?.trim()?.takeIf(String::isNotEmpty)) { appText(R.string.api_key_required) }

    final override suspend fun createVoice(
        context: Context, profile: VoiceProfile, sample: File, mimeType: String,
        credentials: Map<String, String>, referenceText: String?, persist: suspend (VoiceProfile) -> Unit
    ) = withContext(Dispatchers.IO) {
        val duration = AudioSamples.durationMs(sample)
        require(duration >= minimumSeconds * 1000L && sample.length() <= maximumMb * 1_000_000L) {
            appText(R.string.cloud_sample_limits, minimumSeconds, maximumMb)
        }
        val remoteId = enroll(key(credentials), profile, sample, mimeType)
        require(remoteId.isNotBlank() && remoteId != "null") { appText(R.string.provider_missing_voice_id) }
        persist(profile.copy(speakerId = remoteId, status = "OK", sampleSeconds = (duration / 1000).toInt()))
    }

    final override suspend fun synthesize(
        context: Context, voice: VoiceOption, text: String, language: String,
        parameters: SpeechParameters, credentials: Map<String, String>, progress: suspend (Int, Int) -> Unit
    ): File = withContext(Dispatchers.IO) {
        val result = render(key(credentials), voice.speaker, text, parameters, progress)
        check(result.isNotEmpty()) { appText(R.string.provider_empty_audio) }
        val file = File.createTempFile("result_", ".${format.extension}", context.cacheDir)
        try {
            file.writeBytes(result)
            file
        } catch (failure: Exception) {
            file.delete()
            throw failure
        }
    }

    protected abstract fun enroll(key: String, profile: VoiceProfile, sample: File, mime: String): String
    protected abstract suspend fun render(
        key: String, voice: String, text: String, options: SpeechParameters, progress: suspend (Int, Int) -> Unit
    ): ByteArray

    protected fun post(key: String, path: String, body: RequestBody, xiKey: Boolean = false): ByteArray {
        val request = Request.Builder().url(endpoint + path).post(body)
        if (xiKey) request.header("xi-api-key", key) else request.header("Authorization", "Bearer $key")
        return cloudHttp.newCall(request.build()).execute().use { response ->
            val source = response.body?.source() ?: throw IOException("HTTP ${response.code}")
            if (source.request(24L * 1024 * 1024 + 1)) throw IOException(appText(R.string.cloud_response_large))
            val bytes = source.readByteArray()
            if (!response.isSuccessful) {
                val detail = runCatching { JSONObject(bytes.toString(Charsets.UTF_8)) }.getOrNull()
                val message = detail?.optJSONObject("detail")?.optString("message")
                    ?: detail?.optString("message").orEmpty()
                throw IOException("HTTP ${response.code} ${message.replace(key, "…").take(240)}".trim())
            }
            bytes
        }
    }

    protected fun json(body: JSONObject) = body.toString().toRequestBody(jsonMediaType)

    protected fun multipart(sample: File, mime: String, field: String) =
        MultipartBody.Builder().setType(MultipartBody.FORM)
            .addFormDataPart(field, "sample.${sample.extension}", sample.asRequestBody(mime.toMediaType()))
}

internal class MiniMaxBackend(private val tokenHub: Boolean) : KeyCloudBackend(
    if (tokenHub) "tokenhub" else "minimax",
    if (tokenHub) "https://tokenhub.tencentmaas.com/v1/wand/minimax-tts" else "https://api.minimax.cn/v1",
    minimumSeconds = 10
) {
    private val model = if (tokenHub) "minimax-speech-2.8-hd" else "speech-2.8-hd"
    override val parameters = SpeechParameter.entries.toSet()
    override val presets get() = listOf(VoiceOption(
        "male-qn-qingse", appText(R.string.minimax_default_voice), name, false, "male-qn-qingse"
    ))

    override fun enroll(key: String, profile: VoiceProfile, sample: File, mime: String): String {
        val voice = "fl" + profile.id.replace("-", "")
        val body = JSONObject().put("voice_id", voice)
        if (tokenHub) {
            body.put("model", "minimax-voice-clone").put("audio_data", sample.base64())
        } else {
            val upload = multipart(sample, mime, "file").addFormDataPart("purpose", "voice_clone").build()
            val file = post(key, "/files/upload", upload).miniMaxResponse(key).getJSONObject("file")
            body.put("file_id", file.getLong("file_id"))
        }
        val result = post(key, if (tokenHub) "/sync_clone" else "/voice_clone", json(body)).miniMaxResponse(key)
        check(!result.optBoolean("input_sensitive")) { appText(R.string.cloud_sample_rejected) }
        return if (tokenHub) result.getString("voice_id") else voice
    }

    override suspend fun render(
        key: String, voice: String, text: String, options: SpeechParameters, progress: suspend (Int, Int) -> Unit
    ): ByteArray {
        val settings = JSONObject().put("voice_id", voice).put("speed", options.rate.coerceIn(0.5f, 2f))
            .put("vol", options.volume.coerceIn(0.01f, 1f)).put("pitch", options.pitch.toInt().coerceIn(-12, 12))
        val body = JSONObject().put("model", model).put("text", text).put("stream", false)
            .put("output_format", "hex").put("voice_setting", settings)
            .put("audio_setting", JSONObject().put("format", "mp3"))
        val result = post(key, if (tokenHub) "/sync_tts" else "/t2a_v2", json(body)).miniMaxResponse(key)
        return result.getJSONObject("data").getString("audio").decodeHex().toByteArray()
    }

    private fun ByteArray.miniMaxResponse(key: String): JSONObject = jsonResponse().apply {
        val status = getJSONObject("base_resp")
        check(status.getInt("status_code") == 0) { status.optString("status_msg").replace(key, "…").take(240) }
    }
}

internal object FishAudioBackend : KeyCloudBackend("fish", "https://api.fish.audio") {
    override fun enroll(key: String, profile: VoiceProfile, sample: File, mime: String): String {
        val body = multipart(sample, mime, "voices").addFormDataPart("title", profile.name)
            .addFormDataPart("type", "tts").addFormDataPart("train_mode", "fast")
            .addFormDataPart("visibility", "private").build()
        return post(key, "/model", body).jsonResponse().getString("_id")
    }

    override suspend fun render(
        key: String, voice: String, text: String, options: SpeechParameters, progress: suspend (Int, Int) -> Unit
    ) = post(key, "/v1/tts", json(JSONObject().put("text", text).put("reference_id", voice).put("format", "mp3")))
        .requireAudio()
}

internal object ElevenLabsBackend : KeyCloudBackend("elevenlabs", "https://api.elevenlabs.io") {
    override val presets get() = listOf(VoiceOption("JBFqnCBsd6RMkjVDRZzb", "George", name, false, "JBFqnCBsd6RMkjVDRZzb"))

    override fun enroll(key: String, profile: VoiceProfile, sample: File, mime: String): String {
        val body = multipart(sample, mime, "files").addFormDataPart("name", profile.name).build()
        val result = post(key, "/v1/voices/add", body, xiKey = true).jsonResponse()
        check(!result.optBoolean("requires_verification")) { appText(R.string.cloud_verify_voice) }
        return result.getString("voice_id")
    }

    override suspend fun render(
        key: String, voice: String, text: String, options: SpeechParameters, progress: suspend (Int, Int) -> Unit
    ): ByteArray {
        val url = "https://api.elevenlabs.io/v1/text-to-speech".toHttpUrl().newBuilder()
            .addPathSegment(voice).addQueryParameter("output_format", "mp3_44100_128").build()
        val body = JSONObject().put("text", text).put("model_id", "eleven_multilingual_v2")
        return post(key, url.encodedPath + "?" + url.encodedQuery, json(body), xiKey = true).requireAudio()
    }
}

internal object BaiduSpeechBackend : KeyCloudBackend(
    "baidu", "https://aip.baidubce.com/rest/2.0/speech/publiccloudspeech/v1/voice/clone", maximumMb = 5
) {
    override val format = SpeechFormat.WAV

    override fun enroll(key: String, profile: VoiceProfile, sample: File, mime: String): String {
        val body = JSONObject().put("voice_name", "fl-" + profile.id)
            .put("lang", if (profile.language == "ja") "ja" else "zh").put("audio_file", sample.base64())
        val result = post(key, "/create", json(body)).jsonResponse()
        check(result.getInt("status") == 0) { result.optString("message").replace(key, "…").take(240) }
        return result.optJSONObject("data")?.getString("voice_id") ?: result.getString("voice_id")
    }

    override suspend fun render(
        key: String, voice: String, text: String, options: SpeechParameters, progress: suspend (Int, Int) -> Unit
    ): ByteArray {
        val parts = splitQwenText(text, if (text.length == speechCharacterCount(text)) 500 else 250)
        val pcm = java.io.ByteArrayOutputStream()
        for ((index, part) in parts.withIndex()) {
            currentCoroutineContext().ensureActive()
            progress(index + 1, parts.size)
            val body = JSONObject().put("voice_id", voice.toLong()).put("text", part)
                .put("media_type", "wav").put("sample_rate", 24000)
            pcm.write(post(key, "/tts", json(body)).requireAudio().wavPcm24k())
        }
        return pcmWavHeader(pcm.size(), 24000) + pcm.toByteArray()
    }
}

private fun File.base64() = Base64.encodeToString(readBytes(), Base64.NO_WRAP)
private fun ByteArray.jsonResponse() = JSONObject(toString(Charsets.UTF_8))

private fun ByteArray.requireAudio(): ByteArray {
    check(isNotEmpty()) { appText(R.string.provider_empty_audio) }
    if (first() == '{'.code.toByte()) {
        // Some speech APIs return HTTP 200 and put a business error in the JSON body.
        val code = jsonResponse().optInt("status", -1)
        throw IOException(appText(R.string.cloud_audio_error, code))
    }
    return this
}

private fun ByteArray.wavPcm24k(): ByteArray {
    val buffer = ByteBuffer.wrap(this).order(ByteOrder.LITTLE_ENDIAN)
    fun tag() = ByteArray(4).also { buffer.get(it) }.toString(Charsets.US_ASCII)
    val message = appText(R.string.cloud_wav_invalid)
    require(size >= 12 && tag() == "RIFF") { message }
    buffer.int
    require(tag() == "WAVE") { message }
    var pcmFormat = false
    while (buffer.remaining() >= 8) {
        val type = tag()
        val length = buffer.int
        require(length in 0..buffer.remaining()) { message }
        val start = buffer.position()
        if (type == "fmt " && length >= 16) {
            pcmFormat = buffer.getShort(start).toInt() == 1 && buffer.getShort(start + 2).toInt() == 1 &&
                buffer.getInt(start + 4) == 24000 && buffer.getShort(start + 14).toInt() == 16
        }
        if (type == "data") {
            require(pcmFormat && length > 0 && length % 2 == 0) { message }
            return copyOfRange(start, start + length)
        }
        require(length + (length and 1) <= buffer.remaining()) { message }
        buffer.position(start + length + (length and 1))
    }
    throw IOException(message)
}

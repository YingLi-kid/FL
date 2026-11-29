package com.example.myapplication.data

import com.example.myapplication.R

val serviceProviders: List<ServiceProvider> = listOf(
    ServiceProvider(
        id = "aliyun",
        nameRes = R.string.provider_aliyun,
        regionRes = R.string.provider_region_china,
        capabilities = setOf(ProviderCapability.VOICE_CLONE, ProviderCapability.TTS),
        credentialFields = listOf(
            CredentialField("apiKey", "API Key", R.string.provider_key_hint)
        ),
        descriptionRes = R.string.provider_description,
        docsUrl = "https://bailian.console.aliyun.com"
    ),
    singleKeyProvider("minimax", R.string.provider_minimax, R.string.provider_region_china, "https://platform.minimax.cn/docs/api-reference/voice-cloning-clone"),
    singleKeyProvider("fish", R.string.provider_fish, R.string.provider_region_global, "https://fish.audio/developers/"),
    singleKeyProvider("elevenlabs", R.string.provider_elevenlabs, R.string.provider_region_global, "https://elevenlabs.io/docs/eleven-api/guides/how-to/voices/instant-voice-cloning"),
    singleKeyProvider("baidu", R.string.provider_baidu, R.string.provider_region_china, "https://cloud.baidu.com/doc/qianfan-api/s/tmwbl4cu0"),
    singleKeyProvider("tokenhub", R.string.provider_tokenhub, R.string.provider_region_china, "https://cloud.tencent.com/document/product/1823/135798")
)

private fun singleKeyProvider(id: String, name: Int, region: Int, docs: String) = ServiceProvider(
    id, name, region, setOf(ProviderCapability.VOICE_CLONE, ProviderCapability.TTS),
    listOf(CredentialField("apiKey", "API Key", R.string.provider_single_key_hint)),
    R.string.provider_single_key_description, docs
)

// Keep hidden providers registered for stored credentials and generation history.
private val hiddenProviderIds = setOf("minimax", "fish", "elevenlabs", "baidu", "tokenhub")
internal val visibleServiceProviders = serviceProviders.filterNot { it.id in hiddenProviderIds }

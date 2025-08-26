package com.zain.api.model

import kotlinx.serialization.Serializable

@Serializable
data class AppListResponse(
    val packageName: String? = null,
    val apps: List<AppModel>? = null
)

@Serializable
data class AppModel(
    val appName: String? = null,
    val packageID: String? = null,
    val iconUrl: String? = null,
    val adSettings: AdSettings? = null,
    val promo: List<Promo>? = null,
    val dynamicFields: List<DynamicField>? = null // ✅ Fix: Was Map<String, DynamicField>
)

@Serializable
data class AdSettings(
    val adInterval: String? = null,
    val bannerAdId: String? = null,
    val nativeAdId: String? = null,
    val interstitialAdId: String? = null
)

@Serializable
data class Promo(
    val promoName: String? = null,
    val promoDescription: String? = null,
    val promoIconUrl: String? = null,
    val promoPlacement: String? = null
)

@Serializable
data class DynamicField(
    val fieldName: String? = null,
    val fieldType: FieldType? = null,
    val value: String? = null
)

@Serializable
enum class FieldType {
    STRING, INT, BOOLEAN, DOUBLE
}

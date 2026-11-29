package com.odisha.bloodrisk.data

import com.google.gson.annotations.SerializedName

data class PredictRequest(
    val district: String,
    val age: Double,
    @SerializedName("sex_male") val sexMale: Int,
    @SerializedName("tribal_group") val tribalGroup: Boolean,
    @SerializedName("consanguineous_parents") val consanguineousParents: Boolean,
    @SerializedName("family_history") val familyHistory: Boolean,
    @SerializedName("history_anaemia") val historyAnaemia: Boolean,
    @SerializedName("transfusion_history") val transfusionHistory: Boolean,
    @SerializedName("bone_pain_crises") val bonePainCrises: Boolean,
    @SerializedName("drug_or_fava_hemolysis") val drugOrFavaHemolysis: Boolean,
    @SerializedName("jaundice_episodes") val jaundiceEpisodes: Int,
    @SerializedName("past_malaria_episodes") val pastMalariaEpisodes: Int,
    @SerializedName("hb_gdl") val hbGdl: Double?,
    @SerializedName("mcv_fl") val mcvFl: Double?,
    @SerializedName("reference_id") val referenceId: String?,
)

data class ConditionResult(
    val key: String,
    val name: String,
    val probability: Double,
    val level: String,            // Low | Moderate | High
    val screen: Boolean,
    val reasons: List<String>,
    @SerializedName("next_steps") val nextSteps: List<String>,
    @SerializedName("urgent_signs") val urgentSigns: List<String>,
)

data class PredictResponse(
    val date: String,
    @SerializedName("demo_mode") val demoMode: Boolean,
    @SerializedName("screening_recommended") val screeningRecommended: Boolean,
    @SerializedName("is_child") val isChild: Boolean,
    val district: String,
    val age: Double,
    @SerializedName("reference_id") val referenceId: String?,
    val conditions: List<ConditionResult>,
    val disclaimer: String,
)

val DISTRICTS = listOf(
    "Angul", "Balangir", "Balasore", "Bargarh", "Bhadrak", "Boudh", "Cuttack", "Deogarh", "Dhenkanal",
    "Gajapati", "Ganjam", "Jagatsinghpur", "Jajpur", "Jharsuguda", "Kalahandi", "Kandhamal", "Kendrapara",
    "Keonjhar", "Khordha", "Koraput", "Malkangiri", "Mayurbhanj", "Nabarangpur", "Nayagarh", "Nuapada",
    "Puri", "Rayagada", "Sambalpur", "Subarnapur", "Sundargarh",
)
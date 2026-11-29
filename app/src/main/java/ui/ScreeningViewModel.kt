package com.odisha.bloodrisk.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.odisha.bloodrisk.data.HistoryStore
import com.odisha.bloodrisk.data.PredictRequest
import com.odisha.bloodrisk.data.PredictResponse
import com.odisha.bloodrisk.data.Profile
import com.odisha.bloodrisk.data.RiskRepository
import com.odisha.bloodrisk.data.SavedReport
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

enum class Screen { WELCOME, ACCOUNT, HEALTH, RESULT, HISTORY, ABOUT }

data class FormState(
    // account (name and mobile stay on the phone, they are never sent to the server)
    val name: String = "",
    val mobile: String = "",
    val district: String = "",
    val age: String = "",
    val sexMale: Boolean = true,
    val consent: Boolean = false,
    // health
    val tribalGroup: Boolean = false,
    val consanguineous: Boolean = false,
    val familyHistory: Boolean = false,
    val anaemia: Boolean = false,
    val transfusion: Boolean = false,
    val bonePain: Boolean = false,
    val hemolysis: Boolean = false,
    val jaundice: String = "0",
    val malaria: String = "0",
    val hb: String = "",
    val mcv: String = "",
    val referenceId: String = "",
    val errors: Map<String, String> = emptyMap(),
)

class ScreeningViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = RiskRepository()
    private val store = HistoryStore(app)
    private val stack = mutableListOf<Screen>()

    var screen by mutableStateOf(Screen.WELCOME)
        private set
    var form by mutableStateOf(FormState())
        private set
    var loading by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var report by mutableStateOf<PredictResponse?>(null)
        private set
    var reportSaved by mutableStateOf(false)
        private set
    var history by mutableStateOf<List<SavedReport>>(emptyList())
        private set
    var profileExists by mutableStateOf(false)
        private set
    var toast by mutableStateOf<String?>(null)
        private set

    init {
        history = store.loadReports()
        profileExists = store.loadProfile() != null
    }

    fun toastShown() { toast = null }

    // ---------- navigation ----------
    private fun navigate(to: Screen) { stack.add(screen); screen = to }

    private fun tab(to: Screen) { stack.clear(); screen = to }

    fun back(): Boolean {
        if (stack.isNotEmpty()) {
            screen = stack.removeAt(stack.lastIndex)
            return true
        }
        if (screen == Screen.HISTORY || screen == Screen.ABOUT) {
            screen = if (profileExists) Screen.HEALTH else Screen.WELCOME
            return true
        }
        return false
    }

    fun goHome() = tab(if (profileExists) Screen.HEALTH else Screen.WELCOME)
    fun openHistory() = tab(Screen.HISTORY)
    fun openAbout() = tab(Screen.ABOUT)

    fun getStarted() { if (profileExists) login() else navigate(Screen.ACCOUNT) }

    // ---------- form ----------
    fun updateForm(f: FormState) { form = f.copy(errors = emptyMap()) }

    private fun validateAccount(f: FormState): Map<String, String> {
        val e = mutableMapOf<String, String>()
        if (f.name.trim().length < 2) e["name"] = "Enter your full name"
        if (f.mobile.length != 10) e["mobile"] = "Enter a 10-digit mobile number"
        if (f.district.isBlank()) e["district"] = "Choose a district"
        val age = f.age.toDoubleOrNull()
        if (age == null || age < 0.0 || age > 110.0) e["age"] = "Enter an age between 0 and 110"
        if (!f.consent) e["consent"] = "Please accept to continue"
        return e
    }

    private fun validateHealth(f: FormState): Map<String, String> {
        val e = mutableMapOf<String, String>()
        val j = f.jaundice.toIntOrNull()
        if (j == null || j < 0 || j > 20) e["jaundice"] = "0 to 20"
        val m = f.malaria.toIntOrNull()
        if (m == null || m < 0 || m > 20) e["malaria"] = "0 to 20"
        if (f.hb.isNotBlank()) {
            val v = f.hb.toDoubleOrNull()
            if (v == null || v < 2.0 || v > 22.0) e["hb"] = "2 to 22, or leave blank"
        }
        if (f.mcv.isNotBlank()) {
            val v = f.mcv.toDoubleOrNull()
            if (v == null || v < 40.0 || v > 130.0) e["mcv"] = "40 to 130, or leave blank"
        }
        return e
    }

    fun continueFromAccount() {
        val f = form
        val e = validateAccount(f)
        if (e.isNotEmpty()) { form = f.copy(errors = e); return }
        store.saveProfile(Profile(f.name.trim(), f.mobile, f.district, f.age, f.sexMale))
        profileExists = true
        navigate(Screen.HEALTH)
    }

    fun login() {
        val p = store.loadProfile()
        if (p == null) {
            toast = "No saved profile on this phone yet. Please create one."
            return
        }
        form = form.copy(
            name = p.name, mobile = p.mobile, district = p.district, age = p.age,
            sexMale = p.sexMale, consent = true, errors = emptyMap(),
        )
        navigate(Screen.HEALTH)
    }

    // ---------- prediction ----------
    fun submit() {
        val f = form
        val e = validateHealth(f)
        if (e.isNotEmpty()) { form = f.copy(errors = e); return }
        loading = true
        error = null
        viewModelScope.launch {
            val req = PredictRequest(
                district = f.district,
                age = f.age.toDouble(),
                sexMale = if (f.sexMale) 1 else 0,
                tribalGroup = f.tribalGroup,
                consanguineousParents = f.consanguineous,
                familyHistory = f.familyHistory,
                historyAnaemia = f.anaemia,
                transfusionHistory = f.transfusion,
                bonePainCrises = f.bonePain,
                drugOrFavaHemolysis = f.hemolysis,
                jaundiceEpisodes = f.jaundice.toInt(),
                pastMalariaEpisodes = f.malaria.toInt(),
                hbGdl = f.hb.toDoubleOrNull(),
                mcvFl = f.mcv.toDoubleOrNull(),
                referenceId = f.referenceId.ifBlank { null },
            )
            repo.predict(req)
                .onSuccess {
                    loading = false
                    report = it
                    reportSaved = false
                    navigate(Screen.RESULT)
                }
                .onFailure { err ->
                    loading = false
                    error = when (err) {
                        is IOException -> "Cannot reach the server. Check that the backend is running and your connection."
                        is HttpException ->
                            if (err.code() == 422) "Some details were not accepted. Please check the form."
                            else "Server error (${err.code()}). Try again later."
                        else -> "Something went wrong. Please try again."
                    }
                }
        }
    }

    // ---------- reports ----------
    fun saveReport() {
        val r = report ?: return
        if (reportSaved) return
        val now = System.currentTimeMillis()
        history = listOf(SavedReport(now, now, r)) + history
        store.saveReports(history)
        reportSaved = true
        toast = "Report saved"
    }

    fun openSaved(item: SavedReport) {
        report = item.report
        reportSaved = true
        navigate(Screen.RESULT)
    }

    fun clearHistory() {
        history = emptyList()
        store.saveReports(history)
        toast = "All reports deleted"
    }

    fun testAgain() {
        form = form.copy(
            tribalGroup = false, consanguineous = false, familyHistory = false, anaemia = false,
            transfusion = false, bonePain = false, hemolysis = false, jaundice = "0", malaria = "0",
            hb = "", mcv = "", referenceId = "", errors = emptyMap(),
        )
        report = null
        error = null
        stack.clear()
        screen = Screen.HEALTH
    }
}
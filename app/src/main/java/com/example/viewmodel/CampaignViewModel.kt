package com.example.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.i18n.AppStrings
import com.example.i18n.getStrings
import com.example.model.AdminTab
import com.example.model.AppLanguage
import com.example.model.BoothPresident
import com.example.model.BulkImportResult
import com.example.model.CampaignEvent
import com.example.model.DevelopmentWork
import com.example.model.GalleryItem
import com.example.model.Grievance
import com.example.model.MediaSubTab
import com.example.model.Member
import com.example.model.Occupation
import com.example.model.PressItem
import com.example.model.PublicTab
import com.example.model.SpeechItem
import com.example.model.UserAccount
import com.example.model.UserRole
import com.example.services.ApiService
import com.example.util.CardAndExportUtils
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CampaignUiState(
    val language: AppLanguage = AppLanguage.HI, // Hindi default!
    val currentTab: PublicTab = PublicTab.HOME,
    val mediaSubTab: MediaSubTab = MediaSubTab.SPEECHES,
    val adminTab: AdminTab = AdminTab.OVERVIEW,
    val inDashboard: Boolean = false,
    val currentUser: UserAccount? = null,

    // Modals
    val showJoinModal: Boolean = false,
    val showLoginModal: Boolean = false,
    val showDrawerMenu: Boolean = false,

    // Join OTP Flow
    val joinStep: Int = 1, // 1 = OTP, 2 = Form, 3 = Card
    val joinMobile: String = "",
    val joinOtpSent: Boolean = false,
    val joinOtpInput: String = "",
    val joinResendSeconds: Int = 0,
    val joinPhotoPath: String? = null,
    val newlyCreatedMember: Member? = null,
    val joinError: String? = null,

    // Login
    val loginError: String? = null,

    // Data
    val members: List<Member> = emptyList(),
    val boothPresidents: List<BoothPresident> = emptyList(),
    val events: List<CampaignEvent> = emptyList(),
    val grievances: List<Grievance> = emptyList(),
    val speeches: List<SpeechItem> = emptyList(),
    val pressItems: List<PressItem> = emptyList(),
    val galleryItems: List<GalleryItem> = emptyList(),
    val developmentWorks: List<DevelopmentWork> = emptyList(),

    // Filters
    val adminMemberQuery: String = "",
    val adminBoothFilter: Int? = null,
    val adminOccupationFilter: Occupation? = null,
    val lastImportResult: BulkImportResult? = null,

    // Transient messages
    val snackbarMessage: String? = null
) {
    val strings: AppStrings get() = getStrings(language)

    val filteredAdminMembers: List<Member>
        get() = members.filter { m ->
            val q = adminMemberQuery.trim().lowercase()
            val matchesQuery = q.isEmpty() ||
                m.name.lowercase().contains(q) ||
                m.mobile.contains(q) ||
                m.id.lowercase().contains(q) ||
                m.village.lowercase().contains(q)
            val matchesBooth = adminBoothFilter == null || m.boothNumber == adminBoothFilter
            val matchesOcc = adminOccupationFilter == null || m.occupation == adminOccupationFilter
            matchesQuery && matchesBooth && matchesOcc
        }

    val activeBoothCount: Int
        get() = members.map { it.boothNumber }.distinct().size

    val todayMemberCount: Int
        get() = members.count { it.isToday }

    val topBoothDistribution: List<Pair<Int, Int>>
        get() = members
            .groupingBy { it.boothNumber }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .take(7)
            .map { it.key to it.value }
}

class CampaignViewModel(application: Application) : AndroidViewModel(application) {
    private val api = ApiService(application)
    private var otpTimerJob: Job? = null

    private val _uiState = MutableStateFlow(CampaignUiState())
    val uiState: StateFlow<CampaignUiState> = _uiState.asStateFlow()

    init {
        reloadAll()
        val restored = api.restoreSession()
        if (restored != null) {
            _uiState.update { it.copy(currentUser = restored) }
        }
    }

    private fun reloadAll() {
        _uiState.update {
            it.copy(
                members = api.getMembers(),
                boothPresidents = api.getBoothPresidents(),
                events = api.getEvents(),
                grievances = api.getGrievances(),
                speeches = api.getSpeeches(),
                pressItems = api.getPressItems(),
                galleryItems = api.getGalleryItems(),
                developmentWorks = api.getDevelopmentWorks()
            )
        }
    }

    fun toggleLanguage() {
        _uiState.update {
            val next = if (it.language == AppLanguage.HI) AppLanguage.EN else AppLanguage.HI
            it.copy(language = next)
        }
    }

    fun setLanguage(language: AppLanguage) {
        _uiState.update { it.copy(language = language) }
    }

    fun selectPublicTab(tab: PublicTab) {
        _uiState.update { it.copy(currentTab = tab, inDashboard = false, showDrawerMenu = false) }
    }

    fun navigateToMediaSubTab(subTab: MediaSubTab) {
        _uiState.update {
            it.copy(
                currentTab = PublicTab.MEDIA,
                mediaSubTab = subTab,
                inDashboard = false,
                showDrawerMenu = false
            )
        }
    }

    fun selectAdminTab(tab: AdminTab) {
        _uiState.update { it.copy(adminTab = tab) }
    }

    fun openDashboard() {
        val user = _uiState.value.currentUser
        if (user != null) {
            _uiState.update { it.copy(inDashboard = true, showDrawerMenu = false) }
        } else {
            openLoginModal()
        }
    }

    fun exitDashboardToPublic() {
        _uiState.update { it.copy(inDashboard = false) }
    }

    fun setDrawerOpen(open: Boolean) {
        _uiState.update { it.copy(showDrawerMenu = open) }
    }

    // Join Modal Flow
    fun openJoinModal() {
        otpTimerJob?.cancel()
        _uiState.update {
            it.copy(
                showJoinModal = true,
                showDrawerMenu = false,
                joinStep = 1,
                joinMobile = "",
                joinOtpSent = false,
                joinOtpInput = "",
                joinResendSeconds = 0,
                joinPhotoPath = null,
                newlyCreatedMember = null,
                joinError = null
            )
        }
    }

    fun closeJoinModal() {
        otpTimerJob?.cancel()
        _uiState.update { it.copy(showJoinModal = false, joinError = null) }
    }

    fun updateJoinMobile(value: String) {
        val digits = value.filter { it.isDigit() }.take(10)
        _uiState.update { it.copy(joinMobile = digits, joinError = null) }
    }

    fun sendOtp() {
        val state = _uiState.value
        if (state.joinMobile.length != 10) {
            _uiState.update { it.copy(joinError = state.strings.invalidMobileError) }
            return
        }
        _uiState.update { it.copy(joinOtpSent = true, joinOtpInput = "", joinError = null) }
        startOtpTimer()
    }

    private fun startOtpTimer() {
        otpTimerJob?.cancel()
        otpTimerJob = viewModelScope.launch {
            for (sec in 30 downTo 0) {
                _uiState.update { it.copy(joinResendSeconds = sec) }
                if (sec > 0) delay(1000)
            }
        }
    }

    fun updateJoinOtp(value: String) {
        val digits = value.filter { it.isDigit() }.take(6)
        _uiState.update { it.copy(joinOtpInput = digits, joinError = null) }
    }

    fun verifyOtp() {
        val state = _uiState.value
        if (!api.verifyDemoOtp(state.joinOtpInput)) {
            _uiState.update { it.copy(joinError = state.strings.invalidOtpError) }
            return
        }
        otpTimerJob?.cancel()
        _uiState.update { it.copy(joinStep = 2, joinError = null) }
    }

    fun setJoinPhotoUri(uri: Uri?) {
        if (uri == null) return
        val savedPath = CardAndExportUtils.copyUriToInternalStorage(getApplication(), uri)
        _uiState.update { it.copy(joinPhotoPath = savedPath) }
    }

    fun submitNewMember(
        name: String,
        guardianName: String,
        boothNumber: Int,
        village: String,
        occupation: Occupation
    ) {
        val state = _uiState.value
        if (name.isBlank() || village.isBlank()) {
            _uiState.update { it.copy(joinError = state.strings.requiredFieldError) }
            return
        }
        val member = api.addMember(
            name = name,
            guardianName = guardianName,
            mobile = state.joinMobile,
            boothNumber = boothNumber,
            village = village,
            occupation = occupation,
            photoPath = state.joinPhotoPath,
            roleLabel = "member"
        )
        _uiState.update {
            it.copy(
                members = api.getMembers(),
                newlyCreatedMember = member,
                joinStep = 3,
                joinError = null
            )
        }
    }

    // Booth President Quick-Add Active Worker
    fun addActiveWorker(
        boothNumber: Int,
        name: String,
        guardianName: String,
        mobile: String,
        village: String,
        occupation: Occupation
    ): Boolean {
        val state = _uiState.value
        if (name.isBlank() || mobile.filter { it.isDigit() }.length != 10) {
            showMessage(state.strings.requiredFieldError)
            return false
        }
        api.addMember(
            name = name,
            guardianName = guardianName,
            mobile = mobile,
            boothNumber = boothNumber,
            village = village.ifBlank { ApiService.villageNameForBooth(boothNumber) },
            occupation = occupation,
            roleLabel = "active_worker"
        )
        _uiState.update {
            it.copy(
                members = api.getMembers(),
                snackbarMessage = state.strings.workerAddedSuccess
            )
        }
        return true
    }

    // Login Flow
    fun openLoginModal() {
        _uiState.update { it.copy(showLoginModal = true, showDrawerMenu = false, loginError = null) }
    }

    fun closeLoginModal() {
        _uiState.update { it.copy(showLoginModal = false, loginError = null) }
    }

    fun signIn(userId: String, password: String) {
        val user = api.login(userId, password)
        if (user == null) {
            _uiState.update { it.copy(loginError = it.strings.loginInvalidError) }
            return
        }
        _uiState.update {
            it.copy(
                currentUser = user,
                showLoginModal = false,
                inDashboard = true,
                adminTab = AdminTab.OVERVIEW,
                loginError = null
            )
        }
    }

    fun quickDemoLogin(role: UserRole) {
        val user = api.quickDemoLogin(role) ?: return
        _uiState.update {
            it.copy(
                currentUser = user,
                showLoginModal = false,
                inDashboard = true,
                adminTab = AdminTab.OVERVIEW,
                loginError = null
            )
        }
    }

    fun logout() {
        api.logout()
        _uiState.update {
            it.copy(
                currentUser = null,
                inDashboard = false,
                currentTab = PublicTab.HOME
            )
        }
    }

    // Admin filters
    fun updateAdminQuery(query: String) {
        _uiState.update { it.copy(adminMemberQuery = query) }
    }

    fun updateAdminBoothFilter(booth: Int?) {
        _uiState.update { it.copy(adminBoothFilter = booth) }
    }

    fun updateAdminOccupationFilter(occupation: Occupation?) {
        _uiState.update { it.copy(adminOccupationFilter = occupation) }
    }

    fun resetAdminFilters() {
        _uiState.update {
            it.copy(adminMemberQuery = "", adminBoothFilter = null, adminOccupationFilter = null)
        }
    }

    // Bulk CSV Import
    fun importBoothPresidentsFromCsv(csvText: String) {
        val result = api.bulkImportBoothPresidentsCsv(csvText)
        _uiState.update {
            it.copy(
                boothPresidents = api.getBoothPresidents(),
                lastImportResult = result,
                snackbarMessage = if (it.language == AppLanguage.HI) {
                    "${result.importedCount} नए जोड़े गए, ${result.updatedCount} अपडेट हुए।"
                } else {
                    "Imported ${result.importedCount} new, updated ${result.updatedCount}."
                }
            )
        }
    }

    // Grievances
    fun submitGrievance(name: String, mobile: String, boothNumber: Int, subject: String, message: String): Boolean {
        val state = _uiState.value
        if (name.isBlank() || mobile.filter { it.isDigit() }.length != 10 || subject.isBlank() || message.isBlank()) {
            showMessage(state.strings.requiredFieldError)
            return false
        }
        api.addGrievance(name, mobile, boothNumber, subject, message)
        _uiState.update {
            it.copy(
                grievances = api.getGrievances(),
                snackbarMessage = state.strings.grievanceSuccessMsg
            )
        }
        return true
    }

    fun toggleGrievanceResolved(id: String) {
        api.toggleGrievanceResolved(id)
        _uiState.update { it.copy(grievances = api.getGrievances()) }
    }

    // Events CRUD
    fun saveEvent(event: CampaignEvent) {
        api.saveEvent(event)
        _uiState.update {
            it.copy(
                events = api.getEvents(),
                snackbarMessage = if (it.language == AppLanguage.HI) "कार्यक्रम सहेजा गया।" else "Event saved."
            )
        }
    }

    fun deleteEvent(eventId: String) {
        api.deleteEvent(eventId)
        _uiState.update {
            it.copy(
                events = api.getEvents(),
                snackbarMessage = if (it.language == AppLanguage.HI) "कार्यक्रम हटाया गया।" else "Event removed."
            )
        }
    }

    fun getBoothPresidentForBooth(boothNumber: Int): BoothPresident? =
        _uiState.value.boothPresidents.firstOrNull { it.boothNumber == boothNumber }

    fun getMemberForCurrentUser(): Member? {
        val user = _uiState.value.currentUser ?: return null
        return _uiState.value.members.firstOrNull { it.id == user.memberId }
            ?: _uiState.value.members.firstOrNull { it.mobile == user.mobile }
            ?: _uiState.value.members.firstOrNull()
    }

    fun showMessage(msg: String) {
        _uiState.update { it.copy(snackbarMessage = msg) }
    }

    fun clearMessage() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }
}

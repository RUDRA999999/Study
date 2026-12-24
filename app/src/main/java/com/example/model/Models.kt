package com.example.model

enum class AppLanguage { HI, EN }

enum class UserRole { ADMIN, BOOTH_PRESIDENT, MEMBER }

enum class Occupation(val code: String) {
    FARMER("farmer"),
    STUDENT("student"),
    BUSINESS("business"),
    SERVICE("service"),
    HOMEMAKER("homemaker"),
    OTHER("other")
}

enum class GalleryCategory(val code: String) {
    ALL("all"),
    OUTREACH("outreach"),
    DEVELOPMENT("development"),
    EVENTS("events")
}

enum class PublicTab { HOME, ABOUT, MEDIA, EVENTS, CONTACT }

enum class MediaSubTab { SPEECHES, PRESS, GALLERY }

enum class AdminTab { OVERVIEW, MEMBERS, BOOTHS, CONTENT }

data class UserAccount(
    val userId: String,
    val password: String,
    val role: UserRole,
    val displayName: String,
    val assignedBooth: Int? = null,
    val memberId: String? = null,
    val mobile: String = ""
)

data class Member(
    val id: String,
    val name: String,
    val guardianName: String,
    val mobile: String,
    val boothNumber: Int,
    val village: String,
    val occupation: Occupation,
    val photoPath: String? = null,
    val roleLabel: String = "member", // "member" or "active_worker"
    val registeredDate: String,
    val isToday: Boolean = false
)

data class BoothPresident(
    val boothNumber: Int,
    val name: String,
    val mobile: String,
    val village: String,
    val userId: String,
    val password: String,
    val targetCount: Int = 100
)

data class CampaignEvent(
    val id: String,
    val titleHi: String,
    val titleEn: String,
    val date: String,
    val time: String,
    val locationHi: String,
    val locationEn: String,
    val categoryHi: String,
    val categoryEn: String,
    val descriptionHi: String,
    val descriptionEn: String,
    val boothRange: String = "1–387"
)

data class Grievance(
    val id: String,
    val name: String,
    val mobile: String,
    val boothNumber: Int,
    val subject: String,
    val message: String,
    val submittedAt: String,
    val resolved: Boolean = false
)

data class SpeechItem(
    val id: String,
    val titleHi: String,
    val titleEn: String,
    val summaryHi: String,
    val summaryEn: String,
    val date: String,
    val duration: String,
    val venueHi: String,
    val venueEn: String,
    val isAudio: Boolean = false,
    val highlightsHi: List<String> = emptyList(),
    val highlightsEn: List<String> = emptyList(),
    val imageKey: String = "chaupal"
)

data class PressItem(
    val id: String,
    val headlineHi: String,
    val headlineEn: String,
    val sourceHi: String,
    val sourceEn: String,
    val date: String,
    val excerptHi: String,
    val excerptEn: String,
    val imageKey: String = "dev"
)

data class GalleryItem(
    val id: String,
    val titleHi: String,
    val titleEn: String,
    val captionHi: String,
    val captionEn: String,
    val category: GalleryCategory,
    val date: String,
    val imageKey: String
)

data class DevelopmentWork(
    val id: String,
    val titleHi: String,
    val titleEn: String,
    val detailHi: String,
    val detailEn: String,
    val metricHi: String,
    val metricEn: String
)

data class BulkImportResult(
    val importedCount: Int,
    val updatedCount: Int,
    val skippedCount: Int,
    val errors: List<String> = emptyList()
)

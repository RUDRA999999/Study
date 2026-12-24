package com.example.services

import android.content.Context
import android.content.SharedPreferences
import com.example.model.BoothPresident
import com.example.model.BulkImportResult
import com.example.model.CampaignEvent
import com.example.model.DevelopmentWork
import com.example.model.GalleryCategory
import com.example.model.GalleryItem
import com.example.model.Grievance
import com.example.model.Member
import com.example.model.Occupation
import com.example.model.PressItem
import com.example.model.SpeechItem
import com.example.model.UserAccount
import com.example.model.UserRole
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

/**
 * Single modular data, authentication, and storage service.
 * Equivalent to `src/services/apiService.ts` in the architecture blueprint.
 *
 * Currently powered by local SharedPreferences + JSON + realistic UP rural mock data.
 * Every method contains explicit TODO markers for future Firebase Auth / Firestore integration.
 */
class ApiService(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val PREFS_NAME = "janseva_campaign_store_v1"
        private const val KEY_MEMBERS = "members_json"
        private const val KEY_BOOTHS = "booth_presidents_json"
        private const val KEY_EVENTS = "events_json"
        private const val KEY_GRIEVANCES = "grievances_json"
        private const val KEY_SESSION_USER = "session_user_id"
        private const val KEY_SEEDED = "is_seeded"
        const val TOTAL_BOOTH_COUNT = 387

        // Realistic UP rural village directory mapped to Booth 1–387
        private val VILLAGE_SEEDS = listOf(
            "सदरपुर खास", "रामनगर", "मोहनगंज", "बेलहा", "कल्याणपुर", "गोविंदपुर",
            "लक्ष्मणपुर", "अहिरान पुरवा", "नारायणपुर", "शंकरपुर", "महमूदाबाद रोड", "जगदीशपुर",
            "शिवगढ़", "हरिश्चंद्रपुर", "तुलसीपुर", "सीतापुर मोड़", "देवरी", "पड़री",
            "बरौली", "सराय मीरा", "कोतवाली देहात", "बिसवां मार्ग", "खैराबाद", "फतेहपुर"
        )

        fun villageNameForBooth(boothNumber: Int): String {
            val base = VILLAGE_SEEDS[abs(boothNumber - 1) % VILLAGE_SEEDS.size]
            val part = ((boothNumber - 1) / VILLAGE_SEEDS.size) + 1
            return if (part == 1) "$base (प्राथमिक विद्यालय)" else "$base भाग-$part"
        }

        fun todayFormatted(): String =
            SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH).format(Date())
    }

    init {
        if (!prefs.getBoolean(KEY_SEEDED, false)) {
            seedInitialData()
        }
    }

    // TODO: Replace with Firebase Auth signInWithEmailAndPassword / custom claims
    fun login(userIdInput: String, passwordInput: String): UserAccount? {
        val uid = userIdInput.trim()
        val pwd = passwordInput.trim()

        // Core Admin account
        if ((uid.equals("admin", ignoreCase = true) || uid == "9415000001") && pwd == "admin123") {
            val admin = UserAccount(
                userId = "admin",
                password = pwd,
                role = UserRole.ADMIN,
                displayName = "पं. राजेन्द्र प्रताप सिंह (कोर टीम)",
                mobile = "9415000001"
            )
            saveSession(admin.userId)
            return admin
        }

        // Booth Presidents
        val bp = getBoothPresidents().firstOrNull {
            (it.userId.equals(uid, ignoreCase = true) || it.mobile == uid) && it.password == pwd
        }
        if (bp != null) {
            val account = UserAccount(
                userId = bp.userId,
                password = bp.password,
                role = UserRole.BOOTH_PRESIDENT,
                displayName = bp.name,
                assignedBooth = bp.boothNumber,
                mobile = bp.mobile
            )
            saveSession(account.userId)
            return account
        }

        // General Member demo login
        if ((uid.equals("member", ignoreCase = true) || uid == "9839012345" || uid == "UP-MLA-2026-08421") && pwd == "member123") {
            val member = getMembers().firstOrNull { it.id == "UP-MLA-2026-08421" } ?: getMembers().firstOrNull()
            if (member != null) {
                val account = UserAccount(
                    userId = "member",
                    password = pwd,
                    role = UserRole.MEMBER,
                    displayName = member.name,
                    assignedBooth = member.boothNumber,
                    memberId = member.id,
                    mobile = member.mobile
                )
                saveSession(account.userId)
                return account
            }
        }

        return null
    }

    // TODO: Replace with Firebase Auth demo sign-in / staging accounts
    fun quickDemoLogin(role: UserRole): UserAccount? {
        return when (role) {
            UserRole.ADMIN -> login("admin", "admin123")
            UserRole.BOOTH_PRESIDENT -> login("booth101", "booth101")
            UserRole.MEMBER -> login("member", "member123")
        }
    }

    // TODO: Replace with Firebase Auth signOut
    fun logout() {
        prefs.edit().remove(KEY_SESSION_USER).apply()
    }

    // TODO: Replace with Firebase Auth currentUser + Firestore profile lookup
    fun restoreSession(): UserAccount? {
        val uid = prefs.getString(KEY_SESSION_USER, null) ?: return null
        return when (uid) {
            "admin" -> UserAccount(
                userId = "admin",
                password = "",
                role = UserRole.ADMIN,
                displayName = "पं. राजेन्द्र प्रताप सिंह (कोर टीम)",
                mobile = "9415000001"
            )
            "member" -> {
                val member = getMembers().firstOrNull { it.id == "UP-MLA-2026-08421" } ?: getMembers().firstOrNull()
                member?.let {
                    UserAccount(
                        userId = "member",
                        password = "",
                        role = UserRole.MEMBER,
                        displayName = it.name,
                        assignedBooth = it.boothNumber,
                        memberId = it.id,
                        mobile = it.mobile
                    )
                }
            }
            else -> {
                val bp = getBoothPresidents().firstOrNull { it.userId == uid }
                bp?.let {
                    UserAccount(
                        userId = it.userId,
                        password = "",
                        role = UserRole.BOOTH_PRESIDENT,
                        displayName = it.name,
                        assignedBooth = it.boothNumber,
                        mobile = it.mobile
                    )
                }
            }
        }
    }

    private fun saveSession(userId: String) {
        prefs.edit().putString(KEY_SESSION_USER, userId).apply()
    }

    // TODO: Replace with Firebase Auth Phone OTP verification
    fun verifyDemoOtp(otp: String): Boolean {
        val digits = otp.filter { it.isDigit() }
        return digits.length == 6
    }

    // TODO: Replace with Firestore collection("members").orderBy("registeredDate")
    fun getMembers(): List<Member> {
        val raw = prefs.getString(KEY_MEMBERS, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        Member(
                            id = o.getString("id"),
                            name = o.getString("name"),
                            guardianName = o.optString("guardianName"),
                            mobile = o.getString("mobile"),
                            boothNumber = o.getInt("boothNumber"),
                            village = o.getString("village"),
                            occupation = Occupation.entries.firstOrNull {
                                it.code == o.optString("occupation")
                            } ?: Occupation.OTHER,
                            photoPath = o.optString("photoPath").takeIf { it.isNotBlank() },
                            roleLabel = o.optString("roleLabel", "member"),
                            registeredDate = o.optString("registeredDate", todayFormatted()),
                            isToday = o.optBoolean("isToday", false)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    // TODO: Replace with Firestore collection("members").document(member.id).set(...)
    fun addMember(
        name: String,
        guardianName: String,
        mobile: String,
        boothNumber: Int,
        village: String,
        occupation: Occupation,
        photoPath: String? = null,
        roleLabel: String = "member"
    ): Member {
        val existing = getMembers().toMutableList()
        val nextNum = 8422 + existing.size
        val memberId = String.format(Locale.ENGLISH, "UP-MLA-2026-%05d", nextNum)
        val member = Member(
            id = memberId,
            name = name.trim(),
            guardianName = guardianName.trim(),
            mobile = mobile.filter { it.isDigit() }.takeLast(10),
            boothNumber = boothNumber.coerceIn(1, TOTAL_BOOTH_COUNT),
            village = village.trim(),
            occupation = occupation,
            photoPath = photoPath,
            roleLabel = roleLabel,
            registeredDate = todayFormatted(),
            isToday = true
        )
        existing.add(0, member)
        saveMembers(existing)
        return member
    }

    private fun saveMembers(list: List<Member>) {
        val arr = JSONArray()
        list.forEach { m ->
            arr.put(JSONObject().apply {
                put("id", m.id)
                put("name", m.name)
                put("guardianName", m.guardianName)
                put("mobile", m.mobile)
                put("boothNumber", m.boothNumber)
                put("village", m.village)
                put("occupation", m.occupation.code)
                put("photoPath", m.photoPath ?: "")
                put("roleLabel", m.roleLabel)
                put("registeredDate", m.registeredDate)
                put("isToday", m.isToday)
            })
        }
        prefs.edit().putString(KEY_MEMBERS, arr.toString()).apply()
    }

    // TODO: Replace with Firestore collection("booth_presidents")
    fun getBoothPresidents(): List<BoothPresident> {
        val raw = prefs.getString(KEY_BOOTHS, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        BoothPresident(
                            boothNumber = o.getInt("boothNumber"),
                            name = o.getString("name"),
                            mobile = o.getString("mobile"),
                            village = o.getString("village"),
                            userId = o.getString("userId"),
                            password = o.getString("password"),
                            targetCount = o.optInt("targetCount", 100)
                        )
                    )
                }
            }.sortedBy { it.boothNumber }
        }.getOrDefault(emptyList())
    }

    fun getBoothPresidentForBooth(boothNumber: Int): BoothPresident? {
        return getBoothPresidents().firstOrNull { it.boothNumber == boothNumber }
    }

    // TODO: Replace with Firebase Admin Cloud Function batch-create Auth + Firestore records
    fun bulkImportBoothPresidentsCsv(csvText: String): BulkImportResult {
        val clean = csvText.removePrefix("\uFEFF").trim()
        if (clean.isEmpty()) {
            return BulkImportResult(0, 0, 0, listOf("CSV सामग्री खाली है / CSV content is empty"))
        }
        val lines = clean.lines().map { it.trim() }.filter { it.isNotEmpty() }
        val existing = getBoothPresidents().associateBy { it.boothNumber }.toMutableMap()
        var imported = 0
        var updated = 0
        var skipped = 0
        val errors = mutableListOf<String>()

        lines.forEachIndexed { idx, line ->
            // Skip header row
            if (idx == 0 && (line.contains("booth", ignoreCase = true) || line.contains("बूथ"))) {
                return@forEachIndexed
            }
            val cols = parseCsvLine(line)
            if (cols.size < 3) {
                skipped++
                errors.add("Row ${idx + 1}: कम कॉलम / Missing required columns")
                return@forEachIndexed
            }
            val boothNum = cols[0].filter { it.isDigit() }.toIntOrNull()
            if (boothNum == null || boothNum !in 1..400) {
                skipped++
                errors.add("Row ${idx + 1}: अमान्य बूथ संख्या '${cols[0]}'")
                return@forEachIndexed
            }
            val name = cols.getOrNull(1)?.trim().orEmpty()
            val mobile = cols.getOrNull(2)?.filter { it.isDigit() }?.takeLast(10).orEmpty()
            if (name.isEmpty() || mobile.length < 10) {
                skipped++
                errors.add("Row ${idx + 1}: नाम या 10-अंकीय मोबाइल अमान्य")
                return@forEachIndexed
            }
            val village = cols.getOrNull(3)?.trim()?.ifEmpty { villageNameForBooth(boothNum) }
                ?: villageNameForBooth(boothNum)
            val userId = cols.getOrNull(4)?.trim()?.ifEmpty { "booth$boothNum" } ?: "booth$boothNum"
            val password = cols.getOrNull(5)?.trim()?.ifEmpty { "booth$boothNum" } ?: "booth$boothNum"

            if (existing.containsKey(boothNum)) updated++ else imported++
            existing[boothNum] = BoothPresident(
                boothNumber = boothNum,
                name = name,
                mobile = mobile,
                village = village,
                userId = userId,
                password = password,
                targetCount = 100
            )
        }
        saveBoothPresidents(existing.values.sortedBy { it.boothNumber })
        return BulkImportResult(imported, updated, skipped, errors)
    }

    private fun parseCsvLine(line: String): List<String> {
        val result = mutableListOf<String>()
        val sb = StringBuilder()
        var inQuotes = false
        for (ch in line) {
            when {
                ch == '"' -> inQuotes = !inQuotes
                ch == ',' && !inQuotes -> {
                    result.add(sb.toString().trim())
                    sb.clear()
                }
                else -> sb.append(ch)
            }
        }
        result.add(sb.toString().trim())
        return result
    }

    private fun saveBoothPresidents(list: List<BoothPresident>) {
        val arr = JSONArray()
        list.forEach { bp ->
            arr.put(JSONObject().apply {
                put("boothNumber", bp.boothNumber)
                put("name", bp.name)
                put("mobile", bp.mobile)
                put("village", bp.village)
                put("userId", bp.userId)
                put("password", bp.password)
                put("targetCount", bp.targetCount)
            })
        }
        prefs.edit().putString(KEY_BOOTHS, arr.toString()).apply()
    }

    // TODO: Replace with Firestore collection("events")
    fun getEvents(): List<CampaignEvent> {
        val raw = prefs.getString(KEY_EVENTS, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        CampaignEvent(
                            id = o.getString("id"),
                            titleHi = o.getString("titleHi"),
                            titleEn = o.getString("titleEn"),
                            date = o.getString("date"),
                            time = o.getString("time"),
                            locationHi = o.getString("locationHi"),
                            locationEn = o.getString("locationEn"),
                            categoryHi = o.getString("categoryHi"),
                            categoryEn = o.getString("categoryEn"),
                            descriptionHi = o.getString("descriptionHi"),
                            descriptionEn = o.getString("descriptionEn"),
                            boothRange = o.optString("boothRange", "1–387")
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    // TODO: Replace with Firestore collection("events").document(event.id).set(...)
    fun saveEvent(event: CampaignEvent) {
        val list = getEvents().toMutableList()
        val idx = list.indexOfFirst { it.id == event.id }
        if (idx >= 0) {
            list[idx] = event
        } else {
            list.add(0, event)
        }
        saveEventsList(list)
    }

    // TODO: Replace with Firestore collection("events").document(id).delete()
    fun deleteEvent(eventId: String) {
        saveEventsList(getEvents().filterNot { it.id == eventId })
    }

    private fun saveEventsList(list: List<CampaignEvent>) {
        val arr = JSONArray()
        list.forEach { ev ->
            arr.put(JSONObject().apply {
                put("id", ev.id)
                put("titleHi", ev.titleHi)
                put("titleEn", ev.titleEn)
                put("date", ev.date)
                put("time", ev.time)
                put("locationHi", ev.locationHi)
                put("locationEn", ev.locationEn)
                put("categoryHi", ev.categoryHi)
                put("categoryEn", ev.categoryEn)
                put("descriptionHi", ev.descriptionHi)
                put("descriptionEn", ev.descriptionEn)
                put("boothRange", ev.boothRange)
            })
        }
        prefs.edit().putString(KEY_EVENTS, arr.toString()).apply()
    }

    // TODO: Replace with Firestore collection("grievances")
    fun getGrievances(): List<Grievance> {
        val raw = prefs.getString(KEY_GRIEVANCES, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        Grievance(
                            id = o.getString("id"),
                            name = o.getString("name"),
                            mobile = o.getString("mobile"),
                            boothNumber = o.getInt("boothNumber"),
                            subject = o.getString("subject"),
                            message = o.getString("message"),
                            submittedAt = o.getString("submittedAt"),
                            resolved = o.optBoolean("resolved", false)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    // TODO: Replace with Firestore collection("grievances").add(...)
    fun addGrievance(name: String, mobile: String, boothNumber: Int, subject: String, message: String): Grievance {
        val list = getGrievances().toMutableList()
        val g = Grievance(
            id = "GRV-${System.currentTimeMillis() % 100000}",
            name = name.trim(),
            mobile = mobile.filter { it.isDigit() }.takeLast(10),
            boothNumber = boothNumber.coerceIn(1, TOTAL_BOOTH_COUNT),
            subject = subject.trim(),
            message = message.trim(),
            submittedAt = todayFormatted(),
            resolved = false
        )
        list.add(0, g)
        saveGrievances(list)
        return g
    }

    // TODO: Replace with Firestore collection("grievances").document(id).update("resolved", resolved)
    fun toggleGrievanceResolved(id: String) {
        val list = getGrievances().map {
            if (it.id == id) it.copy(resolved = !it.resolved) else it
        }
        saveGrievances(list)
    }

    private fun saveGrievances(list: List<Grievance>) {
        val arr = JSONArray()
        list.forEach { g ->
            arr.put(JSONObject().apply {
                put("id", g.id)
                put("name", g.name)
                put("mobile", g.mobile)
                put("boothNumber", g.boothNumber)
                put("subject", g.subject)
                put("message", g.message)
                put("submittedAt", g.submittedAt)
                put("resolved", g.resolved)
            })
        }
        prefs.edit().putString(KEY_GRIEVANCES, arr.toString()).apply()
    }

    // Static Editorial Content (Speeches, Media, Gallery, Development Works)
    fun getSpeeches(): List<SpeechItem> = listOf(
        SpeechItem(
            id = "sp1",
            titleHi = "ग्राम विकास एवं किसान सम्मान संकल्प संबोधन",
            titleEn = "Village Development & Farmer Welfare Address",
            summaryHi = "सिंचाई नहरों के सुधार, पक्की सड़कों और फसल भंडारण केंद्रों पर मुख्य जनसंबोधन।",
            summaryEn = "Keynote address on irrigation canals, rural link roads, and local grain storage facilities.",
            date = "18 Dec 2026",
            duration = "12:40",
            venueHi = "रामनगर ग्राम चौपाल",
            venueEn = "Ramnagar Gram Chaupal",
            isAudio = false,
            highlightsHi = listOf(
                "387 बूथों पर सौर ऊर्जा स्ट्रीट लाइट योजना का विस्तार",
                "किसानों को समय पर बीज एवं उर्वरक वितरण गारंटी"
            ),
            highlightsEn = listOf(
                "Expansion of solar street lighting across 387 booths",
                "Timely seed and fertilizer access guarantee for farmers"
            ),
            imageKey = "chaupal"
        ),
        SpeechItem(
            id = "sp2",
            titleHi = "युवा रोजगार एवं डिजिटल पुस्तकालय विज़न",
            titleEn = "Youth Employment & Digital Library Vision",
            summaryHi = "हर विकास खंड में आधुनिक डिजिटल पुस्तकालय और कौशल विकास केंद्र की रूपरेखा।",
            summaryEn = "Blueprint for digital libraries and skill-development hubs in every block.",
            date = "10 Dec 2026",
            duration = "08:15",
            venueHi = "सदरपुर सामुदायिक भवन",
            venueEn = "Sadarpur Community Hall",
            isAudio = true,
            highlightsHi = listOf(
                "प्रत्येक ब्लॉक में निःशुल्क प्रतियोगी परीक्षा अध्ययन केंद्र",
                "स्थानीय कृषि आधारित लघु उद्योगों को प्रशिक्षण"
            ),
            highlightsEn = listOf(
                "Free competitive-exam reading hubs in every block",
                "Training support for local agri-based micro-enterprises"
            ),
            imageKey = "hero"
        ),
        SpeechItem(
            id = "sp3",
            titleHi = "स्वास्थ्य एवं शिक्षा में सुधार पर संवाद",
            titleEn = "Dialogue on Rural Healthcare & Education",
            summaryHi = "नवनिर्मित प्राथमिक स्वास्थ्य केंद्र एवं मॉडल स्कूल के लोकार्पण अवसर पर विचार।",
            summaryEn = "Remarks at the inauguration of the upgraded PHC and model school campus.",
            date = "02 Dec 2026",
            duration = "15:20",
            venueHi = "मोहनगंज आदर्श विद्यालय",
            venueEn = "Mohanganj Model School",
            isAudio = false,
            highlightsHi = listOf(
                "24×7 मातृ-शिशु स्वास्थ्य सेवा और आवश्यक दवाइयाँ",
                "ग्रामीण विद्यालयों में स्मार्ट कक्षा और स्वच्छ पेयजल"
            ),
            highlightsEn = listOf(
                "24×7 maternal-child care and essential medicines",
                "Smart classrooms and clean drinking water in village schools"
            ),
            imageKey = "dev"
        )
    )

    fun getPressItems(): List<PressItem> = listOf(
        PressItem(
            id = "pr1",
            headlineHi = "सदरपुर ग्रामीण के 120 मजरों में सौर स्ट्रीट लाइट एवं पक्की सड़कों का लोकार्पण",
            headlineEn = "Solar Street Lights & Paved Roads Inaugurated Across 120 Hamlets",
            sourceHi = "अमर उजाला • स्थानीय संस्करण",
            sourceEn = "Amar Ujala • Local Edition",
            date = "19 Dec 2026",
            excerptHi = "विधायक द्वारा क्षेत्रीय चौपाल में सड़क संपर्क व जल निकासी के 18 नए कार्यों की घोषणा की गई।",
            excerptEn = "18 new link-road and drainage works announced during the rural outreach chaupal.",
            imageKey = "hero"
        ),
        PressItem(
            id = "pr2",
            headlineHi = "डिजिटल जनसुनवाई से 387 बूथों की शिकायतों का त्वरित निस्तारण",
            headlineEn = "Digital Jansunwai Speeds Up Grievance Resolution Across 387 Booths",
            sourceHi = "दैनिक जागरण • ग्रामीण डेस्क",
            sourceEn = "Dainik Jagran • Rural Desk",
            date = "14 Dec 2026",
            excerptHi = "अब ग्रामीण नागरिक सीधे मोबाइल से अपनी समस्या दर्ज कराकर स्थिति जान सकते हैं।",
            excerptEn = "Rural citizens can now log civic grievances directly via mobile and track resolution.",
            imageKey = "chaupal"
        ),
        PressItem(
            id = "pr3",
            headlineHi = "मोहनगंज में सौर ऊर्जा युक्त प्राथमिक स्वास्थ्य केंद्र जनता को समर्पित",
            headlineEn = "Solar-Powered Primary Health Center Dedicated in Mohanganj",
            sourceHi = "हिन्दुस्तान • बाराबंकी",
            sourceEn = "Hindustan • Barabanki",
            date = "06 Dec 2026",
            excerptHi = "नई सुविधा से आसपास के 28 ग्राम पंचायतों के परिवारों को बेहतर इलाज मिलेगा।",
            excerptEn = "The upgraded center brings modern healthcare closer to 28 surrounding Gram Panchayats.",
            imageKey = "dev"
        )
    )

    fun getGalleryItems(): List<GalleryItem> = listOf(
        GalleryItem(
            id = "g1",
            titleHi = "ग्राम चौपाल जनसंवाद",
            titleEn = "Gram Chaupal Outreach",
            captionHi = "बरगद के नीचे किसानों, वरिष्ठ नागरिकों व मातृशक्ति के साथ सीधा संवाद।",
            captionEn = "Direct dialogue with farmers, elders, and women under the village banyan tree.",
            category = GalleryCategory.OUTREACH,
            date = "18 Dec 2026",
            imageKey = "chaupal"
        ),
        GalleryItem(
            id = "g2",
            titleHi = "नवनिर्मित ग्रामीण संपर्क मार्ग",
            titleEn = "New Paved Village Link Road",
            captionHi = "सोलर स्ट्रीट लाइटों से सुसज्जित सदरपुर-रामनगर मुख्य मार्ग।",
            captionEn = "Sadarpur-Ramnagar rural link road equipped with solar street lights.",
            category = GalleryCategory.DEVELOPMENT,
            date = "15 Dec 2026",
            imageKey = "hero"
        ),
        GalleryItem(
            id = "g3",
            titleHi = "मॉडल स्वास्थ्य केंद्र एवं विद्यालय",
            titleEn = "Model Health Center & School",
            captionHi = "सौर ऊर्जा पैनलों के साथ आधुनिक ग्रामीण बुनियादी ढाँचा।",
            captionEn = "Modern rural civic infrastructure powered by rooftop solar panels.",
            category = GalleryCategory.DEVELOPMENT,
            date = "09 Dec 2026",
            imageKey = "dev"
        ),
        GalleryItem(
            id = "g4",
            titleHi = "क्षेत्रीय जनप्रतिनिधि सम्मान समारोह",
            titleEn = "Constituency Public Reception",
            captionHi = "बूथ कार्यकर्ताओं और ग्रामवासियों के साथ जनसेवा संकल्प।",
            captionEn = "Renewed public service pledge alongside booth workers and citizens.",
            category = GalleryCategory.EVENTS,
            date = "04 Dec 2026",
            imageKey = "portrait"
        ),
        GalleryItem(
            id = "g5",
            titleHi = "महिला संवाद एवं स्वास्थ्य शिविर",
            titleEn = "Women's Outreach & Health Camp",
            captionHi = "बूथ #101 से #120 की बहनों के लिए आयोजित जागरूकता चौपाल।",
            captionEn = "Community awareness session organized for citizens across Booths #101–#120.",
            category = GalleryCategory.OUTREACH,
            date = "28 Nov 2026",
            imageKey = "chaupal"
        ),
        GalleryItem(
            id = "g6",
            titleHi = "विकास परियोजना समीक्षा बैठक",
            titleEn = "Development Review Event",
            captionHi = "ग्राम पंचायतों में आगामी पेयजल और सड़क परियोजनाओं की समीक्षा।",
            captionEn = "Review meeting for upcoming clean water and road projects across panchayats.",
            category = GalleryCategory.EVENTS,
            date = "22 Nov 2026",
            imageKey = "dev"
        )
    )

    fun getDevelopmentWorks(): List<DevelopmentWork> = listOf(
        DevelopmentWork(
            id = "dw1",
            titleHi = "पक्की ग्रामीण संपर्क सड़कें",
            titleEn = "Paved Rural Link Roads",
            detailHi = "120+ मजरों को तहसील मुख्यालय और मंडियों से जोड़ने वाला मजबूत सड़क नेटवर्क।",
            detailEn = "All-weather roads connecting 120+ hamlets to block markets and tehsil offices.",
            metricHi = "185 कि.मी.",
            metricEn = "185 km"
        ),
        DevelopmentWork(
            id = "dw2",
            titleHi = "सौर ऊर्जा स्ट्रीट लाइट अभियान",
            titleEn = "Solar Street Lighting",
            detailHi = "चौराहों, विद्यालय मार्गों और ग्राम पंचायत परिसरों में रोशनी की व्यवस्था।",
            detailEn = "Solar lamps installed across village crossings, school paths, and panchayat centers.",
            metricHi = "2,400+ लाइट",
            metricEn = "2,400+ Lamps"
        ),
        DevelopmentWork(
            id = "dw3",
            titleHi = "स्वच्छ पेयजल एवं नहर सुधार",
            titleEn = "Clean Water & Canal Works",
            detailHi = "हर घर जल योजना समन्वय एवं 42 कि.मी. सिंचाई नहरों की सफ़ाई व मरम्मत।",
            detailEn = "Har Ghar Jal coordination plus desilting and repair of 42 km of irrigation canals.",
            metricHi = "42 कि.मी.",
            metricEn = "42 km"
        ),
        DevelopmentWork(
            id = "dw4",
            titleHi = "मॉडल स्वास्थ्य केंद्र व स्मार्ट स्कूल",
            titleEn = "Model PHCs & Smart Schools",
            detailHi = "सौर ऊर्जा युक्त स्वास्थ्य केंद्रों का आधुनिकीकरण और कक्षाओं में डिजिटल संसाधन।",
            detailEn = "Solar-backed primary health centers and digital classroom upgrades.",
            metricHi = "28 केंद्र",
            metricEn = "28 Centers"
        )
    )

    private fun seedInitialData() {
        val presidents = listOf(
            BoothPresident(101, "रामेश कुमार यादव", "9415101101", "सदरपुर खास (प्राथमिक विद्यालय)", "booth101", "booth101", 100),
            BoothPresident(12, "सुरेश चंद्र वर्मा", "9415100012", "जगदीशपुर (प्राथमिक विद्यालय)", "booth12", "booth12", 100),
            BoothPresident(24, "अजय प्रताप सिंह", "9415100024", "बरौली (प्राथमिक विद्यालय)", "booth24", "booth24", 100),
            BoothPresident(48, "कमलेश नारायण शुक्ला", "9415100048", "फतेहपुर (प्राथमिक विद्यालय)", "booth48", "booth48", 100),
            BoothPresident(77, "राजेन्द्र मौर्य", "9415100077", "रामनगर भाग-4", "booth77", "booth77", 100),
            BoothPresident(102, "विनोद कुमार पाण्डेय", "9415101102", "मोहनगंज भाग-5", "booth102", "booth102", 100),
            BoothPresident(145, "शिव प्रसाद पटेल", "9415101145", "कल्याणपुर भाग-6", "booth145", "booth145", 100),
            BoothPresident(189, "सुनीता देवी मिश्रा", "9415101189", "हरिश्चंद्रपुर भाग-8", "booth189", "booth189", 100),
            BoothPresident(215, "धर्मेन्द्र कुमार निषाद", "9415101215", "देवरी भाग-9", "booth215", "booth215", 100),
            BoothPresident(260, "मनोज कुमार त्रिपाठी", "9415101260", "सीतापुर मोड़ भाग-11", "booth260", "booth260", 100),
            BoothPresident(312, "कविता सिंह चौहान", "9415101312", "खैराबाद भाग-13", "booth312", "booth312", 100),
            BoothPresident(387, "हरिओम तिवारी", "9415101387", "गोविंदपुर भाग-16", "booth387", "booth387", 100)
        )
        saveBoothPresidents(presidents)

        val members = listOf(
            // Booth #101 members (12 members so Booth President dashboard is rich and realistic)
            Member("UP-MLA-2026-08421", "संतोष कुमार वर्मा", "स्व. रामलाल वर्मा", "9839012345", 101, "सदरपुर खास", Occupation.FARMER, roleLabel = "member", registeredDate = "18 Dec 2026", isToday = false),
            Member("UP-MLA-2026-08420", "अनिल कुमार यादव", "रामनरेश यादव", "9839101002", 101, "सदरपुर खास", Occupation.BUSINESS, roleLabel = "active_worker", registeredDate = todayFormatted(), isToday = true),
            Member("UP-MLA-2026-08419", "रीना देवी", "विजय कुमार", "9839101003", 101, "सदरपुर पुरवा", Occupation.HOMEMAKER, roleLabel = "active_worker", registeredDate = todayFormatted(), isToday = true),
            Member("UP-MLA-2026-08418", "अमित कुमार शर्मा", "हरीश चंद्र शर्मा", "9839101004", 101, "तहसील रोड, सदरपुर", Occupation.STUDENT, roleLabel = "active_worker", registeredDate = "17 Dec 2026"),
            Member("UP-MLA-2026-08417", "महेश पाल", "सुखराम पाल", "9839101005", 101, "सदरपुर खास", Occupation.FARMER, roleLabel = "member", registeredDate = "16 Dec 2026"),
            Member("UP-MLA-2026-08416", "सीमा सिंह", "राजेश सिंह", "9839101006", 101, "स्टेशन रोड", Occupation.SERVICE, roleLabel = "member", registeredDate = "15 Dec 2026"),
            Member("UP-MLA-2026-08415", "राकेश कुमार मौर्य", "दयाशंकर मौर्य", "9839101007", 101, "सदरपुर खास", Occupation.FARMER, roleLabel = "active_worker", registeredDate = "14 Dec 2026"),
            Member("UP-MLA-2026-08414", "पवन कुमार गुप्ता", "ओमप्रकाश गुप्ता", "9839101008", 101, "बाजार टोला", Occupation.BUSINESS, roleLabel = "member", registeredDate = "12 Dec 2026"),
            Member("UP-MLA-2026-08413", "पूजा कुमारी", "दिनेश प्रसाद", "9839101009", 101, "सदरपुर खास", Occupation.STUDENT, roleLabel = "member", registeredDate = "11 Dec 2026"),
            Member("UP-MLA-2026-08412", "रामभरोसे रावत", "बंशीलाल रावत", "9839101010", 101, "पश्चिम टोला", Occupation.FARMER, roleLabel = "member", registeredDate = "10 Dec 2026"),
            Member("UP-MLA-2026-08411", "गीता देवी", "रामप्रकाश वर्मा", "9839101011", 101, "सदरपुर पुरवा", Occupation.HOMEMAKER, roleLabel = "member", registeredDate = "09 Dec 2026"),
            Member("UP-MLA-2026-08410", "दीपक त्रिपाठी", "सत्यनारायण त्रिपाठी", "9839101012", 101, "सदरपुर खास", Occupation.SERVICE, roleLabel = "member", registeredDate = "08 Dec 2026"),

            // Other booths for rich Admin Bar Chart & filtering
            Member("UP-MLA-2026-08409", "विवेक कुमार सिंह", "प्रदीप सिंह", "9919001201", 102, "मोहनगंज", Occupation.BUSINESS, registeredDate = todayFormatted(), isToday = true),
            Member("UP-MLA-2026-08408", "रामअवतार निषाद", "खेमचंद निषाद", "9919001202", 102, "मोहनगंज पूर्वी", Occupation.FARMER, registeredDate = "17 Dec 2026"),
            Member("UP-MLA-2026-08407", "अर्चना देवी", "राजीव शुक्ला", "9919001203", 102, "मोहनगंज बाजार", Occupation.HOMEMAKER, registeredDate = "16 Dec 2026"),
            Member("UP-MLA-2026-08406", "प्रियांशु तिवारी", "सुरेन्द्र तिवारी", "9919001204", 102, "मोहनगंज", Occupation.STUDENT, registeredDate = "15 Dec 2026"),
            Member("UP-MLA-2026-08405", "हरिशंकर पटेल", "मातादीन पटेल", "9919001205", 102, "मोहनगंज पश्चिमी", Occupation.FARMER, registeredDate = "14 Dec 2026"),
            Member("UP-MLA-2026-08404", "सुधीर कुमार पाण्डेय", "रामाशीष पाण्डेय", "9919001206", 145, "कल्याणपुर", Occupation.SERVICE, registeredDate = todayFormatted(), isToday = true),
            Member("UP-MLA-2026-08403", "बृजेश यादव", "रामसहाय यादव", "9919001207", 145, "कल्याणपुर", Occupation.FARMER, registeredDate = "16 Dec 2026"),
            Member("UP-MLA-2026-08402", "रेखा मौर्य", "सतीश मौर्य", "9919001208", 145, "कल्याणपुर", Occupation.HOMEMAKER, registeredDate = "15 Dec 2026"),
            Member("UP-MLA-2026-08401", "नितिन कुमार", "रमेश कुमार", "9919001209", 145, "कल्याणपुर मोड़", Occupation.STUDENT, registeredDate = "14 Dec 2026"),
            Member("UP-MLA-2026-08400", "सुरजीत सिंह", "भूपेन्द्र सिंह", "9919001210", 77, "रामनगर", Occupation.FARMER, registeredDate = "15 Dec 2026"),
            Member("UP-MLA-2026-08399", "अंजली वर्मा", "संदीप वर्मा", "9919001211", 77, "रामनगर", Occupation.SERVICE, registeredDate = "14 Dec 2026"),
            Member("UP-MLA-2026-08398", "गौरव अग्रवाल", "रविन्द्र अग्रवाल", "9919001212", 77, "रामनगर मंडी", Occupation.BUSINESS, registeredDate = "13 Dec 2026"),
            Member("UP-MLA-2026-08397", "प्रमोद कुमार", "राममिलन", "9919001213", 189, "हरिश्चंद्रपुर", Occupation.FARMER, registeredDate = "12 Dec 2026"),
            Member("UP-MLA-2026-08396", "सविता देवी", "जयप्रकाश", "9919001214", 189, "हरिश्चंद्रपुर", Occupation.HOMEMAKER, registeredDate = "11 Dec 2026"),
            Member("UP-MLA-2026-08395", "राहुल पाण्डेय", "अशोक पाण्डेय", "9919001215", 215, "देवरी", Occupation.STUDENT, registeredDate = "10 Dec 2026"),
            Member("UP-MLA-2026-08394", "ओमप्रकाश मिश्र", "विश्वनाथ मिश्र", "9919001216", 260, "सीतापुर मोड़", Occupation.BUSINESS, registeredDate = "09 Dec 2026"),
            Member("UP-MLA-2026-08393", "मीनाक्षी चौहान", "योगेन्द्र चौहान", "9919001217", 312, "खैराबाद", Occupation.SERVICE, registeredDate = "08 Dec 2026"),
            Member("UP-MLA-2026-08392", "रमेशचंद्र तिवारी", "गयाप्रसाद तिवारी", "9919001218", 387, "गोविंदपुर", Occupation.FARMER, registeredDate = "07 Dec 2026")
        )
        saveMembers(members)

        val events = listOf(
            CampaignEvent(
                id = "ev1",
                titleHi = "सदरपुर ग्राम चौपाल एवं जनसुनवाई शिविर",
                titleEn = "Sadarpur Gram Chaupal & Jansunwai Camp",
                date = "26 Dec 2026",
                time = "10:30 AM",
                locationHi = "प्राथमिक विद्यालय परिसर, बूथ #101, सदरपुर खास",
                locationEn = "Primary School Campus, Booth #101, Sadarpur Khas",
                categoryHi = "जनसुनवाई",
                categoryEn = "Jansunwai",
                descriptionHi = "क्षेत्रीय नागरिकों की सड़क, बिजली, राशन व पेयजल समस्याओं का मौके पर समाधान।",
                descriptionEn = "On-the-spot resolution of local road, electricity, ration, and water issues.",
                boothRange = "101–115"
            ),
            CampaignEvent(
                id = "ev2",
                titleHi = "किसान सम्मान संवाद एवं सिंचाई समीक्षा बैठक",
                titleEn = "Farmer Dialogue & Irrigation Review Meet",
                date = "29 Dec 2026",
                time = "02:00 PM",
                locationHi = "मंडी समिति प्रांगण, रामनगर",
                locationEn = "Mandi Samiti Ground, Ramnagar",
                categoryHi = "किसान सभा",
                categoryEn = "Farmer Meet",
                descriptionHi = "रबी सीजन में नहर सिंचाई, बीज उपलब्धता और फसल भंडारण पर विस्तृत चर्चा।",
                descriptionEn = "Detailed discussion on Rabi canal irrigation, seed availability, and crop storage.",
                boothRange = "70–100"
            ),
            CampaignEvent(
                id = "ev3",
                titleHi = "बूथ अध्यक्ष एवं सक्रिय कार्यकर्ता सम्मेलन",
                titleEn = "Booth President & Active Worker Convention",
                date = "04 Jan 2027",
                time = "11:00 AM",
                locationHi = "सामुदायिक भवन, मोहनगंज",
                locationEn = "Community Hall, Mohanganj",
                categoryHi = "संगठन बैठक",
                categoryEn = "Organization",
                descriptionHi = "सभी 387 बूथों पर डिजिटल सदस्यता प्रगति एवं जनसंपर्क कार्ययोजना।",
                descriptionEn = "Review of digital membership progress and outreach plan across all 387 booths.",
                boothRange = "1–387"
            ),
            CampaignEvent(
                id = "ev4",
                titleHi = "निःशुल्क स्वास्थ्य जाँच एवं नेत्र परीक्षण शिविर",
                titleEn = "Free Health Checkup & Eye Screening Camp",
                date = "09 Jan 2027",
                time = "09:30 AM",
                locationHi = "प्राथमिक स्वास्थ्य केंद्र, कल्याणपुर",
                locationEn = "Primary Health Center, Kalyanpur",
                categoryHi = "स्वास्थ्य शिविर",
                categoryEn = "Health Camp",
                descriptionHi = "वरिष्ठ नागरिकों और महिलाओं के लिए विशेषज्ञ चिकित्सकों द्वारा निःशुल्क परामर्श व दवा।",
                descriptionEn = "Free consultation and essential medicines for seniors and women.",
                boothRange = "140–175"
            )
        )
        saveEventsList(events)

        val grievances = listOf(
            Grievance(
                id = "GRV-4021",
                name = "रामप्रकाश यादव",
                mobile = "9839551101",
                boothNumber = 101,
                subject = "सड़क एवं जल निकासी",
                message = "सदरपुर प्राथमिक विद्यालय के पास संपर्क मार्ग पर नाली निर्माण की आवश्यकता है।",
                submittedAt = todayFormatted(),
                resolved = false
            ),
            Grievance(
                id = "GRV-4018",
                name = "श्रीमती सावित्री देवी",
                mobile = "9839551145",
                boothNumber = 145,
                subject = "सोलर स्ट्रीट लाइट",
                message = "कल्याणपुर पूर्वी चौराहे पर दो सोलर लाइटें खराब हैं, मरम्मत हेतु अनुरोध।",
                submittedAt = "18 Dec 2026",
                resolved = false
            ),
            Grievance(
                id = "GRV-4012",
                name = "रामचन्द्र मौर्य",
                mobile = "9839551077",
                boothNumber = 77,
                subject = "सिंचाई नहर सफाई",
                message = "रामनगर माइनर की सफाई समय से होने पर किसानों को राहत मिली। धन्यवाद।",
                submittedAt = "15 Dec 2026",
                resolved = true
            ),
            Grievance(
                id = "GRV-4009",
                name = "सुमित पाण्डेय",
                mobile = "9839551102",
                boothNumber = 102,
                subject = "युवा पुस्तकालय",
                message = "मोहनगंज में प्रतियोगी परीक्षा तैयारी हेतु डिजिटल वाचनालय शुरू करने का सुझाव।",
                submittedAt = "12 Dec 2026",
                resolved = false
            )
        )
        saveGrievances(grievances)

        prefs.edit().putBoolean(KEY_SEEDED, true).apply()
    }
}

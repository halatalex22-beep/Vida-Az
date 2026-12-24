package com.vida.az.game

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class LifeStorage(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("vida_az_prefs", Context.MODE_PRIVATE)

    fun loadSettings(): LifeSettings = LifeSettings(
        isDark = prefs.getBoolean("is_dark", true),
        accentIndex = prefs.getInt("accent_idx", 0)
    )

    fun saveSettings(settings: LifeSettings) {
        prefs.edit()
            .putBoolean("is_dark", settings.isDark)
            .putInt("accent_idx", settings.accentIndex)
            .apply()
    }

    fun hasSavedLife(): Boolean = prefs.contains("life_state_json")

    fun saveLife(state: LifeState) {
        val root = JSONObject().apply {
            put("name", state.name)
            put("gender", state.gender.name)
            put("city", state.city)
            put("age", state.age)
            put("isAlive", state.isAlive)
            put("causeOfDeath", state.causeOfDeath)
            put("generation", state.generation)
            put("health", state.health)
            put("happiness", state.happiness)
            put("smarts", state.smarts)
            put("looks", state.looks)
            put("karma", state.karma)
            put("money", state.money)
            put("investedCdi", state.investedCdi)
            put("investedStocks", state.investedStocks)
            put("investedCrypto", state.investedCrypto)
            put("education", state.education.name)
            put("currentMajor", state.currentMajor?.name ?: "")
            put("collegeYearsDone", state.collegeYearsDone)
            put("completedMajor", state.completedMajor?.name ?: "")
            put("jobId", state.jobId ?: "")
            put("jobTitle", state.jobTitle ?: "")
            put("salary", state.salary)
            put("jobLevel", state.jobLevel)
            put("yearsInJob", state.yearsInJob)
            put("ownsBusiness", state.ownsBusiness)
            put("businessName", state.businessName ?: "")
            put("businessRevenue", state.businessRevenue)
            put("maxNetWorth", state.maxNetWorth)
            put("highestJobTitle", state.highestJobTitle)
            put("livesCompleted", state.livesCompleted)

            put("people", JSONArray().apply {
                state.people.forEach { p ->
                    put(JSONObject().apply {
                        put("id", p.id)
                        put("name", p.name)
                        put("relation", p.relation.name)
                        put("age", p.age)
                        put("closeness", p.closeness)
                        put("alive", p.alive)
                        put("gender", p.gender.name)
                    })
                }
            })

            put("assets", JSONArray().apply {
                state.assets.forEach { a ->
                    put(JSONObject().apply {
                        put("id", a.id)
                        put("name", a.name)
                        put("type", a.type.name)
                        put("value", a.value)
                        put("originalValue", a.originalValue)
                        put("annualMaintenance", a.annualMaintenance)
                        put("rentalIncome", a.rentalIncome)
                        put("isRented", a.isRented)
                    })
                }
            })

            put("logs", JSONArray().apply {
                state.logs.take(160).forEach { l ->
                    put(JSONObject().apply {
                        put("age", l.age)
                        put("text", l.text)
                        put("tag", l.tag.name)
                    })
                }
            })

            put("actionsDone", JSONArray().apply {
                state.actionsDoneThisYear.forEach { put(it) }
            })
        }
        prefs.edit().putString("life_state_json", root.toString()).apply()
    }

    fun loadLife(): LifeState? = runCatching {
        val raw = prefs.getString("life_state_json", null) ?: return null
        val r = JSONObject(raw)

        val people = mutableListOf<Person>()
        val pArr = r.optJSONArray("people")
        if (pArr != null) {
            for (i in 0 until pArr.length()) {
                val o = pArr.getJSONObject(i)
                people.add(
                    Person(
                        id = o.optString("id"),
                        name = o.optString("name"),
                        relation = runCatching { RelationType.valueOf(o.optString("relation")) }.getOrDefault(RelationType.AMIGO),
                        age = o.optInt("age", 20),
                        closeness = o.optInt("closeness", 50),
                        alive = o.optBoolean("alive", true),
                        gender = runCatching { Gender.valueOf(o.optString("gender")) }.getOrDefault(Gender.FEMININO)
                    )
                )
            }
        }

        val assets = mutableListOf<OwnedAsset>()
        val aArr = r.optJSONArray("assets")
        if (aArr != null) {
            for (i in 0 until aArr.length()) {
                val o = aArr.getJSONObject(i)
                assets.add(
                    OwnedAsset(
                        id = o.optString("id"),
                        name = o.optString("name"),
                        type = runCatching { AssetType.valueOf(o.optString("type")) }.getOrDefault(AssetType.IMOVEL),
                        value = o.optDouble("value", 0.0),
                        originalValue = o.optDouble("originalValue", 0.0),
                        annualMaintenance = o.optDouble("annualMaintenance", 0.0),
                        rentalIncome = o.optDouble("rentalIncome", 0.0),
                        isRented = o.optBoolean("isRented", false)
                    )
                )
            }
        }

        val logs = mutableListOf<LifeEventLog>()
        val lArr = r.optJSONArray("logs")
        if (lArr != null) {
            for (i in 0 until lArr.length()) {
                val o = lArr.getJSONObject(i)
                logs.add(
                    LifeEventLog(
                        age = o.optInt("age", 0),
                        text = o.optString("text"),
                        tag = runCatching { LogTag.valueOf(o.optString("tag")) }.getOrDefault(LogTag.GERAL)
                    )
                )
            }
        }

        val actionsDone = mutableSetOf<String>()
        val actArr = r.optJSONArray("actionsDone")
        if (actArr != null) {
            for (i in 0 until actArr.length()) actionsDone.add(actArr.optString(i))
        }

        LifeState(
            name = r.optString("name", "Alex"),
            gender = runCatching { Gender.valueOf(r.optString("gender")) }.getOrDefault(Gender.MASCULINO),
            city = r.optString("city", "São Paulo"),
            age = r.optInt("age", 0),
            isAlive = r.optBoolean("isAlive", true),
            causeOfDeath = r.optString("causeOfDeath", ""),
            generation = r.optInt("generation", 1),
            health = r.optInt("health", 80),
            happiness = r.optInt("happiness", 80),
            smarts = r.optInt("smarts", 70),
            looks = r.optInt("looks", 70),
            karma = r.optInt("karma", 60),
            money = r.optDouble("money", 0.0),
            investedCdi = r.optDouble("investedCdi", 0.0),
            investedStocks = r.optDouble("investedStocks", 0.0),
            investedCrypto = r.optDouble("investedCrypto", 0.0),
            education = runCatching { EducationLevel.valueOf(r.optString("education")) }.getOrDefault(EducationLevel.NENHUMA),
            currentMajor = r.optString("currentMajor").takeIf { it.isNotBlank() }?.let { runCatching { Major.valueOf(it) }.getOrNull() },
            collegeYearsDone = r.optInt("collegeYearsDone", 0),
            completedMajor = r.optString("completedMajor").takeIf { it.isNotBlank() }?.let { runCatching { Major.valueOf(it) }.getOrNull() },
            jobId = r.optString("jobId").takeIf { it.isNotBlank() },
            jobTitle = r.optString("jobTitle").takeIf { it.isNotBlank() },
            salary = r.optDouble("salary", 0.0),
            jobLevel = r.optInt("jobLevel", 0),
            yearsInJob = r.optInt("yearsInJob", 0),
            ownsBusiness = r.optBoolean("ownsBusiness", false),
            businessName = r.optString("businessName").takeIf { it.isNotBlank() },
            businessRevenue = r.optDouble("businessRevenue", 0.0),
            people = people,
            assets = assets,
            logs = logs,
            maxNetWorth = r.optDouble("maxNetWorth", 0.0),
            highestJobTitle = r.optString("highestJobTitle", ""),
            livesCompleted = r.optInt("livesCompleted", 0),
            actionsDoneThisYear = actionsDone
        )
    }.getOrNull()

    fun clearLife() {
        prefs.edit().remove("life_state_json").apply()
    }
}

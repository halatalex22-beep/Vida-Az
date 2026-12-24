package com.vida.az.game

import androidx.compose.ui.graphics.Color
import java.text.NumberFormat
import java.util.Locale

enum class GameTab(val label: String) {
    VIDA("Vida"),
    CARREIRA("Carreira"),
    RELACOES("Relações"),
    BENS("Bens"),
    ATIVIDADES("Ações")
}

enum class Gender(val label: String) {
    MASCULINO("Masculino"),
    FEMININO("Feminino"),
    NAO_BINARIO("Não-binário")
}

enum class EducationLevel(val label: String, val rank: Int) {
    NENHUMA("Primeira infância", 0),
    INFANTIL("Educação Infantil", 1),
    FUNDAMENTAL("Ensino Fundamental", 2),
    MEDIO("Ensino Médio", 3),
    UNIVERSITARIO("Cursando Faculdade", 4),
    GRADUADO("Ensino Superior Completo", 5)
}

enum class Major(val label: String, val annualTuition: Double) {
    COMPUTACAO("Ciência da Computação", 14_400.0),
    MEDICINA("Medicina", 48_000.0),
    DIREITO("Direito", 16_800.0),
    ADMINISTRACAO("Administração", 12_000.0),
    ENGENHARIA("Engenharia", 18_000.0),
    DESIGN("Design Digital", 13_200.0),
    ECONOMIA("Economia & Finanças", 15_600.0)
}

enum class RelationType(val label: String) {
    MAE("Mãe"),
    PAI("Pai"),
    IRMAO("Irmão(ã)"),
    AMIGO("Amigo(a)"),
    NAMORO("Namorado(a)"),
    CONJUGE("Cônjuge"),
    FILHO("Filho(a)")
}

enum class AssetType(val label: String) {
    IMOVEL("Imóvel"),
    VEICULO("Veículo")
}

enum class LogTag(val label: String, val color: Color) {
    GERAL("Vida", Color(0xFF38BDF8)),
    CARREIRA("Carreira", Color(0xFF818CF8)),
    AMOR("Relações", Color(0xFFF472B6)),
    DINHEIRO("Finanças", Color(0xFF34D399)),
    SAUDE("Saúde", Color(0xFFFB7185)),
    EVENTO("Decisão", Color(0xFFFBBF24)),
    MARCO("Marco", Color(0xFF2DD4BF))
}

data class CareerJob(
    val id: String,
    val title: String,
    val field: String,
    val baseAnnualSalary: Double,
    val minEdu: EducationLevel,
    val minSmarts: Int,
    val requiredMajor: Major? = null,
    val maxLevel: Int = 5
)

data class Person(
    val id: String,
    val name: String,
    val relation: RelationType,
    val age: Int,
    val closeness: Int,
    val alive: Boolean = true,
    val gender: Gender = Gender.FEMININO
)

data class OwnedAsset(
    val id: String,
    val name: String,
    val type: AssetType,
    val value: Double,
    val originalValue: Double,
    val annualMaintenance: Double,
    val rentalIncome: Double = 0.0,
    val isRented: Boolean = false
)

data class AssetOffer(
    val id: String,
    val name: String,
    val type: AssetType,
    val price: Double,
    val annualMaintenance: Double,
    val rentalIncome: Double = 0.0,
    val happinessBonus: Int = 6
)

data class LifeEventLog(
    val age: Int,
    val text: String,
    val tag: LogTag = LogTag.GERAL
)

data class ChoiceOutcome(
    val newState: LifeState,
    val feedback: String
)

data class ChoiceOption(
    val label: String,
    val hint: String = "",
    val apply: (LifeState) -> ChoiceOutcome
)

data class LifeEventModal(
    val title: String,
    val description: String,
    val badge: String,
    val badgeColor: Color,
    val choices: List<ChoiceOption>
)

data class LifeState(
    val name: String,
    val gender: Gender,
    val city: String,
    val age: Int = 0,
    val isAlive: Boolean = true,
    val causeOfDeath: String = "",
    val generation: Int = 1,
    val health: Int = 85,
    val happiness: Int = 85,
    val smarts: Int = 70,
    val looks: Int = 72,
    val karma: Int = 60,
    val money: Double = 0.0,
    val investedCdi: Double = 0.0,
    val investedStocks: Double = 0.0,
    val investedCrypto: Double = 0.0,
    val education: EducationLevel = EducationLevel.NENHUMA,
    val currentMajor: Major? = null,
    val collegeYearsDone: Int = 0,
    val completedMajor: Major? = null,
    val jobId: String? = null,
    val jobTitle: String? = null,
    val salary: Double = 0.0,
    val jobLevel: Int = 0,
    val yearsInJob: Int = 0,
    val ownsBusiness: Boolean = false,
    val businessName: String? = null,
    val businessRevenue: Double = 0.0,
    val people: List<Person> = emptyList(),
    val assets: List<OwnedAsset> = emptyList(),
    val logs: List<LifeEventLog> = emptyList(),
    val maxNetWorth: Double = 0.0,
    val highestJobTitle: String = "",
    val livesCompleted: Int = 0,
    val actionsDoneThisYear: Set<String> = emptySet()
) {
    val totalInvestments: Double
        get() = investedCdi + investedStocks + investedCrypto

    val totalAssetsValue: Double
        get() = assets.sumOf { it.value }

    val netWorth: Double
        get() = money + totalInvestments + totalAssetsValue

    val statusSubtitle: String
        get() = when {
            !isAlive -> "Legado · $age anos"
            ownsBusiness && businessName != null -> "CEO · $businessName"
            jobTitle != null -> "$jobTitle · Nível $jobLevel"
            currentMajor != null -> "Faculdade: ${currentMajor.label} (${collegeYearsDone}/4)"
            age in 4..17 -> education.label
            age < 4 -> "Bebê em $city"
            else -> "Em busca de oportunidades"
        }

    fun clampStats(): LifeState = copy(
        health = health.coerceIn(0, 100),
        happiness = happiness.coerceIn(0, 100),
        smarts = smarts.coerceIn(0, 100),
        looks = looks.coerceIn(0, 100),
        karma = karma.coerceIn(0, 100),
        maxNetWorth = maxOf(maxNetWorth, netWorth),
        highestJobTitle = when {
            ownsBusiness && businessName != null -> "CEO de $businessName"
            jobTitle != null && salary > 0 -> jobTitle
            else -> highestJobTitle
        }
    )

    fun addLog(text: String, tag: LogTag = LogTag.GERAL): LifeState =
        copy(logs = (listOf(LifeEventLog(age, text, tag)) + logs).take(220))
}

data class LifeSettings(
    val isDark: Boolean = true,
    val accentIndex: Int = 0
)

fun formatMoneyBRL(value: Double, compact: Boolean = false): String {
    if (compact) {
        val abs = kotlin.math.abs(value)
        val sign = if (value < 0) "-" else ""
        return when {
            abs >= 1_000_000_000 -> "${sign}R$ ${"%.2f".format(abs / 1_000_000_000)}B"
            abs >= 1_000_000 -> "${sign}R$ ${"%.2f".format(abs / 1_000_000)}M"
            abs >= 10_000 -> "${sign}R$ ${"%.1f".format(abs / 1_000)}k"
            else -> formatMoneyBRL(value, false)
        }
    }
    val nf = NumberFormat.getCurrencyInstance(Locale("pt", "BR"))
    return nf.format(value)
}

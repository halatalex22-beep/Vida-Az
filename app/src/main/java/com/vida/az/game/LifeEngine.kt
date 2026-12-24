package com.vida.az.game

import androidx.compose.ui.graphics.Color
import java.util.UUID
import kotlin.random.Random

object LifeEngine {

    val CITIES = listOf(
        "São Paulo", "Rio de Janeiro", "Curitiba", "Belo Horizonte",
        "Florianópolis", "Salvador", "Porto Alegre", "Recife", "Brasília"
    )

    private val MALE_NAMES = listOf(
        "Lucas", "Gabriel", "Rafael", "Matheus", "Pedro", "Enzo", "Thiago",
        "Bruno", "Felipe", "André", "Daniel", "Diego", "Henrique", "Caio", "Leonardo"
    )

    private val FEMALE_NAMES = listOf(
        "Mariana", "Beatriz", "Camila", "Larissa", "Isabela", "Sofia", "Julia",
        "Amanda", "Fernanda", "Carolina", "Letícia", "Gabriela", "Helena", "Clara", "Lívia"
    )

    private val LAST_NAMES = listOf(
        "Silva", "Santos", "Oliveira", "Souza", "Pereira", "Costa", "Rodrigues",
        "Almeida", "Nascimento", "Lima", "Araújo", "Fernandes", "Carvalho", "Mendes"
    )

    val CAREERS = listOf(
        CareerJob("barista", "Barista", "Atendimento", 24_000.0, EducationLevel.FUNDAMENTAL, 20),
        CareerJob("vendedor", "Vendedor(a) de Loja", "Comércio", 28_800.0, EducationLevel.MEDIO, 30),
        CareerJob("suporte", "Técnico de Suporte", "Tecnologia", 38_400.0, EducationLevel.MEDIO, 48),
        CareerJob("social", "Criador(a) de Conteúdo", "Mídia", 42_000.0, EducationLevel.MEDIO, 40),
        CareerJob("corretor", "Corretor(a) de Imóveis", "Vendas", 54_000.0, EducationLevel.MEDIO, 50),
        CareerJob("designer", "Designer UX/UI", "Design", 72_000.0, EducationLevel.GRADUADO, 60, Major.DESIGN),
        CareerJob("analista", "Analista Financeiro", "Finanças", 84_000.0, EducationLevel.GRADUADO, 68, Major.ECONOMIA),
        CareerJob("gestor", "Gerente de Projetos", "Gestão", 90_000.0, EducationLevel.GRADUADO, 65, Major.ADMINISTRACAO),
        CareerJob("dev", "Engenheiro(a) de Software", "Tecnologia", 120_000.0, EducationLevel.GRADUADO, 75, Major.COMPUTACAO),
        CareerJob("eng", "Engenheiro(a) Civil", "Engenharia", 108_000.0, EducationLevel.GRADUADO, 72, Major.ENGENHARIA),
        CareerJob("advogado", "Advogado(a)", "Jurídico", 114_000.0, EducationLevel.GRADUADO, 74, Major.DIREITO),
        CareerJob("medico", "Médico(a) Clínico", "Saúde", 180_000.0, EducationLevel.GRADUADO, 82, Major.MEDICINA),
        CareerJob("cirurgiao", "Médico(a) Cirurgião", "Saúde", 264_000.0, EducationLevel.GRADUADO, 90, Major.MEDICINA),
        CareerJob("executivo", "Diretor(a) Executivo", "Negócios", 220_000.0, EducationLevel.GRADUADO, 85, Major.ADMINISTRACAO)
    )

    val REAL_ESTATE_CATALOG = listOf(
        AssetOffer("kitnet", "Kitnet Urbana", AssetType.IMOVEL, 160_000.0, 4_200.0, 14_400.0, 6),
        AssetOffer("apto", "Apartamento 2 Quartos", AssetType.IMOVEL, 380_000.0, 8_400.0, 30_000.0, 10),
        AssetOffer("casa", "Casa de Condomínio", AssetType.IMOVEL, 850_000.0, 16_000.0, 62_000.0, 14),
        AssetOffer("cobertura", "Cobertura Duplex", AssetType.IMOVEL, 1_900_000.0, 32_000.0, 132_000.0, 18),
        AssetOffer("mansao", "Mansão à Beira-Mar", AssetType.IMOVEL, 4_800_000.0, 75_000.0, 300_000.0, 24)
    )

    val VEHICLE_CATALOG = listOf(
        AssetOffer("moto", "Moto 160cc", AssetType.VEICULO, 18_000.0, 1_600.0, 0.0, 5),
        AssetOffer("hatch", "Carro Popular", AssetType.VEICULO, 68_000.0, 4_800.0, 0.0, 8),
        AssetOffer("suv", "SUV Híbrido", AssetType.VEICULO, 185_000.0, 9_500.0, 0.0, 12),
        AssetOffer("esportivo", "Cupê Esportivo", AssetType.VEICULO, 540_000.0, 24_000.0, 0.0, 18),
        AssetOffer("iate", "Iate de Luxo", AssetType.VEICULO, 2_600_000.0, 90_000.0, 0.0, 25)
    )

    fun randomName(gender: Gender): String {
        val first = when (gender) {
            Gender.MASCULINO -> MALE_NAMES.random()
            Gender.FEMININO -> FEMALE_NAMES.random()
            Gender.NAO_BINARIO -> (MALE_NAMES + FEMALE_NAMES).random()
        }
        return "$first ${LAST_NAMES.random()}"
    }

    fun createNewLife(
        name: String,
        gender: Gender,
        city: String,
        generation: Int = 1,
        inheritedMoney: Double = 0.0,
        previousLives: Int = 0
    ): LifeState {
        val cleanName = name.trim().ifBlank { randomName(gender) }
        val surname = cleanName.substringAfterLast(" ", LAST_NAMES.random())
        val momAge = Random.nextInt(22, 36)
        val dadAge = Random.nextInt(24, 40)
        val people = mutableListOf(
            Person(UUID.randomUUID().toString(), "${FEMALE_NAMES.random()} $surname", RelationType.MAE, momAge, Random.nextInt(78, 96), true, Gender.FEMININO),
            Person(UUID.randomUUID().toString(), "${MALE_NAMES.random()} $surname", RelationType.PAI, dadAge, Random.nextInt(72, 94), true, Gender.MASCULINO)
        )
        if (Random.nextFloat() < 0.55f) {
            val sibGender = if (Random.nextBoolean()) Gender.MASCULINO else Gender.FEMININO
            val sibFirst = if (sibGender == Gender.MASCULINO) MALE_NAMES.random() else FEMALE_NAMES.random()
            people.add(
                Person(UUID.randomUUID().toString(), "$sibFirst $surname", RelationType.IRMAO, Random.nextInt(1, 7), Random.nextInt(60, 88), true, sibGender)
            )
        }

        val intro = if (inheritedMoney > 0) {
            "Você nasceu em $city (Geração $generation) herdando ${formatMoneyBRL(inheritedMoney)} da família!"
        } else {
            "Você nasceu em $city! Sua nova história começa agora."
        }

        return LifeState(
            name = cleanName,
            gender = gender,
            city = city,
            age = 0,
            isAlive = true,
            generation = generation,
            health = Random.nextInt(72, 98),
            happiness = Random.nextInt(72, 98),
            smarts = Random.nextInt(45, 92),
            looks = Random.nextInt(45, 94),
            karma = Random.nextInt(50, 75),
            money = inheritedMoney,
            people = people,
            logs = listOf(LifeEventLog(0, intro, LogTag.MARCO)),
            maxNetWorth = inheritedMoney,
            livesCompleted = previousLives
        )
    }

    fun advanceYear(current: LifeState): Pair<LifeState, LifeEventModal?> {
        if (!current.isAlive) return current to null
        var s = current.copy(
            age = current.age + 1,
            actionsDoneThisYear = emptySet()
        )

        // 1. Finanças anuais: salário, empresa, aluguéis, manutenção e investimentos
        var annualIncome = 0.0
        if (s.jobTitle != null && s.salary > 0) {
            val netSalary = s.salary * 0.82 // após impostos
            annualIncome += netSalary
            val nextYears = s.yearsInJob + 1
            // Promoção automática por mérito
            val career = CAREERS.firstOrNull { it.id == s.jobId }
            val canPromote = career != null && s.jobLevel < career.maxLevel && nextYears % 2 == 0 && s.smarts >= 55
            s = if (canPromote) {
                val newSalary = s.salary * 1.16
                s.copy(yearsInJob = nextYears, jobLevel = s.jobLevel + 1, salary = newSalary, happiness = s.happiness + 5)
                    .addLog("Promoção no trabalho! Agora Nível ${s.jobLevel + 1} ganhando ${formatMoneyBRL(newSalary)}/ano.", LogTag.CARREIRA)
            } else {
                s.copy(yearsInJob = nextYears)
            }
        }
        if (s.ownsBusiness && s.businessRevenue > 0) {
            val growth = Random.nextDouble(0.88, 1.24)
            val newRev = (s.businessRevenue * growth).coerceIn(25_000.0, 4_500_000.0)
            val profit = newRev * 0.42
            annualIncome += profit
            s = s.copy(businessRevenue = newRev)
        }

        // Bens: valorização/depreciação, aluguel e manutenção
        var rentalTotal = 0.0
        var maintenanceTotal = 0.0
        val updatedAssets = s.assets.map { asset ->
            if (asset.isRented) rentalTotal += asset.rentalIncome
            maintenanceTotal += asset.annualMaintenance
            val factor = if (asset.type == AssetType.IMOVEL) Random.nextDouble(1.03, 1.09) else Random.nextDouble(0.88, 0.94)
            asset.copy(value = (asset.value * factor).coerceAtLeast(2_000.0))
        }
        s = s.copy(assets = updatedAssets)

        // Custo de vida básico a partir dos 18 anos
        val livingCost = if (s.age >= 18) 16_000.0 + (s.people.count { it.relation == RelationType.FILHO && it.age < 18 && it.alive } * 7_500.0) else 0.0
        val netCashFlow = annualIncome + rentalTotal - maintenanceTotal - livingCost

        // Rendimento dos investimentos
        val newCdi = if (s.investedCdi > 0) s.investedCdi * Random.nextDouble(1.09, 1.13) else 0.0
        val newStocks = if (s.investedStocks > 0) s.investedStocks * Random.nextDouble(0.84, 1.28) else 0.0
        val newCrypto = if (s.investedCrypto > 0) s.investedCrypto * Random.nextDouble(0.62, 1.72) else 0.0

        s = s.copy(
            money = s.money + netCashFlow,
            investedCdi = newCdi,
            investedStocks = newStocks,
            investedCrypto = newCrypto
        )

        // Mensalidade da faculdade (se não tiver bolsa)
        if (s.currentMajor != null) {
            val done = s.collegeYearsDone + 1
            if (done >= 4) {
                val maj = s.currentMajor
                s = s.copy(
                    education = EducationLevel.GRADUADO,
                    completedMajor = maj,
                    currentMajor = null,
                    collegeYearsDone = 4,
                    smarts = s.smarts + 10,
                    happiness = s.happiness + 10
                ).addLog("Você se formou em ${maj.label}! Novas carreiras foram desbloqueadas.", LogTag.MARCO)
            } else {
                s = s.copy(collegeYearsDone = done, smarts = s.smarts + 3)
            }
        }

        // 2. Progressão escolar automática
        when (s.age) {
            4 -> s = s.copy(education = EducationLevel.INFANTIL)
                .addLog("Você começou na Educação Infantil.", LogTag.MARCO)
            6 -> s = s.copy(education = EducationLevel.FUNDAMENTAL)
                .addLog("Você entrou no Ensino Fundamental!", LogTag.MARCO)
            15 -> s = s.copy(education = EducationLevel.MEDIO)
                .addLog("Você iniciou o Ensino Médio!", LogTag.MARCO)
            18 -> s = s.copy(happiness = s.happiness + 6)
                .addLog("Você completou 18 anos e concluiu o Ensino Médio! Já pode trabalhar ou fazer faculdade.", LogTag.MARCO)
        }

        // 3. Envelhecimento de pessoas e eventos familiares
        val agedPeople = s.people.map { p ->
            if (!p.alive) p
            else {
                val nextAge = p.age + 1
                val dieChance = when {
                    nextAge >= 92 -> 0.35f
                    nextAge >= 82 -> 0.14f
                    nextAge >= 72 -> 0.04f
                    else -> 0.002f
                }
                if (Random.nextFloat() < dieChance) {
                    s = s.copy(happiness = s.happiness - 18)
                        .addLog("${p.name} (${p.relation.label}) faleceu aos $nextAge anos.", LogTag.AMOR)
                    p.copy(age = nextAge, alive = false)
                } else {
                    p.copy(age = nextAge, closeness = (p.closeness - Random.nextInt(0, 3)).coerceIn(0, 100))
                }
            }
        }
        s = s.copy(people = agedPeople)

        // 4. Saúde natural com a idade
        val healthDelta = when {
            s.age >= 75 -> -Random.nextInt(4, 11)
            s.age >= 60 -> -Random.nextInt(2, 6)
            s.age >= 40 -> -Random.nextInt(0, 3)
            else -> Random.nextInt(-1, 2)
        }
        s = s.copy(health = s.health + healthDelta).clampStats()

        // 5. Checagem de morte
        val naturalDeathChance = when {
            s.health <= 0 -> 1.0f
            s.age >= 100 -> 0.55f
            s.age >= 90 -> 0.22f
            s.age >= 80 && s.health < 35 -> 0.16f
            else -> 0f
        }
        if (Random.nextFloat() < naturalDeathChance) {
            val cause = if (s.health <= 0) "Complicações de saúde" else "Causas naturais"
            s = s.copy(
                isAlive = false,
                causeOfDeath = cause,
                livesCompleted = s.livesCompleted + 1
            ).addLog("Fim da jornada aos ${s.age} anos ($cause).", LogTag.MARCO)
            return s to null
        }

        // 6. Dispara evento interativo aleatório (80% de chance a partir dos 3 anos)
        val modal = if (s.age >= 3 && Random.nextFloat() < 0.82f) {
            generateEventForAge(s)
        } else {
            s = s.addLog("Um ano tranquilo em ${s.city}.", LogTag.GERAL)
            null
        }

        return s.clampStats() to modal
    }

    private fun generateEventForAge(s: LifeState): LifeEventModal {
        val pool = mutableListOf<LifeEventModal>()

        // Infância (3..12)
        if (s.age in 3..12) {
            pool += LifeEventModal(
                title = "Feira de Ciências da Escola",
                description = "Sua turma vai apresentar um projeto de ciências e você precisa escolher como participar.",
                badge = "INFÂNCIA",
                badgeColor = Color(0xFF38BDF8),
                choices = listOf(
                    ChoiceOption("Montar um vulcão caprichado", "+Inteligência, +Felicidade") { st ->
                        val next = st.copy(smarts = st.smarts + 7, happiness = st.happiness + 5).clampStats()
                            .addLog("Seu vulcão na feira de ciências fez o maior sucesso!", LogTag.EVENTO)
                        ChoiceOutcome(next, "A professora elogiou muito seu projeto!")
                    },
                    ChoiceOption("Brincar no pátio com amigos", "+Felicidade, +Saúde") { st ->
                        val next = st.copy(happiness = st.happiness + 9, health = st.health + 4).clampStats()
                            .addLog("Você passou a tarde brincando com seus amigos.", LogTag.EVENTO)
                        ChoiceOutcome(next, "Tarde inesquecível com a turma!")
                    },
                    ChoiceOption("Ajudar um colega tímido", "+Karma, +Inteligência") { st ->
                        val next = st.copy(karma = st.karma + 9, smarts = st.smarts + 4).clampStats()
                            .addLog("Você ajudou um colega na feira de ciências.", LogTag.AMOR)
                        ChoiceOutcome(next, "Você ganhou um grande amigo e +Karma!")
                    }
                )
            )
            pool += LifeEventModal(
                title = "Presente de Aniversário",
                description = "Seus pais perguntaram o que você mais quer ganhar neste ano.",
                badge = "FAMÍLIA",
                badgeColor = Color(0xFF34D399),
                choices = listOf(
                    ChoiceOption("Uma bicicleta nova", "+Saúde, +Felicidade") { st ->
                        val next = st.copy(health = st.health + 8, happiness = st.happiness + 8).clampStats()
                            .addLog("Ganhou uma bicicleta nova de aniversário!", LogTag.SAUDE)
                        ChoiceOutcome(next, "Você pedalou o ano inteiro!")
                    },
                    ChoiceOption("Kit de livros e quebra-cabeças", "+Inteligência") { st ->
                        val next = st.copy(smarts = st.smarts + 10, happiness = st.happiness + 4).clampStats()
                            .addLog("Mergulhou em livros e desafios lógicos.", LogTag.EVENTO)
                        ChoiceOutcome(next, "Sua mente ficou afiadíssima!")
                    },
                    ChoiceOption("Guardar R$ 500 no cofrinho", "+R$ 500") { st ->
                        val next = st.copy(money = st.money + 500.0, smarts = st.smarts + 3).clampStats()
                            .addLog("Guardou R$ 500 de presente no cofrinho.", LogTag.DINHEIRO)
                        ChoiceOutcome(next, "Começando a poupar desde cedo!")
                    }
                )
            )
        }

        // Adolescência (13..17)
        if (s.age in 13..17) {
            pool += LifeEventModal(
                title = "Oportunidade de Jovem Aprendiz",
                description = "Uma empresa local abriu vaga de meio período para adolescentes organizados.",
                badge = "ADOLESCÊNCIA",
                badgeColor = Color(0xFF818CF8),
                choices = listOf(
                    ChoiceOption("Aceitar e trabalhar meio período", "+R$ 6.000, +Inteligência") { st ->
                        val next = st.copy(money = st.money + 6_000.0, smarts = st.smarts + 5, happiness = st.happiness - 3).clampStats()
                            .addLog("Trabalhou como jovem aprendiz e juntou R$ 6.000.", LogTag.CARREIRA)
                        ChoiceOutcome(next, "Primeiro dinheiro conquistado com esforço!")
                    },
                    ChoiceOption("Focar 100% nos estudos e vestibular", "+10 Inteligência") { st ->
                        val next = st.copy(smarts = st.smarts + 10, happiness = st.happiness - 2).clampStats()
                            .addLog("Dedicou o ano inteiro aos estudos preparatórios.", LogTag.CARREIRA)
                        ChoiceOutcome(next, "Suas notas dispararam!")
                    },
                    ChoiceOption("Curtir com a galera e treinar esporte", "+Saúde, +Felicidade, +Aparência") { st ->
                        val next = st.copy(health = st.health + 7, happiness = st.happiness + 9, looks = st.looks + 5).clampStats()
                            .addLog("Viveu um ano leve praticando esportes com amigos.", LogTag.SAUDE)
                        ChoiceOutcome(next, "Energia e autoestima lá em cima!")
                    }
                )
            )
            pool += LifeEventModal(
                title = "Festa de Formatura da Turma",
                description = "O pessoal organizou uma viagem de fim de ano, mas custa caro.",
                badge = "SOCIAL",
                badgeColor = Color(0xFFF472B6),
                choices = listOf(
                    ChoiceOption("Ir à festa e aproveitar tudo", "+12 Felicidade, +4 Aparência") { st ->
                        val next = st.copy(happiness = st.happiness + 12, looks = st.looks + 4).clampStats()
                            .addLog("Curtiu muito a festa da escola com a turma!", LogTag.AMOR)
                        ChoiceOutcome(next, "Memórias para a vida toda!")
                    },
                    ChoiceOption("Fazer um curso intensivo de tecnologia", "+9 Inteligência, +R$ 1.200") { st ->
                        val next = st.copy(smarts = st.smarts + 9, money = st.money + 1_200.0).clampStats()
                            .addLog("Fez um curso de programação e já pegou um freela!", LogTag.CARREIRA)
                        ChoiceOutcome(next, "Você já está saindo na frente!")
                    }
                )
            )
        }

        // Vida Adulta (18+)
        if (s.age >= 18) {
            pool += LifeEventModal(
                title = "Convite para Projeto Paralelo",
                description = "Um ex-colega te chamou para desenvolver um aplicativo nos fins de semana.",
                badge = "OPORTUNIDADE",
                badgeColor = Color(0xFF34D399),
                choices = listOf(
                    ChoiceOption("Entrar no projeto com tudo", "Chance alta de ganhar R$ 18k–45k") { st ->
                        val success = Random.nextFloat() < (0.45f + st.smarts / 250f)
                        if (success) {
                            val gain = Random.nextInt(18, 46) * 1_000.0
                            val next = st.copy(money = st.money + gain, smarts = st.smarts + 4, happiness = st.happiness + 8).clampStats()
                                .addLog("O projeto paralelo bombou e rendeu ${formatMoneyBRL(gain)}!", LogTag.DINHEIRO)
                            ChoiceOutcome(next, "Sucesso! Você faturou ${formatMoneyBRL(gain)}!")
                        } else {
                            val next = st.copy(smarts = st.smarts + 5, happiness = st.happiness - 4).clampStats()
                                .addLog("O projeto paralelo não decolou, mas trouxe muita experiência.", LogTag.CARREIRA)
                            ChoiceOutcome(next, "Não deu lucro desta vez, mas você aprendeu muito.")
                        }
                    },
                    ChoiceOption("Recusar e descansar nos fins de semana", "+Saúde, +Felicidade") { st ->
                        val next = st.copy(health = st.health + 6, happiness = st.happiness + 6).clampStats()
                            .addLog("Priorizou descanso e qualidade de vida.", LogTag.SAUDE)
                        ChoiceOutcome(next, "Equilíbrio faz toda a diferença.")
                    }
                )
            )

            pool += LifeEventModal(
                title = "Oportunidade na Bolsa",
                description = "Uma startup brasileira de energia limpa está abrindo capital hoje.",
                badge = "FINANÇAS",
                badgeColor = Color(0xFFFBBF24),
                choices = listOf(
                    ChoiceOption("Investir R$ 10.000", "Pode dobrar ou cair 40%") { st ->
                        if (st.money < 10_000.0) {
                            ChoiceOutcome(st.addLog("Você não tinha R$ 10.000 disponíveis para investir na startup.", LogTag.DINHEIRO), "Saldo insuficiente (precisa de R$ 10.000).")
                        } else {
                            val win = Random.nextFloat() < 0.58f
                            val delta = if (win) 14_000.0 else -4_000.0
                            val next = st.copy(money = st.money + delta, happiness = st.happiness + if (win) 9 else -6).clampStats()
                                .addLog(
                                    if (win) "A startup disparou! Lucro líquido de ${formatMoneyBRL(delta)}."
                                    else "A ação caiu e você perdeu ${formatMoneyBRL(-delta)}.",
                                    LogTag.DINHEIRO
                                )
                            ChoiceOutcome(next, if (win) "Lucrou ${formatMoneyBRL(delta)}!" else "Prejuízo de ${formatMoneyBRL(-delta)}.")
                        }
                    },
                    ChoiceOption("Manter o dinheiro seguro", "Sem risco") { st ->
                        val next = st.copy(smarts = st.smarts + 2).clampStats()
                            .addLog("Preferiu cautela e ficou fora do IPO.", LogTag.DINHEIRO)
                        ChoiceOutcome(next, "Decisão conservadora e segura.")
                    }
                )
            )

            pool += LifeEventModal(
                title = "Carteira Encontrada na Rua",
                description = "Você achou uma carteira com R$ 1.800 em dinheiro e os documentos do dono.",
                badge = "DILEMA",
                badgeColor = Color(0xFFA78BFA),
                choices = listOf(
                    ChoiceOption("Devolver intacta ao dono", "+14 Karma, possível recompensa") { st ->
                        val reward = if (Random.nextFloat() < 0.6f) 400.0 else 0.0
                        val next = st.copy(money = st.money + reward, karma = st.karma + 14, happiness = st.happiness + 8).clampStats()
                            .addLog(
                                if (reward > 0) "Devolveu a carteira e ganhou R$ 400 de gratidão!"
                                else "Devolveu a carteira ao dono e saiu com a consciência leve.",
                                LogTag.EVENTO
                            )
                        ChoiceOutcome(next, if (reward > 0) "Você ganhou R$ 400 e +14 Karma!" else "Excelente atitude! +14 Karma.")
                    },
                    ChoiceOption("Ficar com o dinheiro", "+R$ 1.800, -18 Karma") { st ->
                        val next = st.copy(money = st.money + 1_800.0, karma = st.karma - 18).clampStats()
                            .addLog("Ficou com R$ 1.800 de uma carteira encontrada.", LogTag.DINHEIRO)
                        ChoiceOutcome(next, "Você ganhou R$ 1.800, mas seu Karma caiu.")
                    }
                )
            )

            pool += LifeEventModal(
                title = "Check-up de Saúde",
                description = "Você sente um cansaço acumulado nos últimos meses e precisa decidir o que fazer.",
                badge = "SAÚDE",
                badgeColor = Color(0xFFFB7185),
                choices = listOf(
                    ChoiceOption("Fazer exames e mudar alimentação (-R$ 800)", "+12 Saúde, +5 Aparência") { st ->
                        val cost = if (st.money >= 800.0) 800.0 else 0.0
                        val next = st.copy(money = st.money - cost, health = st.health + 12, looks = st.looks + 5, happiness = st.happiness + 4).clampStats()
                            .addLog("Fez check-up completo e adotou hábitos mais saudáveis.", LogTag.SAUDE)
                        ChoiceOutcome(next, "Sua saúde deu um salto!")
                    },
                    ChoiceOption("Ignorar e continuar no ritmo", "-8 Saúde") { st ->
                        val next = st.copy(health = st.health - 8).clampStats()
                            .addLog("Ignorou o cansaço e a saúde sentiu o impacto.", LogTag.SAUDE)
                        ChoiceOutcome(next, "Cuidado: sua saúde caiu um pouco.")
                    }
                )
            )

            pool += LifeEventModal(
                title = "Viagem Inesperada",
                description = "Surgiu uma promoção relâmpago para passar 10 dias na Europa por R$ 5.500.",
                badge = "VIAGEM",
                badgeColor = Color(0xFF2DD4BF),
                choices = listOf(
                    ChoiceOption("Arrumar as malas (-R$ 5.500)", "+16 Felicidade, +5 Inteligência") { st ->
                        if (st.money < 5_500.0) {
                            ChoiceOutcome(st.addLog("Quis viajar para a Europa, mas faltou saldo.", LogTag.GERAL), "Você precisa de R$ 5.500 para essa viagem.")
                        } else {
                            val next = st.copy(money = st.money - 5_500.0, happiness = st.happiness + 16, smarts = st.smarts + 5).clampStats()
                                .addLog("Fez uma viagem inesquecível pela Europa!", LogTag.MARCO)
                            ChoiceOutcome(next, "Viagem incrível! Felicidade lá no topo.")
                        }
                    },
                    ChoiceOption("Fazer um passeio local gratuito", "+6 Felicidade") { st ->
                        val next = st.copy(happiness = st.happiness + 6, health = st.health + 3).clampStats()
                            .addLog("Aproveitou um fim de semana na natureza perto de ${st.city}.", LogTag.GERAL)
                        ChoiceOutcome(next, "Recarregou as energias sem gastar nada!")
                    }
                )
            )
        }

        return pool.random()
    }

    // =====================================================================
    // AÇÕES DO JOGADOR
    // =====================================================================

    fun enrollCollege(state: LifeState, major: Major): Pair<LifeState, String> {
        if (state.age < 18) return state to "Você precisa ter pelo menos 18 anos."
        if (state.currentMajor != null) return state to "Você já está cursando ${state.currentMajor.label}."
        val hasScholarship = state.smarts >= 80
        val cost = if (hasScholarship) 0.0 else major.annualTuition
        if (!hasScholarship && state.money < cost) {
            return state to "Precisa de ${formatMoneyBRL(cost)} (ou Inteligência ≥ 80 para bolsa 100%)."
        }
        val next = state.copy(
            money = state.money - cost,
            education = EducationLevel.UNIVERSITARIO,
            currentMajor = major,
            collegeYearsDone = 0,
            happiness = state.happiness + 6
        ).clampStats().addLog(
            if (hasScholarship) "Conquistou bolsa 100% em ${major.label}!"
            else "Matriculou-se em ${major.label} (${formatMoneyBRL(cost)}).",
            LogTag.CARREIRA
        )
        return next to if (hasScholarship) "Bolsa 100% aprovada em ${major.label}!" else "Matrícula confirmada!"
    }

    fun applyForJob(state: LifeState, job: CareerJob): Pair<LifeState, String> {
        if (state.age < 16) return state to "Você precisa ter pelo menos 16 anos para trabalhar."
        if (state.education.rank < job.minEdu.rank) {
            return state to "Requer ${job.minEdu.label}."
        }
        if (job.requiredMajor != null && state.completedMajor != job.requiredMajor) {
            return state to "Requer graduação em ${job.requiredMajor.label}."
        }
        if (state.smarts < job.minSmarts) {
            return state to "Requer Inteligência ≥ ${job.minSmarts} (você tem ${state.smarts})."
        }
        val next = state.copy(
            jobId = job.id,
            jobTitle = job.title,
            salary = job.baseAnnualSalary,
            jobLevel = 1,
            yearsInJob = 0,
            happiness = state.happiness + 5
        ).clampStats().addLog(
            "Contratado(a) como ${job.title} com salário de ${formatMoneyBRL(job.baseAnnualSalary)}/ano!",
            LogTag.CARREIRA
        )
        return next to "Parabéns! Novo emprego: ${job.title}."
    }

    fun workHarder(state: LifeState): Pair<LifeState, String> {
        if (state.jobTitle == null) return state to "Você não está empregado no momento."
        if ("work_hard" in state.actionsDoneThisYear) return state to "Você já fez hora extra este ano."
        val bonus = state.salary * 0.08
        val next = state.copy(
            money = state.money + bonus,
            smarts = state.smarts + 3,
            health = state.health - 4,
            happiness = state.happiness - 2,
            actionsDoneThisYear = state.actionsDoneThisYear + "work_hard"
        ).clampStats().addLog("Trabalhou duro e recebeu bônus de ${formatMoneyBRL(bonus)}.", LogTag.CARREIRA)
        return next to "Bônus de ${formatMoneyBRL(bonus)} recebido!"
    }

    fun askForRaise(state: LifeState): Pair<LifeState, String> {
        if (state.jobTitle == null) return state to "Você não tem um emprego ativo."
        if ("raise" in state.actionsDoneThisYear) return state to "Você já pediu aumento este ano."
        val chance = 0.35f + (state.smarts / 250f) + (state.yearsInJob * 0.05f)
        val approved = Random.nextFloat() < chance.coerceAtMost(0.85f)
        return if (approved) {
            val newSal = state.salary * 1.12
            val next = state.copy(
                salary = newSal,
                happiness = state.happiness + 6,
                actionsDoneThisYear = state.actionsDoneThisYear + "raise"
            ).clampStats().addLog("Conseguiu aumento de 12%! Novo salário: ${formatMoneyBRL(newSal)}/ano.", LogTag.CARREIRA)
            next to "Aumento aprovado! +12% no salário."
        } else {
            val next = state.copy(
                happiness = state.happiness - 3,
                actionsDoneThisYear = state.actionsDoneThisYear + "raise"
            ).clampStats().addLog("Pediu aumento no trabalho, mas foi recusado este ano.", LogTag.CARREIRA)
            next to "O chefe recusou o aumento este ano."
        }
    }

    fun startBusiness(state: LifeState, name: String): Pair<LifeState, String> {
        if (state.age < 18) return state to "Precisa ter 18+ anos para abrir empresa."
        if (state.ownsBusiness) return state to "Você já tem a empresa ${state.businessName}."
        val capital = 50_000.0
        if (state.money < capital) return state to "Precisa de ${formatMoneyBRL(capital)} de capital inicial."
        val clean = name.trim().ifBlank { "Az Ventures" }
        val next = state.copy(
            money = state.money - capital,
            ownsBusiness = true,
            businessName = clean,
            businessRevenue = 95_000.0,
            happiness = state.happiness + 10
        ).clampStats().addLog("Fundou a empresa \"$clean\" com capital inicial de R$ 50.000!", LogTag.MARCO)
        return next to "Empresa \"$clean\" fundada com sucesso!"
    }

    fun performActivity(state: LifeState, activityId: String): Pair<LifeState, String> {
        if (activityId in state.actionsDoneThisYear) {
            return state to "Você já fez essa atividade este ano. Avance +1 ano!"
        }
        val marked = state.copy(actionsDoneThisYear = state.actionsDoneThisYear + activityId)
        return when (activityId) {
            "gym" -> {
                val cost = if (state.age >= 18) 1_200.0 else 0.0
                if (state.money < cost) return state to "Precisa de ${formatMoneyBRL(cost)}."
                marked.copy(money = state.money - cost, health = state.health + 8, looks = state.looks + 5, happiness = state.happiness + 3)
                    .clampStats().addLog("Treinou firme na academia.", LogTag.SAUDE) to "+8 Saúde, +5 Aparência!"
            }
            "read" -> marked.copy(smarts = state.smarts + 7, happiness = state.happiness + 2)
                .clampStats().addLog("Leu livros incríveis e expandiu seus conhecimentos.", LogTag.GERAL) to "+7 Inteligência!"
            "meditate" -> marked.copy(happiness = state.happiness + 8, health = state.health + 4, karma = state.karma + 3)
                .clampStats().addLog("Praticou meditação e mindfulness.", LogTag.SAUDE) to "+8 Felicidade, +4 Saúde!"
            "doctor" -> {
                val cost = if (state.age >= 18) 900.0 else 0.0
                if (state.money < cost) return state to "Precisa de ${formatMoneyBRL(cost)}."
                marked.copy(money = state.money - cost, health = state.health + 14)
                    .clampStats().addLog("Foi ao médico fazer exames e cuidou da saúde.", LogTag.SAUDE) to "+14 Saúde!"
            }
            "style" -> {
                val cost = if (state.age >= 18) 1_500.0 else 0.0
                if (state.money < cost) return state to "Precisa de ${formatMoneyBRL(cost)}."
                marked.copy(money = state.money - cost, looks = state.looks + 10, happiness = state.happiness + 6)
                    .clampStats().addLog("Renovou o visual e o guarda-roupa!", LogTag.GERAL) to "+10 Aparência, +6 Felicidade!"
            }
            "charity" -> {
                val cost = 2_000.0
                if (state.money < cost) return state to "Precisa de ${formatMoneyBRL(cost)} para doar."
                marked.copy(money = state.money - cost, karma = state.karma + 15, happiness = state.happiness + 9)
                    .clampStats().addLog("Doou R$ 2.000 para projetos sociais.", LogTag.EVENTO) to "+15 Karma, +9 Felicidade!"
            }
            "lottery" -> {
                if (state.age < 18) return state to "Apenas para maiores de 18 anos."
                if (state.money < 50.0) return state to "Precisa de R$ 50 para apostar."
                val roll = Random.nextFloat()
                when {
                    roll < 0.015f -> {
                        val prize = 2_500_000.0
                        marked.copy(money = state.money - 50.0 + prize, happiness = 100)
                            .clampStats().addLog("GANHOU NA LOTERIA! Prêmio de ${formatMoneyBRL(prize)}!", LogTag.MARCO) to "JACKPOT!! Você ganhou ${formatMoneyBRL(prize)}!!"
                    }
                    roll < 0.14f -> {
                        val prize = 2_500.0
                        marked.copy(money = state.money - 50.0 + prize, happiness = state.happiness + 8)
                            .clampStats().addLog("Acertou a quadra na loteria e levou R$ 2.500!", LogTag.DINHEIRO) to "Você ganhou R$ 2.500 na loteria!"
                    }
                    else -> {
                        marked.copy(money = state.money - 50.0)
                            .clampStats().addLog("Jogou na loteria, mas não foi dessa vez.", LogTag.DINHEIRO) to "Não foi premiado desta vez."
                    }
                }
            }
            else -> state to "Atividade indisponível."
        }
    }

    fun interactPerson(state: LifeState, personId: String, action: String): Pair<LifeState, String> {
        val person = state.people.firstOrNull { it.id == personId && it.alive }
            ?: return state to "Pessoa não encontrada."
        val key = "p_${personId}_$action"
        if (key in state.actionsDoneThisYear) return state to "Você já interagiu assim com ${person.name} este ano."

        return when (action) {
            "talk" -> {
                val updated = state.people.map {
                    if (it.id == personId) it.copy(closeness = (it.closeness + Random.nextInt(6, 13)).coerceAtMost(100)) else it
                }
                state.copy(
                    people = updated,
                    happiness = state.happiness + 4,
                    actionsDoneThisYear = state.actionsDoneThisYear + key
                ).clampStats().addLog("Teve uma ótima conversa com ${person.name}.", LogTag.AMOR) to "Afinidade com ${person.name} aumentou!"
            }
            "gift" -> {
                val cost = 500.0
                if (state.money < cost) return state to "Precisa de R$ 500 para o presente."
                val updated = state.people.map {
                    if (it.id == personId) it.copy(closeness = (it.closeness + 18).coerceAtMost(100)) else it
                }
                state.copy(
                    money = state.money - cost,
                    people = updated,
                    happiness = state.happiness + 6,
                    karma = state.karma + 3,
                    actionsDoneThisYear = state.actionsDoneThisYear + key
                ).clampStats().addLog("Presenteou ${person.name} com algo especial.", LogTag.AMOR) to "${person.name} adorou o presente! (+18)"
            }
            "date" -> {
                if (state.age < 15) return state to "Espere completar 15 anos."
                if (state.people.any { it.alive && (it.relation == RelationType.NAMORO || it.relation == RelationType.CONJUGE) }) {
                    return state to "Você já está em um relacionamento."
                }
                if (person.closeness < 60) return state to "Aumente a afinidade para 60+ primeiro."
                val updated = state.people.map {
                    if (it.id == personId) it.copy(relation = RelationType.NAMORO, closeness = (it.closeness + 10).coerceAtMost(100)) else it
                }
                state.copy(people = updated, happiness = state.happiness + 12)
                    .clampStats().addLog("Começou a namorar ${person.name}!", LogTag.MARCO) to "Vocês estão namorando!"
            }
            "marry" -> {
                if (state.age < 18) return state to "Precisa ter 18+ anos para casar."
                if (person.closeness < 80) return state to "Precisa de afinidade 80+ para casar."
                val updated = state.people.map {
                    if (it.id == personId) it.copy(relation = RelationType.CONJUGE, closeness = 100) else it
                }
                state.copy(people = updated, happiness = state.happiness + 18)
                    .clampStats().addLog("Casou-se com ${person.name} em uma cerimônia linda!", LogTag.MARCO) to "Parabéns pelo casamento!"
            }
            "child" -> {
                if (state.age < 18) return state to "Precisa ter 18+ anos."
                val childGender = if (Random.nextBoolean()) Gender.MASCULINO else Gender.FEMININO
                val surname = state.name.substringAfterLast(" ", LAST_NAMES.random())
                val childName = "${if (childGender == Gender.MASCULINO) MALE_NAMES.random() else FEMALE_NAMES.random()} $surname"
                val baby = Person(UUID.randomUUID().toString(), childName, RelationType.FILHO, 0, 95, true, childGender)
                state.copy(
                    people = state.people + baby,
                    happiness = state.happiness + 16,
                    actionsDoneThisYear = state.actionsDoneThisYear + key
                ).clampStats().addLog("Nasceu seu(sua) filho(a) $childName!", LogTag.MARCO) to "Bem-vindo(a) ao mundo, $childName!"
            }
            "breakup" -> {
                val updated = state.people.map {
                    if (it.id == personId) it.copy(relation = RelationType.AMIGO, closeness = 25) else it
                }
                state.copy(people = updated, happiness = state.happiness - 10)
                    .clampStats().addLog("Terminou o relacionamento com ${person.name}.", LogTag.AMOR) to "Relacionamento encerrado."
            }
            else -> state to ""
        }
    }

    fun meetNewPerson(state: LifeState): Pair<LifeState, String> {
        if ("meet" in state.actionsDoneThisYear) return state to "Você já conheceu alguém novo este ano."
        val g = if (Random.nextBoolean()) Gender.FEMININO else Gender.MASCULINO
        val pAge = (state.age + Random.nextInt(-3, 4)).coerceAtLeast(3)
        val newP = Person(
            id = UUID.randomUUID().toString(),
            name = randomName(g),
            relation = RelationType.AMIGO,
            age = pAge,
            closeness = Random.nextInt(45, 72),
            alive = true,
            gender = g
        )
        val next = state.copy(
            people = state.people + newP,
            happiness = state.happiness + 5,
            actionsDoneThisYear = state.actionsDoneThisYear + "meet"
        ).clampStats().addLog("Fez amizade com ${newP.name} ($pAge anos).", LogTag.AMOR)
        return next to "Você conheceu ${newP.name}!"
    }

    fun buyAsset(state: LifeState, offer: AssetOffer): Pair<LifeState, String> {
        if (state.age < 18) return state to "Precisa ter 18+ anos para comprar bens."
        if (state.money < offer.price) return state to "Saldo insuficiente (precisa de ${formatMoneyBRL(offer.price)})."
        val owned = OwnedAsset(
            id = UUID.randomUUID().toString(),
            name = offer.name,
            type = offer.type,
            value = offer.price,
            originalValue = offer.price,
            annualMaintenance = offer.annualMaintenance,
            rentalIncome = offer.rentalIncome,
            isRented = false
        )
        val next = state.copy(
            money = state.money - offer.price,
            assets = state.assets + owned,
            happiness = state.happiness + offer.happinessBonus
        ).clampStats().addLog("Comprou ${offer.name} por ${formatMoneyBRL(offer.price)}!", LogTag.DINHEIRO)
        return next to "${offer.name} adicionado ao seu patrimônio!"
    }

    fun toggleRentAsset(state: LifeState, assetId: String): Pair<LifeState, String> {
        val asset = state.assets.firstOrNull { it.id == assetId } ?: return state to "Bem não encontrado."
        if (asset.type != AssetType.IMOVEL) return state to "Apenas imóveis podem ser alugados."
        val newRented = !asset.isRented
        val updated = state.assets.map { if (it.id == assetId) it.copy(isRented = newRented) else it }
        return state.copy(assets = updated) to if (newRented) "Alugando por ${formatMoneyBRL(asset.rentalIncome)}/ano!" else "Imóvel retirado do aluguel."
    }

    fun sellAsset(state: LifeState, assetId: String): Pair<LifeState, String> {
        val asset = state.assets.firstOrNull { it.id == assetId } ?: return state to "Bem não encontrado."
        val next = state.copy(
            money = state.money + asset.value,
            assets = state.assets.filterNot { it.id == assetId }
        ).clampStats().addLog("Vendeu ${asset.name} por ${formatMoneyBRL(asset.value)}.", LogTag.DINHEIRO)
        return next to "Vendido por ${formatMoneyBRL(asset.value)}!"
    }

    fun invest(state: LifeState, bucket: String, amount: Double): Pair<LifeState, String> {
        if (state.age < 18) return state to "Precisa ter 18+ anos para investir."
        if (amount <= 0.0 || state.money < amount) return state to "Saldo insuficiente."
        val next = when (bucket) {
            "cdi" -> state.copy(money = state.money - amount, investedCdi = state.investedCdi + amount)
            "stocks" -> state.copy(money = state.money - amount, investedStocks = state.investedStocks + amount)
            "crypto" -> state.copy(money = state.money - amount, investedCrypto = state.investedCrypto + amount)
            else -> return state to "Tipo inválido."
        }.clampStats().addLog("Investiu ${formatMoneyBRL(amount)} em ${bucket.uppercase()}.", LogTag.DINHEIRO)
        return next to "Investimento realizado!"
    }

    fun withdraw(state: LifeState, bucket: String): Pair<LifeState, String> {
        val (amt, next) = when (bucket) {
            "cdi" -> state.investedCdi to state.copy(money = state.money + state.investedCdi, investedCdi = 0.0)
            "stocks" -> state.investedStocks to state.copy(money = state.money + state.investedStocks, investedStocks = 0.0)
            "crypto" -> state.investedCrypto to state.copy(money = state.money + state.investedCrypto, investedCrypto = 0.0)
            else -> 0.0 to state
        }
        if (amt <= 0.0) return state to "Nenhum valor investido nessa carteira."
        return next.clampStats().addLog("Resgatou ${formatMoneyBRL(amt)} de ${bucket.uppercase()}.", LogTag.DINHEIRO) to "Resgatado ${formatMoneyBRL(amt)}!"
    }

    fun continueAsChild(deadState: LifeState, child: Person): LifeState {
        val heritage = deadState.netWorth.coerceAtLeast(0.0)
        return createNewLife(
            name = child.name,
            gender = child.gender,
            city = deadState.city,
            generation = deadState.generation + 1,
            inheritedMoney = heritage,
            previousLives = deadState.livesCompleted
        )
    }

    fun legacyMedal(state: LifeState): Pair<String, String> = when {
        state.netWorth >= 5_000_000.0 -> "Magnata Lendário" to "Construiu um império milionário."
        state.ownsBusiness && state.netWorth >= 1_000_000.0 -> "Visionário" to "Empreendeu e alcançou independência financeira."
        state.karma >= 85 -> "Coração de Ouro" to "Viveu fazendo o bem e inspirou pessoas."
        state.smarts >= 90 && state.education == EducationLevel.GRADUADO -> "Mente Brilhante" to "Destacou-se pelo intelecto e conquistas."
        state.people.count { it.relation == RelationType.FILHO } >= 2 -> "Legado Familiar" to "Construiu uma família cheia de amor."
        state.age >= 85 -> "Vida Plena" to "Aproveitou uma jornada longa e marcante."
        else -> "Alma Livre" to "Viveu a vida do seu próprio jeito."
    }
}

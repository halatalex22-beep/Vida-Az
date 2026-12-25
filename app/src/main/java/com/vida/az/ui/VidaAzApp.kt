package com.vida.az.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.vida.az.game.*
import com.vida.az.ui.components.*
import com.vida.az.ui.theme.VIDA_ACCENTS
import com.vida.az.ui.theme.VidaColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class GameScreen {
    CREATOR,
    MAIN,
    PROFILE,
    OPTIONS
}

private enum class StartingTalent(val label: String, val desc: String, val accent: Color) {
    EQUILIBRADO("Equilibrado", "Atributos balanceados", Color(0xFF38BDF8)),
    GENIO("Gênio", "+15 Inteligência inicial", Color(0xFF818CF8)),
    ATLETA("Atleta", "+15 Saúde inicial", Color(0xFF34D399)),
    CARISMATICO("Carismático", "+15 Aparência inicial", Color(0xFFF472B6)),
    SORTUDO("Sortudo", "+18 Karma e +R$ 1.500", Color(0xFFFBBF24))
}

@Composable
fun VidaAzApp(
    storage: LifeStorage,
    settings: LifeSettings,
    onUpdateSettings: (LifeSettings) -> Unit
) {
    val scope = rememberCoroutineScope()
    val ambientBackdrop = rememberLayerBackdrop()
    val contentBackdrop = rememberLayerBackdrop()

    var life by remember { mutableStateOf(storage.loadLife()) }
    var currentScreen by remember {
        mutableStateOf(if (life == null) GameScreen.CREATOR else GameScreen.MAIN)
    }
    var activeTab by remember { mutableStateOf(GameTab.VIDA) }
    var activeModal by remember { mutableStateOf<LifeEventModal?>(null) }
    var toastMsg by remember { mutableStateOf<String?>(null) }

    BackHandler(enabled = currentScreen == GameScreen.OPTIONS || currentScreen == GameScreen.PROFILE) {
        currentScreen = GameScreen.MAIN
    }

    fun showToast(msg: String) {
        if (msg.isBlank()) return
        toastMsg = msg
        scope.launch {
            delay(2800)
            if (toastMsg == msg) toastMsg = null
        }
    }

    fun updateLife(next: LifeState, feedback: String = "") {
        life = next
        storage.saveLife(next)
        if (feedback.isNotBlank()) showToast(feedback)
    }

    fun launchNewLife(name: String, gender: Gender, city: String, talent: StartingTalent) {
        var created = LifeEngine.createNewLife(name, gender, city)
        created = when (talent) {
            StartingTalent.EQUILIBRADO -> created
            StartingTalent.GENIO -> created.copy(smarts = created.smarts + 15)
            StartingTalent.ATLETA -> created.copy(health = created.health + 15)
            StartingTalent.CARISMATICO -> created.copy(looks = created.looks + 15)
            StartingTalent.SORTUDO -> created.copy(karma = created.karma + 18, money = created.money + 1_500.0)
        }.clampStats()
        activeTab = GameTab.VIDA
        updateLife(created, "Nova vida iniciada (${talent.label})!")
        currentScreen = GameScreen.MAIN
    }

    CompositionLocalProvider(LocalBgBackdrop provides ambientBackdrop) {
        Box(modifier = Modifier.fillMaxSize()) {
            AmbientGlassBackground(
                isDark = settings.isDark,
                accentColor = VidaColors.Accent,
                modifier = Modifier
                    .fillMaxSize()
                    .layerBackdrop(ambientBackdrop)
            )

            AnimatedContent(
                targetState = currentScreen,
                transitionSpec = {
                    val isBack = targetState == GameScreen.MAIN && (initialState == GameScreen.OPTIONS || initialState == GameScreen.PROFILE)
                    if (isBack) {
                        (slideInHorizontally(tween(260, easing = FastOutSlowInEasing)) { -it / 4 } + fadeIn(tween(220)))
                            .togetherWith(slideOutHorizontally(tween(240, easing = FastOutSlowInEasing)) { it / 3 } + fadeOut(tween(180)))
                    } else {
                        (slideInHorizontally(tween(280, easing = FastOutSlowInEasing)) { it / 3 } + fadeIn(tween(240)) + scaleIn(initialScale = 0.97f, animationSpec = tween(260)))
                            .togetherWith(slideOutHorizontally(tween(240, easing = FastOutSlowInEasing)) { -it / 4 } + fadeOut(tween(180)))
                    }
                },
                label = "vida_screen_transition"
            ) { screen ->
                when (screen) {
                    GameScreen.CREATOR -> {
                        CharacterCreatorScreen(
                            onStartLife = { name, gender, city, talent ->
                                launchNewLife(name, gender, city, talent)
                            }
                        )
                    }

                    GameScreen.PROFILE -> {
                        val currentLife = life
                        if (currentLife == null) {
                            LaunchedEffect(Unit) { currentScreen = GameScreen.CREATOR }
                        } else {
                            CharacterProfileScreen(
                                state = currentLife,
                                onPerformActivity = { actId ->
                                    val (n, msg) = LifeEngine.performActivity(currentLife, actId)
                                    updateLife(n, msg)
                                },
                                onBack = { currentScreen = GameScreen.MAIN }
                            )
                        }
                    }

                    GameScreen.OPTIONS -> {
                        val currentLife = life
                        OptionsGameScreen(
                            state = currentLife,
                            settings = settings,
                            onUpdateSettings = onUpdateSettings,
                            onNewLife = {
                                storage.clearLife()
                                life = null
                                currentScreen = GameScreen.CREATOR
                            },
                            onBack = { currentScreen = GameScreen.MAIN }
                        )
                    }

                    GameScreen.MAIN -> {
                        val currentLife = life
                        if (currentLife == null) {
                            LaunchedEffect(Unit) { currentScreen = GameScreen.CREATOR }
                        } else {
                            val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
                            val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

                            Box(modifier = Modifier.fillMaxSize()) {
                                // Camada capturada pela dock flutuante e pelo botão ••• Liquid Glass
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .layerBackdrop(contentBackdrop)
                                ) {
                                    AmbientGlassBackground(
                                        isDark = settings.isDark,
                                        accentColor = VidaColors.Accent,
                                        modifier = Modifier.fillMaxSize()
                                    )

                                    if (!currentLife.isAlive) {
                                        LegacyEndScreen(
                                            state = currentLife,
                                            topInset = topInset,
                                            bottomInset = bottomInset,
                                            onContinueAsChild = { child ->
                                                val nextGen = LifeEngine.continueAsChild(currentLife, child)
                                                activeTab = GameTab.VIDA
                                                updateLife(nextGen, "Geração ${nextGen.generation} iniciada!")
                                            },
                                            onStartFresh = {
                                                storage.clearLife()
                                                life = null
                                                currentScreen = GameScreen.CREATOR
                                            }
                                        )
                                    } else {
                                        LazyColumn(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(horizontal = 16.dp),
                                            contentPadding = PaddingValues(
                                                top = topInset + 14.dp,
                                                bottom = bottomInset + 112.dp
                                            ),
                                            verticalArrangement = Arrangement.spacedBy(16.dp)
                                        ) {
                                            // Título grande rolável (idêntico ao Finanças Az!)
                                            item(key = "app_title") {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(46.dp)
                                                        .padding(end = 56.dp),
                                                    contentAlignment = Alignment.CenterStart
                                                ) {
                                                    Text(
                                                        text = "Vida Az",
                                                        fontSize = 26.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        letterSpacing = (-0.5).sp,
                                                        color = VidaColors.TextPrimary,
                                                        modifier = Modifier.padding(start = 4.dp)
                                                    )
                                                }
                                            }

                                            // Hero Card de Perfil do Personagem (toque abre Perfil completo!)
                                            item(key = "hero_card") {
                                                CharacterHeroCard(
                                                    state = currentLife,
                                                    onOpenProfile = { currentScreen = GameScreen.PROFILE }
                                                )
                                            }

                                            // Conteúdo da aba com animação direcional fluida ao trocar de aba!
                                            item(key = "animated_tab_content") {
                                                AnimatedContent(
                                                    targetState = activeTab,
                                                    transitionSpec = {
                                                        val goingRight = targetState.ordinal > initialState.ordinal
                                                        val enterSlide = slideInHorizontally(
                                                            animationSpec = tween(260, easing = FastOutSlowInEasing)
                                                        ) { fullW -> if (goingRight) fullW / 5 else -fullW / 5 }
                                                        val exitSlide = slideOutHorizontally(
                                                            animationSpec = tween(210, easing = FastOutSlowInEasing)
                                                        ) { fullW -> if (goingRight) -fullW / 6 else fullW / 6 }

                                                        (enterSlide + fadeIn(tween(220)) + scaleIn(initialScale = 0.98f, animationSpec = tween(240)))
                                                            .togetherWith(exitSlide + fadeOut(tween(160)))
                                                    },
                                                    label = "tab_switch_animation"
                                                ) { tab ->
                                                    when (tab) {
                                                        GameTab.VIDA -> {
                                                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                                                // Ações rápidas do ano em 1 toque
                                                                QuickActivitiesStrip(
                                                                    state = currentLife,
                                                                    onPerformActivity = { actId ->
                                                                        val (n, msg) = LifeEngine.performActivity(currentLife, actId)
                                                                        updateLife(n, msg)
                                                                    }
                                                                )
                                                                SectionHeading("LINHA DO TEMPO")
                                                                currentLife.logs.take(80).forEach { log ->
                                                                    TimelineEventCard(log = log)
                                                                }
                                                            }
                                                        }

                                                        GameTab.CARREIRA -> {
                                                            CareerTabContent(
                                                                state = currentLife,
                                                                onEnrollCollege = { major ->
                                                                    val (n, msg) = LifeEngine.enrollCollege(currentLife, major)
                                                                    updateLife(n, msg)
                                                                },
                                                                onApplyJob = { job ->
                                                                    val (n, msg) = LifeEngine.applyForJob(currentLife, job)
                                                                    updateLife(n, msg)
                                                                },
                                                                onWorkHard = {
                                                                    val (n, msg) = LifeEngine.workHarder(currentLife)
                                                                    updateLife(n, msg)
                                                                },
                                                                onAskRaise = {
                                                                    val (n, msg) = LifeEngine.askForRaise(currentLife)
                                                                    updateLife(n, msg)
                                                                },
                                                                onStartBusiness = { bName ->
                                                                    val (n, msg) = LifeEngine.startBusiness(currentLife, bName)
                                                                    updateLife(n, msg)
                                                                }
                                                            )
                                                        }

                                                        GameTab.RELACOES -> {
                                                            RelationsTabContent(
                                                                state = currentLife,
                                                                onMeetNew = {
                                                                    val (n, msg) = LifeEngine.meetNewPerson(currentLife)
                                                                    updateLife(n, msg)
                                                                },
                                                                onInteract = { personId, action ->
                                                                    val (n, msg) = LifeEngine.interactPerson(currentLife, personId, action)
                                                                    updateLife(n, msg)
                                                                }
                                                            )
                                                        }

                                                        GameTab.BENS -> {
                                                            AssetsTabContent(
                                                                state = currentLife,
                                                                onInvest = { bucket, amt ->
                                                                    val (n, msg) = LifeEngine.invest(currentLife, bucket, amt)
                                                                    updateLife(n, msg)
                                                                },
                                                                onWithdraw = { bucket ->
                                                                    val (n, msg) = LifeEngine.withdraw(currentLife, bucket)
                                                                    updateLife(n, msg)
                                                                },
                                                                onBuyAsset = { offer ->
                                                                    val (n, msg) = LifeEngine.buyAsset(currentLife, offer)
                                                                    updateLife(n, msg)
                                                                },
                                                                onToggleRent = { id ->
                                                                    val (n, msg) = LifeEngine.toggleRentAsset(currentLife, id)
                                                                    updateLife(n, msg)
                                                                },
                                                                onSellAsset = { id ->
                                                                    val (n, msg) = LifeEngine.sellAsset(currentLife, id)
                                                                    updateLife(n, msg)
                                                                }
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                // Botão flutuante Liquid Glass "•••" (Opções) no topo direito (idêntico ao Finanças Az!)
                                LiquidGlassButton(
                                    onClick = { currentScreen = GameScreen.OPTIONS },
                                    backdrop = contentBackdrop,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .statusBarsPadding()
                                        .padding(end = 16.dp, top = 14.dp)
                                        .size(46.dp),
                                    contentPadding = PaddingValues(0.dp)
                                ) {
                                    Text("•••", color = VidaColors.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                }

                                // Dock inferior flutuante Liquid Glass (só aparece enquanto vivo)
                                if (currentLife.isAlive) {
                                    FloatingGlassGameDock(
                                        selectedTab = activeTab,
                                        onSelectTab = { activeTab = it },
                                        onAdvanceYear = {
                                            if (activeModal == null) {
                                                val (nextState, modal) = LifeEngine.advanceYear(currentLife)
                                                updateLife(nextState)
                                                if (modal != null) {
                                                    activeModal = modal
                                                }
                                            }
                                        },
                                        isAlive = currentLife.isAlive,
                                        backdrop = contentBackdrop,
                                        modifier = Modifier.align(Alignment.BottomCenter)
                                    )
                                }

                                // Toast flutuante Liquid Glass
                                AnimatedVisibility(
                                    visible = toastMsg != null,
                                    enter = fadeIn(tween(180)) + scaleIn(initialScale = 0.92f),
                                    exit = fadeOut(tween(150)) + scaleOut(targetScale = 0.92f),
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .navigationBarsPadding()
                                        .padding(horizontal = 20.dp, vertical = 94.dp)
                                ) {
                                    LiquidGlassSurface(
                                        shape = CircleShape,
                                        tintColor = if (VidaColors.IsDark) Color(0xCC0F172A) else Color(0xEBFFFFFF),
                                        borderColor = VidaColors.Accent.copy(alpha = 0.55f),
                                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp)
                                    ) {
                                        Text(
                                            text = toastMsg ?: "",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = VidaColors.TextPrimary,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }

                                // Modal de Evento Interativo com Escolhas
                                val modal = activeModal
                                if (modal != null && currentLife.isAlive) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(Color.Black.copy(alpha = 0.62f))
                                            .padding(20.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        LiquidGlassSurface(
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(28.dp),
                                            tintColor = if (VidaColors.IsDark) Color(0xEB0B1120) else Color(0xF5FFFFFF),
                                            borderColor = modal.badgeColor.copy(alpha = 0.55f),
                                            contentPadding = PaddingValues(20.dp)
                                        ) {
                                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                                Box(
                                                    modifier = Modifier
                                                        .clip(CircleShape)
                                                        .background(modal.badgeColor.copy(alpha = 0.18f))
                                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                                ) {
                                                    Text(
                                                        text = "${modal.badge} · IDADE ${currentLife.age}",
                                                        fontSize = 10.5.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        letterSpacing = 1.sp,
                                                        color = modal.badgeColor
                                                    )
                                                }

                                                Text(
                                                    text = modal.title,
                                                    fontSize = 20.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = VidaColors.TextPrimary
                                                )

                                                Text(
                                                    text = modal.description,
                                                    fontSize = 14.sp,
                                                    lineHeight = 20.sp,
                                                    color = VidaColors.TextSecondary
                                                )

                                                Spacer(Modifier.height(4.dp))

                                                modal.choices.forEachIndexed { idx, opt ->
                                                    LiquidGlassButton(
                                                        onClick = {
                                                            val outcome = opt.apply(currentLife)
                                                            activeModal = null
                                                            updateLife(outcome.newState, outcome.feedback)
                                                        },
                                                        isActive = idx == 0,
                                                        modifier = Modifier.fillMaxWidth(),
                                                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
                                                    ) {
                                                        Column(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            horizontalAlignment = Alignment.CenterHorizontally
                                                        ) {
                                                            Text(
                                                                text = opt.label,
                                                                fontSize = 14.sp,
                                                                fontWeight = FontWeight.Bold,
                                                                color = if (idx == 0) VidaColors.ActiveText else VidaColors.TextPrimary,
                                                                textAlign = TextAlign.Center
                                                            )
                                                            if (opt.hint.isNotBlank()) {
                                                                Text(
                                                                    text = opt.hint,
                                                                    fontSize = 11.sp,
                                                                    color = if (idx == 0) VidaColors.ActiveText.copy(alpha = 0.82f) else VidaColors.TextMuted,
                                                                    textAlign = TextAlign.Center
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// =========================================================================
// TELA DE OPÇÕES FULL-SCREEN (MESMO ESTILO DO FINANÇAS AZ)
// =========================================================================

@Composable
private fun OptionsGameScreen(
    state: LifeState?,
    settings: LifeSettings,
    onUpdateSettings: (LifeSettings) -> Unit,
    onNewLife: () -> Unit,
    onBack: () -> Unit
) {
    val pageBackdrop = rememberLayerBackdrop()
    val scrollState = rememberScrollState()
    val isDark = VidaColors.IsDark
    val accentColor = VidaColors.Accent
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    var confirmNew by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .layerBackdrop(pageBackdrop)
        ) {
            AmbientGlassBackground(
                isDark = isDark,
                accentColor = accentColor,
                modifier = Modifier.fillMaxSize()
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Spacer(Modifier.height(topInset + 14.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .padding(start = 58.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(
                        text = "Opções",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = VidaColors.TextPrimary
                    )
                }

                // 1. Aparência Liquid Glass
                SectionHeading("APARÊNCIA LIQUID GLASS")
                LiquidGlassSurface(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Modo Escuro", fontSize = 14.5.sp, fontWeight = FontWeight.SemiBold, color = VidaColors.TextPrimary)
                                Text("Visual obsidian glass com brilho especular", fontSize = 12.sp, color = VidaColors.TextMuted)
                            }
                            Switch(
                                checked = settings.isDark,
                                onCheckedChange = { onUpdateSettings(settings.copy(isDark = it)) },
                                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = VidaColors.Accent)
                            )
                        }

                        HorizontalDivider(color = VidaColors.GlassBorderSubtle)

                        Text("Cor de destaque", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = VidaColors.TextSecondary)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            VIDA_ACCENTS.forEachIndexed { idx, preset ->
                                val sel = settings.accentIndex == idx
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(CircleShape)
                                        .background(preset.color.copy(alpha = if (sel) 0.26f else 0.10f))
                                        .border(if (sel) 1.5.dp else 0.8.dp, preset.color, CircleShape)
                                        .clickable { onUpdateSettings(settings.copy(accentIndex = idx)) }
                                        .padding(vertical = 9.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(preset.label, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = preset.color)
                                }
                            }
                        }
                    }
                }

                // 2. Resumo da Vida Atual
                if (state != null) {
                    SectionHeading("RESUMO DA JORNADA")
                    LiquidGlassSurface(modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            SummaryLine("Personagem", "${state.name} (${state.age} anos)")
                            SummaryLine("Cidade", state.city)
                            SummaryLine("Geração", "${state.generation}ª geração")
                            SummaryLine("Patrimônio atual", formatMoneyBRL(state.netWorth))
                            SummaryLine("Maior patrimônio", formatMoneyBRL(state.maxNetWorth))
                            SummaryLine("Bens acumulados", "${state.assets.size} bem(ns)")
                        }
                    }
                }

                // 3. Gerenciar Save / Nova Vida
                SectionHeading("JOGO")
                LiquidGlassButton(
                    onClick = {
                        if (!confirmNew) confirmNew = true else onNewLife()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        if (confirmNew) "Toque novamente para confirmar (apagar vida atual)" else "Começar Nova Vida",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = VidaColors.Coral
                    )
                }

                Text(
                    text = "Vida Az · v1.3.0 · Liquid Glass Edition",
                    fontSize = 12.sp,
                    color = VidaColors.TextMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                )

                Spacer(Modifier.height(bottomInset + 32.dp))
            }
        }

        // Botão voltar flutuante Liquid Glass "<" (idêntico ao Finanças Az!)
        LiquidGlassButton(
            onClick = onBack,
            backdrop = pageBackdrop,
            modifier = Modifier
                .align(Alignment.TopStart)
                .statusBarsPadding()
                .padding(start = 16.dp, top = 14.dp)
                .size(46.dp),
            contentPadding = PaddingValues(0.dp)
        ) {
            BackChevronIcon(color = VidaColors.TextPrimary, size = 19.dp)
        }
    }
}

@Composable
private fun SummaryLine(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, fontSize = 13.sp, color = VidaColors.TextSecondary)
        Text(value, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = VidaColors.TextPrimary)
    }
}

@Composable
private fun BackChevronIcon(color: Color, size: Dp = 18.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val path = Path().apply {
            moveTo(w * 0.64f, h * 0.22f)
            lineTo(w * 0.32f, h * 0.50f)
            lineTo(w * 0.64f, h * 0.78f)
        }
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

// =========================================================================
// TELA DE CRIAÇÃO DE PERSONAGEM (LIMPA, NATIVA iOS + PREVIEW VIVO)
// =========================================================================

@Composable
private fun CharacterCreatorScreen(
    onStartLife: (name: String, gender: Gender, city: String, talent: StartingTalent) -> Unit
) {
    val isDark = VidaColors.IsDark
    val accent = VidaColors.Accent
    val heroBackdrop = rememberLayerBackdrop()

    var gender by remember { mutableStateOf(Gender.MASCULINO) }
    var name by remember { mutableStateOf(LifeEngine.randomName(gender)) }
    var city by remember { mutableStateOf(LifeEngine.CITIES.first()) }
    var talent by remember { mutableStateOf(StartingTalent.EQUILIBRADO) }

    val initials = remember(name) {
        name.trim().split(" ").filter { it.isNotBlank() }.take(2)
            .joinToString("") { it.first().uppercase() }.ifBlank { "VZ" }
    }

    val previewHealth = (80 + if (talent == StartingTalent.ATLETA) 15 else 0).coerceAtMost(99)
    val previewSmarts = (70 + if (talent == StartingTalent.GENIO) 15 else 0).coerceAtMost(99)
    val previewLooks = (70 + if (talent == StartingTalent.CARISMATICO) 15 else 0).coerceAtMost(99)
    val previewKarma = (60 + if (talent == StartingTalent.SORTUDO) 18 else 0).coerceAtMost(99)

    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .layerBackdrop(heroBackdrop)
        ) {
            AmbientGlassBackground(
                isDark = isDark,
                accentColor = accent,
                modifier = Modifier.fillMaxSize()
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Cabeçalho nativo estilo iOS (título à esquerda + botão aleatório à direita)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Nova Vida",
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.7).sp,
                    color = VidaColors.TextPrimary
                )
                LiquidGlassButton(
                    onClick = {
                        gender = Gender.entries.random()
                        name = LifeEngine.randomName(gender)
                        city = LifeEngine.CITIES.random()
                        talent = StartingTalent.entries.random()
                    },
                    backdrop = heroBackdrop,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 9.dp)
                ) {
                    Text("Aleatório", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = VidaColors.TextPrimary)
                }
            }

            // Cartão de Certidão / Preview vivo do personagem
            LiquidGlassSurface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                contentPadding = PaddingValues(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        listOf(talent.accent.copy(alpha = 0.85f), accent.copy(alpha = 0.85f))
                                    )
                                )
                                .border(1.5.dp, Color.White.copy(alpha = 0.35f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = initials,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = name.ifBlank { "Sem nome" },
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = VidaColors.TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${gender.label} · $city · ${talent.label}",
                                fontSize = 12.5.sp,
                                color = VidaColors.TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    HorizontalDivider(color = VidaColors.GlassBorderSubtle)

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        StatBar("Saúde", previewHealth, VidaColors.Coral, Modifier.weight(1f))
                        StatBar("Inteligência", previewSmarts, VidaColors.Accent, Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        StatBar("Aparência", previewLooks, VidaColors.Pink, Modifier.weight(1f))
                        StatBar("Karma", previewKarma, VidaColors.Emerald, Modifier.weight(1f))
                    }
                }
            }

            // Grupo 1: Nome & Gênero (estilo iOS Settings)
            LiquidGlassSurface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                contentPadding = PaddingValues(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            placeholder = { Text("Nome do personagem", color = VidaColors.TextMuted) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = VidaColors.TextPrimary,
                                unfocusedTextColor = VidaColors.TextPrimary,
                                focusedBorderColor = VidaColors.Accent,
                                unfocusedBorderColor = VidaColors.GlassBorderSubtle
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        LiquidGlassButton(
                            onClick = { name = LifeEngine.randomName(gender) },
                            backdrop = heroBackdrop,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 15.dp)
                        ) {
                            Text("Outro", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = VidaColors.TextPrimary)
                        }
                    }

                    // Segmented Control estilo iOS para Gênero
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(CircleShape)
                            .background(if (isDark) Color.White.copy(alpha = 0.06f) else Color.Black.copy(alpha = 0.05f))
                            .padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Gender.entries.forEach { g ->
                            val sel = gender == g
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(CircleShape)
                                    .background(
                                        if (sel) (if (isDark) Color.White.copy(alpha = 0.16f) else Color.White)
                                        else Color.Transparent
                                    )
                                    .clickable {
                                        gender = g
                                        name = LifeEngine.randomName(g)
                                    }
                                    .padding(vertical = 9.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = g.label,
                                    fontSize = 12.sp,
                                    fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium,
                                    color = if (sel) VidaColors.TextPrimary else VidaColors.TextSecondary,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // Grupo 2: Talento & Cidade
            LiquidGlassSurface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                contentPadding = PaddingValues(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Talento", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = VidaColors.TextPrimary)
                        Text(talent.desc, fontSize = 11.5.sp, color = talent.accent, fontWeight = FontWeight.Medium)
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StartingTalent.entries.forEach { t ->
                            val sel = talent == t
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(if (sel) t.accent.copy(alpha = 0.22f) else Color.Transparent)
                                    .border(1.dp, if (sel) t.accent else VidaColors.GlassBorderSubtle, CircleShape)
                                    .clickable { talent = t }
                                    .padding(horizontal = 13.dp, vertical = 7.dp)
                            ) {
                                Text(
                                    text = t.label,
                                    fontSize = 12.sp,
                                    fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium,
                                    color = if (sel) t.accent else VidaColors.TextSecondary
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = VidaColors.GlassBorderSubtle)

                    Text("Cidade natal", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = VidaColors.TextPrimary)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LifeEngine.CITIES.forEach { c ->
                            val sel = city == c
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(if (sel) accent.copy(alpha = 0.22f) else Color.Transparent)
                                    .border(1.dp, if (sel) accent else VidaColors.GlassBorderSubtle, CircleShape)
                                    .clickable { city = c }
                                    .padding(horizontal = 13.dp, vertical = 7.dp)
                            ) {
                                Text(
                                    text = c,
                                    fontSize = 12.sp,
                                    fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium,
                                    color = if (sel) accent else VidaColors.TextSecondary
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.weight(1f, fill = false))

            // CTA único, limpo e dinâmico
            LiquidGlassButton(
                onClick = { onStartLife(name, gender, city, talent) },
                backdrop = heroBackdrop,
                isActive = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Text(
                    text = "Nascer em $city",
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = VidaColors.ActiveText
                )
            }

            Spacer(Modifier.height(6.dp))
        }
    }
}

// =========================================================================
// HERO CARD DE PERFIL + TELA DE PERFIL + AÇÕES RÁPIDAS + TIMELINE
// =========================================================================

@Composable
private fun CharacterHeroCard(
    state: LifeState,
    onOpenProfile: () -> Unit
) {
    val accent = VidaColors.Accent
    val initials = remember(state.name) {
        state.name.trim().split(" ").filter { it.isNotBlank() }.take(2)
            .joinToString("") { it.first().uppercase() }.ifBlank { "VZ" }
    }

    LiquidGlassSurface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .clickable(onClick = onOpenProfile),
        shape = RoundedCornerShape(28.dp),
        contentPadding = PaddingValues(18.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Avatar circular de Perfil integrado ao card!
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(accent, Color(0xFF10B981))
                            )
                        )
                        .border(1.5.dp, Color.White.copy(alpha = 0.42f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initials,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Text(
                            text = state.name,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = VidaColors.TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(accent.copy(alpha = 0.18f))
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "${state.age}a",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = accent
                            )
                        }
                    }
                    Text(
                        text = "${state.statusSubtitle} · ${state.city}",
                        fontSize = 12.sp,
                        color = VidaColors.TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = formatMoneyBRL(state.money, compact = true),
                        fontSize = 16.5.sp,
                        fontWeight = FontWeight.Black,
                        color = if (state.money >= 0) VidaColors.Emerald else VidaColors.Coral
                    )
                    Text(
                        text = "Perfil ›",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = accent
                    )
                }
            }

            HorizontalDivider(color = VidaColors.GlassBorderSubtle)

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatBar("Saúde", state.health, VidaColors.Coral, Modifier.weight(1f))
                StatBar("Felicidade", state.happiness, VidaColors.Amber, Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatBar("Inteligência", state.smarts, VidaColors.Accent, Modifier.weight(1f))
                StatBar("Aparência", state.looks, VidaColors.Pink, Modifier.weight(1f))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Karma: ${state.karma}%", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = VidaColors.Emerald)
                Text("Patr. ${formatMoneyBRL(state.netWorth, compact = true)} · Gen ${state.generation}", fontSize = 11.sp, color = VidaColors.TextMuted)
            }
        }
    }
}

@Composable
private fun QuickActivitiesStrip(
    state: LifeState,
    onPerformActivity: (String) -> Unit
) {
    val quickItems = listOf(
        "gym" to "Academia",
        "read" to "Ler",
        "meditate" to "Meditar",
        "doctor" to "Médico",
        "style" to "Visual",
        "charity" to "Caridade",
        "lottery" to "Loteria"
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        quickItems.forEach { (id, label) ->
            val done = id in state.actionsDoneThisYear
            LiquidGlassButton(
                onClick = { onPerformActivity(id) },
                isActive = false,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 9.dp)
            ) {
                Text(
                    text = if (done) "$label ✓" else label,
                    fontSize = 12.sp,
                    fontWeight = if (done) FontWeight.Medium else FontWeight.SemiBold,
                    color = if (done) VidaColors.Emerald else VidaColors.TextPrimary
                )
            }
        }
    }
}

@Composable
private fun CharacterProfileScreen(
    state: LifeState,
    onPerformActivity: (String) -> Unit,
    onBack: () -> Unit
) {
    val pageBackdrop = rememberLayerBackdrop()
    val scrollState = rememberScrollState()
    val isDark = VidaColors.IsDark
    val accent = VidaColors.Accent
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    val initials = remember(state.name) {
        state.name.trim().split(" ").filter { it.isNotBlank() }.take(2)
            .joinToString("") { it.first().uppercase() }.ifBlank { "VZ" }
    }
    val partner = state.people.firstOrNull { it.alive && (it.relation == RelationType.CONJUGE || it.relation == RelationType.NAMORO) }
    val maritalStatus = when (partner?.relation) {
        RelationType.CONJUGE -> "Casado(a) com ${partner.name}"
        RelationType.NAMORO -> "Namorando ${partner.name}"
        else -> "Solteiro(a)"
    }
    val childrenCount = state.people.count { it.relation == RelationType.FILHO && it.alive }
    val (medalTitle, medalDesc) = LifeEngine.legacyMedal(state)

    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .layerBackdrop(pageBackdrop)
        ) {
            AmbientGlassBackground(
                isDark = isDark,
                accentColor = accent,
                modifier = Modifier.fillMaxSize()
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Spacer(Modifier.height(topInset + 14.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .padding(start = 58.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(
                        text = "Perfil",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = VidaColors.TextPrimary
                    )
                }

                // Cartão Principal de Identidade
                LiquidGlassSurface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
                    contentPadding = PaddingValues(20.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(82.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(accent, Color(0xFF10B981))))
                                .border(2.dp, Color.White.copy(alpha = 0.45f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(initials, fontSize = 28.sp, fontWeight = FontWeight.Black, color = Color.White)
                        }
                        Text(state.name, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = VidaColors.TextPrimary)
                        Text(
                            "${state.age} anos · ${state.gender.label} · ${state.city}",
                            fontSize = 13.sp,
                            color = VidaColors.TextSecondary
                        )
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(accent.copy(alpha = 0.16f))
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text("$medalTitle · ${state.generation}ª geração", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = accent)
                        }
                        Text(medalDesc, fontSize = 12.sp, color = VidaColors.TextMuted, textAlign = TextAlign.Center)
                    }
                }

                // Atributos completos
                SectionHeading("ATRIBUTOS")
                LiquidGlassSurface(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        StatBar("Saúde", state.health, VidaColors.Coral)
                        StatBar("Felicidade", state.happiness, VidaColors.Amber)
                        StatBar("Inteligência", state.smarts, VidaColors.Accent)
                        StatBar("Aparência", state.looks, VidaColors.Pink)
                        StatBar("Karma", state.karma, VidaColors.Emerald)
                    }
                }

                // Dossiê Pessoal
                SectionHeading("DOSSIÊ PESSOAL")
                LiquidGlassSurface(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SummaryLine("Estado civil", maritalStatus)
                        SummaryLine("Filhos", if (childrenCount == 0) "Nenhum" else "$childrenCount filho(s)")
                        SummaryLine("Escolaridade", state.completedMajor?.label ?: state.education.label)
                        SummaryLine("Ocupação", state.jobTitle ?: if (state.ownsBusiness) "CEO · ${state.businessName}" else "—")
                        HorizontalDivider(color = VidaColors.GlassBorderSubtle)
                        SummaryLine("Dinheiro em conta", formatMoneyBRL(state.money))
                        SummaryLine("Investimentos", formatMoneyBRL(state.totalInvestments))
                        SummaryLine("Patrimônio total", formatMoneyBRL(state.netWorth))
                        SummaryLine("Pico patrimonial", formatMoneyBRL(state.maxNetWorth))
                    }
                }

                // Atividades detalhadas do ano
                ActivitiesTabContent(
                    state = state,
                    onPerformActivity = onPerformActivity
                )

                Spacer(Modifier.height(bottomInset + 32.dp))
            }
        }

        // Botão voltar flutuante Liquid Glass "<"
        LiquidGlassButton(
            onClick = onBack,
            backdrop = pageBackdrop,
            modifier = Modifier
                .align(Alignment.TopStart)
                .statusBarsPadding()
                .padding(start = 16.dp, top = 14.dp)
                .size(46.dp),
            contentPadding = PaddingValues(0.dp)
        ) {
            BackChevronIcon(color = VidaColors.TextPrimary, size = 19.dp)
        }
    }
}

@Composable
private fun StatBar(label: String, value: Int, color: Color, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = VidaColors.TextSecondary)
            Text("$value%", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = color)
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(CircleShape)
                .background(VidaColors.GlassBorderSubtle)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth((value / 100f).coerceIn(0.03f, 1f))
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(color)
            )
        }
    }
}

@Composable
private fun TimelineEventCard(log: LifeEventLog) {
    LiquidGlassSurface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(log.tag.color.copy(alpha = 0.18f))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "${log.age}a",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = log.tag.color
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = log.tag.label.uppercase(),
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                    color = log.tag.color
                )
                Text(
                    text = log.text,
                    fontSize = 13.5.sp,
                    lineHeight = 19.sp,
                    color = VidaColors.TextPrimary
                )
            }
        }
    }
}

@Composable
private fun SectionHeading(text: String) {
    Text(
        text = text,
        fontSize = 11.5.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.1.sp,
        color = VidaColors.TextMuted,
        modifier = Modifier.padding(start = 6.dp, top = 4.dp)
    )
}

// =========================================================================
// ABA CARREIRA & ESTUDOS
// =========================================================================

@Composable
private fun CareerTabContent(
    state: LifeState,
    onEnrollCollege: (Major) -> Unit,
    onApplyJob: (CareerJob) -> Unit,
    onWorkHard: () -> Unit,
    onAskRaise: () -> Unit,
    onStartBusiness: (String) -> Unit
) {
    var bizName by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SectionHeading("SITUAÇÃO ATUAL")
        LiquidGlassSurface(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = state.jobTitle ?: if (state.ownsBusiness) "CEO · ${state.businessName}" else "Sem emprego fixo",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = VidaColors.TextPrimary
                )
                Text(
                    text = buildString {
                        append("Escolaridade: ${state.education.label}")
                        if (state.completedMajor != null) append(" (${state.completedMajor.label})")
                        if (state.salary > 0) append("\nSalário: ${formatMoneyBRL(state.salary)}/ano · Nível ${state.jobLevel}")
                        if (state.ownsBusiness) append("\nEmpresa: ${state.businessName} (Receita ${formatMoneyBRL(state.businessRevenue)}/ano)")
                    },
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    color = VidaColors.TextSecondary
                )

                if (state.jobTitle != null) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        LiquidGlassButton(
                            onClick = onWorkHard,
                            isActive = true,
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(vertical = 10.dp)
                        ) {
                            Text("Hora Extra", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = VidaColors.ActiveText)
                        }
                        LiquidGlassButton(
                            onClick = onAskRaise,
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(vertical = 10.dp)
                        ) {
                            Text("Pedir Aumento", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = VidaColors.TextPrimary)
                        }
                    }
                }
            }
        }

        if (state.age >= 18 && !state.ownsBusiness) {
            SectionHeading("EMPREENDER (R$ 50.000)")
            LiquidGlassSurface(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = bizName,
                        onValueChange = { bizName = it },
                        label = { Text("Nome da sua empresa", fontSize = 12.sp) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = VidaColors.TextPrimary,
                            unfocusedTextColor = VidaColors.TextPrimary,
                            focusedBorderColor = VidaColors.Accent,
                            unfocusedBorderColor = VidaColors.GlassBorder
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    LiquidGlassButton(
                        onClick = { onStartBusiness(bizName) },
                        isActive = true,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Abrir Empresa (R$ 50k)", fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = VidaColors.ActiveText)
                    }
                }
            }
        }

        if (state.age >= 18 && state.currentMajor == null && state.completedMajor == null) {
            SectionHeading("FACULDADE ${if (state.smarts >= 80) "· BOLSA 100% LIBERADA ✓" else ""}")
            Major.entries.forEach { maj ->
                LiquidGlassSurface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(maj.label, fontSize = 14.5.sp, fontWeight = FontWeight.Bold, color = VidaColors.TextPrimary)
                            Text(
                                text = if (state.smarts >= 80) "Bolsa 100% por mérito (4 anos)"
                                else "Custo: ${formatMoneyBRL(maj.annualTuition)} · 4 anos",
                                fontSize = 12.sp,
                                color = if (state.smarts >= 80) VidaColors.Emerald else VidaColors.TextMuted
                            )
                        }
                        LiquidGlassButton(
                            onClick = { onEnrollCollege(maj) },
                            isActive = state.smarts >= 80,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text("Cursar", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (state.smarts >= 80) VidaColors.ActiveText else VidaColors.TextPrimary)
                        }
                    }
                }
            }
        }

        SectionHeading("VAGAS DE EMPREGO")
        LifeEngine.CAREERS.forEach { job ->
            val qualified = state.age >= 16 &&
                state.education.rank >= job.minEdu.rank &&
                (job.requiredMajor == null || state.completedMajor == job.requiredMajor) &&
                state.smarts >= job.minSmarts

            LiquidGlassSurface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(job.title, fontSize = 14.5.sp, fontWeight = FontWeight.Bold, color = VidaColors.TextPrimary)
                        Text(
                            text = "${formatMoneyBRL(job.baseAnnualSalary)}/ano · ${job.requiredMajor?.label ?: job.minEdu.label} · Int ${job.minSmarts}+",
                            fontSize = 11.5.sp,
                            color = if (qualified) VidaColors.Emerald else VidaColors.TextMuted
                        )
                    }
                    LiquidGlassButton(
                        onClick = { onApplyJob(job) },
                        isActive = qualified && state.jobId != job.id,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = if (state.jobId == job.id) "Atual" else "Aplicar",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (qualified && state.jobId != job.id) VidaColors.ActiveText else VidaColors.TextSecondary
                        )
                    }
                }
            }
        }
    }
}

// =========================================================================
// ABA RELAÇÕES
// =========================================================================

@Composable
private fun RelationsTabContent(
    state: LifeState,
    onMeetNew: () -> Unit,
    onInteract: (personId: String, action: String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        LiquidGlassButton(
            onClick = onMeetNew,
            isActive = true,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("+ Conhecer nova pessoa", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = VidaColors.ActiveText)
        }

        val living = state.people.filter { it.alive }
        SectionHeading("PESSOAS NA SUA VIDA (${living.size})")
        living.forEach { p ->
            LiquidGlassSurface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                contentPadding = PaddingValues(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(p.name, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = VidaColors.TextPrimary)
                            Text("${p.relation.label} · ${p.age} anos", fontSize = 12.sp, color = VidaColors.TextMuted)
                        }
                        Text("${p.closeness}%", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = VidaColors.Pink)
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(VidaColors.GlassBorderSubtle)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth((p.closeness / 100f).coerceIn(0.04f, 1f))
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .background(VidaColors.Pink)
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LiquidGlassButton(
                            onClick = { onInteract(p.id, "talk") },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp)
                        ) {
                            Text("Conversar", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = VidaColors.TextPrimary)
                        }
                        LiquidGlassButton(
                            onClick = { onInteract(p.id, "gift") },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp)
                        ) {
                            Text("Presente (R$500)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = VidaColors.TextPrimary)
                        }
                        if (p.relation == RelationType.AMIGO && state.age >= 15) {
                            LiquidGlassButton(
                                onClick = { onInteract(p.id, "date") },
                                isActive = true,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp)
                            ) {
                                Text("Namorar", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = VidaColors.ActiveText)
                            }
                        }
                        if (p.relation == RelationType.NAMORO && state.age >= 18) {
                            LiquidGlassButton(
                                onClick = { onInteract(p.id, "marry") },
                                isActive = true,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp)
                            ) {
                                Text("Casar", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = VidaColors.ActiveText)
                            }
                        }
                        if ((p.relation == RelationType.NAMORO || p.relation == RelationType.CONJUGE) && state.age >= 18) {
                            LiquidGlassButton(
                                onClick = { onInteract(p.id, "child") },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp)
                            ) {
                                Text("Ter Filho", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = VidaColors.Emerald)
                            }
                            LiquidGlassButton(
                                onClick = { onInteract(p.id, "breakup") },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp)
                            ) {
                                Text("Terminar", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = VidaColors.Coral)
                            }
                        }
                    }
                }
            }
        }
    }
}

// =========================================================================
// ABA BENS & INVESTIMENTOS
// =========================================================================

@Composable
private fun AssetsTabContent(
    state: LifeState,
    onInvest: (bucket: String, amount: Double) -> Unit,
    onWithdraw: (bucket: String) -> Unit,
    onBuyAsset: (AssetOffer) -> Unit,
    onToggleRent: (String) -> Unit,
    onSellAsset: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SectionHeading("INVESTIMENTOS (${formatMoneyBRL(state.totalInvestments, compact = true)})")
        listOf(
            Triple("cdi", "Renda Fixa / CDI (~11%/ano)", state.investedCdi),
            Triple("stocks", "Bolsa de Valores (Volátil)", state.investedStocks),
            Triple("crypto", "Criptomoedas (Alto Risco)", state.investedCrypto)
        ).forEach { (key, title, balance) ->
            LiquidGlassSurface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                contentPadding = PaddingValues(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(title, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = VidaColors.TextPrimary)
                        Text(formatMoneyBRL(balance, compact = true), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = VidaColors.Emerald)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(1_000.0 to "+1k", 10_000.0 to "+10k", 50_000.0 to "+50k").forEach { (amt, lbl) ->
                            LiquidGlassButton(
                                onClick = { onInvest(key, amt) },
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(vertical = 8.dp)
                            ) {
                                Text(lbl, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = VidaColors.TextPrimary)
                            }
                        }
                        if (balance > 0) {
                            LiquidGlassButton(
                                onClick = { onWithdraw(key) },
                                isActive = true,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Text("Sacar", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = VidaColors.ActiveText)
                            }
                        }
                    }
                }
            }
        }

        if (state.assets.isNotEmpty()) {
            SectionHeading("SEU PATRIMÔNIO (${state.assets.size})")
            state.assets.forEach { asset ->
                LiquidGlassSurface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(asset.name, fontSize = 14.5.sp, fontWeight = FontWeight.Bold, color = VidaColors.TextPrimary)
                                Text(
                                    text = "${asset.type.label} · Manut. ${formatMoneyBRL(asset.annualMaintenance)}/ano" +
                                        if (asset.isRented) " · Alugado (+${formatMoneyBRL(asset.rentalIncome)}/ano)" else "",
                                    fontSize = 11.5.sp,
                                    color = if (asset.isRented) VidaColors.Emerald else VidaColors.TextMuted
                                )
                            }
                            Text(formatMoneyBRL(asset.value, compact = true), fontSize = 14.5.sp, fontWeight = FontWeight.Bold, color = VidaColors.Accent)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (asset.type == AssetType.IMOVEL) {
                                LiquidGlassButton(
                                    onClick = { onToggleRent(asset.id) },
                                    isActive = !asset.isRented,
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(vertical = 8.dp)
                                ) {
                                    Text(
                                        if (asset.isRented) "Parar Aluguel" else "Alugar Imóvel",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (!asset.isRented) VidaColors.ActiveText else VidaColors.TextPrimary
                                    )
                                }
                            }
                            LiquidGlassButton(
                                onClick = { onSellAsset(asset.id) },
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(vertical = 8.dp)
                            ) {
                                Text("Vender", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = VidaColors.Coral)
                            }
                        }
                    }
                }
            }
        }

        SectionHeading("IMÓVEIS À VENDA")
        LifeEngine.REAL_ESTATE_CATALOG.forEach { offer ->
            AssetOfferRow(offer = offer, canAfford = state.age >= 18 && state.money >= offer.price, onBuy = { onBuyAsset(offer) })
        }

        SectionHeading("VEÍCULOS & LUXO")
        LifeEngine.VEHICLE_CATALOG.forEach { offer ->
            AssetOfferRow(offer = offer, canAfford = state.age >= 18 && state.money >= offer.price, onBuy = { onBuyAsset(offer) })
        }
    }
}

@Composable
private fun AssetOfferRow(offer: AssetOffer, canAfford: Boolean, onBuy: () -> Unit) {
    LiquidGlassSurface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(offer.name, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = VidaColors.TextPrimary)
                Text(
                    text = formatMoneyBRL(offer.price) +
                        if (offer.rentalIncome > 0) " · Aluguel ${formatMoneyBRL(offer.rentalIncome)}/ano" else "",
                    fontSize = 11.5.sp,
                    color = VidaColors.TextMuted
                )
            }
            LiquidGlassButton(
                onClick = onBuy,
                isActive = canAfford,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text("Comprar", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (canAfford) VidaColors.ActiveText else VidaColors.TextMuted)
            }
        }
    }
}

// =========================================================================
// ABA AÇÕES DO ANO
// =========================================================================

@Composable
private fun ActivitiesTabContent(
    state: LifeState,
    onPerformActivity: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionHeading("ATIVIDADES DO ANO")
        val activities = listOf(
            Triple("gym", "Academia", "+8 Saúde, +5 Aparência (R$ 1.200 se 18+)"),
            Triple("read", "Ler Livros", "+7 Inteligência, +2 Felicidade (Grátis)"),
            Triple("meditate", "Meditar", "+8 Felicidade, +4 Saúde, +3 Karma (Grátis)"),
            Triple("doctor", "Ir ao Médico", "+14 Saúde (R$ 900 se 18+)"),
            Triple("style", "Renovar Visual", "+10 Aparência, +6 Felicidade (R$ 1.500)"),
            Triple("charity", "Doar para Caridade", "+15 Karma, +9 Felicidade (R$ 2.000)"),
            Triple("lottery", "Jogar na Loteria", "R$ 50 · Chance de ganhar R$ 2,5 Milhões!")
        )
        activities.forEach { (id, title, sub) ->
            val done = id in state.actionsDoneThisYear
            LiquidGlassSurface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(title, fontSize = 14.5.sp, fontWeight = FontWeight.Bold, color = VidaColors.TextPrimary)
                        Text(sub, fontSize = 11.5.sp, color = VidaColors.TextMuted)
                    }
                    LiquidGlassButton(
                        onClick = { onPerformActivity(id) },
                        isActive = !done,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            if (done) "Feito ✓" else "Fazer",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (!done) VidaColors.ActiveText else VidaColors.TextMuted
                        )
                    }
                }
            }
        }
    }
}

// =========================================================================
// TELA DE LEGADO / FIM DE VIDA
// =========================================================================

@Composable
private fun LegacyEndScreen(
    state: LifeState,
    topInset: Dp,
    bottomInset: Dp,
    onContinueAsChild: (Person) -> Unit,
    onStartFresh: () -> Unit
) {
    val (medalTitle, medalDesc) = LifeEngine.legacyMedal(state)
    val livingChildren = state.people.filter { it.relation == RelationType.FILHO && it.alive }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(Modifier.height(topInset + 56.dp))

        LiquidGlassSurface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            borderColor = VidaColors.Amber.copy(alpha = 0.55f),
            contentPadding = PaddingValues(22.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("LEGADO CONCLUÍDO", fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp, color = VidaColors.Amber)
                Text(state.name, fontSize = 26.sp, fontWeight = FontWeight.Black, color = VidaColors.TextPrimary, textAlign = TextAlign.Center)
                Text("Viveu ${state.age} anos em ${state.city} · ${state.causeOfDeath}", fontSize = 13.sp, color = VidaColors.TextSecondary, textAlign = TextAlign.Center)

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(VidaColors.Amber.copy(alpha = 0.18f))
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(medalTitle, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = VidaColors.Amber)
                }
                Text(medalDesc, fontSize = 12.5.sp, color = VidaColors.TextMuted, textAlign = TextAlign.Center)

                HorizontalDivider(color = VidaColors.GlassBorderSubtle)

                SummaryLine("Patrimônio final", formatMoneyBRL(state.netWorth))
                SummaryLine("Maior patrimônio", formatMoneyBRL(state.maxNetWorth))
                SummaryLine("Carreira marcante", state.highestJobTitle.ifBlank { state.education.label })
                SummaryLine("Geração", "${state.generation}ª geração")
            }
        }

        if (livingChildren.isNotEmpty()) {
            SectionHeading("CONTINUAR O LEGADO (HERANÇA)")
            livingChildren.forEach { child ->
                LiquidGlassButton(
                    onClick = { onContinueAsChild(child) },
                    isActive = true,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "Continuar como ${child.name} (herda ${formatMoneyBRL(state.netWorth.coerceAtLeast(0.0), compact = true)})",
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = VidaColors.ActiveText
                    )
                }
            }
        }

        LiquidGlassButton(
            onClick = onStartFresh,
            isActive = livingChildren.isEmpty(),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
        ) {
            Text(
                "Começar Nova Vida",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = if (livingChildren.isEmpty()) VidaColors.ActiveText else VidaColors.TextPrimary
            )
        }

        Spacer(Modifier.height(bottomInset + 24.dp))
    }
}

package app.isiteki

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { App() }
    }
}

enum class Tab(val label: String, val icon: String) { Hoy("Hoy", I.sun), Inbox("Inbox", I.inbox), Racha("Racha", I.flame) }

/** An inner screen on top of the tabs. */
enum class Inner { None, Day, Later, Profile }

@Composable
fun App(store: Store = viewModel()) {
    if (!store.signedIn) {
        SignIn(store)
        return
    }
    var tab by rememberSaveable { mutableStateOf(Tab.Hoy) }
    var inner by rememberSaveable { mutableStateOf(Inner.None) }
    val keyboardOpen = WindowInsets.ime.getBottom(LocalDensity.current) > 0

    LifecycleResumeEffect(Unit) {
        store.refresh()
        onPauseOrDispose { }
    }
    BackHandler(inner != Inner.None) {
        if (inner == Inner.Day) store.closeDay()
        inner = Inner.None
    }
    fun openDay(day: String) { store.open(day); inner = Inner.Day }

    Column(Modifier.fillMaxSize().background(C.bg).systemBarsPadding().imePadding()) {
        if (store.offline) {
            Text(if (store.waiting > 0) "Sin conexión. ${store.waiting} por enviar. Puedes seguir anotando." else "Sin conexión. Puedes seguir anotando.", Modifier.fillMaxWidth().background(C.ink).padding(12.dp),
                style = T.second, color = androidx.compose.ui.graphics.Color.White)
        }
        Box(Modifier.weight(1f)) {
            when (inner) {
                Inner.Day -> DayScreen(store, onBack = { store.closeDay(); inner = Inner.None },
                    onConfirmedTomorrow = { store.closeDay(); inner = Inner.None; tab = Tab.Racha })
                Inner.Later -> LaterScreen(store, onBack = { inner = Inner.None })
                Inner.Profile -> ProfileScreen(store, onBack = { inner = Inner.None })
                Inner.None -> when (tab) {
                    Tab.Hoy -> TodayScreen(store, onStreak = { tab = Tab.Racha }, onProfile = { inner = Inner.Profile }, onDay = ::openDay)
                    Tab.Inbox -> InboxScreen(store, onLater = { inner = Inner.Later })
                    Tab.Racha -> StreakScreen(store, onPlan = { openDay(store.tomorrow) })
                }
            }
            Notice(store, Modifier.align(Alignment.BottomCenter))
        }
        val captureDay = if (inner == Inner.Day) store.openDay?.day else null
        if ((inner == Inner.None && tab != Tab.Racha) || inner == Inner.Day) {
            Capture(if (captureDay != null) "Anotar para ${store.openDay?.name}" else "¿Qué tienes en la cabeza?") { store.capture(it, captureDay) }
        }
        if (inner == Inner.None && !keyboardOpen) {
            Row(Modifier.fillMaxWidth().background(C.card).height(68.dp)) {
                Tab.entries.forEach { t ->
                    Column(Modifier.weight(1f).fillMaxSize().clickable { tab = t; if (t == Tab.Racha) store.refresh() },
                        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center) {
                        Icon(t.icon, if (tab == t) C.ink else C.hint)
                        Text(t.label, style = T.small, color = if (tab == t) C.ink else C.hint,
                            fontWeight = if (tab == t) FontWeight.Bold else FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

/** The capture field: write and send. It asks nothing. */
@Composable
fun Capture(hint: String, onSend: (String) -> Unit) {
    var text by rememberSaveable { mutableStateOf("") }
    fun send() { val t = text.trim(); if (t.isNotEmpty()) { onSend(t); text = "" } }
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp).height(52.dp)
            .clip(RoundedCornerShape(26.dp)).background(C.card).padding(start = 8.dp, end = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(36.dp).clip(CircleShape).background(C.ink).clickable { send() }, contentAlignment = Alignment.Center) {
            Icon(I.plus, androidx.compose.ui.graphics.Color.White, 20.dp)
        }
        GapW(12.dp)
        Box(Modifier.weight(1f)) {
            if (text.isEmpty()) Text(hint, style = T.row, color = C.hint, fontWeight = FontWeight.Medium, maxLines = 1)
            BasicTextField(
                value = text, onValueChange = { text = it }, singleLine = true, textStyle = T.row.copy(fontWeight = FontWeight.Medium),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { send() }), modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

/** One line saying what happened, with "Deshacer" when it can be undone. */
@Composable
fun Notice(store: Store, modifier: Modifier = Modifier) {
    val text = store.notice ?: return
    LaunchedEffect(text) {
        delay(5000)
        store.notice = null
        store.undo = null
    }
    Row(
        modifier.fillMaxWidth().padding(12.dp).clip(RoundedCornerShape(18.dp)).background(C.ink).padding(start = 16.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text, Modifier.weight(1f).padding(vertical = 14.dp), style = T.second, color = androidx.compose.ui.graphics.Color.White)
        val undo = store.undo
        if (undo != null) {
            Quiet("Deshacer", androidx.compose.ui.graphics.Color.White) { store.notice = null; store.undo = null; undo() }
        }
    }
}

@Composable
fun SignIn(store: Store) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    Column(Modifier.fillMaxSize().background(C.bg).systemBarsPadding().padding(24.dp), verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center) {
        Text("Isiteki", style = T.screen)
        Gap(8.dp)
        Text("Pocas cosas, bien elegidas.", style = T.second)
        Gap(32.dp)
        if (BuildConfig.GOOGLE_WEB_CLIENT_ID.isNotEmpty()) {
            MainButton("Continuar con Google") { Google.signIn(context, scope, store) }
            Gap(12.dp)
            Text("No hay contraseña. Usamos tu cuenta de Google solo para saber quién eres.", style = T.second)
        }
        if (BuildConfig.DEBUG) {
            // Local accounts of the Docker base, to try the app without Google.
            Gap(24.dp)
            Text("Cuentas de prueba locales", style = T.small)
            Gap(8.dp)
            Chip("Entrar como Jesús (prueba)", modifier = Modifier.fillMaxWidth()) { store.signInLocal("jesus@isiteki.local") }
            Gap(8.dp)
            Chip("Entrar como Julio (prueba)", modifier = Modifier.fillMaxWidth()) { store.signInLocal("julio@isiteki.local") }
        }
        store.notice?.let { Gap(16.dp); Text(it, style = T.second, color = C.danger) }
    }
}

package app.isiteki

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

// DEBUG BUILD ONLY. Fictitious accounts of the local Docker base
// (supabase/seed.sql), to try the app without Google. The password is not a
// secret: these accounts exist only on the developer's own machine. None of
// this is compiled into the real app.
private const val LOCAL_PASSWORD = "isiteki-local"

@Composable
fun DevSignIn(store: Store) {
    Gap(24.dp)
    Text("Cuentas de prueba locales", style = T.small)
    Gap(8.dp)
    Card { Quiet("Entrar como Jesús (prueba)", modifier = Modifier.fillMaxWidth()) { store.signInWithPassword("jesus@isiteki.local", LOCAL_PASSWORD) } }
    Gap(8.dp)
    Card { Quiet("Entrar como Julio (prueba)", modifier = Modifier.fillMaxWidth()) { store.signInWithPassword("julio@isiteki.local", LOCAL_PASSWORD) } }
}

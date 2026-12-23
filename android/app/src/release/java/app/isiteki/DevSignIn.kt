package app.isiteki

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp

/**
 * The real app enters with Google. Until Google is set up, Jesús's own
 * account can enter with email and password, only if the build turns it on
 * (release.passwordSignIn=true in local.properties). The service still
 * creates no accounts: only the ones made by hand can enter.
 */
@Composable
fun DevSignIn(store: Store) {
    if (!BuildConfig.PASSWORD_SIGN_IN) return
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    fun go() { if (email.isNotBlank() && password.isNotEmpty() && !store.signingIn) store.signInWithPassword(email.trim(), password) }
    Field(email, "Correo", KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next)) { email = it }
    Gap(12.dp)
    Field(password, "Contraseña", KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done), secret = true, onDone = { go() }) { password = it }
    Gap(16.dp)
    MainButton(if (store.signingIn) "Entrando…" else "Entrar", enabled = email.isNotBlank() && password.isNotEmpty() && !store.signingIn) { go() }
}

@Composable
private fun Field(value: String, hint: String, keyboard: KeyboardOptions, secret: Boolean = false, onDone: () -> Unit = {}, onChange: (String) -> Unit) {
    Box(
        Modifier.fillMaxWidth().height(56.dp).clip(RoundedCornerShape(18.dp)).background(C.card).padding(horizontal = 16.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        if (value.isEmpty()) Text(hint, style = T.row, color = C.hint)
        BasicTextField(
            value = value, onValueChange = onChange, singleLine = true, textStyle = T.row,
            keyboardOptions = keyboard, keyboardActions = KeyboardActions(onDone = { onDone() }),
            visualTransformation = if (secret) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
            modifier = Modifier.fillMaxWidth().named(hint),
        )
    }
}

package app.isiteki

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * "Continuar con Google". Needs google.webClientId in local.properties and
 * the Google provider turned on in the service. Not tried yet: the local
 * Docker base has no Google project behind it.
 */
object Google {
    fun signIn(context: Context, scope: CoroutineScope, store: Store) {
        scope.launch {
            try {
                val option = GetGoogleIdOption.Builder()
                    .setServerClientId(BuildConfig.GOOGLE_WEB_CLIENT_ID)
                    .setFilterByAuthorizedAccounts(false)
                    .build()
                val result = CredentialManager.create(context)
                    .getCredential(context, GetCredentialRequest.Builder().addCredentialOption(option).build())
                store.signInWithGoogle(GoogleIdTokenCredential.createFrom(result.credential.data).idToken)
            } catch (e: androidx.credentials.exceptions.GetCredentialCancellationException) {
                // The person closed the list of accounts: nothing failed.
            } catch (e: Exception) {
                store.notice = "No pudimos entrar con Google. Prueba otra vez."
            }
        }
    }
}

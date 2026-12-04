package com.example.loginapp.repository

import android.app.Activity
import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.NoCredentialException
import com.example.loginapp.model.User
import com.example.loginapp.model.UserRole
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.OAuthProvider
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.tasks.await

class AuthRepository {

    private val firebaseAuth = Firebase.auth

    private val mockUsers = mutableMapOf(
        "admin@guardian.test" to ("123456" to User("admin@guardian.test", UserRole.ADMIN, "Administrador")),
        "supervisor@guardian.test" to ("123456" to User("supervisor@guardian.test", UserRole.SUPERVISOR, "Supervisor")),
        "operador@guardian.test" to ("123456" to User("operador@guardian.test", UserRole.OPERADOR, "Operador"))
    )

    fun getCurrentUser(): FirebaseUser? {
        return firebaseAuth.currentUser
    }

    suspend fun login(email: String, password: String): Result<User> {
        return try {
            val authResult = firebaseAuth.signInWithEmailAndPassword(email.trim(), password).await()
            val firebaseUser = authResult.user ?: return Result.failure(Exception("Usuario no encontrado"))

            firebaseUser.reload().await()

            val providers = firebaseUser.providerData.map { it.providerId }
            val isOAuthUser = providers.contains("google.com") || providers.contains("apple.com")
            val isPasswordOnlyUser = providers.contains("password") && !isOAuthUser

            if (isPasswordOnlyUser && !firebaseUser.isEmailVerified) {
                return Result.failure(Exception("Debes verificar tu correo antes de iniciar sesión."))
            }

            val user = User(
                email = firebaseUser.email ?: email,
                role = UserRole.OPERADOR,
                name = firebaseUser.displayName ?: "Usuario"
            )

            Result.success(user)
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Credenciales incorrectas o usuario no registrado."))
        }
    }

    suspend fun registerWithEmail(name: String, email: String, password: String): Result<User> {
        return try {
            val cleanEmail = email.trim().lowercase()

            val authResult = firebaseAuth.createUserWithEmailAndPassword(cleanEmail, password).await()
            val firebaseUser = authResult.user ?: return Result.failure(Exception("No se pudo crear el usuario"))

            val profileUpdates = UserProfileChangeRequest.Builder()
                .setDisplayName(name.trim())
                .build()
            firebaseUser.updateProfile(profileUpdates).await()

            firebaseUser.sendEmailVerification().await()

            val newUser = User(
                email = cleanEmail,
                role = UserRole.OPERADOR,
                name = name.trim()
            )

            Result.success(newUser)
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Error al registrar el usuario."))
        }
    }

    // Login con Google: usa CredentialManager y, si no hay cuentas en el dispositivo, abre el flujo web OAuth
    suspend fun loginWithGoogle(context: Context, webClientId: String = ""): Result<User> {
        return try {
            val credentialManager = CredentialManager.create(context)

            val signInWithGoogleOption = GetSignInWithGoogleOption.Builder(webClientId)
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(signInWithGoogleOption)
                .build()

            val result = credentialManager.getCredential(context = context, request = request)
            val credential = result.credential

            val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
            val firebaseCredential = GoogleAuthProvider.getCredential(googleIdTokenCredential.idToken, null)

            val authResult = firebaseAuth.signInWithCredential(firebaseCredential).await()
            val firebaseUser = authResult.user

            val user = User(
                email = firebaseUser?.email ?: "",
                role = UserRole.OPERADOR,
                name = firebaseUser?.displayName ?: "Usuario Google"
            )
            Result.success(user)
        } catch (e: NoCredentialException) {
            // Fallback: Si el dispositivo/emulador no tiene cuentas de Google configuradas, abre el inicio web
            val activity = context as? Activity
                ?: return Result.failure(Exception("No se pudo iniciar el flujo alternativo de Google."))
            loginWithGoogleWebFallback(activity)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun loginWithGoogleWebFallback(activity: Activity): Result<User> {
        return try {
            val provider = OAuthProvider.newBuilder("google.com")
            provider.scopes = listOf("email", "profile")

            val pendingResultTask = firebaseAuth.pendingAuthResult
            val authResult = if (pendingResultTask != null) {
                pendingResultTask.await()
            } else {
                firebaseAuth.startActivityForSignInWithProvider(activity, provider.build()).await()
            }

            val firebaseUser = authResult.user
            val user = User(
                email = firebaseUser?.email ?: "",
                role = UserRole.OPERADOR,
                name = firebaseUser?.displayName ?: "Usuario Google"
            )
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun linkPasswordToGoogleUser(password: String): Result<Unit> {
        return try {
            val user = firebaseAuth.currentUser ?: throw Exception("No hay usuario autenticado")
            val email = user.email ?: throw Exception("El usuario no tiene correo asociado")

            val credential = EmailAuthProvider.getCredential(email, password)
            user.linkWithCredential(credential).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun loginWithApple(activity: Activity): Result<User> {
        return try {
            val provider = OAuthProvider.newBuilder("apple.com")
            provider.scopes = listOf("email", "name")

            val pendingResultTask = firebaseAuth.pendingAuthResult
            val authResult = if (pendingResultTask != null) {
                pendingResultTask.await()
            } else {
                firebaseAuth.startActivityForSignInWithProvider(activity, provider.build()).await()
            }

            val firebaseUser = authResult.user
            val user = User(
                email = firebaseUser?.email ?: "apple_user@app.com",
                role = UserRole.OPERADOR,
                name = firebaseUser?.displayName ?: "Usuario Apple"
            )
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
package com.nicolasbernal.codebase.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions

// todo lo que habla con Firebase: cuentas (Auth) y progreso/ranking (Firestore)
// los callbacks reciben null si salió bien, o el mensaje de error
object Cloud {
    private val auth get() = FirebaseAuth.getInstance()
    private val db get() = FirebaseFirestore.getInstance()

    fun isSignedIn(): Boolean = auth.currentUser != null
    fun currentUid(): String? = auth.currentUser?.uid

    // crear cuenta nueva con correo y contraseña
    fun register(name: String, email: String, password: String, role: UserRole, onDone: (String?) -> Unit) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener { startProfile(it.user!!, role, name, onDone) }
            .addOnFailureListener { onDone(friendly(it)) }
    }

    // entrar con una cuenta que ya existe
    fun login(email: String, password: String, onDone: (String?) -> Unit) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener { startProfile(it.user!!, UserRole.STUDENT, "", onDone) }
            .addOnFailureListener { onDone(friendly(it)) }
    }

    // entrar con Google (idToken lo entrega el selector de cuentas)
    fun loginWithGoogle(idToken: String, role: UserRole, onDone: (String?) -> Unit) {
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        auth.signInWithCredential(credential)
            .addOnSuccessListener { startProfile(it.user!!, role, it.user?.displayName ?: "", onDone) }
            .addOnFailureListener { onDone(friendly(it)) }
    }

    // después de autenticar: cargamos el perfil de Firestore, o lo creamos si es la primera vez
    private fun startProfile(user: FirebaseUser, role: UserRole, name: String, onDone: (String?) -> Unit) {
        val ref = db.collection("users").document(user.uid)
        ref.get()
            .addOnSuccessListener { snap ->
                if (snap.exists()) {
                    SessionState.applyRemote(snap.data ?: emptyMap())
                } else {
                    val shown = name.ifBlank { user.email?.substringBefore("@") ?: "Estudiante" }
                        .replaceFirstChar { it.uppercase() }
                    SessionState.startNewUser(shown, role)
                }
                SessionState.loggedIn = true
                SessionState.save() // guarda local y sube a Firestore (crea el documento si era nuevo)
                onDone(null)
            }
            .addOnFailureListener {
                auth.signOut()
                onDone("No se pudo cargar tu perfil: ${it.localizedMessage}")
            }
    }

    // al abrir la app con sesión ya iniciada, refresca el progreso desde la nube
    fun refreshProfile() {
        val uid = currentUid() ?: return
        db.collection("users").document(uid).get().addOnSuccessListener { snap ->
            if (snap.exists()) SessionState.applyRemote(snap.data ?: emptyMap())
        }
    }

    // sube el progreso del usuario actual (merge = no borra otros campos)
    fun saveProgress() {
        val uid = currentUid() ?: return
        val data = SessionState.toMap() + mapOf("email" to (auth.currentUser?.email ?: ""))
        db.collection("users").document(uid).set(data, SetOptions.merge())
    }

    // ranking en vivo: los 50 con más XP (se actualiza solo cuando alguien suma puntos)
    fun listenRanking(onChange: (List<RankEntry>) -> Unit): ListenerRegistration =
        db.collection("users")
            .orderBy("xp", Query.Direction.DESCENDING)
            .limit(50)
            .addSnapshotListener { snap, _ ->
                if (snap == null) return@addSnapshotListener
                onChange(
                    snap.documents
                        .filter { it.getString("role") != "TEACHER" }
                        .map { RankEntry(it.getString("name") ?: "Alumno", (it.getLong("xp") ?: 0L).toInt(), it.id) }
                )
            }

    fun signOut() = auth.signOut()

    // mensajes de error en español
    private fun friendly(e: Exception): String = when (e) {
        is FirebaseAuthUserCollisionException -> "Ese correo ya está registrado."
        is FirebaseAuthWeakPasswordException -> "La contraseña es muy débil (mínimo 6 caracteres)."
        is FirebaseAuthInvalidUserException, is FirebaseAuthInvalidCredentialsException -> "Correo o contraseña incorrectos."
        else -> e.localizedMessage ?: "Ocurrió un error, intenta de nuevo."
    }
}
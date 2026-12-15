package com.kharcha.app.data

import android.app.Activity
import android.content.Context
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.google.android.gms.tasks.Task
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.MetadataChanges
import com.kharcha.app.BuildConfig
import com.kharcha.app.core.model.Mandli
import com.kharcha.app.core.model.MandliEntry
import com.kharcha.app.core.model.Member
import com.kharcha.app.platform.Qr
import java.security.SecureRandom
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull

/** The person signed in with Google. */
data class CloudUser(val uid: String, val name: String, val email: String)

/**
 * The one part of Kharcha that is online: Google sign-in and the Mandlis (shared groups).
 *
 * Everything else in the app is files on the phone and never comes near this class. Nothing
 * from your own sheets is ever uploaded. A Mandli has to be online because several phones
 * must see the same list.
 *
 * It uses Firebase: "Auth" checks who you are, "Firestore" is the shared database. Firestore
 * keeps its own copy on the phone, so an expense added with no network shows up at once and
 * is sent by itself when the network is back. That is why saving never waits here.
 *
 * In the database:
 *   mandlis/{id}                 name, currency, code, memberIds, members (uid -> name, upi)
 *   mandlis/{id}/entries/{id}    one expense or payment (see MandliEntry)
 *   invites/{code}               which Mandli a join code belongs to
 * Who may read and write what is decided by `firestore.rules` at the top of the repo.
 */
class Cloud(context: Context, private val scope: CoroutineScope, private val now: () -> Long) {

    private val appContext = context.applicationContext

    /** False in a build made without `app/google-services.json`: there is no cloud to talk to. */
    val available: Boolean

    private var auth: FirebaseAuth? = null
    private var db: FirebaseFirestore? = null

    private val userState = MutableStateFlow<CloudUser?>(null)
    val user: StateFlow<CloudUser?> = userState

    /** The Mandlis you are in. Null while the first answer is still on its way. */
    private val mandliState = MutableStateFlow<List<Mandli>?>(null)
    val mandlis: StateFlow<List<Mandli>?> = mandliState

    /** Things that went wrong in the background ("could not save"), for the screen to show. */
    private val problemFlow = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val problems: SharedFlow<String> = problemFlow

    private var mandliListener: ListenerRegistration? = null

    init {
        val configured = BuildConfig.FIREBASE_PROJECT.isNotBlank() && BuildConfig.FIREBASE_APP.isNotBlank() && BuildConfig.FIREBASE_KEY.isNotBlank()
        var ready = false
        if (configured) {
            ready = runCatching {
                if (FirebaseApp.getApps(appContext).isEmpty()) {
                    val options = FirebaseOptions.Builder()
                        .setProjectId(BuildConfig.FIREBASE_PROJECT)
                        .setApplicationId(BuildConfig.FIREBASE_APP)
                        .setApiKey(BuildConfig.FIREBASE_KEY)
                        .build()
                    FirebaseApp.initializeApp(appContext, options)
                }
                val firebaseAuth = FirebaseAuth.getInstance()
                auth = firebaseAuth
                db = FirebaseFirestore.getInstance()
                // Called now, and again whenever someone signs in or out.
                firebaseAuth.addAuthStateListener { state -> onUser(state.currentUser) }
            }.isSuccess
        }
        available = ready
        if (!ready) mandliState.value = emptyList()
    }

    private fun onUser(firebaseUser: FirebaseUser?) {
        mandliListener?.remove()
        mandliListener = null
        if (firebaseUser == null) {
            userState.value = null
            mandliState.value = emptyList()
            return
        }
        val name = firebaseUser.displayName?.takeIf { it.isNotBlank() } ?: firebaseUser.email?.substringBefore('@') ?: "Me"
        userState.value = CloudUser(firebaseUser.uid, name, firebaseUser.email.orEmpty())
        mandliState.value = null
        mandliListener = db?.collection("mandlis")
            ?.whereArrayContains("memberIds", firebaseUser.uid)
            ?.addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    mandliState.value = snapshot.documents.mapNotNull { mandliOf(it) }.sortedBy { it.name.lowercase() }
                } else if (mandliState.value == null) {
                    mandliState.value = emptyList()
                }
            }
    }

    // ---------------------------------------------------------------------------------------
    // Signing in and out
    // ---------------------------------------------------------------------------------------

    /**
     * Shows Android's "choose a Google account" sheet and signs in with the one picked.
     * Returns null when it worked, an empty text when the person closed the sheet, and
     * otherwise a sentence saying what went wrong.
     */
    suspend fun signIn(activity: Activity): String? {
        val firebaseAuth = auth
        if (firebaseAuth == null || BuildConfig.GOOGLE_WEB_CLIENT.isBlank()) return "Sign-in is not set up in this build of Kharcha."
        return try {
            val option = GetSignInWithGoogleOption.Builder(BuildConfig.GOOGLE_WEB_CLIENT).build()
            val request = GetCredentialRequest.Builder().addCredentialOption(option).build()
            val credential = CredentialManager.create(activity).getCredential(activity, request).credential
            if (credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(credential.data).idToken
                firebaseAuth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                null
            } else {
                "That account cannot be used here."
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (closed: GetCredentialCancellationException) {
            ""
        } catch (problem: Exception) {
            "Could not sign in. Check the internet and try again."
        }
    }

    fun signOut() {
        auth?.signOut()
        // Also forget the account in Android's picker, so the next sign-in asks which one to use.
        scope.launch { runCatching { CredentialManager.create(appContext).clearCredentialState(ClearCredentialStateRequest()) } }
    }

    /**
     * Deletes the account for good: you leave every Mandli, your name there becomes
     * "Former member", and the sign-in itself is removed. Expenses you added stay, because
     * they are the other members' records too. Returns null when done, or what went wrong.
     */
    suspend fun deleteAccount(): String? {
        val firebaseUser = auth?.currentUser ?: return null
        val store = db ?: return null
        val uid = firebaseUser.uid
        val left = try {
            withTimeoutOrNull(20_000L) {
                for (mandli in mandliState.value.orEmpty()) {
                    store.collection("mandlis").document(mandli.id).update(
                        mapOf(
                            "memberIds" to FieldValue.arrayRemove(uid),
                            "members.$uid" to mapOf("name" to "Former member", "upi" to ""),
                        ),
                    ).await()
                }
                true
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (problem: Exception) {
            false
        }
        if (left != true) return "Could not reach the server. Connect to the internet and try again."
        return try {
            firebaseUser.delete().await()
            runCatching { CredentialManager.create(appContext).clearCredentialState(ClearCredentialStateRequest()) }
            null
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (stale: FirebaseAuthRecentLoginRequiredException) {
            "For your safety Google wants a fresh sign-in first: sign out, sign in again, then delete."
        } catch (problem: Exception) {
            "The account could not be deleted. Try again in a moment."
        }
    }

    // ---------------------------------------------------------------------------------------
    // Mandlis
    // ---------------------------------------------------------------------------------------

    /** Makes a new Mandli with you as its first member. Returns its id, or null if nobody is signed in. */
    fun createMandli(name: String, currency: String, upi: String): String? {
        val store = db ?: return null
        val me = userState.value ?: return null
        val mandli = store.collection("mandlis").document()
        val code = newCode()
        val batch = store.batch()
        batch.set(
            mandli,
            mapOf(
                "name" to name,
                "currency" to currency,
                "code" to code,
                "memberIds" to listOf(me.uid),
                "members" to mapOf(me.uid to mapOf("name" to me.name, "upi" to upi)),
                "createdBy" to me.uid,
                "createdAt" to now(),
            ),
        )
        batch.set(store.collection("invites").document(code), mapOf("mandli" to mandli.id, "createdBy" to me.uid))
        batch.commit().addOnFailureListener { problemFlow.tryEmit("The Mandli could not be saved. Try making it again.") }
        return mandli.id
    }

    /** Joins the Mandli this code belongs to. Needs the internet: the code is looked up on the server. */
    suspend fun join(typed: String, upi: String): Result<String> {
        val store = db
        val me = userState.value
        if (store == null || me == null) return Result.failure(IllegalStateException("Sign in first."))
        val code = Qr.clean(typed)
        if (code.length != Qr.CODE_LENGTH) return Result.failure(IllegalArgumentException("A code has ${Qr.CODE_LENGTH} letters and digits."))
        return try {
            // Null means the 15 seconds ran out: the server never answered.
            val id = withTimeoutOrNull(15_000L) {
                val invite = store.collection("invites").document(code).get().await()
                val found = invite.getString("mandli") ?: throw IllegalArgumentException("No Mandli has that code. Check it and try again.")
                store.collection("mandlis").document(found).update(
                    mapOf(
                        "memberIds" to FieldValue.arrayUnion(me.uid),
                        "members.${me.uid}" to mapOf("name" to me.name, "upi" to upi),
                    ),
                ).await()
                found
            }
            if (id == null) Result.failure(IllegalStateException("Joining needs the internet. Connect and try again.")) else Result.success(id)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (wrong: IllegalArgumentException) {
            Result.failure(wrong)
        } catch (problem: Exception) {
            Result.failure(IllegalStateException("Could not join. Check the internet and the code."))
        }
    }

    fun rename(mandliId: String, name: String) {
        db?.collection("mandlis")?.document(mandliId)?.update("name", name)?.addOnFailureListener { problemFlow.tryEmit("The name could not be changed.") }
    }

    /** You leave; the Mandli and its expenses stay for the others, and your name stays on the old expenses. */
    fun leave(mandliId: String) {
        val uid = userState.value?.uid ?: return
        db?.collection("mandlis")?.document(mandliId)?.update("memberIds", FieldValue.arrayRemove(uid))
            ?.addOnFailureListener { problemFlow.tryEmit("Could not leave the Mandli. Try again.") }
    }

    /** Puts your UPI address (or takes it away, with an empty text) in every Mandli you are in. */
    fun shareUpi(upi: String) {
        val uid = userState.value?.uid ?: return
        val store = db ?: return
        for (mandli in mandliState.value.orEmpty()) {
            store.collection("mandlis").document(mandli.id).update("members.$uid.upi", upi)
        }
    }

    // ---------------------------------------------------------------------------------------
    // Expenses and payments
    // ---------------------------------------------------------------------------------------

    /** The entries of one Mandli, newest first, kept up to date while someone is watching. Null until the first answer. */
    fun entries(mandliId: String): Flow<List<MandliEntry>?> {
        val store = db ?: return flowOf(emptyList())
        return callbackFlow {
            val listener = store.collection("mandlis").document(mandliId).collection("entries")
                // INCLUDE: also tell us when a waiting entry reaches the server, so its "waiting" mark can go.
                .addSnapshotListener(MetadataChanges.INCLUDE) { snapshot, problem ->
                    if (snapshot != null) {
                        trySend(snapshot.documents.mapNotNull { entryOf(it) }.filter { !it.deleted }.sortedByDescending { it.at })
                    } else if (problem != null) {
                        trySend(emptyList())
                    }
                }
            awaitClose { listener.remove() }
        }
    }

    /** Saves a new entry (blank id) or a changed one. Returns its id. Works offline. */
    fun saveEntry(mandliId: String, entry: MandliEntry): String? {
        val store = db ?: return null
        val me = userState.value ?: return null
        val entries = store.collection("mandlis").document(mandliId).collection("entries")
        val document = if (entry.id.isBlank()) entries.document() else entries.document(entry.id)
        document.set(
            mapOf(
                "settle" to entry.settle,
                "note" to entry.note,
                "amount" to entry.amount,
                "paidBy" to entry.paidBy,
                "shares" to entry.shares,
                "at" to entry.at,
                "by" to entry.by.ifBlank { me.uid },
                "editedAt" to now(),
                "deleted" to false,
            ),
        ).addOnFailureListener { problemFlow.tryEmit("That could not be saved to the Mandli.") }
        return document.id
    }

    /** Hides an entry from everyone (`deleted = true`), so "Undo" can bring it back. */
    fun setDeleted(mandliId: String, entryId: String, deleted: Boolean) {
        db?.collection("mandlis")?.document(mandliId)?.collection("entries")?.document(entryId)
            ?.update("deleted", deleted, "editedAt", now())
            ?.addOnFailureListener { problemFlow.tryEmit("That could not be changed in the Mandli.") }
    }

    // ---------------------------------------------------------------------------------------
    // Reading what the database sends back
    // ---------------------------------------------------------------------------------------

    private fun mandliOf(document: DocumentSnapshot): Mandli? = runCatching {
        val ids = (document.get("memberIds") as? List<*>).orEmpty().filterIsInstance<String>()
        val people = (document.get("members") as? Map<*, *>).orEmpty()
        fun member(uid: String): Member {
            val info = people[uid] as? Map<*, *>
            return Member(uid, (info?.get("name") as? String)?.takeIf { it.isNotBlank() } ?: "Member", (info?.get("upi") as? String).orEmpty())
        }
        Mandli(
            id = document.id,
            name = document.getString("name").orEmpty().ifBlank { "Mandli" },
            currency = document.getString("currency")?.takeIf { it.isNotBlank() } ?: "INR",
            code = document.getString("code").orEmpty(),
            members = ids.map { member(it) },
            past = people.keys.filterIsInstance<String>().filter { it !in ids }.map { member(it) },
            createdBy = document.getString("createdBy").orEmpty(),
            createdAt = document.getLong("createdAt") ?: 0L,
        )
    }.getOrNull()

    private fun entryOf(document: DocumentSnapshot): MandliEntry? = runCatching {
        val shares = HashMap<String, Long>()
        (document.get("shares") as? Map<*, *>)?.forEach { (uid, share) ->
            if (uid is String && share is Number) shares[uid] = share.toLong()
        }
        MandliEntry(
            id = document.id,
            settle = document.getBoolean("settle") ?: false,
            note = document.getString("note").orEmpty(),
            amount = document.getLong("amount") ?: 0L,
            paidBy = document.getString("paidBy").orEmpty(),
            shares = shares,
            at = document.getLong("at") ?: 0L,
            by = document.getString("by").orEmpty(),
            editedAt = document.getLong("editedAt") ?: 0L,
            deleted = document.getBoolean("deleted") ?: false,
            waiting = document.metadata.hasPendingWrites(),
        )
    }.getOrNull()

    private fun newCode(): String {
        val random = SecureRandom()
        return (1..Qr.CODE_LENGTH).map { Qr.ALPHABET[random.nextInt(Qr.ALPHABET.length)] }.joinToString("")
    }
}

/** Waits for one of Google's "Task" results the coroutine way, without another library. */
private suspend fun <T> Task<T>.await(): T = suspendCancellableCoroutine { continuation ->
    addOnCompleteListener { task ->
        val problem = task.exception
        when {
            problem != null -> continuation.resumeWithException(problem)
            task.isCanceled -> continuation.cancel()
            else -> continuation.resume(task.result)
        }
    }
}

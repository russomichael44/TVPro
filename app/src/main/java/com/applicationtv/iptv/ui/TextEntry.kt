package com.applicationtv.iptv.ui

import android.app.AlertDialog
import android.text.InputType
import android.util.TypedValue
import android.view.KeyEvent
import android.view.WindowManager
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.FrameLayout
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/*
 * Saisie de texte sur TV et décodeur (Fire TV, Android TV…).
 *
 * Les claviers des téléviseurs (celui de la clé Fire TV notamment) s'affichent en plein écran
 * et fonctionnent mal avec les champs Compose : le bouton « Suivant » ne fait rien et le texte
 * peut disparaître au retour. Sur ces appareils, chaque champ est donc une case que l'on
 * sélectionne à la télécommande ; OK ouvre une fenêtre avec une vraie zone de texte Android,
 * gérée correctement par tous les claviers. « Suivant » passe au champ suivant et la touche
 * Retour referme la fenêtre en gardant ce qui a été écrit.
 */

/** Appareil TV ou sans écran tactile : saisie dans une fenêtre (voir plus haut). */
@Composable
fun rememberTvTextEntry(): Boolean {
    val context = LocalContext.current
    return remember { prefersPhoneEntry(context) }
}

/** Type de texte : choisit le clavier (adresse, identifiant sans majuscule automatique…). */
enum class EntryKind { NAME, URL, USERNAME, PASSWORD, SEARCH }

/** Ce que fait le bouton d'action du clavier. */
enum class EntryAction { NEXT, DONE, SEARCH }

/** Comment la fenêtre de saisie s'est fermée. */
enum class EntryExit {
    /** Bouton « Suivant » / « OK » du clavier ou de la fenêtre. */
    ACTION,

    /** Touche Retour ou bouton « Fermer » : le texte est gardé. */
    CLOSED,
}

/** Fenêtre de saisie à afficher ; [key] identifie le champ. */
data class EntryRequest(
    val key: String,
    val title: String,
    val value: String,
    val kind: EntryKind,
    val action: EntryAction,
    val hint: String? = null,
    /** Libellé du bouton d'action (« Suivant », « Enregistrer et ouvrir »…). */
    val actionLabel: String = when (action) {
        EntryAction.NEXT -> "Suivant"
        EntryAction.DONE -> "OK"
        EntryAction.SEARCH -> "Rechercher"
    },
)

/**
 * Affiche la fenêtre de saisie tant que [request] n'est pas null. [onResult] reçoit le texte
 * écrit, quelle que soit la façon dont la fenêtre se ferme.
 */
@Composable
fun TvTextDialog(request: EntryRequest?, onResult: (EntryRequest, String, EntryExit) -> Unit) {
    val context = LocalContext.current
    val currentOnResult by rememberUpdatedState(onResult)
    DisposableEffect(request) {
        if (request == null) return@DisposableEffect onDispose { }
        var finished = false
        val builder = AlertDialog.Builder(context, android.R.style.Theme_Material_Dialog_Alert)
        val edit = EditText(builder.context).apply {
            setText(request.value)
            hint = request.hint
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 22f)
            inputType = inputTypeOf(request.kind)
            imeOptions = when (request.action) {
                EntryAction.NEXT -> EditorInfo.IME_ACTION_NEXT
                EntryAction.DONE -> EditorInfo.IME_ACTION_DONE
                EntryAction.SEARCH -> EditorInfo.IME_ACTION_SEARCH
            }
            if (request.kind == EntryKind.URL) {
                // Les longs liens passent à la ligne au lieu de défiler.
                setHorizontallyScrolling(false)
                maxLines = 4
            } else {
                setSingleLine(true)
            }
            setSelection(text.length)
        }

        fun finish(exit: EntryExit) {
            if (finished) return
            finished = true
            currentOnResult(request, edit.text.toString(), exit)
        }

        val dialog = builder
            .setTitle(request.title)
            .setView(
                FrameLayout(builder.context).apply {
                    val pad = (20 * resources.displayMetrics.density).toInt()
                    setPadding(pad, pad / 2, pad, 0)
                    addView(edit)
                },
            )
            .setPositiveButton(request.actionLabel) { _, _ -> finish(EntryExit.ACTION) }
            .setNegativeButton("Fermer") { _, _ -> finish(EntryExit.CLOSED) }
            .setOnDismissListener { finish(EntryExit.CLOSED) }
            .create()
        edit.setOnEditorActionListener { _, actionId, event ->
            val enterKey = event != null && event.keyCode == KeyEvent.KEYCODE_ENTER && event.action == KeyEvent.ACTION_DOWN
            val action = actionId == EditorInfo.IME_ACTION_NEXT || actionId == EditorInfo.IME_ACTION_DONE ||
                actionId == EditorInfo.IME_ACTION_SEARCH || actionId == EditorInfo.IME_ACTION_GO ||
                actionId == EditorInfo.IME_ACTION_SEND
            if (action || enterKey) {
                finish(EntryExit.ACTION)
                dialog.dismiss()
                true
            } else {
                false
            }
        }
        // Le clavier s'ouvre tout de suite.
        dialog.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE)
        dialog.show()
        edit.requestFocus()

        onDispose {
            finished = true
            if (dialog.isShowing) dialog.dismiss()
        }
    }
}

private fun inputTypeOf(kind: EntryKind): Int = when (kind) {
    EntryKind.NAME -> InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
    EntryKind.URL -> InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_URI or InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
    // Pas de majuscule automatique ni de correction : les identifiants sont écrits tels quels,
    // et le mot de passe reste visible pendant la saisie à la télécommande.
    EntryKind.USERNAME, EntryKind.PASSWORD ->
        InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD or InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
    EntryKind.SEARCH -> InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
}

/** Case d'un champ sur TV : titre, valeur actuelle ; OK ouvre la fenêtre de saisie. */
@Composable
fun TvEntryRow(
    label: String,
    value: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    masked: Boolean = false,
    focusRequester: FocusRequester? = null,
) {
    FocusCard(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().heightIn(min = 64.dp),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        focusRequester = focusRequester,
        focusScale = 1.02f,
    ) {
        Row(Modifier.padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(label, style = MaterialTheme.typography.bodySmall, color = AppColors.TextSecondary)
                val shown = when {
                    value.isEmpty() -> placeholder ?: "Appuyez sur OK pour écrire"
                    masked -> "•".repeat(value.length.coerceAtMost(24))
                    else -> value
                }
                Text(
                    shown,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = if (value.isEmpty()) FontWeight.Normal else FontWeight.SemiBold,
                    color = if (value.isEmpty()) Color.White.copy(alpha = 0.55f) else Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(12.dp))
            Icon(Icons.Filled.Edit, contentDescription = "Modifier")
        }
    }
}

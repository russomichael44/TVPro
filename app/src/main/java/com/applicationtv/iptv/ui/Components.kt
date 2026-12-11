package com.applicationtv.iptv.ui

import android.util.MalformedJsonException
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.applicationtv.iptv.data.AccessDeniedException
import com.applicationtv.iptv.data.AccountStatusException
import com.applicationtv.iptv.data.AuthException
import com.applicationtv.iptv.data.EmptyPlaylistException
import com.applicationtv.iptv.data.HttpStatusException
import com.applicationtv.iptv.data.InvalidServerException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.net.ssl.SSLException

// ---------------------------------------------------------------- Chargement

sealed interface LoadState<out T> {
    data object Loading : LoadState<Nothing>
    data class Error(val message: String) : LoadState<Nothing>
    data class Ready<T>(val data: T) : LoadState<T>
}

class Loadable<T>(val state: LoadState<T>, val retry: () -> Unit)

/** Charge des données (avec bouton « Réessayer » en cas d'erreur). */
@Composable
fun <T> rememberLoadable(vararg keys: Any?, loader: suspend () -> T): Loadable<T> {
    var attempt by remember(*keys) { mutableIntStateOf(0) }
    val state by produceState<LoadState<T>>(LoadState.Loading, *keys, attempt) {
        value = LoadState.Loading
        value = try {
            LoadState.Ready(loader())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            LoadState.Error(e.toUserMessage())
        }
    }
    return Loadable(state) { attempt++ }
}

fun Throwable.toUserMessage(): String = when (this) {
    is AuthException -> "Identifiant ou mot de passe incorrect."
    is AccountStatusException -> when (status.lowercase()) {
        "expired" -> "Votre abonnement a expiré. Contactez votre fournisseur."
        "banned" -> "Votre compte a été suspendu. Contactez votre fournisseur."
        else -> "Votre compte est désactivé. Contactez votre fournisseur."
    }
    is InvalidServerException -> "L'adresse saisie est invalide (elle doit commencer par http:// ou https://)."
    is AccessDeniedException -> "Accès refusé par le serveur : lien invalide ou abonnement expiré."
    is EmptyPlaylistException -> "Aucune chaîne trouvée : ce lien ne semble pas être une liste M3U valide."
    is HttpStatusException -> "Le serveur a répondu avec une erreur (code $code)."
    is UnknownHostException -> "Serveur introuvable. Vérifiez votre connexion Internet."
    is SocketTimeoutException -> "Le serveur met trop de temps à répondre. Réessayez."
    is ConnectException -> "Impossible de joindre le serveur."
    is SSLException -> "Erreur de connexion sécurisée avec le serveur."
    is MalformedJsonException, is IllegalStateException, is NumberFormatException ->
        "La réponse du serveur est illisible."
    is IOException -> "Erreur réseau : ${message ?: javaClass.simpleName}"
    else -> "Erreur inattendue : ${message ?: javaClass.simpleName}"
}

/** Demande le focus (télécommande) dès que l'élément est affiché. */
suspend fun FocusRequester.requestFocusSafely() {
    repeat(10) {
        delay(50)
        try {
            requestFocus()
            return
        } catch (e: IllegalStateException) {
            // pas encore affiché
        }
    }
}

// ---------------------------------------------------------------- Éléments

/**
 * Carte cliquable bien visible à la télécommande : agrandie, colorée et
 * entourée de blanc lorsqu'elle a le focus.
 */
@Composable
fun FocusCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(12.dp),
    color: Color = MaterialTheme.colorScheme.surface,
    focusedColor: Color = LocalPalette.current.accent,
    focusRequester: FocusRequester? = null,
    focusScale: Float = 1.04f,
    contentAlignment: Alignment = Alignment.TopStart,
    contentColor: Color = Color.White,
    content: @Composable BoxScope.() -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val scale by animateFloatAsState(if (focused) focusScale else 1f, label = "focusScale")
    Surface(
        onClick = onClick,
        modifier = modifier
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
        shape = shape,
        color = if (focused) focusedColor else color,
        // Texte toujours blanc : bien lisible, que la carte soit sélectionnée ou non.
        contentColor = contentColor,
        border = if (focused) BorderStroke(3.dp, Color.White) else null,
        interactionSource = interaction,
    ) {
        Box(contentAlignment = contentAlignment, content = content)
    }
}

/** Bouton d'action (Lire, Favori…) adapté à la télécommande. */
@Composable
fun ActionButton(
    text: String,
    icon: ImageVector?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    primary: Boolean = false,
    focusRequester: FocusRequester? = null,
    iconTint: Color = Color.Unspecified,
) {
    FocusCard(
        onClick = onClick,
        modifier = modifier.height(52.dp),
        shape = RoundedCornerShape(26.dp),
        color = if (primary) LocalPalette.current.accent else MaterialTheme.colorScheme.surfaceVariant,
        focusedColor = if (primary) LocalPalette.current.accentFocused else LocalPalette.current.accent,
        focusRequester = focusRequester,
        focusScale = 1.06f,
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 22.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (icon != null) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = if (iconTint == Color.Unspecified) Color.White else iconTint,
                )
            }
            Text(text, color = Color.White, fontWeight = FontWeight.SemiBold, maxLines = 1)
        }
    }
}

/** En-tête d'écran : retour, titre et actions. */
@Composable
fun ScreenHeader(
    title: String,
    onBack: (() -> Unit)?,
    subtitle: String? = null,
    actions: @Composable () -> Unit = {},
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
            }
            Spacer(Modifier.width(4.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (subtitle != null) {
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
        }
        actions()
    }
}

@Composable
fun RefreshButton(onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(Icons.Filled.Refresh, contentDescription = "Actualiser")
    }
}

@Composable
fun SearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
) {
    if (rememberTvTextEntry()) {
        TvSearchField(value, onValueChange, placeholder, modifier)
        return
    }
    val focusManager = LocalFocusManager.current
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 4.dp),
        singleLine = true,
        placeholder = { Text(placeholder) },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
        trailingIcon = {
            if (value.isNotEmpty()) {
                IconButton(onClick = { onValueChange("") }) {
                    Icon(Icons.Filled.Clear, contentDescription = "Effacer")
                }
            }
        },
        shape = RoundedCornerShape(28.dp),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
    )
}

/** Recherche sur TV : OK ouvre la fenêtre de saisie (clavier de la télécommande). */
@Composable
private fun TvSearchField(value: String, onValueChange: (String) -> Unit, placeholder: String, modifier: Modifier) {
    var editing by remember { mutableStateOf(false) }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FocusCard(
            onClick = { editing = true },
            modifier = Modifier.weight(1f).height(56.dp),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            focusScale = 1.02f,
            contentAlignment = Alignment.CenterStart,
        ) {
            Row(Modifier.padding(horizontal = 18.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Search, contentDescription = null)
                Spacer(Modifier.width(12.dp))
                Text(
                    value.ifEmpty { placeholder },
                    color = if (value.isEmpty()) Color.White.copy(alpha = 0.6f) else Color.White,
                    fontWeight = if (value.isEmpty()) FontWeight.Normal else FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (value.isNotEmpty()) {
            Spacer(Modifier.width(8.dp))
            IconButton(onClick = { onValueChange("") }) {
                Icon(Icons.Filled.Clear, contentDescription = "Effacer")
            }
        }
    }
    TvTextDialog(
        request = if (editing) EntryRequest("recherche", placeholder, value, EntryKind.SEARCH, EntryAction.SEARCH) else null,
        onResult = { _, text, _ ->
            onValueChange(text.trim())
            editing = false
        },
    )
}

@Composable
fun LoadingBox(message: String = "Chargement…") {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator()
            Spacer(Modifier.height(16.dp))
            Text(message, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun ErrorBox(message: String, onRetry: () -> Unit) {
    val focus = remember { FocusRequester() }
    LaunchedEffect(message) { focus.requestFocusSafely() }
    Box(
        Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                message,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.error,
            )
            Spacer(Modifier.height(20.dp))
            ActionButton("Réessayer", Icons.Filled.Refresh, onRetry, primary = true, focusRequester = focus)
        }
    }
}

@Composable
fun EmptyBox(message: String) {
    Box(
        Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(message, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** Image distante (logo, affiche) avec un fond neutre en attendant. */
@Composable
fun RemoteImage(
    url: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    fallbackText: String? = null,
    placeholderColor: Color = MaterialTheme.colorScheme.surfaceVariant,
) {
    Box(
        modifier.background(placeholderColor),
        contentAlignment = Alignment.Center,
    ) {
        if (fallbackText != null) {
            Text(
                fallbackText.trim().take(2).uppercase(),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = AppColors.TextSecondary,
            )
        }
        if (!url.isNullOrBlank()) {
            AsyncImage(
                model = url,
                contentDescription = null,
                contentScale = contentScale,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        modifier = modifier.padding(vertical = 8.dp),
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.Bold,
    )
}

@Composable
fun IconBadge(icon: ImageVector, tint: Color, modifier: Modifier = Modifier) {
    Icon(icon, contentDescription = null, tint = tint, modifier = modifier.size(28.dp))
}

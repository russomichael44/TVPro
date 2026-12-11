package com.applicationtv.iptv.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.applicationtv.iptv.IptvApplication
import com.applicationtv.iptv.data.AccountInfo
import com.applicationtv.iptv.data.AppSettings
import com.applicationtv.iptv.data.LoginMode
import com.applicationtv.iptv.data.Playlist
import com.applicationtv.iptv.data.StreamUrls
import com.applicationtv.iptv.remote.RemoteCredentials
import com.applicationtv.iptv.remote.RemoteReply
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

// ======================================================================== Liste

/**
 * Mes playlists : choisir la playlist utilisée, en ajouter, les modifier ou les supprimer.
 */
@Composable
fun PlaylistsScreen(
    onOpened: () -> Unit,
    onAdd: () -> Unit,
    onEdit: (String) -> Unit,
    onActiveDeleted: () -> Unit,
    onBack: (() -> Unit)?,
) {
    val app = IptvApplication.instance
    val playlists = app.settings.playlists
    val activeId = app.settings.activePlaylist?.id
    var toDelete by remember { mutableStateOf<Playlist?>(null) }
    val focus = remember { FocusRequester() }
    val addFocus = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        if (playlists.any { it.id == activeId }) focus.requestFocusSafely() else addFocus.requestFocusSafely()
    }

    Column(Modifier.fillMaxSize()) {
        ScreenHeader(
            title = "Mes playlists",
            subtitle = when (playlists.size) {
                0 -> "Aucune playlist enregistrée"
                1 -> "1 playlist · choisissez celle à utiliser"
                else -> "${playlists.size} playlists · choisissez celle à utiliser"
            },
            onBack = onBack,
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                ActionButton(
                    text = "Ajouter une playlist",
                    icon = Icons.Filled.Add,
                    onClick = onAdd,
                    primary = true,
                    focusRequester = addFocus,
                )
            }
            items(playlists, key = { it.id }) { playlist ->
                val active = playlist.id == activeId
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    FocusCard(
                        onClick = {
                            if (!active) {
                                app.settings.setActive(playlist.id)
                                app.repository.reset()
                            }
                            onOpened()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 84.dp),
                        color = if (active) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface,
                        focusRequester = if (active) focus else null,
                        focusScale = 1.02f,
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                if (playlist.mode == LoginMode.M3U) Icons.Filled.Link else Icons.Filled.Dns,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(32.dp),
                            )
                            Spacer(Modifier.width(16.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    playlist.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    playlist.description,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = AppColors.TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            if (active) {
                                Spacer(Modifier.width(12.dp))
                                Row(
                                    modifier = Modifier
                                        .background(Color(0x33FFFFFF), RoundedCornerShape(16.dp))
                                        .padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        Icons.Filled.CheckCircle,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text("Active", color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                    SquareIconButton(Icons.Filled.Edit, "Modifier") { onEdit(playlist.id) }
                    SquareIconButton(Icons.Filled.Delete, "Supprimer") { toDelete = playlist }
                }
            }
            item {
                Text(
                    "Astuce : chaque playlist garde ses propres favoris et son historique de lecture.",
                    modifier = Modifier.padding(top = 8.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = AppColors.TextSecondary,
                )
            }
        }
    }

    toDelete?.let { playlist ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text("Supprimer « ${playlist.name} » ?") },
            text = { Text("Ses favoris et son historique de lecture seront aussi supprimés.") },
            confirmButton = {
                TextButton(onClick = {
                    toDelete = null
                    val wasActive = playlist.id == app.settings.activePlaylist?.id
                    app.deletePlaylist(playlist.id)
                    if (wasActive) onActiveDeleted()
                }) { Text("Supprimer") }
            },
            dismissButton = {
                TextButton(onClick = { toDelete = null }) { Text("Annuler") }
            },
        )
    }
}

@Composable
private fun SquareIconButton(icon: ImageVector, description: String, onClick: () -> Unit) {
    FocusCard(
        onClick = onClick,
        modifier = Modifier
            .width(72.dp)
            .fillMaxHeight(),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = description, tint = Color.White, modifier = Modifier.size(28.dp))
    }
}

// ======================================================================== Ajout / modification

/**
 * Ajout ([playlistId] null) ou modification d'une playlist, au choix :
 *  - Xtream Codes : adresse du serveur (pré-remplie), identifiant et mot de passe ;
 *  - Lien M3U : l'adresse de la liste de lecture.
 */
@Composable
fun PlaylistEditScreen(
    playlistId: String?,
    onSaved: () -> Unit,
    onBack: (() -> Unit)?,
) {
    val app = IptvApplication.instance
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val existing = remember(playlistId) { playlistId?.let { id -> app.settings.playlists.firstOrNull { it.id == id } } }
    val newId = rememberSaveable { app.settings.newPlaylistId() }
    val firstPlaylist = app.settings.playlists.isEmpty()

    var name by rememberSaveable { mutableStateOf(existing?.name.orEmpty()) }
    var mode by rememberSaveable { mutableStateOf(existing?.mode ?: LoginMode.XTREAM) }
    var server by rememberSaveable { mutableStateOf(existing?.server?.takeIf { it.isNotBlank() } ?: AppSettings.DEFAULT_SERVER) }
    var username by rememberSaveable { mutableStateOf(existing?.username.orEmpty()) }
    var password by rememberSaveable { mutableStateOf(existing?.password.orEmpty()) }
    var m3uUrl by rememberSaveable { mutableStateOf(existing?.m3uUrl.orEmpty()) }
    var showPassword by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var canSaveAnyway by remember { mutableStateOf(false) }
    val context = LocalContext.current
    // Décodeur / TV : QR code affiché d'office pour saisir les identifiants depuis le téléphone.
    var showPhoneEntry by rememberSaveable { mutableStateOf(prefersPhoneEntry(context)) }
    var phoneNotice by remember { mutableStateOf<String?>(null) }
    // TV / décodeur : saisie dans une fenêtre compatible avec le clavier de la télécommande.
    val tvEntry = rememberTvTextEntry()
    var editing by remember { mutableStateOf<FormField?>(null) }
    var confirmLeave by remember { mutableStateOf(false) }
    val initial = remember { listOf(name, server, username, password, m3uUrl) }
    val changed = listOf(name, server, username, password, m3uUrl) != initial

    fun fieldValue(field: FormField): String = when (field) {
        FormField.NAME -> name
        FormField.SERVER -> server
        FormField.USERNAME -> username
        FormField.PASSWORD -> password
        FormField.M3U -> m3uUrl
    }

    fun setField(field: FormField, value: String) {
        when (field) {
            FormField.NAME -> name = value
            FormField.SERVER -> server = value.trim()
            FormField.USERNAME -> username = value
            FormField.PASSWORD -> password = value
            FormField.M3U -> m3uUrl = value.trim()
        }
    }

    /** Champ ouvert par le bouton « Suivant » du clavier (null : dernier champ). */
    fun nextField(field: FormField): FormField? = when (field) {
        FormField.NAME -> if (mode == LoginMode.M3U) FormField.M3U else FormField.SERVER
        FormField.SERVER -> FormField.USERNAME
        FormField.USERNAME -> FormField.PASSWORD
        FormField.PASSWORD, FormField.M3U -> null
    }

    /** Retour : on demande confirmation avant d'abandonner une saisie commencée. */
    fun leave() {
        if (changed) confirmLeave = true else onBack?.invoke()
    }

    fun buildPlaylist(): Playlist? {
        val id = existing?.id ?: newId
        return when (mode) {
            LoginMode.XTREAM -> {
                val user = username.trim()
                if (server.isBlank() || user.isEmpty() || password.isEmpty()) {
                    error = "Saisissez l'URL du serveur, votre nom d'utilisateur et votre mot de passe."
                    return null
                }
                val serverUrl = StreamUrls.base(server) + "/"
                Playlist(
                    id = id,
                    name = name.trim().ifEmpty { Playlist.defaultName(LoginMode.XTREAM, serverUrl, user, "") },
                    mode = LoginMode.XTREAM,
                    server = serverUrl,
                    username = user,
                    password = password,
                )
            }
            LoginMode.M3U -> {
                val url = m3uUrl.trim()
                if (url.isEmpty()) {
                    error = "Saisissez le lien de votre liste M3U."
                    return null
                }
                Playlist(
                    id = id,
                    name = name.trim().ifEmpty { Playlist.defaultName(LoginMode.M3U, "", "", url) },
                    mode = LoginMode.M3U,
                    m3uUrl = url,
                )
            }
        }
    }

    fun save(playlist: Playlist, account: AccountInfo?) {
        app.settings.savePlaylist(playlist)
        app.settings.setActive(playlist.id)
        app.repository.reset(account)
        onSaved()
    }

    /** Vérifie la connexion : compte Xtream, ou téléchargement de la liste M3U. */
    suspend fun verify(playlist: Playlist): AccountInfo? = when (playlist.mode) {
        LoginMode.XTREAM -> app.repository.checkXtream(playlist.server, playlist.username, playlist.password)
        LoginMode.M3U -> {
            app.repository.checkM3u(playlist.m3uUrl)
            null
        }
    }

    fun submit(check: Boolean = true) {
        if (loading) return
        error = null
        canSaveAnyway = false
        val playlist = buildPlaylist() ?: return
        focusManager.clearFocus()
        if (!check) {
            save(playlist, null)
            return
        }
        loading = true
        scope.launch {
            try {
                save(playlist, verify(playlist))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                error = e.toUserMessage()
                canSaveAnyway = true
            } finally {
                loading = false
            }
        }
    }

    /** Identifiants reçus du téléphone : ils s'écrivent dans le formulaire, puis connexion. */
    suspend fun receiveFromPhone(received: RemoteCredentials): RemoteReply {
        if (loading) {
            return RemoteReply(false, "La TV est déjà en train de se connecter. Patientez quelques secondes puis réessayez.")
        }
        mode = received.mode
        if (received.name.isNotEmpty()) name = received.name
        when (received.mode) {
            LoginMode.XTREAM -> {
                if (received.server.isNotEmpty()) server = received.server
                username = received.username
                password = received.password
            }
            LoginMode.M3U -> m3uUrl = received.m3uUrl
        }
        phoneNotice = "Identifiants reçus du téléphone"
        editing = null
        error = null
        canSaveAnyway = false
        val playlist = buildPlaylist() ?: return RemoteReply(false, error ?: "Identifiants incomplets.")
        focusManager.clearFocus()
        loading = true
        return try {
            val account = verify(playlist)
            save(playlist, account)
            RemoteReply(true, "C'est fait ! La playlist « ${playlist.name} » est enregistrée et ouverte sur la TV.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val message = e.toUserMessage()
            error = message
            canSaveAnyway = true
            RemoteReply(false, "$message Corrigez puis renvoyez.")
        } finally {
            loading = false
        }
    }

    val phoneEntry = rememberPhoneEntry(
        enabled = showPhoneEntry,
        defaults = { server to mode },
        onReceived = { received -> scope.async { receiveFromPhone(received) } },
    )

    Column(Modifier.fillMaxSize()) {
        if (onBack != null) {
            ScreenHeader(
                title = if (existing != null) "Modifier la playlist" else "Nouvelle playlist",
                onBack = { leave() },
            )
        }
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.TopCenter,
        ) {
            // Écran large (TV) : QR code à droite du formulaire ; sinon au-dessus.
            val sideBySide = showPhoneEntry && maxWidth >= 860.dp
            val formMaxWidth = if (sideBySide) minOf(560.dp, maxWidth - 340.dp) else 560.dp
            Row {
                Column(
                    modifier = Modifier
                        .widthIn(max = formMaxWidth)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 32.dp, vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    if (firstPlaylist) {
                        Icon(
                            Icons.Filled.LiveTv,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(64.dp),
                        )
                        Text(
                            "TVPro",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            "Ajoutez votre première playlist. Vous pourrez en ajouter d'autres ensuite.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = AppColors.TextSecondary,
                            textAlign = TextAlign.Center,
                        )
                    }

                    if (showPhoneEntry && !sideBySide) {
                        PhoneEntryPanel(
                            state = phoneEntry,
                            notice = phoneNotice,
                            modifier = Modifier.fillMaxWidth(),
                            onHide = { showPhoneEntry = false },
                        )
                    }

                    if (tvEntry) {
                        TvEntryRow(
                            label = "Nom de la playlist (facultatif)",
                            value = name,
                            placeholder = "Ex. : Salon, Abonnement 2, Sport…",
                            onClick = { editing = FormField.NAME },
                        )
                    } else {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Nom de la playlist (facultatif)") },
                            placeholder = { Text("Ex. : Salon, Abonnement 2, Sport…") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                        )
                    }

                    // Choix du type de connexion
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        ModeTab(
                            label = "Xtream Codes",
                            icon = Icons.Filled.Dns,
                            selected = mode == LoginMode.XTREAM,
                            modifier = Modifier.weight(1f),
                        ) {
                            mode = LoginMode.XTREAM
                            error = null
                        }
                        ModeTab(
                            label = "Lien M3U",
                            icon = Icons.Filled.Link,
                            selected = mode == LoginMode.M3U,
                            modifier = Modifier.weight(1f),
                        ) {
                            mode = LoginMode.M3U
                            error = null
                        }
                    }

                    when (mode) {
                        LoginMode.XTREAM -> if (tvEntry) {
                            TvEntryRow(label = "URL du serveur", value = server, onClick = { editing = FormField.SERVER })
                            TvEntryRow(label = "Nom d'utilisateur", value = username, onClick = { editing = FormField.USERNAME })
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                TvEntryRow(
                                    label = "Mot de passe",
                                    value = password,
                                    masked = !showPassword,
                                    onClick = { editing = FormField.PASSWORD },
                                    modifier = Modifier.weight(1f),
                                )
                                Spacer(Modifier.width(8.dp))
                                IconButton(onClick = { showPassword = !showPassword }) {
                                    Icon(
                                        if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                        contentDescription = if (showPassword) "Masquer" else "Afficher",
                                    )
                                }
                            }
                            if (StreamUrls.base(server) != StreamUrls.base(AppSettings.DEFAULT_SERVER)) {
                                TextButton(onClick = { server = AppSettings.DEFAULT_SERVER }) {
                                    Text("Remettre l'URL par défaut")
                                }
                            }
                        } else {
                            OutlinedTextField(
                                value = server,
                                onValueChange = { server = it },
                                label = { Text("URL du serveur") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Next),
                                keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                            )
                            OutlinedTextField(
                                value = username,
                                onValueChange = { username = it },
                                label = { Text("Nom d'utilisateur") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Next),
                                keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                            )
                            OutlinedTextField(
                                value = password,
                                onValueChange = { password = it },
                                label = { Text("Mot de passe") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                trailingIcon = {
                                    IconButton(onClick = { showPassword = !showPassword }) {
                                        Icon(
                                            if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                            contentDescription = if (showPassword) "Masquer" else "Afficher",
                                        )
                                    }
                                },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                                keyboardActions = KeyboardActions(onDone = { submit() }),
                            )
                            if (StreamUrls.base(server) != StreamUrls.base(AppSettings.DEFAULT_SERVER)) {
                                TextButton(onClick = { server = AppSettings.DEFAULT_SERVER }) {
                                    Text("Remettre l'URL par défaut")
                                }
                            }
                        }
                        LoginMode.M3U -> {
                            if (tvEntry) {
                                TvEntryRow(
                                    label = "Lien M3U",
                                    value = m3uUrl,
                                    placeholder = "http://…/get.php?username=…&password=…&type=m3u_plus",
                                    onClick = { editing = FormField.M3U },
                                )
                            } else {
                                OutlinedTextField(
                                    value = m3uUrl,
                                    onValueChange = { m3uUrl = it },
                                    label = { Text("Lien M3U") },
                                    placeholder = { Text("http://…/get.php?username=…&password=…&type=m3u_plus") },
                                    maxLines = 4,
                                    modifier = Modifier.fillMaxWidth(),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Done),
                                    keyboardActions = KeyboardActions(onDone = { submit() }),
                                )
                            }
                            Text(
                                "Les chaînes, films et séries de la liste sont rangés automatiquement par dossier.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = AppColors.TextSecondary,
                                textAlign = TextAlign.Center,
                            )
                            // Un lien « get.php?username=…&password=… » vient d'un serveur Xtream :
                            // le mode Xtream Codes donne en plus le guide TV et les résumés.
                            xtreamFromM3u(m3uUrl)?.let { (detectedServer, detectedUser, detectedPass) ->
                                TextButton(onClick = {
                                    server = detectedServer
                                    username = detectedUser
                                    password = detectedPass
                                    mode = LoginMode.XTREAM
                                    error = null
                                }) {
                                    Text(
                                        "Ce lien vient d'un serveur Xtream : utiliser plutôt le mode Xtream Codes " +
                                            "(guide TV, résumés des films)",
                                        textAlign = TextAlign.Center,
                                    )
                                }
                            }
                        }
                    }

                    error?.let {
                        Text(it, color = MaterialTheme.colorScheme.error, textAlign = TextAlign.Center)
                    }

                    if (loading) {
                        Row(
                            modifier = Modifier.height(52.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(28.dp))
                            Text(if (mode == LoginMode.M3U) "Téléchargement de la liste…" else "Connexion en cours…")
                        }
                    } else {
                        ActionButton(
                            text = "Enregistrer et ouvrir",
                            icon = Icons.Filled.Check,
                            onClick = { submit() },
                            primary = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        if (canSaveAnyway) {
                            TextButton(onClick = { submit(check = false) }) {
                                Text("Enregistrer quand même (sans vérifier)")
                            }
                        }
                    }
                    if (!showPhoneEntry) {
                        TextButton(onClick = { showPhoneEntry = true }) {
                            Icon(Icons.Filled.QrCode2, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Saisir les identifiants avec un téléphone (QR code)")
                        }
                    }
                }
                if (sideBySide) {
                    PhoneEntryPanel(
                        state = phoneEntry,
                        notice = phoneNotice,
                        modifier = Modifier
                            .padding(top = 20.dp, end = 24.dp, bottom = 20.dp)
                            .width(316.dp)
                            .verticalScroll(rememberScrollState()),
                    )
                }
            }
        }
    }

    // Fenêtre de saisie (TV) : « Suivant » ouvre le champ suivant, le dernier enregistre.
    TvTextDialog(
        request = editing?.let { field ->
            val next = nextField(field)
            EntryRequest(
                key = field.name,
                title = field.title,
                value = fieldValue(field),
                kind = field.kind,
                action = if (next != null) EntryAction.NEXT else EntryAction.DONE,
                hint = field.hint,
                actionLabel = if (next != null) "Suivant" else "Enregistrer et ouvrir",
            )
        },
        onResult = { request, text, exit ->
            val field = FormField.valueOf(request.key)
            setField(field, text)
            val next = nextField(field)
            editing = if (exit == EntryExit.ACTION) next else null
            if (exit == EntryExit.ACTION && next == null) submit()
        },
    )

    // Retour : une saisie commencée n'est pas perdue sans confirmation.
    BackHandler(enabled = changed && editing == null) { confirmLeave = true }
    if (confirmLeave) {
        AlertDialog(
            onDismissRequest = { confirmLeave = false },
            title = { Text("Quitter sans enregistrer ?") },
            text = { Text("Les informations saisies pour cette playlist seront perdues.") },
            confirmButton = {
                TextButton(onClick = { confirmLeave = false }) { Text("Continuer la saisie") }
            },
            dismissButton = {
                TextButton(onClick = {
                    confirmLeave = false
                    val back = onBack
                    if (back != null) back() else context.findActivity()?.finish()
                }) { Text("Quitter") }
            },
        )
    }
}

/** Champs du formulaire de playlist (saisie dans une fenêtre sur TV). */
private enum class FormField(val title: String, val kind: EntryKind, val hint: String? = null) {
    NAME("Nom de la playlist (facultatif)", EntryKind.NAME, "Ex. : Salon, Sport…"),
    SERVER("URL du serveur", EntryKind.URL, "http://serveur:8080/"),
    USERNAME("Nom d'utilisateur", EntryKind.USERNAME),
    PASSWORD("Mot de passe", EntryKind.PASSWORD),
    M3U("Lien M3U", EntryKind.URL, "http://…/get.php?username=…&password=…&type=m3u_plus"),
}

private fun Context.findActivity(): Activity? {
    var current: Context? = this
    while (current is ContextWrapper) {
        if (current is Activity) return current
        current = current.baseContext
    }
    return null
}

@Composable
private fun ModeTab(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    FocusCard(
        onClick = onClick,
        modifier = modifier.heightIn(min = 56.dp),
        shape = RoundedCornerShape(28.dp),
        color = if (selected) LocalPalette.current.accent else MaterialTheme.colorScheme.surfaceVariant,
        focusedColor = if (selected) LocalPalette.current.accentFocused else LocalPalette.current.accent,
        focusScale = 1.05f,
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icon, contentDescription = null, tint = Color.White)
            Spacer(Modifier.size(8.dp))
            Text(
                label,
                color = Color.White,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                maxLines = 1,
            )
        }
    }
}

/** Serveur, identifiant et mot de passe contenus dans un lien M3U Xtream (get.php), s'il y en a. */
internal fun xtreamFromM3u(link: String): Triple<String, String, String>? {
    val url = link.trim().toHttpUrlOrNull() ?: return null
    if (!url.encodedPath.endsWith("get.php")) return null
    val user = url.queryParameter("username")?.takeIf { it.isNotBlank() } ?: return null
    val pass = url.queryParameter("password")?.takeIf { it.isNotBlank() } ?: return null
    val defaultPort = if (url.scheme == "https") 443 else 80
    val port = if (url.port != defaultPort) ":${url.port}" else ""
    return Triple("${url.scheme}://${url.host}$port/", user, pass)
}

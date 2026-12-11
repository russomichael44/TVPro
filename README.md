# TVPro – lecteur IPTV

Application Android (téléphone, tablette, **Android TV / Google TV / Fire TV**) et **Windows (PC)** pour regarder un abonnement IPTV au format Xtream Codes ou M3U.

- **Deux types de connexion** :
  - **Xtream Codes** : URL du serveur (pré-remplie avec `http://pro.ipcover.lol:8080/`), nom d'utilisateur et mot de passe. Donne en plus le guide TV, les résumés et les infos de l'abonnement.
  - **Lien M3U** : l'adresse d'une liste de lecture M3U/M3U8. Les chaînes, films et séries sont triés automatiquement par dossier (`group-title`), et les épisodes regroupés par série et saison. La liste est gardée 12 h sur l'appareil pour un démarrage rapide.
- **Saisie avec le téléphone (QR code)** : sur un décodeur Android / Android TV, l'écran « Nouvelle playlist » affiche un QR code. On le scanne avec le téléphone (même Wi-Fi), on écrit ou colle ses identifiants (lien get.php, lien M3U ou message du fournisseur « Utilisateur : … / Mot de passe : … » : les champs se remplissent tout seuls), puis « Envoyer sur la TV » : les identifiants s'écrivent dans l'application, la connexion est vérifiée et le résultat s'affiche sur le téléphone. Sur téléphone ou tablette, bouton « Saisir les identifiants avec un téléphone (QR code) ». Le lien change à chaque ouverture de l'écran et ne fonctionne que sur le réseau local.
- **Plusieurs playlists** : on peut enregistrer autant de playlists que l'on veut (Xtream Codes ou M3U), leur donner un nom, les modifier, les supprimer et passer de l'une à l'autre (« Mes playlists »). Chaque playlist garde ses propres favoris et son historique de lecture.
- **Accueil** : TV en direct · Films · Séries · Mes playlists · Actualiser · Paramètres.
- **Thèmes** : 8 fonds d'écran au choix (Bleu nuit, Noir intense, Océan, Violet, Forêt, Coucher de soleil, Rouge cinéma, Gris ardoise) et 3 tailles de texte. Listes de chaînes très lisibles : texte blanc en gras, grands logos, ligne sélectionnée colorée et encadrée.
- **Bouton « Actualiser »** sur l'accueil : télécharge à nouveau les chaînes, films et séries de la playlist active (nouvelles chaînes, nouveaux films…). Les anciennes listes restent utilisables si le serveur ne répond pas.
- **Tout est rangé par dossier** : en ouvrant « TV en direct », « Films » ou « Séries », on voit les dossiers (catégories) du fournisseur, puis leur contenu. Dossiers spéciaux « Favoris » et « Tout afficher ».
- **Recherche** dans les dossiers et dans tout le contenu.
- **Séries** : saisons, épisodes, reprise et épisode suivant automatique.
- **Favoris** (étoile) pour les chaînes, films et séries.
- **Téléphone en paysage** : l'application passe en plein écran et l'accueil s'adapte à la hauteur de l'écran ; pendant la lecture, la vidéo occupe tout l'écran (encoche comprise). Écarter deux doigts sur la vidéo la fait remplir l'écran (Zoom), les rapprocher revient au format d'origine.
- **Cadenas** : pendant la lecture, le bouton cadenas (barre des commandes) verrouille l'écran ; les appuis sont ignorés. Toucher l'écran fait apparaître « Déverrouiller ».
- **Chromecast** (téléphones et tablettes) : bouton Chromecast dans la barre des commandes, choix de l'appareil sur le même Wi-Fi, puis lecture sur la TV avec pause, chaîne/épisode précédent ou suivant, avance/retour, volume et arrêt de la diffusion. Les chaînes en direct sont envoyées au format HLS (.m3u8). Le Chromecast ne lit pas tous les formats (ex. certains MKV ou serveurs incompatibles).
- **Lecteur externe (VLC…)** : dans Paramètres → Lecture → Lecteur vidéo, choisissez VLC (ou MX Player, Just Player, tout lecteur installé), « Demander à chaque fois », ou installez VLC directement depuis la boutique. Les vidéos s'ouvrent alors dans ce lecteur ; la position de reprise est mémorisée au retour et l'épisode suivant s'enchaîne. On peut le limiter aux films et séries ou au direct. Pendant la lecture, le bouton « Ouvrir dans un autre lecteur » envoie aussi la vidéo en cours vers le lecteur externe.
- **Saisie à la télécommande (Fire TV, Android TV, décodeur)** : chaque champ (identifiants, lien M3U, recherche) est une case ; OK ouvre une fenêtre d'écriture compatible avec le clavier de la télécommande. Le bouton « Suivant » du clavier passe au champ suivant (le dernier enregistre et ouvre la playlist) et la touche Retour referme la fenêtre en gardant le texte. Quitter l'écran « Nouvelle playlist » avec Retour demande une confirmation : la saisie n'est plus perdue par erreur.
- **Utilisable à la télécommande** : en direct, ▲/▼ ou CH+/CH− pour zapper ; en film, ◀/▶ pour reculer/avancer de 10 s ; OK pour afficher les commandes (pistes audio, sous-titres, format de l'image) ; MENU pour changer le format de l'image.

## Paramètres

| Réglage | Choix |
| --- | --- |
| Thème du fond d'écran | 8 thèmes de couleurs |
| Taille du texte | Normale / Grande / Très grande |
| Lecteur vidéo | Intégré (ExoPlayer) ou externe : VLC, MX Player, Just Player, tout lecteur installé, ou choix à chaque lecture ; boutons pour installer VLC |
| Utiliser le lecteur externe pour | Tout / Films et séries seulement / Chaînes en direct seulement |
| Format des chaînes en direct | MPEG-TS (.ts) ou HLS (.m3u8) |
| Mémoire tampon | Faible / Normale / Élevée |
| Format de l'image | Original / Étirer / Zoomer / 16:9 / 4:3 (aussi modifiable pendant la lecture : bouton « Format » ou touche MENU) |
| Langue audio préférée | Automatique / Français / Anglais |
| Sous-titres automatiques | Oui / Non |
| Reprendre la lecture | Oui / Non |
| Épisode suivant automatique | Oui / Non |
| Tri des dossiers et du contenu | Ordre du fournisseur, A → Z, ajouts récents |
| Masquer les dossiers adultes | Oui / Non |

On y trouve aussi la playlist active (et l'accès à « Mes playlists »), les infos du compte (expiration, connexions), le rechargement des listes et l'effacement de l'historique.

## Installer l'APK

L'APK est compilé automatiquement par GitHub Actions à chaque envoi de code et publié ici (lien direct, toujours à jour) :

**https://github.com/russomichael44/Application-tv/releases/latest/download/TVPro.apk**

Sur Fire TV / Android TV : installer l'application *Downloader* et saisir ce lien.

Sur l'appareil, autorisez l'installation d'applications de sources inconnues.

Compatible Android 5.0 et plus.

## Version Windows (PC)

Installateur Windows 10 / 11 (64 bits), compilé automatiquement et publié avec l'APK (lien direct, toujours à jour) :

**https://github.com/russomichael44/Application-tv/releases/latest/download/TVPro-Windows.exe**

- Double-cliquez sur `TVPro-Windows.exe` : l'installation se fait dans votre dossier utilisateur (pas besoin d'être administrateur) et ajoute TVPro au menu Démarrer et sur le Bureau. Une nouvelle version s'installe par-dessus l'ancienne.
- L'installateur n'est pas signé : Windows peut afficher « Windows a protégé votre ordinateur ». Cliquez sur **Informations complémentaires**, puis **Exécuter quand même**.
- **VLC est inclus** : rien d'autre à installer. La vidéo s'affiche dans la fenêtre TVPro.
- Mêmes fonctions que sur Android : playlists Xtream Codes et M3U (plusieurs playlists), TV en direct, films et séries rangés par dossier, recherche, favoris, reprise de lecture, épisode suivant automatique, thèmes, taille du texte, format de l'image, pistes audio et sous-titres, bouton Actualiser. Pas de Chromecast sur PC.
- **QR code** : l'écran « Nouvelle playlist » affiche un QR code. Scannez-le avec le téléphone (même box / même réseau que le PC), écrivez ou collez vos identifiants, puis « Envoyer sur le PC » : ils s'écrivent dans TVPro, qui se connecte. La première fois, si Windows affiche une alerte du pare-feu pour TVPro, cliquez sur **Autoriser**.
- **Lecteur externe** : Paramètres → Lecture → Lecteur vidéo. TVPro trouve les lecteurs installés (VLC, MPC-HC, MPC-BE, PotPlayer, SMPlayer, mpv) ou permet de choisir n'importe quel programme (.exe) ; lien pour télécharger VLC. On peut le limiter aux films et séries ou au direct. La liste des chaînes (ou les épisodes suivants) est envoyée au lecteur pour zapper ou enchaîner dedans ; VLC reprend les films là où ils avaient été arrêtés dans TVPro. Pendant la lecture, le bouton « Ouvrir dans… » (touche E) continue la vidéo dans le lecteur externe.
- Réglages et playlists enregistrés dans `%APPDATA%\TVPro`.

Raccourcis clavier pendant la lecture :

| Touche | Action |
| --- | --- |
| Espace ou K | Pause / lecture |
| ← / → | Reculer / avancer de 10 s |
| ↑ / ↓ | Chaîne précédente / suivante (direct) ou volume (films, séries) |
| Page préc. / Page suiv. (ou P / N) | Chaîne ou épisode précédent / suivant |
| F, F11 ou double-clic sur l'image | Plein écran |
| M | Couper le son |
| A | Changer le format de l'image |
| E | Continuer dans le lecteur externe (s'il est choisi) |
| Échap | Quitter le plein écran, puis revenir en arrière |

## Compiler soi-même

Avec Android Studio (ou JDK 17 + SDK Android) :

```bash
./gradlew assembleRelease
# APK : app/build/outputs/apk/release/app-release.apk
```

Version Windows (sous Windows, JDK 17) : copiez `libvlc.dll`, `libvlccore.dll` et le dossier `plugins` de VLC 3 (64 bits) dans `desktop/resources/windows/vlc`, puis :

```bash
./gradlew -p desktop packageExe
# Installateur : desktop/build/compose/binaries/main/exe/
```

## Structure du code

```
app/src/main/java/com/applicationtv/iptv/
├── data/        API Xtream (player_api.php), listes M3U, playlists, réglages, favoris, reprise de lecture
├── player/      Lecteur plein écran (Media3 / ExoPlayer), Chromecast, lecteurs externes (VLC…) et file de lecture
└── ui/          Écrans Compose : playlists, accueil, dossiers, contenu, fiches, paramètres, thèmes

desktop/                       Version Windows (Compose Desktop + VLC via vlcj)
├── src/main/kotlin/android/   Équivalents Windows des quelques classes Android utilisées par data/
└── src/main/kotlin/com/applicationtv/iptv/desktop/
    ├── player/                Lecteur VLC intégré à la fenêtre
    └── ui/                    Écrans (mêmes menus que sur Android)
```

La version Windows reprend tel quel le dossier `data/` de l'application Android (playlists, Xtream, M3U, favoris, reprise).

VLC (LGPL/GPL) et vlcj (GPL) sont fournis avec la version Windows.

La clé de signature `app/keystore/applicationtv.jks` sert uniquement à ce que chaque nouvelle version s'installe par-dessus la précédente sans perdre les réglages. Pour une diffusion publique (Play Store), utilisez une clé privée.

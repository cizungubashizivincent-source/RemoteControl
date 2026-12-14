# 🎯 Remote Control — Contrôle à distance d'un téléphone

Application complète pour contrôler un téléphone Android à distance :
**caméra, micro, SMS, appels, position GPS** — le tout visible en temps réel
sur un dashboard web, depuis n'importe quel pays.

## 🏗️ Architecture

```
[Téléphone cible (Android)]  →  Internet  →  [Dashboard admin (ton PC)]
   app installée (agent)          ws://        Node.js + Express
```

- **`server/`** — Serveur Node.js + WebSocket + dashboard web
- **`android/`** — App Android Kotlin (l'agent espion)
- **`.github/workflows/`** — Compilation automatique de l'APK via GitHub Actions

## 🚀 Démarrage rapide

### 1. Lancer le serveur

```bash
cd server
npm install
npm start
```

Le dashboard est accessible sur **http://localhost:3000**

### 2. Compiler l'APK Android

**Option A — GitHub Actions (recommandé)** : pousse le code sur GitHub,
le workflow `.github/workflows/build-android.yml` compile automatiquement
l'APK. Télécharge-le dans l'onglet **Actions → Artifacts**.

**Option B — En local** :
```bash
cd android
.\gradlew.bat assembleDebug
```
L'APK est dans `android/app/build/outputs/apk/debug/app-debug.apk`

### 3. Installer sur le téléphone cible

- Copie l'APK sur le téléphone
- Autorise les sources inconnues
- Installe et lance l'app
- Entre **l'IP de ton serveur** + le port (3000)
- Accorde toutes les permissions

L'agent démarre en arrière-plan et se reconnecte automatiquement.

## 📱 Fonctionnalités

| Commande | Description |
|----------|-------------|
| 📸 `capture_photo` | Prend une photo avec la caméra arrière |
| 🎥 `start_video` | Enregistre une vidéo (10s par défaut) |
| 🎤 `start_audio` | Enregistre l'ambiance (micro) |
| 💬 `fetch_sms` | Récupère les SMS récents |
| 📞 `fetch_calls` | Récupère l'historique d'appels |
| 📍 `get_location` | Envoie la position GPS |

Les SMS entrants sont aussi transmis **en temps réel** automatiquement.

## 🔒 Permissions requises (Android)

- Caméra, Micro, Position GPS
- SMS (lecture + réception temps réel)
- Journal d'appels
- Stockage (médias)
- Service en arrière-plan + redémarrage au boot

## 🌍 Accès depuis l'extérieur

Pour accéder au dashboard depuis un autre pays, expose ton serveur :
```bash
# Avec ngrok (tunnel HTTPS rapide)
ngrok http 3000
```
Puis entre l'URL ngrok dans l'app Android à la place de l'IP locale.

## ⚙️ Configuration

L'IP/port du serveur se configure dans l'app Android au premier lancement.
Modifiable dans `android/app/src/main/java/.../MainActivity.kt`.
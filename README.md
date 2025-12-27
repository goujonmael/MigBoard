# Android Keyboard (MigBoard)

Petit projet Android d'un clavier personnalisé (MigBoard).

**Description**

Ce dépôt contient une application clavier Android (implémentation basée sur `inputmethodservice`) avec les ressources et le code nécessaires pour construire et tester l'APK.

**Structure importante**

- `app/` : module Android principal
- `build.gradle.kts`, `settings.gradle.kts` : configuration Gradle
- `local.properties` : (non versionné) configuration du SDK local
- `app/src/main/res/layout/input_view.xml` : layout de la vue du clavier (ex. texte affiché "MigBoard")

**Prérequis**

- JDK 11+ installé
- Android SDK (avec `platforms` et `build-tools`) disponible et référencé par `local.properties` ou via Android Studio
- `adb` si vous voulez installer l'APK manuellement

**Build & exécution**

Depuis la racine du projet, utilisez le wrapper Gradle fourni :

```bash
./gradlew assembleDebug
```

Pour installer sur un appareil connecté :

```bash
./gradlew installDebug
# ou
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Pour ouvrir le projet dans Android Studio :

- Ouvrir le dossier du projet (`File > Open`), laisser Android Studio télécharger les dépendances, puis exécuter sur un émulateur ou un appareil.

**Licence**

Ce projet est sous licence GPLv3.
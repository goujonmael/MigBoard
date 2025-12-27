# Clavier Android — Spécification et solutions techniques

## Contexte et objectif
Le projet vise à développer une application clavier Android (Input Method) remplaçant le clavier système par défaut. Elle doit fournir une saisie efficace, respectueuse de la vie privée (traitement on‑device par défaut), personnalisable (thèmes, disposition), multilingue et accessible.

## Parties prenantes
- Utilisateur final: saisie texte sur smartphone/tablette.
- Équipe produit: définition des fonctionnalités, priorisation.
- Équipe technique: conception et développement IME, UI paramètres, moteur de prédiction.

## Objectifs principaux
- Fonctionnalité de clavier complète: touches, chiffres, symboles, emoji, saisie glissée (swipe), suggestions et correction orthographique.
- Respect de la vie privée: traitement local, option d'activation de services cloud (opt‑in).
- Compatibilité large: Android Lollipop+ (minSdk 21) recommandé, targetSdk = Android 14+ (API 34) en 2025.
- Bonne autonomie et performance: empreinte mémoire et CPU limitées.

## Exigences fonctionnelles (principales)
- RF1: Fournir un service IME via `InputMethodService` et être activable dans les paramètres système.
- RF2: Surface de saisie (layout clavier) avec: alphabet, chiffres, touches de modification (majuscule, sym), touches locales (accents), emoji.
- RF3: Suggestions de mots et correction automatique (on‑device), avec option pour modèle LLM on cloud (prédicition de phrases).
- RF4: Support multilingue et détection automatique de langue par champ ou bascule manuelle.
- RF5: Personnalisation: thèmes, taille des touches, dispositions (QWERTY, AZERTY, etc.).
- RF6: Gestion du presse‑papier étendue (quick paste), historique suggéré (optionnel, chiffré si synchronisé).
- RF7: Accessibilité: prises en charge TalkBack, contrastes, taille de police ajustable.

## Exigences non‑fonctionnelles
- NFR1: Confidentialité: rien n'est envoyé hors de l'app sans consentement explicite; stockage local chiffré pour données sensibles.
- NFR2: Performances: latence d'affichage < 16ms pour touches (60fps target), suggestions affichées en < 50ms en moyenne.
- NFR3: Batterie: limiter tâches en arrière‑plan, utiliser WorkManager pour sync planifiée.
- NFR4: Compatibilité: minSdk 21, targetSdk 34, gérer changements de permissions et comportements IME entre versions Android.
- NFR5: Sécurité: protéger accès aux données (mots de passe ne doivent jamais être stockés), utiliser best practices Android.

## Contraintes et considérations Android spécifiques
- Déclaration de service IME dans `AndroidManifest.xml` avec l'intent `android.view.InputMethod` et permission `BIND_INPUT_METHOD`.
- L'utilisateur doit activer et sélectionner manuellement le clavier dans les Paramètres — l'application ne peut pas l'activer automatiquement.
- L'IME fournit une `InputView` via `onCreateInputView()`; les implémentations Compose doivent être intégrées via `ComposeView` si on veut utiliser Jetpack Compose pour la vue du clavier.
- Certaines APIs (ex: suggestions améliorées, accessibility) ont des différences entre versions; prévoir couches d'abstraction.

## Choix technique
Kotlin natif + Android SDK (recommandé)

   - Implémentation de l'IME via `InputMethodService` en Kotlin.
   - UI paramètres avec Jetpack Compose (ou XML) séparée du service.
   - Bibliothèques: Jetpack Core, DataStore, Room (si nécessaire), Hilt/Dagger, Coroutines.
   - Avantage: contrôle total, meilleure compatibilité IME, performance.

Choisir Kotlin (+ Compose pour UI settings). Pour la vue du clavier, préférer une `View` Android classique ou intégrer `ComposeView` dans la `InputMethodService` si nécessaire.

## Architecture recommandée (modules)
- `ime-service` (module core)
  - Implémente `InputMethodService`.
  - Gère la `InputView`, la logique de touches, gestion du focus et des events IME.
- `ui-settings` (module App UI)
  - Activité/Fragments en Jetpack Compose pour préférences et onboarding.
- `prediction-engine` (module ML)
  - Chargement et exécution de modèles TFLite pour suggestions (optionnel hors du device si opt‑in).
- `storage` / `data`
  - DataStore (remplacement de SharedPreferences) pour préférences.
  - Room pour dictionnaires utilisateur ou historiques (chiffrage si nécessaire).
- `sync` (optionnel)
  - Gestion de la synchronisation chiffrée via serveur (opt‑in).

Flux simplifié:
- L'utilisateur tape → `ime-service` capte évènement → `prediction-engine` retourne suggestions → UI met à jour la barre de suggestions → sélection insère texte via `InputConnection`.

## Exemples de composants et libs recommandés
- Langage: `Kotlin` (coroutines)
- DI: `Hilt` (ou `Dagger`)
- Persistence: `Jetpack DataStore`, `Room` (si besoin)
- UI (Settings): `Jetpack Compose`, `Material3`
- ML on‑device: `TensorFlow Lite` (+ Task Library si utile)
- Tests: `Espresso`/`Robolectric` (pour UI/settings), tests unitaires avec JUnit, instrumented tests sur device/emulateur
- Outils: `Android Studio Arctic Fox+`, `adb`, `systrace`, `Android Profiler` (CPU/Battery)

## Manifest & snippets essentiels
- Service IME (extrait):

```xml
<service
    android:name=".ime.MainInputMethodService"
    android:permission="android.permission.BIND_INPUT_METHOD">
    <intent-filter>
        <action android:name="android.view.InputMethod" />
    </intent-filter>
    <meta-data
        android:name="android.view.im"
        android:resource="@xml/method" />
</service>
```

- L'utilisateur doit activer le clavier via Paramètres → Système → Langues et saisie → Clavier actuel.

## Confidentialité et modèles de données
- Par défaut: toutes les suggestions et apprentissages restent locales.
- Optionnel: synchronisation chiffrée si utilisateur se connecte (OAuth) — stockage côté serveur chiffré.
- Ne pas enregistrer ni transmettre les champs marqués comme confidentiels (password fields). Respecter `EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING`.

## Plan de développement et roadmap initiale
- MVP (0-2 mois)
  - Implémentation d'un `InputMethodService` basique avec layout QWERTY, clavier chiffres, insertion via `InputConnection`.
  - Settings minimal (choix de thème, activer/désact.).
  - Tests manuels sur émulateur et un appareil.
- V1 (2-4 mois)
  - Suggestions on‑device simple (dictionnaire + heuristiques), correction automatique, multilingue basique.
  - Personnalisation (taille, thème), accessibility.
- V2+ (4+ mois)
  - Moteur ML TFLite pour prédiction, swipe typing, emoji picker avancé, sync chiffré (opt‑in).

## Tests & validation
- Tests unitaires pour logique métier (préférences, dictionnaire).
- Tests instrumentés pour UI `Settings`.
- Tests manuels/automatisés sur devices réels Android 8 → Android 14.
- Profiling CPU/mémoire et tests d'impact batterie.

## Risques et mitigations
- Intégration IME complexe entre versions Android: maintenir abstraction côté `ime-service` et tester sur plusieurs API.
- Taille binaire / dépendances ML: proposer deux flavors (lite sans ML, full avec TFLite).
- Confidentialité mal gérée: par défaut tout local, option de cloud explicitement opt‑in.

## Dépendances de démarrage (Gradle)
- Kotlin stdlib
- androidx.core:core-ktx
- androidx.lifecycle:lifecycle-runtime-ktx
- androidx.datastore:datastore-preferences
- com.google.dagger:hilt-android
- org.tensorflow:tensorflow-lite (optionnel)

## Étapes suivantes (suggestions)
- Valider périmètre fonctionnel (features must/have/optional).
- Créer le repo Android Studio avec modules `ime-service` et `app`.
- Implémenter un prototype minimal `InputMethodService` (MVP).

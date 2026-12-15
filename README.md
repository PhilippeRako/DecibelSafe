# DecibelSafe

DecibelSafe est une application Android développée en **Kotlin** avec **Jetpack Compose** dans le cadre d'un projet de développement mobile en équipe.

Elle permet de surveiller l'amplitude sonore captée par le microphone d'un téléphone, de configurer un seuil d'alerte, de conserver un historique local des mesures et d'envoyer une alerte avec ntfy lorsque le seuil est dépassé.

## Fonctionnalités de la V1

- **Mesure sonore** : démarrage et arrêt de la mesure via le microphone du téléphone.
- **Alerte visuelle** : message rouge lorsque le niveau relatif dépasse le seuil choisi.
- **Alerte locale et ntfy** : affichage d'une notification Android et envoi d'une alerte réseau lors du premier dépassement du seuil pendant une mesure.
- **Seuil réglable** : de 30 à 100, avec des boutons `-5` et `+5`.
- **Historique local** : enregistrement du niveau maximal atteint pendant une session lorsque l'utilisateur appuie sur « Arrêter ».
- **Navigation** : passage entre les écrans *Mesure* et *Historique* avec Navigation Compose.

## Technologies utilisées

- Kotlin
- Jetpack Compose et Material 3
- Navigation Compose
- ViewModel, UiState et StateFlow
- `MediaRecorder` pour l'amplitude du microphone
- `SharedPreferences` pour l'historique local
- ntfy pour l'envoi des alertes réseau
- JUnit et Robolectric pour les tests

## Installation

1. Ouvrir le projet dans **Android Studio**.
2. Synchroniser les dépendances Gradle (*Sync Now*).
3. Vérifier que le SDK Android **API 35** est installé.
4. Lancer l'application sur un émulateur Android ou un téléphone compatible.
5. Autoriser le microphone.
6. Autoriser les notifications sur Android 13 et plus.

La configuration actuelle du projet utilise `compileSdk = 35` et `minSdk = 23` (Android 6.0 minimum).

Une connexion Internet est nécessaire uniquement pour envoyer les alertes avec ntfy.

## Utilisation

### Écran Mesure

1. Accorder l'accès au microphone.
2. Appuyer sur **Démarrer** pour mesurer le niveau sonore relatif.
3. Régler le seuil avec les boutons `-5` et `+5`.
4. Observer l'alerte visuelle si le seuil est dépassé.
5. Une notification Android locale et une alerte ntfy sont envoyées une seule fois pendant la mesure si le seuil est dépassé.
6. Appuyer sur **Arrêter** pour enregistrer le maximum observé dans l'historique.

### Écran Historique

Cet écran présente les mesures enregistrées localement. Chaque ligne contient la date et le niveau maximal relatif de la mesure. Un message spécifique s'affiche si l'historique est vide.

## Organisation du code

| Fichier | Rôle |
| --- | --- |
| `MainActivity.kt` | Point d'entrée, navigation, interface de mesure et alerte visuelle |
| `MesureViewModel.kt` | Seuil sonore et état associé |
| `HistoriqueViewModel.kt` | Enregistrement et lecture de l'historique local |
| `HistoriqueScreen.kt` | Affichage des mesures enregistrées |
| `NtfyApi.kt` | Envoi de l'alerte réseau avec ntfy |
| `NotificationAlerte.kt` | Création et affichage de la notification Android locale |

Le projet utilise une architecture **MVVM** : les ViewModels gèrent les états et les composants Compose les affichent.

## Autorisations

- `RECORD_AUDIO` : mesure du microphone.
- `INTERNET` : envoi de l'alerte avec ntfy.
- `POST_NOTIFICATIONS` : affichage de la notification locale sur Android 13 et plus.

Lors de la mesure, `MediaRecorder` crée temporairement un fichier audio dans le cache de l'application. Le code essaie de le supprimer à l'arrêt de la capture. L'historique conserve uniquement la date et le niveau maximal calculé, pas l'enregistrement audio.

Lorsqu'un dépassement est détecté, seul le niveau relatif est envoyé à ntfy. Aucun enregistrement audio n'est transmis.

## Tests

Le projet contient notamment :

- `MesureViewModelTest.kt` : vérification du seuil initial et de ses modifications.
- `HistoriqueViewModelTest.kt` : vérification de l'enregistrement d'une mesure.

Pour lancer les tests unitaires sous Windows :

```powershell
.\gradlew.bat :app:testDebugUnitTest
```

Il faut également vérifier manuellement sur l'émulateur ou un téléphone : le microphone, l'alerte visuelle, la notification locale, l'envoi ntfy, l'historique et la navigation.

## Limites connues de cette première version

- Le niveau du microphone est calculé à partir de `MediaRecorder.maxAmplitude`. Il s'agit de **décibels relatifs non calibrés**, et non d'une mesure acoustique officielle en dB SPL.
- Une alerte ntfy est envoyée une seule fois par mesure pour éviter l'envoi répété de notifications.
- L'utilisateur doit autoriser les notifications sur Android 13 et plus pour voir l'alerte locale.
- Une connexion Internet est nécessaire pour que ntfy reçoive l'alerte.
- Une session quittée sans appuyer sur **Arrêter** n'est pas enregistrée dans l'historique.
- Le bon fonctionnement du microphone et de ntfy doit être vérifié sur l'appareil utilisé pour la démonstration.

## Utilisation de l'intelligence artificielle

L'IA a été utilisée comme aide à la programmation et à la réflexion. Trois propositions ont fait l'objet de corrections ou de changements de choix :

1. **Correction de l'affichage en décibels** : la première approche pouvait laisser croire que le microphone donnait un niveau acoustique calibré. L'affichage a été précisé en « dB relatifs ».
2. **Choix de l'historique local** : une base de données plus complexe n'était pas nécessaire pour cette V1. L'historique est conservé simplement avec `SharedPreferences`.
3. **Limitation des alertes** : la notification Android et l'alerte ntfy sont envoyées une seule fois pendant une mesure afin d'éviter plusieurs alertes pour le même dépassement.

Ces choix sont à expliquer et à confirmer collectivement lors de la soutenance.

## État du projet

**V1 de démonstration** : les fonctionnalités principales sont codées. La validation définitive dépend de l'exécution réussie des tests, de la compilation et de la vérification des fonctionnalités sur un émulateur ou un téléphone.

## Sources utiles

- Documentation Android : https://developer.android.com/develop/ui/compose
- Navigation Compose : https://developer.android.com/develop/ui/compose/navigation
- ntfy : https://docs.ntfy.sh/

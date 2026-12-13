# DecibelSafe

DecibelSafe est une application Android développée en **Kotlin** avec **Jetpack Compose** dans le cadre d'un projet de développement mobile en équipe.

Elle permet de surveiller l'amplitude sonore captée par le microphone d'un téléphone, de configurer un seuil d'alerte, de conserver un historique des mesures et de rechercher des capteurs de bruit à proximité grâce à une API externe.

## Fonctionnalités de la V1

- **Mesure sonore** : démarrage et arrêt de la mesure via le microphone du téléphone.
- **Alerte visuelle** : message rouge lorsque le niveau relatif dépasse le seuil choisi.
- **Seuil réglable** : de 30 à 100, avec des boutons `-5` et `+5`.
- **Historique local** : enregistrement du niveau maximal atteint pendant une session lorsque l'utilisateur appuie sur « Arrêter ».
- **Navigation** : passage entre les écrans *Mesure* et *Historique* avec Navigation Compose.
- **Localisation** : demande de l'autorisation de localisation approximative pour rechercher des capteurs sonores proches.
- **Données externes** : consultation de l'API openSenseMap pour afficher la dernière mesure disponible d'un capteur sonore situé dans un rayon de 30 km, ainsi que sa distance et sa date.
- **États de l'API** : affichage de messages différents pendant le chargement, en cas de succès, lorsqu'aucune donnée n'est disponible et en cas d'erreur.

La disponibilité de capteurs sonores dépend de la zone géographique et des données publiées sur openSenseMap.

## Technologies utilisées

- Kotlin
- Jetpack Compose et Material 3
- Navigation Compose
- ViewModel, UiState et StateFlow
- `MediaRecorder` pour l'amplitude du microphone
- Google Play Services Location pour la localisation
- API REST openSenseMap et analyse JSON
- `SharedPreferences` pour l'historique local
- JUnit et Robolectric pour les tests

## Installation

1. Ouvrir le projet dans **Android Studio**.
2. Synchroniser les dépendances Gradle (*Sync Now*).
3. Vérifier que le SDK Android **API 35** est installé.
4. Lancer l'application sur un émulateur Android ou un téléphone compatible.
5. Autoriser le microphone et, pour la recherche de capteurs proches, la localisation.

La configuration actuelle du projet utilise `compileSdk = 35` et `minSdk = 23` (Android 6.0 minimum).

La recherche de localisation utilise les services de localisation Google. La recherche des capteurs nécessite également une connexion Internet.

## Utilisation

### Écran Mesure

1. Accorder l'accès au microphone.
2. Appuyer sur **Démarrer** pour mesurer le niveau sonore relatif.
3. Régler le seuil avec les boutons `-5` et `+5`.
4. Observer l'alerte si le seuil est dépassé.
5. Appuyer sur **Arrêter** pour enregistrer le maximum observé dans l'historique.

Pour consulter les données extérieures, autoriser la localisation puis appuyer sur **Chercher le bruit près de moi**. Si un capteur compatible est disponible, l'application affiche sa dernière mesure connue.

### Écran Historique

Cet écran présente les mesures enregistrées localement. Un message spécifique s'affiche si l'historique est vide.

## Organisation du code

| Fichier | Rôle |
| --- | --- |
| `MainActivity.kt` | Point d'entrée, navigation et interface de mesure |
| `MesureViewModel.kt` | Seuil, recherche sonore et états de l'API |
| `BruitLocalisation.kt` | Autorisation et récupération de la position |
| `BruitParisApi.kt` | Appel à openSenseMap, recherche de la station proche et lecture des données (nom historique du fichier) |
| `HistoriqueViewModel.kt` | Enregistrement et lecture de l'historique local |
| `HistoriqueScreen.kt` | Affichage des mesures enregistrées |

Le projet utilise une architecture **MVVM** : les ViewModels gèrent les états et les composants Compose les affichent.

## Autorisations

- `RECORD_AUDIO` : mesure du microphone.
- `ACCESS_COARSE_LOCATION` : recherche de capteurs près de la position approximative du téléphone.
- `INTERNET` : appel à l'API openSenseMap.

Lors de la mesure, `MediaRecorder` crée temporairement un fichier audio dans le cache de l'application. Le code essaie de le supprimer à l'arrêt de la capture. L'historique conserve uniquement la date et le niveau maximal calculé, pas l'enregistrement audio.

Lors d'une recherche géographique, les coordonnées sont utilisées dans la requête à openSenseMap. Aucun enregistrement du microphone n'est envoyé à cette API.

## Tests

Le projet contient notamment :

- `MesureViewModelTest.kt` : vérification du seuil initial et de ses modifications.
- `HistoriqueViewModelTest.kt` : vérification de l'enregistrement d'une mesure.
- `MesureUiStateTest.kt` : vérification des messages affichés pour les différents états de recherche sonore.

Pour lancer les tests unitaires sous Windows :

```powershell
.\gradlew.bat :app:testDebugUnitTest
```

Il faut également vérifier manuellement sur l'émulateur ou un téléphone : le microphone, l'alerte, l'historique, la navigation et la récupération de données externes.

## Limites connues de cette première version

- Le niveau du microphone est calculé à partir de `MediaRecorder.maxAmplitude`. Il s'agit de **décibels relatifs non calibrés**, et non d'une mesure acoustique officielle en dB SPL.
- Les valeurs du microphone ne doivent **pas** être comparées directement aux mesures en dB(A) des capteurs externes.
- Les capteurs openSenseMap peuvent être absents, inactifs ou publier des mesures anciennes. La V1 n'impose pas de limite d'ancienneté.
- La position demandée est approximative ; la distance affichée reste indicative.
- Une session quittée sans appuyer sur **Arrêter** n'est pas enregistrée dans l'historique.
- Le bon fonctionnement de l'API et de la localisation doit être vérifié sur l'appareil utilisé pour la démonstration.

## Utilisation de l'intelligence artificielle

L'IA a été utilisée comme aide à la programmation et à la réflexion. Trois propositions ont fait l'objet de corrections ou de changements de choix :

1. **Correction de l'affichage en décibels** : la première approche pouvait laisser croire que le microphone donnait un niveau acoustique calibré. L'affichage a été précisé en « dB relatifs ».
2. **Remplacement de données fixes à Paris** : l'idée d'afficher uniquement des données routières d'une station parisienne a été remplacée par une recherche géographique selon la position du téléphone.
3. **Correction du choix du capteur** : une première recherche prenait le premier capteur trouvé ; la sélection a été modifiée pour rechercher le capteur sonore disponible le plus proche.

Ces choix sont à expliquer et à confirmer collectivement lors de la soutenance.

## État du projet

**V1 de démonstration** : les fonctionnalités principales sont codées. La validation définitive dépend de l'exécution réussie des tests, de la compilation et de la vérification des fonctionnalités sur un émulateur ou un téléphone.

## Sources utiles

- Documentation Android : https://developer.android.com/develop/ui/compose
- Navigation Compose : https://developer.android.com/develop/ui/compose/navigation
- API openSenseMap : https://docs.opensensemap.org/

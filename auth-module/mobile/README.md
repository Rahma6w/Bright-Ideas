# Bright Ideas : application mobile (Flutter et Dart)

Application Android indépendante du site web. Elle utilise le **même backend Spring Boot et la même base MongoDB**, sans aucune modification de ces deux parties.

## État de vérification (à lire en premier)

| Élément | État |
|---|---|
| Équilibre de la syntaxe, présence des fichiers importés | Contrôlé automatiquement |
| `flutter pub get`, `flutter analyze`, `flutter test`, lancement sur Android | **Non testé** : Flutter n'a pas pu être installé là où le code a été écrit |
| Communication avec le backend (cookie de session, token CSRF) | **Non testé**, ni côté mobile ni côté backend complet |

Le premier travail est donc de lancer `flutter analyze`. Si des erreurs apparaissent, copiez-les à Claude pour les corriger.

## 1. Installer les outils (une seule fois)

1. **Flutter** : suivez https://docs.flutter.dev/install (choisissez Windows, puis Android).
2. **Android Studio**, avec l'**Android SDK** et un **émulateur** : *More actions → Virtual Device Manager → Create Device* (par exemple un Pixel).
3. Acceptez les licences et vérifiez :
```powershell
flutter doctor --android-licenses
flutter doctor
```
La ligne **Android toolchain** doit être cochée. Les lignes Chrome et Visual Studio ne concernent pas ce projet.

## 2. Préparer le projet

Ce dossier contient le code Dart, mais pas les fichiers propres à Android, que Flutter génère lui-même. Dans le dossier `mobile` :

```powershell
cd auth-module\mobile
flutter create --project-name bright_ideas --org com.brightideas --platforms=android .
flutter pub get
```
`flutter create` ajoute le dossier `android/` sans écraser `lib/`. Si le message mentionne que `lib/main.dart` a été remplacé, décompressez de nouveau le zip par-dessus.

### Deux modifications dans `android\app\src\main\AndroidManifest.xml`
1. Juste **avant** la ligne `<application`, ajoutez :
```xml
<uses-permission android:name="android.permission.INTERNET" />
```
2. Dans la balise `<application`, ajoutez cet attribut (HTTP autorisé en développement) :
```xml
android:usesCleartextTraffic="true"
```
Dans le manifeste du dossier `src\main`, vous pouvez aussi remplacer `android:label` par `Bright Ideas`.

> Pour une version publiée, retirez `usesCleartextTraffic` et utilisez HTTPS.

## 3. Lancer

**Terminal 1 : backend** (MongoDB démarré), depuis `auth-module\backend` :
```powershell
mvn spring-boot:run
```

**Terminal 2 : application**, depuis `auth-module\mobile` :
```powershell
flutter emulators
flutter emulators --launch <identifiant_de_votre_émulateur>
flutter run
```
Si une seule cible est disponible, `flutter run` suffit. Pendant l'exécution : `r` recharge le code, `R` redémarre, `q` quitte.

### L'adresse du backend
Dans l'émulateur, `localhost` est le téléphone lui-même : l'application utilise donc `http://10.0.2.2:8080` (votre PC). Pour changer, sans modifier le code :

- **Vrai téléphone en USB** (le plus simple) : activez le débogage USB, puis
```powershell
adb reverse tcp:8080 tcp:8080
flutter run --dart-define=API_URL=http://localhost:8080
```
- **Vrai téléphone en Wi-Fi** : même réseau que le PC, adresse IP du PC (`ipconfig`), port 8080 autorisé dans le pare-feu Windows :
```powershell
flutter run --dart-define=API_URL=http://192.168.1.20:8080
```

Dans le fichier `.env` du projet, gardez `SESSION_COOKIE_SECURE=false` tant que vous utilisez HTTP, sinon le cookie de session est refusé.

## 4. Vérifier chaque fonction

| Fonction | À faire | Résultat attendu |
|---|---|---|
| Validation | Sign in sans rien saisir | Messages d'erreur sous les champs |
| Créer un compte | Onglet **Create account**, remplir, valider | Retour sur Sign in avec un message vert et l'e-mail déjà saisi |
| E-mail unique | Recréer le même compte | Erreur sous le champ Email |
| Connexion | Se connecter | Page « Welcome » |
| Session conservée | Fermer l'application et la rouvrir | Retour direct sur « Welcome » |
| Invité | **Enter without an account**, puis **Open member area** | Message de refus |
| Mot de passe oublié | **Forgot password?**, saisir l'e-mail | Message vert |
| Réinitialisation | Voir ci-dessous | Retour sur Sign in avec un message vert |

**Réinitialiser le mot de passe** : tant que `MAIL_MODE=log`, le lien apparaît dans la console du backend après `[DEV MAIL]`. Copiez la partie qui suit `token=` (ou le lien complet), appuyez sur **I have a reset code** dans l'application et collez-la dans **Reset code**. Le lien reçu par e-mail ouvre le **site web**, ce qui fonctionne aussi.

## 5. Les fichiers et leur rôle

```text
mobile/
├── pubspec.yaml                  Liste des bibliothèques (comme package.json)
├── lib/
│   ├── main.dart                 Point de départ : prépare les cookies puis lance l'application
│   ├── app.dart                  Racine : thème, navigation, objets partagés (Provider)
│   ├── core/
│   │   ├── config.dart           Adresse du backend (API_URL)
│   │   ├── routes.dart           Noms des écrans
│   │   ├── theme.dart            Couleurs et police de la maquette
│   │   └── validators.dart       Règles de validation des champs
│   ├── data/
│   │   ├── api_client.dart       Requêtes HTTP, cookie de session, token CSRF, erreurs
│   │   ├── auth_repository.dart  Une fonction par route du backend
│   │   └── models/app_user.dart  Utilisateur (membre ou invité)
│   ├── state/auth_controller.dart  Garde l'utilisateur courant
│   ├── screens/                  Un fichier par écran
│   │   ├── startup_screen.dart       Au lancement : une session existe-t-elle ?
│   │   ├── login_screen.dart         Login Screen
│   │   ├── register_screen.dart      Register Screen
│   │   ├── forgot_password_screen.dart
│   │   ├── reset_password_screen.dart
│   │   └── home_screen.dart          Page provisoire après connexion
│   └── widgets/                  Éléments réutilisables
│       ├── auth_scaffold.dart        Fond beige, marges, défilement
│       ├── auth_card.dart            Carte blanche, titre, onglets, mentions légales
│       ├── app_text_field.dart       Champ de saisie
│       ├── password_field.dart       Champ mot de passe avec Show / Hide
│       ├── app_buttons.dart          Boutons principal, secondaire et lien
│       └── message_banner.dart       Message d'erreur ou de succès
└── test/                         Tests automatiques
```

**Principes à retenir**
- **Tout est un widget.** Un écran est un widget qui en assemble d'autres (`Column`, `Text`, `AuthCard`...).
- **StatefulWidget** quand l'écran change (chargement, erreur). Le changement passe par `setState(() { ... })`, qui redessine l'écran.
- **Les écrans ne font pas de requêtes.** Ils appellent `AuthRepository`, qui s'appuie sur `ApiClient`. Si le backend change, on modifie un seul endroit.
- **`async` et `await`** attendent la réponse du serveur sans bloquer l'écran. Après chaque `await`, `if (!mounted) return;` vérifie que l'écran existe encore.
- **Les erreurs** du backend (`{message, fieldErrors}`) deviennent une `ApiException` : `message` s'affiche dans le bandeau rouge, `fieldErrors` sous les champs.

## 6. Commandes utiles

```powershell
flutter pub get        # installer les bibliothèques
flutter analyze        # détecter les erreurs et mauvaises pratiques
flutter test           # lancer les tests
flutter run            # lancer l'application
flutter clean          # nettoyer en cas de comportement étrange
```

## 7. Problèmes fréquents

| Symptôme | Cause probable et solution |
|---|---|
| « We can't reach the server at http://10.0.2.2:8080 » | Backend arrêté, ou MongoDB arrêté. Testez `http://localhost:8080/api/auth/csrf` dans le navigateur du PC |
| Même message sur un vrai téléphone | Utiliser `adb reverse` ou l'adresse IP du PC, et ouvrir le port 8080 |
| Erreur 403 à la connexion | Cookie de session non renvoyé : vérifier `SESSION_COOKIE_SECURE=false` dans `.env`, puis redémarrer le backend |
| `Cleartext HTTP traffic not permitted` | L'attribut `usesCleartextTraffic` manque dans le manifeste |
| La police n'est pas Instrument Sans | Elle est téléchargée au premier lancement : l'émulateur doit avoir Internet. Sinon, la police par défaut s'affiche, sans autre effet |
| `flutter pub get` échoue sur la version de Dart | Mettre Flutter à jour avec `flutter upgrade` |
| Trop de tentatives (429) | Limite du backend sur 15 minutes : redémarrer le backend en développement |

## Suppression de compte
- **Delete my account** (`delete_account_screen.dart`) : bouton sur l'accueil pour un membre. Mot de passe, mot `DELETE`, boîte de confirmation ; après la suppression, le cookie du téléphone est effacé (`ApiClient.clearSession`) et l'écran de connexion s'affiche.
- Tests : `flutter test` (`account_rules_test`, `account_repository_test`, `delete_account_screen_test`). Voir le `README.md` à la racine, section 9.

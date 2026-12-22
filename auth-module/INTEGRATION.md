# Guide d'intégration : Suppression de son propre compte

Ce ZIP est le projet `auth-module-v5` **avec uniquement la suppression de compte** : il se lance et se teste seul.
L'authentification existante n'est pas modifiée, et **aucun fichier du backend existant n'est modifié**.

## Fichiers existants modifiés (ajouts seulement)
| Fichier | Modification |
|---|---|
| `frontend/src/App.jsx`, `components/Home/Home.jsx` | zone `delete-account` et bouton « Delete my account » (membres seulement) |
| `frontend/vite.config.js`, `package.json`, `package-lock.json` | configuration des tests |
| `mobile/lib/app.dart`, `main.dart`, `core/routes.dart`, `screens/home_screen.dart` | dépôt, route et bouton |
| `mobile/lib/data/api_client.dart` | méthode `clearSession()` (efface le cookie du téléphone) |
| `README.md`, `database/README.md`, `mobile/README.md`, `postman/...json` | documentation ; requêtes Postman 18 à 22 |

## Fichiers créés
- Backend : `account/` (5 fichiers : contrôleur, service, requête, événement `AccountDeleted`, `DeletionConfirmation`) ; tests `account/` (3 classes).
- Web : `components/DeleteAccount/` (composant, CSS, 8 tests), `components/ConfirmDialog/`, `Data/account.js`, `Data/account.test.js`, `App.test.jsx`, `test/setup.js`.
- Flutter : `screens/delete_account_screen.dart`, `data/account_repository.dart`, `core/account_rules.dart`, `widgets/danger_button.dart` ; tests dans `mobile/test/`.
- `docs/uml/` (sources `.puml` et images), ce guide.

## Dépendances ajoutées
- Backend : aucune. Flutter : aucune.
- Web (développement seulement) : `vitest`, `jsdom`, `@testing-library/react`, `@testing-library/dom`, `@testing-library/user-event`, `@testing-library/jest-dom`.

## Intégrer dans le projet complet
1. Copier les fichiers créés ; fusionner les fichiers modifiés (ajouts de quelques lignes).
2. **Données des autres modules** : faire écouter `AccountDeleted(userId)` par les modules qui rattachent des données à un compte (publications, crédits, messages) :
   ```java
   @EventListener
   public void onAccountDeleted(AccountDeleted event) { /* supprimer ou anonymiser les données de event.userId() */ }
   ```
3. Déplacer le bouton « Delete my account » dans la page Paramètres quand elle existera (`DeleteAccount` et `DeleteAccountScreen` sont autonomes).

## Fusion avec Administration (l'autre ZIP)
Les deux fonctionnalités modifient les mêmes fichiers d'intégration. Partir du ZIP Administration, puis :
| Fichier | À ajouter depuis ce ZIP |
|---|---|
| `frontend/src/App.jsx` | `import DeleteAccount from './components/DeleteAccount/DeleteAccount.jsx'` ; avant `if (user && page !== 'reset')`, le bloc `if (user?.role === 'MEMBER' && area === 'delete-account') { ... }` (garder le `closeArea` de l'administration) |
| `frontend/src/components/Home/Home.jsx` | le bloc `{user.role === 'MEMBER' && ( <button ...>Delete my account</button> )}` à côté du bouton « Administration » |
| `mobile/lib/core/routes.dart` | `static const String deleteAccount = '/account/delete';` |
| `mobile/lib/main.dart` | `accountRepository: AccountRepository(apiClient)` et l'import |
| `mobile/lib/app.dart` | import de `delete_account_screen.dart` et `account_repository.dart`, paramètre `accountRepository`, `Provider<AccountRepository>.value(...)`, route `AppRoutes.deleteAccount => const DeleteAccountScreen()` |
| `mobile/lib/screens/home_screen.dart` | le bloc `if (user?.role == 'MEMBER') ...[ ... 'Delete my account' ... ]` |
| `mobile/lib/data/api_client.dart` | remplacer par la version de ce ZIP (l'administration ne la modifie pas) |
| `frontend/src/App.test.jsx` | garder celui de l'administration (les 4 tests de ce ZIP utilisent un autre fichier d'API simulée ; à fusionner à la main si besoin) |
| `mobile/test/fake_api.dart` | remplacer par la version de ce ZIP (elle contient celle de l'administration) |
| `README.md`, `database/README.md`, `mobile/README.md`, Postman | ajouter les sections (numérotées 9 ici et 8 dans l'administration) ; renuméroter les requêtes Postman 18 à 22 en 43 à 47 |
Les fichiers `ConfirmDialog/`, `danger_button.dart`, `vite.config.js`, `package.json`, `test/setup.js` sont **identiques** dans les deux ZIP.

## Lancer
```bash
docker compose up -d mongo                      # ou MongoDB local (voir README.md)
cd backend && mvn spring-boot:run               # API sur http://localhost:8080
cd frontend && npm install && npm run dev       # http://localhost:5173
cd mobile && flutter pub get && flutter run --dart-define=API_URL=http://10.0.2.2:8080
```

## Vérifier
```bash
cd backend && mvn test
cd frontend && npm test && npm run build
cd mobile && flutter analyze && flutter test
```

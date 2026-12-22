# Administration : comptes et publications

Fonctionnalité de **Elaa**. Branche Git recommandée : `feature/administration`.
Ce dossier est la documentation complète de la fonctionnalité ; le `README.md` du projet n'est pas modifié.

## 1. Ce que fait la fonctionnalité

Un administrateur peut, sur le **Web (React)** et sur **mobile (Flutter)** :

| Domaine | Actions |
|---|---|
| Accès | Se connecter avec la connexion existante ; seules les routes `/api/admin/**` d'un compte `ADMIN` répondent |
| Comptes | Liste paginée, recherche (nom ou e-mail), filtres statut et rôle, détail, **suspendre**, **réactiver** (avec confirmation) |
| Publications | Liste paginée, recherche (titre ou description), filtres catégorie et état de modération, détail, **masquer**, **rétablir** (avec confirmation) |
| Interface | Accueil de l'administration (deux accès), états de chargement, liste vide, erreur et succès |

Règles : un administrateur ne peut pas se suspendre lui-même ; seuls les comptes membres se suspendent ; un compte suspendu perd ses sessions ouvertes et ne peut plus se connecter ; masquer une publication ne supprime rien et ne change ni son propriétaire ni son contenu.

**Hors périmètre** (autres membres de l'équipe) : tableau de bord et statistiques (Rahma), badges et signalements (Hatem), création des idées (Mariem). L'accueil de l'administration est le point d'accroche du tableau de bord.

## 2. Structure

| Couche | Nouveaux fichiers |
|---|---|
| Backend `admin/` | `AdminUserController`, `AdminUserService`, `AdminUserResponse`, `PageResponse`, `SuspensionRules`, `SearchText`, `AdminPublicationController`, `AdminPublicationService`, `AdminPublicationResponse`, `PublicationFields`, `PublicationStatus`, `IdForms`, `Excerpt` ; `user/AccountStatus` |
| Backend tests | `SearchTextTest`, `SuspensionRulesTest`, `ExcerptTest`, `IdFormsTest`, `AdminUserServiceTest`, `AdminPublicationServiceTest` (unitaires) ; `AdminUsersFlowTest`, `AdminPublicationsFlowTest` (intégration, vraie base de test) |
| Web `components/Admin/` | `AdminArea`, `AdminShell`, `AdminHome`, `AdminLogin`, `AdminUsers`, `AdminUserDetail`, `AdminPublications`, `AdminPublicationDetail`, `AdminShared` + CSS + 6 fichiers de test ; `components/ConfirmDialog/` ; `Data/admin.js` (+ test) ; `App.administration.test.jsx` |
| Flutter | `screens/admin_home_screen`, `admin_users_screen`, `admin_user_detail_screen`, `admin_publications_screen`, `admin_publication_detail_screen` ; `data/admin_repository` ; `models/admin_user`, `admin_publication` ; `widgets/status_chip`, `danger_button` ; tests dans `mobile/test/` |
| Documentation | `docs/administration/` : ce fichier, `publications-integration.md`, `uml/` (sources `.puml` et images) ; `postman/administration.postman_collection.json` |

**Fichiers existants modifiés (ajouts seulement ; l'authentification n'est pas touchée)** :
`backend/.../user/User.java` (champs `status`, `suspended_at`, méthodes `suspend` / `reactivate`), `security/SecurityConfig.java` (une règle : `/api/admin/**` → `hasRole("ADMIN")`), `session/AuthService.java` (refus d'un compte suspendu), `frontend/src/App.jsx` et `Home.jsx` (adresse `/admin`, bouton « Administration »), `frontend/vite.config.js`, `package.json`, `package-lock.json` (tests), `mobile/lib/app.dart`, `main.dart`, `core/routes.dart`, `screens/home_screen.dart`, `.gitignore`.

**Dépendances ajoutées** : aucune au backend ni à Flutter. Web, **développement seulement** : `vitest`, `jsdom`, `@testing-library/react`, `@testing-library/dom`, `@testing-library/user-event`, `@testing-library/jest-dom`.

## 3. Installation et exécution
```bash
# Prérequis : Java 17+, Maven, Node 20+, Flutter 3.24+, MongoDB (docker compose up -d mongodb)
cp .env.example .env                              # puis adapter les valeurs ; .env n'est jamais versionné
cd backend  && mvn spring-boot:run                # API : http://localhost:8080
cd frontend && npm install && npm run dev         # Web : http://localhost:5173
cd mobile   && flutter pub get && flutter run --dart-define=API_URL=http://10.0.2.2:8080
```
**Créer un administrateur** (aucun n'est créé automatiquement) : s'inscrire normalement, puis dans `mongosh` :
`db.users.updateOne({ email: "votre@adresse" }, { $set: { role: "ADMIN" } })`, puis se déconnecter et se reconnecter (le rôle est lu à la connexion).
Accès : Web `http://localhost:5173/admin` (ou bouton « Administration » sur l'accueil) ; mobile : se connecter, puis « Administration ».

## 4. API (toutes réservées au rôle ADMIN ; les écritures exigent le jeton CSRF)
| Route | Réponses |
|---|---|
| `GET /api/admin/users?query&status&role&page&size` | 200 · 401 · 403 |
| `GET /api/admin/users/{id}` | 200 · 404 |
| `POST /api/admin/users/{id}/suspend` | 200 · 404 · 409 (soi-même ou administrateur) |
| `POST /api/admin/users/{id}/reactivate` | 200 · 404 |
| `GET /api/admin/publications?query&category&visibility&status&page&size` | 200 |
| `GET /api/admin/publications/categories` | 200 |
| `GET /api/admin/publications/{id}` | 200 · 404 |
| `POST /api/admin/publications/{id}/hide` · `/restore` | 200 · 404 |

`page ≥ 0`, `1 ≤ size ≤ 50`. `status` : `ACTIVE`/`SUSPENDED` (comptes), `VISIBLE`/`HIDDEN` (publications). Aucune réponse ne contient de mot de passe.

## 5. Sécurité
- **Une seule règle** dans `SecurityConfig` protège toutes les routes d'administration (anonyme → 401, membre ou invité → 403). L'écran n'est jamais la seule protection.
- Sessions et CSRF existants réutilisés. Aucune route de connexion supplémentaire.
- Suspension : `credentials_version` augmente, donc `CredentialsVersionFilter` (existant) ferme les sessions du compte. La connexion d'un compte suspendu est refusée **après** vérification du mot de passe : un inconnu n'apprend rien.
- La recherche neutralise les caractères spéciaux (`SearchText`) : `.*` est cherché tel quel.

## 6. Contrat avec les publications (à confirmer avec Mariem et Rahma)
Le projet ne contient **aucun modèle de publication**. L'administration lit la collection comme des documents génériques, sans classe `Post` ni donnée d'essai. Champs lus : `title`, `description`, `category`, `visibility`, `author_id`, `created_at`, `updated_at` ; champs écrits : `hidden`, `hidden_at`, `hidden_by` (seulement). Collection `posts` par défaut (`app.admin.publications-collection`). Si leurs noms diffèrent, **`PublicationFields.java` est le seul fichier à adapter**.

> Le fil d'idées doit **exclure les documents où `hidden` vaut `true`**, sinon masquer n'a aucun effet pour les membres.

Questions à leur poser et détails : `publications-integration.md`.

## 7. Tests et état de vérification
```bash
cd backend  && mvn test                           # MongoDB sur localhost:27017 ; base idea_workshop_test, vidée avant chaque test
cd frontend && npm test && npm run build
cd mobile   && flutter analyze && flutter test
```
| Vérification | État à la livraison |
|---|---|
| Web : `npm test` (9 fichiers, **61 tests**) et `npm run build` | **Exécuté : 61 réussis, 0 échec ; compilation réussie** |
| Java : syntaxe de tous les fichiers ; règles sans Spring (`SearchText`, `SuspensionRules`, `Excerpt`) exécutées | Exécuté : valide |
| Flutter, couche données (modèles, `AdminRepository`) | Exécuté hors SDK Flutter : `dart analyze` sans erreur, **25 tests réussis** |
| Flutter, écrans : syntaxe | Valide ; `flutter analyze` et `flutter test` (dont `admin_screens_test`) **non exécutés** |
| Backend : compilation Spring, `mvn test` (8 classes) | **Non exécuté** (Maven Central inaccessible) |
| Postman (`postman/administration.postman_collection.json`, 30 requêtes) | JSON et scripts valides ; **non lancé** |
| Contre la vraie collection des publications | **Impossible** : elle n'existe pas dans ce projet |

Les tests d'intégration créent des publications **dans la base de test** seulement : aucune donnée n'est ajoutée à la base de développement.

## 8. UML (`uml/`)
`usecase-administration`, `seq-admin-acces`, `seq-admin-liste-recherche`, `seq-admin-suspension`, `seq-admin-reactivation`, `seq-admin-publications-liste`, `seq-admin-publication-moderation`, `class-admin` : fichiers `.puml` (sources) et `.png`.

## 9. Postman
Importer `postman/administration.postman_collection.json`, renseigner `adminEmail` et `adminPassword` (compte `ADMIN` créé à la section 3), puis lancer **dans l'ordre**. Les requêtes publications sont ignorées si la base ne contient aucune publication. La collection `auth.postman_collection.json` d'origine n'est pas modifiée.

## 10. Intégration dans le projet complet
1. Merge de la branche. Avec la branche **SuppressionCompte**, six fichiers d'intégration sont en conflit (testé dans un dépôt d'essai) : `frontend/src/App.jsx`, `components/Home/Home.jsx`, `mobile/lib/app.dart`, `main.dart`, `core/routes.dart`, `screens/home_screen.dart`. Ajouts à reporter, une fois Administration en place :

| Fichier | À ajouter pour la fonctionnalité « Suppression du compte » |
|---|---|
| `frontend/src/App.jsx` | `import DeleteAccount from './components/DeleteAccount/DeleteAccount.jsx'` ; avant `if (user && page !== 'reset')`, le bloc `if (user?.role === 'MEMBER' && area === 'delete-account') { ... }` |
| `frontend/src/components/Home/Home.jsx` | le bloc `{user.role === 'MEMBER' && ( <button ...>Delete my account</button> )}` à côté du bouton « Administration » |
| `mobile/lib/core/routes.dart` | `static const String deleteAccount = '/account/delete';` |
| `mobile/lib/main.dart` | l'import de `account_repository.dart` et `accountRepository: AccountRepository(apiClient)` |
| `mobile/lib/app.dart` | imports de `account_repository.dart` et `delete_account_screen.dart`, paramètre `accountRepository`, `Provider<AccountRepository>.value(...)`, route `AppRoutes.deleteAccount => const DeleteAccountScreen()` |
| `mobile/lib/screens/home_screen.dart` | le bloc `if (user?.role == 'MEMBER') ...[ ... 'Delete my account' ... ]` |

   Tout le reste (backend, documentation, Postman, tests, `package.json`, `.gitignore`) fusionne sans conflit. Après résolution : 76 tests web réussis, compilation réussie, 31 tests Dart (hors SDK Flutter) réussis.
2. **Publications** : faire valider le contrat (section 6) par Mariem et Rahma, et faire exclure `hidden: true` du fil d'idées.
3. **Tableau de bord (Rahma)** : brancher ses pages dans `AdminHome.jsx` / `admin_home_screen.dart`.
4. **Signalements (Hatem)** : intégration seulement quand son API existera ; rien n'est implémenté ici.

## 11. Limites connues
- Modération non testée contre une vraie collection de publications (voir sections 6 et 7).
- Le filtre `visibility` existe dans l'API mais pas dans les écrans (valeurs dépendantes de leur modèle).
- Pas de journal des actions d'administration, de motif de suspension, de changement de rôle ni de suppression d'autres comptes (non demandés).
- Mobile : l'administrateur utilise l'écran de connexion existant ; l'écran « Administration » refuse les autres rôles, et le serveur aussi.
- Le document de Phase 1 indique une administration réservée au Web ; l'application mobile l'offre aussi (demande de l'équipe) : à mettre à jour.

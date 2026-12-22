# Module d'authentification (React, Spring Boot, MongoDB)

## État de vérification (à lire en premier)

| Élément | État |
|---|---|
| Interface React : compilation (esbuild) et parcours dans un navigateur avec une **API simulée** | Testé |
| Largeurs 1440, 1100, 768, 375 et 320 px, sans défilement horizontal | Testé |
| Java : syntaxe de tous les fichiers ; génération et empreinte des tokens de réinitialisation | Testé |
| Backend Spring Boot : **compilation**, démarrage, `AuthFlowTest` | **Non testé** (dépendances Maven indisponibles) |
| Connexion à MongoDB et index, Docker Compose, envoi d'e-mail, collection Postman | **Non testé** |
| Frontend avec Vite (`npm install`, `npm run build`) et liaison réelle avec le backend | **Non testé** |

Commencez par `mvn test` dans `backend/`, puis suivez les tests Postman. Aucun audit de sécurité n'a été réalisé.

## Application mobile
L'application Flutter (Android) est dans `mobile/` et utilise le même backend : voir `mobile/README.md`.

## 1. Prérequis
Java 17 ou plus, Maven 3.9, Node.js 20 ou plus, MongoDB Community Server (ou Docker), démarré sur le port 27017.

## 2. Installation et lancement

```bash
# 1. Configuration (à la racine)
cp .env.example .env

# 2. Base de données : MongoDB installé localement, ou avec Docker
docker compose up -d

# 3. Backend : http://localhost:8080 (les index sont créés au démarrage)
cd backend
mvn test            # nécessite MongoDB démarré
mvn spring-boot:run

# 4. Frontend, dans un second terminal : http://localhost:5173
cd frontend
npm install
npm run dev
```
Sous Windows (invite de commandes), remplacer `cp` par `copy`. Ouvrir le site avec `localhost`, pas `127.0.0.1` (CORS et cookie).

## 3. Arborescence

```text
auth-module/
├── backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/ideaworkshop/auth/
│   │   │   │   ├── account/
│   │   │   │   │   └── AccountController.java
│   │   │   │   ├── config/
│   │   │   │   │   ├── AppProperties.java
│   │   │   │   │   └── ClockConfig.java
│   │   │   │   ├── error/
│   │   │   │   │   ├── ApiError.java
│   │   │   │   │   ├── ApiException.java
│   │   │   │   │   └── GlobalExceptionHandler.java
│   │   │   │   ├── passwordreset/
│   │   │   │   │   ├── LogResetMailer.java
│   │   │   │   │   ├── PasswordResetController.java
│   │   │   │   │   ├── PasswordResetService.java
│   │   │   │   │   ├── PasswordResetToken.java
│   │   │   │   │   ├── ResetRequested.java
│   │   │   │   │   ├── ResetTokens.java
│   │   │   │   │   └── SmtpResetMailer.java
│   │   │   │   ├── security/
│   │   │   │   │   ├── AuthPrincipal.java
│   │   │   │   │   ├── CredentialsVersionFilter.java
│   │   │   │   │   ├── RateLimiter.java
│   │   │   │   │   ├── SecurityConfig.java
│   │   │   │   │   └── SessionManager.java
│   │   │   │   ├── session/
│   │   │   │   │   ├── AuthController.java
│   │   │   │   │   ├── AuthService.java
│   │   │   │   │   ├── LoginRequest.java
│   │   │   │   │   ├── MessageResponse.java
│   │   │   │   │   ├── PasswordValidator.java
│   │   │   │   │   ├── RegisterRequest.java
│   │   │   │   │   ├── UserResponse.java
│   │   │   │   │   └── ValidPassword.java
│   │   │   │   ├── user/
│   │   │   │   │   ├── Emails.java
│   │   │   │   │   ├── Role.java
│   │   │   │   │   ├── User.java
│   │   │   │   │   └── UserRepository.java
│   │   │   │   └── AuthApplication.java
│   │   │   └── resources/
│   │   │       └── application.yml
│   │   └── test/
│   │       ├── java/com/ideaworkshop/auth/
│   │       │   └── AuthFlowTest.java
│   │       └── resources/
│   │           └── application.yml
│   └── pom.xml
├── database/
│   └── README.md
├── frontend/
│   ├── public/
│   │   └── .gitkeep
│   ├── src/
│   │   ├── Data/
│   │   │   ├── api.js
│   │   │   └── validation.js
│   │   ├── assets/
│   │   │   └── alex-morgan.png
│   │   ├── components/
│   │   │   ├── AuthCard/
│   │   │   │   ├── AuthCard.jsx
│   │   │   │   └── AuthCard.module.css
│   │   │   ├── ForgotPassword/
│   │   │   │   └── ForgotPassword.jsx
│   │   │   ├── Home/
│   │   │   │   ├── Home.jsx
│   │   │   │   └── Home.module.css
│   │   │   ├── Legal/
│   │   │   │   └── Legal.jsx
│   │   │   ├── Login/
│   │   │   │   └── Login.jsx
│   │   │   ├── PasswordInput/
│   │   │   │   ├── PasswordInput.jsx
│   │   │   │   └── PasswordInput.module.css
│   │   │   ├── Presentation/
│   │   │   │   ├── Presentation.jsx
│   │   │   │   └── Presentation.module.css
│   │   │   ├── Register/
│   │   │   │   └── Register.jsx
│   │   │   ├── ResetPassword/
│   │   │   │   └── ResetPassword.jsx
│   │   │   └── Form.module.css
│   │   ├── App.css
│   │   ├── App.jsx
│   │   ├── index.css
│   │   └── main.jsx
│   ├── .gitignore
│   ├── index.html
│   ├── package.json
│   └── vite.config.js
├── postman/
│   └── auth.postman_collection.json
├── .env.example
├── .gitignore
├── README.md
└── docker-compose.yml
```

## 4. Fonctionnement

**Frontend** (`frontend/src`) : `App.jsx` choisit l'écran affiché, `components/` contient un dossier par composant (`.jsx` et `.module.css`, styles communs dans `Form.module.css`), `Data/` les appels à l'API et la validation. L'adresse du backend est dans `Data/api.js`.

**Backend** (`backend/src/main/java/.../auth`) : `session/` inscription, connexion, invité, déconnexion ; `passwordreset/` mot de passe oublié ; `account/` exemple de route privée ; `security/` règles d'accès, sessions et limitation de débit ; `user/` entité et accès aux données ; `error/` format des erreurs.

**Base de données** : collections `users` et `password_reset_tokens`, décrites dans `database/README.md`. Par rapport aux champs demandés, `credentials_version` ferme les sessions après un changement de mot de passe. MongoDB n'est pas une base relationnelle : ce choix remplace l'exigence initiale.

### Parcours
1. **Inscription** : validation, e-mail unique (contrôle et index unique), mot de passe haché avec bcrypt (coût 12), message de confirmation.
2. **Connexion** : le serveur ouvre une session et envoie un cookie `HttpOnly`, `SameSite=Lax`. Le compte reste en base ; la session expire après 2 h d'inactivité et ne survit pas à un redémarrage du serveur.
3. **Invité** : session de rôle `GUEST`, sans enregistrement en base. `/api/account` lui répond 403.
4. **Mot de passe oublié** : token aléatoire de 256 bits, valable 30 min, à usage unique, seule son empreinte SHA-256 est enregistrée. La réponse ne révèle pas si le compte existe. En `MAIL_MODE=log`, le lien apparaît dans la console du backend (`[DEV MAIL]`).

### API
| Méthode et route | Accès | Succès | Erreurs principales |
|---|---|---|---|
| GET /api/auth/csrf | public | 200 | |
| POST /api/auth/register | public | 201 | 400, 409, 429 |
| POST /api/auth/login | public | 200 | 400, 401, 429 |
| POST /api/auth/guest | public | 200 | |
| POST /api/auth/logout | public | 204 | |
| POST /api/auth/forgot-password | public | 200 | 400, 429 |
| POST /api/auth/reset-password | public | 200 | 400, 429 |
| GET /api/auth/me | membre ou invité | 200 | 401 |
| GET /api/account | membre, admin | 200 | 401, 403 |

Tout POST exige l'en-tête `X-CSRF-TOKEN` (403 sinon). `/csrf`, `/guest` et `/account` complètent les routes demandées.

## 5. Tests avec Postman
1. Importer `postman/auth.postman_collection.json`. Le token CSRF est ajouté automatiquement ; le cookie est géré par Postman.
2. Avec un backend démarré et une base vide, lancer les requêtes **01 à 14** dans l'ordre. Chacune vérifie son code HTTP.
3. Copier dans la console du backend la partie après `#token=` et la coller dans la variable de collection `resetToken` (valeur courante).
4. Lancer les requêtes **15 à 17**.

Pour rejouer la série, changer la variable `email`. Après plusieurs essais, une réponse 429 est normale (limites sur 15 minutes) : redémarrer le backend en développement.

| Fonction | Requêtes |
|---|---|
| Inscription, unicité, validation | 01 à 03 |
| Connexion, profil, route privée | 04 à 08 |
| Déconnexion | 09, 10 |
| Invité et permissions | 11 à 13 |
| Réinitialisation | 14 à 17 |

## 6. Avant la mise en production
- HTTPS, `SESSION_COOKIE_SECURE=true`, `MAIL_MODE=smtp`.
- Frontend et API sur le même site (ex. `app.exemple.com` et `api.exemple.com`), à cause de `SameSite=Lax`.
- Configurer l'hébergeur pour renvoyer `index.html` sur `/reset-password`, et adapter l'adresse de l'API dans `Data/api.js`.
- La limitation de débit et les sessions sont en mémoire : prévoir un stockage partagé pour plusieurs instances. Derrière un proxy, configurer la lecture de l'adresse IP réelle.
- Spring Boot 3.5 n'a plus de support open source depuis fin juin 2026 : prévoir avec l'équipe le passage à la version 4.
- Rédiger les pages Terms of Service et Community Guidelines.
- L'inscription indique qu'un e-mail est déjà utilisé (demandé) ; l'adresse n'est pas vérifiée par e-mail.

## 7. Intégration avec l'équipe
- Module créé sans code existant : adapter noms de paquets, navigation et styles aux conventions de l'équipe.
- Par défaut, toute nouvelle route est réservée aux membres. Ouvrir explicitement la lecture publique (visiteurs et invités) dans `SecurityConfig`.
- Le document du Sprint 1 cite le numéro de carte d'identité à l'inscription : il n'est pas inclus, selon la décision prise. En informer l'équipe.
- Aucun compte administrateur n'est créé : voir `database/README.md` pour en promouvoir un.
- La photo d'Alex Morgan est découpée dans la maquette (petite résolution) : la remplacer par le fichier d'origine.
- La police Instrument Sans (identification visuelle) est chargée depuis Google Fonts.

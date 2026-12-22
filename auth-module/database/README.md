# Base de données MongoDB (`idea_workshop`)

Aucun script n'est nécessaire en développement : la base et les collections sont créées à la première écriture,
et le backend crée les index au démarrage à partir des classes `User` et `PasswordResetToken`.

| Collection | Champs | Index |
|---|---|---|
| `users` | `_id`, `full_name`, `email`, `password_hash`, `role`, `credentials_version`, `created_at`, `updated_at` | `email` unique |
| `password_reset_tokens` | `_id` (identifiant du compte), `token_hash`, `expires_at`, `created_at` | `token_hash` unique, expiration sur `expires_at` |

Promouvoir un administrateur (dans `mongosh` ou le shell de Compass) :

```js
use idea_workshop
db.users.updateOne({ email: "adresse@exemple.com" }, { $set: { role: "ADMIN" } })
```

L'utilisateur doit ensuite se déconnecter puis se reconnecter.
En production, activer l'authentification MongoDB et mettre les identifiants dans `MONGODB_URI`.

## Suppression de compte

Supprimer son compte retire le document de `users` **et** le document de `password_reset_tokens` dont l'`_id` est celui du compte. Les autres collections ne sont pas touchées : les modules concernés écoutent l'événement `AccountDeleted(userId)` pour nettoyer leurs propres données.

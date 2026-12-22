# Administration des publications : contrat avec le module des publications

**Situation.** Le projet reçu (`auth-module-v5.zip`) ne contient aucun modèle de publication : ni entité, ni collection, ni dépôt, ni route.
Plutôt que d'inventer une classe `Post` qui pourrait être incompatible avec celle de Mariem (création d'idées) et de Rahma (fil d'idées),
l'administration **lit leur collection comme des documents génériques** et n'écrit que trois champs de modération.
Aucune donnée d'essai n'est ajoutée à la base de développement.

## Contrat utilisé (fichier `PublicationFields.java`, le seul à adapter)

| Usage | Champ | Remarque |
|---|---|---|
| Lu | `_id` | ObjectId ou texte : les deux formes sont gérées |
| Lu | `title`, `description`, `category`, `visibility` | texte |
| Lu | `author_id` | identifiant du compte de l'auteur (ObjectId ou texte) ; sert à afficher le nom |
| Lu | `created_at`, `updated_at` | dates MongoDB |
| **Écrit** | `hidden` (booléen), `hidden_at` (date), `hidden_by` (identifiant de l'administrateur) | seuls champs modifiés |

Collection : `posts` par défaut ; propriété `app.admin.publications-collection` pour la changer.
Propriétaire, contenu et dates de l'auteur ne sont jamais modifiés. Une publication sans champ `hidden` est visible.

## Ce qu'il faut confirmer avec Mariem et Rahma

| # | Question | Si la réponse est non |
|---|---|---|
| 1 | La collection s'appelle-t-elle `posts` et les champs ci-dessus existent-ils sous ces noms ? | Adapter `PublicationFields.java` (ou la propriété de collection) |
| 2 | Le fil d'idées peut-il **exclure les documents où `hidden` vaut `true`** ? | Sans cela, masquer n'a aucun effet pour les membres |
| 3 | Ont-elles déjà un champ d'état (publiée, brouillon...) qui doit servir à masquer ? | Remplacer `hidden` par leur champ dans `PublicationFields` et `AdminPublicationService.hide/restore` |
| 4 | Écoutent-elles l'événement `AccountDeleted(userId)` (fonction « Supprimer son compte ») ? | Les publications d'un compte supprimé gardent un `author_id` sans compte ; l'administration affiche « Unknown author » |

## Tests
`AdminPublicationsFlowTest` crée des publications **dans la base de test** (vidée avant chaque test) : il vérifie la lecture, la recherche,
les filtres, le masquage et le rétablissement, et que `author_id`, le titre et `updated_at` restent inchangés.
Il ne remplace pas un essai sur leur vraie collection.

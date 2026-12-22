# Messagerie : diagrammes (T46)

## Cas d'utilisation
```mermaid
flowchart LR
  M([Membre])
  subgraph Messagerie
    A((Consulter ses conversations))
    B((Rechercher un membre))
    C((Ouvrir une conversation))
    D((Envoyer un message))
    E((Lire les messages))
  end
  M --- A & B & C & D & E
  S((S'authentifier))
  A & B & C & D & E -. include .-> S
```

## Séquence : envoyer un message
```mermaid
sequenceDiagram
  actor A as Expéditeur
  participant C as Web / Mobile
  participant API as MessagingController
  participant S as MessagingService
  participant DB as MongoDB
  actor B as Destinataire
  A->>C: saisit le message
  C->>API: POST /api/conversations/{id}/messages (JWT)
  API->>S: envoyer
  S->>DB: vérifie le participant, enregistre, incrémente les non-lus
  S-->>API: message
  API-->>C: réponse
  C-->>A: affiche le message
  loop toutes les 4 s (chat ouvert chez B)
    B->>API: GET .../messages?since=...
    API-->>B: nouveaux messages
  end
```

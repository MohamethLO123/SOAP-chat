# SOAP Chat — Application de messagerie instantanée

Application de chat en temps réel basée sur un **Web Service SOAP** (Jakarta JAX-WS), avec une interface graphique Swing et un client console.

---

## Sommaire

1. [Présentation](#1-présentation)
2. [Architecture](#2-architecture)
3. [Structure du projet](#3-structure-du-projet)
4. [Prérequis](#4-prérequis)
5. [Compilation](#5-compilation)
6. [Lancement](#6-lancement)
7. [Utilisation de l'interface graphique](#7-utilisation-de-linterface-graphique)
8. [Description des fichiers sources](#8-description-des-fichiers-sources)
9. [Fonctionnement technique](#9-fonctionnement-technique)
10. [Dépannage](#10-dépannage)

---

## 1. Présentation

SOAP Chat permet à plusieurs utilisateurs de communiquer en temps réel via un service Web SOAP. Chaque client se connecte au serveur, choisit un pseudo, et peut envoyer et recevoir des messages instantanément sans avoir à rafraîchir manuellement.

**Deux modes clients sont disponibles :**
- **Client graphique** (`ChatClientGUI`) — interface moderne avec bulles de messages
- **Client console** (`ChatClient`) — interface texte dans le terminal

---

## 2. Architecture

```
┌─────────────────────────────────────────────┐
│               Clients (n instances)         │
│                                             │
│  ┌──────────────┐     ┌──────────────────┐  │
│  │ ChatClientGUI│     │   ChatClient     │  │
│  │  (Swing GUI) │     │   (Console)      │  │
│  └──────┬───────┘     └────────┬─────────┘  │
│         │  SOAP / HTTP         │            │
└─────────┼──────────────────────┼────────────┘
          │                      │
          ▼                      ▼
┌─────────────────────────────────────────────┐
│         Serveur SOAP (port 8080)            │
│                                             │
│  ┌──────────────────────────────────────┐   │
│  │           ChatService                │   │
│  │  + postMessage(pseudo, message)      │   │
│  │  + getMessages()                     │   │
│  │  + getMessagesFrom(fromIndex)        │   │
│  └──────────────────────────────────────┘   │
│                                             │
│  Stockage : ArrayList<String> en mémoire    │
└─────────────────────────────────────────────┘
```

Le client interroge le serveur toutes les **1 seconde** (`getMessagesFrom`) pour afficher les nouveaux messages en temps réel (polling).

---

## 3. Structure du projet

```
SOAP-Chat/
├── server/
│   ├── IChatService.java     # Interface du service SOAP
│   ├── ChatService.java      # Implémentation du service
│   ├── ChatPublisher.java    # Point d'entrée du serveur
│   └── Message.java          # Modèle de données
├── client/
│   ├── ChatClientGUI.java    # Client avec interface graphique
│   └── ChatClient.java       # Client console
├── lib/                      # Bibliothèques Jakarta JAX-WS
│   └── plugins/
├── bin/                      # Bytecode compilé (généré, ignoré par Git)
├── .gitignore
└── README.md
```

---

## 4. Prérequis

| Outil | Version minimale | Vérification |
|---|---|---|
| Java JDK | 11 ou supérieur | `java -version` |
| Système | Windows / Linux / macOS | — |

> Aucune installation Maven, Gradle ou serveur d'application n'est nécessaire. Toutes les bibliothèques sont incluses dans le dossier `lib/`.

---

## 5. Compilation

Ouvrez un terminal à la **racine du projet** (`SOAP-Chat/`) et exécutez :

**Windows (PowerShell) :**
```powershell
javac -cp "lib/*" -d bin server/*.java client/ChatClientGUI.java client/ChatClient.java
```

**Linux / macOS :**
```bash
javac -cp "lib/*" -d bin server/*.java client/ChatClientGUI.java client/ChatClient.java
```

> Les fichiers `.class` sont placés dans le dossier `bin/`. Si le dossier n'existe pas, créez-le d'abord : `mkdir bin`

---

## 6. Lancement

### Étape 1 — Démarrer le serveur

Le serveur doit **toujours être lancé en premier**, avant tout client.

**Windows :**
```powershell
java -cp "bin;lib/*" server.ChatPublisher
```

**Linux / macOS :**
```bash
java -cp "bin:lib/*" server.ChatPublisher
```

Vous devriez voir :
```
✅ Service SOAP démarré
WSDL : http://localhost:8080/chat?wsdl
```

> Pour vérifier que le serveur fonctionne, ouvrez cette URL dans un navigateur : [http://localhost:8080/chat?wsdl](http://localhost:8080/chat?wsdl)

---

### Étape 2 — Lancer les clients

Ouvrez **autant de terminaux que d'utilisateurs** souhaités et lancez dans chacun :

**Client graphique (recommandé) :**

Windows :
```powershell
java -cp "bin;lib/*" client.ChatClientGUI
```
Linux / macOS :
```bash
java -cp "bin:lib/*" client.ChatClientGUI
```

**Client console :**

Windows :
```powershell
java -cp "bin;lib/*" client.ChatClient
```
Linux / macOS :
```bash
java -cp "bin:lib/*" client.ChatClient
```

---

## 7. Utilisation de l'interface graphique

### Connexion

Au lancement, une fenêtre de connexion apparaît :

```
┌──────────────────────────────────┐
│            💬                    │
│          SOAP Chat               │
│  Entrez votre pseudo pour        │
│          rejoindre               │
│                                  │
│  ┌────────────────────────────┐  │
│  │  Votre pseudo...           │  │
│  └────────────────────────────┘  │
│                                  │
│   [Annuler]      [Rejoindre]     │
└──────────────────────────────────┘
```

1. Saisissez votre **pseudo** (obligatoire)
2. Cliquez sur **Rejoindre** ou appuyez sur **Entrée**

### Fenêtre de chat

```
┌──────────────────────────────────────────────┐
│ [Avatar] Alice          SOAP Chat            │
│ ● En ligne                                   │
├──────────────────────────────────────────────┤
│                                              │
│              ┌──────────────────┐            │
│              │ Bonjour !        │  [Alice]   │
│              │              14:02│           │
│              └──────────────────┘            │
│                                              │
│  [Bob]  ┌──────────────────────┐             │
│         │ Salut Alice !        │             │
│         │               14:03 │             │
│         └──────────────────────┘             │
│                                              │
├──────────────────────────────────────────────┤
│ ┌────────────────────────────┐  [Envoyer ➤] │
│ │ Écrire un message…         │               │
│ └────────────────────────────┘               │
└──────────────────────────────────────────────┘
```

| Action | Comment |
|---|---|
| Envoyer un message | Taper le message puis **Entrée** ou cliquer **Envoyer ➤** |
| Saut de ligne | **Shift + Entrée** |
| Voir les nouveaux messages | Automatique, toutes les secondes |
| Indicateur de connexion | Pastille verte = connecté, rouge = serveur inaccessible |
| Notification | Le titre de la fenêtre clignote `● SOAP Chat — nouveau message` quand un message arrive et que la fenêtre n'est pas au premier plan |

**Vos messages** apparaissent en **bleu à droite**, les messages des autres en **gris à gauche** avec leur avatar et leur pseudo.

---

### Utilisation du client console

```
Pseudo : Alice
> Bonjour tout le monde !

Bonjour tout le monde !
Bob : Salut Alice !
> 
```

- Saisissez votre pseudo au démarrage
- Tapez vos messages après `>`
- Les nouveaux messages des autres s'affichent automatiquement

---

## 8. Description des fichiers sources

### `server/IChatService.java` — Interface SOAP

Définit le contrat du Web Service avec trois opérations :

```java
@WebMethod String postMessage(String pseudo, String message);
// Envoie un message au serveur

@WebMethod List<String> getMessages();
// Récupère tous les messages depuis le début

@WebMethod List<String> getMessagesFrom(int fromIndex);
// Récupère uniquement les messages à partir d'un index donné (utilisé pour le polling)
```

---

### `server/ChatService.java` — Implémentation

- Stocke tous les messages dans un `ArrayList<String>` statique (partagé entre toutes les connexions)
- Format de stockage : `"pseudo : contenu"`
- `getMessagesFrom(fromIndex)` retourne un sous-ensemble de la liste, ce qui évite de retransmettre tout l'historique à chaque poll

---

### `server/ChatPublisher.java` — Démarrage du serveur

- Publie le service SOAP à l'adresse `http://localhost:8080/chat`
- Utilise `Endpoint.publish()` de Jakarta JAX-WS
- Le WSDL est automatiquement généré et accessible à `http://localhost:8080/chat?wsdl`

---

### `server/Message.java` — Modèle

Simple POJO avec deux champs : `pseudo` et `contenu`. Utilisé en interne par le serveur.

---

### `client/ChatClientGUI.java` — Client graphique

- Construit l'interface avec Swing (aucune dépendance externe)
- Se connecte au service via le proxy JAX-WS au démarrage
- Lance un **thread de polling** en arrière-plan toutes les **1 seconde**
- Parse les chaînes `"pseudo : contenu"` pour séparer l'expéditeur du message
- Distingue ses propres messages (déjà affichés à l'envoi) des messages des autres

---

### `client/ChatClient.java` — Client console

- Même proxy JAX-WS que le client graphique
- Thread principal : lecture des saisies clavier et envoi via `postMessage()`
- Thread daemon de polling : récupère et affiche les nouveaux messages toutes les secondes

---

## 9. Fonctionnement technique

### Flux d'envoi d'un message

```
Client                          Serveur
  │                                │
  │── postMessage("Alice","Salut") ──▶│
  │                                │  messages.add("Alice : Salut")
  │◀──────── "Message reçu" ────────│
  │                                │
```

### Flux de réception (polling)

```
Client (thread daemon)           Serveur
  │                                │
  │── getMessagesFrom(lastIndex) ──▶│
  │◀── ["Bob : Bonjour"] ───────────│
  │                                │
  │  Affiche le nouveau message     │
  │  lastIndex += 1                 │
  │                                │
  │  (attend 1 seconde)             │
  │── getMessagesFrom(lastIndex) ──▶│
  │◀── [] (rien de nouveau) ────────│
  │  ...                            │
```

### Bibliothèques utilisées (`lib/`)

| Bibliothèque | Rôle |
|---|---|
| `jaxws-rt.jar` | Runtime JAX-WS (cœur SOAP) |
| `jakarta.xml.ws-api.jar` | API Jakarta Web Services |
| `jaxb-impl.jar` / `jaxb-core.jar` | Sérialisation XML (JAXB) |
| `saaj-impl.jar` | Gestion des messages SOAP |
| `woodstox-core.jar` | Parseur XML rapide (StAX) |
| `plugins/org.eclipse.persistence.*` | Binding XML EclipseLink/MOXy |

---

## 10. Dépannage

| Problème | Cause probable | Solution |
|---|---|---|
| `Connection refused` au lancement du client | Le serveur n'est pas démarré | Lancer `server.ChatPublisher` en premier |
| `ClassNotFoundException` | Mauvais classpath | Vérifier que `bin/` et `lib/*` sont dans le `-cp` |
| `bin/` n'existe pas | Dossier non créé | Exécuter `mkdir bin` avant de compiler |
| Les messages n'arrivent pas en temps réel | Serveur redémarré | Relancer les clients pour reconnecter le proxy |
| Page blanche à `http://localhost:8080/chat?wsdl` | Serveur pas encore prêt | Patienter 2-3 secondes après le démarrage |
| Caractères spéciaux mal affichés | Encodage terminal | Sous Windows, exécuter `chcp 65001` avant de lancer |

---

> **Note :** les messages sont stockés uniquement en mémoire. Ils sont perdus à chaque redémarrage du serveur.

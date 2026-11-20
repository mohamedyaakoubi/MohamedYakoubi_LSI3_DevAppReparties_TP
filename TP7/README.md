# TP 7 : Système distribué asynchrone : JMS

## Activité : Implémentation JMS avec ActiveMQ

| | |
|---|---|
| **Étudiant** | Mohamed Yakoubi |
| **Classe** | LSI 3 |
| **Matière** | Développement d'applications réparties |
| **Établissement** | Faculté des Sciences de Sfax |
| **Année universitaire** | 2026 – 2027 |

---

## Objectif du TP

Avec les sockets, RMI et CORBA, le client attend la réponse du serveur : la communication est **synchrone**. Avec **JMS** (Java Message Service), le producteur envoie un **message** à un intermédiaire (le **broker**) et continue son travail. Le consommateur reçoit le message **plus tard**, quand il est prêt. La communication est **asynchrone**.

Dans ce TP, je crée trois petits programmes Java : un **broker ActiveMQ** (démarré depuis Java), un **producteur** et un **consommateur**.

### Quelques mots importants

| Mot | Explication simple |
|---|---|
| **JMS** | L'API Java pour envoyer et recevoir des messages (`javax.jms`). |
| **Broker (MOM)** | Le serveur de messages. Il reçoit les messages des producteurs et les livre aux consommateurs. Ici : **ActiveMQ**. |
| **Producteur (Producer)** | Le programme qui envoie les messages. |
| **Consommateur (Consumer)** | Le programme qui reçoit les messages. |
| **Topic** | Une destination de type « publication / abonnement » : **tous** les consommateurs connectés au topic reçoivent le message. |
| **Listener** | Un objet qui est appelé automatiquement (`onMessage`) quand un message arrive : c'est la réception asynchrone. |
| **Port 61616** | Le port sur lequel ActiveMQ écoute les clients JMS (protocole TCP). |

---

## Outils utilisés

| Outil | Version |
|---|---|
| Système | Windows 10 |
| Java (JDK) | OpenJDK 25 (Temurin) |
| Maven | 3.10.2 |
| ActiveMQ (client + broker) | 5.19.1 (la version demandée dans le TP) |

---

## Structure du projet

```text
TP7
├── screenshots/
└── TP7_JMS/
    ├── pom.xml
    └── src/main/java/jms/
        ├── EmbededActiveMQ.java   (le broker ActiveMQ embarqué)
        ├── JMSProducer.java       (le producteur)
        └── JMSConsumer.java       (le consommateur)
```

> Le TP appelle la classe du broker `EmbededActiveMQ` à l'étape 2, puis `BrokerStarter` à l'étape 5. C'est la même classe : je garde le nom `EmbededActiveMQ`.

---

## Étape 1 : Préparation de l'espace de travail

Mon dépôt s'appelle **`MohamedYakoubi_LSI3_DevAppReparties_TP`**. Le projet de ce TP est dans le dossier `TP7`.

---

## Étape 2 : Configuration du projet JMS

### Le projet Maven `TP7_JMS`

ActiveMQ n'est pas une librairie standard de Java. J'utilise **Maven** : il télécharge automatiquement les JAR à partir du fichier `pom.xml`. Le projet a le `groupId` `jms` et l'`artifactId` `JMS`. J'ajoute les trois dépendances du TP :

```xml
<dependency>  <!-- client JMS : ActiveMQConnectionFactory, javax.jms -->
    <groupId>org.apache.activemq</groupId>
    <artifactId>activemq-client</artifactId>
    <version>5.19.1</version>
</dependency>
<dependency>  <!-- broker : classe BrokerService (broker embarqué) -->
    <groupId>org.apache.activemq</groupId>
    <artifactId>activemq-broker</artifactId>
    <version>5.19.1</version>
</dependency>
<dependency>  <!-- journalisation SLF4J -->
    <groupId>org.slf4j</groupId>
    <artifactId>slf4j-simple</artifactId>
    <version>2.0.9</version>
</dependency>
```

Je compile le projet avec `mvn -B compile` :

![Compilation du projet avec Maven](screenshots/maven%20build.png)

**Description :** Maven lit le `pom.xml` du projet `jms:JMS`, résout les dépendances puis compile les classes. Le message **`BUILD SUCCESS`** veut dire que le projet et ses dépendances sont corrects. (Les classes étaient déjà compilées et les JAR déjà téléchargés : Maven affiche donc `Nothing to compile`.)

### Le broker embarqué : `EmbededActiveMQ`

Le broker démarre **directement depuis une application Java**, sans installer ActiveMQ :

```java
BrokerService broker = new BrokerService();             // a) l'objet broker
broker.setPersistent(false);                            // pas de stockage sur disque
broker.addConnector("tcp://0.0.0.0:61616");             // b) connecteur TCP, port 61616
broker.start();                                         // c) démarrer le broker
broker.waitUntilStopped();                              // garder le programme en vie
```

| Ligne | Explication |
|---|---|
| `new BrokerService()` | L'objet qui représente le broker ActiveMQ. |
| `addConnector("tcp://0.0.0.0:61616")` | Le broker écoute en TCP sur le port `61616`. L'adresse `0.0.0.0` veut dire **toutes les interfaces réseau** : les clients peuvent donc se connecter avec `localhost` ou avec l'adresse IP de mon PC. |
| `start()` | Démarre le broker. |
| `setPersistent(false)` | Le stockage des messages sur disque utilise KahaDB, qui n'est pas dans le `pom.xml` du TP. Sans cette ligne, le broker s'arrête avec `ClassNotFoundException: ...KahaDBPersistenceAdapter`. Comme mes messages sont non persistants, je n'en ai pas besoin. |
| `waitUntilStopped()` | Sans stockage sur disque, plus aucun thread ne garde le programme en vie : le programme se terminait juste après `start()`. Cette ligne le garde actif. |

![Démarrage du broker](screenshots/broker%20started.png)

**Interprétation du résultat :**

- `Using Persistence Adapter: MemoryPersistenceAdapter` : les messages restent en mémoire.
- `Apache ActiveMQ 5.19.1 ... started` : le broker a démarré.
- `Listening for connections at: tcp://...:61616` et `Connector tcp://...:61616 started` : le connecteur TCP est actif sur le port `61616`.
- La ligne `WARN ... Temporary Store limit is 51200 mb ... only has 29470 mb of usable space` n'est pas une erreur : la limite par défaut du stockage temporaire (50 Go) est plus grande que l'espace libre de mon disque, donc ActiveMQ la réduit tout seul.
- Le programme ne se termine pas : le broker reste en attente des clients.

---

## Étape 3 : Préparation du producteur JMS

Dans `JMSProducer`, je suis les instructions du TP dans l'ordre :

```java
ConnectionFactory connectionFactory = new ActiveMQConnectionFactory("tcp://" + host + ":61616");
Connection connection = connectionFactory.createConnection();
connection.start();
Session session = connection.createSession(true, Session.AUTO_ACKNOWLEDGE);
Destination destination = session.createTopic("DTopic");
MessageProducer producer = session.createProducer(destination);
producer.setDeliveryMode(DeliveryMode.NON_PERSISTENT);
TextMessage message = session.createTextMessage("Hello World! From: " + expediteur);
producer.send(message);
session.commit();
session.close();
connection.close();
```

| Étape du TP | Code | Explication |
|---|---|---|
| ConnectionFactory | `new ActiveMQConnectionFactory("tcp://" + host + ":61616")` | L'URL du broker : protocole TCP, adresse IP de la machine du broker, port `61616`. Par défaut `host` vaut `localhost` ; on peut donner une autre adresse IP en argument. |
| Connection | `createConnection()` puis `start()` | Connexion au broker, puis démarrage. |
| Session | `createSession(true, Session.AUTO_ACKNOWLEDGE)` | Session **transactionnelle** (`true`) avec accusé de réception automatique. |
| Destination | `createTopic("DTopic")` | Un **Topic** nommé `DTopic`. |
| MessageProducer | `createProducer(destination)` et `setDeliveryMode(NON_PERSISTENT)` | Le producteur envoie vers le topic ; le message n'est pas sauvegardé sur disque. |
| Message | `createTextMessage("Hello World! From: ...")` | Un `TextMessage` avec le nom de l'expéditeur (par défaut `Mohamed`, ou le 2ᵉ argument du programme). |
| Fermeture | `session.close()` puis `connection.close()` | On ferme la session, puis la connexion. |

**Pourquoi `session.commit()` ?** Comme la session est transactionnelle, l'envoi n'est effectif qu'après `commit()`. Sans cette ligne, le message ne partirait jamais vers le broker.

---

## Étape 4 : Préparation du consommateur JMS

Dans `JMSConsumer`, la connexion utilise `tcp://localhost:61616` et le **même topic** (`DTopic`) que le producteur :

```java
Session session = connection.createSession(false, Session.AUTO_ACKNOWLEDGE);
Destination destination = session.createTopic("DTopic");
MessageConsumer consumer = session.createConsumer(destination);
connection.start();

consumer.setMessageListener(new MessageListener() {
    public void onMessage(Message message) {
        TextMessage textMessage = (TextMessage) message;
        System.out.println("Received: " + textMessage.getText());
    }
});
```

| Étape du TP | Code | Explication |
|---|---|---|
| Connexion et session | `createConnection()`, `createSession(false, AUTO_ACKNOWLEDGE)` | Le consommateur ne fait que recevoir : pas besoin de transaction. |
| Destination | `createTopic("DTopic")` | Le même topic que le producteur. |
| MessageConsumer | `createConsumer(destination)` | Le consommateur est abonné au topic. |
| Démarrer la connexion | `connection.start()` | Indispensable : sans `start()`, aucun message n'est livré. |
| JMS Listener | `setMessageListener(...)` et `onMessage(...)` | **Réception asynchrone** : le programme ne reste pas bloqué sur une lecture. JMS appelle `onMessage` dès qu'un message arrive. |

---

## Étape 5 : Exécution de l'application

Je lance les programmes dans cet ordre : **le broker, puis les consommateurs, puis le producteur**. Le broker doit être lancé en premier, sinon les autres programmes ne peuvent pas se connecter.

1. `EmbededActiveMQ` : le broker (voir la capture de l'étape 2).
2. Deux fois `JMSConsumer` : deux consommateurs.
3. `JMSProducer` : le producteur.

### Un message avec `localhost`

![Le producteur envoie un message](screenshots/producer%20localhost.png)

**Description :** Le producteur affiche `Message envoye : Hello World! From: Mohamed`, puis le programme **se termine tout de suite** : le producteur n'attend pas les consommateurs.

### Un message avec l'adresse IP de mon PC

Pour simuler un producteur qui se trouve sur une autre machine, je donne au producteur l'adresse IP de ma carte Wi-Fi (`192.168.100.9`) à la place de `localhost`, avec un nom d'expéditeur :

```text
java ... jms.JMSProducer 192.168.100.9 Sara
```

![Le producteur envoie un message via l'adresse IP](screenshots/producer%20lan%20ip.png)

**Description :** Le message `Hello World! From: Sara` est bien envoyé. Le broker écoute sur `0.0.0.0`, donc il accepte aussi les connexions qui arrivent par l'adresse IP du réseau local. Pour un vrai test sur deux PC, il suffit de mettre l'adresse IP du PC du broker.

### Un consommateur qui démarre en retard

Je lance un troisième consommateur **après** l'envoi des deux premiers messages :

![Le consommateur 3 démarre en retard](screenshots/consumer%203%20late%20start.png)

**Description :** Le consommateur 3 est prêt, mais il n'a reçu aucun message : il ne voit pas les deux messages envoyés avant son démarrage.

J'envoie ensuite un troisième message depuis le producteur (`Ali`) :

![Le producteur envoie un troisième message](screenshots/producer%20third%20message.png)

### Résultat côté consommateurs

![Consommateur 1](screenshots/consumer%201.png)

![Consommateur 2](screenshots/consumer%202.png)

![Consommateur 3 après le troisième message](screenshots/consumer%203%20after%20third%20message.png)

**Interprétation du résultat :**

- Les consommateurs 1 et 2 affichent **les trois messages** (`Mohamed`, `Sara`, `Ali`). Avec un **Topic**, le broker envoie chaque message à **tous** les consommateurs abonnés (publication / abonnement). Avec une file d'attente (`Queue`), un seul consommateur recevrait chaque message.
- Le consommateur 3 n'affiche que **`Ali`** : il a démarré après les deux premiers messages. Un abonné « normal » à un topic ne reçoit que les messages envoyés **pendant qu'il est connecté**. Ici, les messages sont aussi non persistants, donc le broker ne les garde pas.
- Les consommateurs affichent les messages **sans aucune action de ma part** : c'est le listener (`onMessage`) qui est appelé à chaque message. C'est la différence principale avec les TPs précédents : le producteur et les consommateurs ne se connaissent pas et n'ont pas besoin d'être actifs en même temps. Ils passent par le broker.

---

## Comment lancer le projet

1. Ouvrir le dossier `TP7/TP7_JMS` comme projet Maven (IntelliJ IDEA ou Eclipse) : Maven télécharge les dépendances.
2. Lancer `jms.EmbededActiveMQ` (le broker) et le laisser tourner.
3. Lancer une ou plusieurs fois `jms.JMSConsumer`.
4. Lancer `jms.JMSProducer` (arguments facultatifs : l'adresse IP du broker, puis le nom de l'expéditeur).

> Le broker utilise le port `61616` : il faut arrêter un broker avant d'en lancer un autre.

---

## Conclusion

Dans ce TP, j'ai appris à :

- ajouter ActiveMQ à un projet avec Maven (`pom.xml`) ;
- démarrer un broker ActiveMQ depuis Java avec `BrokerService` et un connecteur TCP sur le port `61616` ;
- écrire un producteur JMS (`ConnectionFactory`, `Connection`, `Session`, `Topic`, `MessageProducer`, `TextMessage`) et utiliser `commit()` avec une session transactionnelle ;
- écrire un consommateur JMS avec un listener pour recevoir les messages de façon asynchrone ;
- comprendre qu'un Topic envoie chaque message à tous les abonnés connectés, et que le producteur et les consommateurs sont indépendants grâce au broker.

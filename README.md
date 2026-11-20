# Développement d'applications réparties (DAR)

Ce dépôt contient tous mes TPs de la matière **Développement d'applications réparties**.

| | |
|---|---|
| **Étudiant** | Mohamed Yakoubi |
| **Section** | LSI 3 2 TP2|
| **Établissement** | Faculté des Sciences de Sfax |
| **Année universitaire** | 2026 – 2027 |

---

## Liste des TPs

Chaque TP a son propre dossier, avec son propre README (explications et captures d'écran).

| TP | Sujet | Dossier | README |
|---|---|---|---|
| TP 1 | Les sockets en mode connecté TCP : première connexion Client/Serveur | [`TP1-DAR2026`](TP1-DAR2026/) | [Voir le README du TP 1](TP1-DAR2026/README.md) |
| TP 2 | Les sockets en mode connecté TCP : E/R de CC & objets | [`TP2-DAR2026`](TP2-DAR2026/) | [Voir le README du TP 2](TP2-DAR2026/README.md) |
| TP 3 | Serveur multi-threads - sockets en mode connecté TCP | [`TP3-DAR2026`](TP3-DAR2026/) | [Voir le README du TP 3](TP3-DAR2026/README.md) |
| TP 4 | Sockets en mode non-connecté UDP : service de chat | [`TP4-DAR2026`](TP4-DAR2026/) | [Voir le README du TP 4](TP4-DAR2026/README.md) |
| TP 5 | Invocation des méthodes sur des objets distants avec Java RMI | [`TP5`](TP5/) | [Voir le README du TP 5](TP5/README.md) |
| TP 6 | Communications client-serveur avec CORBA | [`TP6`](TP6/) | [Voir le README du TP 6](TP6/README.md) |
| TP 7 | Système distribué asynchrone : JMS avec ActiveMQ | [`TP7`](TP7/) | [Voir le README du TP 7](TP7/README.md) |

<details>
<summary><b>Structure du dépôt</b></summary>

```text
MohamedYakoubi_LSI3_DevAppReparties_TP
├── README.md                      (cet index)
├── TP1-DAR2026/                   (TP 1 : sockets TCP, calculatrice)
├── TP2-DAR2026/                   (TP 2 : échange de chaînes et d'objets)
├── TP3-DAR2026/                   (TP 3 : serveur multi-thread)
├── TP4-DAR2026/                   (TP 4 : chat UDP)
├── TP5/                           (TP 5 : RMI et JNDI)
│   ├── RMIConversion_Server/  RMIConversion_Client/
│   └── RMIBanque_Server/      RMIBanque_Client/
├── TP6/                           (TP 6 : CORBA)
│   ├── TP6_CorbaBanque_Server/
│   └── TP6_CorbaBanque_Client/
└── TP7/                           (TP 7 : JMS avec ActiveMQ)
    └── TP7_JMS/
```

Chaque dossier de TP contient son `README.md`, ses captures d'écran (`screenshots/`) et son code (`src/`).

</details>

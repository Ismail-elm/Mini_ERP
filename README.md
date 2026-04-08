# 📦 ERP Simulateur — Gestion de stock & commandes

Application Java en ligne de commande simulant la gestion d'un inventaire de composants électroniques et le traitement des commandes, avec base de données embarquée.

---

## ✨ Fonctionnalités

- 🗂️ **Gestion des produits** — création, modification, consultation du catalogue
- 📋 **Gestion des commandes** — saisie multi-lignes, vérification de disponibilité en temps réel, confirmation automatique
- 🔄 **Mise à jour du stock** — décrémentation atomique à chaque commande confirmée
- 📊 **Rapports** — état des stocks, chiffre d'affaires, alertes produits critiques
- 📥 **Import CSV** — chargement du catalogue produits depuis un fichier externe

---

## 🛠️ Stack technique

| Composant        | Technologie                        |
|------------------|------------------------------------|
| Langage          | Java 17                            |
| Base de données  | H2 (embarquée, fichier local)      |
| Accès données    | JDBC pur — pattern DAO/Repository  |
| Interface        | CLI interactive (Scanner)          |

---

## 🗃️ Architecture

```
src/main/java/erp/
├── cli/
│   └── Main.java               ← point d'entrée, menus interactifs
├── model/
│   ├── Product.java
│   ├── Order.java
│   └── OrderItem.java
├── repository/
│   ├── DatabaseManager.java    ← connexion H2, initialisation du schéma
│   ├── ProductRepository.java
│   └── OrderRepository.java
└── service/
    ├── ProductService.java
    ├── OrderService.java
    └── ReportService.java
```

---

## 🚀 Lancer le projet

### Prérequis

- Java 17+ — [adoptium.net](https://adoptium.net)
- H2 jar — [h2database.com](https://h2database.com/html/download.html) → placer dans `lib/`

### Démarrage

```bat
run.bat
```

> Le script détecte automatiquement le jar H2, compile les sources et lance l'application.

---

## 📂 Format du fichier CSV

Le catalogue est chargé au démarrage depuis `data/products.csv` :

```
reference;name;price;stock
RES-10K-0805;Résistance 10kΩ 0805 (x100);1.20;500
MCU-ESP32;Module WiFi ESP32 WROOM-32;4.90;80
```

---

## 💡 Concepts illustrés

| Concept | Implémentation |
|---|---|
| Pattern Repository | Séparation accès données / logique métier |
| Transactions ACID | `setAutoCommit(false)` + rollback automatique |
| Intégrité référentielle | Clés étrangères H2 (`order_items → orders, products`) |
| Vérification de disponibilité | Contrôle du stock avant confirmation de commande |
| Import de données externes | Lecture et parsing de fichier CSV |
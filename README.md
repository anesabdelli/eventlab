# EventLab - Plateforme de réservation d'événements

Projet Java / JavaFX / JDBC – durée : 1 semaine

# Objectif du projet

EventLab est une application Java permettant à des utilisateurs de :

- Consulter des événements disponibles

- Filtrer et rechercher des événements

- Réserver des tickets

- Gérer leurs réservations

- Réaliser un paiement (simulé)

### Ce projet a pour but d’appliquer les notions vues en cours, notamment :

- Programmation Java orientée objet
- JavaFX pour l’interface graphique
- JDBC pour l'accès base de données
- Gestion d’erreurs, validations et logique métier

🧱 Architecture du projet
- src/
- ├── controller/ → Contrôleurs JavaFX (logique UI)
- ├── service/      → Couche métier (validations, règles)
- ├── dao/          → Accès base de données (CRUD)
- ├── model/        → Modèles métier (User, Event, Booking…)
- └── util/         → Helpers & outils
- resources/
- ├── fxml/         → Interfaces JavaFX
- ├── css/          → Styles
- └── db/           → Scripts SQL

# Fonctionnalités majeures
### Authentification

- Création de compte (Client / Organisateur)
- Connexion / Déconnexion
- Gestion de session

### Côté Client

- Navigation et recherche d’événements
- Consultation des détails
- Réservation de tickets 

## Paiement simulé avec validation de carte

### Visualisation des réservations

- Côté Organisateur
- Création d’événements
- Ajout de catégories de tickets
- Gestion (édition, suppression)

## Vue globale des événements créés

### Base de données (JDBC)

### Tables utilisées :

- User
- Event
- Category_Seat
- Booking
- Payment

## Étapes d’installation

### Cloner le projet

```
git clone https://gitlab.com/esiee-it6292646/eventlab.git
```
## Configurer la base de données

**Importer le script SQL dans resources/db/.**

**Modifier DBConnection.java :**
```
private static final String URL = "jdbc:mysql://localhost:3306/eventlab";
private static final String USER = "root";
private static final String PASSWORD = "xxxx";
```

# Lancer l’application
→ Exécuter la classe 
```mvn javafx:run```

# Améliorations possibles
- La carte sur les events
- Dashboard statistiques organisateur
# Équipe & Crédits

## Projet réalisé par :
- Anes 
- Emmanuel 
- Mehrdad 
- Lilian 
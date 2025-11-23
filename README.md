# Projet : Application E-commerce avec une Architecture Microservices

**Auteur :** Imad Ech-chaab   
**Classe :** 5IIR G2 


Ce projet est une plateforme e-commerce reposant sur une architecture microservices moderne, utilisant Spring Cloud (Config, Eureka, Gateway), des services métiers indépendants, une communication inter-services via OpenFeign, et une interface utilisateur avec Angular.

## Table des Matières
1. [Architecture Globale](#1-architecture-globale)
2. [Stack Technologique](#2-stack-technologique)
3. [Guide de Lancement](#3-guide-de-lancement)
4. [Test des Endpoints et Fonctionnalités](#4-test-des-endpoints-et-fonctionnalités)
5. [Interface Frontend (Angular)](#5-interface-frontend-angular)


---

## 1. Architecture Globale

L'application est décomposée en services indépendants qui collaborent :
*   **`config-server`**: Centralise la configuration de tous les services via un [référentiel Git dédié](https://github.com/imadechchaab/config-ecom-app).
*   **`discovery-service`**: Annuaire de services (Eureka) qui permet aux services de se trouver dynamiquement.
*   **`gateway-service`**: Point d'entrée unique (API Gateway) qui route les requêtes externes vers les services internes.
*   **`customer-service`**, **`inventory-service`**, **`billing-service`**: Les services métiers qui gèrent respectivement les clients, les produits et la facturation.

![Architecture globale](screenshots/archi%20globale.png)
![Architecture 2](screenshots/archi%202.png)

---

## 2. Stack Technologique

*   **Langage** : Java 21
*   **Frameworks** : Spring Boot, Spring Cloud (Config, Eureka, Gateway), Spring Data JPA/REST
*   **Communication** : OpenFeign pour les appels inter-services
*   **Gestion de dépendances** : Maven
*   **Base de données** : H2 (en mémoire)
*   **Frontend** : Angular, TypeScript

---

## 3. Guide de Lancement

Pour lancer l'application, il est **crucial** de démarrer les services dans l'ordre suivant :
1.   `discovery-service` (port 8761)
2.   `config-server` (port 9999)
3.   `inventory-service` (port 8082)
4.   `customer-service` (port 8081)
5.   `gateway-service` (port 8888)
6.   `billing-service` (port 8083)

Chaque service récupère automatiquement sa configuration depuis la Config Server et s’enregistre auprès d’Eureka.

![Services](screenshots/services.png)

---

## 4. Test des Endpoints et Fonctionnalités

Avant de tester les endpoints exposés par chaque microservice, il est essentiel de vérifier que l’ensemble de l’architecture est opérationnel. Pour cela, on utilise le tableau de bord Eureka (port 8761), qui doit montrer que tous les services critiques (BILLING-SERVICE, CONFIG-SERVICE, CUSTOMER-SERVICE, GATEWAY-SERVICE, INVENTORY-SERVICE) sont correctement enregistrés et en état UP.
Une fois cette vérification effectuée, nous pouvons commencer à tester les différents endpoints de chaque service.

![Eureka](screenshots/eureka.png)

### a. Exposition des Données par les Services Individuels

Chaque microservice expose correctement ses propres endpoints REST, validant leur fonctionnement unitaire.

**Accès direct aux clients :** `http://localhost:8081/api/customers`

![Accès direct au Customer Service](screenshots/1.png)

**Accès direct aux produits :** `http://localhost:8082/api/products`

![Accès direct à l'Inventory Service](screenshots/2.png)

### b. Accès Unifié via la Passerelle (API Gateway)

Toutes les requêtes externes doivent passer par l'API Gateway (port `8888`), qui route le trafic vers les services internes appropriés.

**Liste des clients via la passerelle :** `http://localhost:8888/customer-service/api/customers`

![Accès aux clients via la passerelle](screenshots/3.png)

**Liste des produits via la passerelle :** `http://localhost:8888/inventory-service/api/products`

![Accès aux produits via la passerelle](screenshots/4.png)

### c. Persistance des Données (Base de Données H2)

Les données sont bien persistées dans la base de données en mémoire de chaque service. La console H2 du `billing-service` montre les `PRODUCT_ITEM` (lignes de facture) enregistrés.

![Console H2 du Billing Service](screenshots/5.png)

### d. Fonctionnalité Avancée : Projections Spring Data REST

Spring Data REST permet de créer des "vues" personnalisées des entités. Ici, une projection `email` permet de ne récupérer que l'email d'un client, optimisant ainsi la réponse.

**Projection sur un client :** `http://localhost:8081/api/customers/1?projection=email`

![Exemple de projection](screenshots/email.png)

### e. Partie Essentielle : La Facture Complète (Communication Inter-services)

La Partie Essentielle du projet est la capacité du `billing-service` à agréger les informations des autres services pour construire une facture complète.

D'abord, le service expose la liste des factures avec les IDs des entités liées.
**Liste des factures :** `http://localhost:8888/billing-service/api/bills`

![Liste des factures simples](screenshots/7.png)

Ensuite, en appelant un endpoint spécifique, une orchestration complexe se produit :
**Requête :** `http://localhost:8888/billing-service/bills/1`

Pour répondre à cette seule requête, le `billing-service` :
1.  Récupère les informations de la facture depuis sa propre base de données.
2.  Utilise **OpenFeign** pour appeler le `customer-service` et obtenir les détails complets du client (`Imad`).
3.  Appelle le `inventory-service` pour chaque article de la facture afin d'obtenir les détails de chaque produit (`Computer`, `Printer`, `SmartPhone`).

Le résultat est un objet JSON unique et cohérent qui démontre la parfaite collaboration entre les microservices.

![Facture Complète avec Client et Produits](screenshots/bills.png)

---

## 5. Interface Frontend (Angular)

Le frontend est une application monopage qui offre une interface utilisateur pour interagir avec les données du backend.

### a. Liste des Produits
L'application affiche la liste de tous les produits
![Liste des clients](screenshots/products.png)

### b. Liste des Clients
L'application affiche la liste de tous les clients récupérés depuis le customer-service.
![Liste des clients](screenshots/customers.png)

### c. Commandes par Client
En cliquant sur "Orders", l'utilisateur peut voir toutes les commandes passées par un client spécifique.
![Liste des orders d'un client spécifique](screenshots/oders.png)

### d. Détails d'une Commande
La vue détaillée d'une commande affiche les informations du client et la liste des produits commandés, avec les quantités et les prix, en agrégeant les données de plusieurs microservices.
![Liste des order Details](screenshots/order%20details.png)

---
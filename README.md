# TP20 - Application Number Book

## Description

L'application **Number Book** est une application mobile Android qui permet de :
- Lire les contacts stockés sur un téléphone
- Synchroniser ces contacts avec un serveur distant
- Rechercher des contacts par nom ou numéro de téléphone

## Technologies utilisées

### Mobile (Android)
- Java
- RecyclerView
- Retrofit 2
- Gson
- Material Design
- ViewModel & LiveData
- ContentResolver

### Backend (Serveur)
- PHP 7+
- MySQL
- PDO
- API REST

## Prérequis

### Pour le développement Android
- Android Studio Hedgehog | 2023.1.1 ou supérieur
- JDK 11 ou supérieur
- SDK Android API 34
- Appareil Android (API 21+) ou émulateur

### Pour le serveur
- XAMPP / WAMP / MAMP
- PHP 7.4+
- MySQL 5.7+
- Serveur web (Apache)

## Installation

### 1. Installation du Backend

1. **Démarrer le serveur local**
   ```bash
   # Démarrer XAMPP (ou équivalent)
   # Activer Apache et MySQL
   ```
 ## 2.Créer la base de données
```
CREATE DATABASE IF NOT EXISTS numberbook
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE numberbook;

CREATE TABLE contact (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    phone VARCHAR(50) NOT NULL,
    source VARCHAR(50) DEFAULT 'mobile',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);
```
# Structure du projet
```
NumberBook/
├── app/
│   ├── src/main/
│   │   ├── java/com/example/numberbook/
│   │   │   ├── MainActivity.java
│   │   │   ├── adapters/
│   │   │   │   └── ContactAdapter.java
│   │   │   ├── models/
│   │   │   │   ├── Contact.java
│   │   │   │   └── ApiResponse.java
│   │   │   ├── network/
│   │   │   │   ├── ApiClient.java
│   │   │   │   ├── ApiInterface.java
│   │   │   │   └── ApiUtils.java
│   │   │   ├── utils/
│   │   │   │   ├── ContactUtils.java
│   │   │   │   ├── PermissionUtils.java
│   │   │   │   └── NetworkUtils.java
│   │   │   └── viewmodel/
│   │   │       └── ContactViewModel.java
│   │   ├── res/
│   │   │   ├── layout/
│   │   │   │   ├── activity_main.xml
│   │   │   │   └── item_contact.xml
│   │   │   └── values/
│   │   └── AndroidManifest.xml
│   └── build.gradle
└── numberbook-api/
    ├── api/
    │   ├── insertContact.php
    │   ├── insertBatchContacts.php
    │   ├── getAllContacts.php
    │   └── searchContact.php
    ├── config/
    │   └── Database.php
    ├── model/
    │   └── Contact.php
    └── service/
        └── ContactService.php
```
# Fonctionnalités

## 1. Lecture des contacts

- ✅ Demande automatique de permission `READ_CONTACTS`
- ✅ Lecture des noms et numéros de téléphone
- ✅ Nettoyage et normalisation des numéros
- ✅ Suppression automatique des doublons

## 2. Affichage

- ✅ Interface Material Design
- ✅ Liste avec RecyclerView
- ✅ Swipe to refresh
- ✅ Indicateur de chargement

## 3. Synchronisation

- ✅ Envoi des contacts vers le serveur
- ✅ API REST avec Retrofit
- ✅ Insertion par lots (batch)
- ✅ Gestion des erreurs réseau

## 4. Recherche

- ✅ Recherche par nom ou numéro
- ✅ Requête asynchrone
- ✅ Résultats en temps réel

---

# Utilisation

## Guide pas à pas

### 1. Lancer l'application
L'icône **"Number Book"** apparaît dans le lanceur d'applications.

### 2. Charger les contacts
1. Cliquer sur **"Charger les contacts"**
2. Accepter la permission d'accès aux contacts
3. Les contacts s'affichent dans la liste

### 3. Synchroniser vers le serveur
1. Cliquer sur **"Synchroniser"**
2. Confirmer la synchronisation
3. Attendre la confirmation de succès

### 4. Rechercher
1. Saisir un nom ou un numéro
2. Cliquer sur **"Rechercher"** ou la touche **Entrée**
3. Les résultats s'affichent

---

# Fonctionnalités avancées

| Action | Résultat |
|--------|----------|
| **Appui long** sur un contact | Copier le numéro |
| **Appui court** sur un contact | Voir les détails |
| **Swipe down** (tirer vers le bas) | Recharger depuis le serveur |



### 🎬 Vidéo de Démonstration




## 👤 Auteur

* **École Normale Supérieure de Marrakech**
  
* **Réalisé par :** SALMA LAKHAL
  
* **Filière  :** CLE_INFO_S5
  
* **Année universitaire :**   2025/2026
  
* **Encadré par :** Pr. Mohamed LACHGAR

* **Cours :** Programmation Mobile : Android avec Java


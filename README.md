# EMSI - Gestion des Étudiants

Travaux pratiques de programmation Java  
EMSI - Semestre 1

## Technologies utilisées

- Java 21
- IntelliJ IDEA
- Java Collections Framework
- Programmation fonctionnelle
- Java Stream API
- Programmation générique (Generics)
- Optional
- Predicate
- Wildcards (`extends` et `super`)
- Java NIO (`Path`, `Files`)
- Gestion des fichiers CSV
- Gestion des exceptions (`try-catch`)
- Encodage UTF-8
- Sauvegarde et restauration des données

## Travaux pratiques

### TP1 - Gestion des étudiants
- Classes et objets
- Encapsulation
- Héritage
- Interfaces
- Collections

### TP2 - Programmation fonctionnelle et Records
- Interfaces fonctionnelles
- Expressions Lambda
- Predicate
- Function
- Consumer
- Supplier
- Records

### TP3 - API Stream
- `filter()`
- `map()`
- `forEach()`
- `sorted()`
- `limit()`
- `count()`
- `anyMatch()`
- `allMatch()`
- `max()`
- `average()`
- `partitioningBy()`
- `groupingBy()`
- `reduce()`
- `flatMap()`

### TP5 - La généricité en Java
- Interfaces génériques
- Classes génériques
- Stockage générique avec `Stockage<T>`
- Implémentation avec `ArrayList<T>`
- Copie indépendante des listes
- Méthodes génériques
- Recherche générique avec `Optional<T>`
- Utilisation de `Predicate<T>`
- Wildcards `? extends T` et `? super T`
- Copie d'éléments entre listes de types différents

### TP6 - Gestion des fichiers et persistance des données
- Manipulation des chemins avec `Path` et `resolve()`
- Création des dossiers avec `Files.createDirectories()`
- Lecture et écriture des fichiers CSV
- Utilisation de `BufferedReader` et `BufferedWriter`
- Encodage UTF-8
- Gestion des ressources avec `try-with-resources`
- Validation des données avant l'exportation
- Détection des identifiants en double
- Gestion des lignes invalides lors de l'importation
- Gestion des exceptions avec `IOException`
- Sauvegarde automatique du fichier CSV
- Vérification de l'intégrité du fichier de sauvegarde
- Importation des données dans `StockageMemoire`
- Conservation des données valides en cas d'erreurs d'importation

## Structure des données

- `data/etudiants.csv` : fichier principal contenant les données des étudiants.
- `backup/etudiants_backup.csv` : copie de sauvegarde du fichier CSV.

## Exécution du projet

1. Ouvrir le projet dans IntelliJ IDEA.
2. Configurer le JDK 21.
3. Ouvrir le package `ma.emsi.gestion`.
4. Exécuter les classes principales suivantes :

- `Main.java`
- `TP2Main.java`
- `TP3Main.java`
- `TP5Main.java`
- `TP6Main.java`

## Auteur

Ayoub Faradi

## Établissement

EMSI - École Marocaine des Sciences de l'Ingénieur

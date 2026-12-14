# Gestion des ventes

API REST Spring Boot pour gérer les clients, les catégories, les produits, les ventes et leurs lignes. Le projet utilise Maven, Java 17 et MySQL.

## Démarrer

Dans MySQL Workbench ou phpMyAdmin, créer la base vide comme au TP5.

```sql
CREATE DATABASE gestion_vente;
```

Dans `src/main/resources/application.properties`, remplacer `votre_mot_de_passe` par le mot de passe de votre utilisateur MySQL. Lancer `GestionVenteApplication` dans IntelliJ ou exécuter `./mvnw spring-boot:run`. Avec `ddl-auto=update`, Hibernate crée les cinq tables à partir des entités JPA au premier démarrage. Le SQL généré apparaît dans la console IntelliJ. L’API écoute sur `http://localhost:8080`.

## API

Les cinq ressources utilisent les mêmes méthodes. `GET` sur la collection liste les éléments, `POST` ajoute, et `GET`, `PUT` et `DELETE` sur `/{id}` consultent, modifient et suppriment.

| Ressource | Filtre facultatif sur la liste | Données pour POST et PUT |
|---|---|---|
| `/api/clients` | `nom` (contient) | JSON `{"nom":"Sarra","email":"sarra@example.test"}` |
| `/api/categories` | `nom` (contient) | JSON `{"nom":"Informatique"}` |
| `/api/produits` | `categorieId` | Paramètre `categorieId` et JSON `{"nom":"Clavier","prix":120.00}` |
| `/api/ventes` | `clientId` | Paramètre `clientId` et JSON `{"dateVente":"2026-12-08"}` |
| `/api/lignes-vente` | `venteId` | Paramètres `venteId`, `produitId` et `quantite` |

Les trois autres routes sont `GET /api/produits/recherche?nom=clavier`, `GET /api/ventes/{id}/lignes` et `GET /api/ventes/{id}/total`.

Le prix unitaire est copié du catalogue lors de l’ajout d’une ligne ou d’un changement de produit. Une modification de quantité conserve ce prix. Le total de la vente est calculé en additionnant la quantité multipliée par le prix unitaire de chaque ligne. L’API renvoie `409` pour une adresse email déjà utilisée ou une suppression bloquée par une relation.

## Vérifier avec Postman

1. Importer [la collection](postman/Gestion-des-ventes.postman_collection.json). Elle contient un dossier par entité et indique le code attendu dans le nom de chaque requête.
2. Sur une base vide, envoyer les requêtes numérotées **Préparation 1 à 8** dans l’ordre. Elles se trouvent en tête des dossiers. Après chaque création, copier l’identifiant retourné dans la variable de collection indiquée. La vente de démonstration contient deux lignes et son total vaut 225,50.
3. Envoyer les autres requêtes de chaque dossier dans l’ordre. Après chaque création de test, copier l’identifiant retourné dans la variable temporaire indiquée. Les suppressions en fin de dossier retirent les enregistrements temporaires.
4. Redémarrer l’application puis consulter la vente de démonstration pour vérifier la persistance dans MySQL. Pour le compte rendu, prendre une capture de chaque requête et réponse dans Postman. Les réponses `204` et `404` gérées par les contrôleurs ont un corps vide.

Le fichier [gestion_vente.sql](mysql/gestion_vente.sql) est l’export de la base et de ses données de test demandé pour le dépôt. Le démarrage décrit ci-dessus crée les tables avec Hibernate et les données de démonstration avec Postman.

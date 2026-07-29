# Projet 7 — Gestion de transport de marchandises

Application console Java (JDBC + MySQL) implémentant le cahier des charges :
gestion des clients, camions, chauffeurs, marchandises, commandes de transport,
affectations, paiements et factures, avec toutes les règles de gestion demandées.

## Structure du projet

```
projet7-transport/
├── database_schema.sql          # script de création de la base (tables, contraintes)
├── donnees_test.sql             # jeu de données pour tester rapidement
├── lib/                         # (à compléter) driver JDBC MySQL
├── factures/                    # fichiers générés lors de l'édition de factures
└── src/main/java/com/transport/
    ├── Main.java                # point d'entrée
    ├── model/                   # Client, Chauffeur, Camion, Marchandise,
    │                            # CommandeTransport, Affectation, Paiement, Facture
    ├── dao/                     # accès aux données (JDBC, une classe par table)
    ├── service/                 # règles de gestion (voir plus bas)
    └── ui/MenuPrincipal.java    # menu console qui relie tout
```

## Règles de gestion implémentées (et où les trouver)

| Règle | Implémentation |
|---|---|
| Client bloqué si impayé > 30 jours | `ClientService.verifierNonBloque()` — appelée avant toute création de commande |
| Annulation sans frais possible seulement si le transport n'est pas parti | `CommandeService.annulerCommande()` |
| Paiement possible avant ou après livraison | `PaiementService.enregistrerPaiement()` (aucune contrainte de date) |
| `date_livraison_reelle > date_depart_reelle` | vérifiée en Java (`AffectationService.terminerMission()`) **et** en contrainte SQL (`CHECK`) |
| `date_depart_reelle >= date_commande` | à vérifier au moment de démarrer la mission (les deux dates sont dans des tables différentes, donc géré côté service) |
| Un chauffeur ne peut être affecté à 2 missions simultanées | `ChauffeurDAO.aMissionSurPeriode()` appelé par `AffectationService.affecter()` |
| Un camion ne peut être affecté à 2 commandes qui se chevauchent | `CamionDAO.aMissionSurPeriode()` appelé par `AffectationService.affecter()` |
| `capacite_tonnes > poids total des marchandises affectées` | `CamionDAO.poidsTotalAffecte()` + vérification dans `AffectationService.affecter()` |
| `poids_kg > 0` | vérifié à la création de la marchandise (UI) et de la commande (`CommandeService.creerCommande()`), + contrainte `CHECK` en base |

## Prérequis

- Java 17+ (testé avec OpenJDK 21)
- Un serveur MySQL 8+ accessible
- Le driver JDBC MySQL (`mysql-connector-j`), à télécharger et placer dans `lib/`
  (non fourni ici car l'environnement de génération n'a pas accès à Maven Central) :
  https://dev.mysql.com/downloads/connector/j/

## Installation

### 1. Créer la base de données

```bash
mysql -u root -p < database_schema.sql
mysql -u root -p < donnees_test.sql   # optionnel : données de test
```

### 2. Configurer la connexion

Modifier `src/main/resources/db.properties` :

```properties
db.url=jdbc:mysql://localhost:3306/transport_marchandises?useSSL=false&serverTimezone=UTC
db.user=root
db.password=ton_mot_de_passe
```

### 3. Ajouter le driver JDBC

Télécharge `mysql-connector-j-9.x.x.jar` et place-le dans `lib/`.

### 4. Compiler

```bash
mkdir -p out
javac -d out -cp src/main/java $(find src/main/java -name "*.java")
cp -r src/main/resources/* out/
```

### 5. Lancer l'application

```bash
java -cp "out:lib/mysql-connector-j-9.x.x.jar" com.transport.Main
```

(sous Windows, remplacer `:` par `;` dans le classpath)

## Deux interfaces disponibles

Le projet propose maintenant **deux points d'entree**, qui partagent exactement les memes
couches `model/`, `dao/` et `service/` (donc les memes regles de gestion) :

- **`com.transport.Main`** — interface console (terminal), celle d'origine
- **`com.transport.MainSwing`** — interface graphique de bureau (fenetres Swing avec onglets)

Pour lancer l'interface graphique :
```bash
java -cp "out:lib/mysql-connector-j-9.7.0.jar" com.transport.MainSwing
```
(remplace le nom du jar par celui que tu as dans `lib/`)

L'interface Swing propose un onglet par domaine (Clients, Camions, Chauffeurs, Marchandises,
Commandes, Affectations, Paiements & Factures, Statistiques), chacun avec un tableau et des
boutons d'action. Toutes les regles de gestion (blocage client, non-double-affectation,
capacite du camion, etc.) sont verifiees exactement comme en mode console, avec les messages
d'erreur affiches dans des boites de dialogue au lieu du terminal.

## Utilisation (mode console)

Au lancement, un menu console permet de naviguer entre :

1. **Clients** — CRUD + recherche par nom
2. **Camions** — CRUD + liste des disponibles
3. **Chauffeurs** — CRUD + liste des disponibles
4. **Marchandises** — CRUD
5. **Commandes** — création, annulation, changement de statut, recherches (numéro, client, camion, période)
6. **Affectations** — affectation camion + chauffeur (avec toutes les vérifications de disponibilité/capacité), démarrage et fin de mission
7. **Paiements et factures** — enregistrement de paiement, édition de facture (génère un fichier `.txt` dans `factures/`, à remplacer par une vraie génération PDF si besoin — voir note dans `FactureService.java`)
8. **Statistiques** — transports entre deux dates, marchandises livrées, transports en cours, CA par mois/année, classement des clients et des camions

## Limitations connues / pistes d'amélioration

- La génération de facture produit un fichier texte, pas un vrai PDF (aucune librairie
  externe n'était disponible dans l'environnement de génération). Pour un vrai PDF,
  intègre **Apache PDFBox** ou **iText** dans `FactureService.ecrireFichier()`.
- Le modèle suit exactement le cahier des charges : une commande = une seule marchandise.
  Si tu veux qu'une commande transporte plusieurs marchandises différentes, il faudra
  ajouter une table de liaison `CommandeMarchandise` (dis-le-moi si tu veux que je l'ajoute).
- Pas de couche graphique (Swing/JavaFX) : c'est une application console, volontairement
  simple pour se concentrer sur la logique métier et l'accès aux données. Elle peut être
  branchée derrière une interface graphique sans changer les couches `service`/`dao`.

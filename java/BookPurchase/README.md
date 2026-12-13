# Serveur Achat

Depuis ce dossier, sous la VM Linux, avec le JDK 21 et le JAR MySQL
Connector/J fourni pour le laboratoire :

```sh
cp -i purchase.properties.example .purchase.properties
javac -encoding UTF-8 --release 21 -d out $(find src -name '*.java')
```

Renseigner l'URL JDBC, l'utilisateur et le mot de passe MySQL dans
`.purchase.properties`, ignoré par Git. Sur la base qui contient déjà
le catalogue, importer les trois tables de l'achat avec le compte MySQL
autorisé à créer des tables. Pour la base de la VM :

```sh
mysql -u Student -p PourStudent < sql/01-purchase-tables.sql
```

Puis lancer le serveur :

```sh
JDBC_JAR="$HOME/DACSC/LaboDACSC2026_sources/JARs/mysql-connector-j-8.0.32.jar"
java -cp "out:$JDBC_JAR" purchase.server.PurchaseServer
```

Le serveur lit un objet puis répond et ferme la connexion TCP. Un
`SelectBookRequest` contient un `BookSearchVM`. Un champ `null` omet
le filtre correspondant. Les champs de type texte partiel vides omettent
aussi leur filtre. Le prix doit être strictement inférieur à `maxPrice`.
Un `SelectBookResponse` contient la liste des livres et un message
d'erreur éventuel. Le test du transport accepte aussi la chaîne `PING`
et renvoie la chaîne `PONG`.

La commande `CLIENT` reçoit un `ClientRequest` avec le nom, le prénom et
le booléen `newClient`. Un client existant reçoit son numéro. Si le couple
est inconnu, `newClient=true` autorise sa création et `false` renvoie une
erreur. `ClientResponse` contient le numéro ou un message d'erreur. Le
couple nom-prénom identifie une fiche client. La commande retourne cet
identifiant sans créer de panier.

Pour `ADD_CADDY_ITEM` et `DEL_CADDY_ITEM`, envoyer un `CaddyItemRequest`
avec la commande, le numéro du client, l'identifiant du livre et la quantité.
Le serveur renvoie un `Boolean`. Un ajout réserve le stock et crée le panier
au besoin. Un retrait restitue le stock et supprime la ligne si sa quantité
devient nulle. Le montant du panier ouvert est recalculé aux prix du catalogue.
Un panier vidé article par article reste ouvert avec un montant de zéro.

Pour `CANCEL_CADDY` et `PAY_CADDY`, envoyer un `CaddyRequest` avec la
commande et le numéro du client. L'annulation rend les exemplaires au
stock, puis supprime le panier ouvert et ses lignes. Le paiement marque
un panier ouvert non vide comme payé et conserve ses lignes. Il s'agit
de confirmer un paiement réalisé en magasin. Le stock a déjà été réservé
à l'ajout. Le serveur renvoie un `Boolean` pour ces deux commandes.

## Client Achat Swing

Avec le JDK 21, compiler le module comme indiqué ci-dessus. Dans un
autre terminal, démarrer le client en indiquant l'hôte et le port
utilisés par le serveur :

```sh
java -cp out purchase.client.PurchaseClient 127.0.0.1 45679
```

Cette adresse convient si le client tourne sur la même machine que le
serveur. Pour une démonstration réseau, remplacer `127.0.0.1` par
l'adresse de la machine serveur et vérifier l'accès à `PORT_PAYMENT`.
Le client utilise les classes du protocole BSPP du module. Seul le
serveur a besoin du JAR MySQL et de l'accès à la base.

Ouvrir une session au nom du client, rechercher des livres et gérer
les quantités depuis les deux tableaux. Une recherche sans filtre
affiche le catalogue. « Vider le panier » restitue le stock et garde
la session ouverte. « Annuler la session » et « Confirmer le paiement »
ramènent à l'identification du prochain client. Le tableau du panier
représente les opérations confirmées pendant la session courante.

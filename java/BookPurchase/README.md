# Serveur Achat

Depuis ce dossier, sous la VM Linux, avec le JDK 21 et le JAR MySQL
Connector/J fourni pour le laboratoire :

```sh
cp -i purchase.properties.example .purchase.properties
javac -encoding UTF-8 --release 21 -d out $(find src -name '*.java')
```

Renseigner l'URL JDBC, l'utilisateur et le mot de passe MySQL dans
`.purchase.properties`, ignoré par Git. Puis lancer le serveur :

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

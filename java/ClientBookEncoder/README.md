# Client Java d’encodage

Le projet utilise un JDK 21 et les bibliothèques standard de Java. Son point
d’entrée est la classe `Main`, dans le dossier `src`.

## Importer dans IntelliJ IDEA

1. Dans IntelliJ IDEA, choisir **File > New > Project from Existing Sources**.
2. Sélectionner le dossier `java/ClientBookEncoder`, puis choisir
   **Create project from existing sources**.
3. Vérifier que `src` est une racine de sources et sélectionner le JDK 21
   installé sur la machine. Au besoin, faire un clic droit sur `src` et choisir
   **Mark Directory as > Sources Root**.
4. Préparer `.client.cfg` comme indiqué ci-dessous. Ouvrir `src/Main.java`
   et lancer `Main.main()` avec le dossier `java/ClientBookEncoder` comme
   répertoire de travail dans la configuration IntelliJ.

## Configurer le serveur

Depuis `java/ClientBookEncoder`, copier l’exemple du dépôt si aucun fichier
local n’existe encore.

```powershell
if (-not (Test-Path .client.cfg)) { Copy-Item ../../.client.cfg.example .client.cfg }
```

Modifier `.client.cfg` pour indiquer l’hôte et le port, séparés par un espace,
par exemple `192.168.136.128 45678` depuis le poste Windows relié à la VM
DACSC. `127.0.0.1` désigne la machine où tourne le client Java. Le fichier est
ignoré par Git. Saisir le login et le mot de passe dans le dialogue **Session >
Connexion…**.

Après connexion, le client charge les auteurs et sujets du serveur. Les choix
sont vidés lors de la déconnexion et rechargés à la connexion suivante.
Les boutons **Ajouter…** ouvrent les dialogues d’auteur et de sujet.
Après confirmation du serveur, la liste correspondante est rechargée et le
nouvel élément est sélectionné. Choisir un auteur et un sujet, remplir le
formulaire et cliquer sur **Ajouter le livre**. Le tableau affiche le livre
avec l’identifiant attribué par le serveur après confirmation de l’ajout.

## Compiler et lancer depuis PowerShell

Depuis `java/ClientBookEncoder`, avec `javac` et `java` du JDK 21 dans le
`PATH` :

```powershell
$sources = @(Get-ChildItem src -Recurse -Filter '*.java' | ForEach-Object FullName)
javac --release 21 -encoding UTF-8 -d out @sources
if ($LASTEXITCODE -eq 0) { java -cp out Main }
```

Le dossier `out/` et les réglages IntelliJ `.idea/` et `*.iml` sont locaux.

## Vérifier l’interface Swing

Avec un compte applicatif de test, se connecter, vérifier les listes, ajouter
un auteur, un sujet et un livre portant un marqueur de test, puis se
déconnecter. Le tableau est limité à la session en cours. Les ajouts confirmés
restent enregistrés en base par le serveur C.

Utiliser un réseau de laboratoire privé, car OBEP transmet les identifiants
applicatifs en clair. Si la connexion se coupe pendant un ajout, vérifier le
résultat en se reconnectant avant de soumettre à nouveau la demande.

## Vérifier LOGIN et LOGOUT

Après compilation, lancer la sonde depuis un terminal. Elle demande le compte
de test et masque le mot de passe pendant la saisie.

```powershell
java -cp out ObepLoginProbe 192.168.136.128 45678
```

Pour une exécution sans terminal interactif, ajouter le chemin d’un fichier
local nommé `.test-dacsc.credentials`, avec le login et le mot de passe sur
deux lignes en UTF-8. Git ignore ce nom. La sonde renvoie `0` après un LOGIN
et un LOGOUT réussis, `2` si le LOGIN est refusé et `1` en cas d’autre erreur.

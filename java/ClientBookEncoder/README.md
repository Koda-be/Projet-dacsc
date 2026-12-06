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
4. Ouvrir `src/Main.java` et lancer `Main.main()` avec le bouton situé à
   côté de la méthode. La fenêtre Swing s’ouvre en mode démo.

## Compiler et lancer depuis PowerShell

Depuis `java/ClientBookEncoder`, avec `javac` et `java` du JDK 21 dans le
`PATH` :

```powershell
$sources = @(Get-ChildItem src -Recurse -Filter '*.java' | ForEach-Object FullName)
javac --release 21 -d out @sources
if ($LASTEXITCODE -eq 0) { java -cp out Main }
```

Le dossier `out/` et les réglages IntelliJ `.idea/` et `*.iml` sont locaux.

## Essayer l’interface Swing

Dans **Session > Connexion…**, saisir un identifiant et un mot de passe
fictifs. Le mode démo permet de choisir ou de créer un auteur et un sujet,
puis d’ajouter un livre au tableau de la session. Les données de démonstration
sont conservées en mémoire jusqu’à la fermeture de l’application.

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

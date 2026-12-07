# Direction d'école

Application web destinée à un directeur d'école primaire. Elle suit les élèves des classes CP, CE1, CE2, CM1 et CM2 : effectifs, recherche, inscription et fiche (identité, classe, responsable légal).

L'interface Angular et l'API Java peuvent tourner ensemble sur une seule adresse, ce qui permet de lier le projet depuis un site portfolio.

## Développement

Deux terminaux :

```bash
cd ecole/backend && mvn spring-boot:run
```

```bash
cd ecole/frontend && npx ng serve
```

L'interface est sur http://127.0.0.1:4200. Les données locales sont dans `ecole/backend/data`.

## Mettre le projet en ligne

Construire l'archive qui contient l'interface et l'API :

```bash
./construire.sh
java -jar ecole/backend/target/gestion-ecole-0.1.0.jar --spring.profiles.active=demo
```

Le profil `demo` recharge des élèves d'exemple à chaque démarrage et n'ouvre pas la console de la base. L'application répond alors sur http://127.0.0.1:8080.

La même archive peut être lancée sur un hébergeur qui exécute Java 17 (VPS, Render, Railway, Fly.io). Ces plateformes fournissent souvent le port dans la variable `PORT`, déjà prise en compte.

Avec Docker :

```bash
docker build -t gestion-ecole .
docker run --rm -p 8080:8080 gestion-ecole
```

Sur le portfolio, ajoutez une fiche qui pointe vers l'adresse publique de cette application. Le fichier `portfolio.json` contient le titre, le résumé et les technologies à recopier.

# Changelog — Notifications

Toutes les évolutions notables de ce dépôt sont documentées dans ce fichier,
régénéré automatiquement par [git-cliff](https://git-cliff.org/) à partir des
messages de commit ([Conventional Commits](https://www.conventionalcommits.org/fr/),
voir `CONTRIBUTING.md`). Pour le résumé rédigé à la main par version
(type de release, rétro-compatibilité), voir `release-note.md`.

## [0.1.0] - 2026-12-07

### Ajouté

- Regle d'alerte avant echeance d'une ligne periodique (PROV-09) (92ee891)


### Autres

- Factoriser le numéro de version du dépôt (5e3dea9)

- Release 0.1.0 (e17ad7e)


### Build

- Ajoute la configuration git-cliff (REL-040) (dc3fbb7)

- Ajoute le script de suggestion de version (REL-050) (03dca7c)

- Active le rapport XML japicmp necessaire a la suggestion (REL-050) (91028b9)


### Corrigé

- Committer CHANGELOG.md et version-suggestion.json des leur premiere generation (25c8ccf)

- Accorder les droits d'ecriture au job build pour le push sur main (223927b)


### Divers

- Met a jour version-suggestion.json (REL-050) [skip ci] (eb50049)

- Met a jour version-suggestion.json (REL-050) [skip ci] (be43737)


### Documentation

- Documente la convention Conventional Commits (REL-020) (8717321)

- Ajouter la section manquante 0.1.0 (017ef64)


### Intégration continue

- Valide les messages de commit sur les pull requests (REL-020) (7ed9edb)

- Active japicmp (comparaison API binaire a la derniere version publiee, REL-030) (f4d936c)

- Genere et publie CHANGELOG.md a chaque release (REL-040) (bccf5e9)

- Calcule et publie la suggestion de version a chaque merge sur main (REL-050) (5cdfe8a)


## [0.0.1] - 2026-11-07

### Autres

- Apply patch: 0005-silos-7-domaines-restants.patch via AutoPatcher (5ded758)

- Apply patch: myfamilybudget-domain-notifications-0001-ci-release-workflow.patch via AutoPatcher (2136fac)

- Ajout d'une section sur le processus de release dans le readme (381055b)

- Release 0.0.1 (b625f45)


<!-- genere automatiquement par git-cliff, ne pas editer a la main -->

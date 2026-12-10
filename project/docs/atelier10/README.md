# Atelier 10 — Spring AOP

## Aspects implementes

- LoggingAspect : @Before et @After
- PerformanceAspect : @Around, seuil de 1000 ms
- ExceptionHandlingAspect : @AfterThrowing

Pointcut : execution(* tn.esprit.autoloc.service..*(..))

## Validation du 10/12/2026

- Journalisation : obtenirParId(200), 26 ms.
- Performance : testerPerformanceAOP(), 1500 ms.
- Alerte de depassement du seuil confirmee.
- Exception : IllegalStateException, HTTP 500 attendu.
- Postman : 3 requetes, 6 assertions, 0 echec.

## Reproduire la demonstration

Depuis le dossier project, avec un arbre Git propre :

    git -C .. apply --directory=project project/docs/atelier10/demo.patch

Demarrer MariaDB et Spring Boot, puis executer :

    ~/.local/bin/postman collection run postman/Atelier10.postman_collection.json --reporters cli

Adapter vehiculeId dans la collection si necessaire.

Apres les tests, arreter Spring Boot et supprimer les modifications temporaires :

    git -C .. apply -R --directory=project project/docs/atelier10/demo.patch

Les endpoints temporaires sont volontairement absents
de la version finale, conformement aux consignes du TP.

## Preuves

- aop-validation.log
- postman-validation.txt
- demo.patch

## Limites

La journalisation des arguments suit le TP.
En production, les donnees sensibles doivent etre masquees.

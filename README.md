# TP 27 : Test de charge & Observabilité

Dépôt : `https://github.com/lahsainiyassine/tp27-micro`


## Captures d'écran d'exécution

### 1. Test de charge concurrent (10 workers, 30 requêtes) et intégrité `PESSIMISTIC_WRITE`
![Test de charge concurrent (10 workers, 30 requêtes) et intégrité `PESSIMISTIC_WRITE`](screenshots/01-load-test-concurrent.png)

### 2. Métriques Actuator post-charge (`/actuator/metrics/http.server.requests`)
![Métriques Actuator post-charge (`/actuator/metrics/http.server.requests`)](screenshots/02-actuator-metrics-load.png)

### 3. Tests d'intégration de tous les microservices (`mvnw test`)
![Tests d'intégration de tous les microservices (`mvnw test`)](screenshots/03-tests-maven.png)

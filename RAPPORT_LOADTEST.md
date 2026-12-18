# TP 27 : Test de charge & Observabilité (Concurrence + Verrou DB + Resilience4j + Actuator)

## Scénario de validation
1. Lancer la pile Docker (`docker compose up -d --build`).
2. Créer `TP-Concurrency` (`stock: 10`) sur `http://localhost:8081/api/books`.
3. Exécuter `./loadtest.sh <BOOK_ID> 50` (ou `.\loadtest.ps1 -BookId <BOOK_ID> -Requests 50`) :
   - Résultat attendu : `200=10`, `409=40`, `Other=0`.
   - `GET /api/books` confirme `stock = 0` (jamais négatif grâce au verrou pessimiste `@Lock(LockModeType.PESSIMISTIC_WRITE)`).
4. Arrêter `pricing-service` (`docker compose stop pricing-service`), créer `TP-Fallback` (`stock: 10`), lancer 30 requêtes → `200=10` avec `price: 0.0`, `409=20`.
5. Observer `/actuator/metrics` (`resilience4j.circuitbreaker.*`, `resilience4j.retry.*`) et les transitions `CLOSED → OPEN → HALF_OPEN → CLOSED` dans les logs.

## Conclusion
Le verrou pessimiste en base MySQL (`SELECT ... FOR UPDATE` via `PESSIMISTIC_WRITE`) garantit l'atomicité des décrémentations de stock entre plusieurs instances JVM concurrentes sans jamais produire de stock négatif. En complément, Resilience4j (`@Retry` + `@CircuitBreaker` avec méthode de fallback) isole les pannes du service `pricing-service`, évite les cascades d'erreurs sous forte charge, et maintient une dégradation gracieuse (`price = 0.0`) observable via Spring Boot Actuator.

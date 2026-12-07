# Étude de cas — Clients synchrones : RestTemplate vs Feign vs WebClient

`service-client` appelle `service-voiture` de trois façons successives (RestTemplate, Feign, WebClient),
l'instance cible étant résolue dynamiquement par **Consul** (aucune URL d'instance en dur).

## Mesures réelles (20 appels séquentiels par mode)

| Client | Latence moyenne | Min | Max |
|---|---|---|---|
| RestTemplate (`@LoadBalanced`) | 4.41 ms | 3.19 ms | 5.59 ms |
| Feign Client | 5.25 ms | 3.95 ms | 8.39 ms |
| WebClient (réactif, `.block()`) | 6.77 ms | 4.90 ms | 9.75 ms |

## Exécution et métriques

![Benchmark](screenshots/01-benchmark-clients.png)

## Conclusion

- **RestTemplate** : le plus direct et le plus rapide en appel bloquant simple.
- **Feign** : surcoût modéré, mais code déclaratif beaucoup plus lisible.
- **WebClient** : léger surcoût quand bloqué (`.block()`), mais indispensable en non-bloquant / streaming.

## Structure

```text
etude-cas-clients-synchrones
├── service-voiture/   # API /api/voitures/{id} (8099) + Consul
├── service-client/    # 3 clients + /api/benchmark/* (8098) + Consul
├── docker-compose.yml
└── screenshots/
```

## Exécution

```bash
docker compose up -d --build
curl http://localhost:8098/api/benchmark/compare/resttemplate
curl http://localhost:8098/api/benchmark/compare/feign
curl http://localhost:8098/api/benchmark/compare/webclient
```
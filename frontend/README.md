# Front Angular — référence

Front minimal (Angular 17, standalone + signals) qui consomme l'API du
`backend/` (`/api/ordres`). Il illustre la « route pavée » côté front :
typage de bout en bout, URL relatives + proxy, **aucun calcul d'argent**
dans le navigateur (le backend reste la source de vérité, en BigDecimal).

> Non compilé/testé sur le poste de génération (pas de `ng` dispo). Le
> 1er pipeline GitLab et un `npm install && npm test` local font foi.

## Lancer

```bash
npm install
npm start        # ng serve + proxy /api -> http://localhost:8080
```

Le backend doit tourner en parallèle (`cd ../backend && mvn spring-boot:run`).

## Tester

```bash
npm test           # interactif (ouvre Chrome)
npm run test:ci    # headless (ChromeHeadlessNoSandbox), comme la CI
```

## Structure

- `src/app/ordres/ordre.model.ts` — le contrat typé (miroir du DTO backend)
- `src/app/ordres/ordres.service.ts` — accès HTTP typé (jamais `any`)
- `src/app/ordres/ordres.component.ts` — liste + exécution (standalone, signals)
- `src/app/ordres/ordres.service.spec.ts` — test avec `HttpTestingController`

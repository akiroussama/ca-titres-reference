# Instructions Copilot — Titres (référence)

> Fichier versionné. Copilot applique ces règles à chaque suggestion **dans ce repo**.
> But : que l'IA suive **NOS** conventions. Règles **ciblées par chemin** :
> `.github/instructions/*.instructions.md` (Java/Spring, Angular, JSF legacy, tests).

## Stack imposée (ne pas proposer d'alternative)
- **Java 17**, **Spring Boot 3.5.x** (`jakarta.*`, pas `javax.*`), Maven.
- Tests : **JUnit 5 + Mockito + AssertJ** (`@MockitoBean`, pas `@MockBean` déprécié).
- Front : **Angular 17 standalone**, TypeScript strict.

## Argent & calculs — RÈGLE CRITIQUE
- Tout montant est un **`BigDecimal`**. **JAMAIS `double` ni `float`** pour de l'argent.
- En test : **`isEqualByComparingTo(...)`**, jamais `isEqualTo`. Arrondis `setScale(2, RoundingMode.HALF_UP)`.

## Accès aux données — RÈGLE CRITIQUE
- **JAMAIS `repository.findById(id).get()`** → `.orElseThrow(() -> new XxxIntrouvableException(id))`.
- **Requêtes dérivées** Spring Data ; **aucune concaténation** de chaîne dans une requête.

## Conception
- **Injection par constructeur** ; **`@Transactional`** sur les services qui mutent.
- **DTO (record)** au web, pas l'entité JPA exposée. Pas de **nombres magiques** (constantes nommées).

## Logs & données sensibles
- Logging via **SLF4J** ; **ne JAMAIS logger de donnée sensible en clair** (RIB, IBAN, identifiant client).

## Tests
- **Un test par comportement** ; **assertion qui mord** (valeur exacte ou exception).
- **Ne jamais affaiblir ni supprimer un test** pour passer au vert (la CI le bloque).

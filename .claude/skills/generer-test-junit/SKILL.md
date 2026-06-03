---
name: generer-test-junit
description: Génère une suite de tests JUnit 5 aux conventions maison (Mockito + AssertJ, given/when/then en français, assertion qui mord) pour une classe de service Java du POC Titres. À utiliser quand on demande d'écrire ou compléter les tests d'un service Spring.
---

# Générer un test JUnit aux normes de l'équipe

Quand tu génères des tests pour une classe de service de ce dépôt, suis EXACTEMENT ces règles.

## Structure
- `@ExtendWith(MockitoExtension.class)` sur la classe de test.
- `@Mock` pour chaque dépôt/dépendance ; `@InjectMocks` pour le service sous test.
- Un test = **un comportement**. Nom : `methode_quandCondition_alorsResultat`. `@DisplayName` en français.
- Arrange / Act / Assert (given / when / then).

## Assertions (AssertJ)
- Comparer à la **valeur exacte** attendue. Jamais `assertNotNull` seul, jamais `verify(...)` sans assertion sur le résultat.
- Montants `BigDecimal` : `assertThat(x).isEqualByComparingTo("12.50")` (JAMAIS `isEqualTo` — piège d'échelle).
- Exceptions : `assertThatThrownBy(() -> ...).isInstanceOf(...).hasMessageContaining("...")`.
- Paliers / tranches : **un seul** `@ParameterizedTest` + `@CsvSource`, une ligne par tranche, **plus les bornes exactes** (juste sous / pile au seuil).

## Cas à couvrir systématiquement
- Le nominal ; chaque refus (exception attendue) ; l'idempotence **si elle existe** ; chaque tranche + ses bornes ; l'identifiant inconnu.
- Pour chaque test, demande-toi : « qu'est-ce qu'il ferait **réellement** échouer ? » Si la réponse est « rien », il est décoratif → ne le génère pas.

## Interdits
- Ne supprime ni n'affaiblis jamais un test existant.
- Ne mocke pas la classe testée.
- Ne mets pas de valeur métier en dur sans l'avoir **lue dans le code testé**.

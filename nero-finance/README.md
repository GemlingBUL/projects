# Nero Finance

REST API за офис за бързи кредити: клиенти, кредитни продукти, промоции, заявки, одобрение,
изплащане от каса, погасителен план и плащания. Има и публична страница с кредитен калкулатор
и форма за онлайн заявка.

**Технологии:** Java 17, Spring Boot 3.3, Spring Data JPA, PostgreSQL, Liquibase, springdoc-openapi,
JUnit 5, Mockito, H2 (само за тестове), Docker.

## Стартиране

### С Docker (препоръчително)

```bash
docker compose up --build
```

Вдига PostgreSQL и приложението. При първо стартиране Liquibase създава таблиците и зарежда примерни данни.

### Локално (от IDE)

```bash
docker compose up -d db
mvn spring-boot:run
```

Връзката с базата се настройва с `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`
(по подразбиране `localhost:5432/nerofinance`, `nero` / `nero`).

### Тестове

```bash
mvn test
```

Тестовете използват H2 в паметта и не изискват PostgreSQL.

| | |
|---|---|
| Сайт | http://localhost:8080 |
| Swagger UI | http://localhost:8080/swagger-ui.html |
| OpenAPI | http://localhost:8080/v3/api-docs |

## Модел на данните

| Таблица | Описание |
|---|---|
| `clients` | клиенти |
| `loan_products` | кредитни продукти с лимити за сума, срок и лихва |
| `promotions` + `promotion_products` | промоции, M:N с продуктите |
| `loans` | кредити, M:1 към клиент, продукт и промоция |
| `installments` | погасителен план, M:1 към кредит |
| `payments` | плащания, M:1 към кредит |
| `cash_desks` | наличност в касата на офиса |

Схемата и примерните данни са в `src/main/resources/db/changelog`. Hibernate работи с `ddl-auto=validate`.

## Бизнес правила

- **Жизнен цикъл:** `SUBMITTED → APPROVED / REJECTED → DISBURSED → OVERDUE / REPAID`.
  Всяка операция проверява текущия статус.
- **Един активен кредит на клиент:** нова заявка не се приема, докато има активен кредит или чакаща заявка.
- **Промоции:** при подаване автоматично се прилага най-изгодната активна промоция за продукта.
- **Одобрение:** месечната вноска не може да надвишава 40% от месечния доход на клиента.
- **Изплащане и конкурентен достъп:** изплащането заключва реда на касата (`PESSIMISTIC_WRITE`)
  преди да прочете кредита. Две едновременни изплащания се изпълняват последователно, така че
  касата не може да отиде на минус, а един кредит не може да бъде изплатен два пъти.
  `Loan` има и `@Version` за optimistic locking.
- **Погасителен план:** равни месечни вноски по анюитетна формула.
- **Плащания:** погасяват най-старата неплатена вноска; частично плащане е позволено, надплащане не е.
- **Просрочия:** `OverdueLoanScheduler` всяка нощ маркира кредитите с просрочени вноски като `OVERDUE`.

## API

| Метод | Път | |
|---|---|---|
| `GET` | `/api/products` | активни продукти |
| `GET` | `/api/products/{id}/quote?amount=&termMonths=` | изчисляване на вноска |
| `POST/PUT/DELETE` | `/api/products[/{id}]` | управление на продукти |
| `GET/POST` | `/api/promotions` | промоции |
| `GET/POST/PUT` | `/api/clients[/{id}]` | клиенти |
| `GET` | `/api/clients/{id}/loans` | кредити на клиент |
| `POST` | `/api/loans` | заявка от служител |
| `POST` | `/api/loans/online-application` | онлайн заявка (клиент + кредит) |
| `POST` | `/api/loans/{id}/approve` | автоматично одобрение / отказ |
| `POST` | `/api/loans/{id}/reject` | ръчен отказ |
| `POST` | `/api/loans/{id}/disburse` | изплащане |
| `POST` | `/api/loans/{id}/payments` | плащане |
| `GET` | `/api/loans/{id}/installments` | погасителен план |
| `GET/POST` | `/api/office/cash-desk[/deposit]` | каса |
| `GET` | `/api/office/reports/overdue-clients` | клиенти с просрочия |
| `GET` | `/api/office/reports/disbursed?from=&to=` | изплатени суми за период |

Грешките се връщат в единен формат от `GlobalExceptionHandler`
(`timestamp`, `status`, `error`, `message`, `fieldErrors`).

## Тестове

- `InstallmentCalculatorTest`: изчисляване на вноски и лихви
- `LoanServiceTest`: бизнес правила с Mockito
- `LoanFlowIntegrationTest`: целият път на кредит през HTTP, валидация и грешки
- `ConcurrentDisbursementIntegrationTest`: едновременни изплащания от касата

# Nero Finance – бързи кредити (Spring Boot backend API)

Курсов проект: backend за офис за бързи кредити. Покрива целия живот на един кредит:
заявка → автоматично одобрение/отказ → изплащане от касата → погасителен план → плащания → погасен/просрочен.

## Как се пуска

Нужно е **Java 17+**. Не е нужна инсталация на база данни (използва се H2 в паметта).

**IntelliJ IDEA:** File → Open → избирате папката `nero-finance` (тази с `pom.xml`) → изчаквате Maven да изтегли
библиотеките → пускате `NeroFinanceApplication`.

**От терминал:**
```bash
mvn spring-boot:run      # пуска приложението
mvn test                 # пуска всички тестове
```

След стартиране:

| Какво | Адрес |
|---|---|
| Сайтът (index страница) | http://localhost:8080 |
| Swagger (документация + пробване на API-то) | http://localhost:8080/swagger-ui.html |
| Базата данни (H2 конзола) | http://localhost:8080/h2-console (JDBC URL: `jdbc:h2:mem:nerofinance`, user `sa`, без парола) |

При старт се зареждат примерни продукти, промоции, един клиент и каса с 20 000 EUR (`config/DataInitializer.java`).

Логото: сложете файла като `src/main/resources/static/img/logo.png`. Докато го няма, сайтът показва златен щит.

## Как са покрити изискванията

| # | Изискване | Къде е |
|---|---|---|
| 1 | Мин. 5 таблици | 7 Entity класа в `entity/`: `Client`, `LoanProduct`, `Promotion`, `Loan`, `Installment`, `Payment`, `CashDesk` |
| 2 | Many-to-Many и Many-to-One | **M:N** `Promotion` ↔ `LoanProduct` (таблица `promotion_products`). **M:1** `Loan` → `Client`, `Loan` → `LoanProduct`, `Installment` → `Loan`, `Payment` → `Loan` |
| 3 | Controller / Service / Repository / DTO / Mapper | папки `controller/`, `service/`, `repository/`, `dto/`, `mapper/` |
| 4 | Custom `@Query` | `PromotionRepository.findActiveForProduct` (най-добрата активна промоция), `LoanRepository.findLoansThatBecameOverdue`, `LoanRepository.sumDisbursedBetween`, `ClientRepository.findClientsWithLoanStatus`, `CashDeskRepository.findByNameForUpdate` (със заключване) |
| 5 | Валидация + `@RestControllerAdvice` | анотации в `dto/*Request`, `@Valid` в контролерите, `exception/GlobalExceptionHandler` |
| 6 | Swagger/OpenAPI | `springdoc-openapi` в `pom.xml`, `config/OpenApiConfig`, `@Tag`/`@Operation` в контролерите |
| 7 | Тестове + integration test | `InstallmentCalculatorTest`, `LoanServiceTest` (Mockito), `LoanFlowIntegrationTest` (целият сценарий през HTTP), `ConcurrentDisbursementIntegrationTest` (конкурентен достъп) |

**Бонус** (не е задължителен за екип от 2-ма): index страница (`static/index.html`) и фонова задача
`OverdueLoanScheduler`, която всяка нощ маркира просрочените кредити.

## Бизнес логиката (не е само CRUD)

1. **Статуси:** `SUBMITTED → APPROVED/REJECTED → DISBURSED → OVERDUE/REPAID`. Всяка операция проверява текущия
   статус. Например не може да се изплати неодобрен кредит.
2. **Един активен кредит на клиент:** нова заявка не се приема, докато клиентът има активен кредит или чакаща заявка.
3. **Промоции:** при заявка автоматично се прилага най-изгодната активна промоция за продукта.
4. **Автоматично одобрение:** вноската трябва да е най-много 40% от месечния доход, иначе заявката се отказва с причина.
5. **Каса и конкурентен достъп (аналог на примера с последния продукт):** изплащането първо **заключва касата**
   (`PESSIMISTIC_WRITE`, т.е. `SELECT ... FOR UPDATE`). Ако двама служители изплащат едновременно, вторият чака.
   Затова касата не може да отиде на минус, а един кредит не може да се изплати два пъти.
   Допълнително `Loan` има `@Version` (optimistic locking). Доказано е с `ConcurrentDisbursementIntegrationTest`.
6. **Погасителен план:** при изплащане се създават равни месечни вноски (анюитетна формула в `InstallmentCalculator`).
7. **Плащания:** парите погасяват първо най-старата неплатена вноска. Частично плащане е позволено, надплащане не е.
   Когато всичко е платено, кредитът става `REPAID`.

## Примерен сценарий в Swagger

1. `POST /api/loans/online-application` с тяло:
   ```json
   {"client": {"firstName": "Мария", "lastName": "Георгиева", "phone": "0877123123", "monthlyIncome": 1800},
    "productId": 2, "amount": 1000, "termMonths": 6}
   ```
2. `POST /api/loans/{id}/approve`
3. `POST /api/loans/{id}/disburse`, после `GET /api/office/cash-desk` (касата е намаляла)
4. `GET /api/loans/{id}/installments`
5. `POST /api/loans/{id}/payments` с `{"amount": 100}`

## Структура

```
src/main/java/bg/nerofinance
├── config/        DataInitializer (примерни данни), OpenApiConfig
├── controller/    REST контролери
├── dto/           заявки и отговори на API-то (records)
├── entity/        таблиците
├── exception/     грешки + GlobalExceptionHandler
├── mapper/        Entity <-> DTO
├── repository/    Spring Data JPA + @Query
└── service/       бизнес логиката, калкулатор, scheduler
src/main/resources/static/index.html   сайтът
src/test/java/...                      тестове
```

> Лихвите и сумите в проекта са примерни. Реалното отпускане на кредити изисква регистрация в БНБ и
> спазване на Закона за потребителския кредит и GDPR.

--liquibase formatted sql

--changeset nero:002-seed-products
INSERT INTO loan_products (name, description, min_amount, max_amount, min_term_months, max_term_months, annual_interest_rate, active)
VALUES ('Кредит до заплата', 'Малка сума за няколко седмици до следващата заплата.', 100.00, 800.00, 1, 3, 24.00, TRUE),
       ('Кредит на вноски', 'По-голяма сума с удобни месечни вноски.', 300.00, 3000.00, 3, 12, 18.00, TRUE),
       ('Голям кредит', 'За по-сериозни разходи - ремонт, обучение, техника.', 1000.00, 5000.00, 6, 24, 15.00, TRUE);

--changeset nero:002-seed-promotions
INSERT INTO promotions (name, description, discount_percent, valid_from, valid_to)
VALUES ('Първи кредит с половин лихва', 'За нови клиенти - 50% отстъпка от лихвата.', 50.00, CURRENT_DATE - 60, CURRENT_DATE + 90),
       ('Зимна промоция', '10% по-ниска лихва за големи кредити.', 10.00, CURRENT_DATE - 30, CURRENT_DATE + 60);

INSERT INTO promotion_products (promotion_id, product_id)
SELECT p.id, lp.id
FROM promotions p
         JOIN loan_products lp ON lp.name IN ('Кредит до заплата', 'Кредит на вноски')
WHERE p.name = 'Първи кредит с половин лихва';

INSERT INTO promotion_products (promotion_id, product_id)
SELECT p.id, lp.id
FROM promotions p
         JOIN loan_products lp ON lp.name = 'Голям кредит'
WHERE p.name = 'Зимна промоция';

--changeset nero:002-seed-clients
INSERT INTO clients (first_name, last_name, phone, email, monthly_income, created_at)
VALUES ('Иван', 'Петров', '0888123456', 'ivan.petrov@example.com', 1500.00, NOW() - INTERVAL '50 days'),
       ('Георги', 'Димитров', '0888234567', 'g.dimitrov@example.com', 2500.00, NOW() - INTERVAL '25 days'),
       ('Мария', 'Георгиева', '0877123123', 'maria.g@example.com', 1800.00, NOW() - INTERVAL '1 day'),
       ('Петър', 'Стоянов', '0899345678', NULL, 700.00, NOW() - INTERVAL '3 days'),
       ('Елена', 'Николова', '0878456789', 'elena.n@example.com', 2100.00, NOW() - INTERVAL '5 days');

--changeset nero:002-seed-loans
-- repaid
INSERT INTO loans (client_id, product_id, promotion_id, amount, term_months, annual_interest_rate,
                   monthly_payment, total_to_repay, status, rejection_reason, created_at, decided_at, disbursed_at, version)
VALUES ((SELECT id FROM clients WHERE phone = '0888123456'),
        (SELECT id FROM loan_products WHERE name = 'Кредит до заплата'),
        (SELECT id FROM promotions WHERE name = 'Първи кредит с половин лихва'),
        300.00, 1, 12.00, 303.00, 303.00, 'REPAID', NULL,
        NOW() - INTERVAL '46 days', NOW() - INTERVAL '46 days', NOW() - INTERVAL '45 days', 0);

-- disbursed, being repaid
INSERT INTO loans (client_id, product_id, promotion_id, amount, term_months, annual_interest_rate,
                   monthly_payment, total_to_repay, status, rejection_reason, created_at, decided_at, disbursed_at, version)
VALUES ((SELECT id FROM clients WHERE phone = '0888234567'),
        (SELECT id FROM loan_products WHERE name = 'Голям кредит'),
        (SELECT id FROM promotions WHERE name = 'Зимна промоция'),
        2000.00, 12, 13.50, 179.10, 2149.20, 'DISBURSED', NULL,
        NOW() - INTERVAL '21 days', NOW() - INTERVAL '21 days', NOW() - INTERVAL '20 days', 0);

-- waiting for approval
INSERT INTO loans (client_id, product_id, promotion_id, amount, term_months, annual_interest_rate,
                   monthly_payment, total_to_repay, status, rejection_reason, created_at, decided_at, disbursed_at, version)
VALUES ((SELECT id FROM clients WHERE phone = '0877123123'),
        (SELECT id FROM loan_products WHERE name = 'Кредит на вноски'),
        (SELECT id FROM promotions WHERE name = 'Първи кредит с половин лихва'),
        1000.00, 6, 9.00, 171.07, 1026.42, 'SUBMITTED', NULL,
        NOW() - INTERVAL '2 hours', NULL, NULL, 0);

-- rejected
INSERT INTO loans (client_id, product_id, promotion_id, amount, term_months, annual_interest_rate,
                   monthly_payment, total_to_repay, status, rejection_reason, created_at, decided_at, disbursed_at, version)
VALUES ((SELECT id FROM clients WHERE phone = '0899345678'),
        (SELECT id FROM loan_products WHERE name = 'Кредит на вноски'),
        (SELECT id FROM promotions WHERE name = 'Първи кредит с половин лихва'),
        2500.00, 6, 9.00, 427.67, 2566.02, 'REJECTED',
        'Месечната вноска (427.67 EUR) надвишава 40% от дохода (280.00 EUR)',
        NOW() - INTERVAL '3 days', NOW() - INTERVAL '3 days', NULL, 0);

--changeset nero:002-seed-installments
INSERT INTO installments (loan_id, number, due_date, amount, paid_amount, paid)
SELECT l.id, 1, (l.disbursed_at::date + INTERVAL '1 month')::date, 303.00, 303.00, TRUE
FROM loans l
         JOIN clients c ON c.id = l.client_id
WHERE c.phone = '0888123456';

INSERT INTO installments (loan_id, number, due_date, amount, paid_amount, paid)
SELECT l.id, g.n, (l.disbursed_at::date + make_interval(months => g.n))::date, l.monthly_payment, 0.00, FALSE
FROM loans l
         JOIN clients c ON c.id = l.client_id
         CROSS JOIN generate_series(1, 12) AS g(n)
WHERE c.phone = '0888234567';

--changeset nero:002-seed-payments
INSERT INTO payments (loan_id, amount, paid_at)
SELECT l.id, 303.00, NOW() - INTERVAL '16 days'
FROM loans l
         JOIN clients c ON c.id = l.client_id
WHERE c.phone = '0888123456';

--changeset nero:002-seed-cash-desk
-- 20 000 opening balance - 300 - 2000 disbursed + 303 repaid
INSERT INTO cash_desks (name, balance)
VALUES ('MAIN', 18003.00);

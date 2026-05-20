-- V6: Seed default discount rules for all ticket types
-- NORMAL: no discount (0%), STUDENT: 20%, SENIOR: 15%, CHILD: 25%

INSERT INTO schedule.discount_rules (ticket_type, discount_fraction) VALUES
    ('NORMAL',  0.000),
    ('STUDENT', 0.200),
    ('SENIOR',  0.150),
    ('CHILD',   0.250);

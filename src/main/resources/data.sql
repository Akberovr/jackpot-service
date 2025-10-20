-- src/main/resources/data.sql
INSERT INTO jackpots (
    initial_pool, pool_amount, contribution_type,
    reward_type, fixed_chance, min_chance, cap_pool, version
) VALUES (
             1000.0000, 1000.0000, 'FIXED_PERCENT',
             'FIXED_CHANCE', 0.05000, NULL, NULL, 0
         );

INSERT INTO jackpots (
    initial_pool, pool_amount, contribution_type,
    reward_type, fixed_chance, min_chance, cap_pool, version
) VALUES (
             5000.0000, 5000.0000, 'VARIABLE_PERCENT',
             'VARIABLE_CHANCE', NULL, 0.00500, 10000.0000, 0
         );

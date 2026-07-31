-- ============================================================
-- V6: Seed real user data for the demo user so the Agent context
-- is fully database-driven (no hardcoded demo service data).
-- Additive only; idempotent guards via WHERE NOT EXISTS.
-- ============================================================

INSERT INTO user_profiles (id, user_id, height_cm, initial_weight_kg, occupation, primary_goal, preferences, risk_flags)
SELECT gen_random_uuid(), '00000000-0000-0000-0000-000000000001', 174, 135.00, 'Java Developer', '减脂与运动习惯养成',
       '{"prefers_short_tasks":true,"low_pressure":true}'::jsonb,
       '{"avoid_high_impact":true}'::jsonb
WHERE NOT EXISTS (SELECT 1 FROM user_profiles WHERE user_id = '00000000-0000-0000-0000-000000000001');

INSERT INTO body_metrics (id, user_id, recorded_date, weight_kg, bmi, source)
SELECT gen_random_uuid(), '00000000-0000-0000-0000-000000000001', CURRENT_DATE - n, w,
       ROUND(w / (1.74 * 1.74), 1), 'seed'
FROM (VALUES (6, 135.8), (5, 135.4), (4, 135.1), (3, 135.3), (2, 134.9), (1, 134.7), (0, 135.0)) AS t(n, w)
WHERE NOT EXISTS (SELECT 1 FROM body_metrics WHERE user_id = '00000000-0000-0000-0000-000000000001');

INSERT INTO weekly_reports (id, user_id, period_start, period_end, week_number, assessment, consistency, avg_completion, headline, report_md, patterns_json, metrics_json)
SELECT gen_random_uuid(), '00000000-0000-0000-0000-000000000001', CURRENT_DATE - 7, CURRENT_DATE - 1, 30,
       'on_track', 0.85, 55.0, 'On track',
       E'# Weekly Report\n\n## 周报\n稳定推进。', '[]'::jsonb, '[]'::jsonb
WHERE NOT EXISTS (SELECT 1 FROM weekly_reports WHERE user_id = '00000000-0000-0000-0000-000000000001');

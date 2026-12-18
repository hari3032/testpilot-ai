-- TestPilot AI v2 - optional manual seed data.
-- The backend DataSeeder inserts equivalent demo data automatically on first
-- run, so this script is only needed if you want to seed MySQL manually
-- before starting the backend. Run schema.sql first.

USE testpilot_ai;

-- Demo users. password_hash values below are REAL PBKDF2WithHmacSHA256 hashes
-- (120000 iterations, 16-byte salt, 256-bit key) in the exact format the Java
-- PasswordHasher verifies: iterations:base64Salt:base64Hash
--   admin@testpilot.local  / Admin@123   (ADMIN)
--   lead@testpilot.local   / Lead@123    (QA_LEAD)
--   tester@testpilot.local / Tester@123  (TESTER)
--   dev@testpilot.local    / Dev@123     (DEVELOPER)
INSERT INTO users (name, email, password_hash, role, created_at) VALUES
('Demo Admin', 'admin@testpilot.local',
 '120000:MSN8xPIWqy3rh1Esa/TbYQ==:ixsYVyb03sf5rbWAJBSjl6W8D+COanZT9fGXteK90yY=', 'ADMIN', NOW()),
('QA Lead', 'lead@testpilot.local',
 '120000:y85bzpJqrWreNqs+kw3TtQ==:K74QR43MYS8HUffzZeDSVxp5yEJLXbpocHb1DE/ywzA=', 'QA_LEAD', NOW()),
('Demo Tester', 'tester@testpilot.local',
 '120000:Q6zdJzD96GVDiITc73GvAQ==:M2sgGKVfmM+VbBHqSIBZxfjaLI0UstgNRxJJXbRd/aQ=', 'TESTER', NOW()),
('Demo Developer', 'dev@testpilot.local',
 '120000:H1K0u4dc0tA1Ygh1lvqwFw==:G15PTw/xT730ta55g66NNjXexHsIc4f6a173hBSVzEk=', 'DEVELOPER', NOW());

INSERT INTO projects (name, description, owner, status, created_at, updated_at) VALUES
('Food Delivery App', 'Java full-stack food ordering application - cart, orders and payments.', 'Hari Gowri Gari', 'Active', NOW(), NOW()),
('TechStore E-Commerce', 'React e-commerce website - search, filters, cart and wishlist.', 'Hari Gowri Gari', 'Active', NOW(), NOW()),
('TestPilot AI', 'AI-powered test management and bug tracking platform (this project).', 'Hari Gowri Gari', 'Active', NOW(), NOW());

INSERT INTO test_cases (title, module, priority, type, steps, expected_result, status, project_id, created_at, updated_at) VALUES
('Verify user can add item to cart', 'Cart', 'High', 'Smoke',
 '1. Open home page 2. Select a food item 3. Click Add to Cart',
 'Item is added and cart count increases by 1', 'Pass', 1, NOW(), NOW()),
('Verify checkout with empty cart shows validation', 'Checkout', 'High', 'Functional',
 '1. Open cart with no items 2. Click Checkout',
 'Validation message ''Your cart is empty'' is displayed', 'Fail', 1, NOW(), NOW()),
('Verify search returns matching products', 'Search', 'Medium', 'Regression',
 '1. Enter ''headphones'' in search 2. Press Enter',
 'Only headphone products are listed', 'Pass', 2, NOW(), NOW()),
('Verify login with invalid password shows error', 'Login', 'High', 'Sanity',
 '1. Enter valid email 2. Enter wrong password 3. Click Login',
 'Error message ''Invalid credentials'' is displayed', 'Blocked', 2, NOW(), NOW());

-- created_at spread out for the defect-ageing report; one Production defect
-- makes defect-leakage % meaningful.
INSERT INTO defects (title, description, module, severity, priority, status, reported_by, found_in_phase, test_case_id, created_at, updated_at) VALUES
('Checkout allowed with empty cart',
 'User can proceed to checkout even when the cart is empty. No validation message is shown.',
 'Checkout', 'Major', 'High', 'Open', 'Hari Gowri Gari', 'Testing', 2,
 DATE_SUB(NOW(), INTERVAL 2 DAY), NOW()),
('App crashes on placing order with expired session',
 'If the session expires during checkout, clicking Place Order crashes the page.',
 'Orders', 'Critical', 'High', 'Retest', 'Hari Gowri Gari', 'Production', NULL,
 DATE_SUB(NOW(), INTERVAL 1 DAY), NOW()),
('Login error message is not clear',
 'Wrong password shows a generic ''Error'' popup instead of ''Invalid credentials''.',
 'Login', 'Major', 'Medium', 'Assigned', 'Hari Gowri Gari', 'UAT', NULL,
 DATE_SUB(NOW(), INTERVAL 18 DAY), NOW());

INSERT INTO sprints (name, goal, start_date, end_date, status, created_at, updated_at) VALUES
('Sprint 1 - Core Test Management', 'Projects, test cases and defects CRUD with dashboard',
 DATE_SUB(CURDATE(), INTERVAL 21 DAY), DATE_SUB(CURDATE(), INTERVAL 8 DAY), 'COMPLETED', NOW(), NOW()),
('Sprint 2 - Auth, Board and Reports', 'JWT login with roles, agile board, audit trail and QA reports',
 DATE_SUB(CURDATE(), INTERVAL 7 DAY), DATE_ADD(CURDATE(), INTERVAL 7 DAY), 'ACTIVE', NOW(), NOW());

INSERT INTO stories (title, description, type, story_points, priority, assignee, status, sprint_id, project_id, created_at, updated_at) VALUES
('As a tester I can create and manage projects', 'Project CRUD with search and status filter',
 'STORY', 5, 'High', 'dev@testpilot.local', 'DONE', 1, 1, NOW(), NOW()),
('JWT login and role-based access', 'Register/login, PBKDF2 hashing, ADMIN/QA_LEAD delete rights',
 'STORY', 8, 'High', 'dev@testpilot.local', 'IN_REVIEW', 2, 1, NOW(), NOW()),
('Agile sprint board with drag-and-drop', 'TODO / IN_PROGRESS / IN_REVIEW / DONE columns',
 'STORY', 5, 'High', 'dev@testpilot.local', 'IN_PROGRESS', 2, 1, NOW(), NOW()),
('QA reports: pass rate, defect ageing, execution trend', 'Module pass rate and severity charts',
 'STORY', 5, 'Medium', 'tester@testpilot.local', 'IN_PROGRESS', 2, 1, NOW(), NOW()),
('AI test-case generator from requirement text', 'Spring AI with built-in fallback',
 'STORY', 5, 'Medium', 'lead@testpilot.local', 'TODO', 2, 1, NOW(), NOW()),
('Audit trail and activity feed', 'Who changed status and when',
 'TASK', 3, 'Medium', 'tester@testpilot.local', 'DONE', 2, 1, NOW(), NOW()),
('Checkout allowed with empty cart', 'Validation missing on empty-cart checkout',
 'BUG', 2, 'High', 'dev@testpilot.local', 'TODO', 2, 1, NOW(), NOW());

INSERT INTO test_executions (test_case_id, status, executed_by, executed_at, remarks) VALUES
(1, 'Pass', 'tester@testpilot.local', DATE_SUB(NOW(), INTERVAL 3 DAY), 'Smoke run'),
(2, 'Fail', 'tester@testpilot.local', DATE_SUB(NOW(), INTERVAL 2 DAY), 'Empty-cart validation missing'),
(3, 'Pass', 'tester@testpilot.local', DATE_SUB(NOW(), INTERVAL 1 DAY), 'Regression run'),
(1, 'Pass', 'tester@testpilot.local', NOW(), 'Retest after fix');

INSERT INTO audit_logs (entity_type, entity_id, action, old_value, new_value, changed_by, changed_at, details) VALUES
('PROJECT', 1, 'CREATED', NULL, 'Food Delivery App', 'lead@testpilot.local',
 DATE_SUB(NOW(), INTERVAL 6 DAY), 'Project ''Food Delivery App'' created'),
('TEST_CASE', 2, 'STATUS_CHANGED', 'Not Run', 'Fail', 'tester@testpilot.local',
 DATE_SUB(NOW(), INTERVAL 2 DAY), 'Test case executed: Fail'),
('DEFECT', 1, 'STATUS_CHANGED', 'New', 'Open', 'tester@testpilot.local',
 DATE_SUB(NOW(), INTERVAL 1 DAY), 'Defect moved New -> Open');

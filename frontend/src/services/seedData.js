// Demo seed data. Used when the Spring Boot backend is offline so the UI can
// still be demonstrated (clearly labelled "Demo mode" in the header).
// Dates are generated relative to "today" so defect ageing and the execution
// trend always look sensible whenever the demo is opened.

const DAY = 24 * 60 * 60 * 1000;
const daysAgo = (n) => new Date(Date.now() - n * DAY).toISOString();
const hoursAgo = (n) => new Date(Date.now() - n * 60 * 60 * 1000).toISOString();
const dateOnly = (iso) => iso.slice(0, 10);

// Demo accounts (also seeded by the backend). In offline demo mode these log
// in locally - see services/auth.js.
export const demoAccounts = [
  { id: 1, name: 'Demo Admin', email: 'admin@testpilot.local', password: 'Admin@123', role: 'ADMIN' },
  { id: 2, name: 'Demo QA Lead', email: 'lead@testpilot.local', password: 'Lead@123', role: 'QA_LEAD' },
  { id: 3, name: 'Demo Tester', email: 'tester@testpilot.local', password: 'Tester@123', role: 'TESTER' },
  { id: 4, name: 'Demo Developer', email: 'dev@testpilot.local', password: 'Dev@123', role: 'DEVELOPER' }
];

export const seedUsers = [
  ...demoAccounts.map(({ password, ...user }) => user),
  { id: 5, name: 'Hari Gowri Gari', role: 'TESTER' }
];

export const seedProjects = [
  { id: 1, name: 'Food Delivery App', description: 'Java full-stack food ordering application - cart, orders and payments.', owner: 'Hari Gowri Gari', status: 'Active' },
  { id: 2, name: 'TechStore E-Commerce', description: 'React e-commerce website - search, filters, cart and wishlist.', owner: 'Hari Gowri Gari', status: 'Active' },
  { id: 3, name: 'TestPilot AI', description: 'AI-powered test management and bug tracking platform (this project).', owner: 'Hari Gowri Gari', status: 'Active' }
];

export const seedTestCases = [
  { id: 1, title: 'Verify user can add item to cart', module: 'Cart', priority: 'High', type: 'Smoke', steps: '1. Open home page\n2. Select a food item\n3. Click Add to Cart', expectedResult: 'Item is added and cart count increases by 1', status: 'Pass', projectId: 1, projectName: 'Food Delivery App' },
  { id: 2, title: 'Verify checkout with empty cart shows validation', module: 'Checkout', priority: 'High', type: 'Functional', steps: '1. Open cart with no items\n2. Click Checkout', expectedResult: "Validation message 'Your cart is empty' is displayed", status: 'Fail', projectId: 1, projectName: 'Food Delivery App' },
  { id: 3, title: 'Verify search returns matching products', module: 'Search', priority: 'Medium', type: 'Regression', steps: "1. Enter 'headphones' in search\n2. Press Enter", expectedResult: 'Only headphone products are listed', status: 'Pass', projectId: 2, projectName: 'TechStore E-Commerce' },
  { id: 4, title: 'Verify price sorting low to high', module: 'Search', priority: 'Medium', type: 'Functional', steps: '1. Open product listing\n2. Sort by price low to high', expectedResult: 'Products are sorted in ascending price order', status: 'Pass', projectId: 2, projectName: 'TechStore E-Commerce' },
  { id: 5, title: 'Verify login with invalid password shows error', module: 'Login', priority: 'High', type: 'Sanity', steps: '1. Enter valid email\n2. Enter wrong password\n3. Click Login', expectedResult: "Error message 'Invalid credentials' is displayed", status: 'Blocked', projectId: 2, projectName: 'TechStore E-Commerce' },
  { id: 6, title: 'Verify wishlist add and remove', module: 'Wishlist', priority: 'Low', type: 'Regression', steps: '1. Click heart icon on a product\n2. Open wishlist\n3. Remove the item', expectedResult: 'Item appears in wishlist and is removed successfully', status: 'Not Run', projectId: 2, projectName: 'TechStore E-Commerce' },
  { id: 7, title: 'Verify order placement end to end', module: 'Orders', priority: 'High', type: 'Smoke', steps: '1. Add item to cart\n2. Checkout\n3. Confirm order', expectedResult: 'Order is placed and order id is generated', status: 'Pass', projectId: 1, projectName: 'Food Delivery App' },
  { id: 8, title: 'Verify AI chatbot answers QA questions', module: 'AI Chatbot', priority: 'Medium', type: 'Functional', steps: "1. Open Ask TestPilot AI\n2. Ask 'Explain bug life cycle'", expectedResult: 'Chatbot replies with the bug life cycle steps', status: 'Pass', projectId: 3, projectName: 'TestPilot AI' },
  { id: 9, title: 'Verify payment with valid card succeeds', module: 'Payments', priority: 'High', type: 'Smoke', steps: '1. Go to checkout\n2. Enter valid card details\n3. Click Pay', expectedResult: 'Payment succeeds and order confirmation is shown', status: 'Pass', projectId: 1, projectName: 'Food Delivery App' },
  { id: 10, title: 'Verify payment failure shows retry option', module: 'Payments', priority: 'High', type: 'Functional', steps: '1. Go to checkout\n2. Enter declined card\n3. Click Pay', expectedResult: 'Failure message with Retry button is displayed', status: 'Fail', projectId: 1, projectName: 'Food Delivery App' },
  { id: 11, title: 'Verify cart quantity update recalculates total', module: 'Cart', priority: 'Medium', type: 'Regression', steps: '1. Add item to cart\n2. Increase quantity to 3', expectedResult: 'Line total and grand total update correctly', status: 'Pass', projectId: 1, projectName: 'Food Delivery App' },
  { id: 12, title: 'Verify coupon code applies discount', module: 'Checkout', priority: 'Medium', type: 'Functional', steps: '1. Add item to cart\n2. Apply coupon SAVE10', expectedResult: '10% discount is applied to the total', status: 'Fail', projectId: 2, projectName: 'TechStore E-Commerce' },
  { id: 13, title: 'Verify user registration with duplicate email is rejected', module: 'Login', priority: 'High', type: 'Functional', steps: '1. Open register page\n2. Register with an existing email', expectedResult: "Validation 'Email already registered' is displayed", status: 'Pass', projectId: 3, projectName: 'TestPilot AI' },
  { id: 14, title: 'Verify profile address update is saved', module: 'Profile', priority: 'Low', type: 'Regression', steps: '1. Open profile\n2. Update address\n3. Save and reload', expectedResult: 'Updated address is persisted after reload', status: 'Not Run', projectId: 2, projectName: 'TechStore E-Commerce' },
  { id: 15, title: 'Verify defect status moves through bug life cycle', module: 'Defects', priority: 'High', type: 'Sanity', steps: '1. Raise a defect\n2. Move New -> Assigned -> Open -> Fixed -> Retest -> Closed', expectedResult: 'Each status change is saved and shown in the list', status: 'Pass', projectId: 3, projectName: 'TestPilot AI' },
  { id: 16, title: 'Verify reports page shows module pass rate', module: 'Reports', priority: 'Medium', type: 'Functional', steps: '1. Open Reports\n2. Check module-wise pass-rate bars', expectedResult: 'Pass rate per module matches executed test cases', status: 'Blocked', projectId: 3, projectName: 'TestPilot AI' }
];

// createdAt ages are spread out so the defect-ageing report has data in
// several buckets. foundIn / reopenedCount feed the leakage proxy metric.
export const seedDefects = [
  { id: 1, title: 'Checkout allowed with empty cart', description: 'User can proceed to checkout even when the cart is empty. No validation message is shown.', module: 'Checkout', severity: 'Major', priority: 'High', status: 'Open', reportedBy: 'Hari Gowri Gari', linkedTestCaseId: 2, linkedTestCaseTitle: 'Verify checkout with empty cart shows validation', createdAt: daysAgo(2), foundIn: 'Testing', reopenedCount: 0 },
  { id: 2, title: 'Cart count does not update after removing item', description: 'After removing an item, the header cart badge still shows the old count until page refresh.', module: 'Cart', severity: 'Minor', priority: 'Medium', status: 'Fixed', reportedBy: 'Hari Gowri Gari', linkedTestCaseId: 1, linkedTestCaseTitle: 'Verify user can add item to cart', createdAt: daysAgo(6), foundIn: 'Testing', reopenedCount: 0 },
  { id: 3, title: 'Search results include out-of-stock items without label', description: 'Out-of-stock products appear in search results with no indication to the user.', module: 'Search', severity: 'Minor', priority: 'Low', status: 'New', reportedBy: 'Demo Tester', linkedTestCaseId: null, linkedTestCaseTitle: null, createdAt: daysAgo(1), foundIn: 'Testing', reopenedCount: 0 },
  { id: 4, title: 'Login error message is not clear', description: "Wrong password shows a generic 'Error' popup instead of 'Invalid credentials'.", module: 'Login', severity: 'Major', priority: 'Medium', status: 'Assigned', reportedBy: 'Hari Gowri Gari', linkedTestCaseId: null, linkedTestCaseTitle: null, createdAt: daysAgo(9), foundIn: 'Testing', reopenedCount: 0 },
  { id: 5, title: 'App crashes on placing order with expired session', description: 'If the session expires during checkout, clicking Place Order crashes the page.', module: 'Orders', severity: 'Critical', priority: 'High', status: 'Retest', reportedBy: 'Hari Gowri Gari', linkedTestCaseId: null, linkedTestCaseTitle: null, createdAt: daysAgo(12), foundIn: 'Production', reopenedCount: 1 },
  { id: 6, title: 'Coupon discount applied twice on double click', description: 'Double-clicking Apply Coupon applies the discount two times and reduces the total below the item price.', module: 'Checkout', severity: 'Critical', priority: 'High', status: 'Open', reportedBy: 'Demo QA Lead', linkedTestCaseId: 12, linkedTestCaseTitle: 'Verify coupon code applies discount', createdAt: daysAgo(4), foundIn: 'Testing', reopenedCount: 0 },
  { id: 7, title: 'Payment retry button does nothing after failure', description: 'After a declined payment, clicking Retry shows no spinner and no new payment attempt is made.', module: 'Payments', severity: 'Major', priority: 'High', status: 'Reopened', reportedBy: 'Hari Gowri Gari', linkedTestCaseId: 10, linkedTestCaseTitle: 'Verify payment failure shows retry option', createdAt: daysAgo(18), foundIn: 'Testing', reopenedCount: 2 },
  { id: 8, title: 'Wishlist heart icon misaligned on mobile', description: 'On small screens the wishlist heart icon overlaps the product price.', module: 'Wishlist', severity: 'Trivial', priority: 'Low', status: 'Closed', reportedBy: 'Demo Tester', linkedTestCaseId: null, linkedTestCaseTitle: null, createdAt: daysAgo(25), foundIn: 'Testing', reopenedCount: 0 },
  { id: 9, title: 'Order confirmation email delayed by one hour', description: 'Confirmation email arrives about 60 minutes after order placement instead of immediately.', module: 'Orders', severity: 'Minor', priority: 'Medium', status: 'Open', reportedBy: 'Demo QA Lead', linkedTestCaseId: null, linkedTestCaseTitle: null, createdAt: daysAgo(33), foundIn: 'Production', reopenedCount: 0 },
  { id: 10, title: 'Spelling mistake in reports empty-state message', description: "Reports page shows 'No recrods found' instead of 'No records found'.", module: 'Reports', severity: 'Trivial', priority: 'Low', status: 'Closed', reportedBy: 'Hari Gowri Gari', linkedTestCaseId: null, linkedTestCaseTitle: null, createdAt: daysAgo(40), foundIn: 'Testing', reopenedCount: 0 }
];

export const seedSprints = [
  { id: 1, name: 'Sprint 1 - Core QA Flows', goal: 'Stabilise cart, checkout and defect life cycle flows.', startDate: dateOnly(daysAgo(9)), endDate: dateOnly(daysAgo(-4)), status: 'Active', projectId: 3 },
  { id: 2, name: 'Sprint 2 - Reports & AI', goal: 'Reports dashboard, AI insights and activity audit trail.', startDate: dateOnly(daysAgo(-6)), endDate: dateOnly(daysAgo(-19)), status: 'Planned', projectId: 3 }
];

export const seedStories = [
  { id: 1, title: 'As a tester, I can raise a defect linked to a test case', description: 'Defect form has a linked test case selector and shows the link in the list.', type: 'Story', storyPoints: 5, priority: 'High', assignee: 'Hari Gowri Gari', status: 'DONE', sprintId: 1, projectId: 3 },
  { id: 2, title: 'Fix empty-cart checkout validation', description: 'Block checkout when the cart is empty and show a clear validation message.', type: 'Bug', storyPoints: 3, priority: 'High', assignee: 'Demo Developer', status: 'IN_PROGRESS', sprintId: 1, projectId: 1 },
  { id: 3, title: 'Selenium smoke suite for login and cart', description: 'Automate login + add-to-cart smoke checks with Selenium WebDriver and TestNG (POM).', type: 'Task', storyPoints: 8, priority: 'High', assignee: 'Hari Gowri Gari', status: 'IN_REVIEW', sprintId: 1, projectId: 1 },
  { id: 4, title: 'As a QA lead, I can filter defects by severity', description: 'Severity filter on the defects page with counts per severity.', type: 'Story', storyPoints: 3, priority: 'Medium', assignee: 'Demo Tester', status: 'DONE', sprintId: 1, projectId: 3 },
  { id: 5, title: 'Coupon double-apply guard', description: 'Disable Apply button after first click and validate coupon server-side.', type: 'Bug', storyPoints: 5, priority: 'High', assignee: 'Demo Developer', status: 'TODO', sprintId: 1, projectId: 2 },
  { id: 6, title: 'Manual regression checklist for release 1.0', description: 'Document smoke, sanity and regression checklists in the manual-testing folder.', type: 'Task', storyPoints: 2, priority: 'Medium', assignee: 'Hari Gowri Gari', status: 'DONE', sprintId: 1, projectId: 3 },
  { id: 7, title: 'As a QA lead, I can export a reports CSV', description: 'Export module pass rate, severity distribution and defect ageing as CSV.', type: 'Story', storyPoints: 5, priority: 'Medium', assignee: 'Demo QA Lead', status: 'TODO', sprintId: 2, projectId: 3 },
  { id: 8, title: 'AI duplicate-defect checker', description: 'Warn when a new defect looks similar to an existing one (Jaccard similarity).', type: 'Story', storyPoints: 8, priority: 'High', assignee: 'Hari Gowri Gari', status: 'TODO', sprintId: 2, projectId: 3 },
  { id: 9, title: 'Activity audit trail page', description: 'Show who changed what and when, filterable by entity type.', type: 'Task', storyPoints: 5, priority: 'Medium', assignee: 'Demo Developer', status: 'IN_PROGRESS', sprintId: 2, projectId: 3 },
  { id: 10, title: 'Fix payment retry after declined card', description: 'Retry button must start a fresh payment attempt with a loading state.', type: 'Bug', storyPoints: 5, priority: 'High', assignee: 'Demo Developer', status: 'TODO', sprintId: 2, projectId: 1 }
];

// Audit / activity entries: who changed what, when.
export const seedAuditEntries = [
  { id: 1, entityType: 'Defect', entityId: 6, action: 'CREATED', actor: 'Demo QA Lead', details: 'Raised defect "Coupon discount applied twice on double click" (Critical)', createdAt: hoursAgo(5) },
  { id: 2, entityType: 'Story', entityId: 2, action: 'MOVED', actor: 'Demo Developer', details: 'Moved story "Fix empty-cart checkout validation" to IN_PROGRESS', createdAt: hoursAgo(8) },
  { id: 3, entityType: 'TestCase', entityId: 2, action: 'UPDATED', actor: 'Hari Gowri Gari', details: 'Marked test case "Verify checkout with empty cart shows validation" as Fail', createdAt: hoursAgo(12) },
  { id: 4, entityType: 'Defect', entityId: 7, action: 'STATUS_CHANGED', actor: 'Hari Gowri Gari', details: 'Reopened defect "Payment retry button does nothing after failure" after retest failed', createdAt: daysAgo(1) },
  { id: 5, entityType: 'Story', entityId: 3, action: 'MOVED', actor: 'Hari Gowri Gari', details: 'Moved story "Selenium smoke suite for login and cart" to IN_REVIEW', createdAt: daysAgo(1) },
  { id: 6, entityType: 'Sprint', entityId: 1, action: 'CREATED', actor: 'Demo QA Lead', details: 'Created Sprint 1 - Core QA Flows', createdAt: daysAgo(9) },
  { id: 7, entityType: 'Project', entityId: 3, action: 'CREATED', actor: 'Demo Admin', details: 'Created project "TestPilot AI"', createdAt: daysAgo(14) },
  { id: 8, entityType: 'Defect', entityId: 8, action: 'STATUS_CHANGED', actor: 'Demo Tester', details: 'Closed defect "Wishlist heart icon misaligned on mobile" after retest passed', createdAt: daysAgo(3) },
  { id: 9, entityType: 'TestCase', entityId: 9, action: 'CREATED', actor: 'Demo Tester', details: 'Added test case "Verify payment with valid card succeeds"', createdAt: daysAgo(4) },
  { id: 10, entityType: 'Story', entityId: 1, action: 'MOVED', actor: 'Hari Gowri Gari', details: 'Moved story "As a tester, I can raise a defect linked to a test case" to DONE', createdAt: daysAgo(2) }
];
export const seedActivity = seedAuditEntries;

// Last 14 days of test execution for the trend chart (demo mode).
const trendPattern = [
  [6, 5, 1], [8, 6, 2], [5, 5, 0], [9, 7, 2], [7, 4, 3], [4, 3, 1], [3, 3, 0],
  [10, 8, 2], [11, 9, 2], [8, 6, 2], [12, 10, 2], [9, 7, 2], [13, 11, 2], [10, 8, 2]
];
export const seedExecutionHistory = trendPattern.map(([executed, passed, failed], i) => ({
  date: dateOnly(daysAgo(13 - i)),
  executed,
  passed,
  failed
}));

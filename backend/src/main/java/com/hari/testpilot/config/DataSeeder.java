package com.hari.testpilot.config;

import com.hari.testpilot.entity.AuditLog;
import com.hari.testpilot.entity.Defect;
import com.hari.testpilot.entity.Project;
import com.hari.testpilot.entity.Role;
import com.hari.testpilot.entity.Sprint;
import com.hari.testpilot.entity.Story;
import com.hari.testpilot.entity.TestCase;
import com.hari.testpilot.entity.TestExecution;
import com.hari.testpilot.entity.User;
import com.hari.testpilot.repository.AuditLogRepository;
import com.hari.testpilot.repository.DefectRepository;
import com.hari.testpilot.repository.ProjectRepository;
import com.hari.testpilot.repository.SprintRepository;
import com.hari.testpilot.repository.StoryRepository;
import com.hari.testpilot.repository.TestCaseRepository;
import com.hari.testpilot.repository.TestExecutionRepository;
import com.hari.testpilot.repository.UserRepository;
import com.hari.testpilot.security.PasswordHasher;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Inserts demo data the first time the app runs (only when tables are empty),
 * so the dashboard, board and reports look alive immediately.
 * Safe to run repeatedly - each section checks before inserting.
 *
 * Demo accounts (passwords are PBKDF2-hashed at runtime, never stored plain):
 *   admin@testpilot.local  / Admin@123   (ADMIN)
 *   lead@testpilot.local   / Lead@123    (QA_LEAD)
 *   tester@testpilot.local / Tester@123  (TESTER)
 *   dev@testpilot.local    / Dev@123     (DEVELOPER)
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final ProjectRepository projects;
    private final TestCaseRepository testCases;
    private final DefectRepository defects;
    private final UserRepository users;
    private final SprintRepository sprints;
    private final StoryRepository stories;
    private final TestExecutionRepository executions;
    private final AuditLogRepository auditLogs;
    private final PasswordHasher passwordHasher;

    public DataSeeder(ProjectRepository projects, TestCaseRepository testCases,
                      DefectRepository defects, UserRepository users,
                      SprintRepository sprints, StoryRepository stories,
                      TestExecutionRepository executions, AuditLogRepository auditLogs,
                      PasswordHasher passwordHasher) {
        this.projects = projects;
        this.testCases = testCases;
        this.defects = defects;
        this.users = users;
        this.sprints = sprints;
        this.stories = stories;
        this.executions = executions;
        this.auditLogs = auditLogs;
        this.passwordHasher = passwordHasher;
    }

    @Override
    public void run(String... args) {
        seedUsers();
        List<TestCase> seededCases = seedCoreData();
        seedSprintsAndStories();
        seedExecutionHistory(seededCases);
        seedAuditTrail();
    }

    // ------------------------------------------------------------------
    private void seedUsers() {
        createUserIfAbsent("Demo Admin", "admin@testpilot.local", "Admin@123", Role.ADMIN);
        createUserIfAbsent("QA Lead", "lead@testpilot.local", "Lead@123", Role.QA_LEAD);
        createUserIfAbsent("Demo Tester", "tester@testpilot.local", "Tester@123", Role.TESTER);
        createUserIfAbsent("Demo Developer", "dev@testpilot.local", "Dev@123", Role.DEVELOPER);
    }

    private void createUserIfAbsent(String name, String email, String password, Role role) {
        if (!users.existsByEmailIgnoreCase(email)) {
            users.save(new User(name, email, passwordHasher.hash(password), role));
        }
    }

    // ------------------------------------------------------------------
    private List<TestCase> seedCoreData() {
        if (projects.count() > 0) {
            return testCases.findAll();
        }
        Project food = projects.save(new Project("Food Delivery App",
                "Java full-stack food ordering application - cart, orders and payments.",
                "Hari Gowri Gari", "Active"));
        Project store = projects.save(new Project("TechStore E-Commerce",
                "React e-commerce website - search, filters, cart and wishlist.",
                "Hari Gowri Gari", "Active"));
        projects.save(new Project("TestPilot AI",
                "AI-powered test management and bug tracking platform (this project).",
                "Hari Gowri Gari", "Active"));

        List<TestCase> cases = new ArrayList<>();
        TestCase tc1 = saveCase("Verify user can add item to cart", "Cart", "High", "Smoke",
                "1. Open home page\n2. Select a food item\n3. Click Add to Cart",
                "Item is added and cart count increases by 1", "Pass", food);
        TestCase tc2 = saveCase("Verify checkout with empty cart shows validation", "Checkout", "High", "Functional",
                "1. Open cart with no items\n2. Click Checkout",
                "Validation message 'Your cart is empty' is displayed", "Fail", food);
        cases.add(tc1);
        cases.add(tc2);
        cases.add(saveCase("Verify search returns matching products", "Search", "Medium", "Regression",
                "1. Enter 'headphones' in search\n2. Press Enter",
                "Only headphone products are listed", "Pass", store));
        cases.add(saveCase("Verify price sorting low to high", "Search", "Medium", "Functional",
                "1. Open product listing\n2. Sort by price low to high",
                "Products are sorted in ascending price order", "Pass", store));
        cases.add(saveCase("Verify login with invalid password shows error", "Login", "High", "Sanity",
                "1. Enter valid email\n2. Enter wrong password\n3. Click Login",
                "Error message 'Invalid credentials' is displayed", "Blocked", store));
        cases.add(saveCase("Verify wishlist add and remove", "Wishlist", "Low", "Regression",
                "1. Click heart icon on a product\n2. Open wishlist\n3. Remove the item",
                "Item appears in wishlist and is removed successfully", "Not Run", store));
        cases.add(saveCase("Verify order placement end to end", "Orders", "High", "Smoke",
                "1. Add item to cart\n2. Checkout\n3. Confirm order",
                "Order is placed and order id is generated", "Pass", food));
        cases.add(saveCase("Verify AI chatbot answers QA questions", "AI Chatbot", "Medium", "Functional",
                "1. Open Ask TestPilot AI\n2. Ask 'Explain bug life cycle'",
                "Chatbot replies with the bug life cycle steps", "Pass", null));

        // Defect createdAt values are spread out so the ageing report has
        // entries in every bucket; one defect is marked found in Production
        // so defect-leakage % is meaningful.
        saveDefect("Checkout allowed with empty cart",
                "User can proceed to checkout even when the cart is empty. No validation message is shown.",
                "Checkout", "Major", "High", "Open", "Testing", 2, tc2);
        saveDefect("Cart count does not update after removing item",
                "After removing an item, the header cart badge still shows the old count until page refresh.",
                "Cart", "Minor", "Medium", "Fixed", "Testing", 5, tc1);
        saveDefect("Search results include out-of-stock items without label",
                "Out-of-stock products appear in search results with no indication to the user.",
                "Search", "Minor", "Low", "New", "Testing", 10, null);
        saveDefect("Login error message is not clear",
                "Wrong password shows a generic 'Error' popup instead of 'Invalid credentials'.",
                "Login", "Major", "Medium", "Assigned", "UAT", 18, null);
        saveDefect("App crashes on placing order with expired session",
                "If the session expires during checkout, clicking Place Order crashes the page.",
                "Orders", "Critical", "High", "Retest", "Production", 1, null);
        saveDefect("Order total rounds off incorrectly for discount coupons",
                "Applying a 10% coupon shows total rounded down by 1 rupee on some amounts.",
                "Orders", "Major", "Medium", "Reopened", "Testing", 6, null);
        return cases;
    }

    // ------------------------------------------------------------------
    private void seedSprintsAndStories() {
        if (sprints.count() > 0) return;
        Long projectId = projects.findAll().stream().findFirst()
                .map(Project::getId).orElse(null);
        LocalDate today = LocalDate.now();

        Sprint sprint1 = new Sprint();
        sprint1.setName("Sprint 1 - Core Test Management");
        sprint1.setGoal("Projects, test cases and defects CRUD with dashboard");
        sprint1.setStartDate(today.minusDays(21));
        sprint1.setEndDate(today.minusDays(8));
        sprint1.setStatus(Sprint.Status.COMPLETED);
        sprint1 = sprints.save(sprint1);

        Sprint sprint2 = new Sprint();
        sprint2.setName("Sprint 2 - Auth, Board and Reports");
        sprint2.setGoal("JWT login with roles, agile board, audit trail and QA reports");
        sprint2.setStartDate(today.minusDays(7));
        sprint2.setEndDate(today.plusDays(7));
        sprint2.setStatus(Sprint.Status.ACTIVE);
        sprint2 = sprints.save(sprint2);

        // Sprint 1 (completed)
        saveStory("As a tester I can create and manage projects",
                "Project CRUD with search and status filter", Story.Type.STORY, 5,
                "High", "dev@testpilot.local", Story.Status.DONE, sprint1.getId(), projectId);
        saveStory("As a tester I can write test cases with steps and expected result",
                "Test case module with module/priority/type", Story.Type.STORY, 8,
                "High", "tester@testpilot.local", Story.Status.DONE, sprint1.getId(), projectId);
        saveStory("Bug life cycle statuses for defects",
                "New -> Assigned -> Open -> Fixed -> Retest -> Closed/Reopened",
                Story.Type.TASK, 3, "Medium", "lead@testpilot.local",
                Story.Status.DONE, sprint1.getId(), projectId);

        // Sprint 2 (active) - spread across all board columns
        saveStory("JWT login and role-based access",
                "Register/login, PBKDF2 hashing, ADMIN/QA_LEAD delete rights",
                Story.Type.STORY, 8, "High", "dev@testpilot.local",
                Story.Status.IN_REVIEW, sprint2.getId(), projectId);
        saveStory("Agile sprint board with drag-and-drop",
                "TODO / IN_PROGRESS / IN_REVIEW / DONE columns with story points",
                Story.Type.STORY, 5, "High", "dev@testpilot.local",
                Story.Status.IN_PROGRESS, sprint2.getId(), projectId);
        saveStory("QA reports: pass rate, defect ageing, execution trend",
                "Charts for module pass rate and severity distribution",
                Story.Type.STORY, 5, "Medium", "tester@testpilot.local",
                Story.Status.IN_PROGRESS, sprint2.getId(), projectId);
        saveStory("AI test-case generator from requirement text",
                "Spring AI with built-in fallback, negative and boundary cases",
                Story.Type.STORY, 5, "Medium", "lead@testpilot.local",
                Story.Status.TODO, sprint2.getId(), projectId);
        saveStory("Audit trail and activity feed",
                "Record who changed test case/defect/story status and when",
                Story.Type.TASK, 3, "Medium", "tester@testpilot.local",
                Story.Status.DONE, sprint2.getId(), projectId);
        saveStory("Checkout allowed with empty cart",
                "Linked defect: validation missing on empty-cart checkout",
                Story.Type.BUG, 2, "High", "dev@testpilot.local",
                Story.Status.TODO, sprint2.getId(), projectId);
        saveStory("Global search across projects, cases, defects, stories",
                "Single search box, top 10 results per module",
                Story.Type.TASK, 3, "Low", "tester@testpilot.local",
                Story.Status.TODO, sprint2.getId(), projectId);
        saveStory("Pagination and sorting on all list pages",
                "page/size/sortBy/direction on every list endpoint",
                Story.Type.TASK, 2, "Low", "dev@testpilot.local",
                Story.Status.DONE, sprint2.getId(), projectId);
    }

    // ------------------------------------------------------------------
    /** Deterministic 14-day execution history so the trend chart has data. */
    private void seedExecutionHistory(List<TestCase> cases) {
        if (executions.count() > 0 || cases.isEmpty()) return;
        String[] pattern = {"Pass", "Pass", "Fail", "Pass", "Blocked",
                "Pass", "Pass", "Pass", "Fail", "Pass"};
        int index = 0;
        for (int daysAgo = 13; daysAgo >= 0; daysAgo--) {
            int runsThatDay = 2 + (13 - daysAgo) % 3; // 2-4 executions per day
            for (int run = 0; run < runsThatDay; run++) {
                TestCase testCase = cases.get(index % cases.size());
                String status = pattern[index % pattern.length];
                TestExecution execution = new TestExecution(testCase.getId(), status,
                        "tester@testpilot.local",
                        "Seeded execution history for trend report");
                execution.setExecutedAt(LocalDateTime.now()
                        .minusDays(daysAgo).withHour(10 + run).withMinute(15));
                executions.save(execution);
                index++;
            }
        }
    }

    // ------------------------------------------------------------------
    private void seedAuditTrail() {
        if (auditLogs.count() > 0) return;
        List<Project> allProjects = projects.findAll();
        List<Defect> allDefects = defects.findAll();
        List<TestCase> allCases = testCases.findAll();
        if (!allProjects.isEmpty()) {
            Project p = allProjects.get(0);
            saveAudit("PROJECT", p.getId(), "CREATED", null, p.getName(),
                    "lead@testpilot.local", "Project '" + p.getName() + "' created", 6);
        }
        if (allCases.size() > 1) {
            TestCase tc = allCases.get(1);
            saveAudit("TEST_CASE", tc.getId(), "STATUS_CHANGED", "Not Run", tc.getStatus(),
                    "tester@testpilot.local",
                    "Test case '" + tc.getTitle() + "' executed: " + tc.getStatus(), 2);
        }
        if (!allDefects.isEmpty()) {
            Defect d = allDefects.get(0);
            saveAudit("DEFECT", d.getId(), "STATUS_CHANGED", "New", d.getStatus(),
                    "tester@testpilot.local",
                    "Defect '" + d.getTitle() + "' moved New -> " + d.getStatus(), 1);
        }
        stories.findAll().stream().findFirst().ifPresent(story ->
                saveAudit("STORY", story.getId(), "MOVED", "TODO", story.getStatus().name(),
                        "dev@testpilot.local",
                        "Story '" + story.getTitle() + "' moved TODO -> "
                                + story.getStatus().name(), 0));
    }

    private void saveAudit(String entityType, Long entityId, String action, String oldValue,
                           String newValue, String changedBy, String details, int daysAgo) {
        AuditLog log = new AuditLog(entityType, entityId, action, oldValue, newValue,
                changedBy, details);
        log.setChangedAt(LocalDateTime.now().minusDays(daysAgo));
        auditLogs.save(log);
    }

    // ------------------------------------------------------------------
    private TestCase saveCase(String title, String module, String priority, String type,
                              String steps, String expected, String status, Project project) {
        TestCase t = new TestCase();
        t.setTitle(title); t.setModule(module); t.setPriority(priority); t.setType(type);
        t.setSteps(steps); t.setExpectedResult(expected); t.setStatus(status); t.setProject(project);
        return testCases.save(t);
    }

    private void saveDefect(String title, String description, String module, String severity,
                            String priority, String status, String foundInPhase,
                            int createdDaysAgo, TestCase linked) {
        Defect d = new Defect();
        d.setTitle(title); d.setDescription(description); d.setModule(module);
        d.setSeverity(severity); d.setPriority(priority); d.setStatus(status);
        d.setFoundInPhase(foundInPhase);
        d.setCreatedAt(LocalDateTime.now().minusDays(createdDaysAgo));
        d.setUpdatedAt(LocalDateTime.now().minusDays(Math.max(0, createdDaysAgo - 1)));
        d.setReportedBy("Hari Gowri Gari"); d.setLinkedTestCase(linked);
        defects.save(d);
    }

    private void saveStory(String title, String description, Story.Type type, int points,
                           String priority, String assignee, Story.Status status,
                           Long sprintId, Long projectId) {
        Story s = new Story();
        s.setTitle(title); s.setDescription(description); s.setType(type);
        s.setStoryPoints(points); s.setPriority(priority); s.setAssignee(assignee);
        s.setStatus(status); s.setSprintId(sprintId); s.setProjectId(projectId);
        stories.save(s);
    }
}

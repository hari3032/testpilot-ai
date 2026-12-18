package com.hari.testpilot.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hari.testpilot.dto.AiInsightDto;
import com.hari.testpilot.entity.Defect;
import com.hari.testpilot.entity.Sprint;
import com.hari.testpilot.entity.Story;
import com.hari.testpilot.entity.TestCase;
import com.hari.testpilot.exception.ResourceNotFoundException;
import com.hari.testpilot.repository.DefectRepository;
import com.hari.testpilot.repository.SprintRepository;
import com.hari.testpilot.repository.StoryRepository;
import com.hari.testpilot.repository.TestCaseRepository;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * AI insights: test-case generation, duplicate-defect detection, severity
 * suggestion, risky-module analysis and sprint-risk analysis.
 *
 * When OPENAI_API_KEY is configured, generation/severity/sprint-summary use a
 * real model through Spring AI. Otherwise (or if the AI call/parse fails) a
 * deterministic built-in fallback answers from the requirement text and the
 * live database, so the demo always works. Every response carries
 * mode = "spring-ai" or "built-in-fallback" so the UI can label it honestly.
 */
@Service
@Transactional(readOnly = true)
public class AiInsightService {

    private final ObjectProvider<ChatClient.Builder> chatClientBuilder;
    private final String apiKey;
    private final DefectRepository defects;
    private final TestCaseRepository testCases;
    private final StoryRepository stories;
    private final SprintRepository sprints;
    private final ObjectMapper mapper = new ObjectMapper();

    public AiInsightService(ObjectProvider<ChatClient.Builder> chatClientBuilder,
                            @Value("${spring.ai.openai.api-key:}") String apiKey,
                            DefectRepository defects, TestCaseRepository testCases,
                            StoryRepository stories, SprintRepository sprints) {
        this.chatClientBuilder = chatClientBuilder;
        this.apiKey = apiKey;
        this.defects = defects;
        this.testCases = testCases;
        this.stories = stories;
        this.sprints = sprints;
    }

    // ------------------------------------------------------------------
    // 1. Generate test cases from a requirement
    // ------------------------------------------------------------------
    public AiInsightDto.GenerateResponse generateTestCases(String requirement) {
        if (isRealKeyConfigured()) {
            try {
                String reply = askAi("""
                        You are a QA engineer. Generate exactly 8 test cases for the requirement below.
                        Reply with ONLY a JSON array, no markdown. Each item:
                        {"title":"...","type":"Functional|Smoke|Sanity|Regression","priority":"High|Medium|Low","steps":"1. ... 2. ...","expectedResult":"..."}
                        Include positive, negative and boundary cases.
                        Requirement: """ + requirement);
                List<AiInsightDto.GeneratedTestCase> parsed = parseGenerated(reply);
                if (parsed.size() >= 4) {
                    return new AiInsightDto.GenerateResponse("spring-ai", parsed);
                }
            } catch (Exception ex) {
                System.out.println("Spring AI generate failed, using fallback: " + ex.getMessage());
            }
        }
        return new AiInsightDto.GenerateResponse("built-in-fallback",
                fallbackGenerate(requirement));
    }

    /** Template-based generation driven by keywords in the requirement. */
    private List<AiInsightDto.GeneratedTestCase> fallbackGenerate(String requirement) {
        String feature = summariseRequirement(requirement);
        String lower = requirement.toLowerCase(Locale.ROOT);
        List<AiInsightDto.GeneratedTestCase> cases = new ArrayList<>();

        cases.add(new AiInsightDto.GeneratedTestCase(
                "Verify " + feature + " works with valid input (happy path)",
                "Smoke", "High",
                "1. Open the feature\n2. Enter valid data as per requirement\n3. Submit/confirm",
                "Action succeeds and a clear success message is shown"));
        cases.add(new AiInsightDto.GeneratedTestCase(
                "Verify " + feature + " with empty mandatory fields",
                "Functional", "High",
                "1. Open the feature\n2. Leave mandatory fields empty\n3. Submit",
                "Validation messages are shown and submission is blocked"));
        cases.add(new AiInsightDto.GeneratedTestCase(
                "Verify " + feature + " rejects invalid input (negative)",
                "Functional", "High",
                "1. Open the feature\n2. Enter invalid data (special characters, wrong format)\n3. Submit",
                "Input is rejected gracefully with a meaningful error, no crash"));
        cases.add(new AiInsightDto.GeneratedTestCase(
                "Verify boundary values for " + feature,
                "Functional", "Medium",
                "1. Enter minimum allowed value and submit\n2. Enter maximum allowed value and submit\n3. Enter one above maximum and submit",
                "Min/max are accepted; above-maximum is rejected with validation message"));
        cases.add(new AiInsightDto.GeneratedTestCase(
                "Verify duplicate submission is prevented for " + feature,
                "Regression", "Medium",
                "1. Perform the action\n2. Click submit/confirm again quickly (double click)",
                "Only one record/action is created, no duplicates"));
        cases.add(new AiInsightDto.GeneratedTestCase(
                "Verify data saved by " + feature + " is displayed correctly",
                "Regression", "Medium",
                "1. Complete the action with valid data\n2. Navigate away and come back / refresh",
                "Saved data is shown correctly and consistently"));

        if (containsAny(lower, "login", "password", "sign in", "authentication", "otp")) {
            cases.add(new AiInsightDto.GeneratedTestCase(
                    "Verify login fails with wrong password and shows clear error",
                    "Sanity", "High",
                    "1. Enter valid email\n2. Enter wrong password\n3. Click Login",
                    "'Invalid credentials' error is shown and user stays on login page"));
            cases.add(new AiInsightDto.GeneratedTestCase(
                    "Verify session expiry redirects user to login",
                    "Functional", "Medium",
                    "1. Log in\n2. Wait for session to expire (or clear session)\n3. Perform an action",
                    "User is redirected to login without losing context or crashing"));
        }
        if (containsAny(lower, "cart", "checkout", "payment", "order", "price", "amount")) {
            cases.add(new AiInsightDto.GeneratedTestCase(
                    "Verify total amount calculation including quantity changes",
                    "Functional", "High",
                    "1. Add items with known prices\n2. Change quantities\n3. Check total",
                    "Total updates correctly for every quantity change"));
            cases.add(new AiInsightDto.GeneratedTestCase(
                    "Verify checkout is blocked when cart is empty / amount is zero",
                    "Functional", "High",
                    "1. Empty the cart\n2. Try to checkout/pay",
                    "Checkout is blocked with a validation message"));
        }
        if (containsAny(lower, "search", "filter", "sort")) {
            cases.add(new AiInsightDto.GeneratedTestCase(
                    "Verify search with no matching results shows empty-state message",
                    "Functional", "Medium",
                    "1. Search for a term with no matches\n2. Observe results area",
                    "'No results found' message is shown, page does not break"));
        }
        cases.add(new AiInsightDto.GeneratedTestCase(
                "Verify " + feature + " UI labels, alignment and responsiveness",
                "Functional", "Low",
                "1. Open the feature on desktop size\n2. Resize to mobile size\n3. Check labels and buttons",
                "All labels are clear, layout is aligned and responsive"));
        return cases;
    }

    private String summariseRequirement(String requirement) {
        String text = requirement == null ? "" : requirement.trim()
                .replaceAll("\\s+", " ").replaceAll("[?.!]+$", "");
        if (text.isBlank()) return "the feature";
        String lower = text.toLowerCase(Locale.ROOT);
        for (String prefix : List.of("user should be able to ", "users should be able to ",
                "the system should ", "system should ", "as a user i want to ",
                "as a user, i want to ", "i want to ", "allow user to ", "allow users to ")) {
            if (lower.startsWith(prefix)) {
                text = text.substring(prefix.length());
                break;
            }
        }
        if (text.length() > 70) text = text.substring(0, 70).trim() + "...";
        return text.isEmpty() ? "the feature" : text;
    }

    // ------------------------------------------------------------------
    // 2. Duplicate defect check (token-overlap / Jaccard similarity)
    // ------------------------------------------------------------------
    public AiInsightDto.DuplicateResponse duplicateCheck(String title, String description) {
        Set<String> inputTokens = tokenise(title + " " + (description == null ? "" : description));
        List<AiInsightDto.DuplicateMatch> matches = new ArrayList<>();
        for (Defect defect : defects.findAll()) {
            Set<String> defectTokens = tokenise(defect.getTitle() + " "
                    + (defect.getDescription() == null ? "" : defect.getDescription()));
            double similarity = jaccard(inputTokens, defectTokens);
            if (similarity >= 0.25) {
                matches.add(new AiInsightDto.DuplicateMatch(
                        defect.getId(), defect.getTitle(),
                        Math.round(similarity * 100.0) / 100.0));
            }
        }
        matches.sort(Comparator.comparingDouble(
                AiInsightDto.DuplicateMatch::similarity).reversed());
        // Similarity is computed from live data, so this is honestly the fallback path.
        return new AiInsightDto.DuplicateResponse("built-in-fallback",
                matches.stream().limit(5).toList());
    }

    private Set<String> tokenise(String text) {
        Set<String> stopWords = Set.of("the", "a", "an", "is", "are", "to", "of", "in", "on",
                "when", "with", "and", "or", "not", "after", "before", "user", "page");
        Set<String> tokens = new HashSet<>();
        for (String word : text.toLowerCase(Locale.ROOT).split("[^a-z0-9]+")) {
            if (word.length() > 2 && !stopWords.contains(word)) tokens.add(word);
        }
        return tokens;
    }

    private double jaccard(Set<String> a, Set<String> b) {
        if (a.isEmpty() || b.isEmpty()) return 0.0;
        Set<String> intersection = new HashSet<>(a);
        intersection.retainAll(b);
        Set<String> union = new HashSet<>(a);
        union.addAll(b);
        return (double) intersection.size() / union.size();
    }

    // ------------------------------------------------------------------
    // 3. Severity / priority suggestion
    // ------------------------------------------------------------------
    public AiInsightDto.SeverityResponse suggestSeverity(String title, String description) {
        if (isRealKeyConfigured()) {
            try {
                String reply = askAi("""
                        You are a QA lead. Suggest defect severity and priority.
                        Reply with ONLY JSON: {"severity":"Critical|Major|Minor|Trivial","priority":"High|Medium|Low","reason":"one short sentence"}
                        Title: %s
                        Description: %s""".formatted(title, description == null ? "" : description));
                JsonNode node = mapper.readTree(extractJson(reply));
                String severity = node.path("severity").asText("");
                String priority = node.path("priority").asText("");
                if (List.of("Critical", "Major", "Minor", "Trivial").contains(severity)
                        && List.of("High", "Medium", "Low").contains(priority)) {
                    return new AiInsightDto.SeverityResponse("spring-ai", severity, priority,
                            node.path("reason").asText("Suggested by AI model"));
                }
            } catch (Exception ex) {
                System.out.println("Spring AI severity failed, using fallback: " + ex.getMessage());
            }
        }
        return fallbackSeverity(title, description);
    }

    private AiInsightDto.SeverityResponse fallbackSeverity(String title, String description) {
        String text = (title + " " + (description == null ? "" : description))
                .toLowerCase(Locale.ROOT);
        if (containsAny(text, "crash", "data loss", "payment fail", "cannot login",
                "can't login", "login broken", "security", "server error", "500",
                "blank page", "app not opening", "money deducted")) {
            return new AiInsightDto.SeverityResponse("built-in-fallback", "Critical", "High",
                    "Crash / data-loss / payment / login-blocking keywords detected - "
                            + "core flow is broken with no workaround.");
        }
        if (containsAny(text, "not working", "fails", "error", "wrong total",
                "incorrect", "validation missing", "allowed", "broken", "unable")) {
            return new AiInsightDto.SeverityResponse("built-in-fallback", "Major", "High",
                    "An important function is broken or validation is missing, "
                            + "but the application remains usable.");
        }
        if (containsAny(text, "spelling", "typo", "alignment", "colour", "color",
                "cosmetic", "label", "font", "spacing")) {
            return new AiInsightDto.SeverityResponse("built-in-fallback", "Trivial", "Low",
                    "Cosmetic/UI-text issue only - no functional impact.");
        }
        if (containsAny(text, "slow", "delay", "message not clear", "confusing",
                "minor", "small")) {
            return new AiInsightDto.SeverityResponse("built-in-fallback", "Minor", "Medium",
                    "Small functional/usability issue that does not block the user.");
        }
        return new AiInsightDto.SeverityResponse("built-in-fallback", "Major", "Medium",
                "Default suggestion - review impact and workaround before finalising severity.");
    }

    // ------------------------------------------------------------------
    // 4. Risky modules (fail/blocked rate + open critical defects)
    // ------------------------------------------------------------------
    public AiInsightDto.RiskyModulesResponse riskyModules() {
        Map<String, long[]> stats = new LinkedHashMap<>(); // module -> [total, fail+blocked]
        for (TestCase t : testCases.findAll()) {
            String module = t.getModule() == null || t.getModule().isBlank()
                    ? "General" : t.getModule();
            long[] counts = stats.computeIfAbsent(module, k -> new long[2]);
            counts[0]++;
            if ("Fail".equalsIgnoreCase(t.getStatus())
                    || "Blocked".equalsIgnoreCase(t.getStatus())) {
                counts[1]++;
            }
        }
        Map<String, Long> openCritical = new HashMap<>();
        Map<String, Long> openDefects = new HashMap<>();
        for (Defect d : defects.findAll()) {
            if ("Closed".equalsIgnoreCase(d.getStatus())) continue;
            String module = d.getModule() == null || d.getModule().isBlank()
                    ? "General" : d.getModule();
            openDefects.merge(module, 1L, Long::sum);
            if ("Critical".equalsIgnoreCase(d.getSeverity())
                    || "Major".equalsIgnoreCase(d.getSeverity())) {
                openCritical.merge(module, 1L, Long::sum);
            }
            stats.computeIfAbsent(module, k -> new long[2]);
        }

        List<AiInsightDto.RiskyModule> modules = new ArrayList<>();
        stats.forEach((module, counts) -> {
            double failRate = counts[0] == 0 ? 0.0 : counts[1] * 100.0 / counts[0];
            long critical = openCritical.getOrDefault(module, 0L);
            long open = openDefects.getOrDefault(module, 0L);
            // Risk score 0-100: 60% weight fail/blocked rate, 40% open major+ defects.
            double score = Math.min(100.0,
                    failRate * 0.6 + Math.min(critical * 15.0, 40.0));
            String reason = counts[1] + " of " + counts[0] + " test cases failing/blocked ("
                    + Math.round(failRate) + "%), " + open + " open defect(s), "
                    + critical + " Critical/Major.";
            modules.add(new AiInsightDto.RiskyModule(module,
                    Math.round(score * 10.0) / 10.0, reason));
        });
        modules.sort(Comparator.comparingDouble(
                AiInsightDto.RiskyModule::riskScore).reversed());
        return new AiInsightDto.RiskyModulesResponse("built-in-fallback", modules);
    }

    // ------------------------------------------------------------------
    // 5. Sprint risk
    // ------------------------------------------------------------------
    public AiInsightDto.SprintRiskResponse sprintRisk(Long sprintId) {
        Sprint sprint;
        if (sprintId != null) {
            sprint = sprints.findById(sprintId).orElseThrow(() ->
                    new ResourceNotFoundException("Sprint not found with id " + sprintId));
        } else {
            sprint = sprints.findAll().stream()
                    .filter(s -> s.getStatus() == Sprint.Status.ACTIVE)
                    .findFirst()
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "No active sprint found - pass ?sprintId="));
        }
        List<Story> sprintStories = stories.findBySprintId(sprint.getId());
        long total = sprintStories.size();
        long done = sprintStories.stream()
                .filter(s -> s.getStatus() == Story.Status.DONE).count();
        long inReview = sprintStories.stream()
                .filter(s -> s.getStatus() == Story.Status.IN_REVIEW).count();
        long todo = sprintStories.stream()
                .filter(s -> s.getStatus() == Story.Status.TODO).count();
        long bugs = sprintStories.stream()
                .filter(s -> s.getType() == Story.Type.BUG
                        && s.getStatus() != Story.Status.DONE).count();
        int totalPoints = sprintStories.stream()
                .mapToInt(s -> s.getStoryPoints() == null ? 0 : s.getStoryPoints()).sum();
        int donePoints = sprintStories.stream()
                .filter(s -> s.getStatus() == Story.Status.DONE)
                .mapToInt(s -> s.getStoryPoints() == null ? 0 : s.getStoryPoints()).sum();
        int pointsRemaining = totalPoints - donePoints;
        double completion = total == 0 ? 0.0 : done * 100.0 / total;

        String riskLevel = completion >= 70 ? "LOW" : completion >= 40 ? "MEDIUM" : "HIGH";
        if (bugs >= 3 && !"HIGH".equals(riskLevel)) riskLevel = "MEDIUM";

        List<String> recommendations = new ArrayList<>();
        if (todo > 0) recommendations.add(todo + " item(s) still in TODO - "
                + "confirm they can start now or move them to the next sprint.");
        if (inReview > 0) recommendations.add(inReview + " item(s) waiting IN REVIEW - "
                + "prioritise reviews/testing to close them.");
        if (bugs > 0) recommendations.add(bugs + " open BUG item(s) in this sprint - "
                + "fix and retest before sprint end.");
        if (pointsRemaining > 0) recommendations.add(pointsRemaining
                + " story points remaining out of " + totalPoints + ".");
        if (recommendations.isEmpty()) {
            recommendations.add("Sprint looks on track - keep the board updated daily.");
        }

        String summary = "Sprint '" + sprint.getName() + "' (" + sprint.getStatus() + "): "
                + done + "/" + total + " items done (" + Math.round(completion) + "%), "
                + donePoints + "/" + totalPoints + " points completed, "
                + bugs + " open bug(s). Risk: " + riskLevel + ".";
        String mode = "built-in-fallback";

        if (isRealKeyConfigured()) {
            try {
                String reply = askAi("You are a Scrum/QA coach. In 2-3 sentences, summarise "
                        + "the sprint risk from these facts and keep the risk level word: "
                        + summary);
                if (reply != null && !reply.isBlank()) {
                    summary = reply.trim();
                    mode = "spring-ai";
                }
            } catch (Exception ex) {
                System.out.println("Spring AI sprint-risk failed, using fallback: "
                        + ex.getMessage());
            }
        }
        return new AiInsightDto.SprintRiskResponse(mode, sprint.getId(), riskLevel,
                summary, recommendations);
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------
    private String askAi(String prompt) {
        ChatClient client = chatClientBuilder.getObject().build();
        return client.prompt().user(prompt).call().content();
    }

    private boolean isRealKeyConfigured() {
        return apiKey != null && !apiKey.isBlank() && !"demo-mode-no-key".equals(apiKey);
    }

    private boolean containsAny(String text, String... keywords) {
        for (String keyword : keywords) {
            if (text.contains(keyword)) return true;
        }
        return false;
    }

    private String extractJson(String reply) {
        if (reply == null) return "{}";
        int start = Math.min(indexOrMax(reply, '{'), indexOrMax(reply, '['));
        int end = Math.max(reply.lastIndexOf('}'), reply.lastIndexOf(']'));
        if (start == Integer.MAX_VALUE || end < start) return reply;
        return reply.substring(start, end + 1);
    }

    private int indexOrMax(String text, char ch) {
        int idx = text.indexOf(ch);
        return idx < 0 ? Integer.MAX_VALUE : idx;
    }

    private List<AiInsightDto.GeneratedTestCase> parseGenerated(String reply) throws Exception {
        JsonNode array = mapper.readTree(extractJson(reply));
        List<AiInsightDto.GeneratedTestCase> result = new ArrayList<>();
        if (!array.isArray()) return result;
        for (JsonNode node : array) {
            String title = node.path("title").asText("");
            if (title.isBlank()) continue;
            result.add(new AiInsightDto.GeneratedTestCase(
                    title,
                    node.path("type").asText("Functional"),
                    node.path("priority").asText("Medium"),
                    node.path("steps").asText(""),
                    node.path("expectedResult").asText("")));
        }
        return result;
    }
}

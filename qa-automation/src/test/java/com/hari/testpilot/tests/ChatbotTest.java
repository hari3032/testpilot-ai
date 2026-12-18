package com.hari.testpilot.tests;

import com.hari.testpilot.pages.ChatbotPage;
import com.hari.testpilot.pages.DashboardPage;
import com.hari.testpilot.utils.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;

public class ChatbotTest extends BaseTest {

    @Test(description = "Verify AI chatbot answers a QA question")
    public void verifyChatbotResponse() {
        new DashboardPage(driver).goToChatbot();
        ChatbotPage chatbot = new ChatbotPage(driver);
        int before = chatbot.getBotMessageCount();
        chatbot.ask("Explain bug life cycle");
        String reply = chatbot.getLatestBotReply(before);
        Assert.assertTrue(reply.toLowerCase().contains("new")
                        && reply.toLowerCase().contains("closed"),
                "Reply should explain the bug life cycle, but was: " + reply);
    }

    @Test(description = "Verify chatbot generates test scenarios for a feature")
    public void verifyChatbotGeneratesScenarios() {
        new DashboardPage(driver).goToChatbot();
        ChatbotPage chatbot = new ChatbotPage(driver);
        int before = chatbot.getBotMessageCount();
        chatbot.ask("Generate test cases for login page");
        String reply = chatbot.getLatestBotReply(before);
        Assert.assertTrue(reply.toLowerCase().contains("login"),
                "Reply should mention the requested feature");
        Assert.assertTrue(reply.toLowerCase().contains("negative"),
                "Reply should include negative scenarios");
    }
}

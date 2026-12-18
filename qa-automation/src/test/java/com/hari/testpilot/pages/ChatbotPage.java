package com.hari.testpilot.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

/** Page Object for the "Ask TestPilot AI" chatbot. */
public class ChatbotPage extends BasePage {

    private final By chatInput = testId("chat-input");
    private final By sendButton = testId("chat-send-btn");
    private final By botMessages = testId("bot-message");
    private final By userMessages = testId("user-message");

    public ChatbotPage(WebDriver driver) { super(driver); }

    public void ask(String question) {
        type(chatInput, question);
        click(sendButton);
    }

    /** Waits until a new bot reply appears and returns its text. */
    public String getLatestBotReply(int previousBotCount) {
        wait.until(d -> d.findElements(botMessages).size() > previousBotCount);
        List<WebElement> replies = all(botMessages);
        return replies.get(replies.size() - 1).getText();
    }

    public int getBotMessageCount() { return all(botMessages).size(); }
    public int getUserMessageCount() { return all(userMessages).size(); }
}

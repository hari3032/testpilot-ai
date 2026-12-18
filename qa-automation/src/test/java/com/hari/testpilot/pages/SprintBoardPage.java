package com.hari.testpilot.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;

import java.util.List;

/**
 * Page Object for the Sprint Board (Kanban columns).
 * data-testid values (see README): nav-board, sprint-board,
 * board-column-TODO / -IN_PROGRESS / -IN_REVIEW / -DONE, story-card,
 * move-right-{id} (per-card "move to next column" button, fallback when
 * HTML5 drag-and-drop is not driven reliably by WebDriver).
 */
public class SprintBoardPage extends BasePage {

    private final By board = testId("board-page");
    private final By storyCards = testId("story-card");

    public SprintBoardPage(WebDriver driver) { super(driver); }

    public boolean isBoardDisplayed() { return isDisplayed(board); }

    public boolean isColumnDisplayed(String status) {
        return isDisplayed(column(status));
    }

    public int getStoryCountInColumn(String status) {
        return driver.findElements(columnCards(status)).size();
    }

    public int getTotalStoryCount() { return all(storyCards).size(); }

    /**
     * Moves the first story card from one column to another.
     * Tries drag-and-drop first; if the card has not moved (common with
     * HTML5 drag events), falls back to the card's move button.
     */
    public void moveFirstStory(String fromStatus, String toStatus) {
        List<WebElement> cards = driver.findElements(columnCards(fromStatus));
        if (cards.isEmpty()) {
            throw new IllegalStateException(
                    "No story card found in column " + fromStatus + " to move");
        }
        WebElement card = cards.get(0);
        int targetBefore = getStoryCountInColumn(toStatus);

        new Actions(driver).dragAndDrop(card, visible(column(toStatus))).perform();

        if (getStoryCountInColumn(toStatus) == targetBefore) {
            // Fallback: per-card move button advances the story one column.
            card.findElement(By.cssSelector("[data-testid^='move-right-']")).click();
        }
        wait.until(d -> d.findElements(columnCards(toStatus)).size() > targetBefore
                || d.findElements(columnCards(fromStatus)).size() < cards.size());
    }

    private By column(String status) { return testId("board-column-" + status); }

    private By columnCards(String status) {
        return By.cssSelector("[data-testid='board-column-" + status + "']"
                + " [data-testid='story-card']");
    }
}

package com.hari.testpilot.tests;

import com.hari.testpilot.pages.DashboardPage;
import com.hari.testpilot.pages.SprintBoardPage;
import com.hari.testpilot.utils.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;

/** Sprint board tests (user is auto-logged in by BaseTest). */
public class SprintBoardTest extends BaseTest {

    @Test(description = "Verify sprint board loads with all workflow columns")
    public void verifySprintBoardLoads() {
        new DashboardPage(driver).goToSprints();
        SprintBoardPage board = new SprintBoardPage(driver);
        Assert.assertTrue(board.isBoardDisplayed(), "Sprint board should be visible");
        for (String column : new String[]{"TODO", "IN_PROGRESS", "IN_REVIEW", "DONE"}) {
            Assert.assertTrue(board.isColumnDisplayed(column),
                    "Board column should be visible: " + column);
        }
    }

    @Test(description = "Verify a story can be moved between board columns")
    public void verifyMoveStoryBetweenColumns() {
        new DashboardPage(driver).goToSprints();
        SprintBoardPage board = new SprintBoardPage(driver);
        Assert.assertTrue(board.isBoardDisplayed(), "Sprint board should be visible");

        // Move from the first non-empty column towards DONE.
        String[] flow = {"TODO", "IN_PROGRESS", "IN_REVIEW"};
        String[] next = {"IN_PROGRESS", "IN_REVIEW", "DONE"};
        boolean moved = false;
        for (int i = 0; i < flow.length && !moved; i++) {
            if (board.getStoryCountInColumn(flow[i]) > 0) {
                int targetBefore = board.getStoryCountInColumn(next[i]);
                board.moveFirstStory(flow[i], next[i]);
                Assert.assertTrue(
                        board.getStoryCountInColumn(next[i]) > targetBefore,
                        "Story should appear in column " + next[i] + " after move");
                moved = true;
            }
        }
        Assert.assertTrue(moved,
                "Seed data should contain at least one story outside DONE to move");
    }
}

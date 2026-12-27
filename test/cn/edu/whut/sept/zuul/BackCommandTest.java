package cn.edu.whut.sept.zuul;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * back 命令的单元测试，覆盖单步回退、连续回退到起点以及异常参数处理。
 */
public class BackCommandTest
{
    @Test
    public void backReturnsToPreviousRoom() throws Exception {
        TestSupport.GameHarness harness = new TestSupport.GameHarness();
        harness.execute("go", "east");
        assertTrue(harness.output().contains("in a lecture theater"));
        harness.clearOutput();

        assertFalse(harness.execute("back"));
        assertTrue(harness.output().contains("You are outside the main entrance of the university."));
    }

    @Test
    public void repeatedBackUnwindsToStartingRoom() throws Exception {
        TestSupport.GameHarness harness = new TestSupport.GameHarness();
        harness.execute("go", "east");
        harness.execute("go", "west");
        harness.execute("go", "south");
        harness.execute("go", "east");

        harness.clearOutput();
        harness.execute("back");
        assertTrue(harness.output().contains("You are in a computing lab."));
        harness.clearOutput();
        harness.execute("back");
        assertTrue(harness.output().contains("You are outside the main entrance of the university."));
        harness.clearOutput();
        harness.execute("back");
        assertTrue(harness.output().contains("You are in a lecture theater."));
        harness.clearOutput();
        harness.execute("back");
        assertTrue(harness.output().contains("You are outside the main entrance of the university."));
        harness.clearOutput();
        harness.execute("back");
        assertTrue(harness.output().contains("cannot go back"));
    }

    @Test
    public void backAtStartShowsHint() throws Exception {
        TestSupport.GameHarness harness = new TestSupport.GameHarness();
        assertFalse(harness.execute("back"));
        assertTrue(harness.output().contains("You are at the start of your journey. You cannot go back."));
    }

    @Test
    public void backWithArgumentShowsPromptAndKeepsPosition() throws Exception {
        TestSupport.GameHarness harness = new TestSupport.GameHarness();
        harness.execute("go", "east");
        harness.clearOutput();
        assertFalse(harness.execute("back", "twice"));
        assertTrue(harness.output().contains("Back what?"));
        harness.clearOutput();
        harness.execute("back");
        assertTrue(harness.output().contains("outside the main entrance of the university"));
    }

    @Test
    public void failedMoveDoesNotPolluteHistory() throws Exception {
        TestSupport.GameHarness harness = new TestSupport.GameHarness();
        harness.execute("go", "east");
        harness.clearOutput();
        harness.execute("go", "north");
        assertTrue(harness.output().contains("There is no door!"));
        harness.clearOutput();
        harness.execute("back");
        assertTrue(harness.output().contains("outside the main entrance of the university"));
    }

    @Test
    public void helpListsBackCommand() throws Exception {
        TestSupport.RunResult result = TestSupport.run("help\nquit\n");
        assertTrue(result.output.contains("go  quit  help  look  back  "));
    }
}

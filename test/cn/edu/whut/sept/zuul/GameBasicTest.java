package cn.edu.whut.sept.zuul;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * 重构后的命令分派与原有基础命令（help、go、quit）的测试。
 */
public class GameBasicTest
{
    @Test
    public void helpListsAllRegisteredCommands() throws Exception {
        TestSupport.RunResult result = TestSupport.run("help\nquit\n");
        assertTrue(result.output.contains("Your command words are:"));
        assertTrue(result.output.contains("go  quit  help  "));
    }

    @Test
    public void goMovesToConnectedRoom() throws Exception {
        TestSupport.RunResult result = TestSupport.run("go east\nquit\n");
        assertTrue(result.output.contains("You are in a lecture theater."));
        assertTrue(result.output.contains("Exits: west"));
        assertTrue(result.output.contains("Thank you for playing.  Good bye."));
    }

    @Test
    public void goWithoutDirectionShowsPrompt() throws Exception {
        TestSupport.RunResult result = TestSupport.run("go\nquit\n");
        assertTrue(result.output.contains("Go where?"));
    }

    @Test
    public void goThroughMissingExitShowsError() throws Exception {
        TestSupport.RunResult result = TestSupport.run("go north\nquit\n");
        assertTrue(result.output.contains("There is no door!"));
        assertTrue(result.output.contains("outside the main entrance of the university"));
    }

    @Test
    public void unknownCommandShowsHint() throws Exception {
        TestSupport.RunResult result = TestSupport.run("dance\nquit\n");
        assertTrue(result.output.contains("I don't know what you mean..."));
    }

    @Test
    public void quitWithArgumentDoesNotEndGame() throws Exception {
        TestSupport.RunResult result = TestSupport.run("quit now\nquit\n");
        assertTrue(result.output.contains("Quit what?"));
        assertEquals(1, countOccurrences(result.output, "Thank you for playing.  Good bye."));
    }

    @Test
    public void endOfInputEndsGameAutomatically() throws Exception {
        TestSupport.RunResult result = TestSupport.run("go east\n");
        assertTrue(result.output.contains("You are in a lecture theater."));
        assertTrue(result.output.contains("Thank you for playing.  Good bye."));
    }

    @Test
    public void processCommandReturnsTrueOnlyForQuit() throws Exception {
        TestSupport.GameHarness harness = new TestSupport.GameHarness();
        assertFalse(harness.execute("help"));
        assertFalse(harness.execute("go", "east"));
        assertFalse(harness.execute("quit", "now"));
        assertFalse(harness.execute("unknown"));
        assertFalse(harness.game.processCommand(new Command(null, null)));
        assertTrue(harness.execute("quit"));
    }

    @Test
    public void commandHandlersDelegateToGame() throws Exception {
        TestSupport.GameHarness harness = new TestSupport.GameHarness();
        assertFalse(new HelpCommand().execute(harness.game, new Command("help", null)));
        assertTrue(harness.output().contains("Your command words are:"));
        harness.clearOutput();
        assertFalse(new GoCommand().execute(harness.game, new Command("go", "west")));
        assertTrue(harness.output().contains("in the campus pub"));
        assertFalse(new QuitCommand().execute(harness.game, new Command("quit", "later")));
        assertTrue(harness.output().contains("Quit what?"));
        assertTrue(new QuitCommand().execute(harness.game, new Command("quit", null)));
    }

    private int countOccurrences(String text, String target) {
        int count = 0;
        int index = 0;
        while ((index = text.indexOf(target, index)) >= 0) {
            count++;
            index += target.length();
        }
        return count;
    }
}

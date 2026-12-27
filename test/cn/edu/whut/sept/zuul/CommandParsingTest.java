package cn.edu.whut.sept.zuul;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.junit.Test;

/**
 * 命令数据对象、命令字集合与输入解析器的单元测试。
 */
public class CommandParsingTest
{
    @Test
    public void commandStoresBothWords() {
        Command command = new Command("go", "east");
        assertEquals("go", command.getCommandWord());
        assertEquals("east", command.getSecondWord());
        assertTrue(command.hasSecondWord());
        assertFalse(command.isUnknown());
    }

    @Test
    public void commandWithoutSecondWordIsKnown() {
        Command command = new Command("help", null);
        assertEquals("help", command.getCommandWord());
        assertNull(command.getSecondWord());
        assertFalse(command.hasSecondWord());
        assertFalse(command.isUnknown());
    }

    @Test
    public void commandWithNullFirstWordIsUnknown() {
        Command command = new Command(null, "east");
        assertTrue(command.isUnknown());
        assertTrue(command.hasSecondWord());
    }

    @Test
    public void commandWordsAddsAndRecognisesCommands() {
        CommandWords words = new CommandWords();
        words.addCommand("go");
        words.addCommand("quit");
        assertTrue(words.isCommand("go"));
        assertTrue(words.isCommand("quit"));
        assertFalse(words.isCommand("help"));
        assertFalse(words.isCommand(null));
    }

    @Test
    public void commandWordsIgnoresDuplicateAndNullCommands() {
        CommandWords words = new CommandWords();
        words.addCommand("go");
        words.addCommand("go");
        words.addCommand(null);
        assertEquals("go  ", words.getCommandString());
    }

    @Test
    public void commandWordsBuildsListInRegistrationOrder() {
        CommandWords words = new CommandWords();
        words.addCommand("go");
        words.addCommand("quit");
        words.addCommand("help");
        assertEquals("go  quit  help  ", words.getCommandString());
    }

    @Test
    public void parserParsesKnownCommandWithSecondWord() throws Exception {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        Parser parser = newParser("go east\n", buffer, "go");
        Command command = parser.getCommand();
        assertEquals("go", command.getCommandWord());
        assertEquals("east", command.getSecondWord());
        assertFalse(command.isUnknown());
        assertTrue(new String(buffer.toByteArray(), StandardCharsets.UTF_8).contains("> "));
    }

    @Test
    public void parserIgnoresWordsAfterSecondWord() throws Exception {
        Parser parser = newParser("go east quickly\n", new ByteArrayOutputStream(), "go");
        Command command = parser.getCommand();
        assertEquals("go", command.getCommandWord());
        assertEquals("east", command.getSecondWord());
    }

    @Test
    public void parserMarksUnknownFirstWord() throws Exception {
        Parser parser = newParser("dance quickly\n", new ByteArrayOutputStream(), "go");
        Command command = parser.getCommand();
        assertTrue(command.isUnknown());
        assertNull(command.getCommandWord());
        assertEquals("quickly", command.getSecondWord());
    }

    @Test
    public void parserTreatsBlankLineAsUnknownCommand() throws Exception {
        Parser parser = newParser("\n", new ByteArrayOutputStream(), "go");
        Command command = parser.getCommand();
        assertTrue(command.isUnknown());
        assertFalse(command.hasSecondWord());
    }

    @Test
    public void parserReturnsQuitWhenInputIsExhausted() throws Exception {
        Parser parser = newParser("", new ByteArrayOutputStream(), "go", "quit");
        Command command = parser.getCommand();
        assertEquals("quit", command.getCommandWord());
        assertFalse(command.isUnknown());
        assertFalse(command.hasSecondWord());
    }

    @Test
    public void parserReturnsRegisteredCommandList() throws Exception {
        Parser parser = newParser("", new ByteArrayOutputStream(), "go", "quit", "help");
        assertEquals("go  quit  help  ", parser.getCommandList());
    }

    private Parser newParser(String input, ByteArrayOutputStream buffer, String... words) throws Exception {
        Parser parser = new Parser(
                new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)),
                new PrintStream(buffer, true, "UTF-8"));
        for (String word : words) {
            parser.addCommandWord(word);
        }
        return parser;
    }
}

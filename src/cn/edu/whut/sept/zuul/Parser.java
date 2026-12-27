package cn.edu.whut.sept.zuul;

import java.io.InputStream;
import java.io.PrintStream;
import java.util.Scanner;

/**
 * 输入解析器：负责读取用户输入，并将其转换为 {@link Command} 对象。
 *
 * <p>解析器每次读取一行文本，按空白字符拆分后最多取前两个单词：
 * 第一个单词作为命令字，第二个单词作为命令参数。命令字是否合法委托给
 * {@link CommandWords} 判断；不合法时生成一个无法识别的命令对象，
 * 由 {@link Game} 负责输出提示信息。</p>
 *
 * <p>输入源与提示符输出流均可在构造时注入：默认使用标准输入输出，
 * 单元测试可传入字节流以自动驱动游戏。</p>
 */
public class Parser
{
    /** 合法命令字集合，用于判断输入的命令字是否被支持. */
    private final CommandWords commands;

    /** 用于从输入源逐行读取用户输入的扫描器. */
    private final Scanner reader;

    /** 输出命令提示符 {@code "> "} 的打印流. */
    private final PrintStream out;

    /**
     * 创建解析器，使用标准输入作为输入源、标准输出作为提示符输出流。
     */
    public Parser()
    {
        this(System.in, System.out);
    }

    /**
     * 使用指定的输入流和输出流创建解析器，便于单元测试和界面替换。
     *
     * @param input 读取用户输入的输入流
     * @param out 输出命令提示符的打印流
     */
    public Parser(InputStream input, PrintStream out)
    {
        commands = new CommandWords();
        reader = new Scanner(input);
        this.out = out;
    }

    /**
     * 向解析器登记一个新的合法命令字，使解析器能够识别该命令。
     *
     * @param commandWord 合法命令字
     */
    public void addCommandWord(String commandWord)
    {
        commands.addCommand(commandWord);
    }

    /**
     * 读取并解析用户输入的一条命令。
     *
     * <p>方法先输出提示符 {@code "> "}，再读取一行输入并拆分为最多两个单词。
     * 若第一个单词是合法命令字，则连同第二个单词一起封装为已知命令；
     * 否则把命令字置为 {@code null}，表示该命令无法识别。
     * 当输入流已经结束（例如自动化脚本的输入耗尽）时，返回退出命令，
     * 避免游戏主循环无法结束。</p>
     *
     * @return 解析得到的命令对象；若第一个单词不是合法命令字，则返回满足
     *         {@link Command#isUnknown()} 的命令对象
     */
    public Command getCommand()
    {
        String inputLine;
        String word1 = null;
        String word2 = null;

        // 输出命令提示符，等待用户输入
        out.print("> ");

        // 输入流结束时按退出处理，保证批处理输入不会导致主循环无法终止
        if (!reader.hasNextLine()) {
            return new Command("quit", null);
        }

        inputLine = reader.nextLine();

        // 按空白字符拆分输入行，只取前两个单词
        Scanner tokenizer = new Scanner(inputLine);
        try {
            if(tokenizer.hasNext()) {
                word1 = tokenizer.next();
                if(tokenizer.hasNext()) {
                    word2 = tokenizer.next();
                }
            }
        } finally {
            // 输入行来自字符串，关闭其扫描器释放资源
            tokenizer.close();
        }

        // 仅当第一个单词是合法命令字时，才将其作为命令字保留
        if(commands.isCommand(word1)) {
            return new Command(word1, word2);
        }
        else {
            return new Command(null, word2);
        }
    }

    /**
     * 获取所有合法命令字组成的帮助文本。
     *
     * @return 所有合法命令字组成的字符串，由调用方负责打印
     */
    public String getCommandList()
    {
        return commands.getCommandString();
    }
}

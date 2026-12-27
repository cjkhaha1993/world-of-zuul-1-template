package cn.edu.whut.sept.zuul;

import java.util.Scanner;

/**
 * 输入解析器：负责从终端读取用户输入，并将其转换为 {@link Command} 对象。
 *
 * <p>解析器每次读取一行文本，按空白字符拆分后最多取前两个单词：
 * 第一个单词作为命令字，第二个单词作为命令参数。命令字是否合法委托给
 * {@link CommandWords} 判断；不合法时生成一个无法识别的命令对象，
 * 由 {@link Game} 负责输出提示信息。</p>
 */
public class Parser
{
    /** 合法命令字集合，用于判断输入的命令字是否被支持. */
    private CommandWords commands;

    /** 用于从标准输入逐行读取用户输入的扫描器. */
    private Scanner reader;

    /**
     * 创建解析器，初始化命令字集合，并将标准输入作为输入源。
     */
    public Parser()
    {
        commands = new CommandWords();
        reader = new Scanner(System.in);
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
     * 否则把命令字置为 {@code null}，表示该命令无法识别。</p>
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
        System.out.print("> ");

        inputLine = reader.nextLine();

        // 按空白字符拆分输入行，只取前两个单词
        Scanner tokenizer = new Scanner(inputLine);
        if(tokenizer.hasNext()) {
            word1 = tokenizer.next();
            if(tokenizer.hasNext()) {
                word2 = tokenizer.next();
            }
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
     * 输出所有合法命令字，供 {@code help} 命令展示可用命令列表。
     */
    public void showCommands()
    {
        commands.showAll();
    }
}

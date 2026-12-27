package cn.edu.whut.sept.zuul;

/**
 * 维护游戏中所有合法命令字的集合。
 *
 * <p>该类集中保存命令字列表，并提供两个职责：判断某个单词是否为合法命令字，
 * 以及输出全部命令字用于 {@code help} 命令的帮助信息。把命令字集中在一个类中，
 * 可以避免命令字散落在解析器和游戏主控类里，便于后续增加新命令。</p>
 */
public class CommandWords
{
    /** 所有合法命令字组成的常量数组. */
    private static final String[] validCommands = {
            "go", "quit", "help"
    };

    /**
     * 创建命令字集合。
     *
     * <p>当前合法命令字由静态数组直接给出，因此构造时无需额外初始化操作。</p>
     */
    public CommandWords()
    {
        // 当前命令字集合由静态数组定义，暂时不需要在构造方法中初始化
    }

    /**
     * 判断给定字符串是否为合法命令字。
     *
     * @param aString 待判断的字符串（通常是用户输入的第一个单词）
     * @return 若该字符串是合法命令字则返回 {@code true}，否则返回 {@code false}
     */
    public boolean isCommand(String aString)
    {
        // 逐一比对合法命令字，采用 equals 避免空指针（aString 为 null 时返回 false）
        for(int i = 0; i < validCommands.length; i++) {
            if(validCommands[i].equals(aString))
                return true;
        }
        return false;
    }

    /**
     * 将所有合法命令字输出到标准输出，供 {@code help} 命令显示。
     */
    public void showAll()
    {
        // 以两个空格分隔命令字，保持与原有帮助信息一致的格式
        for(String command: validCommands) {
            System.out.print(command + "  ");
        }
        System.out.println();
    }
}

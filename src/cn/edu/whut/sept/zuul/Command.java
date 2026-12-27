package cn.edu.whut.sept.zuul;

/**
 * 表示解析后的一条用户命令。
 *
 * <p>一条命令最多由两个单词组成：第一个单词为命令字（例如 {@code go}、{@code help}），
 * 第二个单词为命令参数（例如 {@code go} 命令中的方向）。当输入的第一个单词不是
 * 合法命令字时，命令字为 {@code null}，可通过 {@link #isUnknown()} 判断该命令无法识别。</p>
 */
public class Command
{
    /** 命令字（第一个单词）；无法识别时为 {@code null}. */
    private String commandWord;

    /** 命令参数（第二个单词）；不存在时为 {@code null}. */
    private String secondWord;

    /**
     * 创建一条命令对象。
     *
     * @param firstWord 命令字（第一个单词），无法识别时传入 {@code null}
     * @param secondWord 命令参数（第二个单词），没有参数时传入 {@code null}
     */
    public Command(String firstWord, String secondWord)
    {
        commandWord = firstWord;
        this.secondWord = secondWord;
    }

    /**
     * 获取命令字（第一个单词）。
     *
     * @return 命令字；如果命令无法识别则返回 {@code null}
     */
    public String getCommandWord()
    {
        return commandWord;
    }

    /**
     * 获取命令参数（第二个单词）。
     *
     * @return 第二个单词；如果命令没有参数则返回 {@code null}
     */
    public String getSecondWord()
    {
        return secondWord;
    }

    /**
     * 判断该命令是否无法被解析器识别。
     *
     * @return 当命令字为 {@code null} 时返回 {@code true}，否则返回 {@code false}
     */
    public boolean isUnknown()
    {
        return (commandWord == null);
    }

    /**
     * 判断该命令是否带有第二个单词（即命令参数）。
     *
     * @return 当第二个单词不为 {@code null} 时返回 {@code true}，否则返回 {@code false}
     */
    public boolean hasSecondWord()
    {
        return (secondWord != null);
    }
}

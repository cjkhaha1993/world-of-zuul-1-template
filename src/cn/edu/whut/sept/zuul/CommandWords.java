package cn.edu.whut.sept.zuul;

import java.util.ArrayList;
import java.util.List;

/**
 * 维护游戏中所有合法命令字的集合。
 *
 * <p>该类集中保存命令字列表，并负责判断某个单词是否为合法命令字，以及生成
 * 供 {@code help} 命令展示的命令列表文本。命令字不再写死在静态数组中，
 * 而是由 {@link Game} 在注册命令处理器时调用 {@link #addCommand(String)} 动态添加，
 * 从而保证“命令字列表”和“命令处理器注册表”始终一致。</p>
 *
 * <p>本类只负责生成文本，不直接向某个输出流打印，具体输出由 {@link Game} 控制，
 * 以降低界面输出方式与命令定义之间的耦合。</p>
 */
public class CommandWords
{
    /** 所有合法命令字，按注册顺序保存，保证帮助信息顺序稳定. */
    private final List<String> validCommands = new ArrayList<>();

    /**
     * 创建一个空的命令字集合，随后由 {@link Game} 注册各命令字。
     */
    public CommandWords()
    {
        // 命令字由 Game 在注册命令处理器时动态添加
    }

    /**
     * 添加一个合法命令字。若命令字为空或已经存在，则忽略本次添加。
     *
     * @param commandWord 待添加的命令字
     */
    public void addCommand(String commandWord)
    {
        if (commandWord != null && !validCommands.contains(commandWord)) {
            validCommands.add(commandWord);
        }
    }

    /**
     * 判断给定字符串是否为合法命令字。
     *
     * @param aString 待判断的字符串（通常是用户输入的第一个单词）
     * @return 若该字符串是合法命令字则返回 {@code true}，否则返回 {@code false}
     */
    public boolean isCommand(String aString)
    {
        // List.contains 内部以 equals 比较，传入 null 时也能安全返回 false
        return validCommands.contains(aString);
    }

    /**
     * 生成所有合法命令字的文本列表，每个命令字后跟两个空格。
     *
     * <p>返回的字符串不包含末尾换行符，由调用方决定如何打印。</p>
     *
     * @return 所有合法命令字组成的字符串
     */
    public String getCommandString()
    {
        StringBuilder builder = new StringBuilder();
        for (String command : validCommands) {
            builder.append(command).append("  ");
        }
        return builder.toString();
    }
}

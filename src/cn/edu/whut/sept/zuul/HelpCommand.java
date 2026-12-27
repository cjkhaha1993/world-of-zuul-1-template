package cn.edu.whut.sept.zuul;

/**
 * {@code help} 命令处理器：输出游戏帮助信息与可用命令列表。
 */
public class HelpCommand implements CommandHandler
{
    /**
     * 执行帮助命令。
     *
     * @param game 当前游戏实例
     * @param command 帮助命令对象
     * @return 始终返回 {@code false}，表示不结束游戏
     */
    @Override
    public boolean execute(Game game, Command command)
    {
        game.printHelp();
        return false;
    }
}

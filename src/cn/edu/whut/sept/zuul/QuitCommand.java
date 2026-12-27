package cn.edu.whut.sept.zuul;

/**
 * {@code quit} 命令处理器：结束游戏。
 */
public class QuitCommand implements CommandHandler
{
    /**
     * 执行退出命令。
     *
     * @param game 当前游戏实例
     * @param command quit 命令对象
     * @return 若命令合法且要求退出则返回 {@code true}，否则返回 {@code false}
     */
    @Override
    public boolean execute(Game game, Command command)
    {
        return game.quit(command);
    }
}

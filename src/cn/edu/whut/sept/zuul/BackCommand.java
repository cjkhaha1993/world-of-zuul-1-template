package cn.edu.whut.sept.zuul;

/**
 * {@code back} 命令处理器：将玩家带回上一个到过的房间。
 */
public class BackCommand implements CommandHandler
{
    /**
     * 执行回退命令。
     *
     * @param game 当前游戏实例
     * @param command back 命令对象
     * @return 始终返回 {@code false}，表示不结束游戏
     */
    @Override
    public boolean execute(Game game, Command command)
    {
        game.goBack(command);
        return false;
    }
}

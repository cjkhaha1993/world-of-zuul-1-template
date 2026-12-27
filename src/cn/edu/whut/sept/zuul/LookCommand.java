package cn.edu.whut.sept.zuul;

/**
 * {@code look} 命令处理器：重新输出当前房间的描述、出口和物品信息。
 */
public class LookCommand implements CommandHandler
{
    /**
     * 执行查看命令。
     *
     * @param game 当前游戏实例
     * @param command look 命令对象
     * @return 始终返回 {@code false}，表示不结束游戏
     */
    @Override
    public boolean execute(Game game, Command command)
    {
        game.look();
        return false;
    }
}

package cn.edu.whut.sept.zuul;

/**
 * {@code take} 命令处理器：从当前房间拾取指定物品放入玩家背包。
 */
public class TakeCommand implements CommandHandler
{
    /**
     * 执行拾取命令。
     *
     * @param game 当前游戏实例
     * @param command take 命令对象，第二个单词为物品名称
     * @return 始终返回 {@code false}，表示不结束游戏
     */
    @Override
    public boolean execute(Game game, Command command)
    {
        game.takeItem(command);
        return false;
    }
}

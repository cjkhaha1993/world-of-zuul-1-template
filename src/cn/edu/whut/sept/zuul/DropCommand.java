package cn.edu.whut.sept.zuul;

/**
 * {@code drop} 命令处理器：将玩家携带的某件或全部物品丢到当前房间。
 */
public class DropCommand implements CommandHandler
{
    /**
     * 执行丢弃命令。
     *
     * @param game 当前游戏实例
     * @param command drop 命令对象，第二个单词为物品名称或 {@code all}
     * @return 始终返回 {@code false}，表示不结束游戏
     */
    @Override
    public boolean execute(Game game, Command command)
    {
        game.dropItem(command);
        return false;
    }
}

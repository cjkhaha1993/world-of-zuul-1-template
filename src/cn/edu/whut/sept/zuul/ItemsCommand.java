package cn.edu.whut.sept.zuul;

/**
 * {@code items} 命令处理器：列出当前房间内和玩家随身携带的所有物品及总重量。
 */
public class ItemsCommand implements CommandHandler
{
    /**
     * 执行物品清单命令。
     *
     * @param game 当前游戏实例
     * @param command items 命令对象
     * @return 始终返回 {@code false}，表示不结束游戏
     */
    @Override
    public boolean execute(Game game, Command command)
    {
        game.showItems();
        return false;
    }
}

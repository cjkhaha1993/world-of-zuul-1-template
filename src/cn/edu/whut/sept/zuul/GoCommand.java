package cn.edu.whut.sept.zuul;

/**
 * {@code go} 命令处理器：沿当前房间的指定方向出口移动玩家。
 */
public class GoCommand implements CommandHandler
{
    /**
     * 执行移动命令。
     *
     * @param game 当前游戏实例
     * @param command go 命令对象，第二个单词应为方向名称
     * @return 始终返回 {@code false}，表示不结束游戏
     */
    @Override
    public boolean execute(Game game, Command command)
    {
        game.goRoom(command);
        return false;
    }
}

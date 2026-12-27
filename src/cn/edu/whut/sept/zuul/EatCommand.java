package cn.edu.whut.sept.zuul;

/**
 * {@code eat} 命令处理器：吃掉玩家携带的魔法饼干以提升负重上限。
 */
public class EatCommand implements CommandHandler
{
    /**
     * 执行进食命令。
     *
     * @param game 当前游戏实例
     * @param command eat 命令对象，第二个单词应为 {@code cookie}
     * @return 始终返回 {@code false}，表示不结束游戏
     */
    @Override
    public boolean execute(Game game, Command command)
    {
        game.eat(command);
        return false;
    }
}

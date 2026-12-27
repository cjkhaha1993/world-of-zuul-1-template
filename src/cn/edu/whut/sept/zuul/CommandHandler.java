package cn.edu.whut.sept.zuul;

/**
 * 命令处理器接口。
 *
 * <p>每一种游戏命令都实现该接口，封装该命令自身的处理逻辑。{@link Game}
 * 通过命令字到命令处理器的映射表进行分派，从而把命令处理从过程式的
 * {@code if-else} 分支中解耦出来。新增命令时只需新增一个实现类并注册，
 * 无需修改命令分派代码。</p>
 */
@FunctionalInterface
public interface CommandHandler
{
    /**
     * 执行一条命令。
     *
     * @param game 当前游戏实例，提供命令执行所需的游戏状态与操作
     * @param command 解析后的命令对象，包含命令字和可选的第二个单词
     * @return 若该命令要求结束游戏则返回 {@code true}，否则返回 {@code false}
     */
    boolean execute(Game game, Command command);
}

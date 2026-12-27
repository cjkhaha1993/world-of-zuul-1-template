package cn.edu.whut.sept.zuul;

/**
 * 程序入口类。
 *
 * <p>该类只负责创建 {@link Game} 对象并调用其 {@link Game#play()} 方法，
 * 使游戏能够脱离开发环境独立地从命令行启动运行。</p>
 */
public class Main {

    /**
     * 程序入口方法。
     *
     * <p>创建游戏实例并进入游戏主循环，直到玩家输入退出命令后程序结束。</p>
     *
     * @param args 命令行参数，本程序不使用该参数
     */
    public static void main(String[] args) {
        // 创建游戏对象，内部会完成房间地图、解析器及命令处理器的初始化
        Game game = new Game();
        // 进入命令循环，直到玩家输入 quit 命令
        game.play();
    }
}

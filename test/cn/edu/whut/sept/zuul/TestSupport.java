package cn.edu.whut.sept.zuul;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/**
 * 测试辅助工具：用内存字节流驱动 Game 与 Parser，避免测试依赖真实控制台输入输出。
 */
final class TestSupport
{
    private TestSupport() {
    }

    /** 一次完整 play() 运行的结果：游戏实例与累计输出文本. */
    static final class RunResult
    {
        final Game game;
        final String output;

        RunResult(Game game, String output) {
            this.game = game;
            this.output = output;
        }
    }

    /**
     * 使用给定脚本作为输入运行一局游戏，脚本可用换行分隔多条命令。
     */
    static RunResult run(String input) throws Exception {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(buffer, true, "UTF-8");
        InputStream in = new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8));
        Game game = new Game(in, out);
        game.play();
        out.flush();
        return new RunResult(game, new String(buffer.toByteArray(), StandardCharsets.UTF_8));
    }

    /**
     * 直接通过 processCommand() 驱动游戏的测试夹具，便于逐步断言状态与输出。
     */
    static final class GameHarness
    {
        final Game game;
        final PrintStream out;
        private final ByteArrayOutputStream buffer;

        GameHarness() throws Exception {
            this(new java.util.Random());
        }

        GameHarness(long seed) throws Exception {
            this(new java.util.Random(seed));
        }

        private GameHarness(java.util.Random random) throws Exception {
            buffer = new ByteArrayOutputStream();
            out = new PrintStream(buffer, true, "UTF-8");
            game = new Game(new ByteArrayInputStream(new byte[0]), out, random);
        }

        boolean execute(String commandWord) {
            return game.processCommand(new Command(commandWord, null));
        }

        boolean execute(String commandWord, String secondWord) {
            return game.processCommand(new Command(commandWord, secondWord));
        }

        String output() {
            out.flush();
            return new String(buffer.toByteArray(), StandardCharsets.UTF_8);
        }

        void clearOutput() {
            buffer.reset();
        }
    }
}

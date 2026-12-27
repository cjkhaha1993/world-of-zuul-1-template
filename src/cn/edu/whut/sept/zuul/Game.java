/**
 * 该类是“World-of-Zuul”应用程序的主类。
 * 《World of Zuul》是一款简单的文本冒险游戏。用户可以在一些房间组成的迷宫中探险。
 * 你们可以通过扩展该游戏的功能使它更有趣!.
 *
 * 如果想开始执行这个游戏，用户需要创建Game类的一个实例并调用“play”方法。
 *
 * Game类的实例将创建并初始化所有其他类:它创建所有房间，并将它们连接成迷宫；它创建解析器
 * 接收用户输入，并将用户输入转换成命令后开始运行游戏。
 *
 * @author  Michael Kölling and David J. Barnes
 * @version 1.0
 */
package cn.edu.whut.sept.zuul;

import java.io.InputStream;
import java.io.PrintStream;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;

public class Game
{
    /** 输入解析器，负责读取用户输入并生成命令对象. */
    private final Parser parser;

    /** 游戏信息输出流；默认是标准输出，测试时可注入其他打印流. */
    private final PrintStream out;

    /** 随机数生成器，用于随机放置魔法饼干等随机事件. */
    private final Random random;

    /** 玩家对象，保存玩家当前位置、随身物品和负重上限等状态. */
    private Player player;

    /** 游戏中所有房间的列表，便于随机选择目标房间. */
    private final List<Room> rooms = new ArrayList<>();

    /** 玩家走过的房间历史栈，栈顶为上一个所在房间，供 back 命令逐层回退. */
    private final Deque<Room> roomHistory = new ArrayDeque<>();

    /** 命令字到命令处理器的映射表，使用 LinkedHashMap 保持帮助信息的命令顺序. */
    private final Map<String, CommandHandler> commandHandlers = new LinkedHashMap<>();

    /**
     * 创建游戏并初始化内部数据和解析器，使用标准输入输出与玩家交互。
     */
    public Game()
    {
        this(System.in, System.out, new Random());
    }

    /**
     * 使用指定的输入流和输出流创建游戏，便于单元测试自动驱动游戏。
     *
     * @param input 用户命令输入流
     * @param out 游戏信息输出流
     */
    Game(InputStream input, PrintStream out)
    {
        this(input, out, new Random());
    }

    /**
     * 使用指定的输入输出流和随机数生成器创建游戏。
     *
     * @param input 用户命令输入流
     * @param out 游戏信息输出流
     * @param random 随机数生成器，不能为 {@code null}
     */
    Game(InputStream input, PrintStream out, Random random)
    {
        this.out = out;
        this.random = Objects.requireNonNull(random, "random must not be null");
        createRooms();
        parser = new Parser(input, out);
        createCommandHandlers();
    }

    /**
     * 创建所有房间对象并连接其出口用以构建迷宫，创建玩家对象并随机放置魔法饼干.
     *
     * <p>地图包含 6 个房间：outside（起点）、theater、pub、lab、office 以及
     * 传送房间 chamber。各普通房间之间通过对称的出口连接，保证玩家可以沿原路返回；
     * 玩家从 office 向东进入 chamber 后会被随机传送到另一个普通房间。</p>
     */
    private void createRooms()
    {
        Room outside, theater, pub, lab, office, chamber;

        // create the rooms
        outside = new Room("outside the main entrance of the university");
        theater = new Room("in a lecture theater");
        pub = new Room("in the campus pub");
        lab = new Room("in a computing lab");
        office = new Room("in the computing admin office");
        chamber = new Room("in a mysterious teleport chamber");

        rooms.add(outside);
        rooms.add(theater);
        rooms.add(pub);
        rooms.add(lab);
        rooms.add(office);
        rooms.add(chamber);

        // initialise room exits
        // 起点 outside 分别向东、南、西连接 theater、lab、pub
        outside.setExit("east", theater);
        outside.setExit("south", lab);
        outside.setExit("west", pub);

        // theater 只有向西的出口回到 outside
        theater.setExit("west", outside);

        // pub 只有向东的出口回到 outside
        pub.setExit("east", outside);

        // lab 向北回到 outside，向东通往 office
        lab.setExit("north", outside);
        lab.setExit("east", office);

        // office 向西回到 lab，向东通往传送房间 chamber
        office.setExit("west", lab);
        office.setExit("east", chamber);

        // chamber 是传送房间，与 office 之间留有出口用于进入；进入后会被随机传送
        chamber.setExit("west", office);
        chamber.setTransport(true);

        // 向房间中放置物品：不同房间可以放置任意数量的物品
        outside.addItem(new Item("book", "an old, dusty book bound in grey leather", 3));
        lab.addItem(new Item("laptop", "a heavy but sturdy laptop", 8));
        lab.addItem(new Item("notebook", "a small lined notebook", 2));
        office.addItem(new Item("cabinet", "a locked filing cabinet that cannot be moved", 30, false));

        // 创建玩家对象并设置起点房间
        player = new Player("Explorer", outside);

        // 在随机一个房间中放置魔法饼干
        placeMagicCookie();
    }

    /**
     * 在随机选定的普通房间（非传送房间）中放置一块魔法饼干。
     */
    private void placeMagicCookie()
    {
        List<Room> candidates = new ArrayList<>();
        for (Room room : rooms) {
            // 传送房间不放置魔法饼干，避免玩家无法停留拾取
            if (!room.isTransport()) {
                candidates.add(room);
            }
        }
        if (candidates.isEmpty()) {
            return;
        }
        Room target = candidates.get(random.nextInt(candidates.size()));
        target.addItem(new Item("cookie",
                "a magic cookie that looks delicious and increases your carrying capacity",
                1, true, true));
    }

    /**
     * 获取当前玩家对象，供命令处理器及单元测试访问玩家状态。
     *
     * @return 当前玩家对象
     */
    Player getPlayer()
    {
        return player;
    }

    /**
     * 获取游戏中所有房间的列表副本，供测试和随机事件使用。
     *
     * @return 房间列表副本
     */
    List<Room> getRooms()
    {
        return new ArrayList<>(rooms);
    }

    /**
     * 注册游戏支持的所有命令处理器.
     *
     * <p>每个命令由“命令字 + 处理器对象”组成。注册操作同时更新处理器映射表
     * 与解析器的合法命令字列表，因此帮助信息不会遗漏新命令。</p>
     */
    private void createCommandHandlers()
    {
        registerCommand("go", new GoCommand());
        registerCommand("quit", new QuitCommand());
        registerCommand("help", new HelpCommand());
        registerCommand("look", new LookCommand());
        registerCommand("back", new BackCommand());
        registerCommand("take", new TakeCommand());
        registerCommand("drop", new DropCommand());
        registerCommand("items", new ItemsCommand());
        registerCommand("eat", new EatCommand());
    }

    /**
     * 注册单个命令及其处理器.
     *
     * @param commandWord 命令字
     * @param handler 负责执行该命令的处理器
     */
    private void registerCommand(String commandWord, CommandHandler handler)
    {
        commandHandlers.put(commandWord, handler);
        parser.addCommandWord(commandWord);
    }

    /**
     *  游戏主控循环，直到用户输入退出命令后结束整个程序.
     *
     * <p>启动时先打印欢迎信息和初始房间描述，随后循环执行：
     * 读取命令 → 处理命令 → 判断是否结束。</p>
     */
    public void play()
    {
        printWelcome();

        // Enter the main command loop.  Here we repeatedly read commands and
        // execute them until the game is over.

        boolean finished = false;
        while (! finished) {
            Command command = parser.getCommand();
            finished = processCommand(command);
        }
        out.println("Thank you for playing.  Good bye.");
    }

    /**
     * 向用户输出欢迎信息.
     *
     * <p>欢迎信息之后会立即输出玩家初始所在房间的完整描述。</p>
     */
    private void printWelcome()
    {
        out.println();
        out.println("Welcome to the World of Zuul!");
        out.println("World of Zuul is a new, incredibly boring adventure game.");
        out.println("Type 'help' if you need help.");
        out.println();
        // 输出初始房间描述及出口信息
        out.println(player.getCurrentRoom().getLongDescription());
    }

    /**
     * 执行用户输入的游戏指令.
     *
     * <p>若命令对象本身无法识别，则直接输出提示并返回 {@code false}；
     * 否则从命令处理器映射表中查出命令字对应的 {@link CommandHandler}
     * 并委托其执行。新增命令只需注册新的处理器，无需修改本方法。</p>
     *
     * @param command 待处理的游戏指令，由解析器从用户输入内容生成.
     * @return 如果执行的是游戏结束指令，则返回true，否则返回false.
     */
    boolean processCommand(Command command)
    {
        // 命令字为 null 表示解析器未能识别该命令
        if(command.isUnknown()) {
            out.println("I don't know what you mean...");
            return false;
        }

        String commandWord = command.getCommandWord();
        // 根据命令字查找已注册的处理器；理论上已知命令字都应已注册
        CommandHandler handler = commandHandlers.get(commandWord);
        if (handler == null) {
            out.println("I don't know what you mean...");
            return false;
        }
        // 将命令交给对应处理器执行，由处理器返回是否结束游戏
        return handler.execute(this, command);
    }

    // implementations of user commands:

    /**
     * 执行help指令，在终端打印游戏帮助信息.
     * 此处会输出游戏中用户可以输入的命令列表
     */
    void printHelp()
    {
        out.println("You are lost. You are alone. You wander");
        out.println("around at the university.");
        out.println();
        out.println("Your command words are:");
        // 命令列表由解析器委托 CommandWords 生成，避免帮助文本与合法命令表脱节
        out.println(parser.getCommandList());
    }

    /**
     * 执行look指令，重新输出当前房间的描述、出口和物品信息。
     */
    void look()
    {
        out.println(player.getCurrentRoom().getLongDescription());
    }

    /**
     * 执行take指令，从当前房间拾取指定名称的物品放入玩家背包。
     *
     * <p>依次检查：命令是否带物品名称、房间中是否存在该物品、物品是否可拾取、
     * 玩家携带后是否超重；全部通过后才把物品从房间移入玩家背包。</p>
     *
     * @param command take 命令对象，第二个单词为物品名称
     */
    void takeItem(Command command)
    {
        if (!command.hasSecondWord()) {
            out.println("Take what?");
            return;
        }
        String itemName = command.getSecondWord();
        Room currentRoom = player.getCurrentRoom();
        Item item = currentRoom.findItem(itemName);
        if (item == null) {
            out.println("There is no " + itemName + " here.");
            return;
        }
        if (!item.canBePickedUp()) {
            out.println("You cannot pick up the " + item.getName() + ".");
            return;
        }
        if (!player.canCarry(item)) {
            out.println("The " + item.getName() + " is too heavy! You can carry at most "
                    + player.getMaxWeight() + " units, and your current load is "
                    + player.getTotalWeight() + ".");
            return;
        }
        // 从房间移除物品并放入玩家背包
        currentRoom.removeItem(item.getName());
        player.pickUp(item);
        out.println("You take the " + item.getName() + " (weight: " + item.getWeight()
                + "). Current load: " + player.getTotalWeight() + "/" + player.getMaxWeight() + ".");
    }

    /**
     * 执行drop指令，将玩家携带的指定物品或全部物品丢到当前房间。
     *
     * @param command drop 命令对象，第二个单词为物品名称或 {@code all}
     */
    void dropItem(Command command)
    {
        if (!command.hasSecondWord()) {
            out.println("Drop what?");
            return;
        }
        String itemName = command.getSecondWord();
        Room currentRoom = player.getCurrentRoom();

        // drop all：一次性丢弃背包中的全部物品
        if ("all".equalsIgnoreCase(itemName)) {
            List<Item> dropped = player.dropAll();
            if (dropped.isEmpty()) {
                out.println("You are not carrying anything.");
                return;
            }
            StringBuilder names = new StringBuilder();
            for (Item item : dropped) {
                currentRoom.addItem(item);
                if (names.length() > 0) {
                    names.append(", ");
                }
                names.append(item.getName());
            }
            out.println("You drop all your items: " + names + ".");
            return;
        }

        // drop <item>：丢弃指定名称的物品
        Item item = player.removeItem(itemName);
        if (item == null) {
            out.println("You are not carrying the " + itemName + ".");
            return;
        }
        currentRoom.addItem(item);
        out.println("You drop the " + item.getName() + ".");
    }

    /**
     * 执行items指令，输出当前房间内所有物品及总重量，以及玩家随身物品及总重量。
     */
    void showItems()
    {
        Room currentRoom = player.getCurrentRoom();

        out.println("Items in the room:");
        if (currentRoom.getItems().isEmpty()) {
            out.println("  none");
        } else {
            for (Item item : currentRoom.getItems()) {
                out.println("  - " + item.getDetail());
            }
        }
        out.println("Total room weight: " + currentRoom.getTotalWeight());

        out.println("Items you are carrying:");
        if (player.getInventory().isEmpty()) {
            out.println("  none");
        } else {
            for (Item item : player.getInventory()) {
                out.println("  - " + item.getDetail());
            }
        }
        out.println("Total carried weight: " + player.getTotalWeight() + " / " + player.getMaxWeight());
    }

    /**
     * 执行eat指令，吃掉玩家携带的魔法饼干以增加负重上限。
     *
     * @param command eat 命令对象，第二个单词应为 {@code cookie}
     */
    void eat(Command command)
    {
        if (!command.hasSecondWord()) {
            out.println("Eat what?");
            return;
        }
        if (!"cookie".equalsIgnoreCase(command.getSecondWord())) {
            out.println("You can only eat a magic cookie.");
            return;
        }
        Item cookie = player.findItem("cookie");
        if (cookie == null) {
            out.println("You don't have a magic cookie.");
            return;
        }
        if (!cookie.isMagicCookie()) {
            out.println("That cookie is not magical.");
            return;
        }
        if (player.eatMagicCookie()) {
            out.println("You eat the magic cookie! Your carrying capacity increases to "
                    + player.getMaxWeight() + ".");
        }
    }

    /**
     * 执行go指令，向房间的指定方向出口移动，如果该出口连接了另一个房间，则会进入该房间，
     * 否则打印输出错误提示信息.
     *
     * @param command go 命令对象，其第二个单词应为要前往的方向
     */
    void goRoom(Command command)
    {
        // 缺少第二个单词时无法确定移动方向
        if(!command.hasSecondWord()) {
            // if there is no second word, we don't know where to go...
            out.println("Go where?");
            return;
        }

        String direction = command.getSecondWord();

        // Try to leave current room.
        // 查询当前房间在该方向上是否存在出口
        Room currentRoom = player.getCurrentRoom();
        Room nextRoom = currentRoom.getExit(direction);

        if (nextRoom == null) {
            out.println("There is no door!");
        }
        else {
            // 移动成功：把移动前的房间压入历史栈，再更新玩家位置
            roomHistory.push(currentRoom);
            player.moveTo(nextRoom);

            // 如果进入的是传送房间，则随机传送到另一个房间（不会停留在传送房间）
            if (nextRoom.isTransport()) {
                teleportPlayer(currentRoom, nextRoom);
            }
            out.println(player.getCurrentRoom().getLongDescription());
        }
    }

    /**
     * 将玩家从传送房间随机传送到另一个普通房间。
     *
     * <p>候选目的地排除传送房间本身以及进入传送房间前的出发房间，
     * 从而保证传送后位置确实发生变化且不会再次触发传送。出发房间已经
     * 由 {@link #goRoom(Command)} 压入历史栈，因此传送后执行 {@code back}
     * 可以回到传送前的房间。</p>
     *
     * @param departure 进入传送房间前所在的房间
     * @param transportRoom 玩家刚刚进入的传送房间
     */
    private void teleportPlayer(Room departure, Room transportRoom)
    {
        List<Room> candidates = new ArrayList<>();
        for (Room room : rooms) {
            if (room != transportRoom && room != departure) {
                candidates.add(room);
            }
        }
        if (candidates.isEmpty()) {
            return;
        }
        Room destination = candidates.get(random.nextInt(candidates.size()));
        out.println("The teleport chamber hums with energy... you are teleported away!");
        player.moveTo(destination);
    }

    /**
     * 执行back指令，将玩家带回上一个到过的房间。
     *
     * <p>每次成功移动都会把出发房间压入历史栈，因此重复执行 back 可以逐层
     * 回退到之前的房间；当历史栈为空（已在起点且没有更早记录）时给出提示。</p>
     *
     * @param command back 命令对象，不允许携带第二个单词
     */
    void goBack(Command command)
    {
        if (command.hasSecondWord()) {
            out.println("Back what?");
            return;
        }
        if (roomHistory.isEmpty()) {
            out.println("You are at the start of your journey. You cannot go back.");
            return;
        }
        // 弹出上一个房间并将玩家移动回该房间
        player.moveTo(roomHistory.pop());
        out.println(player.getCurrentRoom().getLongDescription());
    }

    /**
     * 执行Quit指令，用户退出游戏。如果用户在命令中输入了其他参数，则进一步询问用户是否真的退出.
     *
     * @param command quit 命令对象
     * @return 如果游戏需要退出则返回true，否则返回false.
     */
    boolean quit(Command command)
    {
        if(command.hasSecondWord()) {
            // quit 后带有多余参数时视为无效指令，不退出游戏
            out.println("Quit what?");
            return false;
        }
        else {
            return true;  // signal that we want to quit
        }
    }
}

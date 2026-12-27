# 软件工程实践一实训报告：World of Zuul 代码规范、重构与功能扩充

> 姓名：________　学号：________

- 个人仓库：<https://github.com/cjkhaha1993/world-of-zuul-1-template>
- 开发语言：Java 8（JDK 1.8）
- 开发工具：Git、javac/java、JUnit 4.13.2
- 线上仓库：<https://github.com/cjkhaha1993/world-of-zuul-1-template>

## 一、样例工程代码结构分析

### 1.1 工程概况

`world-of-zuul` 是一个基于文本交互的冒险游戏样例工程。程序启动后，玩家位于大学校门外的起点房间，可以通过输入命令在由若干房间组成的地图上移动、查看帮助或退出游戏。初始样例工程源代码位于 `src/cn/edu/whut/sept/zuul` 目录下，共包含 6 个 Java 类：

| 类 | 职责 |
| --- | --- |
| `Main` | 程序入口，创建 `Game` 实例并调用 `play()` 启动游戏 |
| `Game` | 游戏主控类，负责创建并连接房间、维护当前房间状态、读取并分派用户命令 |
| `Parser` | 输入解析器，读取用户输入的一行文本并拆分为 `Command` 对象 |
| `CommandWords` | 保存所有合法命令字，提供命令合法性判断与命令列表输出 |
| `Command` | 命令数据对象，保存命令字和可选的第二个单词（参数） |
| `Room` | 房间对象，保存房间描述和按方向索引的出口表 |

### 1.2 初始类图（UML）

```mermaid
classDiagram
    class Main {
        +main(String[] args)
    }
    class Game {
        -Parser parser
        -Room currentRoom
        +Game()
        +play()
        -createRooms()
        -printWelcome()
        -processCommand(Command command) boolean
        -printHelp()
        -goRoom(Command command)
        -quit(Command command) boolean
    }
    class Parser {
        -CommandWords commands
        -Scanner reader
        +Parser()
        +getCommand() Command
        +showCommands()
    }
    class CommandWords {
        -String[] validCommands
        +CommandWords()
        +isCommand(String aString) boolean
        +showAll()
    }
    class Command {
        -String commandWord
        -String secondWord
        +Command(String firstWord, String secondWord)
        +getCommandWord() String
        +getSecondWord() String
        +isUnknown() boolean
        +hasSecondWord() boolean
    }
    class Room {
        -String description
        -HashMap~String, Room~ exits
        +Room(String description)
        +setExit(String direction, Room neighbor)
        +getShortDescription() String
        +getLongDescription() String
        -getExitString() String
        +getExit(String direction) Room
    }

    Main ..> Game : 创建并启动
    Game *-- Parser : 组合
    Game --> Room : currentRoom
    Game ..> Command : 处理
    Parser *-- CommandWords : 组合
    Parser ..> Command : 解析生成
    CommandWords ..> Command : 判断命令字
    Room "1" --> "0..*" Room : exits
```

### 1.3 运行流程

1. `Main.main()` 创建 `Game` 对象。
2. `Game` 构造方法调用 `createRooms()` 创建 5 个房间（`outside`、`theater`、`pub`、`lab`、`office`），建立房间之间的出口连接，并把玩家起点设为 `outside`；随后创建 `Parser`。
3. `Game.play()` 打印欢迎信息和当前房间的完整描述，然后进入循环：调用 `Parser.getCommand()` 读取并解析一行输入，再调用 `processCommand()` 执行命令，直到玩家输入 `quit`。
4. `Parser.getCommand()` 读取一行输入并最多取前两个单词，命令字是否合法由 `CommandWords.isCommand()` 判断；合法时生成 `Command(word1, word2)`，否则生成 `Command(null, word2)`。
5. `Game.processCommand()` 对未知命令输出提示，对 `help`、`go`、`quit` 分别调用对应处理方法；`go` 命令根据方向在当前房间的出口表中查找下一个房间并更新 `currentRoom`。

### 1.4 样例工程中可改进的设计点

1. **命令分派依赖 `if-else` 链**：`Game.processCommand()` 通过连续的 `if-else` 判断命令字，每增加一个命令都要修改该方法，违反开闭原则，方法会越来越臃肿。
2. **命令字定义与命令处理逻辑分散**：`CommandWords` 中的命令字数组、`Game` 中的分支判断以及帮助文本需要人工保持一致，容易遗漏。
3. **房间不支持物品**：`Room` 只有描述和出口，无法存放任意数量的物品，也没有 `look` 命令供玩家重新查看当前房间。
4. **缺少独立的玩家对象**：当前位置、未来要增加的背包物品和负重上限等玩家状态都堆在 `Game` 中，不利于职责划分和后续扩展。
5. **缺少移动历史记录**：玩家无法通过 `back` 命令返回上一个房间。
6. **游戏逻辑与标准输入输出硬编码耦合**：`Game` 和 `Parser` 直接使用 `System.in` / `System.out`，不利于自动化测试。

## 二、代码规范与 Javadoc 标注

按照 Javadoc 规范，对样例工程中所有源代码文件补充了注释，覆盖包、类、字段、方法、参数、返回值和关键语句等层次：

- 新增 `package-info.java`，描述整个 `cn.edu.whut.sept.zuul` 包的组成与职责。
- 为 `Main`、`Command`、`CommandWords`、`Parser`、`Room`、`Game` 全部类和方法补充 Javadoc，使用 `@param`、`@return`、`@author` 等标准标签。
- 在 `Game.createRooms()`、`processCommand()`、`goRoom()` 等方法内部补充关键代码段注释，说明分支含义与数据变化。
- 后续新增的 `Item`、`Player`、`CommandHandler` 及所有命令处理器类同样均带有完整 Javadoc。
- 使用 `javadoc -Xdoclint:all` 对全部源码进行文档检查，检查通过（无错误和警告）。

## 三、命令分派重构

### 3.1 问题分析

原 `Game.processCommand()` 使用如下过程式分支：

```java
if (commandWord.equals("help")) {
    printHelp();
} else if (commandWord.equals("go")) {
    goRoom(command);
} else if (commandWord.equals("quit")) {
    wantToQuit = quit(command);
}
```

其问题在于：

- 每增加一个命令都要修改 `Game.processCommand()`，核心方法不断膨胀；
- 命令处理逻辑全部集中在 `Game` 中，各类职责不清；
- 命令字表、帮助文本与分支判断分散在不同位置，容易不一致；
- 无法针对单个命令独立测试。

### 3.2 解决思路

采用“命令对象 + 注册表”的方式对命令分派进行模块化：

1. 定义 `CommandHandler` 函数式接口，声明 `boolean execute(Game game, Command command)`，返回该命令是否结束游戏。
2. 每个命令对应一个独立的处理器类：`GoCommand`、`HelpCommand`、`QuitCommand`、`LookCommand`、`BackCommand`、`TakeCommand`、`DropCommand`、`ItemsCommand`、`EatCommand`，每个类只负责一个命令的逻辑。
3. `Game` 使用 `LinkedHashMap<String, CommandHandler>` 建立命令字到处理器的映射表，并通过私有方法 `registerCommand()` 统一注册。
4. 注册命令时同步调用 `Parser.addCommandWord()` 更新 `CommandWords`，使 `help` 命令的命令列表自动包含新命令，避免帮助信息与合法命令表脱节。
5. 重构后的 `processCommand()` 只做“未知命令检查 + 查表 + 委托执行”：

```java
boolean processCommand(Command command)
{
    if (command.isUnknown()) {
        out.println("I don't know what you mean...");
        return false;
    }
    CommandHandler handler = commandHandlers.get(command.getCommandWord());
    if (handler == null) {
        out.println("I don't know what you mean...");
        return false;
    }
    return handler.execute(this, command);
}
```

新增命令时只需两步：新增一个实现 `CommandHandler` 的类；在 `Game.createCommandHandlers()` 中增加一行 `registerCommand("xxx", new XxxCommand());`，无需修改 `processCommand()`，满足开闭原则。

### 3.3 可测试性改进

为方便单元测试，将原本硬编码的 `System.in` / `System.out` 改为可注入：

- `Parser` 增加 `Parser(InputStream input, PrintStream out)` 构造方法，提示符输出到注入的输出流；输入流耗尽时自动返回 `quit` 命令，避免测试脚本输入结束时死循环。
- `Game` 增加 `Game(InputStream input, PrintStream out)` 与 `Game(InputStream input, PrintStream out, Random random)` 构造方法，内部所有输出统一通过 `out` 完成。
- `CommandWords` 不再直接打印，而是通过 `getCommandString()` 生成命令列表文本，由 `Game` 负责输出，降低界面输出与命令定义的耦合。
- `processCommand()`、`getPlayer()`、`getRooms()` 设为包级可见，便于测试直接驱动和断言状态。

## 四、功能扩充

在重构的基础上完成了 4 项功能扩充，并集成到游戏主流程中。

### 4.1 房间物品管理、Item 类与 look 命令

- 新增 `Item` 类，包含名称、描述、重量、是否可拾取、是否为魔法饼干等属性；构造时对空名称和负重量进行校验。
- `Room` 内部使用 `List<Item>` 保存任意数量的物品，提供 `addItem()`、`removeItem()`、`findItem()`、`getItems()`、`getTotalWeight()`、`getItemString()` 等方法，物品名称查找不区分大小写。
- `Room.getLongDescription()` 在原有房间描述与出口信息之后追加物品列表，使玩家进入房间或使用 `look` 时可以看到房间内全部物品的名称、描述和重量。
- 新增 `LookCommand` 并注册 `look` 命令，可随时重新查看当前房间信息。
- 初始地图中放置了：`outside` 的 `book`（3）、`lab` 的 `laptop`（8）和 `notebook`（2）、`office` 中不可拾取的 `cabinet`（30）。

### 4.2 基于栈的 back 命令

- `Game` 新增 `Deque<Room> roomHistory = new ArrayDeque<>()` 作为历史栈。
- 每次通过 `go` 成功进入新房间前，把出发房间压栈；无效移动不会压栈。
- 新增 `BackCommand` 并注册 `back` 命令：执行 `goBack()` 时从栈顶弹出一个房间并让玩家返回；重复使用会逐层回退，直到回到起点且栈为空；栈为空时输出提示；若 `back` 带有额外参数则输出 `Back what?`。

### 4.3 Player 类、背包、负重限制与魔法饼干

- 新增 `Player` 类，保存姓名、当前所在房间、随身物品列表和负重上限，默认负重上限为 10；提供 `moveTo()`、`pickUp()`、`removeItem()`、`dropAll()`、`canCarry()`、`getTotalWeight()`、`increaseMaxWeight()`、`eatMagicCookie()` 等方法。
- `Game` 不再直接保存 `currentRoom`，改为持有 `Player` 对象，玩家的位置、背包和负重均由 `Player` 管理。
- 新增命令：
  - `take <item>`：检查物品存在、可拾取和是否超重；超重时给出当前负重与上限提示，物品保留在房间中。
  - `drop <item>` / `drop all`：把指定物品或背包中全部物品放回当前房间。
  - `items`：分别列出当前房间内物品与总重量、玩家随身物品与总重量及负重上限。
  - `eat cookie`：只有当玩家背包中有魔法饼干时才能吃掉，吃掉后移除饼干并将负重上限从 10 提升到 20。
- 魔法饼干在每次游戏初始化时随机放置在一个普通房间中（不会放在传送房间），玩家需要先找到并 `take cookie`，再执行 `eat cookie`。
- `drop all` 在背包为空时会提示 `You are not carrying anything.`。

### 4.4 随机传送房间

- `Room` 增加 `transport` 标记及 `setTransport()` / `isTransport()` 方法。
- 地图新增传送房间 `chamber`（`in a mysterious teleport chamber`），与 `office` 东侧相连，并设置为传送房间。
- 玩家从 `office` 向东进入 `chamber` 时，`Game.goRoom()` 调用 `teleportPlayer()`，从所有既不是传送房间、也不是出发房间的普通房间中随机选择一个作为目的地，并输出传送提示与目的地描述。
- 由于进入传送房间前已将出发房间压入历史栈，传送后执行 `back` 可以回到传送前的房间；传送房间不会加入历史栈，也不会再次触发传送。
- 魔法饼干随机放置时已排除传送房间。

### 4.5 最终类图（UML）

```mermaid
classDiagram
    class Main {
        +main(String[] args)
    }
    class Game {
        -Parser parser
        -PrintStream out
        -Random random
        -Player player
        -List~Room~ rooms
        -Deque~Room~ roomHistory
        -Map~String, CommandHandler~ commandHandlers
        +Game()
        +play()
        ~processCommand(Command command) boolean
        ~getPlayer() Player
        ~getRooms() List~Room~
        -createRooms()
        -placeMagicCookie()
        -createCommandHandlers()
        -registerCommand(String commandWord, CommandHandler handler)
        ~printHelp()
        ~look()
        ~takeItem(Command command)
        ~dropItem(Command command)
        ~showItems()
        ~eat(Command command)
        ~goRoom(Command command)
        -teleportPlayer(Room departure, Room transportRoom)
        ~goBack(Command command)
        ~quit(Command command) boolean
    }
    class Parser {
        -CommandWords commands
        -Scanner reader
        -PrintStream out
        +Parser()
        +Parser(InputStream input, PrintStream out)
        +addCommandWord(String commandWord)
        +getCommand() Command
        +getCommandList() String
    }
    class CommandWords {
        -List~String~ validCommands
        +addCommand(String commandWord)
        +isCommand(String aString) boolean
        +getCommandString() String
    }
    class Command {
        -String commandWord
        -String secondWord
        +Command(String firstWord, String secondWord)
        +getCommandWord() String
        +getSecondWord() String
        +isUnknown() boolean
        +hasSecondWord() boolean
    }
    class CommandHandler {
        <<interface>>
        +execute(Game game, Command command) boolean
    }
    class GoCommand
    class HelpCommand
    class QuitCommand
    class LookCommand
    class BackCommand
    class TakeCommand
    class DropCommand
    class ItemsCommand
    class EatCommand
    class Player {
        -String name
        -Room currentRoom
        -List~Item~ inventory
        -int maxWeight
        +Player(String name, Room currentRoom)
        +Player(String name, Room currentRoom, int maxWeight)
        +getName() String
        +getCurrentRoom() Room
        +moveTo(Room room)
        +getMaxWeight() int
        +increaseMaxWeight(int delta)
        +getInventory() List~Item~
        +getTotalWeight() int
        +canCarry(Item item) boolean
        +pickUp(Item item) boolean
        +findItem(String name) Item
        +hasItem(String name) boolean
        +removeItem(String name) Item
        +dropAll() List~Item~
        +eatMagicCookie() boolean
    }
    class Room {
        -String description
        -HashMap~String, Room~ exits
        -List~Item~ items
        -boolean transport
        +Room(String description)
        +setExit(String direction, Room neighbor)
        +setTransport(boolean transport)
        +isTransport() boolean
        +addItem(Item item)
        +findItem(String name) Item
        +removeItem(String name) Item
        +getItems() List~Item~
        +getTotalWeight() int
        +getShortDescription() String
        +getLongDescription() String
        +getItemString() String
        +getExit(String direction) Room
    }
    class Item {
        -String name
        -String description
        -int weight
        -boolean pickable
        -boolean magicCookie
        +Item(String name, String description, int weight)
        +Item(String name, String description, int weight, boolean pickable)
        +Item(String name, String description, int weight, boolean pickable, boolean magicCookie)
        +getName() String
        +getDescription() String
        +getWeight() int
        +canBePickedUp() boolean
        +isMagicCookie() boolean
        +getDetail() String
    }

    Main ..> Game : 创建并启动
    Game *-- Parser
    Game *-- Player
    Game o-- Room : rooms
    Game o-- CommandHandler : commandHandlers
    Game ..> Command : 处理
    Parser *-- CommandWords
    Parser ..> Command : 生成
    Player o-- Item : inventory
    Player --> Room : currentRoom
    Room o-- Item : items
    Room "1" --> "0..*" Room : exits
    GoCommand ..|> CommandHandler
    HelpCommand ..|> CommandHandler
    QuitCommand ..|> CommandHandler
    LookCommand ..|> CommandHandler
    BackCommand ..|> CommandHandler
    TakeCommand ..|> CommandHandler
    DropCommand ..|> CommandHandler
    ItemsCommand ..|> CommandHandler
    EatCommand ..|> CommandHandler
```

> `Game` 中的 `roomHistory`（`ArrayDeque`）用于记录移动路径，属于标准库容器，为保持类图清晰未单独展开。

### 4.6 命令一览

| 命令 | 功能 |
| --- | --- |
| `help` | 显示帮助和所有可用命令 |
| `go <direction>` | 沿指定方向出口移动 |
| `look` | 查看当前房间描述、出口和物品 |
| `back` | 返回上一个房间，可连续使用逐层回退 |
| `take <item>` | 拾取当前房间中的物品，超重或不可拾取时提示 |
| `drop <item>` / `drop all` | 丢弃指定物品或全部随身物品 |
| `items` | 查看房间物品与总重量、随身物品与总重量 |
| `eat cookie` | 吃掉魔法饼干，负重上限增加 10 |
| `quit` | 退出游戏 |

## 五、单元测试

### 5.1 测试环境与结构

- 测试框架：JUnit 4.13.2 + Hamcrest Core 1.3，依赖 jar 位于 `lib/` 目录。
- 测试源码目录：`test/cn/edu/whut/sept/zuul/`，共 7 个测试类和 1 个测试辅助类 `TestSupport`。
- `TestSupport` 通过内存输入流/输出流驱动 `Game` 与 `Parser`，不依赖真实控制台，测试结果可重复。
- 运行方式：`.\scripts\run-tests.ps1`；同时添加了 `.github/workflows/ci.yml`，在每次 push 到 master 时自动编译并执行全部单元测试。

### 5.2 测试用例清单

| 测试类 | 测试数量 | 覆盖内容 |
| --- | --- | --- |
| `CommandParsingTest` | 12 | `Command` 数据对象、`CommandWords` 动态注册与去重、`Parser` 正常/异常/空行/输入结束解析 |
| `GameBasicTest` | 9 | `help`、`go`、`quit`、未知命令、EOF 自动退出、重构后的处理器分派 |
| `ItemRoomTest` | 12 | `Item` 属性与校验、`Room` 任意数量物品增删查与总重量、`look` 命令 |
| `BackCommandTest` | 6 | 单步回退、连续回退到起点、起点回退提示、多余参数、无效移动不污染历史 |
| `PlayerTest` | 15 | 玩家姓名/房间/负重上限、移动、拾取/丢弃、不可拾取与超重拒绝、边界重量、`drop all`、魔法饼干 |
| `InventoryCommandTest` | 15 | `take`/`drop`/`items`/`eat cookie` 全部正常与异常分支、魔法饼干随机位置、加重后拾取更重物品 |
| `TransportRoomTest` | 8 | 传送标记、唯一传送房间、进入传送后随机落点、随机种子可复现、多种子稳定、传送后 `back`、饼干不落入传送房间 |
| **合计** | **77** | 覆盖重构与全部功能扩充 |

### 5.3 测试结果

使用 `.\scripts\run-tests.ps1` 在本地多次运行（含不同随机种子），结果稳定：

```text
JUnit version 4.13.2
.............................................................................
Time: 0.032

OK (77 tests)
```

## 六、运行方式

### 6.1 直接编译运行（命令行）

在项目根目录执行（以 Git Bash / Linux 为例）：

```bash
mkdir -p build/classes
find src -name "*.java" > sources.txt
javac -encoding UTF-8 -d build/classes @sources.txt
java -cp build/classes cn.edu.whut.sept.zuul.Main
```

PowerShell 用户可以直接运行测试脚本（同时会编译源码）：

```powershell
.\scripts\run-tests.ps1
```

若只想启动游戏，可在编译后执行：

```powershell
java -cp build\classes cn.edu.whut.sept.zuul.Main
```

### 6.2 交互示例

```text
> help
> go south
> items
> take notebook
> go north
> take book
> items
> drop all
> go east
> go west
> back
> quit
```

## 七、开发过程与版本记录

本项目按照“分析设计 → Javadoc 注释 → 重构 → 功能扩充 → 单元测试 → CI → 报告”的阶段推进，每一阶段都拆分为多个独立提交并及时推送到 GitHub 个人仓库，未采用一次性提交的方式。主要提交记录如下：

| 阶段 | 提交说明 |
| --- | --- |
| 结构分析 | `docs: 添加样例工程结构分析报告初稿` |
| Javadoc 注释 | `docs: 为 Command、CommandWords 和 Parser 补充 Javadoc 注释` |
| Javadoc 注释 | `docs: 为 Main、Room 与包声明补充 Javadoc 注释` |
| Javadoc 注释 | `docs: 完善 Game 类 Javadoc 注释与关键语句说明` |
| 命令分派重构 | `refactor: 引入 CommandHandler 接口和命令注册表替代 if-else 分派` |
| 可测试性重构 | `refactor: 为 Game 和 Parser 注入输入输出流并开放 processCommand 供测试` |
| 测试基础设施 | `test: 引入 JUnit 并添加命令解析与基础命令单元测试` |
| 持续集成 | `ci: 添加自动编译与单元测试的 GitHub Actions 工作流` |
| 功能扩充 1 | `feat: 新增 Item 类并支持房间存放物品与 look 命令` |
| 功能测试 1 | `test: 添加物品、房间物品管理与 look 命令单元测试` |
| 功能扩充 2 | `feat: 基于历史栈实现 back 命令支持逐层回退房间` |
| 功能测试 2 | `test: 添加 back 命令回退与异常输入单元测试` |
| 玩家模型重构 | `refactor: 引入 Player 类管理玩家位置、随身物品与负重上限` |
| 功能测试 3a | `test: 添加 Player 位置、背包与负重限制单元测试` |
| 功能扩充 3b | `feat: 实现 take/drop/items 命令与魔法饼干 eat cookie 功能` |
| 功能测试 3b | `test: 添加 take/drop/items/eat 命令与魔法饼干测试` |
| 功能扩充 4 | `feat: 增加随机传送房间并支持从办公室进入传送` |
| 功能测试 4 | `test: 添加传送房间随机传送与回退行为单元测试` |
| 报告完善 | `docs: 完善 REPORT.md 记录重构、功能扩充与测试结果` |

## 八、总结与可继续改进之处

本次实训完成了样例工程的结构分析、全量 Javadoc 标注、命令分派重构、4 项功能扩充（房间物品与 `look`、历史栈 `back`、`Player` 背包与魔法饼干、随机传送房间）以及 77 个单元测试用例。通过重构，命令分派从 `if-else` 链变为“处理器类 + 注册表”，新增命令无需改动分派主逻辑；通过提取 `Player`、`Item` 等类，玩家状态和物品模型职责更清晰；通过输入输出注入与 JUnit 测试，游戏核心逻辑可以自动验证。

后续可以继续改进的方向：

- 进一步支持多玩家或网络模式时，可以让 `Game` 持有多个 `Player` 并通过 `Player` 各自的房间、背包状态管理，现有 `Player` 设计已经为此打下基础；
- 可将魔法饼干随机放置、传送目的地等随机行为全部通过注入的 `Random` 控制，以便做更细粒度的可复现测试（目前 `Game` 已支持注入 `Random`）；
- 可将房间出口顺序从 `HashMap` 改为 `LinkedHashMap`，使 `Exits:` 输出顺序稳定，便于展示和断言；
- 可继续增加存档/读档功能，把 `Player`、房间物品状态和移动历史持久化到文件或数据库。

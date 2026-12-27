# 软件工程实践一实训报告：World of Zuul 代码规范、重构与功能扩充

- 个人仓库：<https://github.com/cjkhaha1993/world-of-zuul-1-template>
- 开发语言：Java 8
- 开发工具：JDK 1.8、Git

## 一、样例工程代码结构分析

### 1.1 工程概况

`world-of-zuul` 是一个基于文本交互的冒险游戏样例工程。程序启动后，玩家位于大学校门外的起点房间，可以通过输入命令在由若干房间组成的地图上移动、查看帮助或退出游戏。样例工程源代码位于 `src/cn/edu/whut/sept/zuul` 目录下，共包含 6 个 Java 类：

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

> 本报告将在后续开发过程中，随着命令分派重构、功能扩充和单元测试的完成继续补充。

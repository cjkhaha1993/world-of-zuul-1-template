/**
 * “World of Zuul”文本冒险游戏的样例工程包。
 *
 * <p>本包实现了一个基于文本交互的探险游戏：玩家可以在由多个房间组成的
 * 地图中移动、查看周围环境并输入命令与游戏交互。样例工程的核心组成如下：</p>
 * <ul>
 *   <li>{@link cn.edu.whut.sept.zuul.Main}：程序入口，创建游戏并启动主循环；</li>
 *   <li>{@link cn.edu.whut.sept.zuul.Game}：游戏主控类，负责创建房间地图、维护游戏状态并分派命令；</li>
 *   <li>{@link cn.edu.whut.sept.zuul.Parser}：输入解析器，把用户输入的文本转换为命令对象；</li>
 *   <li>{@link cn.edu.whut.sept.zuul.CommandWords}：合法命令字集合；</li>
 *   <li>{@link cn.edu.whut.sept.zuul.Command}：解析后的命令数据对象；</li>
 *   <li>{@link cn.edu.whut.sept.zuul.Room}：房间类，保存房间描述及出口信息。</li>
 * </ul>
 *
 * @version 1.0
 */
package cn.edu.whut.sept.zuul;

# MiniDB

一个使用 Java 实现的迷你数据库（MiniDB），包含客户端/服务端通信、SQL 解析与执行、事务管理、数据管理（持久化/恢复）、页面缓存与 B+Tree 索引等模块。

## 功能概览

- `create table`：建表（支持字段类型、以及可选索引）
- `insert` / `delete` / `update`
- `select`（带 `where` 条件）
- `begin` / `commit` / `abort`（事务语义）
- `show`：展示当前状态（由实现决定输出）

## 环境要求

- JDK 11+
- Maven 3+

## 编译（跳过测试）

```bash
mvn -q -DskipTests package
```

## 启动服务端（创建数据库文件）

服务端启动后会监听 `127.0.0.1:9999`。

> 注意：`-create/-open` 里的 `DBPath` 是“文件前缀”（实现会自动拼接 `.xid/.log/.db` 等后缀）。

```bash
mvn -q -DskipTests exec:java -Dexec.mainClass="top.jared.minidb.backend.Launcher" -Dexec.args="-create ./mydb"
```

## 启动客户端（交互式命令行）

在另一个终端执行：

```bash
mvn -q -DskipTests exec:java -Dexec.mainClass="top.jared.minidb.client.Launcher"
```

客户端会进入类似：

`:> `  

输入 `exit` 或 `quit` 退出。

## SQL 示例

```sql
create table student id int32, name string, uid int64, (index name id uid)
insert into student values 1 "Alice" 10
select name, id, uid from student where id = 1
update student set name = "Alice2" where id = 1
delete from student where id = 1
show
```

## 运行时生成文件

程序会在你指定的 `DBPath` 前缀下生成类似：

- `*.xid`（事务/元信息）
- `*.log`（日志）
- `*.db`（数据页/表数据）

这些文件一般不需要提交到 GitHub。

## 测试

如果你需要只验证“能编译通过”：

```bash
mvn -q -DskipTests test
```

完整 `mvn test` 会跑大量用例，可能耗时较长，且可能存在个别用例断言失败（当前实现版本）。


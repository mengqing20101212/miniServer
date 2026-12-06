# Award 与 Consume

## 一个玩家上行包，一次内存事务

通过 `gameHandlerRegister` 注册后，控制器按平常方式写业务。框架在进入处理器前开启事务。以下示例中，扣完碎片后创建英雄抛异常，碎片会恢复，客户端也收不到本次扣款或新增英雄的推送。

```java
Consume cost = Consume.create(config.heroDebris, config.unlockFragments);
if (!cost.isEnoughAndCost(player, ChangeReason.HERO_UNLOCK)) {
    player.sendErrorCode(Cmd.CMD.CS_HeroUnlock, ErrorMsg.ErrorCode.RESOURCE_NOT_ENOUGH);
    return;
}
Award.create().addHero(config.id).award(player, ChangeReason.HERO_UNLOCK);
```

直接写 `playerEntry.setLevel(10)`、`hero.setStar(3)`、`resource.setAmount(100L)` 也会自动记录旧值。持久化继续沿用原有玩家实体注册流程。

| 处理器结束方式 | 框架动作 |
| --- | --- |
| 正常结束，包括普通 return | 确认内存修改，保存层接收批次后发送成功响应、推送和审计日志。 |
| 抛出异常 | 按倒序恢复本包改动，丢弃成功响应和推送，由路由记录异常。 |
| 调用 sendErrorCode 返回非 Ok，或 sendMsg 返回 ErrorCode 类型的非 Ok result | 标记本包失败，处理器退出后先撤销，再发送错误响应。 |

失败分支应发送错误响应并立即返回，或让异常传出处理器。框架无法从吞掉异常后的普通 return 判断失败。提前发出的成功响应也会等待处理器完成。

### 看代码时常用的名字

| 代码名 | 中文含义 | 什么时候用 |
| --- | --- | --- |
| `Award` / `Consume` | 发奖励 / 扣资源 | 玩法里直接调用，失败时按协议返回错误码。 |
| `TransactionList` / `TransactionMap` | 能回滚的列表 / 键值表 | 模块里存英雄列表、资源数量等可变数据。 |
| `PersistenceScope` | 一批数据的保存范围 | 框架在这里决定何时保存，以及何时发消息。 |
| `UndoLog` | 撤销日志 | 记录修改前的值，失败时从最后一条开始恢复。 |
| `runTransaction` / `joinOrStartTransaction` | 开新事务 / 有事务就加入，没有就新开 | 路由使用前者，奖励和消耗工具使用后者。 |
| `markFirstWrite` | 标记字段首次修改 | 返回 true 时记录旧值，后续写入跳过记录。 |
| `sendAfterTransaction` | 等事务结束再发消息 | 成功回包等待保存，错误回包等待回滚。 |

### 框架实现

- `GameHandlerRouteManager.execute` 是两种玩家路由入口的汇合点。`GamePlayer` 在清理请求上下文前封装 sid 和 callId。
- `PersistenceScope` 绑定当前同步执行段。普通保存作用域沿用原有批量保存行为。事务层按需创建 `UndoLog`（撤销日志），内部工具调用复用当前包的事务。显式子事务失败只撤销本层，成功后日志并入父层。
- `ParserDbEntry` 生成 setter 时写入 `beforeChange`。每层用对象身份和字段编号识别首次写入。同一实体的同一字段改十次只记录一个旧值。回滚直接恢复字段和版本，避免再次触发 setter。新写的手工实体也要遵循此约定。
- `PlayerData` 同步恢复待保存、删除集合与监听器。`TransactionList` 和 `TransactionMap` 记录列表和按键写入的变化。英雄列表、资源、待推送数量与行军结算记录已接入。Map 的条目视图只读。普通 Java 集合、数组原地修改和任意对象字段赋值无法自动拦截。
- `LoginManager.runPlayerTask` 为在线和离线行军返奖提供相同的事务边界。登录、普通事件和其他异步任务有各自的执行入口。

### 性能和边界

沿用玩家队列串行执行。只读包不创建撤销日志。设本包首次写入的实体字段及集合变更合计 k 条，日志占用与 k 成正比，回滚执行 k 个恢复动作。集合本身的插入、删除和清空还要计入对应操作成本。

事务只覆盖单玩家的一次同步执行。查询和 RPC 应放在修改玩家数据前，写入后提前刷新会抛异常。已经发往外部的请求、分配过的 ID 和进程崩溃前的内存无法由日志恢复。保存层拒绝批次时保留脏状态供重试，不发送本批成功响应。

## 奖励与消耗规则

在所属玩家队列及 PersistenceScope 中执行。isEnough 只检查；isEnoughAndCost 先合并
相同 ID 的全部消耗、检查所有余额，再扣除。空集合成功，负数、非法 ID 或数量溢出抛异常。
create(String)/addThing(String) 接受 ID;数量|ID;数量，完整解析成功才修改已有集合。
addConsume/addAward 不共享可变内部数据，toMap 返回独立只读快照。

货币和堆叠道具统一使用 ResourceModule。英雄通过 Award.addHero(heroId) 明确指定，
批量整卡用 `addHero(heroId, count)`。同批相同模板合并计数。未拥有时首张创建实例，其余每张折算 100 个 `heroInfo.heroDebris`；已拥有时全部折算。仅新实例占英雄槽，折算碎片和直接发的同 ID 道具合并入账。
同一 Award 对象禁止重复发放；这不替代业务流水幂等，Consume 重复调用会再次扣除。
ChangeReason 在持久化接收成功后输出审计日志，日志不是持久化财务流水。

资源推送按保存边界合并，RocksDB 接收成功后发送；不会因为通知失败重复扣款或发奖。
英雄升级把经验道具与额外费用合并后扣除，升星、觉醒同样使用 Consume。
英雄奖励在保存成功后向在线玩家推送一次完整的 `SC_HeroList`。主动查询沿用同一列表，离线玩家下次查询读取已保存的英雄。
客户端用 `CS_HeroUnlock` 传英雄模板 ID。Game 用 `Consume` 扣除英雄表 `unlockFragments` 个专属碎片（当前 10），再用 `Award` 创建英雄，两步在同一个玩家保存范围内完成。已拥有时直接返回原实例。纯重复整卡只推送资源变化。

机器人场景 `--test-hero-fragments 127.0.0.1 8889 game1001 新账号` 经 Login、Gate 登录。看到 `READY_BATCH` 后，在该玩家队列用 `Award.create().addHero(2, 3).addThing(3110003, 13)` 发测试奖励。看到 `READY_OWNED` 后用 `Award.create().addHero(2)` 再发一张。机器人自行核对列表、专属碎片余额和重复解锁结果。

玩家边界统一准备 Blob、普通 Entity 和删除记录，以一个 WriteBatch 接收。
RocksService 保存组标识，组内 MySQL SQL 与确认版本同事务提交，失败不拆组降级。
新快照覆盖组内实体时保留该未完成组的其他实体，重启后仍整体提交。
保存失败时重试保存，避免重复执行业务。跨玩家和跨节点的幂等性需要由业务流水保证。

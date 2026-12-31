# 闲鱼助手 X

作者 / 二改维护：**zeroxv**

仓库与更新地址：<https://github.com/zeropointa/XianYuAssistant-X>

## 交流群

- 群名：**XianYuAssistant-X**
- QQ 群号：**`908291721`**

<img src="resources/static/assets/qq-group.jpg" alt="XianYuAssistant-X QQ交流群 908291721" width="240" />

## 主要特性

- **鱼小铺工作台适配**：支持识别鱼小铺（`COMMONPRO`）账号，完整拉取在售、售出、下架、违规、未认证等全量商品并支持批量下架（每批最多 20 个，带异步进度轮询）。
- **自动发货商品管理增强**：
  - 商品列表默认按最新发布顺序展示（`CAST(xy_good_id AS INTEGER) DESC, id DESC`），避免同步刷新后顺序错乱。
  - 新增服务端全量搜索栏（按标题 / 商品 ID 搜索，支持大小写不敏感、防抖与快捷键）。
  - 新增快捷筛选胶囊：`全部 / 已开 / 未开 / 未确认 / 文本 / 卡密`，可与搜索词组合筛选。
  - 修复 `auto_bargain_free_shipping` 查询遗漏问题，确保拼一刀自动免拼开关展示与运行时逻辑一致；支持新同步商品默认开启拼一刀自动免拼（可通过系统设置 `auto_bargain_default_on=0` 关闭）。
  - 右侧开关与顶部栏自适应换行，避免窄窗口裁切。
- **自动发货与订单增强**：
  - 可配置的「发货小尾巴」，支持默认文案及按商品标题关键词分组匹配；覆盖全发货路径。
  - 修复自动好评双发回环（增加短期去重与数据库留痕，杜绝评价卡片重复触发）。
  - 提醒收货修复随机抖动间隔，「无需提醒」直接作为终态处理不再重试。
  - 同步确认收货状态（仅买家确认收货才置已确认）。
- **稳定性与安全**：
  - 断网 / DNS 异常不再误判为登录过期或触发无效浏览器兜底，WebSocket 重连退避上限提升至 300s。
  - 默认仅监听 `127.0.0.1:12400`，关闭原始消息刷屏日志，按日滚动并限制日志保留天数与上限。
  - 每日自动清理超过 30 天的操作日志及超过 90 天的历史留痕标记。
  - 订单与商品分页接口限制 `pageSize` 上限 `[1, 200]`；API 错误日志补充 `apiName`。
  - 修复 Windows 启动脚本 `start.bat` / `stop.bat` 的端口匹配问题并改为优雅停止。

## 快速使用（Windows）

1. 前往 [Releases](https://github.com/zeropointa/XianYuAssistant-X/releases) 下载最新版本的 `XianYuAssistant-X-4.1.0.jar`，重命名为 `app.jar` 放到单独目录中。
2. 将 `scripts/start.bat` 与 `scripts/stop.bat` 放到 `app.jar` 同级目录。
3. 确保已安装 JDK 21+（优先使用已安装的 JDK，不存在时自动回退到系统 `PATH` 中的 `java`）。
4. 双击 `start.bat` 启动，浏览器自动打开 `http://127.0.0.1:12400`。
5. 停止时双击 `stop.bat`（先优雅停止 5 秒，超时再强杀）。

## 升级方式

1. 运行 `stop.bat` 停止旧版本。
2. 保留 `dbdata/` 与 `logs/` 目录，备份旧 `app.jar`，用最新 Release jar 覆盖 `app.jar`。
3. 双击 `start.bat` 启动，浏览器按 `Ctrl+F5` 强制刷新。

## 说明

- 本仓库仅包含源代码与前端资源，不包含任何个人账号信息、Cookie、数据库或日志。
- 若自行构建部署，可通过环境变量 `JWT_SECRET` 覆盖 `resources/application.yaml` 中的默认占位密钥。
- 内置更新检测接口 `/api/system/checkUpdate` 已指向本仓库 `releases/latest`。

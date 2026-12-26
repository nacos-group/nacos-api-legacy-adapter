# 修复 legacy adapter 在 Nacos 3.3.1 上控制器未注册

## 需求与背景

- 目标：让 `nacos-api-legacy-adapter` 在 Nacos 3.3.1（Spring Boot 4.0.9 / Spring Framework 7.0.10）下成功注册 v1/v2 HTTP 控制器，使依赖 v1 配置接口的客户端可以继续工作。
- 现象：适配器 jar 放入发行包的 `plugins/` 目录后，SPI 过滤器与自动配置类都被加载，但 `/nacos/v1/cs/configs` 返回 404、`/nacos/v1/ns/instance/list` 返回 501；即使配置 `nacos.core.api.compatibility.client.enabled=true` 也不生效。
- 复现环境：官方 `nacos-server-3.3.1.tar.gz` + Java 17 + standalone 模式，容器端口 18849/19849/18080；配置使用本地验证用的 `app-ADAPTER.properties`（无外部数据源、鉴权关闭，仅用于功能验证）。

## 根因证据

1. 打开 Spring 扫描调试日志后，共记录 980 条 `Identified candidate component class`，资源路径全部形如 `jar:nested:/opt/nacos/target/nacos-server.jar/!BOOT-INF/lib/...`；来自 `/opt/nacos/plugins/` 的候选数为 0。
2. 同一进程的条件评估报告里，`OperatorMetricsV1Controller` 的 `@ConditionalOnMissingClass` 明确找到 `com.alibaba.nacos.legacy.adapter.naming.OperatorController`，说明插件 jar 的类本身能被 Spring 的 beanClassLoader 加载。
3. 自动配置入口 `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` 与 SPI 服务文件均能被读取，日志有 `Load Nacos package exclude filter success` 等输出。
4. 结论：`@ComponentScan` 依赖 `classpath*:.../**/*.class` 资源枚举，插件 jar 不在该资源可见范围；换成按类名显式 `@Import` 注册即可绕过资源扫描。

## 设计

- 按上下文分组维护显式注册清单：`LegacyAdapterConsoleControllers`、`LegacyAdapterServerWebControllers`、`LegacyAdapterAuthControllers`。
- server 上下文复用 `LegacyAdapterConsoleControllers`，避免 console 控制器清单重复维护。
- 三个 `LegacyAdapter*AutoConfiguration` 改为 `@Import` 对应的注册清单；原有的 `ConditionOnServerWebContext` / `ConditionOnConsoleContext` / `ConditionOnLegacyAuthPluginNewVersion` 判断逻辑、`ApiCompatibilitySpringConfig` 与 `LegacyAdapterWebConfigFor*` 的引入方式保持不变。
- `ApiLegacyAdapterFilter`（SPI 包排除过滤器）保持不变，仍用于阻止主应用重复扫描适配器包。

## 实施进展

- [x] 本地复现基线（v1 配置接口 404 / v1 naming 501）。
- [x] 采集扫描调试日志与条件评估报告，确认根因。
- [x] 将 `@ComponentScan` 配置类改造为显式 `@Import` 注册清单，server 上下文复用 console 清单。
- [x] 补充 `pom.xml` 的 `<parameters>true</parameters>`：部分控制器使用不带名称的 `@RequestParam`，Spring Framework 7 要求类文件带参数名元数据，否则发布配置报 500。
- [x] 用官方 3.3.1 发行包内的运行时 jar 作为类路径编译（`javac --release 17 -parameters`，0 错误，60 个 class），打包为 `nacos-api-legacy-adapter-3.3.1-fixed.jar`。
- [x] 本地 3.3.1 standalone 验证通过：
  - v1 配置发布/读取/删除成功（`true` / `ok` 200 / `true`，首次读取存在正常的异步落库延迟）；
  - v1 naming 注册/查询成功、v1 console health 200、v3 state 200，无 `Ambiguous mapping` 冲突；
  - `nacos.core.api.compatibility.client.enabled=false` 时 v1 配置接口返回 410，改回 true 后恢复，证明兼容性过滤器链路生效。
- [x] 提交并推送到 fork 分支 `feat/nacos-3.3.1-compat`（PR #6 的 head 分支，推送后 PR 自动包含本次改动）。
- [ ] 更新 PR #6 的说明（如需要）。

## 遗留问题 / 未完成任务

- 真实 `nacos-sdk-go v1.1.4` 客户端（`tcs-apm-api`）端到端配置读写验证尚未进行。
- 修复版 jar 尚未放入 `tcs-apm-nacos/plugins/`、尚未部署到 d12 验证。
- 3 节点集群、控制台上下文（分离部署）、X86 镜像尚未验证。
- `pom.xml` 的 artifact 版本仍为 3.2.0，虽然 `nacos.version` 范围已覆盖 3.3.1；是否升版本由上游维护者决定。
- 本项目依赖的 Nacos 内部模块未发布到公共 Maven 仓库，`mvn test` 不可用；编译使用官方 3.3.1 发行包内的运行时 jar 作为类路径。

# OpenClaw TAT Client

腾讯云 TAT API Java 客户端，用于管理 Lighthouse 服务器上的 OpenClaw。

## 功能特性

- ✅ 执行 Shell 命令管理 OpenClaw
- ✅ 查询/修改 OpenClaw 配置
- ✅ 重启 OpenClaw Gateway
- ✅ 查看日志
- ✅ 创建 Lighthouse 实例并自动安装 OpenClaw
- ✅ 实例启停管理
- ✅ 同步/异步命令执行

## 快速开始

### 添加 Maven 依赖

```xml
<groupId>com.openclaw</groupId>
    <dependency>
    <artifactId>openclaw-tat-client</artifactId>
    <version>1.0.0</version>
</dependency>
```

### 基本使用

```java
import com.openclaw.tat.*;

public class Example {
    public static void main(String[] args) {
        // 创建客户端
        OpenClawTatClient client = OpenClawTatClient.builder()
            .secretId("your-secret-id")
            .secretKey("your-secret-key")
            .region("ap-guangzhou")
            .instanceId("lighthouse-xxxxx")
            .build();
        
        // 查询状态
        CommandResult status = client.getStatus();
        System.out.println(status.getOutput());
        
        // 执行命令
        CommandResult result = client.executeCommand("ls -la");
        
        // 异步执行
        client.executeCommandAsync("uptime", result -> {
            System.out.println(result.getOutput());
        });
    }
}
```

## API 参考

### 客户端配置

```java
OpenClawTatClient client = OpenClawTatClient.builder()
    .secretId("your-secret-id")      // 必填
    .secretKey("your-secret-key")    // 必填
    .region("ap-guangzhou")         // 默认: ap-guangzhou
    .instanceId("lighthouse-xxxxx")  // 可选，默认实例ID
    .build();
```

### OpenClaw 操作

| 方法 | 说明 |
|------|------|
| `getStatus()` | 获取 OpenClaw 状态 |
| `getConfig()` | 获取配置文件 |
| `restartGateway()` | 重启 Gateway |
| `getLogs(lines)` | 获取日志 |
| `listCronJobs()` | 列出定时任务 |
| `updateConfig(path, value)` | 更新配置 |
| `executeCommand(cmd)` | 执行命令 |

### 实例管理

| 方法 | 说明 |
|------|------|
| `createInstance(name, chargeType, zone)` | 创建实例 |
| `createInstanceWithOpenClaw(name, chargeType, zone)` | 创建并安装 OpenClaw |
| `listInstances()` | 列出所有实例 |
| `startInstance(id)` | 启动实例 |
| `stopInstance(id)` | 停止实例 |

### 返回值

```java
CommandResult result = client.executeCommand("ls");

// 判断成功
if (result.isSuccess()) {
    System.out.println(result.getOutput());  // 命令输出
    System.out.println(result.getExitCode()); // 退出码
} else {
    System.out.println(result.getError());    // 错误信息
}
```

## 环境变量

可以通过环境变量或代码配置：

```bash
export TENCENTCLOUD_SECRET_ID="your-secret-id"
export TENCENTCLOUD_SECRET_KEY="your-secret-key"
```

## 编译

```bash
mvn clean compile
```

## 运行测试

```bash
mvn test
```

## 发布到 Maven Central

```bash
mvn clean deploy
```

## License

MIT License

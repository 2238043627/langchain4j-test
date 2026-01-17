# LangChain4j 框架练习

## 项目概述

练习LangChain4j框架的一些基础API,包含基础的非流式和流式对话,对话记忆,RAG的使用(三种RAG),Qdrant向量数据库,tool等基本功能.项目使用的是大模型是智谱大模型.

>参考:https://www.cnblogs.com/yupi/p/18978536  ;https://docs.langchain4j.dev/get-started \
>注意:下面的内容基本由大模型生成 

## 技术栈

- **框架**: Spring Boot 3.5.3
- **Java 版本**: JVM 17
- **AI 框架**: LangChain4j 1.10.0-beta18
- **模型支持**:
  - Zhipu GLM (智谱清言)
  - DashScope (通义千问)
  - OpenAI 兼容模型
- **向量数据库**: Qdrant
- **工具**:
  - MCP (Model Context Protocol)
  - serpAPI (搜索工具)
- **其他**: WebFlux (异步处理)、Lombok

## 项目结构

```
src/main/java/com/bald/langchain4jai/
├── config/                       # 配置类
│   ├── ChatModelListenerConfig   # 千问ChatModel监听配置
│   ├── ContentRetrieverConfigure # RAG配置
│   ├── McpConfig                 # MCP 工具配置
│   ├── QwenEmbeddingModelConfig  # 千问嵌入模型配置
│   └── ZhipuChatModelConfig      # 智谱ChatModel配置
├── controller/                   # 控制层
│   └── ChatController            # AI 聊天接口
├── service/                      # 业务逻辑层
│   ├── AIChatService             # AIService接口
│   ├── ChatService               # 自定义的Service接口
│   └── impl/
│       ├── ChatServiceImpl       
│       └── OpenAIChatService     
├── factory/                      # 工厂类
│   └── AIChatServiceFactory      # AIService配置工厂
├── tool/                         # 工具类
│   └── SerpApiSearchTool         # SerpAPI 搜索工具
├── entity/                       # 实体类
│   └── Person                    # 模型输出结果实体
└── Langchain4jAiApplication.java 
```

## 核心功能

### 1. AI 对话服务
- **流式对话** (`/ai/v1/aiServiceStream`): 支持 Server-Sent Events (SSE) 的实时流式对话
  >注意:引入的智谱的依赖SSE返回给前端有问题，使用OpenAiStreamingChatModel(仍是智谱大模型)SSE正常返回给前端，千问的依赖SSE返回给前端正常
- **普通对话** (`/ai/v1/stream`): 标准对话接口
- **记忆式对话**: 支持 MemoryId 的多轮对话和上下文管理

### 2. 高级功能
- **RAG (检索增强生成)**:
  - Easy RAG
  - naive RAG
  - Advanced RAG
- **工具调用**: 集成 SerpAPI 等外部工具，支持 AI 主动调用获取实时信息
- **MCP 集成**: 支持 Model Context Protocol(MCP)，集成外部系统
- **结构化输出**: 支持 POJO 和 JSON 格式的结构化数据提取

### 3. 模型支持
项目支持多种大语言模型，可通过配置文件灵活切换：
- **智谱 GLM**: `glm-4.5-Air` 等
- **通义千问**: `qwen-vl-plus` 等
- **OpenAI 兼容模型**: 支持任何兼容 OpenAI API 规范的模型

## 快速开始

### 环境要求
- Java 17+
- Maven 3.6+
- 支持的操作系统: Windows/Linux/macOS

### 安装

1. **克隆项目**
```bash
git clone <项目地址>
cd langchain4j_ai
```

2. **配置环境变量**

编辑 `src/main/resources/application.yaml`:

```yaml
spring:
  application:
    name: langchain4j_ai

server:
  port: 8080

# 智谱模型配置
ai:
  api-key: YOUR_ZHIPU_API_KEY
  model: "glm-4.5-Air"
  # 嵌入模型配置 (可选)
  dashscope-embedding:
    api-key: YOUR_DASHSCOPE_API_KEY
    model-name: "text-embedding-v4"

# OpenAI 兼容模型配置 (可选)
langchain4j:
  open-ai:
    chat-model:
      api-key: YOUR_OPENAI_API_KEY
      base-url: https://api.openai.com/v1
      model-name: gpt-4

# MCP 工具配置 (可选)
map:
  sse-url: YOUR_MCP_SSE_URL
  api-key: YOUR_MCP_API_KEY
  sse-key: YOUR_MCP_SSE_KEY
```

>高德地图MCP: https://www.modelscope.cn/mcp \
>高德开发平台: https://lbs.amap.com/  \
>serpApi官网: https://serpapi.com/   \
>Qdrant: https://cloud.qdrant.io/


### 流式 AI 聊天
```bash
GET http://localhost:8080/ai/v1/aiServiceStream?message=你好
```

响应格式 (Server-Sent Events):
```
data: 你好
data: ，我是
data: 一个
data: AI
data: 助手
```

## 项目配置

### 关键配置参数

| 参数 | 说明 | 示例 |
|------|------|------|
| `ai.api-key` | 大模型 API 密钥 | - |
| `ai.model` | 使用的模型名称 | `glm-4.5-Air` |
| `ai.dashscope-embedding.api-key` | 嵌入模型 API 密钥 | - |
| `langchain4j.open-ai.chat-model.api-key` | OpenAI API 密钥 | - |
| `map.sse-url` | MCP SSE 服务 URL | - |
| `server.port` | 服务端口 | `8080` |

### 支持的大模型

- **智谱 GLM**:
  - `glm-4.5-Air`

- **通义千问**:
  - `qwen-vl-plus`

- **OpenAI 系列** (需配置相应的 base-url):
  - `gpt-4`
  - `gpt-3.5-turbo`
  - 其他兼容模型

## 主要依赖

| 依赖 | 版本 | 用途 |
|------|------|------|
| langchain4j-spring-boot-starter | 1.10.0-beta18 | LangChain4j Spring Boot 集成 |
| langchain4j-community-dashscope | 1.10.0-beta18 | 通义千问模型支持 |
| langchain4j-mcp | 1.1.0-beta7 | MCP 工具支持 |
| langchain4j-qdrant | 1.10.0-beta18 | Qdrant 向量数据库集成 |
| langchain4j-easy-rag | 1.10.0-beta18 | 简单 RAG 支持 |
| spring-boot-starter-webflux | 3.5.3 | WebFlux 异步处理 |
| spring-boot-starter-web | 3.5.3 | Spring Web MVC |
| lombok | - | 代码简化 |

## 测试

项目包含多个测试类用于验证功能：

```
src/test/java/com/bald/langchain4jai/
├── Langchain4jAiApplicationTests.java    # 应用启动测试
├── RagQdrantTest.java                   # RAG 功能测试
├── SearchToolTest.java                  # 搜索工具测试
└── ai/
    ├── AIServiceTest.java               # AI 服务测试
    ├── OpenAIChatTest.java              # OpenAI 集成测试
    └── ZhiPuChatTest.java               # 智谱模型测试
```


## 文档

- 常见面试题: `src/main/resources/doc/常见面试题.md`
- 旅游提示词: `src/main/resources/travel-prompt.txt`

## 常见问题

### Q: 如何添加新的 AI 模型？
A: 
1. 在 `application.yaml` 中配置新模型的 API 密钥和模型名称
2. 在相应的 Config 类中创建模型 Bean
3. 在 AIChatService 或 ChatService 中注入使用

### Q: 如何集成外部工具？
A: 
1. 在 `tool/` 目录下创建新的工具类
2. 使用 `@Tool` 注解标注工具方法
3. 在 AIChatService 中通过 `toolChat` 方法使用

### Q: 支持哪些向量数据库？
A: 目前测试了 Qdrant

### Q: 如何启用日志调试？
A: 配置中的 `log-requests` 和 `log-responses` 参数可控制 API 请求/响应日志
package nexus.io.tio.chat.ai.service;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import com.jfinal.kit.Kv;

import nexus.io.db.activerecord.Db;
import nexus.io.openai.chat.ChatResponseUsage;
import nexus.io.openai.client.ChatStreamHandler;
import nexus.io.openai.client.OpenAiClient;
import nexus.io.tio.chat.common.utils.ChatErrors;
import nexus.io.tio.chat.common.utils.Values;
import nexus.io.tio.utils.json.JsonUtils;
import okhttp3.Response;
import okhttp3.sse.EventSource;

/**
 * 调用 OpenAI 兼容的对话接口，模型与密钥来自 ai_model、ai_api_key
 */
public class AiLlmService {
  private static final String DEEPSEEK = "DeepSeek";
  private static final String OPENAI = "OpenAI";

  /**
   * 模型调用参数：baseUrl、apiKey、model、temperature、maxTokens
   */
  public Kv resolve(Long modelId) {
    Kv model = Db.findFirstMap("select * from ai_model where id=? and deleted=0", modelId);
    ChatErrors.require(model != null, "模型不存在");
    ChatErrors.require(Values.toInt(model.get("status")) == null || Values.toInt(model.get("status")) == 0, "模型已禁用");
    Kv key = Db.findFirstMap("select * from ai_api_key where id=? and deleted=0", model.getLong("key_id"));
    ChatErrors.require(key != null, "API 密钥不存在");
    return Kv.by("baseUrl", AiPlatforms.baseUrl(model.getStr("platform"), key.getStr("url")))
        .set("apiKey", key.getStr("api_key")).set("model", model.getStr("model")).set("modelId", model.getLong("id"))
        .set("platform", model.getStr("platform")).set("temperature", model.get("temperature"))
        .set("maxTokens", model.get("max_tokens")).set("maxContexts", model.get("max_contexts"));
  }

  /**
   * 请求体：reasoning 为 true 时开启深度思考（DeepSeek 用 thinking 参数切换），流式请求附带用量统计
   */
  private String body(Kv target, List<Map<String, Object>> messages, boolean stream, boolean reasoning) {
    Kv body = Kv.by("model", target.getStr("model")).set("messages", messages).set("stream", stream);
    if (target.get("temperature") != null) {
      body.set("temperature", Double.parseDouble(target.get("temperature").toString()));
    }
    if (target.get("maxTokens") != null) {
      body.set("max_tokens", Values.toInt(target.get("maxTokens")));
    }
    String platform = target.getStr("platform");
    if (DEEPSEEK.equals(platform)) {
      body.set("thinking", Kv.by("type", reasoning ? "enabled" : "disabled"));
    }
    if (stream && (DEEPSEEK.equals(platform) || OPENAI.equals(platform))) {
      body.set("stream_options", Kv.by("include_usage", true));
    }
    return JsonUtils.toJsonWithLongAsNumber(body);
  }

  /**
   * 同步调用，返回 content、reasoning_content、总 token 数
   */
  @SuppressWarnings("unchecked")
  public Kv chat(Kv target, List<Map<String, Object>> messages, boolean reasoning) {
    try (Response response = OpenAiClient.chatCompletions(target.getStr("baseUrl"), target.getStr("apiKey"),
        body(target, messages, false, reasoning))) {
      String text = response.body() == null ? "" : response.body().string();
      ChatErrors.require(response.isSuccessful(), "模型调用失败: " + text);
      Map<String, Object> json = JsonUtils.parseToMap(text, String.class, Object.class);
      List<Object> choices = (List<Object>) json.get("choices");
      Map<String, Object> message = (Map<String, Object>) ((Map<String, Object>) choices.get(0)).get("message");
      Object content = message.get("content");
      Object reasoningContent = reasoning ? message.get("reasoning_content") : null;
      return Kv.by("content", content == null ? "" : content.toString())
          .set("reasoningContent", reasoningContent == null ? null : reasoningContent.toString())
          .set("totalTokens", totalTokens(json.get("usage")));
    } catch (IOException e) {
      throw ChatErrors.of("模型调用失败: " + e.getMessage());
    }
  }

  @SuppressWarnings("unchecked")
  private static Integer totalTokens(Object usage) {
    if (!(usage instanceof Map)) {
      return null;
    }
    return Values.toInt(((Map<String, Object>) usage).get("total_tokens"));
  }

  /**
   * 流式调用的回调
   */
  public interface StreamHandler {
    /**
     * 收到一段增量，返回 false 表示客户端已断开，此时停止上游请求并回调 onCancel
     */
    boolean onDelta(String content, String reasoning);

    void onUsage(int totalTokens);

    void onComplete();

    void onCancel();

    void onError(String message);
  }

  /**
   * 流式调用：reasoning 为 false 时丢弃推理内容
   */
  public EventSource stream(Kv target, List<Map<String, Object>> messages, boolean reasoning, StreamHandler handler) {
    ChatStreamHandler listener = new ChatStreamHandler() {
      public boolean onDelta(String content, String reasoningContent) {
        if (!reasoning && content.isEmpty()) {
          return true;
        }
        return handler.onDelta(content, reasoning ? reasoningContent : null);
      }

      public void onUsage(ChatResponseUsage usage) {
        if (usage.getTotal_tokens() != null) {
          handler.onUsage(usage.getTotal_tokens());
        }
      }

      public void onComplete() {
        handler.onComplete();
      }

      public void onCancel() {
        handler.onCancel();
      }

      public void onError(String message) {
        handler.onError("模型调用失败: " + message);
      }
    };
    // 禁用压缩，避免部分 CDN 攒批下发事件流。
    return OpenAiClient.streamChat(target.getStr("baseUrl"), target.getStr("apiKey"), body(target, messages, true, reasoning), true, listener);
  }
}

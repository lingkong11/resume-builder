package com.resumebuilder.llm;

/**
 * LLM服务提供商接口。
 * 定义所有LLM适配器必须实现的方法。
 *
 * <p>采用策略模式：不同的LLM实现类（OpenAI、DeepSeek、Mock）
 * 实现同一接口，业务代码通过接口调用，无需关心具体实现。</p>
 *
 * @author Lion
 * @since V2.0
 */
public interface LlmProvider {

    /**
     * 向LLM发送对话请求。
     *
     * @param prompt 用户输入的提示词
     * @return LLM返回的文本内容
     */
    String chat(String prompt);

    /**
     * 向LLM发送结构化对话请求（支持系统提示词）。
     *
     * @param systemPrompt 系统级提示词（定义角色/行为）
     * @param userPrompt   用户输入
     * @return LLM返回的文本内容
     */
    String chat(String systemPrompt, String userPrompt);

    /**
     * 获取当前Provider的类型标识。
     *
     * @return provider类型，如 "openai"、"deepseek"、"mock"
     */
    String getType();

    /**
     * 检查当前Provider是否已正确配置（API Key等）。
     *
     * @return true=可用，false=未配置或无效
     */
    boolean isAvailable();
}

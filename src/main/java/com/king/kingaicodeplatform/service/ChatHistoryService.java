package com.king.kingaicodeplatform.service;

import com.king.kingaicodeplatform.model.dto.chathistory.ChatHistoryQueryRequest;
import com.king.kingaicodeplatform.model.entity.ChatHistory;
import com.king.kingaicodeplatform.model.vo.ChatHistoryVO;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.service.IService;

import java.util.List;

public interface ChatHistoryService extends IService<ChatHistory> {

    QueryWrapper getQueryWrapper(ChatHistoryQueryRequest queryRequest);

    List<ChatHistoryVO> getVOList(List<ChatHistory> list);

    Page<ChatHistoryVO> pageVO(Page<ChatHistory> page);

    boolean addChatMessage(Long appId, String message, String messageType, Long userId);

    boolean deleteByAppId(Long appId);

    /**
     * 将最近对话加载到内存记忆中
     *
     * @param appId 应用ID
     * @param chatMemory 窗口记忆
     * @param maxCount 最大加载条数
     * @return 实际加载条数
     */
    int loadChatHistoryToMemory(Long appId, dev.langchain4j.memory.chat.MessageWindowChatMemory chatMemory, int maxCount);
}



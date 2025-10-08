package com.king.kingaicodeplatform.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.king.kingaicodeplatform.exception.BusinessException;
import com.king.kingaicodeplatform.exception.ErrorCode;
import com.king.kingaicodeplatform.mapper.ChatHistoryMapper;
import com.king.kingaicodeplatform.model.dto.chathistory.ChatHistoryQueryRequest;
import com.king.kingaicodeplatform.model.entity.ChatHistory;
import com.king.kingaicodeplatform.model.enums.ChatMessageTypeEnum;
import com.king.kingaicodeplatform.model.vo.ChatHistoryVO;
import com.king.kingaicodeplatform.service.ChatHistoryService;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ChatHistoryServiceImpl extends ServiceImpl<ChatHistoryMapper, ChatHistory> implements ChatHistoryService {

    @Override
    public QueryWrapper getQueryWrapper(ChatHistoryQueryRequest queryRequest) {
        if (queryRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请求参数为空");
        }
        Long id = queryRequest.getId();
        String message = queryRequest.getMessage();
        String messageType = queryRequest.getMessageType();
        Long appId = queryRequest.getAppId();
        Long userId = queryRequest.getUserId();
        String sortField = queryRequest.getSortField();
        String sortOrder = queryRequest.getSortOrder();
        return QueryWrapper.create()
                .eq("id", id)
                .like("message", message)
                .eq("messageType", messageType)
                .eq("appId", appId)
                .eq("userId", userId)
                .orderBy(sortField, "ascend".equals(sortOrder));
    }

    @Override
    public List<ChatHistoryVO> getVOList(List<ChatHistory> list) {
        if (CollUtil.isEmpty(list)) {
            return new ArrayList<>();
        }
        return list.stream().map(entity -> {
            ChatHistoryVO vo = new ChatHistoryVO();
            vo.setId(entity.getId());
            vo.setMessage(entity.getMessage());
            vo.setMessageType(entity.getMessageType());
            vo.setAppId(entity.getAppId());
            vo.setUserId(entity.getUserId());
            vo.setCreateTime(entity.getCreateTime());
            return vo;
        }).toList();
    }

    @Override
    public Page<ChatHistoryVO> pageVO(Page<ChatHistory> page) {
        Page<ChatHistoryVO> voPage = new Page<>(page.getPageNumber(), page.getPageSize(), page.getTotalRow());
        voPage.setRecords(getVOList(page.getRecords()));
        return voPage;
    }

    @Override
    public boolean addChatMessage(Long appId, String message, String messageType, Long userId) {
        if (appId == null || appId <= 0 || userId == null || userId <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "appId 或 userId 非法");
        }
        if (ChatMessageTypeEnum.getEnumByValue(messageType) == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "messageType 非法");
        }
        ChatHistory entity = new ChatHistory();
        entity.setAppId(appId);
        entity.setUserId(userId);
        entity.setMessageType(messageType);
        entity.setMessage(message);
        return this.save(entity);
    }

    @Override
    public boolean deleteByAppId(Long appId) {
        if (appId == null || appId <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        return this.remove(QueryWrapper.create().eq("appId", appId));
    }

    @Override
    public int loadChatHistoryToMemory(Long appId, dev.langchain4j.memory.chat.MessageWindowChatMemory chatMemory, int maxCount) {
        if (appId == null || appId <= 0 || chatMemory == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        int limit = Math.max(1, Math.min(maxCount, 50));
        List<ChatHistory> list = this.list(QueryWrapper.create()
                .eq("appId", appId)
                .orderBy("createTime", false)
                .limit(limit));
        list.sort((a, b) -> a.getCreateTime().compareTo(b.getCreateTime()));
        int loaded = 0;
        for (ChatHistory item : list) {
            loaded++;
            // 这里只加载为上下文字符串
            // 如果后续改为直接 memory.add(user/aiMessage)，可做适配
            chatMemory.add("user".equalsIgnoreCase(item.getMessageType()) ?
                    dev.langchain4j.data.message.UserMessage.userMessage(item.getMessage()) :
                    dev.langchain4j.data.message.AiMessage.aiMessage(item.getMessage()));
        }
        return loaded;
    }
}



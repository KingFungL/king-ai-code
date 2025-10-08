package com.king.kingaicodeplatform.model.dto.chathistory;

import com.king.kingaicodeplatform.common.PageRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;

@EqualsAndHashCode(callSuper = true)
@Data
public class ChatHistoryQueryRequest extends PageRequest implements Serializable {

    private Long id;

    private String message;

    private String messageType;

    private Long appId;

    private Long userId;

    /** 游标查询的最后一条创建时间 */
    private LocalDateTime lastCreateTime;

    private static final long serialVersionUID = 1L;
}



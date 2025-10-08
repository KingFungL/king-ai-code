package com.king.kingaicodeplatform.controller;

import com.king.kingaicodeplatform.annotation.AuthCheck;
import com.king.kingaicodeplatform.common.BaseResponse;
import com.king.kingaicodeplatform.common.ResultUtils;
import com.king.kingaicodeplatform.constant.UserConstant;
import com.king.kingaicodeplatform.exception.BusinessException;
import com.king.kingaicodeplatform.exception.ErrorCode;
import com.king.kingaicodeplatform.exception.ThrowUtils;
import com.king.kingaicodeplatform.model.dto.chathistory.ChatHistoryQueryRequest;
import com.king.kingaicodeplatform.model.entity.App;
import com.king.kingaicodeplatform.model.entity.ChatHistory;
import com.king.kingaicodeplatform.model.entity.User;
import com.king.kingaicodeplatform.model.vo.ChatHistoryVO;
import com.king.kingaicodeplatform.service.AppService;
import com.king.kingaicodeplatform.service.ChatHistoryService;
import com.king.kingaicodeplatform.service.UserService;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/chatHistory")
public class ChatHistoryController {

    @Resource
    private ChatHistoryService chatHistoryService;

    @Resource
    private UserService userService;

    @Resource
    private AppService appService;

    /**
     * 用户查询某个应用的对话历史（游标 / 分页二选一）。
     */
    @GetMapping("/app/{appId}")
    public BaseResponse<List<ChatHistoryVO>> listByApp(
            @PathVariable Long appId,
            @RequestParam(required = false, defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime lastCreateTime,
            HttpServletRequest request) {
        ThrowUtils.throwIf(appId == null || appId <= 0, ErrorCode.PARAMS_ERROR);
        // 权限：只能看自己应用的历史
        User loginUser = userService.getLoginUser(request);
        App app = appService.getById(appId);
        if (app == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR);
        }
        if (!app.getUserId().equals(loginUser.getId())) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }
        // 游标查询（按 createTime 倒序，lastCreateTime 之前的数据）
        QueryWrapper wrapper = QueryWrapper.create()
                .eq("appId", appId)
                .orderBy("createTime", false)
                .limit(pageSize == null ? 10 : Math.min(pageSize, 50));
        if (lastCreateTime != null) {
            wrapper.lt("createTime", lastCreateTime);
        }
        List<ChatHistory> list = chatHistoryService.list(wrapper);
        // 返回时间升序，便于前端展示
        list.sort((a, b) -> a.getCreateTime().compareTo(b.getCreateTime()));
        return ResultUtils.success(chatHistoryService.getVOList(list));
    }

    /**
     * 管理员分页查询所有对话历史
     */
    @PostMapping("/admin/list/page/vo")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Page<ChatHistoryVO>> listByPage(@RequestBody ChatHistoryQueryRequest queryRequest) {
        if (queryRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        long pageNum = queryRequest.getPageNum();
        long pageSize = queryRequest.getPageSize();
        ThrowUtils.throwIf(pageSize > 50, ErrorCode.PARAMS_ERROR, "每页最多查询 50 条");
        QueryWrapper wrapper = chatHistoryService.getQueryWrapper(queryRequest);
        Page<ChatHistory> page = chatHistoryService.page(Page.of(pageNum, pageSize), wrapper);
        return ResultUtils.success(chatHistoryService.pageVO(page));
    }

    /**
     * 删除指定应用的对话历史（仅应用所有者或管理员）
     */
    @PostMapping("/delete/byApp")
    public BaseResponse<Boolean> deleteByApp(@RequestBody ChatHistoryQueryRequest requestBody, HttpServletRequest request) {
        if (requestBody == null || requestBody.getAppId() == null || requestBody.getAppId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        Long appId = requestBody.getAppId();
        User loginUser = userService.getLoginUser(request);
        App app = appService.getById(appId);
        if (app == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR);
        }
        // 仅本人或管理员可删
        if (!app.getUserId().equals(loginUser.getId()) && !com.king.kingaicodeplatform.constant.UserConstant.ADMIN_ROLE.equals(loginUser.getUserRole())) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }
        boolean result = chatHistoryService.deleteByAppId(appId);
        return ResultUtils.success(result);
    }
}



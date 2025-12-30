package com.yancheng.buddyfinder.controller;

import com.yancheng.buddyfinder.dto.CreateBuddyRequestDTO;
import com.yancheng.buddyfinder.entity.BuddyRequest;
import com.yancheng.buddyfinder.service.BuddyRequestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 找搭子需求控制器
 * 提供找搭子需求的REST API接口
 */
@RestController
@RequestMapping("/api/buddy-requests")
@RequiredArgsConstructor
public class BuddyRequestController {

    private final BuddyRequestService buddyRequestService;

    /**
     * 获取所有找搭子需求列表
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllRequests(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String status) {
        
        List<BuddyRequest> requests;
        
        // 根据参数过滤
        if (category != null && !category.isEmpty()) {
            requests = buddyRequestService.getRequestsByCategory(category);
        } else if (status != null && !status.isEmpty()) {
            requests = buddyRequestService.getRequestsByStatus(status);
        } else {
            requests = buddyRequestService.getAllRequests();
        }

        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        response.put("data", requests);
        response.put("count", requests.size());
        
        return ResponseEntity.ok(response);
    }

    /**
     * 根据ID获取找搭子需求详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getRequestById(@PathVariable Long id) {
        try {
            BuddyRequest request = buddyRequestService.getRequestById(id);
            
            Map<String, Object> response = new HashMap<>();
            response.put("status", "success");
            response.put("data", request);
            
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("status", "error");
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 获取即将开始的活动
     */
    @GetMapping("/upcoming")
    public ResponseEntity<Map<String, Object>> getUpcomingRequests() {
        List<BuddyRequest> requests = buddyRequestService.getUpcomingRequests();
        
        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        response.put("data", requests);
        response.put("count", requests.size());
        
        return ResponseEntity.ok(response);
    }

    /**
     * 获取所有分类
     */
    @GetMapping("/categories")
    public ResponseEntity<Map<String, Object>> getCategories() {
        List<String> categories = List.of("SPORTS", "GAME", "TRAVEL", "FOOD", "MOVIE", "OTHER");
        
        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        response.put("data", categories);
        
        return ResponseEntity.ok(response);
    }

    /**
     * 关键词搜索
     * 在标题和描述中搜索
     */
    @GetMapping("/search")
    public ResponseEntity<Map<String, Object>> search(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String location) {
        
        List<BuddyRequest> requests;
        
        // 如果有关键词或其他搜索条件，使用多条件搜索
        if (keyword != null || category != null || status != null || location != null) {
            requests = buddyRequestService.searchByConditions(category, status, location, keyword);
        } else {
            // 没有搜索条件，返回所有
            requests = buddyRequestService.getAllRequests();
        }

        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        response.put("data", requests);
        response.put("count", requests.size());
        
        return ResponseEntity.ok(response);
    }

    /**
     * 创建找搭子需求
     * 用户发布新的找搭子需求
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> createRequest(@Valid @RequestBody CreateBuddyRequestDTO dto) {
        try {
            // 将DTO转换为实体对象
            BuddyRequest request = new BuddyRequest();
            request.setUserId(dto.getUserId());
            request.setTitle(dto.getTitle());
            request.setDescription(dto.getDescription());
            request.setCategory(dto.getCategory());
            request.setLocation(dto.getLocation());
            request.setActivityTime(dto.getActivityTime());
            request.setRequiredCount(dto.getRequiredCount());
            request.setGenderRequirement(dto.getGenderRequirement() != null ? dto.getGenderRequirement() : "ALL");
            request.setMinAge(dto.getMinAge());
            request.setMaxAge(dto.getMaxAge());
            request.setContact(dto.getContact());

            // 创建需求（内部会自动处理Redis GEO）
            BuddyRequest createdRequest = buddyRequestService.createRequest(request);

            Map<String, Object> response = new HashMap<>();
            response.put("status", "success");
            response.put("message", "找搭子需求发布成功！");
            response.put("data", createdRequest);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("status", "error");
            response.put("message", "发布失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 获取最热门的找搭子需求（首页推荐）
     * 使用Redis Sorted Set实现，返回热度最高的10个需求
     */
    @GetMapping("/hot")
    public ResponseEntity<Map<String, Object>> getHotRequests(
            @RequestParam(defaultValue = "10") int limit) {
        
        List<BuddyRequest> hotRequests = buddyRequestService.getHotRequests(limit);

        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        response.put("data", hotRequests);
        response.put("count", hotRequests.size());

        return ResponseEntity.ok(response);
    }

    /**
     * 获取用户发布的所有需求
     */
    @GetMapping("/my/{userId}")
    public ResponseEntity<Map<String, Object>> getMyRequests(@PathVariable Long userId) {
        List<BuddyRequest> requests = buddyRequestService.getRequestsByUserId(userId);

        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        response.put("data", requests);
        response.put("count", requests.size());

        return ResponseEntity.ok(response);
    }

    /**
     * 更新需求
     */
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateRequest(
            @PathVariable Long id,
            @Valid @RequestBody CreateBuddyRequestDTO dto) {
        try {
            BuddyRequest request = new BuddyRequest();
            request.setTitle(dto.getTitle());
            request.setDescription(dto.getDescription());
            request.setCategory(dto.getCategory());
            request.setLocation(dto.getLocation());
            request.setActivityTime(dto.getActivityTime());
            request.setRequiredCount(dto.getRequiredCount());
            request.setGenderRequirement(dto.getGenderRequirement() != null ? dto.getGenderRequirement() : "ALL");
            request.setMinAge(dto.getMinAge());
            request.setMaxAge(dto.getMaxAge());
            request.setContact(dto.getContact());

            BuddyRequest updatedRequest = buddyRequestService.updateRequest(id, request);

            Map<String, Object> response = new HashMap<>();
            response.put("status", "success");
            response.put("message", "需求更新成功");
            response.put("data", updatedRequest);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("status", "error");
            response.put("message", "更新失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 删除需求
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteRequest(@PathVariable Long id) {
        try {
            buddyRequestService.deleteRequest(id);

            Map<String, Object> response = new HashMap<>();
            response.put("status", "success");
            response.put("message", "需求删除成功");

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("status", "error");
            response.put("message", "删除失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 记录需求被查看（用于更新热度分数）
     */
    @PostMapping("/{id}/view")
    public ResponseEntity<Map<String, Object>> recordView(@PathVariable Long id) {
        try {
            buddyRequestService.onRequestViewed(id);
            
            Map<String, Object> response = new HashMap<>();
            response.put("status", "success");
            response.put("message", "查看记录已更新");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("status", "error");
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}


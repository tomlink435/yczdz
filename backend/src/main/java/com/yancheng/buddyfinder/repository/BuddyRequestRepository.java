package com.yancheng.buddyfinder.repository;

import com.yancheng.buddyfinder.entity.BuddyRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface BuddyRequestRepository extends JpaRepository<BuddyRequest, Long> {
    List<BuddyRequest> findByUserId(Long userId);
    List<BuddyRequest> findByStatus(String status);
    List<BuddyRequest> findByCategory(String category);
    List<BuddyRequest> findByActivityTimeAfter(LocalDateTime time);
    
    /**
     * 根据标题或描述模糊搜索
     * 搜索标题和描述中包含关键词的需求
     */
    @Query("SELECT b FROM BuddyRequest b WHERE " +
           "b.title LIKE %:keyword% OR b.description LIKE %:keyword%")
    List<BuddyRequest> searchByKeyword(@Param("keyword") String keyword);
    
    /**
     * 根据地点模糊搜索
     */
    List<BuddyRequest> findByLocationContaining(String location);
    
    /**
     * 多条件组合搜索
     * 根据分类、状态、地点、关键词组合查询
     */
    @Query("SELECT b FROM BuddyRequest b WHERE " +
           "(:category IS NULL OR b.category = :category) AND " +
           "(:status IS NULL OR b.status = :status) AND " +
           "(:location IS NULL OR b.location LIKE %:location%) AND " +
           "(:keyword IS NULL OR b.title LIKE %:keyword% OR b.description LIKE %:keyword%)")
    List<BuddyRequest> searchByMultipleConditions(
            @Param("category") String category,
            @Param("status") String status,
            @Param("location") String location,
            @Param("keyword") String keyword);
}


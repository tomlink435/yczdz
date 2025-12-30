package com.yancheng.buddyfinder.repository;

import com.yancheng.buddyfinder.entity.Application;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ApplicationRepository extends JpaRepository<Application, Long> {
    /**
     * 根据找搭子需求ID查找所有申请
     */
    List<Application> findByBuddyRequestId(Long buddyRequestId);
    
    /**
     * 根据申请人ID查找该用户的所有申请
     */
    List<Application> findByApplicantId(Long applicantId);
    
    /**
     * 根据状态查找申请
     */
    List<Application> findByStatus(String status);
    
    /**
     * 检查用户是否已经申请过某个需求
     */
    boolean existsByBuddyRequestIdAndApplicantId(Long buddyRequestId, Long applicantId);
    
    /**
     * 查找用户对某个需求的申请
     */
    Optional<Application> findByBuddyRequestIdAndApplicantId(Long buddyRequestId, Long applicantId);
    
    /**
     * 统计某个需求已通过的申请数量
     */
    @Query("SELECT COUNT(a) FROM Application a WHERE a.buddyRequestId = :requestId AND a.status = 'ACCEPTED'")
    long countAcceptedApplicationsByRequestId(@Param("requestId") Long requestId);
}


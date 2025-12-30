package com.yancheng.buddyfinder.repository;

import com.yancheng.buddyfinder.entity.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {
    /**
     * 根据接收者ID查找所有消息
     */
    List<Message> findByReceiverId(Long receiverId);
    
    /**
     * 根据接收者ID和是否已读查找消息
     */
    List<Message> findByReceiverIdAndIsRead(Long receiverId, Boolean isRead);
    
    /**
     * 统计接收者的未读消息数
     */
    long countByReceiverIdAndIsReadFalse(Long receiverId);
}


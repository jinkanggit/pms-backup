package com.jinkang.blogservice.repository;

import com.jinkang.blogservice.entity.AiChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AiChatMessageRepository extends JpaRepository<AiChatMessage, Integer> {

    List<AiChatMessage> findBySessionIdOrderByCreateTimeAsc(Integer sessionId);

    void deleteBySessionId(Integer sessionId);
}

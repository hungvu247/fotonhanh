package com.fotonhanh.repository;

import com.fotonhanh.entity.MessageEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MessageRepository extends JpaRepository<MessageEntity, Long> {

    List<MessageEntity> findByConversation_ConversationIdOrderByCreatedAtAsc(Long conversationId);
}

package com.gamehub.repository.jpa;

import com.gamehub.entity.jpa.TicketOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.Optional;

public interface TicketOrderRepository extends JpaRepository<TicketOrder, Long> {
    Optional<TicketOrder> findByMatch_IdAndUser_IdAndRequestId(Long matchId, Long userId, String requestId);

    @Query("select coalesce(sum(o.quantity), 0) from TicketOrder o where o.match.id = :matchId")
    long sold(Long matchId);

    @Query("select coalesce(sum(o.quantity), 0) from TicketOrder o where o.match.id = :matchId and o.user.id = :userId")
    long boughtByUser(Long matchId, Long userId);
}

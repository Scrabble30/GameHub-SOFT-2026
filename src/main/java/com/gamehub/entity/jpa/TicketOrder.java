package com.gamehub.entity.jpa;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Entity
@Table(name = "ticket_orders")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TicketOrder {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "match_id")
    private Match match;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private AppUser user;
    @Column(name = "request_id", nullable = false, columnDefinition = "CHAR(36)")
    private String requestId;
    private int quantity;
    @Column(name = "total_dkk", precision = 10, scale = 2)
    private BigDecimal totalDkk;

    public TicketOrder(Match match, AppUser user, String requestId, int quantity, BigDecimal totalDkk) {
        this.match = match;
        this.user = user;
        this.requestId = requestId;
        this.quantity = quantity;
        this.totalDkk = totalDkk;
    }
}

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

    @Column(name = "holder_name", length = 150)
    private String holderName;
    @Column(name = "holder_address", length = 255)
    private String holderAddress;
    @Column(name = "holder_zip", length = 20)
    private String holderZip;

    public TicketOrder(Match match, AppUser user, String requestId, int quantity, BigDecimal totalDkk,
                       String holderName, String holderAddress, String holderZip) {
        this.match = match;
        this.user = user;
        this.requestId = requestId;
        this.quantity = quantity;
        this.totalDkk = totalDkk;
        this.holderName = holderName;
        this.holderAddress = holderAddress;
        this.holderZip = holderZip;
    }
}

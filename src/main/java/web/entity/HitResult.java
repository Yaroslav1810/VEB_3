package web.entity;



import javax.persistence.*;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "hits")
public class HitResult implements Serializable {

    public HitResult(){}

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(precision = 30, scale = 20, nullable = false)
    private BigDecimal x;

    @Column(precision = 30, scale = 20, nullable = false)
    private BigDecimal y;

    @Column(precision = 30, scale = 20, nullable = false)
    private BigDecimal r;


    @Column(nullable = false)
    private boolean hit;

    @Column(name = "creation_time", nullable = false)
    private LocalDateTime creationTime;

    @Column(name = "session_id", nullable = false)
    private String sessionId;

    public HitResult(BigDecimal x, BigDecimal y, BigDecimal r, boolean hit, String sessionId) {
        this.x = x; this.y = y; this.r = r; this.hit = hit; this.creationTime = LocalDateTime.now(); this.sessionId = sessionId;
    }

    public Long getId() {
        return id;
    }
    public BigDecimal getX() { return x; }
    public BigDecimal getY() { return y; }
    public BigDecimal getR() { return r; }
    public boolean getHit() { return hit; }
    public LocalDateTime getCreationTime() { return creationTime; }

    public String getSessionId() {
        return sessionId;
    }

    public void setX(BigDecimal x) {
        this.x = x;
    }

    public void setY(BigDecimal y) {
        this.y = y;
    }

    public void setR(BigDecimal r) {
        this.r = r;
    }

    public void setHit(boolean hit) {
        this.hit = hit;
    }

    public void setCreationTime(LocalDateTime creationTime) {
        this.creationTime = creationTime;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }
}

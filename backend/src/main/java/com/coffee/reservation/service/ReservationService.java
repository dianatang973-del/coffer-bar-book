package com.coffee.reservation.service;

import com.coffee.reservation.dto.RatingRequest;
import com.coffee.reservation.dto.ReservationRequest;
import com.coffee.reservation.entity.Reservation;
import com.coffee.reservation.entity.Seat;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class ReservationService {

    private final Map<Long, Reservation> store = new ConcurrentHashMap<>();
    private final AtomicLong idGen = new AtomicLong(1);
    private final SeatService seatService;

    public ReservationService(SeatService seatService) {
        this.seatService = seatService;
    }

    public synchronized Reservation create(ReservationRequest req) {
        if (req.getSeatId() == null || req.getStartTime() == null || req.getEndTime() == null) {
            throw new IllegalArgumentException("缺少必要参数");
        }
        if (!req.getEndTime().isAfter(req.getStartTime())) {
            throw new IllegalArgumentException("结束时间必须晚于开始时间");
        }
        Seat seat = seatService.findById(req.getSeatId())
                .orElseThrow(() -> new IllegalArgumentException("座位不存在"));

        // 检查时间冲突
        boolean conflict = store.values().stream()
                .filter(r -> r.getSeatId().equals(req.getSeatId()))
                .filter(r -> "BOOKED".equals(r.getStatus()) || "CHECKED_IN".equals(r.getStatus()))
                .anyMatch(r -> req.getStartTime().isBefore(r.getEndTime())
                        && req.getEndTime().isAfter(r.getStartTime()));
        if (conflict) {
            throw new IllegalStateException("该时间段座位已被预约");
        }

        Reservation r = new Reservation();
        r.setId(idGen.getAndIncrement());
        r.setUserId(req.getUserId() == null ? 1L : req.getUserId());
        r.setUserName(req.getUserName() == null ? "访客" : req.getUserName());
        r.setSeatId(seat.getId());
        r.setSeatNo(seat.getSeatNo());
        r.setStartTime(req.getStartTime());
        r.setEndTime(req.getEndTime());
        r.setStatus("BOOKED");
        r.setCreatedAt(LocalDateTime.now());
        store.put(r.getId(), r);

        seatService.updateStatus(seat.getId(), "RESERVED");
        return r;
    }

    public List<Reservation> listByUser(Long userId) {
        List<Reservation> list = new ArrayList<>();
        for (Reservation r : store.values()) {
            if (userId == null || userId.equals(r.getUserId())) {
                list.add(r);
            }
        }
        list.sort(Comparator.comparing(Reservation::getCreatedAt).reversed());
        return list;
    }

    public Optional<Reservation> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    public synchronized Reservation cancel(Long id) {
        Reservation r = store.get(id);
        if (r == null) throw new IllegalArgumentException("预约不存在");
        if (!"BOOKED".equals(r.getStatus())) {
            throw new IllegalStateException("当前状态无法取消");
        }
        r.setStatus("CANCELLED");
        refreshSeatStatus(r.getSeatId());
        return r;
    }

    public synchronized Reservation checkIn(Long id) {
        Reservation r = store.get(id);
        if (r == null) throw new IllegalArgumentException("预约不存在");
        if (!"BOOKED".equals(r.getStatus())) {
            throw new IllegalStateException("当前状态无法签到");
        }
        r.setStatus("CHECKED_IN");
        r.setCheckedInAt(LocalDateTime.now());
        seatService.updateStatus(r.getSeatId(), "OCCUPIED");
        return r;
    }

    public synchronized Reservation rate(Long id, RatingRequest req) {
        Reservation r = store.get(id);
        if (r == null) throw new IllegalArgumentException("预约不存在");
        if (req.getRating() == null || req.getRating() < 1 || req.getRating() > 5) {
            throw new IllegalArgumentException("评分必须在 1-5 之间");
        }
        // 已签到或已结束的预约都允许评价
        if (!"CHECKED_IN".equals(r.getStatus()) && !"COMPLETED".equals(r.getStatus())) {
            // 如果时间已过，允许评价
            if (r.getEndTime() != null && r.getEndTime().isBefore(LocalDateTime.now())) {
                r.setStatus("COMPLETED");
            } else {
                throw new IllegalStateException("仅签到/已完成的预约可评价");
            }
        }
        r.setRating(req.getRating());
        r.setComment(req.getComment());
        if ("CHECKED_IN".equals(r.getStatus())) {
            r.setStatus("COMPLETED");
        }
        refreshSeatStatus(r.getSeatId());
        return r;
    }

    private void refreshSeatStatus(Long seatId) {
        boolean active = store.values().stream()
                .filter(x -> x.getSeatId().equals(seatId))
                .anyMatch(x -> "BOOKED".equals(x.getStatus()) || "CHECKED_IN".equals(x.getStatus()));
        seatService.updateStatus(seatId, active ? "RESERVED" : "FREE");
    }
}

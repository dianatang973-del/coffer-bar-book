package com.coffee.reservation.service;

import com.coffee.reservation.entity.Seat;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class SeatService {

    private final Map<Long, Seat> seats = new ConcurrentHashMap<>();
    private final AtomicLong idGen = new AtomicLong(1);

    @PostConstruct
    public void init() {
        // 4 行 x 6 列 = 24 个座位，分两个区域
        int rows = 4, cols = 6;
        for (int r = 1; r <= rows; r++) {
            for (int c = 1; c <= cols; c++) {
                long id = idGen.getAndIncrement();
                String area = r <= 2 ? "靠窗区" : "大厅区";
                String seatNo = String.format("%c%d", (char) ('A' + r - 1), c);
                seats.put(id, new Seat(id, seatNo, r, c, area, "FREE"));
            }
        }
    }

    public List<Seat> listAll() {
        List<Seat> list = new ArrayList<>(seats.values());
        list.sort((a, b) -> a.getId().compareTo(b.getId()));
        return list;
    }

    public Optional<Seat> findById(Long id) {
        return Optional.ofNullable(seats.get(id));
    }

    public void updateStatus(Long id, String status) {
        Seat seat = seats.get(id);
        if (seat != null) {
            seat.setStatus(status);
        }
    }
}

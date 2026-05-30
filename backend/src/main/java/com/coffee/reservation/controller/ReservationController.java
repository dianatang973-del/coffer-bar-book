package com.coffee.reservation.controller;

import com.coffee.reservation.dto.ApiResponse;
import com.coffee.reservation.dto.RatingRequest;
import com.coffee.reservation.dto.ReservationRequest;
import com.coffee.reservation.entity.Reservation;
import com.coffee.reservation.service.ReservationService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @PostMapping
    public ApiResponse<Reservation> create(@RequestBody ReservationRequest req) {
        return ApiResponse.success("预约成功", reservationService.create(req));
    }

    @GetMapping("/me")
    public ApiResponse<List<Reservation>> myReservations(@RequestParam(required = false) Long userId) {
        return ApiResponse.success(reservationService.listByUser(userId));
    }

    @PostMapping("/{id}/cancel")
    public ApiResponse<Reservation> cancel(@PathVariable Long id) {
        return ApiResponse.success("已取消预约", reservationService.cancel(id));
    }

    @PostMapping("/{id}/checkin")
    public ApiResponse<Reservation> checkIn(@PathVariable Long id) {
        return ApiResponse.success("签到成功", reservationService.checkIn(id));
    }

    @PostMapping("/{id}/rate")
    public ApiResponse<Reservation> rate(@PathVariable Long id, @RequestBody RatingRequest req) {
        return ApiResponse.success("评价成功", reservationService.rate(id, req));
    }
}

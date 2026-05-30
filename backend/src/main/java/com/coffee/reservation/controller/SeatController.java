package com.coffee.reservation.controller;

import com.coffee.reservation.dto.ApiResponse;
import com.coffee.reservation.entity.Seat;
import com.coffee.reservation.service.SeatService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/seats")
public class SeatController {

    private final SeatService seatService;

    public SeatController(SeatService seatService) {
        this.seatService = seatService;
    }

    @GetMapping
    public ApiResponse<List<Seat>> list() {
        return ApiResponse.success(seatService.listAll());
    }
}

package com.dibimbing.ticketing_api.controller;

import com.dibimbing.ticketing_api.constant.ApiPath;
import com.dibimbing.ticketing_api.dto.common.ApiResponse;
import com.dibimbing.ticketing_api.dto.report.EventReportResponse;
import com.dibimbing.ticketing_api.dto.report.ReportSummaryResponse;
import com.dibimbing.ticketing_api.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPath.REPORTS)
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<ReportSummaryResponse>> summary() {
        return ResponseEntity.ok(ApiResponse.<ReportSummaryResponse>builder()
                .message("Summary report fetched successfully")
                .data(reportService.getSummary())
                .build());
    }

    @GetMapping("/event/{id}")
    public ResponseEntity<ApiResponse<EventReportResponse>> eventReport(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.<EventReportResponse>builder()
                .message("Event report fetched successfully")
                .data(reportService.getEventReport(id))
                .build());
    }
}

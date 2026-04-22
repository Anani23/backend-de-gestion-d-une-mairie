package com.example.backend.controller.admin;

import com.example.backend.dto.response.StatistiqueDashboardResponse;
import com.example.backend.service.interfaces.IStatistiqueService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/stats")
@RequiredArgsConstructor
public class StatistiqueController {

    private final IStatistiqueService statistiqueService;

    // Cette méthode répondra à /api/admin/stats ET /api/admin/stats/dashboard
    @GetMapping({"", "/dashboard"})
    public ResponseEntity<StatistiqueDashboardResponse> getDashboardComplet() {
        return ResponseEntity.ok(statistiqueService.getGlobalDashboard());
    }
}
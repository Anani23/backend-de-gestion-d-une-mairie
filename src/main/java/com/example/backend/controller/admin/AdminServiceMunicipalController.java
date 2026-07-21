package com.example.backend.controller.admin;

import com.example.backend.dto.request.ServiceMunicipalRequest;
import com.example.backend.dto.response.ServiceMunicipalResponse;
import com.example.backend.service.interfaces.IMunicipalService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/api/admin/services-municipaux")
@RequiredArgsConstructor
@CrossOrigin("*")
public class AdminServiceMunicipalController {

    private final IMunicipalService service;

    @GetMapping
    public List<ServiceMunicipalResponse> all() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public ServiceMunicipalResponse get(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    public ServiceMunicipalResponse create(@RequestBody ServiceMunicipalRequest req) {
        return service.save(req);
    }

    @PutMapping("/{id}")
    public ServiceMunicipalResponse update(@PathVariable Long id,
                                           @RequestBody ServiceMunicipalRequest req) {
        return service.update(id, req);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
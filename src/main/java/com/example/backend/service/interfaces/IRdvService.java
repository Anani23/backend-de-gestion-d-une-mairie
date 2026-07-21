package com.example.backend.service.interfaces;

import com.example.backend.dto.request.RdvRequest;
import com.example.backend.dto.response.RdvResponse;
import com.example.backend.entity.enums.StatutRdv;
import java.util.List;

public interface IRdvService {
    RdvResponse creerRendezVous(RdvRequest request, String email);
    List<RdvResponse> listerTout();
    List<RdvResponse> listerParEmail(String email);
    RdvResponse mettreAJourStatut(Long id, StatutRdv statut);
    void supprimer(Long id);
}
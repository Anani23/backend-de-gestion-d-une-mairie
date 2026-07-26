package com.example.backend.service.impl;

import com.example.backend.dto.request.ReservationRequest;
import com.example.backend.dto.response.ReservationResponse;
import com.example.backend.entity.BienMunicipal;
import com.example.backend.entity.Reservation;
import com.example.backend.entity.User;
import com.example.backend.entity.enums.ReservationStatus;
import com.example.backend.exception.BadRequestException;
import com.example.backend.exception.ConflictException;
import com.example.backend.mapper.ReservationMapper;
import com.example.backend.repository.BienRepository;
import com.example.backend.repository.ReservationRepository;
import com.example.backend.repository.UserRepository;
import com.example.backend.service.interfaces.IReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReservationServiceImpl implements IReservationService {

    private final ReservationRepository reservationRepository;
    private final UserRepository userRepository;
    private final BienRepository bienRepository;
    private final ReservationMapper reservationMapper;

    @Override
    @Transactional
    public ReservationResponse createReservation(ReservationRequest request, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé avec l'email : " + email));

        BienMunicipal bien = bienRepository.findById(request.getBienId())
                .orElseThrow(() -> new RuntimeException("Bien municipal non trouvé avec l'ID : " + request.getBienId()));

        LocalDateTime dateDebut = request.getDateDebut();
        LocalDateTime dateFin = request.getDateFin();

        if (dateDebut == null || dateFin == null) {
            throw new BadRequestException("Les dates de début et de fin sont obligatoires");
        }
        if (dateDebut.isBefore(LocalDateTime.now())) {
            throw new BadRequestException("La date de début ne peut pas être dans le passé");
        }
        if (!dateFin.isAfter(dateDebut)) {
            throw new BadRequestException("La date de fin doit être postérieure à la date de début");
        }
        if (!reservationRepository.findOverlapping(bien.getId(), dateDebut, dateFin).isEmpty()) {
            throw new ConflictException("Ce bien est déjà réservé sur ce créneau");
        }

        Reservation res = Reservation.builder()
                .citoyen(user)
                .bien(bien)
                .dateDebut(dateDebut)
                .dateFin(dateFin)
                .motif(request.getMotif())
                .statut(ReservationStatus.EN_ATTENTE)
                .build();

        return reservationMapper.toResponse(reservationRepository.save(res));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationResponse> getMyReservations(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé avec l'email : " + email));

        return reservationRepository.findByCitoyenOrderByCreatedAtDesc(user)
                .stream()
                .map(reservationMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public ReservationResponse getReservationById(Long id, String email) {
        Reservation res = reservationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Réservation introuvable avec l'ID : " + id));

        if (!res.getCitoyen().getEmail().equals(email)) {
            throw new RuntimeException("Accès non autorisé à cette réservation");
        }

        return reservationMapper.toResponse(res);
    }

    @Override
    @Transactional
    public void cancelReservation(Long id, String email) {
        Reservation res = reservationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Réservation introuvable avec l'ID : " + id));

        if (!res.getCitoyen().getEmail().equals(email)) {
            throw new RuntimeException("Action non autorisée");
        }

        res.setStatut(ReservationStatus.ANNULEE);
        reservationRepository.save(res);
    }

    // ==========================================
    // --- MÉTHODES POUR L'AGENT (AGENDA) ---
    // ==========================================

    @Override
    @Transactional(readOnly = true)
    public List<ReservationResponse> getAllReservations() {
        return reservationRepository.findAll().stream()
                .map(reservationMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationResponse> getReservationsByStatus(ReservationStatus status) {
        return reservationRepository.findByStatut(status).stream()
                .map(reservationMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ReservationResponse updateReservationStatus(Long id, ReservationStatus status) {
        Reservation res = reservationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Réservation introuvable avec l'ID : " + id));

        res.setStatut(status);
        return reservationMapper.toResponse(reservationRepository.save(res));
    }
}
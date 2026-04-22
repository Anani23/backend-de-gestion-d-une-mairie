package com.example.backend.service.impl;

import com.example.backend.dto.request.ReservationRequest;
import com.example.backend.dto.response.ReservationResponse;
import com.example.backend.entity.BienMunicipal;
import com.example.backend.entity.Reservation;
import com.example.backend.entity.User;
import com.example.backend.exception.ResourceNotFoundException;
import com.example.backend.repository.BienRepository;
import com.example.backend.repository.ReservationRepository;
import com.example.backend.repository.UserRepository;
import com.example.backend.service.interfaces.IReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReservationServiceImpl implements IReservationService {

    private final ReservationRepository reservationRepository;
    private final UserRepository userRepository;
    private final BienRepository bienRepository;

    @Override
    @Transactional(readOnly = true)
    public List<ReservationResponse> getAllReservations() {
        return reservationRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationResponse> findPendingReservations() {
        return reservationRepository.findByStatut("EN_ATTENTE").stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ReservationResponse createReservation(ReservationRequest request, String userEmail) {
        // 1. Récupérer le citoyen via son email (issu du token JWT)
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur", "email", userEmail));

        // 2. Récupérer le bien spécifique (et non la catégorie)
        BienMunicipal bien = bienRepository.findById(request.bienId())
                .orElseThrow(() -> new ResourceNotFoundException("Bien Municipal", "id", request.bienId()));

        // 3. Logique métier : Vérification des dates
        if (request.dateFin().isBefore(request.dateDebut())) {
            throw new IllegalArgumentException("La date de fin ne peut pas être antérieure à la date de début.");
        }

        // 4. Construction de l'entité avec le Builder
        Reservation reservation = Reservation.builder()
                .dateDebut(request.dateDebut())
                .dateFin(request.dateFin())
                .statut("EN_ATTENTE")
                .citoyen(user)
                .bien(bien) // Correction du type ici : BienMunicipal
                .build();

        return mapToResponse(reservationRepository.save(reservation));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationResponse> getMyReservations(String userEmail) {
        return reservationRepository.findByCitoyenEmail(userEmail).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ReservationResponse updateReservationStatus(Long id, String statut) {
        Reservation res = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Réservation", "id", id));

        // On normalise le statut en majuscules (ex: VALIDE, REJETE)
        res.setStatut(statut.toUpperCase());
        return mapToResponse(reservationRepository.save(res));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationResponse> getReservationsByDate(LocalDate date) {
        // Utilise la méthode personnalisée du repository pour filtrer par jour
        return reservationRepository.findByDateDebut(date).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Transforme l'entité Reservation en DTO de réponse pour le frontend
     */
    private ReservationResponse mapToResponse(Reservation reservation) {
        return ReservationResponse.builder()
                .id(reservation.getId())
                .dateDebut(reservation.getDateDebut())
                .dateFin(reservation.getDateFin())
                .statut(reservation.getStatut())
                // Protection contre les NullPointer si les relations sont absentes
                .bienNom(reservation.getBien() != null ? reservation.getBien().getNom() : "Bien non défini")
                .citoyenNom(reservation.getCitoyen() != null ?
                        reservation.getCitoyen().getNom() + " " + reservation.getCitoyen().getPrenom() : "Anonyme")
                .build();
    }
}
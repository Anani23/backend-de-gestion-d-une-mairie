package com.example.backend.repository;

import com.example.backend.entity.Reservation;
import com.example.backend.entity.User;
import com.example.backend.entity.enums.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    // Pour le citoyen : voir ses propres demandes
    List<Reservation> findByCitoyenOrderByCreatedAtDesc(User citoyen);

    // Pour l'agent (Agenda) : filtrer par statut (EN_ATTENTE, etc.)
    List<Reservation> findByStatut(ReservationStatus statut);

    // Optionnel : voir toutes les réservations triées par date de début
    List<Reservation> findAllByOrderByDateDebutAsc();
}
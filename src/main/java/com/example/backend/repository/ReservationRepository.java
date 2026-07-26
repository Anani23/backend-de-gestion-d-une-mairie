package com.example.backend.repository;

import com.example.backend.entity.Reservation;
import com.example.backend.entity.User;
import com.example.backend.entity.enums.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    // Pour le citoyen : voir ses propres demandes
    List<Reservation> findByCitoyenOrderByCreatedAtDesc(User citoyen);

    // Pour l'agent (Agenda) : filtrer par statut (EN_ATTENTE, etc.)
    List<Reservation> findByStatut(ReservationStatus statut);

    // Optionnel : voir toutes les réservations triées par date de début
    List<Reservation> findAllByOrderByDateDebutAsc();

    // Detecte les reservations actives (ni annulees, ni terminees) qui chevauchent
    // le creneau [dateDebut, dateFin) demande pour un meme bien, afin d'empecher le
    // double-booking.
    @Query("""
            SELECT r FROM Reservation r
            WHERE r.bien.id = :bienId
              AND r.statut IN (com.example.backend.entity.enums.ReservationStatus.EN_ATTENTE,
                                com.example.backend.entity.enums.ReservationStatus.CONFIRMEE)
              AND r.dateDebut < :dateFin
              AND r.dateFin > :dateDebut
            """)
    List<Reservation> findOverlapping(@Param("bienId") Long bienId,
                                       @Param("dateDebut") LocalDateTime dateDebut,
                                       @Param("dateFin") LocalDateTime dateFin);
}
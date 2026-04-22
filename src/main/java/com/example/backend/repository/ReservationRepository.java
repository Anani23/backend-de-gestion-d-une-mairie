package com.example.backend.repository;

import com.example.backend.entity.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    // Trouver les réservations d'un citoyen spécifique
    List<Reservation> findByCitoyenEmail(String email);

    // Trouver par statut (ex: EN_ATTENTE)
    List<Reservation> findByStatut(String statut);

    // Requête pour filtrer par date uniquement (sans l'heure)
    @Query("SELECT r FROM Reservation r WHERE CAST(r.dateDebut AS date) = :date")
    List<Reservation> findByDateDebut(@Param("date") LocalDate date);

    // Pour les statistiques globales
    long countByStatut(String statut);

    // Vérifier si un créneau est déjà pris (conflit de réservation)
    boolean existsByBienIdAndDateDebutBetween(Long bienId, LocalDateTime start, LocalDateTime end);
}
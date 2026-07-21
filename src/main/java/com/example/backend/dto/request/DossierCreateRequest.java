package com.example.backend.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * Requête envoyée depuis Angular lors de la création d'un dossier.
 * Contient les champs du formulaire + données dynamiques.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DossierCreateRequest {

    /**
     * Type de prestation demandée (ex: ACTE_NAISSANCE, PERMIS, etc.)
     */
    private String typePrestation;

    /**
     * Description libre du dossier
     */
    private String description;

    /**
     * Champs dynamiques selon le type de prestation
     * Exemple :
     * - urbanisme → numParcelle
     * - état civil → nomEnfant
     */
    private Map<String, Object> details;
}
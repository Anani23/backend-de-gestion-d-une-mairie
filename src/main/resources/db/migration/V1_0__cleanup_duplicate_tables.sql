-- ================================================
-- PHASE 1: NETTOYAGE & NORMALISATION BD GESTION MAIRIE
-- ================================================
-- SCRIPT SQL POUR NETTOYER LES TABLES DUPLIQUÉES
-- ================================================

-- STEP 1: SUPPRIMER TABLES VIDES / INUTILES
DROP TABLE IF EXISTS contacts;
DROP TABLE IF EXISTS notifications;
DROP TABLE IF EXISTS service_pieces;
DROP TABLE IF EXISTS service_municipal_piecesafournir;

-- STEP 2: FUSIONNER TABLES DUPLIQUÉES (garder une seule copie)

-- 2.1 actualite + actualites → actualites (garder actualites)
DROP TABLE IF EXISTS actualite;

-- 2.2 biens_municipaux + bien_municipal → biens_municipaux (garder biens_municipaux)
DROP TABLE IF EXISTS bien_municipal;

-- 2.3 rendezvous + rendez_vous → rendez_vous (garder rendez_vous)
DROP TABLE IF EXISTS rendezvous;

-- 2.4 reservation + reservations → reservations (garder reservations)
DROP TABLE IF EXISTS reservation;

-- 2.5 services + services_municipaux + service_municipal → services_municipaux (garder services_municipaux)
DROP TABLE IF EXISTS services;
DROP TABLE IF EXISTS service_municipal;

-- 2.6 users + utilisateurs → users (garder users - utilisé par JPA)
-- D'abord, copier données de utilisateurs vers users (si y a des différences)
INSERT INTO users (nom, prenom, email, password, telephone, role, enabled, createdAt, updatedAt)
SELECT nom, prenom, email, password, telephone, role, enabled, createdAt, updatedAt 
FROM utilisateurs 
WHERE email NOT IN (SELECT email FROM users WHERE email IS NOT NULL);

DROP TABLE IF EXISTS utilisateurs;

-- 2.7 dossiers + dossier_administratif + dossiers_administratifs → dossiers_administratifs (garder dossiers_administratifs)
DROP TABLE IF EXISTS dossiers;
DROP TABLE IF EXISTS dossier_administratif;

-- 2.8 pieces_jointes + piece_jointe → pieces_jointes (garder pieces_jointes)
DROP TABLE IF EXISTS piece_jointe;

-- ================================================
-- STEP 3: AJOUTER INDEXES POUR PERFORMANCE
-- ================================================

-- Index sur les recherches fréquentes
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_role ON users(role);
CREATE INDEX idx_biens_municipaux_categorie ON biens_municipaux(categorie_id);
CREATE INDEX idx_biens_municipaux_disponible ON biens_municipaux(disponible);
CREATE INDEX idx_rendez_vous_citoyen ON rendez_vous(citoyen_id);
CREATE INDEX idx_rendez_vous_bien ON rendez_vous(bien_id);
CREATE INDEX idx_rendez_vous_statut ON rendez_vous(statut);
CREATE INDEX idx_reservations_user ON reservations(user_id);
CREATE INDEX idx_reservations_bien ON reservations(bien_id);
CREATE INDEX idx_dossiers_administratifs_user ON dossiers_administratifs(user_id);
CREATE INDEX idx_dossiers_administratifs_statut ON dossiers_administratifs(statut);
CREATE INDEX idx_pieces_jointes_dossier ON pieces_jointes(dossier_id);
CREATE INDEX idx_actualites_published ON actualites(published);

-- ================================================
-- STEP 4: AJOUTER CONTRAINTES D'INTÉGRITÉ
-- ================================================

-- Assurer l'intégrité référentielle
ALTER TABLE biens_municipaux ADD CONSTRAINT fk_bien_categorie FOREIGN KEY (categorie_id) REFERENCES categorie_bien(id) ON DELETE SET NULL;
ALTER TABLE rendez_vous ADD CONSTRAINT fk_rdv_citoyen FOREIGN KEY (citoyen_id) REFERENCES users(id) ON DELETE CASCADE;
ALTER TABLE rendez_vous ADD CONSTRAINT fk_rdv_bien FOREIGN KEY (bien_id) REFERENCES biens_municipaux(id) ON DELETE CASCADE;
ALTER TABLE reservations ADD CONSTRAINT fk_reservation_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE;
ALTER TABLE reservations ADD CONSTRAINT fk_reservation_bien FOREIGN KEY (bien_id) REFERENCES biens_municipaux(id) ON DELETE CASCADE;
ALTER TABLE dossiers_administratifs ADD CONSTRAINT fk_dossier_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE;
ALTER TABLE pieces_jointes ADD CONSTRAINT fk_piece_dossier FOREIGN KEY (dossier_id) REFERENCES dossiers_administratifs(id) ON DELETE CASCADE;

-- ================================================
-- STEP 5: VÉRIFICATION FINALE
-- ================================================

-- Vérifier les tables restantes
SELECT TABLE_NAME FROM INFORMATION_SCHEMA.TABLES 
WHERE TABLE_SCHEMA = 'gestion_mairie' 
ORDER BY TABLE_NAME;

-- Total lignes par table
SELECT TABLE_NAME, TABLE_ROWS FROM INFORMATION_SCHEMA.TABLES 
WHERE TABLE_SCHEMA = 'gestion_mairie' 
ORDER BY TABLE_ROWS DESC;

-- ================================================
-- ✅ NETTOYAGE COMPLET
-- ================================================

-- Ajoute comment_id à activities pour gérer like/dislike des commentaires
-- Si la colonne existe déjà, ignorer cette erreur
USE tabaani_db;
ALTER TABLE activities ADD COLUMN comment_id INT NULL;

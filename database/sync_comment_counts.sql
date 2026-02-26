-- Synchronise likes_count et dislikes_count dans comments à partir de activities
-- À exécuter une seule fois pour corriger les données existantes
USE tabaani_db;

UPDATE comments c
SET 
  likes_count = (SELECT COUNT(*) FROM activities a WHERE a.comment_id = c.id AND a.activity_type = 'LIKE'),
  dislikes_count = (SELECT COUNT(*) FROM activities a WHERE a.comment_id = c.id AND a.activity_type = 'DISLIKE')
WHERE c.id > 0;

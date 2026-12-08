-- Jeu de données de démonstration : jeux, joueurs, deux tournois, équipes, rounds et matchs.
-- Migration Flyway "repeatable" : idempotente (ON CONFLICT DO NOTHING), exécutée seulement si
-- la variable d'environnement DONNEES_DEMO vaut true (placeholder Flyway ${donnees_demo}).
-- Les administrateurs ne sont pas insérés ici : l'API les crée (ADMIN_EMAIL / ADMIN_MOT_DE_PASSE).

DO $$
BEGIN
    IF '${donnees_demo}' <> 'true' THEN
        RAISE NOTICE 'DONNEES_DEMO=false : aucune donnée de démonstration insérée';
        RETURN;
    END IF;

    INSERT INTO jeux (id, titre, image_url) VALUES
        ('9f1c2a10-0000-4000-8000-000000000001', 'League of Legends', 'https://acc.local/img/lol.png'),
        ('9f1c2a10-0000-4000-8000-000000000002', 'Rocket League', 'https://acc.local/img/rl.png'),
        ('9f1c2a10-0000-4000-8000-000000000003', 'Fortnite', 'https://acc.local/img/fortnite.png')
    ON CONFLICT (id) DO NOTHING;

    INSERT INTO evenements (id, jeu_id, libelle, points) VALUES
        ('e0000000-0000-4000-8000-000000000101', '9f1c2a10-0000-4000-8000-000000000001', 'Match gagné', 3),
        ('e0000000-0000-4000-8000-000000000102', '9f1c2a10-0000-4000-8000-000000000001', 'Match nul', 1),
        ('e0000000-0000-4000-8000-000000000103', '9f1c2a10-0000-4000-8000-000000000001', 'Match perdu', 0),
        ('e0000000-0000-4000-8000-000000000104', '9f1c2a10-0000-4000-8000-000000000001', 'Pentakill', 1),
        ('e0000000-0000-4000-8000-000000000201', '9f1c2a10-0000-4000-8000-000000000002', 'Match gagné', 3),
        ('e0000000-0000-4000-8000-000000000202', '9f1c2a10-0000-4000-8000-000000000002', 'Match perdu', 0),
        ('e0000000-0000-4000-8000-000000000301', '9f1c2a10-0000-4000-8000-000000000003', 'Top 1', 5),
        ('e0000000-0000-4000-8000-000000000302', '9f1c2a10-0000-4000-8000-000000000003', 'Élimination', 1)
    ON CONFLICT (id) DO NOTHING;

    INSERT INTO joueurs (id, tagname, avatar_url) VALUES
        ('a0000000-0000-4000-8000-000000000001', 'ShadowStriker', 'https://acc.local/avatars/shadowstriker.png'),
        ('a0000000-0000-4000-8000-000000000002', 'EpicSniper', 'https://acc.local/avatars/epicsniper.png'),
        ('a0000000-0000-4000-8000-000000000003', 'DragonSlayer', 'https://acc.local/avatars/dragonslayer.png'),
        ('a0000000-0000-4000-8000-000000000004', 'MysticWarrior', 'https://acc.local/avatars/mysticwarrior.png'),
        ('a0000000-0000-4000-8000-000000000005', 'GalaxyGuardian', 'https://acc.local/avatars/galaxyguardian.png'),
        ('a0000000-0000-4000-8000-000000000006', 'VortexRider', 'https://acc.local/avatars/vortexrider.png'),
        ('a0000000-0000-4000-8000-000000000007', 'PhantomKnight', 'https://acc.local/avatars/phantomknight.png'),
        ('a0000000-0000-4000-8000-000000000008', 'TitanCrusher', 'https://acc.local/avatars/titancrusher.png'),
        ('a0000000-0000-4000-8000-000000000009', 'NinjaAssassin', 'https://acc.local/avatars/ninjaassassin.png'),
        ('a0000000-0000-4000-8000-000000000010', 'ThunderFist', 'https://acc.local/avatars/thunderfist.png')
    ON CONFLICT (id) DO NOTHING;

    INSERT INTO tournois (id, nom, actif, date_debut, date_fin, jeu_id, nombre_equipes) VALUES
        ('b0000000-0000-4000-8000-000000000001', 'Tournoi Bordeaux LOL', TRUE, '2026-04-07', '2026-04-07',
         '9f1c2a10-0000-4000-8000-000000000001', 4),
        ('b0000000-0000-4000-8000-000000000002', 'Tournoi Rochefort RL', FALSE, '2025-07-08', '2025-08-27',
         '9f1c2a10-0000-4000-8000-000000000002', 8)
    ON CONFLICT (id) DO NOTHING;

    INSERT INTO equipes (id, tournoi_id, nom, image_url, points) VALUES
        ('c0000000-0000-4000-8000-000000000001', 'b0000000-0000-4000-8000-000000000001', 'Nova Dragons', 'https://acc.local/img/nova.png', 6),
        ('c0000000-0000-4000-8000-000000000002', 'b0000000-0000-4000-8000-000000000001', 'Nebula Strikers', 'https://acc.local/img/nebula.png', 0),
        ('c0000000-0000-4000-8000-000000000003', 'b0000000-0000-4000-8000-000000000001', 'SAMERS E-SPORT', 'https://acc.local/img/samers.png', 3),
        ('c0000000-0000-4000-8000-000000000004', 'b0000000-0000-4000-8000-000000000001', 'MGT E-SPORT', 'https://acc.local/img/mgt.png', 0)
    ON CONFLICT (id) DO NOTHING;

    INSERT INTO equipe_joueurs (equipe_id, joueur_id) VALUES
        ('c0000000-0000-4000-8000-000000000001', 'a0000000-0000-4000-8000-000000000001'),
        ('c0000000-0000-4000-8000-000000000001', 'a0000000-0000-4000-8000-000000000002'),
        ('c0000000-0000-4000-8000-000000000002', 'a0000000-0000-4000-8000-000000000003'),
        ('c0000000-0000-4000-8000-000000000002', 'a0000000-0000-4000-8000-000000000004'),
        ('c0000000-0000-4000-8000-000000000003', 'a0000000-0000-4000-8000-000000000005'),
        ('c0000000-0000-4000-8000-000000000003', 'a0000000-0000-4000-8000-000000000006'),
        ('c0000000-0000-4000-8000-000000000004', 'a0000000-0000-4000-8000-000000000007'),
        ('c0000000-0000-4000-8000-000000000004', 'a0000000-0000-4000-8000-000000000008')
    ON CONFLICT DO NOTHING;

    INSERT INTO rounds (id, tournoi_id, numero) VALUES
        ('d0000000-0000-4000-8000-000000000001', 'b0000000-0000-4000-8000-000000000001', 1),
        ('d0000000-0000-4000-8000-000000000002', 'b0000000-0000-4000-8000-000000000001', 2)
    ON CONFLICT (id) DO NOTHING;

    INSERT INTO matchs (id, round_id, numero) VALUES
        ('f0000000-0000-4000-8000-000000000001', 'd0000000-0000-4000-8000-000000000001', 1),
        ('f0000000-0000-4000-8000-000000000002', 'd0000000-0000-4000-8000-000000000001', 2),
        ('f0000000-0000-4000-8000-000000000003', 'd0000000-0000-4000-8000-000000000002', 1)
    ON CONFLICT (id) DO NOTHING;

    INSERT INTO scores (match_id, equipe_id, score) VALUES
        ('f0000000-0000-4000-8000-000000000001', 'c0000000-0000-4000-8000-000000000001', 3),
        ('f0000000-0000-4000-8000-000000000001', 'c0000000-0000-4000-8000-000000000002', 0),
        ('f0000000-0000-4000-8000-000000000002', 'c0000000-0000-4000-8000-000000000003', 3),
        ('f0000000-0000-4000-8000-000000000002', 'c0000000-0000-4000-8000-000000000004', 2),
        ('f0000000-0000-4000-8000-000000000003', 'c0000000-0000-4000-8000-000000000001', 0),
        ('f0000000-0000-4000-8000-000000000003', 'c0000000-0000-4000-8000-000000000003', 0)
    ON CONFLICT DO NOTHING;
END
$$;

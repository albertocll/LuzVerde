-- Luz Verde deja de ser solo para empleo de tecnología: vale para cualquier sector.
-- "Tecnologías" pasa a "habilidades", la web profesional ya no tiene por qué ser GitHub
-- y el perfil guarda datos que piden muchas ofertas fuera de la oficina.

ALTER TABLE perfil_tecnologias RENAME TO perfil_habilidades;
ALTER TABLE perfil_habilidades ALTER COLUMN nombre TYPE varchar(100);

ALTER TABLE perfil_proyectos RENAME COLUMN tecnologias TO herramientas;

ALTER TABLE perfiles RENAME COLUMN github TO web;
ALTER TABLE perfiles ADD COLUMN disponibilidad  varchar(300);
ALTER TABLE perfiles ADD COLUMN carnet_conducir varchar(30);
ALTER TABLE perfiles ADD COLUMN vehiculo_propio boolean;

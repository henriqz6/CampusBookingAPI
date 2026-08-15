INSERT INTO users (id,name,email,password_hash,role,active,created_at,updated_at) VALUES
  (1,'Henrique Aluno','aluno@campus.demo','$2b$10$6lgHqVRRlZD6f2tovVwHleXKwKn/L0lPw7zslxS7PELw7QMKFzmJ6','STUDENT',TRUE,NOW(6),NOW(6)),
  (2,'Marina Professora','professor@campus.demo','$2b$10$6lgHqVRRlZD6f2tovVwHleXKwKn/L0lPw7zslxS7PELw7QMKFzmJ6','PROFESSOR',TRUE,NOW(6),NOW(6)),
  (3,'Rafael Administrador','admin@campus.demo','$2b$10$6lgHqVRRlZD6f2tovVwHleXKwKn/L0lPw7zslxS7PELw7QMKFzmJ6','ADMIN',TRUE,NOW(6),NOW(6))
ON DUPLICATE KEY UPDATE name=VALUES(name),password_hash=VALUES(password_hash),role=VALUES(role),active=VALUES(active),updated_at=NOW(6);

INSERT INTO buildings (id,code,name,address,active) VALUES
  (1,'BLOCO-A','Bloco Acadêmico A','Rua do Conhecimento, 100 — São Paulo',TRUE),
  (2,'INOVACAO','Centro de Inovação','Avenida Universitária, 240 — São Paulo',TRUE)
ON DUPLICATE KEY UPDATE name=VALUES(name),address=VALUES(address),active=VALUES(active);

INSERT INTO resources (id,code,name,description,active) VALUES
  (1,'PROJECTOR','Projetor','Projetor digital com entrada HDMI',TRUE),
  (2,'COMPUTERS','Computadores','Estações de trabalho para estudantes',TRUE),
  (3,'ACCESSIBILITY','Acessibilidade','Acesso sem degraus e espaço para cadeira de rodas',TRUE),
  (4,'VIDEO_CONFERENCE','Videoconferência','Câmera, microfone e tela para reuniões híbridas',TRUE),
  (5,'WHITEBOARD','Lousa','Lousa branca e marcadores',TRUE)
ON DUPLICATE KEY UPDATE name=VALUES(name),description=VALUES(description),active=VALUES(active);

INSERT INTO rooms (id,building_id,code,name,type,capacity,active,version) VALUES
  (1,1,'A-101','Sala Horizonte','CLASSROOM',40,TRUE,0),
  (2,1,'LAB-02','Laboratório Ada','LABORATORY',28,TRUE,0),
  (3,2,'AUD-01','Auditório Conexão','AUDITORIUM',120,TRUE,0),
  (4,2,'EST-04','Sala de Estudos Turing','STUDY_ROOM',12,TRUE,0)
ON DUPLICATE KEY UPDATE name=VALUES(name),type=VALUES(type),capacity=VALUES(capacity),active=VALUES(active);

INSERT IGNORE INTO room_resources (room_id,resource_id) VALUES (1,1),(1,3),(1,5),(2,1),(2,2),(2,3),(3,1),(3,3),(3,4),(4,3),(4,5);

INSERT INTO operating_hours (room_id,day_of_week,opens_at,closes_at)
SELECT r.id,d.day_name,'07:00:00','22:00:00' FROM rooms r JOIN (
  SELECT 'MONDAY' day_name UNION ALL SELECT 'TUESDAY' UNION ALL SELECT 'WEDNESDAY' UNION ALL SELECT 'THURSDAY' UNION ALL SELECT 'FRIDAY'
) d ON 1=1
ON DUPLICATE KEY UPDATE opens_at=VALUES(opens_at),closes_at=VALUES(closes_at);

INSERT INTO operating_hours (room_id,day_of_week,opens_at,closes_at)
SELECT r.id,d.day_name,'08:00:00','16:00:00' FROM rooms r JOIN (
  SELECT 'SATURDAY' day_name
) d ON 1=1
ON DUPLICATE KEY UPDATE opens_at=VALUES(opens_at),closes_at=VALUES(closes_at);

INSERT INTO maintenance_blocks (id,room_id,starts_at,ends_at,reason) VALUES
  (1,2,DATE_ADD(CURRENT_DATE,INTERVAL 10 DAY),DATE_ADD(DATE_ADD(CURRENT_DATE,INTERVAL 10 DAY),INTERVAL 4 HOUR),'Atualização preventiva dos computadores')
ON DUPLICATE KEY UPDATE starts_at=VALUES(starts_at),ends_at=VALUES(ends_at),reason=VALUES(reason);

ALTER TABLE users AUTO_INCREMENT=100;
ALTER TABLE buildings AUTO_INCREMENT=100;
ALTER TABLE resources AUTO_INCREMENT=100;
ALTER TABLE rooms AUTO_INCREMENT=100;
ALTER TABLE maintenance_blocks AUTO_INCREMENT=100;

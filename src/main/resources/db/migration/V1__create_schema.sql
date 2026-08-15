CREATE TABLE users (
  id BIGINT NOT NULL AUTO_INCREMENT,
  name VARCHAR(120) NOT NULL,
  email VARCHAR(160) NOT NULL,
  password_hash VARCHAR(100) NOT NULL,
  role VARCHAR(20) NOT NULL,
  active BOOLEAN NOT NULL DEFAULT TRUE,
  created_at DATETIME(6) NOT NULL,
  updated_at DATETIME(6) NOT NULL,
  CONSTRAINT pk_users PRIMARY KEY (id),
  CONSTRAINT uk_users_email UNIQUE (email),
  CONSTRAINT ck_users_role CHECK (role IN ('STUDENT','PROFESSOR','ADMIN')),
  INDEX idx_users_role_active (role, active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE buildings (
  id BIGINT NOT NULL AUTO_INCREMENT,
  code VARCHAR(20) NOT NULL,
  name VARCHAR(120) NOT NULL,
  address VARCHAR(240) NOT NULL,
  active BOOLEAN NOT NULL DEFAULT TRUE,
  CONSTRAINT pk_buildings PRIMARY KEY (id),
  CONSTRAINT uk_buildings_code UNIQUE (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE resources (
  id BIGINT NOT NULL AUTO_INCREMENT,
  code VARCHAR(40) NOT NULL,
  name VARCHAR(100) NOT NULL,
  description VARCHAR(300),
  active BOOLEAN NOT NULL DEFAULT TRUE,
  CONSTRAINT pk_resources PRIMARY KEY (id),
  CONSTRAINT uk_resources_code UNIQUE (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE rooms (
  id BIGINT NOT NULL AUTO_INCREMENT,
  building_id BIGINT NOT NULL,
  code VARCHAR(30) NOT NULL,
  name VARCHAR(120) NOT NULL,
  type VARCHAR(30) NOT NULL,
  capacity INT NOT NULL,
  active BOOLEAN NOT NULL DEFAULT TRUE,
  version BIGINT NOT NULL DEFAULT 0,
  CONSTRAINT pk_rooms PRIMARY KEY (id),
  CONSTRAINT fk_rooms_building FOREIGN KEY (building_id) REFERENCES buildings(id),
  CONSTRAINT uk_room_building_code UNIQUE (building_id, code),
  CONSTRAINT ck_room_capacity CHECK (capacity > 0),
  CONSTRAINT ck_room_type CHECK (type IN ('CLASSROOM','LABORATORY','AUDITORIUM','STUDY_ROOM')),
  INDEX idx_room_capacity_active (capacity, active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE room_resources (
  room_id BIGINT NOT NULL,
  resource_id BIGINT NOT NULL,
  CONSTRAINT pk_room_resources PRIMARY KEY (room_id, resource_id),
  CONSTRAINT fk_room_resource_room FOREIGN KEY (room_id) REFERENCES rooms(id) ON DELETE CASCADE,
  CONSTRAINT fk_room_resource_resource FOREIGN KEY (resource_id) REFERENCES resources(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE operating_hours (
  id BIGINT NOT NULL AUTO_INCREMENT,
  room_id BIGINT NOT NULL,
  day_of_week VARCHAR(12) NOT NULL,
  opens_at TIME NOT NULL,
  closes_at TIME NOT NULL,
  CONSTRAINT pk_operating_hours PRIMARY KEY (id),
  CONSTRAINT fk_operating_room FOREIGN KEY (room_id) REFERENCES rooms(id) ON DELETE CASCADE,
  CONSTRAINT uk_room_weekday UNIQUE (room_id, day_of_week),
  CONSTRAINT ck_operating_interval CHECK (opens_at < closes_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE maintenance_blocks (
  id BIGINT NOT NULL AUTO_INCREMENT,
  room_id BIGINT NOT NULL,
  starts_at DATETIME(6) NOT NULL,
  ends_at DATETIME(6) NOT NULL,
  reason VARCHAR(300) NOT NULL,
  CONSTRAINT pk_maintenance PRIMARY KEY (id),
  CONSTRAINT fk_maintenance_room FOREIGN KEY (room_id) REFERENCES rooms(id) ON DELETE CASCADE,
  CONSTRAINT ck_maintenance_interval CHECK (starts_at < ends_at),
  INDEX idx_maintenance_room_period (room_id, starts_at, ends_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE reservations (
  id BIGINT NOT NULL AUTO_INCREMENT,
  room_id BIGINT NOT NULL,
  requester_id BIGINT NOT NULL,
  starts_at DATETIME(6) NOT NULL,
  ends_at DATETIME(6) NOT NULL,
  purpose VARCHAR(300) NOT NULL,
  status VARCHAR(20) NOT NULL,
  created_at DATETIME(6) NOT NULL,
  updated_at DATETIME(6) NOT NULL,
  version BIGINT NOT NULL DEFAULT 0,
  CONSTRAINT pk_reservations PRIMARY KEY (id),
  CONSTRAINT fk_reservation_room FOREIGN KEY (room_id) REFERENCES rooms(id),
  CONSTRAINT fk_reservation_requester FOREIGN KEY (requester_id) REFERENCES users(id),
  CONSTRAINT ck_reservation_interval CHECK (starts_at < ends_at),
  CONSTRAINT ck_reservation_status CHECK (status IN ('PENDING','APPROVED','REJECTED','CANCELLED')),
  INDEX idx_reservation_room_period (room_id, starts_at, ends_at, status),
  INDEX idx_reservation_requester_status (requester_id, status, starts_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE reservation_events (
  id BIGINT NOT NULL AUTO_INCREMENT,
  reservation_id BIGINT NOT NULL,
  actor_id BIGINT NOT NULL,
  action VARCHAR(20) NOT NULL,
  reason VARCHAR(500),
  created_at DATETIME(6) NOT NULL,
  CONSTRAINT pk_reservation_events PRIMARY KEY (id),
  CONSTRAINT fk_event_reservation FOREIGN KEY (reservation_id) REFERENCES reservations(id) ON DELETE CASCADE,
  CONSTRAINT fk_event_actor FOREIGN KEY (actor_id) REFERENCES users(id),
  CONSTRAINT ck_event_action CHECK (action IN ('REQUESTED','APPROVED','REJECTED','CANCELLED')),
  INDEX idx_event_reservation_created (reservation_id, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

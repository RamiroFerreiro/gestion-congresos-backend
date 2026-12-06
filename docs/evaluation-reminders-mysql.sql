-- Aplicar una sola vez sobre una base que todavía no tenga estos objetos.
ALTER TABLE congresses ADD COLUMN evaluation_reminder_revision BIGINT NOT NULL DEFAULT 0;
CREATE TABLE evaluation_reminder_schedules (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  congress_id BIGINT NOT NULL,
  schedule_revision BIGINT NOT NULL,
  planned_date DATETIME(6) NOT NULL,
  superseded BIT NOT NULL,
  CONSTRAINT uk_reminder_schedule UNIQUE (congress_id, schedule_revision)
) ENGINE=InnoDB;
CREATE TABLE evaluation_reminder_recipients (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  congress_id BIGINT NOT NULL,
  schedule_revision BIGINT NOT NULL,
  user_id BIGINT NOT NULL,
  planned_date DATETIME(6) NOT NULL,
  sent BIT NOT NULL,
  attempts INT NOT NULL,
  next_attempt DATETIME(6),
  last_error VARCHAR(1000),
  email VARCHAR(255),
  CONSTRAINT uk_reminder_recipient UNIQUE (congress_id, schedule_revision, user_id)
) ENGINE=InnoDB;

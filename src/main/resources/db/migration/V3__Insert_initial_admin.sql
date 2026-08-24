-- BCrypt hash only. The plain password is deliberately not stored in the project.
INSERT INTO users (login, password_hash, role)
VALUES ('Admin', '$2b$12$Zum0r0G5qhIMi.XvcHSfH.qIbx54oSP.45Gg3gbDJkgXOUTGhKGNW', 'ADMIN');

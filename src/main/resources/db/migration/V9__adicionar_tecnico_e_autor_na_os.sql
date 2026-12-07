ALTER TABLE ordens_servico
    ADD COLUMN tecnico_id BIGINT REFERENCES usuarios(id);

CREATE INDEX idx_os_tecnico_id ON ordens_servico(tecnico_id);

ALTER TABLE os_historico_status
    ADD COLUMN usuario_id BIGINT REFERENCES usuarios (id);
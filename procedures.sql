-- =====================================================================
-- Stored Procedure: Outbox Event Polling & State Transition Audit
-- =====================================================================

CREATE OR REPLACE PROCEDURE sp_poll_pending_outbox_events(
    p_batch_size INT,
    INOUT p_processed_count INT
)
LANGUAGE plpgsql
AS $$
DECLARE
    r_msg RECORD;
BEGIN
    p_processed_count := 0;

    -- Seleção e bloqueio de lote pendente para evitar concorrência entre workers (SKIP LOCKED)
    FOR r_msg IN 
        SELECT message_id, aggregate_type, event_type, payload
        FROM outbox_messages
        WHERE status = 'PENDING'
        ORDER BY created_at ASC
        LIMIT p_batch_size
        FOR UPDATE SKIP LOCKED
    LOOP
        -- Simulação de publicação para o message broker (Kafka/RabbitMQ)
        -- Atualização do status para PROCESSED
        UPDATE outbox_messages
        SET status = 'PROCESSED'
        WHERE message_id = r_msg.message_id;

        p_processed_count := p_processed_count + 1;
    END LOOP;

    COMMIT;
END;
$$;

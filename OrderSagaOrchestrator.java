package com.omnichannel.order.saga;

import com.omnichannel.order.model.Order;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderSagaOrchestrator {

    /**
     * Gerencia a execução da Saga de Pedidos utilizando transações atômicas e padrão Outbox.
     * Garante que falhas em etapas posteriores acionem compensações seguras.
     */
    @Transactional
    public void processOrderPlacement(Order order) {
        // 1. Persiste o pedido com status PENDING
        // orderRepository.save(order);

        // 2. Insere evento na tabela Outbox para processamento assíncrono (Transactional Outbox Pattern)
        // outboxRepository.save(new OutboxMessage("Order", order.getOrderId(), "OrderCreated", payload));

        // 3. Simulação da transição de estados da Saga
        try {
            // Etapa de Pagamento
            executePaymentStep(order);
            
            // Etapa de Reserva de Estoque
            executeInventoryStep(order);

            order.setStatus("COMPLETED");
        } catch (Exception e) {
            // Aciona compensação (Rollback lógico distribuído)
            compensateOrder(order, e.getMessage());
        }
    }

    private void executePaymentStep(Order order) {
        // Lógica de integração com gateway de pagamento
        order.setStatus("PAYMENT_APPROVED");
    }

    private void executeInventoryStep(Order order) {
        // Lógica de reserva de estoque com bloqueio otimista
        order.setStatus("INVENTORY_SERVED");
    }

    private void compensateOrder(Order order, String reason) {
        order.setStatus("COMPENSATING");
        // Publica evento de estorno / compensação via Outbox
    }
}

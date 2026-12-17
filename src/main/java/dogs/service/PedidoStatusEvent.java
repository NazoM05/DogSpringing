package dogs.service;

import dogs.model.StatusPedido;

/** Aviso interno: o pedido entrou nesta etapa (criado, pago, enviado, entregue ou cancelado). */
public record PedidoStatusEvent(Long pedidoId, StatusPedido status) {
}

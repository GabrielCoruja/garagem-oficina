package com.gabriel.workshop.controller.dto;

import com.gabriel.workshop.security.Role;

/**
 * Crachá entregue na entrada.
 *
 * @param token    token que acompanha os próximos pedidos
 * @param username dono do crachá
 * @param role     o que ele libera
 */
public record TokenDto(String token, String username, Role role) {

}

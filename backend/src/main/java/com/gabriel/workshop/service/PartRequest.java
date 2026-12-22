package com.gabriel.workshop.service;

/**
 * Peça pedida e a quantidade.
 *
 * @param sku      código
 * @param quantity quantidade
 */
public record PartRequest(String sku, int quantity) {

}

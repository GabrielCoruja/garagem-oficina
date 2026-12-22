package com.gabriel.workshop.service;

/**
 * Peça que não deu para separar.
 *
 * @param sku       código
 * @param requested quantas foram pedidas
 * @param available quantas existem
 */
public record MissingPart(String sku, int requested, int available) {

}

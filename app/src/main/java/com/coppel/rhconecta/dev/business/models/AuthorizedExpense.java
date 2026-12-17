package com.coppel.rhconecta.dev.business.models;

/**
 * Authorized expense model.
 * Extends {@link Acomodation} to reuse the shared accommodation-type fields
 * ({@code idu_tipoHospedaje} / {@code des_tipoHospedaje}) and adds the
 * expenses-travel base-response fields via the parent hierarchy.
 */
public class AuthorizedExpense extends Acomodation {
    // All fields (idu_tipoHospedaje, des_tipoHospedaje) are inherited from Acomodation.
    // Add any AuthorizedExpense-specific fields here if needed in the future.
}

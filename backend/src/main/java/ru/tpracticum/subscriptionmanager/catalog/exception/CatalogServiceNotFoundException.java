package ru.tpracticum.subscriptionmanager.catalog.exception;

public class CatalogServiceNotFoundException extends RuntimeException {

    public CatalogServiceNotFoundException(long id) {
        super("Catalog service with id " + id + " not found");
    }
}

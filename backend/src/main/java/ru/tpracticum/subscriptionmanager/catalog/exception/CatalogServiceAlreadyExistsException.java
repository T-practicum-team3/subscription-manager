package ru.tpracticum.subscriptionmanager.catalog.exception;

public class CatalogServiceAlreadyExistsException extends RuntimeException {

    public CatalogServiceAlreadyExistsException(String name) {
        super("Catalog service with name " + name + " already exists");
    }
}

package ru.tpracticum.subscriptionmanager.subscription.exception;

public class SubscriptionNotFoundException extends RuntimeException {

    public SubscriptionNotFoundException(long id) {
        super("Subscription with id " + id + " not found");
    }
}

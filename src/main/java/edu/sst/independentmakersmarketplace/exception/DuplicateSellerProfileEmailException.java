package edu.sst.independentmakersmarketplace.exception;

public class DuplicateSellerProfileEmailException extends RuntimeException {

    public DuplicateSellerProfileEmailException(String email) {
        super("A seller profile with email '" + email + "' already exists");
    }
}
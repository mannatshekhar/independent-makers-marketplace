package edu.sst.independentmakersmarketplace.exception;

public class DuplicateEmailException extends RuntimeException {

    public DuplicateEmailException(String email) {
        super("A seller profile with email '" + email + "' already exists");
    }
}
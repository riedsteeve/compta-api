package org.sebsy.compta.service;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/** Something the client named does not exist. Translated to 404 by the web layer. */
@ResponseStatus(HttpStatus.NOT_FOUND) // Provisoire : remplacé à la séance 3.
public class Introuvable extends RuntimeException {

    public Introuvable(String message) {
        super(message);
    }
}

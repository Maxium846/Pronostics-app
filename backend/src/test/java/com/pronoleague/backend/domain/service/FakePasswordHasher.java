package com.pronoleague.backend.domain.service;

import com.pronoleague.backend.domain.port.out.PasswordHasher;

/** Faux hacheur pour les tests du domaine : reconnaissable, prévisible, et il compte ses appels. */
class FakePasswordHasher implements PasswordHasher {

    int nombreDeHachages = 0;

    @Override
    public String hash(String motDePasseEnClair) {
        nombreDeHachages++;
        return "hash:" + motDePasseEnClair;
    }

    @Override
    public boolean matches(String motDePasseEnClair, String empreinte) {
        return ("hash:" + motDePasseEnClair).equals(empreinte);
    }
}

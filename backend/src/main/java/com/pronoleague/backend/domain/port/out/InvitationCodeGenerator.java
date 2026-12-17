package com.pronoleague.backend.domain.port.out;

import com.pronoleague.backend.domain.model.InvitationCode;

/** Port de sortie : tirer un code d'invitation au hasard (aléatoire cryptographique en production). */
public interface InvitationCodeGenerator {

    InvitationCode generate();
}

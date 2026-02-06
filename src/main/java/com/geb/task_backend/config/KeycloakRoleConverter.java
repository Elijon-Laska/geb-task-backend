package com.geb.task_backend.config;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * CONVERTITORE JWT -> SPRING AUTHORITY
 *
 * Spring Security è "ottuso": si aspetta di trovare i permessi in un campo standard ("scope" o "scp").
 * Keycloak, invece, mette i ruoli in un campo proprietario annidato:
 *
 * JSON Token:
 * {
 * ...
 * "realm_access": {
 * "roles": ["role_user", "role_admin"]
 * }
 * ...
 * }
 *
 * Questa classe serve a "spiegare" a Spring come scendere dentro quel JSON,
 * prendere i ruoli e trasformarli in oggetti che @PreAuthorize può capire.
 */
public class KeycloakRoleConverter implements Converter<Jwt, Collection<GrantedAuthority>> {

    @Override
    @SuppressWarnings("unchecked") // Sopprime i warning sui cast da Object a Map/List (sappiamo che il JSON è fatto così)
    public Collection<GrantedAuthority> convert(Jwt jwt) {

        // 1. Estrazione della mappa "realm_access"
        // jwt.getClaims() restituisce tutto il payload del token come Mappa.
        Map<String, Object> realmAccess = (Map<String, Object>) jwt.getClaims().get("realm_access");

        // SAFETY CHECK 1: Se il token non ha realm_access (es. token malformato o di un altro provider), usciamo subito.
        if (realmAccess == null || realmAccess.isEmpty()) {
            return Collections.emptyList(); // Nessun permesso
        }

        // 2. Estrazione della lista "roles"
        Collection<String> roles = (Collection<String>) realmAccess.get("roles");

        // SAFETY CHECK 2: Se realm_access esiste ma è vuoto (niente ruoli), evitiamo NullPointerException.
        if (roles == null || roles.isEmpty()) {
            return Collections.emptyList();
        }

        // 3. Conversione String -> GrantedAuthority
        // Spring vuole oggetti di tipo 'SimpleGrantedAuthority'.
        // Mappiamo 1:1, mantenendo il nome esatto (es. "role_admin").
        return roles.stream()
                .map(roleName -> new SimpleGrantedAuthority(roleName))
                .collect(Collectors.toList());
    }
}
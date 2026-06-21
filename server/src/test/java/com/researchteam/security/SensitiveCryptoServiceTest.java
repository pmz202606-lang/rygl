package com.researchteam.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SensitiveCryptoServiceTest {
    private final SensitiveCryptoService crypto = new SensitiveCryptoService("AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=");

    @Test void encryptsWithRandomNonceAndDecrypts() {
        String first = crypto.encrypt("110101199001011234");
        String second = crypto.encrypt("110101199001011234");
        assertNotEquals(first, second);
        assertEquals("110101199001011234", crypto.decrypt(first));
        assertFalse(first.contains("110101199001011234"));
    }

    @Test void masksAndHandlesNull() {
        assertEquals("****1234", crypto.mask("110101199001011234", 4));
        assertNull(crypto.decrypt(null));
    }
}

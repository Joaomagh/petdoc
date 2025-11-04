package com.petdoc;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import; // <-- ADICIONE ESTE IMPORT

@Import(TestMailConfig.class)

class PetdocAppApplicationTests {

    @Test
    void contextLoads() {
    }
}
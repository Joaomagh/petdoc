package com.petdoc;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class PetdocAppApplication {

    public static void main(String[] args) {
        SpringApplication.run(PetdocAppApplication.class, args);
    }

}

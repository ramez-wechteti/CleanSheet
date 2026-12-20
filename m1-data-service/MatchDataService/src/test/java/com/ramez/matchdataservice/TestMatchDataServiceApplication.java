package com.ramez.matchdataservice;

import org.springframework.boot.SpringApplication;

public class TestMatchDataServiceApplication {

    public static void main(String[] args) {
        SpringApplication.from(MatchDataServiceApplication::main).with(TestcontainersConfiguration.class).run(args);
    }

}

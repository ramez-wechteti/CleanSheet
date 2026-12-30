package com.ramez.matchdataservice.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;

public record ErrorDto(@JsonProperty("error") String message) implements Serializable {
}

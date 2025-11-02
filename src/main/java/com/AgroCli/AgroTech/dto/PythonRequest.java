package com.AgroCli.AgroTech.dto;

import java.util.List;

public record PythonRequest(List<String> locations, 
    List<String> crops) {}

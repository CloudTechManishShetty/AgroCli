package com.AgroCli.AgroTech.dto;

import java.util.List;

public record CropData(String name, 
    List<Integer> suitability, 
    String color) {} 

package com.AgroCli.AgroTech.dto;

import java.util.List;

public record ChartDataResponse(List<String> locations, 
    List<CropData> crops) {}

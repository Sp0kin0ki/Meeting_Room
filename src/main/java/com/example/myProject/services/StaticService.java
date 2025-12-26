package com.example.myProject.services;

import com.example.myProject.dto.DescriptionWorkDTO;
import com.example.myProject.dto.SloganDTO;

public interface StaticService {
    SloganDTO getSlogan();

    DescriptionWorkDTO getDescription();

}

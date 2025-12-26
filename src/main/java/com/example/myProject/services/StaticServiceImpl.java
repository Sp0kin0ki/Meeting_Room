package com.example.myProject.services;

import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.myProject.dto.DescriptionWorkDTO;
import com.example.myProject.dto.SloganDTO;
import com.example.myProject.entity.StaticValues;
import com.example.myProject.repositories.StaticRepository;
import org.modelmapper.ModelMapper;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@Transactional(readOnly = true)
public class StaticServiceImpl implements StaticService{
    private final StaticRepository staticRepository;
    private final ModelMapper mapper;
    public StaticServiceImpl(StaticRepository staticRepository, ModelMapper mapper) {
        this.staticRepository = staticRepository;
        this.mapper = mapper;
    }

    @Override
    public SloganDTO getSlogan() {
        log.info("Получение слогана");
        Optional<StaticValues> value = staticRepository.findByKey("slogan");
        return mapper.map(value, SloganDTO.class);
    }

    @Override
    public DescriptionWorkDTO getDescription() {
        log.info("Получение описания");
        Optional<StaticValues> value = staticRepository.findByKey("description");
        
        if (value.isPresent()) {
            return mapper.map(value.get(), DescriptionWorkDTO.class);
        } else {
            return new DescriptionWorkDTO("описание не найдено в базе");
        }
    }

}
package com.vietseeds.badminton.service;

import com.vietseeds.badminton.dto.response.CourtDto;
import com.vietseeds.badminton.entity.Court;
import com.vietseeds.badminton.exception.AppException;
import com.vietseeds.badminton.repository.CourtRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CourtService {

    private final CourtRepository courtRepository;

    public List<CourtDto> listAll() {
        return courtRepository.findAll().stream().map(CourtDto::from).toList();
    }

    public CourtDto getById(String id) {
        return CourtDto.from(findOrThrow(id));
    }

    @Transactional
    public CourtDto create(Court court) {
        return CourtDto.from(courtRepository.save(court));
    }

    @Transactional
    public CourtDto update(String id, String name, String shortName, String area, Integer price) {
        Court court = findOrThrow(id);
        if (name != null) court.setName(name);
        if (shortName != null) court.setShortName(shortName);
        if (area != null) court.setArea(area);
        if (price != null) court.setPrice(price);
        return CourtDto.from(courtRepository.save(court));
    }

    @Transactional
    public void delete(String id) {
        findOrThrow(id);
        courtRepository.deleteById(id);
    }

    public Court findOrThrow(String id) {
        return courtRepository.findById(id)
                .orElseThrow(() -> AppException.notFound("Court not found: " + id));
    }
}

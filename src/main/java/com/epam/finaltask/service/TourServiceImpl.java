package com.epam.finaltask.service;

import com.epam.finaltask.dto.TourFilterDto;
import com.epam.finaltask.dto.TourResponseDto;
import com.epam.finaltask.mapper.TourMapper;
import com.epam.finaltask.model.Tour;
import com.epam.finaltask.repository.TourRepository;
import com.epam.finaltask.repository.specification.TourSpecification;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
public class TourServiceImpl implements TourService{

    private final TourRepository tourRepository;
    private final TourMapper tourMapper;

    @Transactional
    public Page<TourResponseDto> getToursCatalog(TourFilterDto tourFilterDto, int page, int size, String sortParam) {
        String[] sortParts = sortParam.split(",");
        String sortProperty = sortParts[0];
        Sort.Direction direction = sortParts.length > 1 && "desc".equalsIgnoreCase(sortParts[1])
                ? Sort.Direction.DESC : Sort.Direction.ASC;

        Sort compoundSort = Sort.by(Sort.Direction.DESC, "isHot")
                .and(Sort.by(direction, sortProperty));

        Pageable pageable = PageRequest.of(page, size, compoundSort);

        Page<Tour> toursPage = tourRepository.findAll(TourSpecification.build(tourFilterDto), pageable);
        return toursPage.map(tourMapper::toDto);
    }
}

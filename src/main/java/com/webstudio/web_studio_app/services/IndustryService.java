package com.webstudio.web_studio_app.services;

import com.webstudio.web_studio_app.dtos.IndustryDTO;
import com.webstudio.web_studio_app.entities.Industry;
import com.webstudio.web_studio_app.repositories.IndustryRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class IndustryService {

    private final IndustryRepository industryRepository;

    public List<IndustryDTO> getAllIndustriesForAdmin() {
        return industryRepository.findAllOrderByName().stream()
                .map(this::mapToIndustryDTO)
                .collect(Collectors.toList());
    }

    public List<Industry> getAllRawIndustries() {
        return industryRepository.findAllOrderByName();
    }

    public IndustryDTO getIndustryByIdForAdmin(Long id) {
        Industry industry = industryRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Industry not found with id: " + id));
        return mapToIndustryDTO(industry);
    }

    public IndustryDTO saveIndustry(IndustryDTO industryDTO) {
        Industry industry = Industry.builder()
                .name(industryDTO.getName())
                .build();
        Industry savedIndustry = industryRepository.save(industry);
        return mapToIndustryDTO(savedIndustry);
    }

    public IndustryDTO updateIndustry(IndustryDTO industryDTO) {
        Industry industry = industryRepository.findById(industryDTO.getId())
                .orElseThrow(() -> new EntityNotFoundException("Industry not found with id: " + industryDTO.getId()));
        industry.setName(industryDTO.getName());
        Industry updatedIndustry = industryRepository.save(industry);
        return mapToIndustryDTO(updatedIndustry);
    }

    public void deleteIndustry(Long id) {
        Industry industry = industryRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Industry not found with id: " + id));
        industryRepository.delete(industry);
    }

    private IndustryDTO mapToIndustryDTO(Industry industry) {
        return IndustryDTO.builder()
                .id(industry.getId())
                .name(industry.getName())
                .build();
    }
}

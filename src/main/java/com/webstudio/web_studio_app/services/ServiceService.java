package com.webstudio.web_studio_app.services;

import com.webstudio.web_studio_app.dtos.ServiceDTO;
import com.webstudio.web_studio_app.dtos.ServiceFullDTO;
import com.webstudio.web_studio_app.dtos.ServiceShortDTO;
import com.webstudio.web_studio_app.entities.Service;
import com.webstudio.web_studio_app.repositories.ServiceRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@org.springframework.stereotype.Service
@RequiredArgsConstructor
public class ServiceService {

    private final ServiceRepository serviceRepository;
    private final FileStorageService fileStorageService;

    public List<ServiceShortDTO> getAllServicesShort() {
        return serviceRepository.findAllOrderByName().stream()
                .map(this::mapToServiceShortDTO)
                .collect(Collectors.toList());
    }

    public ServiceDTO getServiceById(Long id) {
        Service service = serviceRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Service not found with id: " + id));

        return mapToServiceDTO(service);
    }

    public ServiceFullDTO getServiceFullById(Long id) {
        Service service = serviceRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Service not found with id: " + id));

        return mapToServiceFullDTO(service);
    }

    public List<ServiceDTO> getAllServices() {
        return serviceRepository.findAllOrderByName().stream()
                .map(this::mapToServiceDTO)
                .collect(Collectors.toList());
    }

    public List<Service> getAllRawServices() {
        return serviceRepository.findAllOrderByName();
    }

    public ServiceFullDTO saveService(ServiceFullDTO serviceFullDTO) {
        Service service = Service.builder()
                .name(serviceFullDTO.getName())
                .content(serviceFullDTO.getContent())
                .shortDescription(serviceFullDTO.getShortDescription())
                .build();

        Service savedService = serviceRepository.save(service);
        return mapToServiceFullDTO(savedService);
    }

    public ServiceFullDTO updateService(ServiceFullDTO serviceFullDTO) {
        Service service = serviceRepository.findById(serviceFullDTO.getId())
                .orElseThrow(() -> new EntityNotFoundException("Service not found with id: " + serviceFullDTO.getId()));

        service.setName(serviceFullDTO.getName());
        service.setContent(serviceFullDTO.getContent());
        service.setShortDescription(serviceFullDTO.getShortDescription());

        Service updatedService = serviceRepository.save(service);
        return mapToServiceFullDTO(updatedService);
    }

    public void deleteService(Long id) {
        Service service = serviceRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Service not found with id: " + id));


        Set<String> imageUrls = fileStorageService.extractImageUrlsFromHtml(service.getContent());

        fileStorageService.deleteFilesByUrls(imageUrls);

        serviceRepository.delete(service);
    }

    private ServiceShortDTO mapToServiceShortDTO(Service service) {
        return ServiceShortDTO.builder()
                .id(service.getId())
                .name(service.getName())
                .shortDescription(service.getShortDescription())
                .build();
    }

    private ServiceDTO mapToServiceDTO(Service service) {
        return ServiceDTO.builder()
                .id(service.getId())
                .name(service.getName())
                .content(service.getContent())
                .build();
    }

    private ServiceFullDTO mapToServiceFullDTO(Service service) {
        return ServiceFullDTO.builder()
                .id(service.getId())
                .name(service.getName())
                .content(service.getContent())
                .shortDescription(service.getShortDescription())
                .build();
    }
}
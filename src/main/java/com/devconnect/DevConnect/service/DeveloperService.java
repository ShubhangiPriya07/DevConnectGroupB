package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;

import java.util.List;

public interface DeveloperService {

    /*
    Returns all the developers present in the Developer Store
     */
    public List<DeveloperResponseDTO> getAllDevelopers();

    public DeveloperResponseDTO getDeveloperByID(Long developerId);

    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill);

    public DeveloperResponseDTO addDeveloper(CreateDeveloperRequestDTO requestDTO);

    public DeveloperResponseDTO replaceDeveloper(Long developerId, CreateDeveloperRequestDTO requestDTO);

    public DeveloperResponseDTO updateDeveloper(Long developerId, PatchDeveloperRequestDTO requestDTO);

}

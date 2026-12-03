package com.gamehub.service.jpa;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gamehub.dto.CoachRequest;
import com.gamehub.dto.CoachResponse;
import com.gamehub.entity.jpa.Coach;
import com.gamehub.exception.ResourceConflictException;
import com.gamehub.exception.ResourceNotFoundException;
import com.gamehub.mapper.CoachMapper;
import com.gamehub.repository.jpa.CoachRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CoachService {

    private final CoachRepository coachRepository;
    private final CoachMapper coachMapper;

    @Transactional
    public CoachResponse createCoach(CoachRequest request) {
        Coach coach = coachMapper.toEntity(request);

        return coachMapper.toResponse(coachRepository.save(coach));
    }

    public CoachResponse getCoachById(Long id) {
        return coachMapper.toResponse(getCoachOrThrow(id));
    }

    public Page<CoachResponse> getAllCoaches(Pageable pageable) {
        return coachRepository.findAll(pageable)
                .map(coachMapper::toResponse);
    }

    @Transactional
    public CoachResponse updateCoach(Long id, CoachRequest request) {
        Coach coach = getCoachOrThrow(id);

        coach.setName(request.name());
        coach.setNickname(request.nickname());
        coach.setNationality(request.nationality());

        return coachMapper.toResponse(coachRepository.save(coach));
    }

    @Transactional
    public void deleteCoach(Long id) {
        Coach coach = getCoachOrThrow(id);
        try {
            coachRepository.delete(coach);
            // Force the DELETE now so a foreign-key violation is caught here.
            coachRepository.flush();
        } catch (DataIntegrityViolationException exception) {
            throw new ResourceConflictException(
                    "The coach cannot be deleted because they have team history.");
        }
    }

    private Coach getCoachOrThrow(Long id) {
        return coachRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Coach with id " + id + " not found."));
    }
}

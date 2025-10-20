package com.hcmut.bkjob.service.impl;

import com.hcmut.bkjob.dto.PageResponse;
import com.hcmut.bkjob.dto.response.JobResponse;
import com.hcmut.bkjob.entity.*;
import com.hcmut.bkjob.enums.Experience;
import com.hcmut.bkjob.enums.JobStatus;
import com.hcmut.bkjob.exception.AppException;
import com.hcmut.bkjob.exception.ErrorCode;
import com.hcmut.bkjob.mapper.JobMapper;
import com.hcmut.bkjob.mapper.PageMapper;
import com.hcmut.bkjob.repository.*;
import com.hcmut.bkjob.service.JobRecommendationStrategy;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class BaseJobRecommendationStrategy implements JobRecommendationStrategy {

    UserRepository userRepository;
    JobRepository jobRepository;
    ApplicationRepository applicationRepository;
    SavedJobRepository savedJobRepository;
    JobMapper jobMapper;
    PageMapper pageMapper;

    @Override
    public PageResponse<JobResponse> recommend(int page, int size) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email).orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        JobSeeker jobSeeker = user.getJobSeeker();
        if(jobSeeker == null )
            throw new AppException(ErrorCode.JOB_SEEKER_NOT_FOUND);
        List<Job> availableJobs = jobRepository.findByStatusAndApplicationDeadlineAfter(JobStatus.ACTIVE, LocalDate.now());

        List<JobResponse> a = availableJobs.stream()
                .filter(job -> hasAppliedOrSaved(jobSeeker, job))
                .sorted((j1, j2) -> Double.compare(calculateScore(jobSeeker, j2), calculateScore(jobSeeker, j1)))
                .map(jobMapper::toResponse)
                .toList();
        int fromIndex = page * size;
        int toIndex = Math.min(fromIndex + size, a.size());
        if (fromIndex > toIndex) {
            return pageMapper.toPageResponse(List.of(), page, size, a.size());
        }
        return pageMapper.toPageResponse(a.subList(fromIndex, toIndex), page, size, a.size());
    }

    private boolean hasAppliedOrSaved(JobSeeker jobSeeker, Job job){
        List<Application> applications = job.getApplications();
        return applications == null || applications.isEmpty() || applications.stream()
                .noneMatch(app -> app.getJobSeeker().getUserId().equals(jobSeeker.getUserId()));
    }

    @Override
    public double calculateScore(JobSeeker jobSeeker, Job job) {
        double score = 0.0;
        score += calculateSkillMatch(jobSeeker.getSkill(), job.getSkillRequired()) * 0.2;
        score += calculateExperienceMatch(jobSeeker.getExperience(), jobSeeker.getYearExperience(),
                job.getExperienceRequired(), job.getYearExperienceRequired()) * 0.2;
        Pageable pageable = PageRequest.of(0,3, Sort.by("createdAt").descending());

        Page<Application> applications = applicationRepository.findAllByJobSeeker_UserId(jobSeeker.getUserId(), pageable);
        score += calculateBy3Last(applications, job, Application::getJob) * 0.3;

        Page<SavedJob> savedJobs = savedJobRepository.findByJobSeeker_User_Id(jobSeeker.getUserId(), pageable);
        score += calculateBy3Last(savedJobs, job, SavedJob::getJob) * 0.3;

        log.info(job.getIndustry().getName() + "{}", score);
        return score;
    }

    private <T> double calculateBy3Last(Page<T> page, Job job, Function<T, Job> jobExtractor) {
        if (page.isEmpty()) {
            return 0.5;
        }
        double score = page.stream()
                .mapToDouble(item -> calculateJobSimilarity(jobExtractor.apply(item), job))
                .sum();
        return score / page.getNumberOfElements();
    }


    private double calculateJobSimilarity(Job j1, Job j2){
        double score = 0;
        int criteria = 10;
        if(j1.getIndustry() != null && j2.getIndustry() != null
                && j1.getIndustry().getId().equals(j2.getIndustry().getId())
        )
            score+=5;
        if(j1.getJobType() != null && j2.getJobType() != null
                && j1.getJobType().equals(j2.getJobType())
        )
            score++;
        if(j1.getWorkLocation() != null && j2.getWorkLocation() != null
            && j1.getWorkLocation().equals(j2.getWorkLocation()
        ))
            score++;
        if(Math.abs(j1.getYearExperienceRequired() - j2.getYearExperienceRequired()) <= 2.0)
            score++;
        if(j1.getSkillRequired() != null && j2.getSkillRequired() != null){
            Set<String> j1Required = new HashSet<>(j1.getSkillRequired());
            Set<String> j2Required = new HashSet<>(j2.getSkillRequired());
            j1Required.retainAll(j2Required);
            if(!j1Required.isEmpty())
                score++;
        }

        if(j1.getSalaryMax() != null && j1.getSalaryMin() != null
                && j2.getSalaryMax() != null &&  j2.getSalaryMin() != null)
            if(j1.getSalaryMax() > j2.getSalaryMin() && j2.getSalaryMax() > j1.getSalaryMin())
                score++;


        return score / criteria;
    }

    private double calculateSkillMatch(String jobSeekerSkill, List<String> requireSkill){
        if(jobSeekerSkill == null || requireSkill == null) return 0;

        Set<String> seekerSkills = extractSkills(jobSeekerSkill);
        Set<String> requireSkills = new HashSet<>(requireSkill);

        if(requireSkills.isEmpty()) return 0.5;
        long matchCount = seekerSkills.stream().filter(requireSkills::contains).count();
        return (double) matchCount/requireSkills.size();
    }

    private Set<String> extractSkills(String skillString){
        return Arrays.stream(skillString.toLowerCase().split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toSet());
    }

    private double calculateExperienceMatch(Experience exp, int yearExp, Experience expRequire, int yearExpRequire){
        if(exp == null || expRequire == null) return 0.5;
        int expParse = parseExperience(exp);
        int expRequireParse = parseExperience(expRequire);
        if(expParse >= expRequireParse || yearExp >= yearExpRequire) return 1.0;
        if(expRequireParse - expParse == 1) return 0.7;
        if(expRequireParse - expParse == 2) return 0.4;
        return 0.0;
    }

    int parseExperience(Experience exp){
        return switch (exp){
            case ENTRY -> 1;
            case JUNIOR -> 2;
            case MID -> 3;
            case SENIOR -> 4;
            case LEAD -> 5;
        };
    }

}

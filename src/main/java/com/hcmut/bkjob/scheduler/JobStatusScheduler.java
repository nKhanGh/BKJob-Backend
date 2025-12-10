package com.hcmut.bkjob.scheduler;

import com.hcmut.bkjob.entity.Job;
import com.hcmut.bkjob.entity.JobDocument;
import com.hcmut.bkjob.enums.JobStatus;
import com.hcmut.bkjob.mapper.JobMapper;
import com.hcmut.bkjob.repository.JobDocumentRepository;
import com.hcmut.bkjob.repository.JobRepository;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class JobStatusScheduler {
    JobRepository jobRepository;
    JobDocumentRepository jobDocumentRepository;
    JobMapper jobMapper;

    @PostConstruct
    public void init() {
        run();
    }

    @Scheduled(cron = "0 0 0 * * *")
    public void run() {

        LocalDate today = LocalDate.now();

        List<Job> expiredJobs = jobRepository.findExpiredJobs(today);

        if (expiredJobs.isEmpty()) {
            return;
        }

        expiredJobs.forEach(job -> job.setStatus(JobStatus.INACTIVE));
        jobRepository.saveAll(expiredJobs);

        List<JobDocument> docs = expiredJobs.stream()
                .map(jobMapper::toDocument)
                .toList();
        jobDocumentRepository.saveAll(docs);
    }

}

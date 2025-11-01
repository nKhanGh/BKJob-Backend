package com.hcmut.bkjob.repository;

import com.hcmut.bkjob.entity.JobDocument;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

import java.util.UUID;

public interface JobDocumentRepository extends ElasticsearchRepository<JobDocument, String> {
}
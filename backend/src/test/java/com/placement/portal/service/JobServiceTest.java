package com.placement.portal.service;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.placement.portal.repository.JobRepository;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class JobServiceTest {
    @Mock private JobRepository jobRepository;
    @InjectMocks private JobService jobService;

    @Test
    void returnsEmptyListWhenNoJobsExist() {
        when(jobRepository.findAllByOrderByJobIdAsc()).thenReturn(List.of());
        assertTrue(jobService.getAllJobs().isEmpty());
        verify(jobRepository).findAllByOrderByJobIdAsc();
    }
}

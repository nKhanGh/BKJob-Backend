package com.hcmut.bkjob.scheduler;

import com.hcmut.bkjob.service.UserService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserPendingScheduler {
    UserService userService;

    @Scheduled(fixedRate = 12*3600*1000)
    public void runTask(){
        userService.deleteUserPendingScheduler();
    }
}

package com.hcmut.bkjob.controller;

import com.hcmut.bkjob.dto.ApiResponse;
import com.hcmut.bkjob.dto.request.InactivateRequest;
import com.hcmut.bkjob.dto.request.UserFilterRequest;
import com.hcmut.bkjob.dto.response.UserDashboardResponse;
import com.hcmut.bkjob.dto.response.UserResponse;
import com.hcmut.bkjob.service.UserService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserController {
    UserService userService;

    @GetMapping("/myInfo")
    ApiResponse<UserResponse> getMyInfo(){
        return ApiResponse.<UserResponse>builder()
                .result(userService.getMyInfo())
                .build();
    }

    @GetMapping("/{userId}")
    ApiResponse<UserResponse> getUserById(@PathVariable UUID userId) {
        return ApiResponse.<UserResponse>builder()
                .result(userService.getUserById(userId))
                .build();
    }

    @PostMapping("/inactive/{userId}")
    ApiResponse<Void> inactivateUser(@PathVariable("userId") UUID userId, @RequestBody InactivateRequest request){
        userService.inactiveUser(userId, request.getReason());
        return ApiResponse.<Void>builder()
                .message("Inactivate user successfully")
                .build();
    }

    @GetMapping("/filter")
    ApiResponse<UserDashboardResponse> getFilter(
            UserFilterRequest request,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ){
        return ApiResponse.<UserDashboardResponse>builder()
                .result(userService.getFilterUser(request, page, size))
                .build();
    }
}

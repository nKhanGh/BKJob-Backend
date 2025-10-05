package com.hcmut.bkjob.security.oauth2;

import com.hcmut.bkjob.dto.request.RegisterRequest;
import com.hcmut.bkjob.dto.response.UserResponse;
import com.hcmut.bkjob.enums.UserStatus;
import com.hcmut.bkjob.exception.AppException;
import com.hcmut.bkjob.exception.ErrorCode;
import com.hcmut.bkjob.repository.UserRepository;
import com.hcmut.bkjob.service.UserService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CustomOauth2UserService extends DefaultOAuth2UserService {
    UserService userService;
    UserRepository userRepository;
    @Override
    public OAuth2User loadUser(OAuth2UserRequest request){
        try{
            OAuth2User oauth2User = super.loadUser(request);
            String email = oauth2User.getAttribute("email");
            if(email == null)
                throw new AppException(ErrorCode.EMAIL_INVALID);
            var user = userService.findByEmail(email);
            if(user.isEmpty()){
                userService.createUser(
                        RegisterRequest.builder()
                                .email(email)
                                .build()
                , UserStatus.VERIFIED);
            } else if (user.get().getStatus() == UserStatus.PENDING){
                user.get().setStatus(UserStatus.VERIFIED);;
                userRepository.save(user.get());
            }
            return new CustomOauth2User(oauth2User, email);
        } catch (Exception e) {
            throw new RuntimeException("Failed to load OAuth2 user", e);
        }
    }

}

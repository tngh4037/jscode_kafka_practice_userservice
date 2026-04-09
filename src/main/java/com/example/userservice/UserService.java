package com.example.userservice;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;

    public UserService(UserRepository userRepository, KafkaTemplate<String, String> kafkaTemplate) {
        this.userRepository = userRepository;
        this.kafkaTemplate = kafkaTemplate;
    }

    public void signUp(SignUpRequestDto signUpRequestDto) {
        User user = new User(
                signUpRequestDto.getEmail(),
                signUpRequestDto.getName(),
                signUpRequestDto.getPassword());
        // 회원가입 정보 DB 저장
        User savedUser = userRepository.save(user);

        // kafka 에 회원가입 완료 메시지 전송
        UserSignedUpEvent userSignedUpEvent = new UserSignedUpEvent(
                savedUser.getId(), savedUser.getEmail(), savedUser.getName());

        // kafka 에 메시지 전달
        String message = objectToString(userSignedUpEvent);
        this.kafkaTemplate.send("user.signed-up", message);
    }

    private String objectToString(Object o) {
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            return objectMapper.writeValueAsString(o);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }
}

package com.vladko.closeclub;

import com.vladko.closeclub.entity.User;
import com.vladko.closeclub.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import java.util.Optional;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class CloseClubApplicationTests {

    private final UserRepository userRepository;

    @Autowired
    public CloseClubApplicationTests(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Test
    void testRepository() {
        Optional<User> optionalUser = userRepository.findById(6);
        optionalUser.ifPresent(System.out::println);
    }



}

package ru.ani.capy.socialservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.security.autoconfigure.UserDetailsServiceAutoConfiguration;
import org.springframework.context.annotation.Import;
import ru.ani.capy.security.JwtAutoConfiguration;

@SpringBootApplication(exclude = {UserDetailsServiceAutoConfiguration.class})
@Import(JwtAutoConfiguration.class)
public class SocialServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ru.ani.capy.socialservice.SocialServiceApplication.class, args);
    }

}

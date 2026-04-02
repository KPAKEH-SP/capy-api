package ru.ani.chatsservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.security.autoconfigure.UserDetailsServiceAutoConfiguration;
import org.springframework.context.annotation.Import;
import ru.ani.capy.security.JwtAutoConfiguration;

@SpringBootApplication(exclude = { UserDetailsServiceAutoConfiguration.class })
@Import(JwtAutoConfiguration.class)
public class ChatsServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(ChatsServiceApplication.class, args);
    }
}
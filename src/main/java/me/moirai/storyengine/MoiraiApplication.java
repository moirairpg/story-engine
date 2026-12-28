package me.moirai.storyengine;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

import es.thalesalv.commons.authorization.annotation.EnableAuthorization;

@EnableAsync
@EnableAuthorization
@SpringBootApplication
public class MoiraiApplication {

    public static void main(String[] args) {

        SpringApplication.run(MoiraiApplication.class, args);
    }
}

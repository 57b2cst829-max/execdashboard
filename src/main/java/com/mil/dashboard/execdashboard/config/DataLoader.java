package com.mil.dashboard.execdashboard.config;

import com.mil.dashboard.execdashboard.entity.Command;
import com.mil.dashboard.execdashboard.repository.CommandRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataLoader {

    @Bean
    CommandLineRunner loadCommands(CommandRepository commandRepository) {
        return args -> {

            if (commandRepository.count() == 0) {

                commandRepository.save(new Command("Air Arm"));
                commandRepository.save(new Command("Ground Forces"));
                commandRepository.save(new Command("Logistics"));
                commandRepository.save(new Command("Independent Units"));
                commandRepository.save(new Command("Joint Strategic Command (Global)"));
            } else if (commandRepository.count() == 4) {
                commandRepository.save(new Command("Joint Strategic Command (Global)"));
            }

        };
    }
}

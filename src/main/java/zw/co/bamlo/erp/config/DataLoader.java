package zw.co.bamlo.erp.config;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import zw.co.bamlo.erp.entities.User;
import zw.co.bamlo.erp.enums.Role;
import zw.co.bamlo.erp.repository.UserRepository;
import zw.co.bamlo.erp.service.impl.AuthenticationServiceImpl;

@Component
public class DataLoader implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthenticationServiceImpl authenticationServiceImpl;

    @Override
    public void run(String... args) throws Exception {
        // Create super admin user
        createSuperAdmin();

    }

    private void createSuperAdmin() {
        if (!userRepository.findByEmail("magodiedwin@gmail.com").isPresent()) {
            User superAdmin = new User();
            superAdmin.setFirstname("Edwin");
            superAdmin.setLastname("Magodi");
            superAdmin.setEmail("magodiedwin@gmail.com");
            superAdmin.setPassword(passwordEncoder.encode("Password@123"));
            superAdmin.setRole(Role.ADMIN);
            superAdmin.setTemporaryPassword(false);

            userRepository.save(superAdmin);
            System.out.println("Default ADMIN user created.");
        } else {
            System.out.println("ADMIN user already exists.");
        }
    }

}

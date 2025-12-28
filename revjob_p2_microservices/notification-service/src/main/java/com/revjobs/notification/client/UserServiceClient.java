package com.revjobs.notification.client;

import com.revjobs.common.dto.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.stereotype.Component;

@Component
public class UserServiceClient {
    
    public ApiResponse<User> getUserById(Long id) {
        // Fallback implementation
        User user = new User();
        user.setId(id);
        user.setEmail("user@example.com");
        user.setFirstName("User");
        user.setLastName("Name");
        return ApiResponse.success(user);
    }
    
    public static class User {
        private Long id;
        private String email;
        private String firstName;
        private String lastName;
        
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getFirstName() { return firstName; }
        public void setFirstName(String firstName) { this.firstName = firstName; }
        public String getLastName() { return lastName; }
        public void setLastName(String lastName) { this.lastName = lastName; }
    }
}
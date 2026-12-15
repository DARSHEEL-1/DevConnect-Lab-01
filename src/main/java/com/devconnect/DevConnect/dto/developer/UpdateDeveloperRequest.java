package com.devconnect.DevConnect.dto.developer;

import jakarta.validation.constraints.*;

import java.util.List;

public class UpdateDeveloperRequest {

    @NotBlank(message = "Name is required and must not be blank")
    @Size(min = 2, max = 100)
    private String name;

    @NotBlank(message = "Email is required and must not be blank")
    @Email
    @Size(max = 100)
    private String email;

    @NotBlank(message = "Phone Number is required and must not be blank")
    @Pattern(
            regexp = "^\\+[1-9]\\d{0,2}-\\d{5,16}$",
            message = "Phone number must follow +<Country Code>-<PhoneNumber> format (e.g., +91-9876543210)"
    )
    private String phoneNumber;

    @NotBlank(message = "Bio is required and must not be blank")
    @Size(max = 2000)
    private String bio;

    private String city;

    @NotNull(message = "Years of experience is required")
    @PositiveOrZero
    @Max(value = 60)
    private Double yearsOfExperience;

    @Size(max = 255)
    private String githubUrl;

    @Size(max = 255)
    private String linkedInUrl;

    private List<String> skills;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public Double getYearsOfExperience() { return yearsOfExperience; }
    public void setYearsOfExperience(Double yearsOfExperience) { this.yearsOfExperience = yearsOfExperience; }

    public String getGithubUrl() { return githubUrl; }
    public void setGithubUrl(String githubUrl) { this.githubUrl = githubUrl; }

    public String getLinkedInUrl() { return linkedInUrl; }
    public void setLinkedInUrl(String linkedInUrl) { this.linkedInUrl = linkedInUrl; }

    public List<String> getSkills() { return skills; }
    public void setSkills(List<String> skills) { this.skills = skills; }
}

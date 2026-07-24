package com.replan.web.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateProfileRequest {
    private String fullName;
    private String phone;
    private String branch;
    private String jobTitle;
    private String profilePhoto;
}

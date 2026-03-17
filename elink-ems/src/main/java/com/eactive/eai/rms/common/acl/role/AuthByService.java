package com.eactive.eai.rms.common.acl.role;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class AuthByService {

    private String serviceType;
    private String auth;

}

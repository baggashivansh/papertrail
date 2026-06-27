package com.papertrail.service;

import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class UserContext {

    public static final UUID DEMO_USER_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");

    public UUID requireUserId() {
        return DEMO_USER_ID;
    }
}

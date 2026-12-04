package com.eei6369lab.studentmanageement;

public record StudentRequest(
    String name,
    String email,
    String course
) {}

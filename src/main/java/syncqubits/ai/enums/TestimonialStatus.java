package syncqubits.ai.enums;

import lombok.Getter;

@Getter
public enum TestimonialStatus {
    PENDING("PENDING", "Awaiting approval"),
    APPROVED("APPROVED", "Approved by admin"),
    REJECTED("REJECTED", "Rejected by admin"),
    ARCHIVED("ARCHIVED", "Archived testimonial");

    private final String code;
    private final String description;

    TestimonialStatus(String code, String description) {
        this.code = code;
        this.description = description;
    }
}


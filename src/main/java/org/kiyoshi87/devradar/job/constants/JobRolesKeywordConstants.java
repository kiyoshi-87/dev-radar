package org.kiyoshi87.devradar.job.constants;

import lombok.experimental.UtilityClass;

import java.util.List;

@UtilityClass
public class JobRolesKeywordConstants {

    public static final String SDE_ROLE = "SDE";

    public static final String ENGINEER_ROLE = "engineer";
    public static final String DEVELOPER_ROLE = "developer";
    public static final String SOFTWARE_ROLE = "software";
    public static final String BACKEND_ROLE = "backend";
    public static final String FRONTEND_ROLE = "frontend";
    public static final String FULL_STACK_ROLE = "full stack";
    public static final String FULLSTACK_ROLE = "fullstack";
    public static final String PLATFORM_ROLE = "platform";
    public static final String DEVOPS_ROLE = "devops";
    public static final String JAVA_ROLE = "java";
    public static final String SPRING_ROLE = "spring";

    public static final List<String> ENGINEERING_KEYWORDS = List.of(
            ENGINEER_ROLE,
            DEVELOPER_ROLE,
            SOFTWARE_ROLE,
            BACKEND_ROLE,
            FRONTEND_ROLE,
            FULL_STACK_ROLE,
            FULLSTACK_ROLE,
            PLATFORM_ROLE,
            DEVOPS_ROLE,
            JAVA_ROLE,
            SPRING_ROLE,
            SDE_ROLE
    );
}

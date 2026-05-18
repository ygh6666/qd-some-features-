package com.yiyuankeyan.security;

import java.util.Set;

/**
 * Canonical role-to-permission mappings — single source of truth replacing
 * duplicated hardcoded sets in AuthServiceImpl and roleAccess.js.
 */
public final class RoleConstants {

    private RoleConstants() {}

    // Built-in role codes
    public static final String ADMIN = "admin";
    public static final String RESEARCH_MANAGER = "research_manager";
    public static final String DEPARTMENT_HEAD = "department_head";
    public static final String RESEARCHER = "researcher";
    public static final String ETHICS_COMMITTEE = "ethics_committee";
    public static final String FINANCE_STAFF = "finance_staff";

    // All non-admin roles
    public static final Set<String> ALL_AUTHENTICATED = Set.of(
            ADMIN, RESEARCH_MANAGER, DEPARTMENT_HEAD, RESEARCHER,
            ETHICS_COMMITTEE, FINANCE_STAFF);

    // ======================== Project ========================
    public static final Set<String> PROJECT_READ =
            Set.of(ADMIN, RESEARCH_MANAGER, DEPARTMENT_HEAD, RESEARCHER);
    public static final Set<String> PROJECT_CREATE =
            Set.of(DEPARTMENT_HEAD, RESEARCHER);
    public static final Set<String> PROJECT_UPDATE =
            Set.of(DEPARTMENT_HEAD, RESEARCHER);
    public static final Set<String> PROJECT_DELETE =
            Set.of(ADMIN, RESEARCH_MANAGER);
    public static final Set<String> PROJECT_SUBMIT =
            Set.of(DEPARTMENT_HEAD, RESEARCHER);
    public static final Set<String> PROJECT_REVIEW =
            Set.of(RESEARCH_MANAGER, DEPARTMENT_HEAD);
    public static final Set<String> PROJECT_ARCHIVE =
            Set.of(ADMIN, RESEARCH_MANAGER, DEPARTMENT_HEAD, RESEARCHER);
    public static final Set<String> PROJECT_TERMINATE =
            Set.of(ADMIN, RESEARCH_MANAGER);
    public static final Set<String> PROJECT_REPORT_SUBMIT =
            Set.of(RESEARCHER);
    public static final Set<String> PROJECT_REPORT_REVIEW =
            Set.of(RESEARCH_MANAGER);
    public static final Set<String> PROJECT_LIFECYCLE_REVIEW =
            Set.of(RESEARCH_MANAGER);
    public static final Set<String> PROJECT_DOCUMENT_MANAGE =
            Set.of(ADMIN, RESEARCH_MANAGER, DEPARTMENT_HEAD, RESEARCHER);
    public static final Set<String> PROJECT_MEMBER_MANAGE =
            Set.of(ADMIN, DEPARTMENT_HEAD, RESEARCHER);

    // ======================== Fund ========================
    public static final Set<String> FUND_READ =
            Set.of(ADMIN, RESEARCH_MANAGER, FINANCE_STAFF, DEPARTMENT_HEAD, RESEARCHER);
    public static final Set<String> FUND_BUDGET_MANAGE =
            Set.of(DEPARTMENT_HEAD, RESEARCHER);
    public static final Set<String> FUND_BUDGET_REVIEW =
            Set.of(FINANCE_STAFF, DEPARTMENT_HEAD);
    public static final Set<String> FUND_ARRIVAL_CREATE =
            Set.of(FINANCE_STAFF, RESEARCHER);
    public static final Set<String> FUND_ARRIVAL_CONFIRM =
            Set.of(ADMIN, RESEARCH_MANAGER, FINANCE_STAFF);
    public static final Set<String> FUND_REIMBURSEMENT_CREATE =
            Set.of(RESEARCHER);
    public static final Set<String> FUND_REIMBURSEMENT_REVIEW =
            Set.of(FINANCE_STAFF, DEPARTMENT_HEAD);
    public static final Set<String> FUND_WARNING_ADVANCED =
            Set.of(ADMIN, FINANCE_STAFF);
    public static final Set<String> FUND_STATISTICS =
            Set.of(ADMIN, RESEARCH_MANAGER, FINANCE_STAFF, DEPARTMENT_HEAD, RESEARCHER);
    public static final Set<String> FUND_EXPORT =
            Set.of(ADMIN, RESEARCH_MANAGER, FINANCE_STAFF, DEPARTMENT_HEAD, RESEARCHER);

    // ======================== Achievement ========================
    public static final Set<String> ACHIEVEMENT_READ =
            Set.of(ADMIN, RESEARCH_MANAGER, DEPARTMENT_HEAD, RESEARCHER);
    public static final Set<String> ACHIEVEMENT_CREATE =
            Set.of(RESEARCHER);
    public static final Set<String> ACHIEVEMENT_UPDATE =
            Set.of(RESEARCH_MANAGER, RESEARCHER);
    public static final Set<String> ACHIEVEMENT_DELETE =
            Set.of(ADMIN, RESEARCH_MANAGER, RESEARCHER);
    public static final Set<String> ACHIEVEMENT_SUBMIT =
            Set.of(RESEARCHER);
    public static final Set<String> ACHIEVEMENT_REVIEW =
            Set.of(RESEARCH_MANAGER);
    public static final Set<String> ACHIEVEMENT_ARCHIVE =
            Set.of(RESEARCH_MANAGER);
    public static final Set<String> ACHIEVEMENT_BATCH =
            Set.of(ADMIN, RESEARCH_MANAGER, RESEARCHER);

    // ======================== Ethics ========================
    public static final Set<String> ETHICS_READ =
            Set.of(ADMIN, RESEARCH_MANAGER, RESEARCHER, ETHICS_COMMITTEE);
    public static final Set<String> ETHICS_APPLICATION_SUBMIT =
            Set.of(DEPARTMENT_HEAD, RESEARCHER, ETHICS_COMMITTEE);
    public static final Set<String> ETHICS_APPLICATION_MANAGE =
            Set.of(ADMIN, RESEARCH_MANAGER, ETHICS_COMMITTEE);
    public static final Set<String> ETHICS_PRECHECK =
            Set.of(ADMIN, RESEARCH_MANAGER, ETHICS_COMMITTEE);
    public static final Set<String> ETHICS_ASSIGN =
            Set.of(ADMIN, RESEARCH_MANAGER, ETHICS_COMMITTEE);
    public static final Set<String> ETHICS_REVIEW_TASK =
            Set.of(ETHICS_COMMITTEE);
    public static final Set<String> ETHICS_DECISION =
            Set.of(ETHICS_COMMITTEE);
    public static final Set<String> ETHICS_CERTIFICATE =
            Set.of(ADMIN, RESEARCH_MANAGER, ETHICS_COMMITTEE);
    public static final Set<String> ETHICS_COMMITTEE_MANAGE =
            Set.of(ADMIN, ETHICS_COMMITTEE);
    public static final Set<String> ETHICS_ARCHIVE =
            Set.of(ADMIN, RESEARCH_MANAGER, ETHICS_COMMITTEE);
    public static final Set<String> ETHICS_STATS =
            Set.of(ADMIN, RESEARCH_MANAGER, ETHICS_COMMITTEE);
    public static final Set<String> ETHICS_FILE_UPLOAD =
            Set.of(DEPARTMENT_HEAD, RESEARCHER, ETHICS_COMMITTEE);

    // ======================== Ethics sub-roles ========================
    // Only enforced when the primary role is ETHICS_COMMITTEE.
    // Admin and research_manager bypass sub-role checks.
    public static final String ETHICS_SUB_CHAIRMAN = "chairman";
    public static final String ETHICS_SUB_VICE_CHAIRMAN = "vice_chairman";
    public static final String ETHICS_SUB_SECRETARY = "secretary";
    public static final String ETHICS_SUB_MEMBER = "member";

<<<<<<< HEAD
    // Secretary: precheck + assignment operations.
    // Chairman inherits secretary permissions.
    public static final Set<String> ETHICS_SUB_SECRETARY_ACTIONS =
            Set.of(ETHICS_SUB_SECRETARY, ETHICS_SUB_CHAIRMAN);

    // Member: review task operations.
    // Chairman inherits member permissions.
    public static final Set<String> ETHICS_SUB_REVIEWER_ACTIONS =
            Set.of(ETHICS_SUB_MEMBER, ETHICS_SUB_CHAIRMAN);
=======
    // Secretary: precheck + assignment operations
    public static final Set<String> ETHICS_SUB_SECRETARY_ACTIONS =
            Set.of(ETHICS_SUB_SECRETARY);

    // Member: review task operations
    public static final Set<String> ETHICS_SUB_REVIEWER_ACTIONS =
            Set.of(ETHICS_SUB_MEMBER);
>>>>>>> 208364dc9867f748e971b78d1ec9829cd2e8c7bf

    // Chairman / vice-chairman: decision and certificate operations
    public static final Set<String> ETHICS_SUB_DECISION_MAKER_ACTIONS =
            Set.of(ETHICS_SUB_CHAIRMAN, ETHICS_SUB_VICE_CHAIRMAN);

    // ======================== System ========================
    public static final Set<String> SYSTEM_ADMIN =
            Set.of(ADMIN);
}

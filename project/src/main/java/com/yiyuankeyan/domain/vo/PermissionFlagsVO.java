package com.yiyuankeyan.domain.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Collections;
import java.util.Map;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PermissionFlagsVO {

    // Project
    @Builder.Default
    private boolean projectRead = false;
    @Builder.Default
    private boolean projectCreate = false;
    @Builder.Default
    private boolean projectUpdate = false;
    @Builder.Default
    private boolean projectDelete = false;
    @Builder.Default
    private boolean projectSubmit = false;
    @Builder.Default
    private boolean projectReview = false;
    @Builder.Default
    private boolean projectArchive = false;
    @Builder.Default
    private boolean projectTerminate = false;
    @Builder.Default
    private boolean projectReportSubmit = false;
    @Builder.Default
    private boolean projectReportReview = false;
    @Builder.Default
    private boolean projectLifecycleReview = false;
    @Builder.Default
    private boolean projectDocumentUpload = false;
    @Builder.Default
    private boolean projectMemberManage = false;

    // Fund
    @Builder.Default
    private boolean fundRead = false;
    @Builder.Default
    private boolean fundBudgetCreate = false;
    @Builder.Default
    private boolean fundBudgetReview = false;
    @Builder.Default
    private boolean fundArrivalCreate = false;
    @Builder.Default
    private boolean fundArrivalConfirm = false;
    @Builder.Default
    private boolean fundReimbursementCreate = false;
    @Builder.Default
    private boolean fundReimbursementReview = false;
    @Builder.Default
    private boolean fundWarningAdvanced = false;
    @Builder.Default
    private boolean fundStatistics = false;

    // Achievement
    @Builder.Default
    private boolean achievementRead = false;
    @Builder.Default
    private boolean achievementCreate = false;
    @Builder.Default
    private boolean achievementUpdate = false;
    @Builder.Default
    private boolean achievementDelete = false;
    @Builder.Default
    private boolean achievementSubmit = false;
    @Builder.Default
    private boolean achievementReview = false;
    @Builder.Default
    private boolean achievementArchive = false;
    @Builder.Default
    private boolean achievementBatch = false;

    // Ethics
    @Builder.Default
    private boolean ethicsRead = false;
    @Builder.Default
    private boolean ethicsApplicationSubmit = false;
    @Builder.Default
    private boolean ethicsPrecheck = false;
    @Builder.Default
    private boolean ethicsAssign = false;
    @Builder.Default
    private boolean ethicsReview = false;
    @Builder.Default
    private boolean ethicsDecision = false;
    @Builder.Default
    private boolean ethicsCertificate = false;
    @Builder.Default
    private boolean ethicsCommitteeManage = false;
    @Builder.Default
    private boolean ethicsArchive = false;
    @Builder.Default
    private boolean ethicsStats = false;

    // System
    @Builder.Default
    private boolean systemAdmin = false;

    // Dashboard
    @Builder.Default
    private boolean dashboardView = false;

    // Route access map (path -> allowed)
    @Builder.Default
    private Map<String, Boolean> routeAccess = Collections.emptyMap();
}

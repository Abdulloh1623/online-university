package uz.pdp.online_university.enums;

/**
 * Pre-defined notification template keys.
 * Each key maps to one or more {@link NotificationTemplate} rows
 * (one per channel).
 */
public enum NotificationTemplateKey {

    /** Admission application status changed (accepted / rejected / waitlisted). */
    ADMISSION_STATUS_UPDATE,

    /** An exam has been scheduled for the student's course. */
    EXAM_SCHEDULED,

    /** Exam results have been published. */
    EXAM_RESULT_PUBLISHED,

    /** Student's account has been blocked due to outstanding debt. */
    DEBT_BLOCKED,

    /** Student's debt block has been lifted. */
    DEBT_UNBLOCKED,

    /** AQAD committee has made a review decision. */
    AQAD_REVIEW_DECISION,

    /** Admission document has been approved. */
    DOC_APPROVED,

    /** Admission document has been rejected. */
    DOC_REJECTED,

    /** Exam slot has been booked by applicant. */
    EXAM_BOOKED,

    /** Exam completed and waiting for manual decision (e.g., suspicious activity). */
    EXAM_COMPLETED,

    /** Applicant has been officially enrolled as a student. */
    ENROLLED_WELCOME,

    /** Student has submitted an exam appeal. */
    APPEAL_SUBMITTED,

    /** A decision has been made on an exam appeal. */
    APPEAL_DECISION
}

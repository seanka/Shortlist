package com.shortlist.app.repository

import com.shortlist.app.db.FollowUpLog as FollowUpLogRow
import com.shortlist.app.db.FollowUpRule as FollowUpRuleRow
import com.shortlist.app.db.JobApplication as JobApplicationRow
import com.shortlist.app.db.Recruiter as RecruiterRow
import com.shortlist.app.domain.FollowUpLog
import com.shortlist.app.domain.FollowUpRule
import com.shortlist.app.domain.JobApplication
import com.shortlist.app.domain.Recruiter

/*
 * Generated row types ↔ domain models. The schema stores counts and booleans
 * as INTEGER (no `AS Int` / `AS Boolean` column adapters), so the Long↔Int
 * and Long↔Boolean conversions live here, in one place.
 */

internal fun JobApplicationRow.toDomain(): JobApplication =
    JobApplication(
        id = id,
        companyName = companyName,
        roleName = roleName,
        platform = platform,
        appliedAt = appliedAt,
        status = status,
        recruiterId = recruiterId,
        jobDescriptionUrl = jobDescriptionUrl,
        notes = notes,
        followUpCount = followUpCount.toInt(),
        lastFollowUpAt = lastFollowUpAt,
    )

internal fun RecruiterRow.toDomain(): Recruiter =
    Recruiter(
        id = id,
        name = name,
        company = company,
        email = email,
        linkedInUrl = linkedInUrl,
        notes = notes,
    )

internal fun FollowUpLogRow.toDomain(): FollowUpLog =
    FollowUpLog(
        id = id,
        applicationId = applicationId,
        sentAt = sentAt,
        channel = channel,
        message = message,
        aiGenerated = aiGenerated != 0L,
    )

internal fun FollowUpRuleRow.toDomain(): FollowUpRule =
    FollowUpRule(
        id = id,
        daysSinceLastActivity = daysSinceLastActivity.toInt(),
        urgency = urgency,
        enabled = enabled != 0L,
    )

internal fun Boolean.toDbLong(): Long = if (this) 1L else 0L

package ai.sinai.aivioai.skills.hub.skills4shub.database.repositories;

import ai.sinai.aivioai.skills.hub.skills4shub.database.dto.SkillDto;
import org.jooq.DSLContext;
import org.jooq.Records;
import org.springframework.stereotype.Repository;
import java.util.List;

import static ai.sinai.aivioai.skills.hub.skills4shub.database.tables.Skill.SKILL;
import static ai.sinai.aivioai.skills.hub.skills4shub.database.tables.User.USER;

/**
 * Repository for skill-related database operations.
 */
@Repository
public class SkillRepository {

    private final DSLContext ctx;

    public SkillRepository(DSLContext ctx) {
        this.ctx = ctx;
    }

    /**
     * Retrieves all skills with their author information.
     * Only skills with PENDING or VERIFIED status are returned.
     *
     * @return list of skill DTOs
     */
    public List<SkillDto> findAllWithAuthors() {
        return ctx.select(
                        SKILL.ID,
                        SKILL.TITLE,
                        SKILL.DESCRIPTION,
                        USER.FIRST_NAME.concat(" ").concat(USER.LAST_NAME).as("authorName"),
                        SKILL.VERIFICATION_STATUS,
                        SKILL.CREATED_AT
                )
                .from(SKILL)
                .join(USER)
                .on(SKILL.AUTHOR_ID.eq(USER.ID))
                .where(SKILL.VERIFICATION_STATUS.in("PENDING", "VERIFIED"))
                .orderBy(SKILL.CREATED_AT.desc())
                .fetch(Records.mapping(SkillDto::new));
    }

    /**
     * Retrieves a skill by its ID with author information.
     *
     * @param skillId the skill ID
     * @return optional skill DTO or empty if not found
     */
    public SkillDto findByIdWithAuthor(Long skillId) {
        return ctx.select(
                        SKILL.ID,
                        SKILL.TITLE,
                        SKILL.DESCRIPTION,
                        USER.FIRST_NAME.concat(" ").concat(USER.LAST_NAME).as("authorName"),
                        SKILL.VERIFICATION_STATUS,
                        SKILL.CREATED_AT
                )
                .from(SKILL)
                .join(USER)
                .on(SKILL.AUTHOR_ID.eq(USER.ID))
                .where(SKILL.ID.eq(skillId))
                .fetchOptional(Records.mapping(SkillDto::new))
                .orElse(null);
    }

    /**
     * Searches skills by topic, author name, or keyword.
     * Only skills with PENDING or VERIFIED status are returned.
     * Search is case-insensitive.
     *
     * @param query the search query string
     * @return list of matching skill DTOs ordered by relevance
     */
    public List<SkillDto> searchSkills(String query) {
        return ctx.select(
                        SKILL.ID,
                        SKILL.TITLE,
                        SKILL.DESCRIPTION,
                        USER.FIRST_NAME.concat(" ").concat(USER.LAST_NAME).as("authorName"),
                        SKILL.VERIFICATION_STATUS,
                        SKILL.CREATED_AT
                )
                .from(SKILL)
                .join(USER)
                .on(SKILL.AUTHOR_ID.eq(USER.ID))
                .where(SKILL.TITLE.likeIgnoreCase("%" + query + "%")
                        .or(USER.FIRST_NAME.likeIgnoreCase("%" + query + "%"))
                        .or(USER.LAST_NAME.likeIgnoreCase("%" + query + "%"))
                        .or(SKILL.DESCRIPTION.likeIgnoreCase("%" + query + "%")))
                .and(SKILL.VERIFICATION_STATUS.in("PENDING", "VERIFIED"))
                .orderBy(SKILL.CREATED_AT.desc())
                .fetch(Records.mapping(SkillDto::new));
    }

    /**
     * Searches skills by author name only.
     * Only skills with PENDING or VERIFIED status are returned.
     * Search is case-insensitive.
     *
     * @param authorName the author name to search for
     * @return list of matching skill DTOs ordered by relevance
     */
    public List<SkillDto> searchSkillsByAuthor(String authorName) {
        return ctx.select(
                        SKILL.ID,
                        SKILL.TITLE,
                        SKILL.DESCRIPTION,
                        USER.FIRST_NAME.concat(" ").concat(USER.LAST_NAME).as("authorName"),
                        SKILL.VERIFICATION_STATUS,
                        SKILL.CREATED_AT
                )
                .from(SKILL)
                .join(USER)
                .on(SKILL.AUTHOR_ID.eq(USER.ID))
                .where(USER.FIRST_NAME.likeIgnoreCase("%" + authorName + "%")
                        .or(USER.LAST_NAME.likeIgnoreCase("%" + authorName + "%")))
                .and(SKILL.VERIFICATION_STATUS.in("PENDING", "VERIFIED"))
                .orderBy(SKILL.CREATED_AT.desc())
                .fetch(Records.mapping(SkillDto::new));
    }

    /**
     * Searches skills by topic/title only.
     * Only skills with PENDING or VERIFIED status are returned.
     * Search is case-insensitive.
     *
     * @param topic the topic to search for
     * @return list of matching skill DTOs ordered by relevance
     */
    public List<SkillDto> searchSkillsByTopic(String topic) {
        return ctx.select(
                        SKILL.ID,
                        SKILL.TITLE,
                        SKILL.DESCRIPTION,
                        USER.FIRST_NAME.concat(" ").concat(USER.LAST_NAME).as("authorName"),
                        SKILL.VERIFICATION_STATUS,
                        SKILL.CREATED_AT
                )
                .from(SKILL)
                .join(USER)
                .on(SKILL.AUTHOR_ID.eq(USER.ID))
                .where(SKILL.TITLE.likeIgnoreCase("%" + topic + "%")
                        .or(SKILL.DESCRIPTION.likeIgnoreCase("%" + topic + "%")))
                .and(SKILL.VERIFICATION_STATUS.in("PENDING", "VERIFIED"))
                .orderBy(SKILL.CREATED_AT.desc())
                .fetch(Records.mapping(SkillDto::new));
    }

    /**
     * Retrieves all skills filtered by verification status.
     * By default, only skills with PENDING or VERIFIED status are returned (for public users).
     *
     * @param status the verification status to filter by
     * @param includeAllStatuses if true, return all status values (for admin users)
     * @return list of skill DTOs filtered by status
     */
    public List<SkillDto> findByStatus(String status, boolean includeAllStatuses) {
        if (includeAllStatuses) {
            return ctx.select(
                            SKILL.ID,
                            SKILL.TITLE,
                            SKILL.DESCRIPTION,
                            USER.FIRST_NAME.concat(" ").concat(USER.LAST_NAME).as("authorName"),
                            SKILL.VERIFICATION_STATUS,
                            SKILL.CREATED_AT
                    )
                    .from(SKILL)
                    .join(USER)
                    .on(SKILL.AUTHOR_ID.eq(USER.ID))
                    .where(SKILL.VERIFICATION_STATUS.eq(status))
                    .orderBy(SKILL.CREATED_AT.desc())
                    .fetch(Records.mapping(SkillDto::new));
        } else {
            return ctx.select(
                            SKILL.ID,
                            SKILL.TITLE,
                            SKILL.DESCRIPTION,
                            USER.FIRST_NAME.concat(" ").concat(USER.LAST_NAME).as("authorName"),
                            SKILL.VERIFICATION_STATUS,
                            SKILL.CREATED_AT
                    )
                    .from(SKILL)
                    .join(USER)
                    .on(SKILL.AUTHOR_ID.eq(USER.ID))
                    .where(SKILL.VERIFICATION_STATUS.in("PENDING", "VERIFIED"))
                    .and(SKILL.VERIFICATION_STATUS.eq(status))
                    .orderBy(SKILL.CREATED_AT.desc())
                    .fetch(Records.mapping(SkillDto::new));
        }
    }

    /**
     * Retrieves all distinct verification statuses from the catalog.
     *
     * @return list of unique verification status values
     */
    public List<String> findDistinctVerificationStatuses() {
        return ctx.selectDistinct(SKILL.VERIFICATION_STATUS)
                .from(SKILL)
                .fetchInto(String.class);
    }
}

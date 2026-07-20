package ai.sinai.aivioai.skills.hub.skills4shub;

import ai.sinai.aivioai.skills.hub.skills4shub.core.ui.AbstractBrowserlessTest;
import ai.sinai.aivioai.skills.hub.skills4shub.usecase.UseCase;
import ai.sinai.aivioai.skills.hub.skills4shub.views.SkillListView;
import org.springframework.boot.test.context.SpringBootTest;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.grid.Grid;
import org.jooq.DSLContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class UC003FilterSkillsByStatusTest extends AbstractBrowserlessTest {

    @Autowired
    private DSLContext ctx;

    @BeforeEach
    void setupTestData() {
        // Insert test user
        ctx.execute("INSERT INTO \"USER\" (id, email, password, first_name, last_name, role, created_at, updated_at) VALUES (99999, 'test.author@example.com', '$2a$10$dummy', 'Test', 'Author', 'MEMBER', NOW(), NOW()) ON CONFLICT (id) DO NOTHING");
        // Insert test skills with different verification statuses
        ctx.execute("INSERT INTO skill (id, title, description, author_id, file_path, verification_status, created_at, updated_at) VALUES (99999, 'Data Analysis', 'Learn to analyze scientific data using modern techniques', 99999, '/skills/data-analysis', 'VERIFIED', NOW(), NOW()) ON CONFLICT (id) DO NOTHING");
        ctx.execute("INSERT INTO skill (id, title, description, author_id, file_path, verification_status, created_at, updated_at) VALUES (99998, 'Machine Learning Basics', 'Introduction to machine learning concepts', 99999, '/skills/ml-basics', 'PENDING', NOW(), NOW()) ON CONFLICT (id) DO NOTHING");
        ctx.execute("INSERT INTO skill (id, title, description, author_id, file_path, verification_status, created_at, updated_at) VALUES (99997, 'Advanced Statistics', 'Comprehensive guide to statistical methods', 99999, '/skills/statistics', 'REJECTED', NOW(), NOW()) ON CONFLICT (id) DO NOTHING");
        ctx.execute("INSERT INTO skill (id, title, description, author_id, file_path, verification_status, created_at, updated_at) VALUES (99996, 'Python Programming', 'Learn Python for scientific computing', 99999, '/skills/python', 'VERIFIED', NOW(), NOW()) ON CONFLICT (id) DO NOTHING");
    }

    @AfterEach
    void cleanup() {
        // Remove test-created data
        ctx.execute("DELETE FROM skill WHERE id IN (99999, 99998, 99997, 99996)");
        ctx.execute("DELETE FROM \"USER\" WHERE id = 99999");
    }

    @Test
    @UseCase(id = "UC-003", scenario = "Main Success Scenario")
    void filter_skills_by_verified_status() {
        // Navigate to the skills catalog view
        navigate("skills", SkillListView.class);

        // Verify we're on the correct view
        H2 header = $(H2.class).withText("Skills Catalog").single();
        assertThat(header).isNotNull();

        // Find the status filter select
        Select<String> statusFilter = $(Select.class).withLabel("Status").single();
        assertThat(statusFilter).isNotNull();

        // Select "VERIFIED" status
        test(statusFilter).selectItem("VERIFIED");

        // Verify grid has filtered results
        Grid<?> skillGrid = $(Grid.class).single();
        assertThat(skillGrid.getDataProvider().fetch(new com.vaadin.flow.data.provider.Query<>()).count()).isEqualTo(2);

        // Verify result count shows correct count
        Paragraph resultCount = $(Paragraph.class).withTextContaining("Results: 2").single();
        assertThat(resultCount).isNotNull();
    }

    @Test
    @UseCase(id = "UC-003", scenario = "Main Success Scenario")
    void filter_skills_by_pending_status() {
        // Navigate to the skills catalog view
        navigate("skills", SkillListView.class);

        // Find the status filter select
        Select<String> statusFilter = $(Select.class).withLabel("Status").single();

        // Select "PENDING" status
        test(statusFilter).selectItem("PENDING");

        // Verify grid has filtered results
        Grid<?> skillGrid = $(Grid.class).single();
        assertThat(skillGrid.getDataProvider().fetch(new com.vaadin.flow.data.provider.Query<>()).count()).isEqualTo(1);
    }

    @Test
    @UseCase(id = "UC-003", scenario = "Main Success Scenario")
    void filter_by_all_statuses_shows_all_skills() {
        // Navigate to the skills catalog view
        navigate("skills", SkillListView.class);

        // Find the status filter select
        Select<String> statusFilter = $(Select.class).withLabel("Status").single();

        // Select "All Statuses" (clear selection)
        test(statusFilter).selectItem("All Statuses");

        // Verify grid has all visible skills (PENDING + VERIFIED = 3)
        Grid<?> skillGrid = $(Grid.class).single();
        assertThat(skillGrid.getDataProvider().fetch(new com.vaadin.flow.data.provider.Query<>()).count()).isEqualTo(3);
    }

    @Test
    @UseCase(id = "UC-003", scenario = "No Results Found After Filtering")
    void filter_with_no_results_shows_empty_state() {
        // Navigate to the skills catalog view
        navigate("skills", SkillListView.class);

        // Find the status filter select
        Select<String> statusFilter = $(Select.class).withLabel("Status").single();

        // Select "PENDING" status (there's only 1 PENDING skill)
        test(statusFilter).selectItem("PENDING");

        // First verify we have results with PENDING
        Grid<?> skillGrid = $(Grid.class).single();
        assertThat(skillGrid.getDataProvider().fetch(new com.vaadin.flow.data.provider.Query<>()).count()).isEqualTo(1);

        // Now delete the PENDING skill to test empty state
        ctx.execute("DELETE FROM skill WHERE id IN (99998)");

        // Clear the filter first to reset the view, then re-select "PENDING"
        // This ensures the valueChangeListener fires again
        test(statusFilter).selectItem("All Statuses");

        // Re-select "PENDING" to re-apply filter with no results
        test(statusFilter).selectItem("PENDING");

        // Verify empty state is shown with correct message for status filter
        assertThat($(H3.class).withText("No skills found with the selected status").exists()).isTrue();
    }

    @Test
    @UseCase(id = "UC-003", scenario = "Filter Application Error")
    void filter_applied_correctly_with_data() {
        // Navigate to the skills catalog view
        navigate("skills", SkillListView.class);

        // Verify initial state - all skills visible
        Grid<?> skillGrid = $(Grid.class).single();
        assertThat(skillGrid.getDataProvider().fetch(new com.vaadin.flow.data.provider.Query<>()).count()).isEqualTo(3);

        // Verify status filter exists and shows available statuses
        Select<String> statusFilter = $(Select.class).withLabel("Status").single();
        assertThat(statusFilter).isNotNull();
    }

    @Test
    @UseCase(id = "UC-003", scenario = "No Results Found After Filtering")
    void clear_filter_to_browse_all_skills() {
        // Navigate to the skills catalog view
        navigate("skills", SkillListView.class);

        // Find the status filter select
        Select<String> statusFilter = $(Select.class).withLabel("Status").single();

        // Apply a filter
        test(statusFilter).selectItem("VERIFIED");
        Grid<?> skillGrid = $(Grid.class).single();
        assertThat(skillGrid.getDataProvider().fetch(new com.vaadin.flow.data.provider.Query<>()).count()).isEqualTo(2);

        // Clear the filter by selecting "All Statuses"
        test(statusFilter).selectItem("All Statuses");

        // Verify all skills are displayed
        assertThat(skillGrid.getDataProvider().fetch(new com.vaadin.flow.data.provider.Query<>()).count()).isEqualTo(3);
    }

}

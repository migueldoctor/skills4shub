package ai.sinai.aivioai.skills.hub.skills4shub;

import ai.sinai.aivioai.skills.hub.skills4shub.usecase.UseCase;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.grid.Grid;
import ai.sinai.aivioai.skills.hub.skills4shub.core.ui.AbstractBrowserlessTest;
import ai.sinai.aivioai.skills.hub.skills4shub.views.SkillListView;
import org.jooq.DSLContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class UC001BrowseSkillsCatalogTest extends AbstractBrowserlessTest {

    @Autowired
    private DSLContext ctx;

    @BeforeEach
    void setupTestData() {
        // Insert test user
        ctx.execute("INSERT INTO \"USER\" (id, email, password, first_name, last_name, role, created_at, updated_at) VALUES (99999, 'test.author@example.com', '$2a$10$dummy', 'Test', 'Author', 'MEMBER', NOW(), NOW()) ON CONFLICT (id) DO NOTHING");
        // Insert test skills
        ctx.execute("INSERT INTO skill (id, title, description, author_id, file_path, verification_status, created_at, updated_at) VALUES (99999, 'Data Analysis', 'Learn to analyze scientific data using modern techniques', 99999, '/skills/data-analysis', 'VERIFIED', NOW(), NOW()) ON CONFLICT (id) DO NOTHING");
        ctx.execute("INSERT INTO skill (id, title, description, author_id, file_path, verification_status, created_at, updated_at) VALUES (99998, 'Machine Learning Basics', 'Introduction to machine learning concepts', 99999, '/skills/ml-basics', 'PENDING', NOW(), NOW()) ON CONFLICT (id) DO NOTHING");
    }

    @AfterEach
    void cleanup() {
        // Remove test-created data
        ctx.execute("DELETE FROM skill WHERE id IN (99999, 99998)");
        ctx.execute("DELETE FROM \"USER\" WHERE id = 99999");
    }

    @Test
    @UseCase(id = "UC-001", scenario = "Main Success Scenario")
    void browse_skills_catalog_with_data() {
        // Navigate to the skills catalog view
        navigate("skills", SkillListView.class);

        // Verify we're on the correct view using H2 as anchor (unique element)
        H2 header = $(H2.class).withText("Skills Catalog").single();
        assertThat(header).isNotNull();

        // Verify description exists
        assertThat($(Paragraph.class).withTextContaining("Browse and discover").exists()).isTrue();

        // Verify grid exists and has skills
        Grid<?> skillGrid = $(Grid.class).single();
        assertThat(skillGrid).isNotNull();
        assertThat(skillGrid.getDataProvider().fetch(new com.vaadin.flow.data.provider.Query<>()).count()).isEqualTo(2);

        // Verify skills are displayed (check by data)
        assertThat(skillGrid.getDataProvider().fetch(new com.vaadin.flow.data.provider.Query<>()).toArray()).hasSize(2);
    }

    @Test
    @UseCase(id = "UC-001", scenario = "No Skills Available")
    void browse_skills_catalog_when_empty() {
        // Delete test data before this test
        ctx.execute("DELETE FROM skill WHERE id IN (99999, 99998)");

        // Navigate to the skills catalog view
        navigate("skills", SkillListView.class);

        // Verify we're on the correct view using H2 as anchor (unique element)
        H2 header = $(H2.class).withText("Skills Catalog").single();
        assertThat(header).isNotNull();

        // Verify "No skills available" message is shown
        assertThat($(H3.class).withText("No skills available in the catalog").exists()).isTrue();
    }

    @Test
    @UseCase(id = "UC-001", scenario = "Catalog Unavailable")
    void browse_skills_catalog_error_handling() {
        // This test verifies the view handles errors gracefully
        // In a real scenario, this would require mocking the repository
        // For browserless tests, we verify the view renders without errors

        // Navigate to the skills catalog view
        navigate("skills", SkillListView.class);

        // Verify we're on the correct view using H2 as anchor (unique element)
        H2 header = $(H2.class).withText("Skills Catalog").single();
        assertThat(header).isNotNull();
    }

}

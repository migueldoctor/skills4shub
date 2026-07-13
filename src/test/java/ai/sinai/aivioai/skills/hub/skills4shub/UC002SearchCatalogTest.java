package ai.sinai.aivioai.skills.hub.skills4shub;

import ai.sinai.aivioai.skills.hub.skills4shub.core.ui.AbstractBrowserlessTest;
import ai.sinai.aivioai.skills.hub.skills4shub.usecase.UseCase;
import ai.sinai.aivioai.skills.hub.skills4shub.views.SkillListView;
import org.springframework.boot.test.context.SpringBootTest;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.grid.Grid;
import org.jooq.DSLContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class UC002SearchCatalogTest extends AbstractBrowserlessTest {

    @Autowired
    private DSLContext ctx;

    @BeforeEach
    void setupTestData() {
        // Insert test use  r
        ctx.execute("INSERT INTO \"USER\" (id, email, password, first_name, last_name, role, created_at, updated_at) VALUES (99999, 'test.author@example.com', '$2a$10$dummy', 'Test', 'Author', 'MEMBER', NOW(), NOW()) ON CONFLICT (id) DO NOTHING");
        // Insert test skills for searching
        ctx.execute("INSERT INTO skill (id, title, description, author_id, file_path, verification_status, created_at, updated_at) VALUES (99999, 'Data Analysis using Python', 'Learn to analyze scientific data using Python programming language', 99999, '/skills/data-analysis', 'VERIFIED', NOW(), NOW()) ON CONFLICT (id) DO NOTHING");
        ctx.execute("INSERT INTO skill (id, title, description, author_id, file_path, verification_status, created_at, updated_at) VALUES (99998, 'Machine Learning Fundamentals', 'Introduction to machine learning concepts and algorithms', 99999, '/skills/ml-basics', 'PENDING', NOW(), NOW()) ON CONFLICT (id) DO NOTHING");
        ctx.execute("INSERT INTO skill (id, title, description, author_id, file_path, verification_status, created_at, updated_at) VALUES (99997, 'Advanced Statistics', 'Comprehensive guide to statistical methods', 99999, '/skills/statistics', 'VERIFIED', NOW(), NOW()) ON CONFLICT (id) DO NOTHING");
    }

    @AfterEach
    void cleanup() {
        // Remove test-created data
        ctx.execute("DELETE FROM skill WHERE id IN (99999, 99998, 99997)");
        ctx.execute("DELETE FROM \"USER\" WHERE id = 99999");
    }

    @Test
    @UseCase(id = "UC-002", scenario = "Main Success Scenario")
    void search_catalog_with_valid_query() {
        // Navigate to the skills catalog view
        navigate("skills", SkillListView.class);

        // Verify header is visible initially
        H2 header = $(H2.class).withText("Skills Catalog").single();
        assertThat(header).isNotNull();
        assertThat(header.isVisible()).isTrue();

        // Find search field and enter a query
        TextField searchField = $(TextField.class).single();
        test(searchField).setValue("python");

        // Find and click search button
        Button searchButton = $(Button.class).withText("Search").single();
        test(searchButton).click();

        // Verify header is still visible after searching
        assertThat(header.isVisible()).isTrue();

        // Verify grid has filtered results
        Grid<?> skillGrid = $(Grid.class).single();
        assertThat(skillGrid.getDataProvider().fetch(new com.vaadin.flow.data.provider.Query<>()).count()).isEqualTo(1);
    }

    @Test
    @UseCase(id = "UC-002", scenario = "Main Success Scenario")
    void search_by_author_name() {
        // Navigate to the skills catalog view
        navigate("skills", SkillListView.class);

        // Verify header is visible initially
        H2 header = $(H2.class).withText("Skills Catalog").single();
        assertThat(header).isNotNull();
        assertThat(header.isVisible()).isTrue();

        // Find search field and enter author name
        TextField searchField = $(TextField.class).single();
        test(searchField).setValue("Test");

        // Find and click search button
        Button searchButton = $(Button.class).withText("Search").single();
        test(searchButton).click();

        // Verify header is still visible after searching
        assertThat(header.isVisible()).isTrue();

        // Verify grid shows all skills by this author
        Grid<?> skillGrid = $(Grid.class).single();
        assertThat(skillGrid.getDataProvider().fetch(new com.vaadin.flow.data.provider.Query<>()).count()).isEqualTo(3);
    }

    @Test
    @UseCase(id = "UC-002", scenario = "Main Success Scenario")
    void search_is_case_insensitive() {
        // Navigate to the skills catalog view
        navigate("skills", SkillListView.class);

        // Verify header is visible initially
        H2 header = $(H2.class).withText("Skills Catalog").single();
        assertThat(header).isNotNull();
        assertThat(header.isVisible()).isTrue();

        // Find search field and enter lowercase query
        TextField searchField = $(TextField.class).single();
        test(searchField).setValue("statistics");

        // Find and click search button
        Button searchButton = $(Button.class).withText("Search").single();
        test(searchButton).click();

        // Verify header is still visible after searching
        assertThat(header.isVisible()).isTrue();

        // Verify grid has filtered results (case insensitive)
        Grid<?> skillGrid = $(Grid.class).single();
        assertThat(skillGrid.getDataProvider().fetch(new com.vaadin.flow.data.provider.Query<>()).count()).isEqualTo(1);
    }

    @Test
    @UseCase(id = "UC-002", scenario = "No Results Found")
    void search_with_no_results() {
        // Navigate to the skills catalog view
        navigate("skills", SkillListView.class);

        // Verify header is visible initially
        H2 header = $(H2.class).withText("Skills Catalog").single();
        assertThat(header).isNotNull();
        assertThat(header.isVisible()).isTrue();

        // Find search field and enter a query that won't match
        TextField searchField = $(TextField.class).single();
        test(searchField).setValue("nonexistentkeyword");

        // Find and click search button
        Button searchButton = $(Button.class).withText("Search").single();
        test(searchButton).click();

        // Verify header is still visible after no results
        assertThat(header.isVisible()).isTrue();

        // Verify "No skills found" message is shown
        assertThat($(H3.class).withText("No skills found matching your search").exists()).isTrue();

        // Verify suggested search terms are shown
        assertThat($(Paragraph.class).withTextContaining("Try broader search terms").exists()).isTrue();

        // Verify browse all skills button exists
        Button browseAllButton = $(Button.class).withText("Browse All Skills").single();
        assertThat(browseAllButton).isNotNull();
    }

    @Test
    @UseCase(id = "UC-002", scenario = "Main Success Scenario")
    void clear_search_to_browse_all_skills() {
        // Navigate to the skills catalog view
        navigate("skills", SkillListView.class);

        // Verify header is visible initially
        H2 header = $(H2.class).withText("Skills Catalog").single();
        assertThat(header).isNotNull();
        assertThat(header.isVisible()).isTrue();

        // Perform a search to filter results
        TextField searchField = $(TextField.class).single();
        test(searchField).setValue("python");

        Button searchButton = $(Button.class).withText("Search").single();
        test(searchButton).click();

        // Verify we have filtered results
        Grid<?> skillGrid = $(Grid.class).single();
        assertThat(skillGrid.getDataProvider().fetch(new com.vaadin.flow.data.provider.Query<>()).count()).isEqualTo(1);

        // Click clear button to show all skills
        Button clearButton = $(Button.class).withText("Clear").single();
        test(clearButton).click();

        // Verify header is still visible after clearing
        header = $(H2.class).withText("Skills Catalog").single();
        assertThat(header).isNotNull();
        assertThat(header.isVisible()).isTrue();
        

        // Verify all skills are displayed
        assertThat(skillGrid.getDataProvider().fetch(new com.vaadin.flow.data.provider.Query<>()).count()).isEqualTo(3);
    }

    @Test
    @UseCase(id = "UC-002", scenario = "Main Success Scenario")
    void search_using_enter_key() {
        // Navigate to the skills catalog view
        navigate("skills", SkillListView.class);

        // Verify header is visible initially
        H2 header = $(H2.class).withText("Skills Catalog").single();
        assertThat(header).isNotNull();
        assertThat(header.isVisible()).isTrue();

        // Find search field and enter a query
        TextField searchField = $(TextField.class).single();
        test(searchField).setValue("machine");

        // Press Enter key to trigger search
        fireShortcut(com.vaadin.flow.component.Key.ENTER);

        // Verify header is still visible after searching
        assertThat(header.isVisible()).isTrue();

        // Verify grid has filtered results
        Grid<?> skillGrid = $(Grid.class).single();
        assertThat(skillGrid.getDataProvider().fetch(new com.vaadin.flow.data.provider.Query<>()).count()).isEqualTo(1);
    }

}

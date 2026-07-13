package ai.sinai.aivioai.skills.hub.skills4shub.views;

import ai.sinai.aivioai.skills.hub.skills4shub.database.dto.SkillDto;
import ai.sinai.aivioai.skills.hub.skills4shub.database.repositories.SkillRepository;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.data.provider.ListDataProvider;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.KeyModifier;

import java.util.List;

/**
 * View for browsing the skills catalog.
 * Public users can view skills with PENDING or VERIFIED status.
 */
@Route("skills")
public class SkillListView extends VerticalLayout {

    private final SkillRepository skillRepository;
    private final VerticalLayout header;
    private final Grid<SkillDto> skillGrid;
    private final TextField searchField;
    private final Button searchButton;
    private final Button clearButton;
    private List<SkillDto> allSkills;
    private boolean isSearching = false;

    public SkillListView(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
        this.header = createHeader();
        this.skillGrid = new Grid<>();
        this.searchField = new TextField();
        this.searchButton = new Button("Search");
        this.clearButton = new Button("Clear");

        configureSearchField();
        configureGrid();
        updateSkillList();

        add(header, createSearchLayout(), skillGrid);
    }

    private void configureSearchField() {
        searchField.setPlaceholder("Search by topic, author, or keyword");
        searchField.setClearButtonVisible(true);
        searchField.setMaxLength(255);
        searchField.addKeyDownListener(Key.ENTER, e -> performSearch());

        searchButton.addClickListener(event -> performSearch());
        searchButton.addClickShortcut(Key.ENTER);
        clearButton.addClickListener(event -> clearSearch());
    }

    private void configureGrid() {
        skillGrid.addThemeVariants(GridVariant.LUMO_NO_BORDER, GridVariant.LUMO_NO_ROW_BORDERS);
        skillGrid.setHeightFull();
        skillGrid.addColumn(SkillDto::title).setHeader("Title").setKey("title");
        skillGrid.addColumn(SkillDto::authorName).setHeader("Author").setKey("author");
        skillGrid.addColumn(SkillDto::verificationStatus).setHeader("Status").setKey("status");
        skillGrid.addColumn(SkillDto::createdAt).setHeader("Created").setKey("createdAt");
        skillGrid.setSelectionMode(Grid.SelectionMode.SINGLE);
    }

    private HorizontalLayout createSearchLayout() {
        HorizontalLayout searchLayout = new HorizontalLayout();
        searchLayout.setWidthFull();
        searchLayout.setAlignItems(Alignment.CENTER);

        searchField.setWidth("400px");
        searchLayout.add(searchField, searchButton, clearButton);

        return searchLayout;
    }

    private VerticalLayout createHeader() {
        VerticalLayout header = new VerticalLayout();
        header.setSpacing(false);

        H2 title = new H2("Skills Catalog");

        Paragraph description = new Paragraph("Browse and discover available scientific skills");

        header.add(title, description);

        return header;
    }

    private void performSearch() {
        String query = searchField.getValue().trim();
        if (query.isEmpty()) {
            updateSkillList();
            return;
        }

        isSearching = true;
        allSkills = skillRepository.searchSkills(query);
        updateGridWithData();
    }

    private void clearSearch() {
        searchField.clear();
        isSearching = false;
        updateSkillList();
    }

    private void updateSkillList() {
        isSearching = false;
        allSkills = skillRepository.findAllWithAuthors();
        updateGridWithData();
    }

    private void updateGridWithData() {
        if (allSkills.isEmpty()) {
            VerticalLayout emptyState = createEmptyState();
            skillGrid.setItems(List.of());
            skillGrid.setVisible(false);
            remove(skillGrid);
            // Add the empty state after the header
            add(emptyState);
        } else {
            skillGrid.setItems(allSkills);
            skillGrid.setVisible(true);
            // Remove any existing empty state layout
            getChildren().forEach(child -> {
                if (child instanceof VerticalLayout && child != header) {
                    remove(child);
                }
            });
        }
    }

    private VerticalLayout createEmptyState() {
        VerticalLayout emptyState = new VerticalLayout();
        emptyState.setSpacing(false);

        if (isSearching) {
            emptyState.add(new H3("No skills found matching your search"));
            emptyState.add(new Paragraph("Try broader search terms or alternative keywords."));
            emptyState.add(new Paragraph("Suggested search terms: Java, Spring, Testing, Database"));
        } else {
            emptyState.add(new Paragraph("No skills available in the catalog. Skills providers are encouraged to contribute!"));
        }

        Button browseAllButton = new Button("Browse All Skills");
        browseAllButton.addClickListener(e -> clearSearch());
        emptyState.add(browseAllButton);

        Paragraph resultCount = new Paragraph("Results: " + allSkills.size());
        emptyState.add(resultCount);

        return emptyState;
    }
}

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
import com.vaadin.flow.component.select.Select;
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
    private final Paragraph resultCount;
    private Select<String> statusFilter;
    private List<SkillDto> allSkills;
    private boolean isSearching = false;
    private String currentStatusFilter = null;

    public SkillListView(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
        this.header = createHeader();
        this.skillGrid = new Grid<>();
        this.searchField = new TextField();
        this.searchButton = new Button("Search");
        this.clearButton = new Button("Clear");
        this.resultCount = new Paragraph();

        configureSearchField();
        configureStatusFilter();
        configureGrid();
        updateSkillList();

        add(header, createSearchLayout(), skillGrid, resultCount);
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

    private void configureStatusFilter() {
        statusFilter = new Select<>();
        statusFilter.setLabel("Status");
        statusFilter.setPlaceholder("All Statuses");
        statusFilter.setWidth("200px");

        // Add "All Statuses" as the first option, then get distinct statuses from repository
        List<String> statuses = skillRepository.findDistinctVerificationStatuses();
        List<String> allItems = new java.util.ArrayList<>();
        allItems.add("All Statuses");
        allItems.addAll(statuses);
        statusFilter.setItems(allItems);

        statusFilter.setItemLabelGenerator(item -> item);
        statusFilter.addValueChangeListener(event -> {
            String selectedStatus = event.getValue();
            currentStatusFilter = selectedStatus != null && !selectedStatus.equals("All Statuses") ? selectedStatus : null;
            updateSkillList();
        });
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
        searchLayout.add(searchField, searchButton, clearButton, statusFilter);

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
        statusFilter.clear();
        isSearching = false;
        currentStatusFilter = null;
        updateSkillList();
    }

    private void updateSkillList() {
        isSearching = false;
        if (currentStatusFilter != null && !currentStatusFilter.isEmpty()) {
            allSkills = skillRepository.findByStatus(currentStatusFilter, false);
        } else {
            allSkills = skillRepository.findAllWithAuthors();
        }
        updateGridWithData();
    }

    private void updateGridWithData() {
        if (allSkills.isEmpty()) {
            VerticalLayout emptyState = createEmptyState();
            skillGrid.setVisible(false);
            remove(skillGrid);
            remove(resultCount);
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
            // Update result count
            resultCount.setText("Results: " + allSkills.size());
            add(resultCount);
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
            // Show different messages based on whether user was filtering
            if (currentStatusFilter != null && !currentStatusFilter.isEmpty()) {
                // User was filtering by status
                emptyState.add(new H3("No skills found with the selected status"));
                emptyState.add(new Paragraph("Try a different status filter or browse all skills."));
                emptyState.add(new Paragraph("Suggested filters: VERIFIED, PENDING"));
            } else {
                // No skills available at all (catalog empty)
                emptyState.add(new H3("No skills available in the catalog"));
                emptyState.add(new Paragraph("Skills providers can contribute their skills to help others discover their expertise."));
                emptyState.add(new Paragraph("Suggested skill areas: Java, Spring, Testing, Database"));
            }
        }

        Button browseAllButton = new Button("Browse All Skills");
        browseAllButton.addClickListener(e -> clearSearch());
        emptyState.add(browseAllButton);

        return emptyState;
    }
}

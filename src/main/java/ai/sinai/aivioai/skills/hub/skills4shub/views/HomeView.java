package ai.sinai.aivioai.skills.hub.skills4shub.views;

import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;

@Route("")
public class HomeView extends VerticalLayout {

    public HomeView() {
        setSpacing(false);

        add(new H1("Welcome to Skills4SHub"));
        add(new Paragraph("A platform for discovering and sharing scientific skills."));
        add(new Paragraph("Browse the skills catalog to find experts in various scientific domains."));

        add(new H2("Quick Links"));
        add(new Paragraph(new com.vaadin.flow.component.html.Anchor("skills", "Browse Skills Catalog")));
    }
}

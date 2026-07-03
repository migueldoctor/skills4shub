package ai.sinai.aivioai.skills.hub.skills4shub.core.ui;

import com.vaadin.browserless.SpringBrowserlessTest;

import ai.sinai.aivioai.skills.hub.skills4shub.TestcontainersConfiguration;

import org.junit.jupiter.api.BeforeAll;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import java.util.Locale;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
public abstract class AbstractBrowserlessTest extends SpringBrowserlessTest {

	@BeforeAll
	static void setDefaultLocale() {
		Locale.setDefault(Locale.ENGLISH);
	}

}
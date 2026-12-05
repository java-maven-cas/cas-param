package ph.com.guanzongroup.cas.param.ui;

import java.util.ServiceLoader;
import ph.com.guanzongroup.appdriver.agent.screen.ScreenEntry;
import ph.com.guanzongroup.appdriver.agent.screen.ScreenProvider;
import org.junit.Test;

import static org.junit.Assert.*;

public class ParamScreensTest {

    @Test
    public void providerIsRegistered() {
        boolean found = false;
        for (ScreenProvider p : ServiceLoader.load(ScreenProvider.class)) {
            found |= p instanceof ParamScreens;
        }
        assertTrue(found);
    }

    @Test
    public void screensUseSharedFxml() {
        ParamScreens p = new ParamScreens();
        assertEquals("cas-param", p.getModule());
        assertEquals(32, p.getScreens().size());
        java.util.Set<Object> classes = new java.util.HashSet<>();
        java.util.Set<String> keys = new java.util.HashSet<>();
        for (ScreenEntry e : p.getScreens()) {
            assertTrue(classes.add(e.getControllerClass()));
            assertTrue(keys.addAll(e.getKeys()));
            assertTrue(e.getKeys().get(e.getKeys().size() - 1).startsWith("ph.com.guanzongroup.integsys.views."));
            assertFalse(e.getActions().isEmpty());
        }
        assertNotNull(ParamScreens.class.getResource(ParamScreens.FXML));
    }

    @Test
    public void numbersFormat() {
        assertEquals("1,234.50", ParamScreen.formatNumber("1234.5", false));
        assertEquals("30", ParamScreen.formatNumber("30", true));
        assertEquals("", ParamScreen.formatNumber(" ", false));
        assertEquals("x", ParamScreen.formatNumber("x", false));
    }
}

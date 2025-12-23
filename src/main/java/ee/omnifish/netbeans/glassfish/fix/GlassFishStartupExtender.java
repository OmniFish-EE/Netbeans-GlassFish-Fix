package ee.omnifish.netbeans.glassfish.fix;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.List;
import java.util.logging.Logger;
import java.util.logging.Level;

import org.netbeans.api.extexecution.startup.StartupExtender;
import org.netbeans.api.server.ServerInstance;
import org.netbeans.spi.extexecution.startup.StartupExtenderImplementation;
import org.openide.util.Lookup;

@StartupExtenderImplementation.Registration(
    displayName = "GlassFish 7.1 Fix",
    startMode = {StartupExtender.StartMode.NORMAL, StartupExtender.StartMode.DEBUG},
    position = 1000
)
public class GlassFishStartupExtender implements StartupExtenderImplementation {

    private static final Logger LOG = Logger.getLogger(GlassFishStartupExtender.class.getName());

    @Override
    public List<String> getArguments(Lookup context, StartupExtender.StartMode mode) {
        LOG.log(Level.INFO, "GlassFish StartupExtender called with mode: {0}", mode);
        LOG.log(Level.INFO, "Context contains: {0}", context.lookupAll(Object.class));

        // Look for ServerInstance in the context
        ServerInstance serverInstance = context.lookup(ServerInstance.class);
        if (serverInstance == null) {
            LOG.log(Level.INFO, "No ServerInstance found in context");
            return Collections.emptyList();
        }
        
        // Check if this is a GlassFish server
        String serverName = serverInstance.getServerDisplayName();
        LOG.log(Level.INFO, "Server display name: {0}", serverName);
        
        if (!serverName.toLowerCase().contains("glassfish")) {
            LOG.log(Level.INFO, "Not a GlassFish server, skipping");
            return Collections.emptyList();
        }
        
        // Get GlassFish installation directory from server properties
        String glassfishHome = getGlassFishHome(serverInstance);
        if (glassfishHome == null) {
            LOG.log(Level.INFO, "Could not determine GlassFish home directory");
            return Collections.emptyList();
        }
        
        LOG.log(Level.INFO, "GlassFish home: {0}", glassfishHome);
        
        // Add your GlassFish-specific JVM arguments here
        List<String> args = List.of("--module-path", glassfishHome + "/lib/bootstrap",
                "--add-modules", "ALL-MODULE-PATH");
        LOG.log(Level.INFO, "Returning arguments: {0}", args);
        return args;
    }
    
    private String getGlassFishHome(ServerInstance serverInstance) {
        try {
            Object glassfishInstance = serverInstance.getLookup().lookup(Object.class);
            if (glassfishInstance == null) {
                return null;
            }
            
            // Try getGlassfishRoot() method
            Method getGlassfishRoot = glassfishInstance.getClass().getMethod("getGlassfishRoot");
            Object result = getGlassfishRoot.invoke(glassfishInstance);
            return result != null ? result.toString() : null;
            
        } catch (Exception e) {
            LOG.log(Level.WARNING, "Failed to get GlassFish root via reflection", e);
            return null;
        }
    }
}

// WebLauncher: starts Tomcat 11 from IntelliJ (replaces Eclipse's "Run on Server").
// Right-click -> Run 'WebLauncher.main()', then open http://localhost:8080/shopapp/shop
// Stop it with the red square button in IntelliJ.
//
// NOT part of the lesson design. Servlets still have no main(): this main() only STARTS
// Tomcat; after that Tomcat calls the Servlets' doGet/doPost, exactly like in Eclipse.
package server;

import java.io.File;

import org.apache.catalina.Context;
import org.apache.catalina.WebResourceRoot;
import org.apache.catalina.startup.Tomcat;
import org.apache.catalina.webresources.DirResourceSet;
import org.apache.catalina.webresources.StandardRoot;

public class WebLauncher {

    private static final int PORT = 8080;
    private static final String CONTEXT_PATH = "/shopapp"; // = the Eclipse project name in the URL

    public static void main(String[] args) throws Exception {
        Tomcat tomcat = new Tomcat();
        tomcat.setPort(PORT);
        tomcat.setBaseDir(new File("target/tomcat").getAbsolutePath()); // Tomcat's work files
        tomcat.getConnector(); // creates the HTTP connector on PORT

        // src/main/webapp = the web folder: css/style.css and WEB-INF/*.jsp
        File webappDir = new File("src/main/webapp");
        Context context = tomcat.addWebapp(CONTEXT_PATH, webappDir.getAbsolutePath());

        // Show our compiled classes to Tomcat as WEB-INF/classes so it finds the @WebServlet classes.
        // (The jars don't need WEB-INF/lib here: Maven already puts them on the classpath.)
        WebResourceRoot resources = new StandardRoot(context);
        resources.addPreResources(new DirResourceSet(resources, "/WEB-INF/classes",
                new File("target/classes").getAbsolutePath(), "/"));
        context.setResources(resources);

        tomcat.start();
        System.out.println("Shop : http://localhost:" + PORT + CONTEXT_PATH + "/shop");
        System.out.println("Admin: http://localhost:" + PORT + CONTEXT_PATH + "/login  (admin / admin)");
        tomcat.getServer().await(); // keep running until you stop it
    }
}

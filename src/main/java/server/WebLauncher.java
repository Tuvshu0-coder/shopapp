// I used IntelliJ IDEA instead of Eclipse.
// This file is only needed to start Tomcat from IntelliJ IDEA. It is not part of the
// assignment, so please ignore it when running the project in Eclipse.
package server;

import java.io.File;

import org.apache.catalina.Context;
import org.apache.catalina.WebResourceRoot;
import org.apache.catalina.startup.Tomcat;
import org.apache.catalina.webresources.DirResourceSet;
import org.apache.catalina.webresources.StandardRoot;

public class WebLauncher {

    private static final int PORT = 8080;
    private static final String CONTEXT_PATH = "/shopapp";

    public static void main(String[] args) throws Exception {
        Tomcat tomcat = new Tomcat();
        tomcat.setPort(PORT);
        tomcat.setBaseDir(new File("target/tomcat").getAbsolutePath());
        tomcat.getConnector();

        File webappDir = new File("src/main/webapp");
        Context context = tomcat.addWebapp(CONTEXT_PATH, webappDir.getAbsolutePath());

        WebResourceRoot resources = new StandardRoot(context);
        resources.addPreResources(new DirResourceSet(resources, "/WEB-INF/classes",
                new File("target/classes").getAbsolutePath(), "/"));
        context.setResources(resources);

        tomcat.start();
        System.out.println("Shop : http://localhost:" + PORT + CONTEXT_PATH + "/shop");
        System.out.println("Admin: http://localhost:" + PORT + CONTEXT_PATH + "/login  (admin / admin)");
        tomcat.getServer().await();
    }
}

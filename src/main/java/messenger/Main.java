package messenger;

import messenger.servlet.MessageServlet;
import messenger.servlet.UserServlet;
import org.apache.catalina.Context;
import org.apache.catalina.startup.Tomcat;
import java.io.File;

public class Main {
    public static void main(String[] args) throws Exception {
        Tomcat tomcat = new Tomcat();
        tomcat.setPort(8080);
        tomcat.getConnector();

        String docBase = new File("src/main/webapp/").getAbsolutePath();
        Context context = tomcat.addContext("", docBase);

        // Serve HTML files
        Tomcat.addServlet(context, "default", "org.apache.catalina.servlets.DefaultServlet");
        context.addServletMappingDecoded("/", "default");

        // Register Servlets manually
        Tomcat.addServlet(context, "userServlet", new UserServlet());
        context.addServletMappingDecoded("/user", "userServlet");

        Tomcat.addServlet(context, "messageServlet", new MessageServlet());
        context.addServletMappingDecoded("/message", "messageServlet");

        System.out.println("🚀 Messenger Server Started on http://localhost:8080/index.html");
        tomcat.start();
        tomcat.getServer().await();
    }
}

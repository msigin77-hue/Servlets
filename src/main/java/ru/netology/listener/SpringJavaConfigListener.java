package ru.netology.listener;

import ru.netology.config.AppConfig;
import ru.netology.servlet.MainServlet;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.context.support.AnnotationConfigWebApplicationContext;

import javax.servlet.ServletContext;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletRegistration;
import javax.servlet.annotation.WebListener;

@WebListener
public class SpringJavaConfigListener implements javax.servlet.ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        ServletContext servletContext = sce.getServletContext();

        // Создаём Spring контекст
        AnnotationConfigWebApplicationContext context = new AnnotationConfigWebApplicationContext();
        context.register(AppConfig.class);
        context.refresh();

        // Получаем сервлет из контекста и регистрируем его
        MainServlet mainServlet = context.getBean(MainServlet.class);

        ServletRegistration.Dynamic registration = servletContext.addServlet("mainServlet", mainServlet);
        registration.setLoadOnStartup(1);
        registration.addMapping("/");

        // Сохраняем контекст в атрибуты сервлета
        servletContext.setAttribute(WebApplicationContext.ROOT_WEB_APPLICATION_CONTEXT_ATTRIBUTE, context);
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        // Cleanup
        ServletContext servletContext = sce.getServletContext();
        WebApplicationContext context = (WebApplicationContext) servletContext
                .getAttribute(WebApplicationContext.ROOT_WEB_APPLICATION_CONTEXT_ATTRIBUTE);
        if (context instanceof AnnotationConfigWebApplicationContext) {
            ((AnnotationConfigWebApplicationContext) context).close();
        }
    }
}
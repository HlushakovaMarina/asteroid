package by.hlushakova.asteroid.config;

import jakarta.servlet.Servlet;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class H2ConsoleConfig {
    
    @Bean
    @SuppressWarnings("unchecked")
    public ServletRegistrationBean<?> h2ConsoleServletRegistration() {
        try {
            Class<? extends Servlet> servletClass = (Class<? extends Servlet>) 
                Class.forName("org.h2.server.web.JakartaWebServlet");
            Servlet servlet = servletClass.getDeclaredConstructor().newInstance();
            ServletRegistrationBean<Servlet> registration = 
                new ServletRegistrationBean<>(servlet, "/h2-console/*");
            registration.setName("H2Console");
            return registration;
        } catch (Exception e) {
            try {
                Class<? extends Servlet> servletClass = (Class<? extends Servlet>) 
                    Class.forName("org.h2.server.web.WebServlet");
                Servlet servlet = servletClass.getDeclaredConstructor().newInstance();
                ServletRegistrationBean<Servlet> registration = 
                    new ServletRegistrationBean<>(servlet, "/h2-console/*");
                registration.setName("H2Console");
                return registration;
            } catch (Exception ex) {
                throw new RuntimeException("Не удалось загрузить H2 консоль", ex);
            }
        }
    }
}


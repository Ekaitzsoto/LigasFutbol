package es.ligasfutbol.config;

import java.util.List;

import org.apache.tomcat.util.descriptor.web.JspConfigDescriptorImpl;
import org.apache.tomcat.util.descriptor.web.JspPropertyGroup;
import org.apache.tomcat.util.descriptor.web.JspPropertyGroupDescriptorImpl;
import org.springframework.boot.web.embedded.tomcat.TomcatContextCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
class JspConfig {

    @Bean
    TomcatContextCustomizer configurarPreludioJsp() {
        // El Tomcat embebido configura los JSP sin procesar el descriptor web.xml.
        return contexto -> {
            var grupo = new JspPropertyGroup();
            grupo.addUrlPattern("*.jsp");
            grupo.setPageEncoding("UTF-8");
            grupo.setDefaultContentType("text/html; charset=UTF-8");
            grupo.addIncludePrelude("/WEB-INF/jsp/fragmentos/taglibs.jsp");
            contexto.setJspConfigDescriptor(new JspConfigDescriptorImpl(
                    List.of(new JspPropertyGroupDescriptorImpl(grupo)), List.of()));
        };
    }
}

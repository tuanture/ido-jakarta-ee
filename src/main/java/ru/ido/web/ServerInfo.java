package ru.ido.web;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Named;
import jakarta.inject.Inject;
import jakarta.servlet.ServletContext;

@Named
@RequestScoped
public class ServerInfo {
    @Inject
    private ServletContext context;

    public String getServletVersion() {
        return context.getMajorVersion() + "." + context.getMinorVersion();
    }
}

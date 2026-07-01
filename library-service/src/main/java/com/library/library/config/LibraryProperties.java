package com.library.library.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.clients")
public class LibraryProperties {

    private String usersBaseUrl;
    private String booksBaseUrl;

    public String getUsersBaseUrl() {
        return usersBaseUrl;
    }

    public void setUsersBaseUrl(String usersBaseUrl) {
        this.usersBaseUrl = usersBaseUrl;
    }

    public String getBooksBaseUrl() {
        return booksBaseUrl;
    }

    public void setBooksBaseUrl(String booksBaseUrl) {
        this.booksBaseUrl = booksBaseUrl;
    }
}

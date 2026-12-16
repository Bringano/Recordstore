package se.yrgo.orderservice.client;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** Settings for productservice, read from {@code productservice.*} in application properties. */
@ConfigurationProperties(prefix = "productservice")
public class ProductServiceProperties {
    /** Base URL of productservice, e.g. {@code http://localhost:8083}. */
    private String baseUrl;

    /**
     * Returns the base URL.
     *
     * @return the base URL of productservice
     */
    public String getBaseUrl() {
        return baseUrl;
    }

    /**
     * Sets the base URL. Called by Spring when the properties are read.
     *
     * @param baseUrl the base URL of productservice
     */
    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }
}

package com.primewave.ott.catalog.entity;

public enum ContentStatus {

    /**
     * The content is in draft state and not yet published.
     */
    DRAFT,
    /**
     * The content is published and available to users.
     */
    PUBLISHED,
    /**
     * The content is archived and not available to users.
     */
    ARCHIVED
}
package com.projects.social.mapper;

public interface EntityConverter<E, D> {
    D map(E entity, DTOConverter root);
    boolean supports(Object entity);
}

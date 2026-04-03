package com.projects.social.mapper;

public interface DTOConverter {
    <D> D convert(Object entity);
}

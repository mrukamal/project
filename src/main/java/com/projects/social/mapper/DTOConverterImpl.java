package com.projects.social.mapper;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DTOConverterImpl implements DTOConverter {

    private final List<EntityConverter<?, ?>> converters;

    @Override
    @SuppressWarnings("unchecked")
    public <D> D convert(Object entity) {
        if (entity == null) {
            return null;
        }
        return (D) converters.stream()
                .filter(converter -> converter.supports(entity))
                .findFirst()
                .map(converter -> ((EntityConverter<Object, D>) converter).map(entity, this))
                .orElseThrow(() -> new IllegalArgumentException("No converter found for entity type: " + entity.getClass().getName()));
    }
}

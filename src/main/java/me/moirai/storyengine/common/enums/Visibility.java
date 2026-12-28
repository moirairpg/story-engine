package me.moirai.storyengine.common.enums;

import java.util.Arrays;

import org.apache.commons.lang3.StringUtils;

import es.thalesalv.commons.core.exception.BusinessException;

public enum Visibility {

    PUBLIC,
    PRIVATE;

    public static Visibility fromString(String value) {

        if (StringUtils.isBlank(value)) {
            throw new BusinessException("Visibility cannot be null");
        }

        return Arrays.stream(values())
                .filter(visibility -> visibility.name().equals(value.toUpperCase()))
                .findFirst()
                .orElseThrow(() -> new BusinessException("Invalid visibility"));
    }
}

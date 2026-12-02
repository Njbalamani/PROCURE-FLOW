package com.procureflow.common.validation;

import com.procureflow.common.exception.BadRequestException;
import java.util.Locale;

public final class EnumParser {
  private EnumParser() {}

  public static <E extends Enum<E>> E parse(Class<E> type, String value) {
    if (value == null || value.isBlank()) {
      throw new BadRequestException("Missing " + type.getSimpleName());
    }
    try {
      return Enum.valueOf(type, value.trim().toUpperCase(Locale.ROOT));
    } catch (IllegalArgumentException e) {
      throw new BadRequestException("Invalid " + type.getSimpleName() + ": " + value);
    }
  }
}

/*
 * Copyright (c) 2026 Jonathan Putney
 * SPDX-License-Identifier: Apache-2.0
 */
package dev.jcputney.elearning.parser.input.scorm2004;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import java.io.IOException;

/** Accept the XML Schema numeric boolean spellings on SCORM flags. */
public final class XmlBooleanDeserializer extends JsonDeserializer<Boolean> {

  @Override
  public Boolean deserialize(JsonParser parser, DeserializationContext context)
      throws IOException {
    return switch (parser.getText().trim()) {
      case "0" -> false;
      case "1" -> true;
      default -> context.readValue(parser, Boolean.class);
    };
  }
}

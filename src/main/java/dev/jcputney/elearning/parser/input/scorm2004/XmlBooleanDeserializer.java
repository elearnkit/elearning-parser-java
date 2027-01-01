/*
 * Copyright (c) 2026 Jonathan Putney
 * SPDX-License-Identifier: Apache-2.0
 */
package dev.jcputney.elearning.parser.input.scorm2004;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.deser.ContextualDeserializer;
import java.io.IOException;

/**
 * Accepts XML Schema numeric boolean spellings on SCORM flags. Primitive flags use Jackson's
 * configured null handling, while boxed flags retain null to distinguish omission from false.
 */
public final class XmlBooleanDeserializer extends JsonDeserializer<Boolean>
    implements ContextualDeserializer {

  private final JsonDeserializer<?> primitiveDelegate;

  /** Creates a reader that preserves null for boxed flags. */
  public XmlBooleanDeserializer() {
    this(null);
  }

  private XmlBooleanDeserializer(JsonDeserializer<?> primitiveDelegate) {
    this.primitiveDelegate = primitiveDelegate;
  }

  @Override
  public JsonDeserializer<?> createContextual(DeserializationContext context, BeanProperty property)
      throws JsonMappingException {
    if (property != null && property.getType().hasRawClass(boolean.class)) {
      return new XmlBooleanDeserializer(
          context.findNonContextualValueDeserializer(property.getType()));
    }
    return this;
  }

  @Override
  public Boolean getNullValue(DeserializationContext context) throws JsonMappingException {
    return primitiveDelegate == null ? null : (Boolean) primitiveDelegate.getNullValue(context);
  }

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

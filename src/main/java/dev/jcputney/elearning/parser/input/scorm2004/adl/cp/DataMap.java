/*
 * Copyright (c) 2024-2026 Jonathan Putney
 *
 * Licensed under the Apache License, Version 2.0 (the "License").
 * You may not use this file except in compliance with the License.
 * You may obtain a copy of the License at the project root LICENSE file
 * or at http://www.apache.org/licenses/LICENSE-2.0
 *
 * SPDX-License-Identifier: Apache-2.0
 */
package dev.jcputney.elearning.parser.input.scorm2004.adl.cp;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonView;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import dev.jcputney.elearning.parser.input.scorm2004.FourthEdition;
import dev.jcputney.elearning.parser.input.scorm2004.XmlBooleanDeserializer;
import java.io.Serializable;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

/**
 * Represents the map element, specifying shared data configuration.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonFormat(with = JsonFormat.Feature.ACCEPT_CASE_INSENSITIVE_PROPERTIES)
public final class DataMap implements Serializable {

  /**
   * Target ID URI for shared data mapping.
   */
  @JacksonXmlProperty(localName = "targetID", isAttribute = true)
  @JsonProperty("targetID")
  private String targetID;

  /**
   * Indicates if shared data is readable.
   */
  @JacksonXmlProperty(localName = "readSharedData", isAttribute = true)
  @JsonProperty("readSharedData")
  @JsonDeserialize(using = XmlBooleanDeserializer.class)
  private Boolean readSharedData;

  /**
   * Indicates if shared data is writable.
   */
  @JacksonXmlProperty(localName = "writeSharedData", isAttribute = true)
  @JsonProperty("writeSharedData")
  @JsonDeserialize(using = XmlBooleanDeserializer.class)
  private Boolean writeSharedData;

  /**
   * Default constructor for the DataMap class.
   * <p>
   * This constructor initializes an instance of the DataMap class without setting any properties or
   * performing any actions. It serves as a no-operation (no-op) placeholder for object
   * instantiation.
   */
  public DataMap() {
    // no-op
  }

  /**
   * Retrieves the target ID URI for shared data mapping.
   *
   * @return the target ID as a String
   */
  public String getTargetID() {
    return this.targetID;
  }

  /**
   * Sets the target ID URI for shared data mapping.
   *
   * @param targetID the target ID as a String to be assigned
   */
  public void setTargetID(String targetID) {
    this.targetID = targetID;
  }

  /**
   * Determines whether shared data is readable.
   *
   * @return true if shared data is readable, otherwise false
   */
  public boolean isReadSharedData() {
    return readSharedData == null || readSharedData;
  }

  /**
   * Sets the read access configuration for shared data.
   *
   * @param readSharedData a boolean value where {@code true} enables read access to shared data,
   * and {@code false} disables it
   */
  public void setReadSharedData(boolean readSharedData) {
    this.readSharedData = readSharedData;
  }

  /**
   * Determines whether shared data is writable.
   *
   * @return true if shared data is writable, otherwise false
   */
  public boolean isWriteSharedData() {
    return Boolean.TRUE.equals(writeSharedData);
  }

  /**
   * Configures the write access for shared data.
   *
   * @param writeSharedData a boolean value where {@code true} enables write access to shared data,
   * and {@code false} disables it
   */
  public void setWriteSharedData(boolean writeSharedData) {
    this.writeSharedData = writeSharedData;
  }

  /**
   * Authored permission, or null for an omitted attribute.
   *
   * @return the explicit read flag, or null if omitted
   */
  @JsonView(FourthEdition.class)
  @JsonProperty(access = JsonProperty.Access.READ_ONLY)
  public Boolean getAuthoredReadSharedData() {
    return readSharedData;
  }

  /**
   * Effective fourth-edition permission for this map.
   *
   * @return true if read access is granted or the flag is omitted
   */
  @JsonView(FourthEdition.class)
  @JsonProperty(access = JsonProperty.Access.READ_ONLY)
  public boolean isEffectiveReadSharedData() {
    return isReadSharedData();
  }

  /**
   * Authored permission, or null for an omitted attribute.
   *
   * @return the explicit write flag, or null if omitted
   */
  @JsonView(FourthEdition.class)
  @JsonProperty(access = JsonProperty.Access.READ_ONLY)
  public Boolean getAuthoredWriteSharedData() {
    return writeSharedData;
  }

  /**
   * Effective fourth-edition permission for this map.
   *
   * @return true if write access is granted or the flag is omitted
   */
  @JsonView(FourthEdition.class)
  @JsonProperty(access = JsonProperty.Access.READ_ONLY)
  public boolean isEffectiveWriteSharedData() {
    return writeSharedData == null || writeSharedData;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }

    if (!(o instanceof DataMap dataMap)) {
      return false;
    }

    return new EqualsBuilder()
        .append(isReadSharedData(), dataMap.isReadSharedData())
        .append(isWriteSharedData(), dataMap.isWriteSharedData())
        .append(getTargetID(), dataMap.getTargetID())
        .isEquals();
  }

  @Override
  public int hashCode() {
    return new HashCodeBuilder(17, 37)
        .append(getTargetID())
        .append(isReadSharedData())
        .append(isWriteSharedData())
        .toHashCode();
  }
}

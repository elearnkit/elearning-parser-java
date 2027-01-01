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
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.JsonView;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlText;
import dev.jcputney.elearning.parser.input.common.PercentType;
import dev.jcputney.elearning.parser.input.common.PercentTypeSerializer;
import dev.jcputney.elearning.parser.input.scorm2004.FourthEdition;
import dev.jcputney.elearning.parser.input.scorm2004.XmlBooleanDeserializer;
import dev.jcputney.elearning.parser.input.scorm2004.ims.ss.types.MeasureType;
import dev.jcputney.elearning.parser.input.scorm2004.ims.ss.types.MeasureTypeDeserializer;
import dev.jcputney.elearning.parser.input.scorm2004.ims.ss.types.MeasureTypeSerializer;
import java.io.Serializable;
import java.math.BigDecimal;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

/**
 * Represents the completion threshold element, which specifies the minimum progress required to
 * mark the content as complete. Includes attributes for progress weight and a boolean indicating if
 * completion is by measure.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonFormat(with = JsonFormat.Feature.ACCEPT_CASE_INSENSITIVE_PROPERTIES)
public final class CompletionThreshold implements Serializable {

  /** Minimum progress measure before decimal conversion. */
  private String authoredMinProgressMeasure;
  /** Progress weight with its original decimal precision. */
  private String authoredProgressWeight;
  /** Explicit completion flag before applying the default. */
  private Boolean authoredCompletedByMeasure;
  /** Legacy threshold element text before trimming. */
  private String authoredText;

  /**
   * Defines the minimum progress measure for the content to be marked complete. The value should be
   * between -1.0 and 1.0, representing the fraction of content that must be completed.
   */
  @JacksonXmlProperty(isAttribute = true, localName = "minProgressMeasure")
  @JsonSerialize(using = MeasureTypeSerializer.class)
  @JsonProperty("minProgressMeasure")
  private MeasureType minProgressMeasure = new MeasureType(BigDecimal.ONE);

  /**
   * Specifies the relative weight of this content item towards overall progress. The value is
   * between 0.0 and 1.0, where 1.0 indicates the full weight.
   */
  @JacksonXmlProperty(isAttribute = true, localName = "progressWeight")
  @JsonSerialize(using = PercentTypeSerializer.class)
  @JsonProperty("progressWeight")
  private PercentType progressWeight = new PercentType(BigDecimal.ONE);

  /**
   * Indicates whether a measure determines completion. If true, completion is based on achieving
   * the minimum progress measure defined.
   */
  @JacksonXmlProperty(isAttribute = true, localName = "completedByMeasure")
  @JsonProperty("completedByMeasure")
  @JsonDeserialize(using = XmlBooleanDeserializer.class)
  private Boolean completedByMeasure = false;

  /**
   * Constructs a `CompletionThreshold` object with the specified parameters.
   *
   * @param minProgressMeasure the minimum progress measure for the completion threshold,
   * represented as a {@code MeasureType} instance.
   * @param progressWeight the progress weight, represented as a {@code PercentType}. This value is
   * a percentage between 0 and 1 inclusive.
   * @param completedByMeasure a {@code Boolean} value indicating whether the completion is
   * determined by the measure. Set to {@code true} if completion is based on the measure, otherwise
   * {@code false}.
   */
  public CompletionThreshold(MeasureType minProgressMeasure, PercentType progressWeight,
      Boolean completedByMeasure) {
    this.minProgressMeasure = minProgressMeasure;
    this.progressWeight = progressWeight;
    this.completedByMeasure = completedByMeasure;
  }

  /**
   * Default constructor for the CompletionThreshold class.
   * <p>
   * This no-argument constructor initializes a default instance of the CompletionThreshold class
   * without setting any fields or performing any specific operations. It serves as a placeholder
   * for creating CompletionThreshold objects.
   */
  public CompletionThreshold() {
    // no-op
  }

  // Earlier editions express the threshold as decimal element text. An explicit
  // threshold enables measure-based completion, with the default progress weight.
  @JacksonXmlText
  private void setTextThreshold(String text) {
    if (text == null || text.isBlank()) {
      return;
    }
    authoredText = text;
    // Attribute declarations take precedence over the legacy scalar form.
    if (authoredCompletedByMeasure != null || authoredMinProgressMeasure != null
        || authoredProgressWeight != null) {
      return;
    }
    String decimal = text.trim();
    if (!decimal.matches("[+-]?(?:[0-9]+(?:[.][0-9]*)?|[.][0-9]+)")) {
      throw new IllegalArgumentException("Expected a decimal completion threshold");
    }
    minProgressMeasure = new MeasureType(PercentType.parse(decimal).value());
    completedByMeasure = true;
  }

  /**
   * Retrieves the minimum progress measure for the completion threshold.
   *
   * @return the minimum progress measure as a {@code MeasureType} instance.
   */
  public MeasureType getMinProgressMeasure() {
    return this.minProgressMeasure;
  }

  /**
   * Sets the minimum progress measure for the completion threshold. If the provided measure is
   * null, the method does nothing.
   *
   * @param minProgressMeasure the minimum progress measure to be set, represented as a
   * {@code MeasureType}
   */
  @JsonIgnore
  public void setMinProgressMeasure(MeasureType minProgressMeasure) {
    if (minProgressMeasure == null) {
      return;
    }
    authoredMinProgressMeasure = null;
    this.minProgressMeasure = minProgressMeasure;
  }

  /**
   * Retrieves the progress weight associated with the completion threshold.
   *
   * @return the progress weight as a {@code PercentType} instance, representing a percentage value
   * between 0 and 1 inclusive, or null if cleared.
   */
  public PercentType getProgressWeight() {
    return this.progressWeight;
  }

  /**
   * Sets the progress weight for the completion threshold. The progress weight is represented as a
   * percentage value between 0 and 1, inclusive.
   *
   * @param progressWeight the new weight, or null to clear it
   */
  @JsonIgnore
  public void setProgressWeight(PercentType progressWeight) {
    authoredProgressWeight = null;
    this.progressWeight = progressWeight;
  }

  /**
   * Retrieves the value indicating whether completion is determined by the measure.
   *
   * @return a {@code Boolean} value representing whether completion is based on the measure;
   * returns {@code true} if completion is determined by the measure, otherwise {@code false}.
   */
  public Boolean getCompletedByMeasure() {
    return this.completedByMeasure;
  }

  /**
   * Sets the value indicating whether completion is determined by the measure.
   *
   * @param completedByMeasure a {@code Boolean} value that specifies whether completion is based on
   * the measure. Pass {@code true} if completion should depend on the measure, otherwise
   * {@code false}.
   */
  public void setCompletedByMeasure(Boolean completedByMeasure) {
    authoredCompletedByMeasure = completedByMeasure;
    this.completedByMeasure = completedByMeasure;
  }

  /**
   * Returns the minimum progress measure before decimal conversion.
   *
   * @return the original text, or null if unavailable
   */
  @JsonView(FourthEdition.class)
  @JsonProperty(access = JsonProperty.Access.READ_ONLY)
  public String getAuthoredMinProgressMeasure() {
    return authoredMinProgressMeasure;
  }

  @JsonSetter("minProgressMeasure")
  private void readMinProgressMeasure(String text) {
    setMinProgressMeasure(MeasureTypeDeserializer.parse(text));
    authoredMinProgressMeasure = text;
  }

  /**
   * Returns the progress weight with its original decimal precision.
   *
   * @return the original text, or null if unavailable
   */
  @JsonView(FourthEdition.class)
  @JsonProperty(access = JsonProperty.Access.READ_ONLY)
  public String getAuthoredProgressWeight() {
    return authoredProgressWeight;
  }

  @JsonSetter("progressWeight")
  private void readProgressWeight(String text) {
    setProgressWeight(text == null ? null : PercentType.parse(text));
    authoredProgressWeight = text;
  }

  /**
   * Returns the explicit completion flag before applying the default.
   *
   * @return the declared flag, or null if omitted
   */
  @JsonView(FourthEdition.class)
  @JsonProperty(access = JsonProperty.Access.READ_ONLY)
  public Boolean getAuthoredCompletedByMeasure() {
    return authoredCompletedByMeasure;
  }

  /**
   * Returns the legacy threshold element text before trimming.
   *
   * @return the original text, or null if unavailable
   */
  @JsonView(FourthEdition.class)
  @JsonProperty(access = JsonProperty.Access.READ_ONLY)
  public String getAuthoredText() {
    return authoredText;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }

    if (!(o instanceof CompletionThreshold that)) {
      return false;
    }

    return new EqualsBuilder()
        .append(getMinProgressMeasure(),
            that.getMinProgressMeasure())
        .append(getProgressWeight(), that.getProgressWeight())
        .append(getCompletedByMeasure(), that.getCompletedByMeasure())
        .isEquals();
  }

  @Override
  public int hashCode() {
    return new HashCodeBuilder(17, 37)
        .append(getMinProgressMeasure())
        .append(getProgressWeight())
        .append(getCompletedByMeasure())
        .toHashCode();
  }
}

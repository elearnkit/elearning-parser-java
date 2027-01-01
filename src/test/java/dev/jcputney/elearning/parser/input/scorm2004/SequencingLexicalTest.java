/*
 * Copyright (c) 2026 Jonathan Putney
 * SPDX-License-Identifier: Apache-2.0
 */
package dev.jcputney.elearning.parser.input.scorm2004;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import dev.jcputney.elearning.parser.input.scorm2004.adl.sequencing.ConstrainChoiceConsiderations;
import dev.jcputney.elearning.parser.input.scorm2004.adl.sequencing.RollupConsiderations;
import dev.jcputney.elearning.parser.input.scorm2004.ims.ss.random.RandomizationControls;
import dev.jcputney.elearning.parser.input.scorm2004.ims.ss.rollup.RollupRule;
import dev.jcputney.elearning.parser.input.scorm2004.ims.ss.rollup.RollupRules;
import dev.jcputney.elearning.parser.input.scorm2004.ims.ss.sequencing.ControlMode;
import dev.jcputney.elearning.parser.input.scorm2004.ims.ss.sequencing.DeliveryControls;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

class SequencingLexicalTest {

  private final XmlMapper xml = new XmlMapper();
  private final ObjectMapper json = new ObjectMapper();

  static Stream<Arguments> flags() {
    return Stream.of(
        Arguments.of(ControlMode.class, "choice", true),
        Arguments.of(ControlMode.class, "choiceExit", true),
        Arguments.of(ControlMode.class, "flow", false),
        Arguments.of(ControlMode.class, "forwardOnly", false),
        Arguments.of(ControlMode.class, "useCurrentAttemptObjectiveInfo", true),
        Arguments.of(ControlMode.class, "useCurrentAttemptProgressInfo", true),
        Arguments.of(DeliveryControls.class, "tracked", true),
        Arguments.of(DeliveryControls.class, "completionSetByContent", false),
        Arguments.of(DeliveryControls.class, "objectiveSetByContent", false),
        Arguments.of(ConstrainChoiceConsiderations.class, "constrainChoice", false),
        Arguments.of(ConstrainChoiceConsiderations.class, "preventActivation", false),
        Arguments.of(RollupConsiderations.class, "measureSatisfactionIfActive", true),
        Arguments.of(RollupRules.class, "rollupObjectiveSatisfied", true),
        Arguments.of(RollupRules.class, "rollupProgressCompletion", true),
        Arguments.of(RandomizationControls.class, "reorderChildren", false));
  }

  @ParameterizedTest
  @MethodSource("flags")
  void booleanLexemesAndDefaults(Class<?> type, String field, boolean fallback) throws Exception {
    var defaults = json.valueToTree(xml.readValue("<group/>", type));
    assertEquals(fallback, defaults.required(field).booleanValue());
    for (String value : List.of("0", "1", "false", "true", " 1 ", " 0 ")) {
      var model = xml.readValue("<group " + field + "='" + value + "'/>", type);
      boolean expected = value.trim().equals("1") || value.equals("true");
      assertEquals(json.valueToTree(expected), json.valueToTree(model).required(field), value);
    }
    for (String invalid : List.of("2", "-1", "yes", "1.0", "0 1")) {
      assertThrows(JsonProcessingException.class,
          () -> xml.readValue("<group " + field + "='" + invalid + "'/>", type), invalid);
    }
  }

  @Test
  void trimOnlyTheNumericInput() throws Exception {
    var rule = xml.readValue(
        "<rollupRule minimumPercent='&#x9; 0.50000 &#xA;'/>", RollupRule.class);
    assertEquals("\t 0.50000 \n", rule.getAuthoredMinimumPercent());
    assertEquals(new BigDecimal("0.50000"), rule.getMinimumPercent().value());
    assertEquals("0.50000", json.valueToTree(rule).required("minimumPercent").textValue());
  }

  @ParameterizedTest
  @ValueSource(strings = {" -0.00001 ", " 1.0000000000000001 ", " 0. 5 ", " ", "no", "NaN"})
  void rejectInvalidPercentages(String input) {
    assertThrows(JsonProcessingException.class,
        () -> xml.readValue("<rollupRule minimumPercent='" + input + "'/>", RollupRule.class));
  }
}

/*
 * Copyright (c) 2026 Jonathan Putney
 * SPDX-License-Identifier: Apache-2.0
 */
package dev.jcputney.elearning.parser.input.scorm2004;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import dev.jcputney.elearning.parser.impl.access.LocalFileAccess;
import dev.jcputney.elearning.parser.impl.factory.DefaultModuleParserFactory;
import dev.jcputney.elearning.parser.input.scorm2004.adl.cp.CompletionThreshold;
import dev.jcputney.elearning.parser.input.scorm2004.adl.cp.DataMap;
import dev.jcputney.elearning.parser.input.scorm2004.ims.ss.rollup.RollupConditions;
import dev.jcputney.elearning.parser.input.scorm2004.ims.ss.sequencing.ControlMode;
import dev.jcputney.elearning.parser.input.scorm2004.ims.ss.sequencing.LimitConditions;
import dev.jcputney.elearning.parser.input.scorm2004.ims.ss.sequencing.RuleConditions;
import dev.jcputney.elearning.parser.input.scorm2004.ims.ss.types.ConditionCombinationType;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.Test;

class FourthEditionTest {

  private final XmlMapper xml = new XmlMapper();

  @Test
  void nullMeasureLeavesAuthoredAndEffectiveValuesIntact() throws Exception {
    var threshold = xml.readValue("<completionThreshold minProgressMeasure='0.5000'/>",
        CompletionThreshold.class);
    var measure = threshold.getMinProgressMeasure();
    threshold.setMinProgressMeasure(null);
    assertEquals(measure, threshold.getMinProgressMeasure());
    assertEquals("0.5000", threshold.getAuthoredMinProgressMeasure());
    threshold.setMinProgressMeasure(measure);
    assertNull(threshold.getAuthoredMinProgressMeasure());
  }

  @Test
  void nullProgressWeightRoundTripsThroughJson() throws Exception {
    var json = new ObjectMapper();
    var threshold = new CompletionThreshold();
    threshold.setProgressWeight(null);
    var restored = json.readValue(json.writeValueAsString(threshold), CompletionThreshold.class);
    assertNull(restored.getProgressWeight());
    assertNull(restored.getAuthoredProgressWeight());
  }

  @Test
  void explicitNullUsesPrimitiveDefaultAndPreservesBoxedNull() throws Exception {
    var json = new ObjectMapper();
    assertTrue(json.readValue("{}", ControlMode.class).isChoice());
    assertEquals(json.readValue("{\"choice\":false}", ControlMode.class),
        json.readValue("{\"choice\":null}", ControlMode.class));
    var threshold = json.readValue("{\"completedByMeasure\":null}", CompletionThreshold.class);
    assertNull(threshold.getCompletedByMeasure());
    assertNull(threshold.getAuthoredCompletedByMeasure());
  }

  @Test
  void mappedPermissionsKeepOmissionSeparateFromDenial() throws Exception {
    var omitted = xml.readValue("<map targetID='a'/>", DataMap.class);
    assertNull(omitted.getAuthoredWriteSharedData());
    assertTrue(omitted.isEffectiveWriteSharedData());
    assertFalse(omitted.isWriteSharedData());
    var denied = xml.readValue(
        "<map targetID='b' readSharedData='1' writeSharedData='0'/>", DataMap.class);
    assertTrue(denied.getAuthoredReadSharedData());
    assertFalse(denied.getAuthoredWriteSharedData());
    assertFalse(denied.isEffectiveWriteSharedData());
    var json = new ObjectMapper();
    assertFalse(json.writerWithView(Object.class).writeValueAsString(denied)
        .contains("authoredWriteSharedData"));
    assertTrue(json.writerWithView(FourthEdition.class).writeValueAsString(denied)
        .contains("\"authoredWriteSharedData\":false"));
  }

  @Test
  void ruleFamiliesHaveSeparateDefaults() throws Exception {
    var rules = xml.readValue("<ruleConditions/>", RuleConditions.class);
    var rollup = xml.readValue("<rollupConditions/>", RollupConditions.class);
    assertNull(rules.getAuthoredConditionCombination());
    assertNull(rollup.getAuthoredConditionCombination());
    assertEquals(ConditionCombinationType.ALL, rules.getEffectiveConditionCombination());
    assertEquals("any", rollup.getEffectiveConditionCombination());
    rules.setConditionCombination(ConditionCombinationType.ANY);
    assertEquals(ConditionCombinationType.ANY, rules.getEffectiveConditionCombination());
  }

  @Test
  void changingLegacyDurationClearsStaleSourceText() throws Exception {
    var limits = xml.readValue(
        "<limitConditions attemptAbsoluteDurationLimit='P5Y6M4DT12H30M58.55S'/>",
        LimitConditions.class);
    assertEquals("P5Y6M4DT12H30M58.55S", limits.getAuthoredAttemptAbsoluteDurationLimit());
    assertEquals(Duration.ofMillis(45058550), limits.getAttemptAbsoluteDurationLimit());
    assertNull(limits.getAuthoredActivityAbsoluteDurationLimit());
    limits.setAttemptAbsoluteDurationLimit(Duration.ZERO);
    assertNull(limits.getAuthoredAttemptAbsoluteDurationLimit());
  }

  @Test
  void parserRetainsSourceBeforeProjection(@TempDir Path root) throws Exception {
    Files.writeString(root.resolve("imsmanifest.xml"), """
        <manifest identifier="m" xmlns="http://www.imsglobal.org/xsd/imscp_v1p1"
            xmlns:imsss="http://www.imsglobal.org/xsd/imsss"
            xmlns:adlseq="http://www.adlnet.org/xsd/adlseq_v1p3"
            xmlns:adlcp="http://www.adlnet.org/xsd/adlcp_v1p3">
          <metadata><schemaversion>2004 4th Edition</schemaversion></metadata>
          <organizations default="o"><organization identifier="o"><title>Demo</title>
            <item identifier="a" identifierref="r">
              <adlcp:completionThreshold completedByMeasure="0" minProgressMeasure="0.50001"
                  progressWeight="0.5000">0.9</adlcp:completionThreshold>
              <imsss:sequencing IDRef="s">
                <imsss:sequencingRules/>
                <imsss:objectives><imsss:primaryObjective objectiveID="p">
                  <imsss:minNormalizedMeasure>-0.50000000000000001</imsss:minNormalizedMeasure>
                  <imsss:mapInfo targetObjectiveID="urn:a%20b" readSatisfiedStatus="0"/>
                </imsss:primaryObjective></imsss:objectives>
                <adlseq:objectives><adlseq:objective objectiveID="p">
                  <adlseq:mapInfo targetObjectiveID="urn:a%09b" writeRawScore="1"/>
                </adlseq:objective></adlseq:objectives>
              </imsss:sequencing>
            </item>
          </organization></organizations>
          <resources><resource identifier="r" type="webcontent" href="start.html" adlcp:scormType="sco"/></resources>
          <imsss:sequencingCollection><imsss:sequencing ID="s">
            <imsss:rollupRules objectiveMeasureWeight="0.50000000000000001"/>
          </imsss:sequencing></imsss:sequencingCollection>
        </manifest>
        """);
    var result = new DefaultModuleParserFactory(new LocalFileAccess(root.toString()))
        .getParser().parseAndValidate();
    var manifest = (Scorm2004Manifest) result.metadata().getManifest();
    var item = manifest.getOrganizations().getOrganizationList().get(0).getItems().get(0);
    var threshold = item.getCompletionThreshold();
    assertFalse(threshold.getAuthoredCompletedByMeasure());
    assertFalse(threshold.getCompletedByMeasure());
    assertEquals("0.50001", threshold.getAuthoredMinProgressMeasure());
    assertEquals("0.5000", threshold.getAuthoredProgressWeight());
    assertEquals("0.9", threshold.getAuthoredText());
    var sequence = item.getSequencing();
    assertNull(sequence.getRollupRules());
    assertNotNull(sequence.getSequencingRules());
    var definition = manifest.getSequencingCollection().getSequencingList().get(0);
    assertEquals("0.50000000000000001",
        definition.getRollupRules().getAuthoredObjectiveMeasureWeight());
    var primary = sequence.getObjectives().getPrimaryObjective();
    assertEquals("-0.50000000000000001", primary.getAuthoredMinNormalizedMeasure());
    var base = primary.getMapInfo().get(0);
    var adl = sequence.getAdlObjectives().getObjectiveList().get(0).getMapInfoList().get(0);
    assertFalse(base.isReadSatisfiedStatus());
    assertTrue(adl.isWriteRawScore());
    assertEquals("urn:a%20b", base.getAuthoredTargetObjectiveID());
    assertEquals("urn:a%09b", adl.getAuthoredTargetObjectiveID());
  }
}

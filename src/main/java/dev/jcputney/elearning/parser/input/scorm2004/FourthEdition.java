/*
 * Copyright (c) 2026 Jonathan Putney
 * SPDX-License-Identifier: Apache-2.0
 */
package dev.jcputney.elearning.parser.input.scorm2004;

import dev.jcputney.elearning.parser.enums.ModuleEditionType;

/** Jackson view for authored attributes and fourth-edition effective values. */
public interface FourthEdition {

  /** Include the new fields only for a recognized fourth-edition result. */
  static Class<?> viewFor(ModuleEditionType edition) {
    return edition == ModuleEditionType.SCORM_2004_4TH_EDITION
        ? FourthEdition.class : Object.class;
  }
}

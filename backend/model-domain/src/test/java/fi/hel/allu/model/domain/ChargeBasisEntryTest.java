package fi.hel.allu.model.domain;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import fi.hel.allu.common.domain.types.ChargeBasisUnit;
import fi.hel.allu.common.types.ChargeBasisType;

public class ChargeBasisEntryTest {

  private ChargeBasisEntry entry(String text, String[] explanation) {
    return new ChargeBasisEntry("tag", null, false, ChargeBasisType.AREA_USAGE_FEE, ChargeBasisUnit.DAY,
        1.0, text, explanation, 100, 100);
  }

  @Test
  public void shouldMatchWhenOnlyAreaRentalApplicationIdVersionSuffixDiffersInText() {
    ChargeBasisEntry first = entry("Aluevuokraus AL2600354", null);
    ChargeBasisEntry second = entry("Aluevuokraus AL2600354-1", null);

    assertTrue(first.equalDescriptiveContent(second));
    assertTrue(first.equalContent(second));
  }

  @Test
  public void shouldMatchWhenOnlyAreaRentalApplicationIdVersionSuffixDiffersInExplanationAcrossGenerations() {
    ChargeBasisEntry first = entry("text", new String[] { "Aluevuokraus AL2600354-1" });
    ChargeBasisEntry second = entry("text", new String[] { "Aluevuokraus AL2600354-2" });

    assertTrue(first.equalDescriptiveContent(second));
    assertTrue(first.equalContent(second));
  }

  @Test
  public void shouldNotMatchWhenTextDiffersForUnrelatedReason() {
    ChargeBasisEntry first = entry("Aluevuokraus AL2600354, hinta 10 e", null);
    ChargeBasisEntry second = entry("Aluevuokraus AL2600354, hinta 20 e", null);

    assertFalse(first.equalDescriptiveContent(second));
  }

  @Test
  public void shouldNotAffectComparisonOfNonAreaRentalValueEndingInDashNumber() {
    ChargeBasisEntry first = entry("Johtoselvitys JS2600354-1", null);
    ChargeBasisEntry second = entry("Johtoselvitys JS2600354-2", null);

    assertFalse(first.equalDescriptiveContent(second));
  }
}

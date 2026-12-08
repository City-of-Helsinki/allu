package fi.hel.allu.model.controller;

import java.time.ZonedDateTime;

import fi.hel.allu.common.domain.ApplicationDateReport;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import fi.hel.allu.common.domain.types.*;
import fi.hel.allu.model.ModelApplication;
import fi.hel.allu.model.domain.*;
import fi.hel.allu.model.domain.user.User;
import fi.hel.allu.model.testUtils.TestCommon;
import fi.hel.allu.model.testUtils.WebTestCommon;

import static org.junit.Assert.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@RunWith(SpringJUnit4ClassRunner.class)
@SpringBootTest(classes = ModelApplication.class)
@WebAppConfiguration
@Transactional
public class DateReportingControllerTest {

  private User testUser;

  @Autowired
  WebTestCommon wtc;

  @Autowired
  TestCommon testCommon;

  @Before
  public void setup() throws Exception {
    wtc.setupNoDelete();
    testUser = testCommon.insertUser("testUser");
  }

  // Helper to insert an application. Returns the result application.
  private Application insertApplication(Application appIn) throws Exception {
    Integer userId = testCommon.insertUser("dummyUser" + System.currentTimeMillis()).getId();
    ControllerHelper.addDummyCustomer(wtc, appIn, userId, testCommon.getCountryIdOfFinland());
    ResultActions resultActions = wtc.perform(post("/applications?userId=" + testUser.getId()), appIn).andExpect(status().isOk());
    return wtc.parseObjectFromResult(resultActions, Application.class);
  }

  @Test
  public void testWorkCompletedReportedTagWhenReportingCustomerWorkFinished() throws Exception {
    Application appInResult = insertApplication(testCommon.dummyExcavationAnnouncementApplication("Test Application", "Owner"));

    ApplicationDateReport dateReport = new ApplicationDateReport();
    dateReport.setReportingDate(ZonedDateTime.now());
    dateReport.setReportedDate(ZonedDateTime.now());
    ResultActions resultActions = wtc.perform(put(String.format("/applications/%d/customerworkfinished?userId=" + testUser.getId(), appInResult.getId())), dateReport)
      .andExpect(status().isOk());
    Application updateResult = wtc.parseObjectFromResult(resultActions, Application.class);
    assertEquals(1, updateResult.getApplicationTags().stream().filter(tag -> tag.getType() == ApplicationTagType.WORK_COMPLETED_REPORTED).count());
  }
}

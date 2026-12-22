/*
 * Testerra
 *
 * (C) 2022, Clemens Große, T-Systems Multimedia Solutions GmbH, Deutsche Telekom AG
 *
 * Deutsche Telekom AG and all other contributors /
 * copyright owners license this file to you under the Apache
 * License, Version 2.0 (the "License"); you may not use this
 * file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the License is distributed on an
 * "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
 * KIND, either express or implied.  See the License for the
 * specific language governing permissions and limitations
 * under the License.
 */

package io.testerra.report.test.pages;

import eu.tsystems.mms.tic.testframework.pageobjects.Check;
import eu.tsystems.mms.tic.testframework.pageobjects.PreparedLocator;
import eu.tsystems.mms.tic.testframework.pageobjects.UiElement;
import eu.tsystems.mms.tic.testframework.pageobjects.UiElementList;
import eu.tsystems.mms.tic.testframework.report.Status;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;

import java.util.List;
import java.util.stream.Collectors;

public abstract class AbstractReportPage extends ReportSideBar {

    @Check
    protected final UiElement pageContent = find(By.tagName("main"));
    protected PreparedLocator cardboxLocator = LOCATE.prepare("//div[contains(@class, 'MuiCard-root') and @data-testid='%s']");
    private final PreparedLocator dropBoxOptionByLabelLocator = LOCATE.prepare("//li[@role='option' and normalize-space(.)='%s']");
    private final UiElement priorityMessagesCard = pageContent.find(cardboxLocator.with("priority-messages-card"));
    private final UiElementList<UiElement> priorityMessages = priorityMessagesCard.find(By.xpath(".//*[@data-testid='priority-message']")).list();
    private final PreparedLocator priorityMessageByStatusLocator = LOCATE.prepare(".//*[@data-testid='priority-message' and @data-status='%s']");

    public void assertPriorityMessages(final String... expectedMessages) {
        final List<String> actualMessages = priorityMessages.stream()
                .map(uiElement -> uiElement.expect().text().getActual())
                .collect(Collectors.toList());
        for (final String expectedMessage : expectedMessages) {
            Assert.assertTrue(actualMessages.stream().anyMatch(actual -> actual.contains(expectedMessage)),
                    String.format("Priority messages %s should contain [%s].", actualMessages, expectedMessage));
        }
    }

    public void assertStatesOfPriorityMessages(final Status... expectedStates) {
        for (final Status status : expectedStates) {
            priorityMessagesCard.find(priorityMessageByStatusLocator.with(status.name().toLowerCase()))
                    .expect().displayed().is(true, String.format("A priority message with status '%s' should be displayed.", status.title));
        }
    }

    /**
     * Constructor for existing sessions.
     *
     * @param driver .
     */
    public AbstractReportPage(WebDriver driver) {
        super(driver);
    }

    /**
     * generic method selecting Element in a drop down list via provided label String
     *
     * @return clazz
     */
    protected <T extends AbstractReportPage> T selectDropBoxElement(UiElement dropbox, String label, Class<T> clazz) {
        // open dropbox
        dropbox.click();

        // select element
        final UiElement statusItem = find(dropBoxOptionByLabelLocator.with(label));
        statusItem.click();

        dropbox.find(By.xpath("../input")).assertThat().value().contains(label.toLowerCase());

        return createPage(clazz);
    }
}

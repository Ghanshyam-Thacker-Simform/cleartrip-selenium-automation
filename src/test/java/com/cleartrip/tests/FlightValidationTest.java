package com.cleartrip.tests;

import com.cleartrip.base.BaseTest;
import com.cleartrip.config.Config;
import com.cleartrip.pages.FlightSearchPage;
import com.cleartrip.pages.FlightSearchPage.PassengerType;
import com.cleartrip.utils.DateUtils;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.LocalDate;

@Epic("Cleartrip web")
@Feature("Flights")
@Story("Validation rules (negative cases)")
public class FlightValidationTest extends BaseTest {

    @Severity(SeverityLevel.CRITICAL)
    @Test(description = "TC_CRIT_01: same origin and destination is blocked with a message")
    public void tcCrit01_sameOriginAndDestination() {
        FlightSearchPage page = new FlightSearchPage(driver).open().selectOneWay()
                .setFrom("Mumbai", "BOM").setTo("Mumbai", "BOM");
        page.clickSearch();

        Assert.assertTrue(page.isSameCityErrorShown(), "'cannot be same' message shown");
        Assert.assertTrue(page.isOnSearchPage(), "must stay on search page; URL: " + page.currentUrl());
    }

    @Severity(SeverityLevel.CRITICAL)
    @Test(description = "TC_CRIT_02: return date before departure is not selectable")
    public void tcCrit02_returnBeforeDeparture() {
        LocalDate departure = DateUtils.daysFromToday(Config.getInt("returnOffsetDays"));
        FlightSearchPage page = new FlightSearchPage(driver).open().selectRoundTrip()
                .setFrom("Mumbai", "BOM").setTo("Delhi", "DEL").pickDepartureDate(departure);
        page.openReturnCalendar();

        Assert.assertTrue(page.isDaySelectable(departure.plusDays(1)), "control: later date is selectable");
        Assert.assertFalse(page.isDaySelectable(departure.minusDays(3)), "earlier date must not be selectable");
    }

    @Severity(SeverityLevel.NORMAL)
    @Test(description = "TC_CRIT_03: past departure date is not selectable")
    public void tcCrit03_pastDeparture() {
        FlightSearchPage page = new FlightSearchPage(driver).open().selectOneWay();
        page.openDepartureCalendar();

        Assert.assertTrue(page.isDaySelectable(LocalDate.now().plusDays(1)), "control: future date is selectable");
        Assert.assertFalse(page.isDaySelectable(LocalDate.now().minusDays(1)), "yesterday must not be selectable");
    }

    @Severity(SeverityLevel.NORMAL)
    @Test(description = "TC_CRIT_04: empty route does not produce flight results")
    public void tcCrit04_emptyRoute() {
        FlightSearchPage page = new FlightSearchPage(driver).open().selectOneWay();
        Assert.assertEquals(page.searchButtonLabel(), "Explore", "CTA is 'Explore' while no destination is set");
        page.clickSearch();

        Assert.assertFalse(page.currentUrl().contains("/flights/results"), "no flight results for an empty route");
        Assert.assertTrue(page.isOnExplorePage(), "site opens Explore Anywhere; URL: " + page.currentUrl());
    }

    @Severity(SeverityLevel.NORMAL)
    @Test(description = "TC_CRIT_05: passenger limits are enforced")
    public void tcCrit05_passengerLimits() {
        FlightSearchPage page = new FlightSearchPage(driver).open().openPassengerSelector();

        Assert.assertEquals(page.passengerCount(PassengerType.ADULTS), 1, "default is 1 adult");
        Assert.assertFalse(page.canRemovePassenger(PassengerType.ADULTS), "cannot go below 1 adult");
        Assert.assertTrue(page.canAddPassenger(PassengerType.INFANTS), "1 infant is allowed with 1 adult");
        page.addPassenger(PassengerType.INFANTS);
        Assert.assertFalse(page.canAddPassenger(PassengerType.INFANTS), "infants cannot exceed adults");

        int guard = 0;
        while (page.canAddPassenger(PassengerType.ADULTS) && guard++ < 20) page.addPassenger(PassengerType.ADULTS);
        Assert.assertTrue(guard < 20, "adult plus must eventually be disabled");
        int adults = page.passengerCount(PassengerType.ADULTS);
        Assert.assertTrue(adults >= 2 && adults <= 9, "adult cap is a sensible maximum, was " + adults);
    }

    @Severity(SeverityLevel.MINOR)
    @Test(description = "TC_CRIT_06: swap exchanges From and To")
    public void tcCrit06_swapAirports() {
        FlightSearchPage page = new FlightSearchPage(driver).open().selectOneWay()
                .setFrom("Mumbai", "BOM").setTo("Delhi", "DEL");
        String from = page.fromValue();
        String to = page.toValue();

        page.swapAirports();
        Assert.assertEquals(page.fromValue(), to, "From shows the old To");
        Assert.assertEquals(page.toValue(), from, "To shows the old From");

        page.swapAirports();
        Assert.assertEquals(page.fromValue(), from, "swap back restores From");
        Assert.assertEquals(page.toValue(), to, "swap back restores To");
    }

    @Severity(SeverityLevel.NORMAL)
    @Test(description = "TC_CRIT_07: gibberish airport text yields no suggestions")
    public void tcCrit07_invalidAirportText() {
        FlightSearchPage page = new FlightSearchPage(driver).open();
        Assert.assertFalse(page.suggestionsOfferedFor("zzzzqq"), "no airport suggestion for gibberish");
        Assert.assertTrue(page.isOnSearchPage());
    }
}

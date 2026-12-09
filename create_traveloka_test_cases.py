from openpyxl import Workbook
from openpyxl.styles import Alignment, Border, Font, PatternFill, Side
from openpyxl.utils import get_column_letter
from openpyxl.worksheet.table import Table, TableStyleInfo

output_file = "Traveloka_Manual_Test_Cases.xlsx"

columns = [
    "Test Case ID",
    "Module",
    "Test Scenario",
    "Test Data",
    "Preconditions",
    "Execution Steps",
    "Expected Result",
    "Actual Result",
    "Status",
    "Priority",
    "Severity",
]

cases = [
    ["TC_E2E_01", "Flights", "E2E: Search and review a one-way flight", "From: Singapore (SIN); To: Bali (DPS); Departure: 20 Oct 2026; 1 adult; Economy", "Traveloka home page is open; guest browsing is available; route has published results", "1. Select Flights.\n2. Select One-way.\n3. Enter origin and destination.\n4. Select the departure date and passenger count.\n5. Click Search.\n6. Apply a stop or airline filter.\n7. Select a flight.\n8. Review the itinerary and fare details.", "Matching flights are displayed; filters update results; the selected flight opens with correct route, date, passengers, fare, baggage, and policy details; user reaches the review stage without OTP or payment.", "TBD", "Not executed", "High", "Critical"],
    ["TC_E2E_02", "Flights", "E2E: Search and review a round-trip flight", "From: Jakarta (CGK); To: Bali (DPS); Departure: 20 Oct 2026; Return: 24 Oct 2026; 2 adults; Economy", "Traveloka home page is open; round-trip search is enabled", "1. Select Flights and Round-trip.\n2. Enter origin and destination.\n3. Select departure and return dates.\n4. Set passengers to 2 adults.\n5. Search flights.\n6. Select an outbound flight.\n7. Select a return flight.\n8. Review the combined itinerary.", "Outbound and return results are shown separately; selected flights are retained; total fare and itinerary contain both legs and correct passenger count; user reaches review without requiring OTP.", "TBD", "Not executed", "High", "Critical"],
    ["TC_E2E_03", "Flights", "E2E: Create a multi-city flight search", "Leg 1: Singapore (SIN) to Bangkok (BKK), 20 Oct 2026; Leg 2: Bangkok (BKK) to Tokyo (NRT), 24 Oct 2026; 1 adult", "Traveloka home page is open; multi-city search is available", "1. Select Flights.\n2. Select Multi-city.\n3. Enter the first route and date.\n4. Add a second route and date.\n5. Set one adult passenger.\n6. Search.\n7. Select an option for each leg.\n8. Review the complete itinerary.", "Both flight legs are validated and displayed; each leg has the correct route and date; selected options and combined fare are shown in the review summary.", "TBD", "Not executed", "Medium", "Major"],
    ["TC_E2E_04", "Hotels", "E2E: Search, filter, and review a hotel", "Destination: Bangkok; Check-in: 20 Oct 2026; Check-out: 23 Oct 2026; 2 adults; 1 room; filter: rating 8+", "Traveloka home page is open; hotel inventory is available for the selected dates", "1. Select Hotels.\n2. Enter Bangkok as the destination.\n3. Select check-in and check-out dates.\n4. Set 2 adults and 1 room.\n5. Search hotels.\n6. Apply rating and price filters.\n7. Open a hotel from the filtered results.\n8. Review room type, amenities, cancellation policy, and total price.", "Results match Bangkok and the selected dates; filters are applied; the hotel details page shows accurate room availability, amenities, policies, taxes, and total price.", "TBD", "Not executed", "High", "Critical"],
    ["TC_E2E_05", "Things to Do", "E2E: Find and review an attraction ticket", "Destination: Singapore; Date: 25 Oct 2026; 2 adults; category: attractions", "Traveloka home page is open; activities are available for the selected destination", "1. Select Things to Do.\n2. Search Singapore.\n3. Select the activity date.\n4. Apply an attraction/category filter.\n5. Open an activity.\n6. Select a ticket option.\n7. Set quantity to 2 adults.\n8. Review inclusions, validity, redemption instructions, and price.", "Relevant activities are displayed; selected date and quantity are retained; the activity page shows ticket inclusions, validity, redemption instructions, restrictions, and calculated price.", "TBD", "Not executed", "High", "Major"],
    ["TC_E2E_06", "Bus & Shuttle", "E2E: Search a bus route and review a seat option", "From: Singapore; To: Kuala Lumpur; Departure: 28 Oct 2026; 1 passenger", "Traveloka home page is open; bus results are available for the route", "1. Select Bus & Shuttle.\n2. Enter origin and destination.\n3. Select the departure date.\n4. Set one passenger.\n5. Search buses.\n6. Apply departure-time or operator filter.\n7. Select a bus trip.\n8. Select an available seat if presented.\n9. Review trip and passenger details.", "Matching bus trips are displayed; filters work; selected operator, departure time, route, seat, boarding point, passenger count, and fare appear correctly in the review stage.", "TBD", "Not executed", "High", "Major"],
    ["TC_E2E_07", "Airport Transfer", "E2E: Search and configure an airport transfer", "Airport: Changi Airport (SIN); Destination: Singapore city hotel; Pickup: 20 Oct 2026, 10:00; 2 passengers", "Traveloka home page is open; airport transfer search is available", "1. Select Airport Transfer.\n2. Choose airport pickup.\n3. Enter Changi Airport and a valid destination.\n4. Select date and pickup time.\n5. Set 2 passengers.\n6. Search available vehicles.\n7. Select a vehicle.\n8. Review capacity, inclusions, waiting time, pickup instructions, and fare.", "Available transfer options match the airport, destination, date, time, and passengers; selected vehicle capacity and inclusions are adequate; fare and pickup instructions are displayed.", "TBD", "Not executed", "Medium", "Major"],
    ["TC_E2E_08", "Car Rental", "E2E: Search and review a rental car", "Location: Bangkok; Pickup: 20 Oct 2026 09:00; Return: 23 Oct 2026 09:00; 1 driver; compact car", "Traveloka home page is open; rental vehicles are available for the location and dates", "1. Select Car Rental.\n2. Enter Bangkok as pickup location.\n3. Select pickup and return dates and times.\n4. Set driver and vehicle preferences.\n5. Search rental cars.\n6. Apply vehicle-type or price filter.\n7. Open a car option.\n8. Review rental terms, insurance, deposit, mileage, and price.", "Vehicles match the location and rental period; filters update results; the selected option shows correct vehicle capacity, terms, deposit, insurance, mileage policy, and total price.", "TBD", "Not executed", "Medium", "Major"],
    ["TC_E2E_09", "Trains", "E2E: Search and review a train journey", "From: Bangkok; To: Chiang Mai; Departure: 22 Oct 2026; 1 adult", "Traveloka home page is open; train search is available for the selected route", "1. Select Trains.\n2. Enter origin and destination.\n3. Select the departure date.\n4. Set one adult passenger.\n5. Search trains.\n6. Apply departure-time or class filter.\n7. Select a train.\n8. Review schedule, class, operator, fare, and rules.", "Train results match the route and date; filters work; selected schedule, class, operator, fare, and passenger details are carried to the review stage.", "TBD", "Not executed", "Medium", "Major"],
    ["TC_E2E_10", "Cross-module Navigation", "E2E: Navigate between travel modules and preserve guest session", "Open Flights, Hotels, Things to Do, Bus & Shuttle, Airport Transfer, and Car Rental in one browser session", "Traveloka home page is open; cookies are accepted if prompted; no login is performed", "1. Open the Traveloka home page.\n2. Open Flights and perform a valid search.\n3. Navigate to Hotels and perform a valid search.\n4. Navigate to Things to Do and open an activity.\n5. Navigate to Bus & Shuttle and perform a valid search.\n6. Navigate to Airport Transfer and open its search form.\n7. Navigate to Car Rental.\n8. Return to the home page.", "Each module opens correctly; the correct form and controls are displayed; navigation does not redirect to OTP/login unexpectedly; the browser session remains usable across modules.", "TBD", "Not executed", "High", "Critical"],
    ["TC_CRIT_01", "Flights", "Prevent search when origin and destination are the same", "Origin: Singapore (SIN); Destination: Singapore (SIN); Departure: 20 Oct 2026", "Flight search form is open", "1. Enter the same airport in From and To.\n2. Select a valid future date.\n3. Click Search.", "Search is blocked and a clear validation message explains that origin and destination must be different; no invalid results are displayed.", "TBD", "Not executed", "High", "Critical"],
    ["TC_CRIT_02", "Flights", "Reject a return date earlier than the departure date", "Departure: 25 Oct 2026; Return: 20 Oct 2026", "Round-trip flight form is open", "1. Select Round-trip.\n2. Set a valid origin and destination.\n3. Select a return date earlier than departure.\n4. Attempt to search.", "The date picker prevents the invalid selection or the form displays a clear error; search cannot continue with an impossible itinerary.", "TBD", "Not executed", "Critical", "Critical"],
    ["TC_CRIT_03", "Flights", "Reject a departure date in the past", "Departure: 01 Oct 2026", "One-way flight form is open", "1. Open the departure date picker.\n2. Attempt to select a date before the current date.\n3. Attempt to search.", "Past dates are disabled or rejected; the user cannot submit a flight search with a past departure date.", "TBD", "Not executed", "High", "Major"],
    ["TC_CRIT_04", "Hotels", "Prevent hotel search with check-out before check-in", "Check-in: 25 Oct 2026; Check-out: 20 Oct 2026", "Hotel search form is open", "1. Enter a valid destination.\n2. Select a check-in date.\n3. Attempt to select an earlier check-out date.\n4. Attempt to search.", "The date picker blocks the invalid date or a validation message appears; no hotel results are shown for the invalid stay period.", "TBD", "Not executed", "High", "Critical"],
    ["TC_CRIT_05", "Hotels", "Verify guest and room limits are validated", "Adults: 0; Rooms: 0; Children: greater than the supported limit", "Hotel search form is open", "1. Open the guest and room selector.\n2. Try to set zero adults or zero rooms.\n3. Try to exceed supported guest limits.\n4. Attempt to apply the selection.", "Unsupported combinations are prevented or clearly validated; the form does not submit an invalid guest or room configuration.", "TBD", "Not executed", "High", "Major"],
    ["TC_CRIT_06", "Things to Do", "Prevent activity search with a blank destination", "Destination: blank; Date: 25 Oct 2026", "Things to Do search form is open", "1. Leave the destination blank.\n2. Select a valid date.\n3. Click Search.", "A mandatory-field message is displayed; the user remains on the form and no unrelated activity results are loaded.", "TBD", "Not executed", "Medium", "Major"],
    ["TC_CRIT_07", "Bus & Shuttle", "Handle a route with no available bus results", "From: a valid origin; To: a valid destination; Date: a date with no inventory", "Bus search form is open", "1. Enter a valid route.\n2. Select a date with no available inventory.\n3. Search.\n4. Review the empty-results state.", "A clear no-results message is shown with useful alternatives such as changing the date or route; the page does not show stale or unrelated bus results.", "TBD", "Not executed", "High", "Major"],
    ["TC_CRIT_08", "Airport Transfer", "Reject identical pickup and drop-off locations", "Pickup: Changi Airport; Drop-off: Changi Airport", "Airport transfer form is open", "1. Select airport pickup.\n2. Enter the same location as pickup and drop-off.\n3. Select a valid date and time.\n4. Search.", "The form prevents the request or displays a clear validation message; no transfer option is returned for an invalid route.", "TBD", "Not executed", "High", "Major"],
    ["TC_CRIT_09", "Car Rental", "Validate return time after pickup time", "Pickup: 20 Oct 2026 15:00; Return: 20 Oct 2026 10:00", "Car rental search form is open", "1. Enter a valid pickup location.\n2. Set pickup time later than return time on the same date.\n3. Search.", "The return time is blocked or a validation message is shown; the search cannot continue with a negative rental duration.", "TBD", "Not executed", "High", "Critical"],
    ["TC_CRIT_10", "Search Results", "Verify filters do not display results outside the selected price range", "Any module with a price filter; minimum: USD 50; maximum: USD 100", "A valid result list is displayed", "1. Set a minimum and maximum price.\n2. Apply the filter.\n3. Inspect all visible result cards.\n4. Navigate to another result page if available.\n5. Clear the filter.", "Every displayed result is within the selected price range; clearing the filter restores the broader result set; no stale result remains after filter changes.", "TBD", "Not executed", "Medium", "Major"],
]

workbook = Workbook()
worksheet = workbook.active
worksheet.title = "Traveloka Test Cases"

# Title row mirrors the reference workbook and provides a clear assignment heading.
worksheet.merge_cells(start_row=1, start_column=1, end_row=1, end_column=len(columns))
worksheet.cell(row=1, column=1, value="Functional Testing - Traveloka (Guest Flows)")
worksheet.cell(row=1, column=1).font = Font(name="Calibri", size=14, bold=True, color="FFFFFF")
worksheet.cell(row=1, column=1).fill = PatternFill("solid", fgColor="1F4E78")
worksheet.cell(row=1, column=1).alignment = Alignment(horizontal="center", vertical="center")
worksheet.row_dimensions[1].height = 25

header_fill = PatternFill("solid", fgColor="BDD7EE")
header_font = Font(name="Calibri", size=11, bold=True, color="000000")
thin_black = Side(style="thin", color="000000")
cell_border = Border(left=thin_black, right=thin_black, top=thin_black, bottom=thin_black)

for column_index, column_name in enumerate(columns, start=1):
    cell = worksheet.cell(row=2, column=column_index, value=column_name)
    cell.fill = header_fill
    cell.font = header_font
    cell.border = cell_border
    cell.alignment = Alignment(horizontal="center", vertical="center", wrap_text=True)
worksheet.row_dimensions[2].height = 35

for row_index, case in enumerate(cases, start=3):
    is_e2e = case[0].startswith("TC_E2E")
    row_fill = PatternFill("solid", fgColor="E2F0D9" if is_e2e else "FCE4D6")
    for column_index, value in enumerate(case, start=1):
        cell = worksheet.cell(row=row_index, column=column_index, value=value)
        cell.fill = row_fill
        cell.border = cell_border
        cell.alignment = Alignment(horizontal="center", vertical="center", wrap_text=True)
        cell.font = Font(name="Calibri", size=10)
    worksheet.row_dimensions[row_index].height = 95 if is_e2e else 80

widths = {
    "A": 16, "B": 20, "C": 34, "D": 38, "E": 38,
    "F": 52, "G": 58, "H": 16, "I": 16, "J": 13, "K": 13,
}
for column_letter, width in widths.items():
    worksheet.column_dimensions[column_letter].width = width

worksheet.freeze_panes = "A3"
worksheet.auto_filter.ref = f"A2:K{len(cases) + 2}"
worksheet.sheet_view.showGridLines = False

# Add a legend so the two requested test-case groups are immediately identifiable.
legend = workbook.create_sheet("Legend")
legend.append(["Category", "Meaning"])
legend.append(["E2E", "End-to-end flow from search/input through result or review stage. No real payment or OTP is used."])
legend.append(["Critical", "High-risk validation, data-integrity, availability, or boundary scenario."])
legend.append(["Status", "All cases are initially marked Not executed; update after execution."])
legend.append(["Actual Result", "Record the observed result during manual execution."])
for row in legend.iter_rows():
    for cell in row:
        cell.border = cell_border
        cell.alignment = Alignment(vertical="top", wrap_text=True)
for cell in legend[1]:
    cell.fill = header_fill
    cell.font = header_font
legend.column_dimensions["A"].width = 20
legend.column_dimensions["B"].width = 100
legend.freeze_panes = "A2"
legend.sheet_view.showGridLines = False

workbook.save(output_file)
print(f"Created {output_file} with {len(cases)} test cases: 10 E2E and 10 critical.")

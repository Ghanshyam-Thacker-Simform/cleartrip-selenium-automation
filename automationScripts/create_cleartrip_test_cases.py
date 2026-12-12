from openpyxl import Workbook
from openpyxl.styles import Alignment, Border, Font, PatternFill, Side
from openpyxl.utils import get_column_letter
from openpyxl.worksheet.table import Table, TableStyleInfo

output_file = "Cleartrip_Manual_Test_Cases.xlsx"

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
    ["TC_E2E_01", "Flights", "E2E: Search a one-way flight, filter non-stop and select a fare", "From: Mumbai (BOM); To: New Delhi (DEL); Departure: today + 30 days; 1 adult; Economy", "Cleartrip flights page is open as a guest; login pop-up and cookie banner closed if shown", "1. Open https://www.cleartrip.com/flights.\n2. Keep One way selected.\n3. Enter Mumbai and pick 'BOM' from the suggestions.\n4. Enter Delhi and pick 'DEL' from the suggestions.\n5. Select the departure date.\n6. Click Search Flights.\n7. In Stops, choose Non Stop.\n8. Click Book on the first flight.\n9. Review the 'Select fare' pop-up.", "Results page opens with URL containing from=BOM, to=DEL and the chosen depart_date; flight cards show airline, times, duration, stops and price; Non Stop filter keeps results listed; Book opens a 'Select Mumbai -> New Delhi fare' pop-up showing the fare name, price, cancellation/baggage details and a Continue button. Do not pay or log in.", "TBD", "Not executed", "High", "Critical"],
    ["TC_E2E_02", "Flights", "E2E: Search a round-trip flight and review the combined fare", "From: Mumbai (BOM); To: New Delhi (DEL); Departure: today + 30 days; Return: today + 34 days; 1 adult; Economy", "Cleartrip flights page is open as a guest", "1. Select Round trip.\n2. Enter BOM as origin and DEL as destination.\n3. Select the departure date.\n4. Select the return date.\n5. Click Search Flights.\n6. Review the onward and return columns.\n7. Select one flight in each column.\n8. Review the total fare and click Book now.", "Results show two side-by-side lists (onward BOM->DEL and return DEL->BOM) with their own date strips; URL contains rnd_one=R, depart_date and return_date; selected flights are highlighted and the top bar shows both legs with one combined total price; Book now opens the fare/review step.", "TBD", "Not executed", "High", "Critical"],
    ["TC_E2E_03", "Flights", "E2E: Search with multiple passengers and a different cabin class", "BOM to DEL; Departure: today + 30 days; 2 adults, 1 child, 1 infant; Business class", "Cleartrip flights page is open as a guest", "1. Enter BOM and DEL and a departure date.\n2. Click the passenger/class selector.\n3. Set Adults = 2, Children = 1, Infants = 1.\n4. Choose Business class.\n5. Click Search Flights.\n6. Review the results page.", "The selector summary shows the chosen passengers and class; results URL contains adults=2, childs=1, infants=1 and class=Business; results load with fares that apply to the selected cabin.", "TBD", "Not executed", "High", "Major"],
    ["TC_E2E_04", "Flights", "E2E: Change the travel date from the results date strip", "BOM to DEL; Departure: today + 30 days; then the next day from the date strip", "Flight results for a one-way search are displayed", "1. Run a one-way search BOM to DEL.\n2. Note the selected date and the price in the date strip.\n3. Click the next date in the strip.\n4. Review the refreshed results.\n5. Click the previous date.", "The selected date in the strip changes and the results refresh without a full re-entry of the form; URL depart_date matches the clicked day; flights listed are for the new date and prices on the strip stay consistent with the list.", "TBD", "Not executed", "Medium", "Major"],
    ["TC_E2E_05", "Flights", "E2E: Filter results by airline and stops, then sort by price", "BOM to DEL; Departure: today + 30 days; Airline: any one listed (e.g. IndiGo); Stops: Non Stop", "Flight results are displayed", "1. Run a one-way search.\n2. In Airlines, tick one airline.\n3. In Stops, choose Non Stop.\n4. Sort by Price.\n5. Inspect all visible cards.\n6. Click 'Clear all filters'.", "Result counter changes (e.g. 'X of Y flights'); every visible card is for the chosen airline and non-stop; prices are in ascending order after sorting; Clear all filters restores the broader list and count.", "TBD", "Not executed", "Medium", "Major"],
    ["TC_E2E_06", "Hotels", "E2E: Search hotels in a city, filter by star category and open a hotel", "Destination: Panaji (Goa); Check-in: today + 14 days; Check-out: today + 15 days; 1 room, 2 adults", "Cleartrip hotels page is open as a guest; the login pop-up is closed if shown", "1. Open https://www.cleartrip.com/hotels.\n2. Close the login pop-up if it appears.\n3. Type Goa in the location box and pick Panaji.\n4. Select check-in and check-out dates.\n5. Keep 1 Room, 2 Adults.\n6. Click Search hotels.\n7. Open Star category and choose 4 star.\n8. Open the first hotel.", "Results page heading reads 'Showing hotels in Panaji'; the header shows the selected dates and '1 room, 2 guests'; hotel cards show name, star category, rating, price per night with taxes; star filter reduces the list to that category; the hotel details page opens with name, rooms and price.", "TBD", "Not executed", "High", "Critical"],
    ["TC_E2E_07", "Hotels", "E2E: Search hotels for multiple rooms and a longer stay", "Destination: Panaji (Goa); Check-in: today + 14 days; Check-out: today + 17 days; 2 rooms, 4 adults", "Cleartrip hotels page is open as a guest", "1. Choose Panaji as the location.\n2. Select a 3-night stay.\n3. Open the room/guest selector and set 2 rooms and 4 adults.\n4. Click Search hotels.\n5. Review the results header.\n6. Sort by price (low to high).", "Results header shows the 3-night dates and '2 rooms, 4 guests'; chk_in and chk_out in the URL match the selection; hotel prices are displayed for the stay; sorting by price puts the lowest priced hotel first.", "TBD", "Not executed", "Medium", "Major"],
    ["TC_E2E_08", "Buses", "E2E: Search buses, filter and open seat selection", "From: Mumbai; To: Pune; Journey date: today + 7 days", "Cleartrip bus page is open as a guest", "1. Open https://www.cleartrip.com/bus.\n2. Enter Mumbai in Leaving from and pick it.\n3. Enter Pune in Going to and pick it.\n4. Select the date.\n5. Click Search Buses.\n6. Tick AC and Sleeper under Bus type.\n7. Click Cheapest.\n8. Click Select seat on the first bus.", "Results page shows '<n> Buses found' for Mumbai -> Pune with URL containing fromCity, toCity and journeyDate; filters reduce the list to AC sleeper buses; sorting by Cheapest puts the lowest price first; Select seat opens the seat layout for that bus. Do not book.", "TBD", "Not executed", "High", "Major"],
    ["TC_E2E_09", "Buses", "E2E: Filter buses by departure time and change the date tab", "Mumbai to Pune; Journey date: today + 7 days; departure window: 6PM - 12AM", "Bus results are displayed", "1. Run a Mumbai to Pune bus search.\n2. Tick 6PM - 12AM under Departure.\n3. Check the departure times on the cards.\n4. Click the next date in the date strip.\n5. Review the refreshed results.", "Only buses departing between 6PM and 12AM are listed; the date strip moves to the clicked day and the journeyDate in the URL updates; results refresh for the new date and the count changes accordingly.", "TBD", "Not executed", "Medium", "Major"],
    ["TC_E2E_10", "Cross-module Navigation", "E2E: Navigate across Flights, Hotels and Buses in one guest session", "No login; open Flights, Hotels and Buses from the top navigation", "Cleartrip home page is open; cookies accepted if asked", "1. Open https://www.cleartrip.com/flights and run a valid search.\n2. Go back and click Hotels in the top navigation.\n3. Close the login pop-up if it appears and run a valid hotel search.\n4. Open Buses from the navigation and run a valid search.\n5. Return to Flights.", "Each module opens its own search form (Flights: From/To/Date; Hotels: Location/Dates/Guests; Buses: Leaving from/Going to/Date); the login pop-up can be closed and never blocks guest browsing; no OTP/login is forced; the flights form still loads normally at the end.", "TBD", "Not executed", "High", "Critical"],
    ["TC_CRIT_01", "Flights", "Prevent search when origin and destination are the same", "From: Mumbai (BOM); To: Mumbai (BOM); Departure: any future date", "Cleartrip flights page is open", "1. Select BOM in From.\n2. Select BOM in To.\n3. Choose a future date.\n4. Click Search Flights.", "Search is blocked, the message 'Departure and arrival airports / cities cannot be same.' is shown and the user stays on the flights page without a results URL.", "TBD", "Not executed", "High", "Critical"],
    ["TC_CRIT_02", "Flights", "Return date earlier than departure cannot be selected", "Round trip; Departure: today + 34 days; attempted return: today + 31 days", "Round-trip search form is open", "1. Select Round trip and a valid route.\n2. Select the departure date.\n3. Open the return calendar.\n4. Try to click a date before the departure date.", "Dates before the departure date are disabled or not offered in the return calendar; the return date cannot be set earlier than departure and a search with an impossible itinerary cannot be made.", "TBD", "Not executed", "Critical", "Critical"],
    ["TC_CRIT_03", "Flights", "Past departure date cannot be selected", "Departure: yesterday", "One-way search form is open", "1. Open the departure date calendar.\n2. Look at dates before today.\n3. Try to click yesterday's date.", "Past dates are shown as disabled and cannot be selected; the selected departure stays on a valid date and a search with a past date cannot be submitted.", "TBD", "Not executed", "High", "Major"],
    ["TC_CRIT_04", "Flights", "Search with empty route does not return flight results", "From: blank; To: blank; Date: default", "Cleartrip flights page is open", "1. Leave From and To empty.\n2. Click the main search button (labelled Explore when no destination is set).\n3. Observe the page.", "No flight results for an empty route are shown; the user is not taken to a results list of unrelated flights (the site opens its Explore Anywhere discovery page instead); no error page or crash appears.", "TBD", "Not executed", "Medium", "Major"],
    ["TC_CRIT_05", "Flights", "Passenger count limits are enforced", "Adults: 1 (minimum); Infants: more than adults; total passengers above the allowed maximum", "Passenger/class selector is open", "1. Open the passenger selector.\n2. Click minus on Adults when it shows 1.\n3. Increase Infants above the number of adults.\n4. Keep increasing Adults, Children and Infants until the plus buttons stop working.", "Adults cannot go below 1 (minus is disabled); infants cannot exceed the number of adults; a maximum passenger total is enforced by disabling the plus buttons or showing a message; the selector never submits an invalid combination.", "TBD", "Not executed", "High", "Major"],
    ["TC_CRIT_06", "Flights", "Swap button exchanges From and To values", "From: Mumbai (BOM); To: New Delhi (DEL)", "Flights form with both airports selected", "1. Select BOM as From and DEL as To.\n2. Click the swap arrows between the two fields.\n3. Click swap again.", "After the first click From shows DEL and To shows BOM; after the second click the original values return; the dates and passenger selection are unchanged.", "TBD", "Not executed", "Medium", "Minor"],
    ["TC_CRIT_07", "Flights", "Invalid airport text returns no selectable suggestion", "From: zzzzqq", "Cleartrip flights page is open", "1. Click the From field.\n2. Type zzzzqq.\n3. Wait for suggestions.\n4. Try to press Enter or click outside.", "No airport suggestion is offered (or a 'no results' message appears); the invalid text cannot be set as an airport, and the search cannot be run with it.", "TBD", "Not executed", "Medium", "Major"],
    ["TC_CRIT_08", "Hotels", "Prevent hotel search with a blank location", "Location: blank; Dates: defaults", "Cleartrip hotels page is open; login pop-up closed", "1. Leave the location box empty.\n2. Click Search hotels.", "The search does not proceed to results; the user stays on the form with a prompt to enter a location, and no unrelated hotel list is shown.", "TBD", "Not executed", "High", "Major"],
    ["TC_CRIT_09", "Hotels", "Hotel check-in and check-out date rules", "Check-in: yesterday; Check-out: same day as check-in", "Hotel search form with a location selected", "1. Open the date picker.\n2. Try to click a date before today.\n3. Select a check-in date.\n4. Try to select the same day or an earlier day as check-out.", "Past dates are disabled; check-out cannot be on or before the check-in date (disabled or auto-moved to the next day); the stay is always at least one night before Search can be run.", "TBD", "Not executed", "High", "Major"],
    ["TC_CRIT_10", "Buses", "Bus search with the same source and destination or blank fields", "Leaving from: Mumbai; Going to: Mumbai; then both blank", "Cleartrip bus page is open", "1. Enter Mumbai in both Leaving from and Going to.\n2. Click Search Buses.\n3. Clear both fields.\n4. Click Search Buses again.", "The search does not run for identical or blank locations; a validation message or highlighted field is shown and no bus results page opens.", "TBD", "Not executed", "High", "Major"],
]

workbook = Workbook()
worksheet = workbook.active
worksheet.title = "Cleartrip Test Cases"

# Title row mirrors the reference workbook and provides a clear assignment heading.
worksheet.merge_cells(start_row=1, start_column=1, end_row=1, end_column=len(columns))
worksheet.cell(row=1, column=1, value="Functional Testing - Cleartrip (Guest Flows)")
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
legend.append(["E2E", "End-to-end flow from search/input through result or review stage. No real payment, login or OTP is used. Dates are relative to the execution day."])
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

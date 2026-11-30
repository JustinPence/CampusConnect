import javax.swing.JOptionPane;

/*
 * CampusConnect+
 * Write code under each comment block, then delete the TODO lines
 * (placeholder returns that let the file compile).
 *
 * Parallel arrays (index i = same event):
 *   eventNames[i]          title
 *   eventCategories[i]     Sports, Academic, Social, or Cultural
 *   eventCapacities[i]     max participants
 *   participantCounts[i]   current participants (starts at 0)
 *   userRegistered[i]      true if student is registered
 */
public class CampusConnect {

    // Constants (never hardcode 10 elsewhere)
    static final int POINTS_PER_EVENT = 10;
    static final String[] CATEGORIES = {"Sports", "Academic", "Social", "Cultural"};

    // ================================================================
    // MAIN PROGRAM
    // ================================================================
    public static void main(String[] args) {
        /*
         * totalPoints = 0
         * numEvents = getNumberOfEvents()
         *   if cancelled: show goodbye, end program
         * create the 5 parallel arrays (size numEvents)
         * fillEventData(5 arrays, numEvents)
         *   if cancelled: end program
         * choice = 0
         * DO
         *   choice = getMenuChoice()
         *   SWITCH choice
         *     1: displayEvents(...)
         *     2: totalPoints = registerStudent(..., totalPoints)
         *     3: showAlerts(...)
         *     4: showSummary(..., totalPoints)
         *     5: show goodbye
         * WHILE choice != 5
         */
    }

    // ================================================================
    // SETUP (user-entered data, no hardcoded events)
    // ================================================================

    /** Returns number of events (>= 1), or -1 if cancelled. */
    public static int getNumberOfEvents() {
        /*
         * LOOP until valid
         *   input = ask "How many events?"
         *   if null: return -1
         *   TRY n = parseInt(input.trim())
         *     if n >= 1: return n
         *     else: error "Enter a whole number of at least 1"
         *   CATCH NumberFormatException: same error
         */
        return 0; // TODO
    }

    /** Fill all arrays from user input. */
    public static void fillEventData(String[] names, String[] categories,
                                     int[] capacities, int[] counts,
                                     boolean[] registered, int numEvents) {
        /*
         * FOR each i from 0 to numEvents - 1
         *   names[i]      = ask title (repeat if null/blank)
         *   categories[i] = ask category (repeat if blank or not in CATEGORIES)
         *   capacities[i] = ask capacity (whole number >= 1, TRY/CATCH
         *                   like getNumberOfEvents)
         *   counts[i]     = 0
         *   registered[i] = false
         *
         * Cancel: group decides. Simplest: treat as invalid, ask again.
         */
    }

    // ================================================================
    // MENU
    // ================================================================

    /** Returns menu choice 1-5. Cancel = 5 (Exit). */
    public static int getMenuChoice() {
        /*
         * LOOP until valid
         *   input = ask with menu:
         *     1. View Events
         *     2. Register
         *     3. Curiosity Alerts
         *     4. My Summary
         *     5. Exit
         *   if null: return 5
         *   TRY choice = parseInt(input.trim())
         *     if 1 <= choice <= 5: return choice
         *     else: error "Choose 1 to 5"
         *   CATCH NumberFormatException: same error
         *
         * Don't change event data here.
         */
        return 5; // TODO
    }

    // ================================================================
    // 1. VIEW EVENTS
    // ================================================================
    public static void displayEvents(String[] names, String[] categories,
                                     int[] capacities, int[] counts) {
        /*
         * output = ""
         * FOR each event i
         *   seatsLeft = capacities[i] - counts[i]
         *   add line: (i + 1). name | category | count/capacity signed up
         *             | seatsLeft seats left
         * show output
         */
    }

    // ================================================================
    // 2. REGISTER STUDENT
    // ================================================================

    /** Returns updated totalPoints. */
    public static int registerStudent(String[] names, String[] categories,
                                      int[] capacities, int[] counts,
                                      boolean[] registered, int totalPoints) {
        /*
         * displayEvents(...)
         * index = getEventIndex(names.length)
         * if index == -1: return totalPoints
         *
         * if checkDuplicateRegistration(registered, index):
         *   show "You are already registered for this event"
         *   return totalPoints
         *
         * if NOT checkCapacity(counts, capacities, index):
         *   show "Sorry, this event is full"
         *   return totalPoints
         *
         * counts[index]++
         * registered[index] = true
         * totalPoints = awardPoints(totalPoints)
         * show event name, count/capacity, total points
         * return totalPoints
         */
        return totalPoints; // TODO
    }

    /** Returns array index (event number - 1), or -1 if cancelled. */
    public static int getEventIndex(int numEvents) {
        /*
         * LOOP until valid
         *   input = ask "Enter event number"
         *   if null: return -1
         *   TRY number = parseInt(input.trim())
         *     if 1 <= number <= numEvents: return number - 1
         *     else: show "Invalid event number"
         *   CATCH NumberFormatException: show "Please enter a number"
         *
         * Never return an index outside 0 to numEvents - 1.
         */
        return -1; // TODO
    }

    /** True if already registered. */
    public static boolean checkDuplicateRegistration(boolean[] registered, int index) {
        // return registered[index]
        return registered[index]; 
    }

    /** True if event has space. */
    public static boolean checkCapacity(int[] counts, int[] capacities, int index) {
        // return counts[index] < capacities[index]
        return counts[index] < capacities[index]; 
    }

    /** Returns new point total. */
    public static int awardPoints(int totalPoints) {
        // return totalPoints + POINTS_PER_EVENT
        return totalPoints + POINTS_PER_EVENT; 
    }

    // ================================================================
    // 3. CURIOSITY ALERTS (most popular event)
    // ================================================================
    public static void showAlerts(String[] names, String[] categories, int[] counts) {
        /*
         * if no events: show "No events exist", return
         *
         * maxIndex = 0
         * FOR i from 1 to counts.length - 1
         *   if counts[i] > counts[maxIndex]: maxIndex = i
         *   (ties keep the earlier event)
         *
         * show "Curiosity Alert! Most popular event: name (category)
         *       with count participants" using maxIndex
         */
    }

    // ================================================================
    // 4. MY SUMMARY
    // ================================================================
    public static void showSummary(String[] names, String[] categories,
                                   boolean[] registered, int totalPoints) {
        /*
         * output = ""
         * registeredCount = 0
         * categoryCounts = new int[CATEGORIES.length]
         *
         * FOR each event i
         *   if registered[i]:
         *     add "name (category)" line to output
         *     registeredCount++
         *     FOR each c in CATEGORIES
         *       if categories[i] equals CATEGORIES[c]: categoryCounts[c]++
         *
         * if registeredCount == 0:
         *   show "You have not registered for any events. Points: 0"
         *   return
         *
         * topCategory = category with highest count
         *   (start at CATEGORIES[0], ties keep the first)
         *
         * show output + "Total points: " + totalPoints
         *   + "\nMost common category: " + topCategory
         */
    }
}

import javax.swing.JOptionPane;

/*
 * CampusConnect+ (Event Participation & Reward Tracker)
 * Parallel arrays: the same index means the same event in every array.
 */
public class CampusConnect {

    // The four categories, in the order they are listed and numbered (1 to 4)
    static final String[] CATEGORIES = {"Sports", "Academic", "Social", "Cultural"};

    public static void main(String[] args) {
        final int POINTS_PER_EVENT = 10;
        final int EXIT_CHOICE = 5;
        int totalPoints = 0;
        int menuChoice = 0;

        // Event Setup: the user decides how many events there are
        JOptionPane.showMessageDialog(null,
                "Welcome to CampusConnect+!\n\n"
                + "Explore campus events, register for activities,\n"
                + "and earn reward points!");

        int numEvents = getNumberOfEvents();

        String[] eventNames = new String[numEvents];
        String[] eventCategories = new String[numEvents];
        int[] eventCapacities = new int[numEvents];
        int[] participantCounts = new int[numEvents];
        boolean[] userRegistered = new boolean[numEvents]; // starts as all false

        fillEventData(eventNames, eventCategories, eventCapacities, participantCounts);

        // do-while because the menu must show at least once
        do {
            menuChoice = getMenuChoice(EXIT_CHOICE);

            switch (menuChoice) {
                case 1:
                    displayEvents(eventNames, eventCategories, eventCapacities, participantCounts);
                    break;
                case 2:
                    // Save the returned value so the new point total is kept
                    totalPoints = registerStudent(eventNames, eventCategories, eventCapacities,
                                                  participantCounts, userRegistered,
                                                  totalPoints, POINTS_PER_EVENT);
                    break;
                case 3:
                    showAlerts(eventNames, eventCategories, participantCounts);
                    break;
                case 4:
                    showSummary(eventNames, eventCategories, participantCounts,
                                userRegistered, totalPoints);
                    break;
                default:
                    // The only choice left is Exit
                    JOptionPane.showMessageDialog(null, "Thank you for using CampusConnect+. Goodbye!");
            }
        } while (menuChoice != EXIT_CHOICE);
    }

    // ===== EVENT SETUP =====

    // Asks how many events to create.
    public static int getNumberOfEvents() {
        final int MAX_EVENTS = 20;
        return readNumber("How many events do you want to create? (1 to " + MAX_EVENTS + ")",
                          1, MAX_EVENTS);
    }

    // Asks for the name, category, capacity, and current sign-ups of every event.
    public static void fillEventData(String[] eventNames, String[] eventCategories,
                                     int[] eventCapacities, int[] participantCounts) {
        final int MAX_CAPACITY = 1000;
        final int MAX_NAME_LENGTH = 40;

        for (int i = 0; i < eventNames.length; i++) {
            String name;
            boolean isValidName = false;
            do {
                name = JOptionPane.showInputDialog("Event " + (i + 1) + ": Enter the name");
                if (name == null) {
                    // Cancel or the close button: offer to exit, otherwise ask again
                    confirmExit();
                } else if (name.trim().isEmpty()) {
                    JOptionPane.showMessageDialog(null, "Error: Please enter a valid event name.");
                } else if (name.trim().length() > MAX_NAME_LENGTH) {
                    // A very long name would make the pop-up boxes wider than the screen
                    JOptionPane.showMessageDialog(null, "Error: Event names can be at most "
                            + MAX_NAME_LENGTH + " characters.");
                } else {
                    isValidName = true;
                }
            } while (!isValidName);
            eventNames[i] = name.trim();

            // The category is picked by number, so the name is always spelled the same way
            int categoryChoice = readNumber("Event " + (i + 1) + ": Pick a category\n"
                    + "1. Sports\n2. Academic\n3. Social\n4. Cultural", 1, CATEGORIES.length);
            eventCategories[i] = CATEGORIES[categoryChoice - 1];

            eventCapacities[i] = readNumber("Event " + (i + 1) + ": Enter the capacity",
                                            1, MAX_CAPACITY);

            // Needed so full events and popular events can actually happen
            participantCounts[i] = readNumber("Event " + (i + 1)
                    + ": How many people are already signed up?", 0, eventCapacities[i]);
        }
    }

    // ===== MENU =====

    // Shows the menu until the student gives a valid choice.
    public static int getMenuChoice(int exitChoice) {
        return readNumber("CampusConnect+ Menu\n\n"
                + "1. View Events\n"
                + "2. Register\n"
                + "3. Curiosity Alerts\n"
                + "4. My Summary\n"
                + "5. Exit\n\n"
                + "Enter your choice:", 1, exitChoice);
    }

    // Keeps asking until the user types a whole number from min to max.
    public static int readNumber(String prompt, int min, int max) {
        int number = 0;
        boolean isValid = false;

        do {
            String input = JOptionPane.showInputDialog(prompt);

            if (input == null) {
                // Cancel or the close button: offer to exit, otherwise ask again
                confirmExit();
            } else {
                try {
                    // parseInt fails on letters and blanks, so both jump to catch
                    // and the question is asked again
                    number = Integer.parseInt(input.trim());

                    if (number >= min && number <= max) {
                        isValid = true;
                    } else {
                        JOptionPane.showMessageDialog(null, "Error: Enter a number from "
                                + min + " to " + max + ".");
                    }
                } catch (NumberFormatException e) {
                    JOptionPane.showMessageDialog(null, "Error: Please enter a whole number.");
                }
            }
        } while (!isValid);

        return number;
    }

    // Called when the user presses Cancel or closes a question box.
    // Ends the program only if the user confirms; otherwise it returns and the question repeats.
    public static void confirmExit() {
        int answer = JOptionPane.showConfirmDialog(null,
                "Do you want to exit CampusConnect+?", "Exit", JOptionPane.YES_NO_OPTION);

        if (answer == JOptionPane.YES_OPTION) {
            JOptionPane.showMessageDialog(null, "Thank you for using CampusConnect+. Goodbye!");
            System.exit(0);
        }
    }

    // ===== 1. VIEW EVENTS =====

    // Shows the events grouped under their category, with sign-ups and seats left.
    public static void displayEvents(String[] eventNames, String[] eventCategories,
                                     int[] eventCapacities, int[] participantCounts) {
        String output = "CampusConnect+ Events\n";

        for (int c = 0; c < CATEGORIES.length; c++) {
            String section = "";

            for (int i = 0; i < eventNames.length; i++) {
                if (eventCategories[i].equals(CATEGORIES[c])) {
                    int seatsLeft = eventCapacities[i] - participantCounts[i];

                    // Students count from 1, but array indexes start at 0.
                    // The number stays the same as the array position so it matches Register.
                    section += (i + 1) + ". " + eventNames[i]
                            + " | Signed up: " + participantCounts[i] + "/" + eventCapacities[i]
                            + " | Seats left: " + seatsLeft + "\n";
                }
            }

            // Skip categories that have no events
            if (!section.isEmpty()) {
                output += "\n" + CATEGORIES[c].toUpperCase() + "\n" + section;
            }
        }

        JOptionPane.showMessageDialog(null, output);
    }

    // ===== 2. REGISTER =====

    // Registers the student for one event and returns the updated point total.
    public static int registerStudent(String[] eventNames, String[] eventCategories,
                                      int[] eventCapacities, int[] participantCounts,
                                      boolean[] userRegistered, int totalPoints,
                                      int pointsPerEvent) {
        displayEvents(eventNames, eventCategories, eventCapacities, participantCounts);

        int eventIndex = getEventIndex(eventNames.length);

        // eventIndex is -1 when the student typed 0 to go back, so nothing changes
        if (eventIndex >= 0) {
            // Check for a duplicate first, so a registered student is not told "full"
            if (checkDuplicateRegistration(userRegistered, eventIndex)) {
                JOptionPane.showMessageDialog(null, "You are already registered for "
                        + eventNames[eventIndex] + ". No points were added.");
            } else if (!checkCapacity(participantCounts, eventCapacities, eventIndex)) {
                JOptionPane.showMessageDialog(null, "CAPACITY ALERT: "
                        + eventNames[eventIndex] + " is full. Registration blocked.");
            } else {
                participantCounts[eventIndex]++;
                userRegistered[eventIndex] = true;
                totalPoints = awardPoints(totalPoints, pointsPerEvent);

                JOptionPane.showMessageDialog(null, "You are registered for "
                        + eventNames[eventIndex] + "!\n"
                        + "Points earned: " + pointsPerEvent + "\n"
                        + "Total points: " + totalPoints);
            }
        }

        return totalPoints;
    }

    // Asks for an event number and returns its array index (0 becomes -1, meaning go back).
    public static int getEventIndex(int eventCount) {
        return readNumber("Enter event number (0 to go back)", 0, eventCount) - 1;
    }

    // Returns true if the student is already registered for this event.
    public static boolean checkDuplicateRegistration(boolean[] userRegistered, int eventIndex) {
        return userRegistered[eventIndex];
    }

    // Returns true if the event still has at least one open seat.
    public static boolean checkCapacity(int[] participantCounts, int[] eventCapacities,
                                        int eventIndex) {
        return participantCounts[eventIndex] < eventCapacities[eventIndex];
    }

    // Adds the points for one registration and returns the new total.
    public static int awardPoints(int totalPoints, int pointsPerEvent) {
        return totalPoints + pointsPerEvent;
    }

    // ===== 3. CURIOSITY ALERTS =====

    // Shows the most attended event and a fun fact about the most attended category.
    public static void showAlerts(String[] eventNames, String[] eventCategories,
                                  int[] participantCounts) {
        int topIndex = 0; // start by assuming the first event is the top one

        for (int i = 1; i < participantCounts.length; i++) {
            // Using > instead of >= means a tie keeps the earlier event
            if (participantCounts[i] > participantCounts[topIndex]) {
                topIndex = i;
            }
        }

        String message;
        if (participantCounts[topIndex] == 0) {
            // Nobody has signed up anywhere, so there is no "most attended" yet
            message = "Did you know? No one has signed up for an event yet. Be the first!";
        } else {
            String topCategory = getMostAttendedCategory(eventCategories, participantCounts);
            int categoryTotal = getCategoryTotal(eventCategories, participantCounts, topCategory);

            message = "Did you know? " + eventNames[topIndex]
                    + " is currently the most attended event with "
                    + participantsText(participantCounts[topIndex]) + "!\n\n"
                    + "Fun fact: " + topCategory + " is the most attended category with "
                    + participantsText(categoryTotal) + " across all events.\n"
                    + getCategoryFact(topCategory);
        }

        JOptionPane.showMessageDialog(null, message);
    }

    // Adds up the participants of every event in one category.
    public static int getCategoryTotal(String[] eventCategories, int[] participantCounts,
                                       String category) {
        int total = 0;

        for (int i = 0; i < eventCategories.length; i++) {
            if (eventCategories[i].equals(category)) {
                total += participantCounts[i];
            }
        }

        return total;
    }

    // Returns the category with the most participants (a tie keeps the category listed first).
    public static String getMostAttendedCategory(String[] eventCategories,
                                                 int[] participantCounts) {
        String topCategory = CATEGORIES[0];
        int topTotal = getCategoryTotal(eventCategories, participantCounts, topCategory);

        for (int c = 1; c < CATEGORIES.length; c++) {
            int total = getCategoryTotal(eventCategories, participantCounts, CATEGORIES[c]);
            if (total > topTotal) {
                topCategory = CATEGORIES[c];
                topTotal = total;
            }
        }

        return topCategory;
    }

    // Returns a short fun fact for a category.
    public static String getCategoryFact(String category) {
        switch (category) {
            case "Sports":
                return "Sports events are a great way to stay active and meet new teammates!";
            case "Academic":
                return "Academic events are a great way to learn something new and meet classmates!";
            case "Social":
                return "Social events are one of the fastest ways to make new friends on campus!";
            default:
                return "Cultural events let you experience traditions from around the world!";
        }
    }

    // Writes "1 participant" or "5 participants" so the grammar is right.
    public static String participantsText(int count) {
        if (count == 1) {
            return "1 participant";
        }
        return count + " participants";
    }

    // ===== 4. MY SUMMARY =====

    // Shows the student's registered events, points, their most common category,
    // and the most attended category across all events.
    public static void showSummary(String[] eventNames, String[] eventCategories,
                                   int[] participantCounts, boolean[] userRegistered,
                                   int totalPoints) {
        String registeredList = "";
        int registeredCount = 0;
        int[] myCategoryCounts = new int[CATEGORIES.length]; // parallel to CATEGORIES

        for (int i = 0; i < eventNames.length; i++) {
            if (userRegistered[i]) {
                registeredList += "- " + eventNames[i] + " (" + eventCategories[i] + ")\n";
                registeredCount++;

                // Add one to the counter that matches this event's category
                for (int c = 0; c < CATEGORIES.length; c++) {
                    if (eventCategories[i].equals(CATEGORIES[c])) {
                        myCategoryCounts[c]++;
                    }
                }
            }
        }

        String output = "My Summary\n\n";

        if (registeredCount == 0) {
            output += "You have no registrations yet.\n\n";
        } else {
            output += "Registered events:\n" + registeredList + "\n"
                    + "Total registered events: " + registeredCount + "\n";
        }

        output += "Total points: " + totalPoints + "\n";

        if (registeredCount > 0) {
            // Find the biggest counter (a tie keeps the category listed first)
            int topIndex = 0;
            for (int c = 1; c < CATEGORIES.length; c++) {
                if (myCategoryCounts[c] > myCategoryCounts[topIndex]) {
                    topIndex = c;
                }
            }
            output += "Your most common category: " + CATEGORIES[topIndex] + "\n";
        }

        // Most attended category across every event (needs at least one sign-up)
        String topCategory = getMostAttendedCategory(eventCategories, participantCounts);
        int topTotal = getCategoryTotal(eventCategories, participantCounts, topCategory);
        if (topTotal > 0) {
            output += "Most attended event category: " + topCategory
                    + " (" + participantsText(topTotal) + ")";
        }

        JOptionPane.showMessageDialog(null, output);
    }
}

import javax.swing.JOptionPane;

/*
 * CampusConnect+ (Event Participation & Reward Tracker)
 * Parallel arrays: the same index means the same event in every array.
 */
public class CampusConnect {

    public static void main(String[] args) {
        final int POINTS_PER_EVENT = 10;
        final int EXIT_CHOICE = 5;
        int totalPoints = 0;
        int menuChoice = 0;

        // Event Setup: the user decides how many events there are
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
                    showAlerts(eventNames, participantCounts);
                    break;
                case 4:
                    showSummary(eventNames, eventCategories, userRegistered, totalPoints);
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

        for (int i = 0; i < eventNames.length; i++) {
            do { 
                eventNames[i] = JOptionPane.showInputDialog(
                    "Event " + (i + 1) + ": Enter the Name");
                if (eventNames[i] == null || eventNames[i].trim().isEmpty()) {
                    JOptionPane.showMessageDialog(null, "Error: Please enter a valid event name.");
                }
            } while (eventNames[i] == null || eventNames[i].trim().isEmpty());

            // The category is picked by number, so the name is always spelled the same way
            int categoryChoice = readNumber("Event " + (i + 1) + ": Pick a category\n"
                    + "1. Sports\n2. Academic\n3. Social\n4. Cultural", 1, 4);
            switch (categoryChoice) {
                case 1:
                    eventCategories[i] = "Sports";
                    break;
                case 2:
                    eventCategories[i] = "Academic";
                    break;
                case 3:
                    eventCategories[i] = "Social";
                    break;
                default:
                    eventCategories[i] = "Cultural";
            }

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

            try {
                // parseInt fails on letters, blanks, and Cancel (which gives null),
                // so all three jump to catch and the question is asked again
                number = Integer.parseInt(input);

                if (number >= min && number <= max) {
                    isValid = true;
                } else {
                    JOptionPane.showMessageDialog(null, "Error: Enter a number from "
                            + min + " to " + max + ".");
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(null, "Error: Please enter a whole number.");
            }
        } while (!isValid);

        return number;
    }

    // ===== 1. VIEW EVENTS =====

    // Shows every event with its category, sign-ups, and seats left.
    public static void displayEvents(String[] eventNames, String[] eventCategories,
                                     int[] eventCapacities, int[] participantCounts) {
        String output = "CampusConnect+ Events\n\n";

        for (int i = 0; i < eventNames.length; i++) {
            int seatsLeft = eventCapacities[i] - participantCounts[i];

            // Students count from 1, but array indexes start at 0
            output += (i + 1) + ". " + eventNames[i] + " | " + eventCategories[i]
                    + " | Signed up: " + participantCounts[i] + "/" + eventCapacities[i]
                    + " | Seats left: " + seatsLeft + "\n";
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

    // Shows the event with the most participants.
    public static void showAlerts(String[] eventNames, int[] participantCounts) {
        int topIndex = 0; // start by assuming the first event is the top one

        for (int i = 1; i < participantCounts.length; i++) {
            // Using > instead of >= means a tie keeps the earlier event
            if (participantCounts[i] > participantCounts[topIndex]) {
                topIndex = i;
            }
        }

        JOptionPane.showMessageDialog(null, "Did you know? " + eventNames[topIndex]
                + " is currently the most attended event with "
                + participantCounts[topIndex] + " participants!");
    }

    // ===== 4. MY SUMMARY =====

    // Shows the student's registered events, points, and most common category.
    public static void showSummary(String[] eventNames, String[] eventCategories,
                                   boolean[] userRegistered, int totalPoints) {
        String registeredList = "";
        int registeredCount = 0;
        int sports = 0;
        int academic = 0;
        int social = 0;
        int cultural = 0;

        for (int i = 0; i < eventNames.length; i++) {
            if (userRegistered[i]) {
                registeredList += "- " + eventNames[i] + " (" + eventCategories[i] + ")\n";
                registeredCount++;

                // Add one to the counter that matches this event's category
                switch (eventCategories[i]) {
                    case "Sports":
                        sports++;
                        break;
                    case "Academic":
                        academic++;
                        break;
                    case "Social":
                        social++;
                        break;
                    default:
                        cultural++;
                }
            }
        }

        if (registeredCount == 0) {
            JOptionPane.showMessageDialog(null, "My Summary\n\n"
                    + "You have no registrations yet.\n"
                    + "Total points: " + totalPoints);
        } else {
            // Find the biggest counter (a tie keeps the category listed first)
            String topCategory = "Sports";
            int topCount = sports;
            if (academic > topCount) {
                topCategory = "Academic";
                topCount = academic;
            }
            if (social > topCount) {
                topCategory = "Social";
                topCount = social;
            }
            if (cultural > topCount) {
                topCategory = "Cultural";
                topCount = cultural;
            }

                JOptionPane.showMessageDialog(null, "My Summary\n\n"
                    + "Registered events:\n" + registeredList + "\n"
                    + "Total registered events: " + registeredCount + "\n"
                    + "Total points: " + totalPoints + "\n"
                    + "Most common category: " + topCategory);
            
        }
    }
}

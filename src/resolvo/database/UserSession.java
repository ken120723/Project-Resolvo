package resolvo.database;

public final class UserSession {

    private static int accountId = -1;
    private static int selectedTicketId = -1;

    private static String firstName = "";
    private static String lastName = "";
    private static String roleName = "";
    private static boolean mustChangePassword;

    private UserSession() {
    }

    public static void signIn(
            int id,
            String first,
            String last,
            String role,
            boolean passwordChangeRequired
    ) {
        accountId = id;
        firstName = first;
        lastName = last;
        roleName = role;
        mustChangePassword = passwordChangeRequired;
    }

    public static int getAccountId() {
        return accountId;
    }

    public static void setSelectedTicketId(int ticketId) {
        selectedTicketId = ticketId;
    }

    public static int getSelectedTicketId() {
        return selectedTicketId;
    }

    public static String getFullName() {
        return firstName + " " + lastName;
    }

    public static String getInitials() {
        String firstInitial = firstName.isEmpty()
                ? ""
                : firstName.substring(0, 1).toUpperCase();

        String lastInitial = lastName.isEmpty()
                ? ""
                : lastName.substring(0, 1).toUpperCase();

        return firstInitial + lastInitial;
    }

    public static String getRoleName() {
        return roleName;
    }
    
public static boolean mustChangePassword() {
    return mustChangePassword;
}

public static void markPasswordChanged() {
    mustChangePassword = false;
}

    public static void clear() {
        accountId = -1;
        selectedTicketId = -1;
        firstName = "";
        lastName = "";
        roleName = "";
        mustChangePassword = false;
    }
}
package resolvo.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public final class NotificationService {

    private NotificationService() {
    }

    private static Connection openConnection() {
        return new clsConnections().setConnection();
    }

    public static void notifyAccount(
            int accountId,
            int ticketId,
            String message
    ) {
        if (accountId <= 0) {
            return;
        }

        String sql = """
            INSERT INTO notification (
                account_id,
                ticket_id,
                message,
                is_read,
                created_at
            )
            VALUES (?, ?, ?, 0, NOW())
            """;

        try (
            Connection connection = openConnection();
            PreparedStatement statement =
                connection.prepareStatement(sql)
        ) {
            statement.setInt(1, accountId);

            if (ticketId <= 0) {
                statement.setNull(
                    2,
                    java.sql.Types.INTEGER
                );
            } else {
                statement.setInt(2, ticketId);
            }

            statement.setString(3, message);

            statement.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void notifyRole(
            String roleName,
            int ticketId,
            String message
    ) {
        String sql = """
            SELECT a.account_id
            FROM account a
            JOIN role r
                ON r.role_id = a.role_id
            WHERE r.role_name = ?
              AND a.is_active = 1
            """;

        try (
            Connection connection = openConnection();
            PreparedStatement statement =
                connection.prepareStatement(sql)
        ) {
            statement.setString(1, roleName);

            try (ResultSet result =
                    statement.executeQuery()) {

                while (result.next()) {
                    notifyAccount(
                        result.getInt("account_id"),
                        ticketId,
                        message
                    );
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void notifyRequester(
            int ticketId,
            String message
    ) {
        String sql = """
            SELECT requester_account_id
            FROM ticket
            WHERE ticket_id = ?
            """;

        try (
            Connection connection = openConnection();
            PreparedStatement statement =
                connection.prepareStatement(sql)
        ) {
            statement.setInt(1, ticketId);

            try (ResultSet result =
                    statement.executeQuery()) {

                if (result.next()) {
                    notifyAccount(
                        result.getInt(
                            "requester_account_id"
                        ),
                        ticketId,
                        message
                    );
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void notifyAssignedTechnicians(
            int ticketId,
            String message
    ) {
        String sql = """
            SELECT DISTINCT
                assignment.technician_account_id
            FROM ticket_assignment assignment
            JOIN ticket_problem problem
                ON problem.ticket_problem_id =
                   assignment.ticket_problem_id
            WHERE problem.ticket_id = ?
              AND assignment.unassigned_at IS NULL
            """;

        try (
            Connection connection = openConnection();
            PreparedStatement statement =
                connection.prepareStatement(sql)
        ) {
            statement.setInt(1, ticketId);

            try (ResultSet result =
                    statement.executeQuery()) {

                while (result.next()) {
                    notifyAccount(
                        result.getInt(
                            "technician_account_id"
                        ),
                        ticketId,
                        message
                    );
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}